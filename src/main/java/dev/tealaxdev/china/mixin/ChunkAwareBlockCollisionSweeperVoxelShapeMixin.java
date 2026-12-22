//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

// Lithium 0.18.x (the 1.21.8/1.21.5 pin) has no ChunkAwareBlockCollisionSweeperVoxelShape:
// the voxel-shape sweep is ChunkAwareBlockCollisionSweeper itself and keeps its
// world/pos fields private, so the @Pseudo target never resolves and Mixin skips
// this class anyway. The 1.21.x build config drops the mixin from
// cnclient.mixins.json and this stub only keeps the shared source tree valid.
public class ChunkAwareBlockCollisionSweeperVoxelShapeMixin {
}
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.BlockCollisionShapeEvent;
import net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net/caffeinemc/mods/lithium/common/entity/movement/ChunkAwareBlockCollisionSweeperVoxelShape", remap = false)
public abstract class ChunkAwareBlockCollisionSweeperVoxelShapeMixin extends ChunkAwareBlockCollisionSweeper {

   public ChunkAwareBlockCollisionSweeperVoxelShapeMixin(Level level, @Nullable Entity entity, AABB bounds, boolean collisionFlag) {
      super(level, entity, bounds, collisionFlag);
   }

   @ModifyExpressionValue(
      method = "computeNext()Lnet/minecraft/world/phys/shapes/VoxelShape;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/phys/shapes/CollisionContext;getCollisionShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/CollisionGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
      ),
      require = 0
   )
   private VoxelShape modifyClientBlockCollisionShape(
      VoxelShape originalShape, @Local(name = "state") BlockState blockState
   ) {
      if (this.world != Minecraft.getInstance().level) {
         return originalShape;
      }

      BlockCollisionShapeEvent event = (BlockCollisionShapeEvent)ClientAccess.eventBus
         .post(
            BlockCollisionShapeEvent.prepare(originalShape, this.pos, blockState)
         );
      return event.isCancelled()
         ? Shapes.empty()
         : event.getShape();
   }
}
//#endif
