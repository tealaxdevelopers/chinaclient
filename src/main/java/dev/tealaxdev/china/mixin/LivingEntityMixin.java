package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.LivingEntityRotationEvent;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.events.VehicleMoveEvent;
import dev.tealaxdev.china.client.events.StatusEffectQueryEvent;
import dev.tealaxdev.china.client.utils.network.ServerSideDeathState;
import dev.tealaxdev.china.client.render.ForcedEntityLayers;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.FastClimbModule;
import dev.tealaxdev.china.client.modules.movement.HighJumpModule;
import dev.tealaxdev.china.client.modules.movement.JesusModule;
import dev.tealaxdev.china.client.events.LivingEntityAddEffectEvent;
import dev.tealaxdev.china.client.events.LivingEntityJumpFromGroundEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.movement.NoJumpDelayModule;
import dev.tealaxdev.china.client.modules.misc.SwingModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
//#if MC_1_21_5
import net.minecraft.nbt.CompoundTag;
//#else
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
//#endif
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.efly;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noJumpDelayModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.jesusModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.swing;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.fastClimbModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.highJumpModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.velocityModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements ServerSideDeathState, ForcedEntityLayers {
   @Shadow
   private int noJumpDelay;
   @Unique
   private VehicleMoveEvent vehicleMoveEvent;
   @Unique
   private LivingEntityRotationEvent rotationEvent;
   @Unique
   private boolean serverSideDead;
   @Unique
   private boolean forcedLayers;
   @Unique
   private float travelYaw;
   @Unique
   private float travelPitch;
   @Unique
   private float travelYawO;
   @Unique
   private float travelPitchO;

   public LivingEntityMixin(EntityType entityType, Level level) {
      super(entityType, level);
   }

   @Shadow
   @Override
   public abstract float getViewYRot(float partialTick);

   @Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
   private void overrideSwingDuration(CallbackInfoReturnable<Integer> callback) {
      if (swing.isToggled()) {
         LivingEntity entity = (LivingEntity)(Object)this;
         callback.cancel();
         boolean legacySwing = swing.typeSetting.getValue() == SwingModule.TypeChoice.ONE_EIGHT;
         int baseDuration = (int)((legacySwing ? 7 : 6) / swing.speedSetting.getValue());
         int duration;
         if (MobEffectUtil.hasDigSpeed(entity)) {
            duration = baseDuration - (1 + MobEffectUtil.getDigSpeedAmplification(entity));
         } else {
            duration = entity.hasEffect(MobEffects.MINING_FATIGUE)
               ? baseDuration
                  + (1 + entity.getEffect(MobEffects.MINING_FATIGUE).getAmplifier())
                     * 2
               : baseDuration;
         }
         // updateSwingTime divides by this value to build attackAnim; a zero or
         // negative duration (max Speed + haste) yields NaN transforms.
         callback.setReturnValue(Math.max(1, duration));
      }
   }

   @Inject(method = "isFallFlying", at = @At("HEAD"), cancellable = true)
   private void overrideFallFlyingAtHead(CallbackInfoReturnable<Boolean> callback) {
      if (!ClientAccess.isLocalPlayer(this)) {
         return;
      }
      if (efly.isPacketFlightActive() || efly.isDurabilityBypassActive()) {
         callback.setReturnValue(false);
         callback.cancel();
      }
   }

   @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
   private void allowStandingOnWater(CallbackInfoReturnable<Boolean> callback) {
      if ((Object)this == Minecraft.getInstance().player
         && jesusModule.isToggled()
         && jesusModule.canWalkOnWater()
         && !Minecraft.getInstance().player.isInWater()) {
         callback.setReturnValue(true);
      }
   }

   @Inject(method = "aiStep", at = @At(value = "CONSTANT", args = "stringValue=jump"))
   private void postAiStepRotation(CallbackInfo callback) {
      if (ClientAccess.isLocalPlayer(this)) {
         LivingEntityRotationEvent.LivingEntityAiStepEvent event = new LivingEntityRotationEvent.LivingEntityAiStepEvent(this.getViewYRot(1.0F), this.getXRot());
         ClientAccess.eventBus
            .post(event);
      }
   }

   @Inject(method = "travel", at = @At("HEAD"))
   private void applyTravelRotation(Vec3 movement, CallbackInfo callback) {
      if ((Object)this == Minecraft.getInstance().player) {
         ElytraFlyModule.hook = true;
         this.travelYaw = this.getViewYRot(1.0F);
         this.travelPitch = this.getXRot();
         this.travelYawO = this.yRotO;
         this.travelPitchO = this.xRotO;
         this.rotationEvent = new LivingEntityRotationEvent(
            this.travelYaw,
            this.travelPitch,
            false
         );
         ClientAccess.eventBus
            .post(
               this.rotationEvent
            );
         if (this.rotationEvent.isCancelled()) {
            this.setYRot(
               this.rotationEvent
                  .getYaw()
            );
            this.setXRot(
               this.rotationEvent
                  .getPitch()
            );
            // Keep the interpolated view in sync for this travel pass so
            // movement helpers that read the partial-tick rotation still use
            // the silent rotation instead of the camera rotation.
            this.yRotO = this.rotationEvent.getYaw();
            this.xRotO = this.rotationEvent.getPitch();
         }
      }
   }

   @Inject(method = "travel", at = @At("TAIL"))
   private void restoreTravelRotation(Vec3 movement, CallbackInfo callback) {
      if ((Object)this == Minecraft.getInstance().player) {
         ElytraFlyModule.hook = false;
         if (this.rotationEvent != null && this.rotationEvent.isCancelled()) {
            this.setYRot(this.travelYaw);
            this.setXRot(this.travelPitch);
            this.yRotO = this.travelYawO;
            this.xRotO = this.travelPitchO;
         }
      }
   }

   @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
   private float modifyJumpYaw(float originalYaw) {
      if (!ClientAccess.isLocalPlayer(this)) {
         return originalYaw;
      }
      this.rotationEvent = new LivingEntityRotationEvent(
         this.getYRot(), this.getXRot(), true
      );
      ClientAccess.eventBus
         .post(
            this.rotationEvent
         );
      return this.rotationEvent.isCancelled()
         ? this.rotationEvent
            .getYaw()
         : originalYaw;
   }

   @Override
   public void setServerSideDead(boolean dead) {
      this.serverSideDead = dead;
   }

   @Override
   public boolean isServerSideDead() {
      return this.serverSideDead;
   }

   @Override
   public void cnclient$setForcedLayers(boolean forced) {
      this.forcedLayers = forced;
   }

   @Override
   public boolean cnclient$areLayersForced() {
      return this.forcedLayers;
   }

   @Inject(method = "aiStep", at = @At("HEAD"))
   public void updateJumpDelay(CallbackInfo callback) {
      Minecraft client = Minecraft.getInstance();
      if (efly.isToggled()
         && efly.modeSetting.getValue() == ElytraFlyModule.ModeChoice.BOUNCE
         && this.equals(client.player)
         && this.noJumpDelay > 2) {
         this.noJumpDelay = 2;
      } else if (noJumpDelayModule.isToggled()
         && this.equals(client.player)
         && !client.player.isFallFlying()) {
         this.noJumpDelay = 0;
      }
   }

   @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
   private void filterHasEffect(
      Holder effect, CallbackInfoReturnable<Boolean> callback
   ) {
      Minecraft client = Minecraft.getInstance();
      if (this.equals(client.player)) {
         StatusEffectQueryEvent event = new StatusEffectQueryEvent(effect);
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
            callback.setReturnValue(false);
         }
      }
   }

   @Inject(method = "getEffect", at = @At("HEAD"), cancellable = true)
   private void filterGetEffect(
      Holder effect, CallbackInfoReturnable<MobEffectInstance> callback
   ) {
      Minecraft client = Minecraft.getInstance();
      if (this.equals(client.player)) {
         StatusEffectQueryEvent event = new StatusEffectQueryEvent(effect);
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
            callback.setReturnValue(null);
         }
      }
   }

   @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", shift = Shift.AFTER))
   private void postAddEffect(
      MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> callback
   ) {
      Minecraft client = Minecraft.getInstance();
      if (ClientAccess.isLocalPlayer(this)
         || client.isLocalServer() && (Object)this instanceof ServerPlayer) {
         LivingEntityAddEffectEvent event = new LivingEntityAddEffectEvent(effect);
         ClientAccess.eventBus
            .post(event);
      }
   }

   @Inject(
      method = "jumpFromGround",
      at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/LivingEntity;getJumpPower()F", shift = Shift.AFTER),
      cancellable = true
   )
   private void handleJumpPower(
      CallbackInfo callback, @Local LocalFloatRef jumpPower
   ) {
      if (ClientAccess.isLocalPlayer(this)) {
         LivingEntityJumpFromGroundEvent event = new LivingEntityJumpFromGroundEvent(jumpPower.get());
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.cancel();
         }

         jumpPower.set(event.getJumpPower());
      }
   }

   @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "CONSTANT", args = "floatValue=1.0E-5"))
   private float modifyJumpThreshold(float originalThreshold) {
      return highJumpModule.isToggled() ? -1.0F : originalThreshold;
   }

   @ModifyExpressionValue(method = "handleRelativeFrictionAndCalculateMovement", at = @At(value = "CONSTANT", args = "doubleValue=0.2"))
   private double modifyClimbSpeed(
      double originalSpeed, @Local(ordinal = 1) Vec3 movement
   ) {
      if (fastClimbModule.canFastClimb()) {
         return fastClimbModule.speedSetting
               .isAtMinimum()
            ? movement.y
            : (fastClimbModule.speedSetting.getValue())
               .floatValue();
      } else {
         return originalSpeed;
      }
   }

   /**
    * Mirrors the real-block portion of vanilla {@code LivingEntity.onClimbable()}
    * without going through the method itself — AntiClimb forces that method to
    * return false, which is exactly what Phase must ignore at the physics layer.
    */
   @Unique
   private boolean cnclient$isStandingOnClimbableBlock() {
      LivingEntity entity = (LivingEntity)(Object)this;
      Level level = entity.level();
      if (level == null) {
         return false;
      }
      BlockPos position = entity.blockPosition();
      if (level.getBlockState(position).is(BlockTags.CLIMBABLE)) {
         return true;
      }
      BlockState above = level.getBlockState(position.above());
      return above.getBlock() instanceof TrapDoorBlock
         && above.getValue(TrapDoorBlock.OPEN);
   }

   @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
   private void disableClimbablePhysics(CallbackInfoReturnable<Boolean> callback) {
      if (ClientAccess.isLocalPlayer(this)
         && velocityModule != null
         && velocityModule.isAntiClimbEnabled()) {
         callback.setReturnValue(false);
      }
   }

   @Inject(method = "handleOnClimbable", at = @At("HEAD"), cancellable = true)
   private void bypassClimbConstraints(
      Vec3 movement, CallbackInfoReturnable<Vec3> callback
   ) {
      if (ClientAccess.isLocalPlayer(this)
         && velocityModule != null
         && velocityModule.isAntiClimbPhaseEnabled()
         && this.cnclient$isStandingOnClimbableBlock()) {
         // Phase restores only the ladder grip that keeps climbing usable:
         // fall-distance safety, the downward-speed floor and the sneak hold.
         // The horizontal ±0.15 clamp is the exact vanilla limiter AntiClimb
         // exists to remove (it eats knockback and explosion velocity), so it
         // is deliberately NOT re-applied here.
         LivingEntity entity = (LivingEntity)(Object)this;
         entity.resetFallDistance();
         double climbY = Math.max(movement.y, -0.15D);
         if (climbY < 0.0D
            && !entity.getInBlockState().is(Blocks.SCAFFOLDING)
            && entity.isSuppressingSlidingDownLadder()
            && entity instanceof Player) {
            climbY = 0.0D;
         }
         callback.setReturnValue(new Vec3(movement.x, climbY, movement.z));
         return;
      }

      if (fastClimbModule.canFastClimb()
         && fastClimbModule.speedSetting
            .isAtMinimum()) {
         callback.setReturnValue(movement);
      }
   }

   /**
    * Restores the vanilla horizontal-collision climb boost (the 0.2 vertical
    * clamp) for Phase while the surrounding {@code onClimbable()} call keeps
    * returning false everywhere else.
    */
   @ModifyExpressionValue(
      method = "handleRelativeFrictionAndCalculateMovement",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onClimbable()Z")
   )
   private boolean restorePhaseClimbBoost(boolean originalClimbable) {
      if (ClientAccess.isLocalPlayer(this)
         && velocityModule != null
         && velocityModule.isAntiClimbPhaseEnabled()) {
         return originalClimbable || this.cnclient$isStandingOnClimbableBlock();
      }
      return originalClimbable;
   }

   @ModifyExpressionValue(
      method = "addAdditionalSaveData",
      at = {
         @At(value = "INVOKE", target = "Ljava/util/Map;isEmpty()Z"),
         @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityEquipment;isEmpty()Z")
      }
   )
   private boolean skipSidePlayerDataSave(
//#if MC_1_21_5
      boolean originalEmpty, @Local(argsOnly = true) CompoundTag output
   ) {
      return output.contains("cnclient_side_player") || originalEmpty;
//#else
      boolean originalEmpty, @Local(argsOnly = true) ValueOutput output
   ) {
      return output instanceof TagValueOutput tagOutput && tagOutput.buildResult().contains("cnclient_side_player") || originalEmpty;
//#endif
   }

   @Inject(
      method = "handleRelativeFrictionAndCalculateMovement",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", shift = Shift.BEFORE)
   )
   private void postVehicleMovementOnGround(
      Vec3 travelInput, float movementFactor, CallbackInfoReturnable<Vec3> callback
   ) {
      if (VehicleMoveEvent.isLocalPlayerVehicle(this)) {
         this.vehicleMoveEvent = new VehicleMoveEvent(this.getDeltaMovement());
         ClientAccess.eventBus
            .post(
               this.vehicleMoveEvent
            );
         Vec3Utils.setComponents(
            this.getDeltaMovement(),
            this.vehicleMoveEvent
               .getX(),
            this.vehicleMoveEvent
               .getY(),
            this.vehicleMoveEvent
               .getZ()
         );
      }
   }

   @Inject(
//#if MC_1_21_8
      method = "travelInFluid",
//#else
      method = {"travelInWater", "travelInLava"},
//#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", shift = Shift.BEFORE)
   )
   private void postVehicleMovementInFluid(
//#if MC_1_21_8
      Vec3 travelInput, CallbackInfo callback
//#else
      Vec3 travelInput, double movementFactor, boolean movementFlag, double verticalFactor, CallbackInfo callback
//#endif
   ) {
      if (VehicleMoveEvent.isLocalPlayerVehicle(this)) {
         this.vehicleMoveEvent = new VehicleMoveEvent(this.getDeltaMovement());
         ClientAccess.eventBus
            .post(
               this.vehicleMoveEvent
            );
         Vec3Utils.setComponents(
            this.getDeltaMovement(),
            this.vehicleMoveEvent
               .getX(),
            this.vehicleMoveEvent
               .getY(),
            this.vehicleMoveEvent
               .getZ()
         );
      }
   }

}
