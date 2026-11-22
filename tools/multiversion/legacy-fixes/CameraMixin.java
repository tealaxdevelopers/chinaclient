package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import dev.tealaxdev.china.client.events.CameraSetupEvent;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.movement.EntityMotionAccess;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.ViewClipModule;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Final
   @Shadow
   private Vector3f forwards;
   @Final
   @Shadow
   private Vector3f up;
   @Final
   @Shadow
   private Vector3f left;
   @Shadow
   private Vec3 position;
   @Shadow
   private float eyeHeight;
   @Shadow
   private float eyeHeightOld;
   @Shadow
   private Entity entity;
   @Shadow
   @Final
   private EnvironmentAttributeProbe attributeProbe;
   @Shadow
   private Level level;

   @Shadow
   protected void setPosition(Vec3 position) {
   }

   @Shadow
   protected abstract void setRotation(float yaw, float pitch);

   @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
   private void applyViewClipAndFreeLookDistance(
      float originalDistance, CallbackInfoReturnable<Float> callback, @Local(argsOnly = true) LocalFloatRef distanceRef
   ) {
      if (cnclient$CameraMixin$getViewClip().isToggled()) {
         float cameraDistance = cnclient$CameraMixin$getViewClip().getCameraDistance();
         if (cnclient$CameraMixin$getFreelook().isScrollEnabled()) {
            cameraDistance += cnclient$CameraMixin$getFreelook().getCameraDistanceOffset();
            cameraDistance = Mth.clamp(cameraDistance, 1.0F, 20.0F);
         }

         callback.setReturnValue(cameraDistance);
         return;
      }
      if (cnclient$CameraMixin$getFreelook().isScrollEnabled()) {
         distanceRef.set(
            Mth.clamp(
               distanceRef.get()
                  + cnclient$CameraMixin$getFreelook().getCameraDistanceOffset(),
               1.0F,
               20.0F
            )
         );
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
   private void applyLegacySneakingCamera(CallbackInfo callback) {
      if (!cnclient$CameraMixin$getNoRenderModule().isToggled()
         || !cnclient$CameraMixin$getNoRenderModule().newSneakingSetting.getValue()
         || this.entity == null) {
         return;
      }
      callback.cancel();
      this.eyeHeightOld = this.eyeHeight;
      // EnvironmentAttributeProbe.tick dereferences the level (Level.getBiomeManager);
      // it is null before the first world is setup. Vanilla Camera.tick skips this
      // work when level is null.
      if (this.level == null) {
         return;
      }
      if (this.entity instanceof Player cameraPlayer) {
         if (cameraPlayer.hasPose(Pose.CROUCHING)) {
            this.eyeHeight = 1.54F;
         } else if (this.eyeHeight < 1.62F && cameraPlayer.hasPose(Pose.STANDING)) {
            float heightDifference = 1.62F - this.eyeHeight;
            heightDifference *= 0.4F;
            this.eyeHeight = 1.62F - heightDifference;
         } else {
            this.eyeHeight = this.eyeHeight + (this.entity.getEyeHeight() - this.eyeHeight) * 0.5F;
         }
      }

      this.attributeProbe.tick(this.level, this.position);
   }

   @Inject(method = "move", at = @At("HEAD"), cancellable = true)
   private void applySmoothViewClipMove(float forward, float vertical, float sideways, CallbackInfo callback) {
      if (cnclient$CameraMixin$getViewClip().isToggled()
         && cnclient$CameraMixin$getViewClip().smoothSetting.getValue()) {
         double offsetX = (double)this.forwards.x() * forward + (double)this.up.x() * vertical + (double)this.left.x() * sideways;
         double offsetY = (double)this.forwards.y() * forward + (double)this.up.y() * vertical + (double)this.left.y() * sideways;
         double offsetZ = (double)this.forwards.z() * forward + (double)this.up.z() * vertical + (double)this.left.z() * sideways;
         float blend = cnclient$CameraMixin$getViewClip().clipAnimation.updateAndGet();
         this.setPosition(new Vec3(this.position.x + offsetX * blend, this.position.y + offsetY * blend, this.position.z + offsetZ * blend));
         callback.cancel();
      }
   }

   @ModifyArgs(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
   private void modifySetupPosition(
      Args args, @Local(argsOnly = true) Entity entity, @Local(argsOnly = true) float partialTick
   ) {
      CameraSetupEvent event = new CameraSetupEvent(
         entity,
         partialTick,
         args.<Double>get(0),
         args.<Double>get(1),
         args.<Double>get(2)
      );
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         args.set(0, event.getPosition().x);
         args.set(1, event.getPosition().y);
         args.set(2, event.getPosition().z);
      }
   }

   @ModifyArgs(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
   private void applyCameraSetupRotations(Args arguments) {
      if (cnclient$CameraMixin$getElytrafly().isToggled()
         && cnclient$CameraMixin$getElytrafly().modeSetting.getValue() == ElytraFlyModule.ModeChoice.BOUNCE
         && cnclient$CameraMixin$getElytrafly().pitchLockSetting.getValue()
         && !cnclient$CameraMixin$getElytrafly().silentSetting.getValue()) {
         arguments.set(1, cnclient$CameraMixin$getElytrafly().pitchSetting.getValue());
      }

      float partialTick = RenderUtils.getPartialTick();
      if (cnclient$CameraMixin$getFreecam().isToggled()) {
         arguments.set(0, (float)cnclient$CameraMixin$getFreecam().getInterpolatedYaw(partialTick));
         arguments.set(1, (float)cnclient$CameraMixin$getFreecam().getInterpolatedPitch(partialTick));
      }
   }

   @Inject(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 1, shift = Shift.AFTER))
   public void applyFreeLookRotation(
      Level level, Entity cameraEntity, boolean detached, boolean mirrored, float partialTick, CallbackInfo callback
   ) {
      if (!cnclient$CameraMixin$getFreecam().isToggled()
         && cnclient$CameraMixin$getFreelook().isToggled()
         && cameraEntity instanceof EntityMotionAccess motionAccess) {
         this.setRotation(motionAccess.getCameraYaw(), motionAccess.getCameraPitch());
      }
   }

   @Unique
   private static ViewClipModule cnclient$CameraMixin$getViewClip() {
      return ClientContext.getModule(ViewClipModule.class);
   }

   @Unique
   private static NoRenderModule cnclient$CameraMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }

   @Unique
   private static ElytraFlyModule cnclient$CameraMixin$getElytrafly() {
      return ClientContext.getModule(ElytraFlyModule.class);
   }

   @Unique
   private static FreecamModule cnclient$CameraMixin$getFreecam() {
      return ClientContext.getModule(FreecamModule.class);
   }

   @Unique
   private static FreeLookModule cnclient$CameraMixin$getFreelook() {
      return ClientContext.getModule(FreeLookModule.class);
   }
}
