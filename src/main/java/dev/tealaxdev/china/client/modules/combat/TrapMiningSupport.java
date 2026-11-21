package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TrapMiningSupport {
   private static SpeedMineModule speedMineModule;
   private final AutoTrapModule trapModule;
   private final List<Setting<Boolean>> bodyPartSettings;

   private static SpeedMineModule getSpeedMineModule() {
      if (speedMineModule == null) {
         speedMineModule = (SpeedMineModule)ClientContext.getModule(SpeedMineModule.class);
      }
      return speedMineModule;
   }

   private boolean hasEnemyBelowPosition(BlockPos blockPos) {
      if (ClientAccess.cnclientMinecraft.level == null || ClientAccess.cnclientMinecraft.player == null) {
         return false;
      }

      AABB expandedBounds = new AABB(blockPos).inflate(1.0D);

      Iterator<AbstractClientPlayer> players = ClientAccess.cnclientMinecraft.level.players().iterator();

      while (players.hasNext()) {
         AbstractClientPlayer player = players.next();
         if (player != null && player != ClientAccess.cnclientMinecraft.player) {
            if (ClientContext.socialRegistry != null && !ClientContext.socialRegistry.isFriendPlayer(player)) {
               if (!player.isDeadOrDying() && player.isAlive()) {
                  AABB playerBounds = player.getBoundingBox();
                  if (playerBounds.intersects(expandedBounds)) {
                     BlockPos playerPos = PlayerStateUtils.getRoundedBlockPosition(
                        (net.minecraft.world.entity.LivingEntity)(player));
                     int playerY = playerPos.getY();
                     if (playerY < blockPos.getY()) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   public TrapMiningSupport(AutoTrapModule trapModule) {
      this.trapModule = trapModule;
      Setting<Boolean> belowSetting = trapModule.belowSetting;
      Setting<Boolean> legsSetting = trapModule.legsSetting;
      Setting<Boolean> faceSetting = trapModule.faceSetting;
      Setting<Boolean> headSetting = trapModule.headSetting;
      this.bodyPartSettings = List.of(headSetting, faceSetting, legsSetting, belowSetting);
   }

   public List<BlockPos> collectMiningPositions() {
      SpeedMineModule speedMineSnapshot = getSpeedMineModule();
      if (speedMineSnapshot == null) {
         return Collections.emptyList();
      }

      BlockPos miningPos = speedMineSnapshot.getMiningPos();
      if (miningPos == null) {
         miningPos = speedMineSnapshot.getRebreakPos();
      }

      if (miningPos == null || ClientAccess.cnclientMinecraft.player == null) {
         return Collections.emptyList();
      }

      Vec3 eyeSnapshot = ClientAccess.cnclientMinecraft.player.getEyePosition();
      Vec3 blockCenter = miningPos.getCenter();
      double distance = eyeSnapshot.distanceTo(blockCenter);

      Float configuredRange = this.trapModule.rangeSetting.getValue();
      if (distance > configuredRange.floatValue() || !this.hasEnemyBelowPosition(miningPos)) {
         return Collections.emptyList();
      }

      if (this.trapModule.hasLogoutAbovePosition(miningPos)) {
         return Collections.emptyList();
      }
      return new ArrayList<>(List.of(miningPos));
   }

   public boolean shouldUseMiningSupport() {
      if (!this.trapModule.miningSupportAllowed) {
         return false;
      }

      Iterator<Setting<Boolean>> settings = this.bodyPartSettings.iterator();

      while (settings.hasNext()) {
         Setting<Boolean> setting = settings.next();

         if (setting.getValue()) {
            return false;
         }
      }

      return true;
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      speedMineModule = (SpeedMineModule)registry.getModule(
         SpeedMineModule.class
      );
   }
}
