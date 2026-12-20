package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.utils.math.MathConstants;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.StepHeightEvent;
import dev.tealaxdev.china.client.utils.movement.EntityMotionAccess;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.movement.NoPushModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.modules.movement.VelocityModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
//#if MC_1_21_5
import net.minecraft.nbt.CompoundTag;
//#else
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
//#endif
//#if MC_26_2
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
//#endif
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noSlowModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.elytraFlyModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.freecamModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.velocityModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.freelook;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noRenderModule;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityMotionAccess {
   @Unique
   private float cameraPitch;
   @Unique
   private float cameraYaw;
   @Unique
   private Vec3 previousVelocity;

   @Shadow
   private Vec3 collide(Vec3 movement) {
      return null;
   }

   @Shadow
   @Override
   public abstract boolean equals(Object other);

   @Shadow
   public abstract Vec3 getDeltaMovement();

   @Shadow
   public abstract boolean hasPose(Pose pose);

   @Shadow
   public abstract Vec3 calculateViewVector(float pitch, float yaw);

   @ModifyReceiver(method = "getBlockSpeedFactor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getSpeedFactor()F"), require = 0)
   private Block overrideBlockSpeedFactor(Block originalBlock) {
      if ((Object)this != Minecraft.getInstance().player) {
         return originalBlock;
      } else {
         return noSlowModule.isToggled()
               && noSlowModule.soulSandSetting.getValue()
            ? Blocks.STONE
            : originalBlock;
      }
   }

   @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
   private void cancelEntityPush(Entity otherEntity, CallbackInfo callback) {
      if (this.equals(Minecraft.getInstance().player)) {
         if (velocityModule.isToggled() && velocityModule.pushSetting.getValue()) {
            callback.cancel();
            return;
         }
         NoPushModule noPush = ClientContext.getModule(NoPushModule.class);
         if (noPush != null && noPush.isToggled() && noPush.entityPushSetting.getValue()) {
            callback.cancel();
         }
      }
   }

   @Inject(method = "handleOnAboveBubbleColumn", at = @At("HEAD"), cancellable = true)
   private static void cancelAboveBubblePush(Entity entity, boolean dragDown, BlockPos pos, CallbackInfo callback) {
      if (!ClientAccess.isLocalPlayer(entity)) {
         return;
      }
      NoPushModule noPush = ClientContext.getModule(NoPushModule.class);
      if (noPush != null && noPush.isToggled() && noPush.blockPushSetting.getValue()) {
         callback.cancel();
      }
   }

   @Inject(method = "handleOnInsideBubbleColumn", at = @At("HEAD"), cancellable = true)
   private static void cancelInsideBubblePush(Entity entity, boolean dragDown, CallbackInfo callback) {
      if (!ClientAccess.isLocalPlayer(entity)) {
         return;
      }
      NoPushModule noPush = ClientContext.getModule(NoPushModule.class);
      if (noPush != null && noPush.isToggled() && noPush.blockPushSetting.getValue()) {
         callback.cancel();
      }
   }

   @ModifyExpressionValue(method = "pick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewVector(F)Lnet/minecraft/world/phys/Vec3;"))
   private Vec3 overridePickViewVector(Vec3 originalView) {
      if (!freelook.isToggled()) {
         return originalView;
      }
      Vector2f cameraRotation = freelook.getCameraRotation();
      return this.calculateViewVector(cameraRotation.y(), cameraRotation.x());
   }

//#if MC_26_2
   /**
    * 26.2 folded SlimeBlock.bounceUp into Entity.restituteMovementAfterCollisions.
    * Zero the bounciness instead of forcing isSuppressingBounce(), which also
    * gates fall damage on slime blocks.
    */
   @ModifyExpressionValue(
      method = "restituteMovementAfterCollisions",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEntityBounciness()D")
   )
   private double suppressSlimeBounce(double originalBounciness, @Local(argsOnly = true) BlockState blockState) {
      if (blockState.getBlock() instanceof SlimeBlock
         && ClientAccess.isLocalPlayer(this)
         && noSlowModule.isToggled()
         && noSlowModule.slimeSetting.getValue()
         && noSlowModule.noSlimeBounceSetting.getValue()) {
         return 0.0D;
      }
      return originalBounciness;
   }
