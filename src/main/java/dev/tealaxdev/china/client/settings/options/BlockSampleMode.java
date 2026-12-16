package dev.tealaxdev.china.client.settings.options;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.settings.NamedEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public enum BlockSampleMode implements ClientAccess, NamedEntry {
   FAST(
      "Fast",
      new Vec3(
         MathConstants.HALF,
         MathConstants.HALF,
         MathConstants.HALF
      )
   ),
   X2(
      "X2",
      new Vec3(
         MathConstants.HALF,
         0.05,
         MathConstants.HALF
      ),
      new Vec3(
         MathConstants.HALF,
         1.0,
         MathConstants.HALF
      )
   ),
   X4("X4", new Vec3(0.05, 0.05, 0.05), new Vec3(0.05, 0.05, 0.95), new Vec3(0.95, 0.05, 0.05), new Vec3(0.95, 0.05, 0.95)),
   X8(
      "X8",
      new Vec3(0.05, 0.05, 0.05), new Vec3(0.05, 0.05, 0.95),
      new Vec3(0.05, 0.95, 0.05), new Vec3(0.05, 0.95, 0.95),
      new Vec3(0.95, 0.05, 0.05), new Vec3(0.95, 0.05, 0.95),
      new Vec3(0.95, 0.95, 0.05), new Vec3(0.95, 0.95, 0.95)
   );

   private final List<Vec3> offsets = new ArrayList<>();
   private final String displayName;

   public List<Vec3> getOffsets() {
      return this.offsets;
   }

   @Override
   public String getName() {
      return this.displayName;
   }

   BlockSampleMode(String displayName, Vec3... initialOffsets) {
      this.displayName = displayName;
      this.offsets.addAll(Arrays.asList(initialOffsets));
   }

   public List<Vec3> sampleBlock(BlockPos position) {
      return this.getOffsets().stream().map(
         point -> {
            Vec3 blockOrigin = Vec3.atLowerCornerOf(position);
            point = point.add(blockOrigin);
            if (this == X4) {
               LocalPlayer player = ClientAccess.mc().player;
               double eyeY = player.getEyeY();
               if (eyeY > position.getY() + 1) {
                  return point.add(0.0, 0.9, 0.0);
               }
            }

            return point;
         }
      ).collect(Collectors.toList());
   }

   private boolean isOppositeFaceCoordinate(int step, double coordinate) {
      // Compare the raw coordinate: rounding 0.5 up to 1 used to drop the
      // block-center sample for every negative face (DOWN/WEST/NORTH), which
      // left FAST with an empty sample list on exactly half of the faces.
      return step == 1 && coordinate < 0.5D || step == -1 && coordinate > 0.5D;
   }

   public List<Vec3> sampleFace(BlockPos position, Direction face) {
      ArrayList<Vec3> samples = new ArrayList<>();
      for (Vec3 offset : this.offsets) {
         int axisStep = face.getStepX();
         double x = offset.x;
         if (this.isOppositeFaceCoordinate(axisStep, x)) {
            continue;
         }
         axisStep = face.getStepY();
         double y = offset.y;
         if (this.isOppositeFaceCoordinate(axisStep, y)) {
            continue;
         }
         axisStep = face.getStepZ();
         double z = offset.z;
         if (this.isOppositeFaceCoordinate(axisStep, z)) {
            continue;
         }
         Vec3 blockOrigin = Vec3.atLowerCornerOf(position);
         samples.add(offset.add(blockOrigin));
      }

      return samples;
   }

}
