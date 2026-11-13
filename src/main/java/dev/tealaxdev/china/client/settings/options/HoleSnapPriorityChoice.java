/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.world.HoleInfo;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.settings.NamedEntry;

import java.util.Comparator;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public enum HoleSnapPriorityChoice implements ClientAccess, NamedEntry {
   DISTANCE("Distance", Comparator.comparing((HoleInfo hole) -> {
      BlockPos block = hole.pos();
      Vec3 center = block.getCenter();
      LocalPlayer capturedPlayer = ClientAccess.cnclientMinecraft.player;
      Vec3 playerPosition = capturedPlayer.position();
      return Vec3Utils.horizontalDistance(center, playerPosition);
   })),
   CROSSHAIR("Crosshair", Comparator.comparing((HoleInfo hole) -> {
      GameRenderer gameRenderer = ClientAccess.cnclientMinecraft.gameRenderer;
      Camera camera = gameRenderer.getMainCamera();
      float cameraYaw = camera.yaw();

      BlockPos block = hole.pos();
      Vec3 center = block.getCenter();

      float targetYaw = RotationManager.getRotationsToPosition(center)[0];
      float yawDifference = Mth.degreesDifferenceAbs(cameraYaw, targetYaw);
      return yawDifference;
   }));

   private final String displayName;
   private final Comparator<HoleInfo> comparator;

   @Override
   public String getName() {
      return this.displayName;
   }

   HoleSnapPriorityChoice(String displayName, Comparator<HoleInfo> comparator) {
      this.displayName = displayName;
      this.comparator = comparator;
   }

   public Comparator<HoleInfo> getComparator() {
      return this.comparator;
   }
}
