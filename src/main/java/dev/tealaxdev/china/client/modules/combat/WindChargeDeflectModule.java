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

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;

public class WindChargeDeflectModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Boolean> onlyAfterPearlSetting;
   private final Setting<Integer> delaySetting;
   private final ElapsedTimer attackTimer;

   public WindChargeDeflectModule() {
      super("WindChargeDeflect", "Hits enemy wind charges away to stop pearl catches.", ModuleCategory.COMBAT, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 8.0F, 2.0F, 12.0F).withUnit("m"));
      this.onlyAfterPearlSetting = this.add(new BooleanSetting("OnlyAfterPearl", false));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 80, 0, 500).withUnit("ms"));
      this.attackTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.gameMode == null) {
         return;
      }
      if (!this.attackTimer.hasElapsed(this.delaySetting.getValue().longValue())) {
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (this.onlyAfterPearlSetting.getValue() && !this.hasNearbyPearl(player)) {
         return;
      }

      Entity charge = this.findWindCharge(player);
      if (charge == null) {
         return;
      }

      float[] rotations = RotationManager.getRotationsToEntity(charge);
      ClientContext.rotationManager.requestRotation(rotations, 60);

      ClientAccess.cnclientMinecraft.gameMode.attack(player, charge);
      this.attackTimer.reset();
   }

   private Entity findWindCharge(LocalPlayer player) {
      WindCharge closest = null;
      double closestDistance = this.rangeSetting.getValue() * this.rangeSetting.getValue();
      for (WindCharge charge : ClientAccess.cnclientMinecraft.level.getEntitiesOfClass(
         WindCharge.class, player.getBoundingBox().inflate(this.rangeSetting.getValue())
      )) {
         if (!charge.isAlive() || charge.getOwner() == player) {
            continue;
         }
         double distance = charge.distanceToSqr(player);
         if (distance <= closestDistance) {
            closestDistance = distance;
            closest = charge;
         }
      }
      return closest;
   }

   private boolean hasNearbyPearl(LocalPlayer player) {
      for (ThrownEnderpearl pearl : ClientAccess.cnclientMinecraft.level.getEntitiesOfClass(
         ThrownEnderpearl.class, player.getBoundingBox().inflate(32.0D)
      )) {
         if (pearl.isAlive() && pearl.getOwner() != player) {
            return true;
         }
      }
      return false;
   }
}
