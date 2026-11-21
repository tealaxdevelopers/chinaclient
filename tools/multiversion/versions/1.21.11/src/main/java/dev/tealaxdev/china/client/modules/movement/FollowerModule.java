/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Pure follow assist: tracks and moves toward a player. It does not attack;
 * AutoMace and other combat modules can use the followed target.
 */
public class FollowerModule extends Module {
   private final Setting<Float> rangeSetting;
   private final Setting<Float> stopRangeSetting;
   private final Setting<Integer> predictTicksSetting;
   private final Setting<Boolean> autoSprintSetting;
   private final Setting<Boolean> friendSetting;
   private final Setting<Boolean> onlyFlyingSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private Entity target;

   public FollowerModule() {
      super("Follower", "Follows a player without attacking; intended for AutoMace.", ModuleCategory.MOVEMENT);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 40.0F, 4.0F, 128.0F).withUnit("m"));
      this.stopRangeSetting = this.add(new NumberSetting<>("StopRange", 2.5F, 1.0F, 8.0F).withUnit("m"));
      this.predictTicksSetting = this.add(new NumberSetting<>("PredictTicks", 2, 0, 10));
      this.autoSprintSetting = this.add(new BooleanSetting("AutoSprint", true));
      this.friendSetting = this.add(new BooleanSetting("Friend", false));
      this.onlyFlyingSetting = this.add(new BooleanSetting("OnlyFlying", false));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.releaseMovement();
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable()) {
         this.releaseMovement();
         return;
      }
      if (this.onlyFlyingSetting.getValue() && !ClientAccess.cnclientMinecraft.player.isFallFlying()) {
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

      Vec3 predicted = this.target.position().add(
         this.target.getDeltaMovement().scale(this.predictTicksSetting.getValue())
      );
      Vec3 aim = predicted.add(0.0, this.target.getBbHeight() * 0.5D, 0.0);
      ClientContext.rotationManager.requestRotation(RotationManager.getRotationsToPosition(aim), 200);

      double distance = ClientAccess.cnclientMinecraft.player.position().distanceTo(predicted);
      if (distance > this.stopRangeSetting.getValue()) {
         ClientContext.inputOverrides.requestMovement(1.0F, 0.0F);
         ClientContext.inputOverrides.requestForward(true);
         ClientContext.inputOverrides.requestSprint(this.autoSprintSetting.getValue());
      } else {
         this.releaseMovement();
      }
   }

   private Entity findTarget() {
      TargetSelector selector = new TargetSelector()
         .range(this.rangeSetting.getValue())
         .withPlayers(true)
         .ignoreNakeds(this.ignoreNakedsSetting.getValue())
         .filter(entity -> entity instanceof Player && this.matchesFriendFilter((Player)entity));
      return selector.select();
   }

   private boolean matchesFriendFilter(Player player) {
      if (ClientContext.socialRegistry == null) {
         return !this.friendSetting.getValue();
      }
      boolean friend = ClientContext.socialRegistry.isFriendPlayer(player);
      return friend == this.friendSetting.getValue();
   }

   private boolean isValidTarget(Entity entity) {
      return entity.isAlive()
         && entity != ClientAccess.cnclientMinecraft.player
         && ClientAccess.cnclientMinecraft.player.distanceTo(entity) <= this.rangeSetting.getValue()
         && (ClientContext.socialRegistry == null
            || this.matchesFriendFilter((Player)entity));
   }

   private void releaseMovement() {
      ClientContext.inputOverrides.requestMovement(0.0F, 0.0F);
      ClientContext.inputOverrides.requestForward(false);
      ClientContext.inputOverrides.requestSprint(false);
   }

   @Override
   public String getInfo() {
      return this.target == null ? null : this.target.getName().getString();
   }
}
