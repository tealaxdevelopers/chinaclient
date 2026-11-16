package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Follow assist for elytra flight: aims at the followed player and moves
 * toward them. Speed, fireworks and elytra handling stay in ElytraFly/Fireworks.
 */
public class ElytraFollowerModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Integer> predictTicksSetting;
   private final Setting<Boolean> friendSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private Entity target;

   public ElytraFollowerModule() {
      super("ElytraFollower", "Follows a player while elytra flying; flight is handled by ElytraFly.", ModuleCategory.MOVEMENT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 64.0F, 8.0F, 256.0F).withUnit("m"));
      this.predictTicksSetting = this.add(new NumberSetting<>("PredictTicks", 2, 0, 10));
      this.friendSetting = this.add(new BooleanSetting("Friend", false));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.releaseMovement();
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (!player.isFallFlying() || player.isSpectator() || ClientAccess.cnclientMinecraft.screen != null) {
         this.releaseMovement();
         return;
      }

      if (this.target == null || !this.isValidTarget(this.target)) {
         this.target = this.findTarget();
      }
      if (this.target == null) {
         this.releaseMovement();
         return;
      }

      Vec3 predicted = this.target.position()
         .add(this.target.getDeltaMovement().scale(this.predictTicksSetting.getValue()));
      Vec3 aim = predicted.add(0.0, this.target.getBbHeight() * 0.5D, 0.0);
      float[] rotations = RotationManager.getRotationsToPosition(aim);
      ClientContext.rotationManager.requestRotation(rotations, 200, true);
      // ElytraFly Control steers with the real player rotation, so set it directly.
      player.setYRot(rotations[0]);
      player.setXRot(rotations[1]);

      ClientContext.inputOverrides.requestMovement(1.0F, 0.0F);
      ClientContext.inputOverrides.requestForward(true);
   }

   private void releaseMovement() {
      ClientContext.inputOverrides.requestMovement(0.0F, 0.0F);
      ClientContext.inputOverrides.requestForward(false);
   }

   private Entity findTarget() {
      Entity best = null;
      double bestDistance = Double.MAX_VALUE;
      for (Player candidate : ClientAccess.cnclientMinecraft.level.players()) {
         if (candidate == ClientAccess.cnclientMinecraft.player || !this.isValidTarget(candidate)) {
            continue;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(candidate)) {
            continue;
         }
         double distance = ClientAccess.cnclientMinecraft.player.distanceToSqr(candidate);
         if (distance < bestDistance) {
            bestDistance = distance;
            best = candidate;
         }
      }
      return best;
   }

   private boolean matchesFriendFilter(Player player) {
      if (ClientContext.socialRegistry == null) {
         return !this.friendSetting.getValue();
      }
      boolean friend = ClientContext.socialRegistry.isFriendPlayer(player);
      return friend == this.friendSetting.getValue();
   }

   private boolean isValidTarget(Entity entity) {
      if (!(entity instanceof Player player) || entity == ClientAccess.cnclientMinecraft.player) {
         return false;
      }
      return player.isAlive()
         && !player.isCreative()
         && !player.isSpectator()
         && ClientAccess.cnclientMinecraft.player.distanceTo(player) <= this.rangeSetting.getValue()
         && this.matchesFriendFilter(player);
   }

   @Override
   public String getInfo() {
      return this.target == null ? null : this.target.getName().getString();
   }
}
