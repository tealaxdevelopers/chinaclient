package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class ShieldBreakerModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> rotateSetting;
   private final ElapsedTimer attackTimer;

   public ShieldBreakerModule() {
      super("ShieldBreaker", "Swaps to an axe and breaks enemy shields.", ModuleCategory.COMBAT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 3.0F, 1.0F, 6.0F).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", true));
      this.attackTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().gameMode == null) {
         return;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (player.getAttackStrengthScale(0.5F) < 1.0F) {
         return;
      }
      if (!this.attackTimer.hasElapsed(this.delaySetting.getValue().longValue())) {
         return;
      }

      Player target = this.findTarget(player);
      if (target == null) {
         return;
      }

      // swapTo() cannot move an offhand axe into the main hand, and the attack
      // below always uses the main hand, so an offhand-only axe would break nothing.
      InventoryUtils.SwapSlot axeSlot = InventoryUtils.findSwapSlot(ItemUtils::isAxe, false);
      if (!axeSlot.isFound() || axeSlot.hand() == InteractionHand.OFF_HAND) {
         return;
      }

      if (this.rotateSetting.getValue()) {
         float[] rotations = RotationManager.getRotationsToEntity(target);
         ClientContext.rotationManager.requestRotation(rotations, 50);
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      InventoryUtils.swapTo(axeSlot);
      try {
         ClientAccess.mc().gameMode.attack(player, target);
         player.swing(InteractionHand.MAIN_HAND);
      } finally {
         // Never leave the axe selected when the attack throws.
         InventoryUtils.swapBack(previousSlot, axeSlot);
      }
      this.attackTimer.reset();
   }

   private Player findTarget(LocalPlayer player) {
      Player closest = null;
      double closestDistance = this.rangeSetting.getValue();
      for (Player candidate : ClientAccess.mc().level.players()) {
         if (candidate == player
            || !candidate.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(candidate)) {
            continue;
         }
         if (!candidate.isUsingItem() || !candidate.getUseItem().is(Items.SHIELD)) {
            continue;
         }
         double distance = player.distanceTo(candidate);
         if (distance <= closestDistance) {
            closestDistance = distance;
            closest = candidate;
         }
      }
      return closest;
   }
}