//#endif

   @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
   public void updateFreelookRotation(double horizontalInput, double verticalInput, CallbackInfo callback) {
      if (freecamModule.isToggled() || !freelook.isToggled() || !ClientAccess.isLocalPlayer(this)) {
         return;
      }
      double pitchDelta = verticalInput * 0.15;
      double yawDelta = horizontalInput * 0.15;
      this.cameraPitch = Mth.clamp(
         this.cameraPitch + (float)pitchDelta,
         -MathConstants.NINETY_DEGREES,
         MathConstants.NINETY_DEGREES
      );
      this.cameraYaw += (float)yawDelta;
      callback.cancel();
   }

   @ModifyExpressionValue(
      method = "move",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 modifyStepCollision(
      Vec3 originalCollision, @Local(argsOnly = true) Vec3 movement
   ) {
      if (!ClientAccess.isLocalPlayer(this)) {
         // Reuse the collision vanilla already computed: calling collide()
         // again doubled the cost for every entity in the world.
         return originalCollision;
      }

      LivingEntity entity = (LivingEntity)(Object)this;
      float previousHeight = EntityUtils.getStepHeight(entity);
      StepHeightEvent beforeStep = new StepHeightEvent(EventStage.Pre, previousHeight);
      ClientAccess.eventBus
         .post(beforeStep);
      boolean modified = beforeStep.isModified();
      float requestedHeight = beforeStep.getHeight();
      if (modified) {
         EntityUtils.setStepHeight(entity, requestedHeight);
      }

      Vec3 collision = null;
      try {
         collision = this.collide(movement);
      } finally {
         // Restore the step height even if collide throws, otherwise the
         // temporary value would stick for the rest of the session.
         if (modified) {
            EntityUtils.setStepHeight(entity, previousHeight);
         }
      }

      if (collision != null) {
         ClientAccess.eventBus
            .post(
               new StepHeightEvent(EventStage.Post, (float)collision.y)
            );
      }

      return collision;
   }

   @Inject(method = "getPose", at = @At("HEAD"), cancellable = true)
   private void overrideElytraPose(CallbackInfoReturnable<Pose> callback) {
      if ((Object)this == Minecraft.getInstance().player) {
         if (elytraFlyModule.isPacketFlightActive()
            || elytraFlyModule.isDurabilityBypassActive()) {
            callback.setReturnValue(Pose.STANDING);
            callback.cancel();
         }
      }
   }

   @ModifyExpressionValue(method = "getEyePosition(F)Lnet/minecraft/world/phys/Vec3;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyeHeight()F"))
   private float applyLegacySneakingEyePosition(float originalEyeHeight) {
      return noRenderModule.isToggled() && noRenderModule.newSneakingSetting.getValue() && this.hasPose(Pose.CROUCHING) ? 1.54F : originalEyeHeight;
   }

//#if MC_1_21_5
   @WrapOperation(method = "saveWithoutId", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
   private void saveAdditionalDataForSidePlayer(
      Entity entity, CompoundTag output, Operation original
   ) {
      if (output.contains("cnclient_side_player")) {
//#else
   @WrapOperation(method = "saveWithoutId", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V"))
   private void saveAdditionalDataForSidePlayer(
      Entity entity, ValueOutput output, Operation original
   ) {
      if (output instanceof TagValueOutput tagOutput && tagOutput.buildResult().contains("cnclient_side_player")) {
//#endif
         try {
            original.call(entity, output);
         } catch (Throwable ignoredFailure) {
         }
      } else {
         original.call(entity, output);
      }
   }

   @Inject(
      method = "baseTick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", ordinal = 0, shift = Shift.AFTER)
   )
   private void capturePreviousVelocity(CallbackInfo callback) {
      this.previousVelocity = this.getDeltaMovement();
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void initializePreviousVelocity(
      EntityType entityType, Level level, CallbackInfo callback
   ) {
      this.previousVelocity = Vec3.ZERO;
   }

   @Unique
   @Override
   public float getCameraPitch() {
      return this.cameraPitch;
   }

   @Unique
   @Override
   public float getCameraYaw() {
      return this.cameraYaw;
   }

   @Unique
   @Override
   public void setCameraPitch(float pitch) {
      this.cameraPitch = pitch;
   }

   @Unique
   @Override
   public void setCameraYaw(float yaw) {
      this.cameraYaw = yaw;
   }

   @Override
   public Vec3 cnclient$getPrevVelocity() {
      return this.previousVelocity;
   }

}
