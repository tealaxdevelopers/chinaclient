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
import dev.tealaxdev.china.client.utils.KeyUtils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoShieldModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Float> fovSetting;
   private final Setting<Boolean> onlyWhenLookingSetting;
   private boolean heldShield;

   public AutoShieldModule() {
      super("AutoShield", "Raises your shield when an enemy is close.", ModuleCategory.COMBAT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.0F, 1.0F, 8.0F).withUnit("m"));
      this.fovSetting = this.add(new NumberSetting<>("Fov", 120.0F, 1.0F, 360.0F));
      this.onlyWhenLookingSetting = this.add(new BooleanSetting("OnlyWhenLooking", false));
   }

   @Override
   public void onDisable() {
      this.releaseShield();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.releaseShield();
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (!this.hasShield(player)) {
         this.releaseShield();
         return;
      }

      Player target = this.findTarget(player);
      if (target == null) {
         this.releaseShield();
         return;
      }

      this.heldShield = true;
      ClientAccess.cnclientMinecraft.options.keyUse.setDown(true);
   }

   private boolean hasShield(LocalPlayer player) {
      ItemStack mainHand = player.getMainHandItem();
      ItemStack offHand = player.getOffhandItem();
      return mainHand.is(Items.SHIELD) || offHand.is(Items.SHIELD);
   }

   private boolean isWithinFov(LocalPlayer player, Player target) {
      float yaw = player.getYRot();
      float targetYaw = (float)(Math.toDegrees(Math.atan2(target.getZ() - player.getZ(), target.getX() - player.getX())) - 90.0D);
      float halfFov = this.fovSetting.getValue() / 2.0F;
      return Mth.degreesDifferenceAbs(yaw, targetYaw) <= halfFov;
   }

   private Player findTarget(LocalPlayer player) {
      Player closest = null;
      double closestDistance = this.rangeSetting.getValue();
      boolean requireFov = this.onlyWhenLookingSetting.getValue();
      for (Player candidate : ClientAccess.cnclientMinecraft.level.players()) {
         if (candidate == player
            || !candidate.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(candidate)) {
            continue;
         }
         if (requireFov && !this.isWithinFov(player, candidate)) {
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

   private void releaseShield() {
      if (!this.heldShield) {
         return;
      }
      this.heldShield = false;
      ClientAccess.cnclientMinecraft.options.keyUse.setDown(KeyUtils.isPhysicallyDown(ClientAccess.cnclientMinecraft.options.keyUse));
   }
}
