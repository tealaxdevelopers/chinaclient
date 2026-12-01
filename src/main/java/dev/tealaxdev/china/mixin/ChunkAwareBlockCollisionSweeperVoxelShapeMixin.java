package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.BlockCollisionShapeEvent;
import net.caffeinemc.mods.lithium.common.entity.movement.ChunkAwareBlockCollisionSweeper;
import net.minecraft.client.Minecraft;
//#if MC_1_21_8
import net.minecraft.core.BlockPos;
//#endif
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#if MC_1_21_8
import org.spongepowered.asm.mixin.Unique;
//#endif
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net/caffeinemc/mods/lithium/common/entity/movement/ChunkAwareBlockCollisionSweeperVoxelShape", remap = false)
public abstract class ChunkAwareBlockCollisionSweeperVoxelShapeMixin extends ChunkAwareBlockCollisionSweeper {

   //#if MC_1_21_8
   @Unique
   private static final java.lang.reflect.Field cnclient$worldField;
   @Unique
   private static final java.lang.reflect.Field cnclient$posField;

   static {
      java.lang.reflect.Field worldField = null;
      java.lang.reflect.Field posField = null;
      try {
         worldField = ChunkAwareBlockCollisionSweeper.class.getDeclaredField("world");
         worldField.setAccessible(true);
         posField = ChunkAwareBlockCollisionSweeper.class.getDeclaredField("pos");
         posField.setAccessible(true);
      } catch (ReflectiveOperationException ignored) {
      }
      cnclient$worldField = worldField;
      cnclient$posField = posField;
   }
   //#endif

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
      //#if MC_1_21_8
      Level sweeperWorld = null;
      BlockPos.MutableBlockPos sweeperPos = null;
      try {
         if (cnclient$worldField != null) {
            sweeperWorld = (Level)cnclient$worldField.get(this);
         }
         if (cnclient$posField != null) {
            sweeperPos = (BlockPos.MutableBlockPos)cnclient$posField.get(this);
         }
      } catch (IllegalAccessException ignored) {
      }
      if (sweeperWorld != Minecraft.getInstance().level || sweeperPos == null) {
         return originalShape;
      }

      BlockCollisionShapeEvent event = (BlockCollisionShapeEvent)ClientAccess.eventBus
         .post(
            BlockCollisionShapeEvent.prepare(originalShape, sweeperPos, blockState)
         );
      //#else
      if (this.world != Minecraft.getInstance().level) {
         return originalShape;
      }

      BlockCollisionShapeEvent event = (BlockCollisionShapeEvent)ClientAccess.eventBus
         .post(
            BlockCollisionShapeEvent.prepare(originalShape, this.pos, blockState)
         );
      //#endif
      return event.isCancelled()
         ? Shapes.empty()
         : event.getShape();
   }
}
