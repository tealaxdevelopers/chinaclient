package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class StunWebModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> afterShieldStunSetting;
   private final ElapsedTimer placeTimer;

   public StunWebModule() {
      super("StunWeb", "Places a web at an enemy's feet right after you hit them.", ModuleCategory.COMBAT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 5.0F, 1.0F, 8.0F).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.afterShieldStunSetting = this.add(new BooleanSetting("AfterShieldStun", true));
      this.placeTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (!this.placeTimer.hasElapsed(this.delaySetting.getValue().longValue())) {
         return;
      }

      LocalPlayer player = ClientAccess.mc().player;
      Player target = this.findTarget(player);
      if (target == null) {
         return;
      }

      boolean shieldStun = target.isUsingItem() && target.getUseItem().is(Items.SHIELD);
      if (target.hurtTime <= 0 && !(this.afterShieldStunSetting.getValue() && shieldStun)) {
         return;
      }

      BlockPos webPosition = target.blockPosition();
      if (!ClientAccess.mc().level.getBlockState(webPosition).canBeReplaced()) {
         return;
      }

      InventoryUtils.SwapSlot webSlot = InventoryUtils.findSwapSlot(Items.COBWEB, false);
      if (!webSlot.isFound()) {
         return;
      }

      Direction placementFace = BlockInteractionUtils.findSupportDirection(webPosition, false);
      if (placementFace == null) {
         return;
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      InventoryUtils.swapTo(webSlot);
      boolean placed;
      try {
         placed = BlockInteractionUtils.placeBlockIgnoringCrystals(
            webPosition,
            webPosition.getCenter(),
            placementFace,
            false,
            webSlot.hand(),
            webSlot.getStack()
         );
      } finally {
         // Never leave the player holding the cobweb when the placement throws.
         InventoryUtils.swapBack(previousSlot, webSlot);
      }

      if (placed) {
         this.placeTimer.reset();
      }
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
         double distance = player.distanceTo(candidate);
         if (distance <= closestDistance) {
            closestDistance = distance;
            closest = candidate;
         }
      }
      return closest;
   }
}
