package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class ShieldDrainModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Integer> hitsPerTickSetting;
   private final Setting<Float> rangeSetting;
   private final Setting<Integer> delaySetting;
   private final ElapsedTimer attackTimer;

   public ShieldDrainModule() {
      super("ShieldDrain", "Rapidly attacks enemy shields to break them.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.VANILLA));
      this.hitsPerTickSetting = this.add(new NumberSetting<>("HitsPerTick", 5, 1, 10));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5F, 1.0F, 6.0F).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 0, 500).withUnit("ms"));
      this.attackTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (this.modeSetting.getValue() == ModeChoice.VANILLA && player.getAttackStrengthScale(0.5F) < 1.0F) {
         return;
      }
      if (!this.attackTimer.hasElapsed(this.delaySetting.getValue().longValue())) {
         return;
      }

      Player target = this.findTarget(player);
      if (target == null) {
         return;
      }

      int hits = this.modeSetting.getValue() == ModeChoice.BLATANT ? this.hitsPerTickSetting.getValue() : 1;
      for (int hit = 0; hit < hits; hit++) {
         if (!target.isAlive()) {
            break;
         }
         PacketSender.sendAttack(target.getId());
         player.swing(InteractionHand.MAIN_HAND);
         player.resetAttackStrengthTicker();
      }

      this.attackTimer.reset();
   }

   private Player findTarget(LocalPlayer player) {
      Player closest = null;
      double closestDistance = this.rangeSetting.getValue();
      for (Player candidate : ClientAccess.cnclientMinecraft.level.players()) {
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

   private enum ModeChoice implements NamedEntry {
      VANILLA("Vanilla"),
      BLATANT("Blatant");

      private final String displayName;

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
