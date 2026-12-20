package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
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
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import dev.tealaxdev.china.client.modules.render.ZoomModule;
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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Unique
   private float cnclient$alignPartialTick;

   @Inject(method = "alignWithEntity(F)V", at = @At("HEAD"))
   private void captureAlignPartialTick(float partialTick, CallbackInfo callback) {
      this.cnclient$alignPartialTick = partialTick;
   }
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

   @Shadow
   private void tickFov() {
   }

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
      if (!cnclient$CameraMixin$getNoRenderModule().isToggled() || !cnclient$CameraMixin$getNoRenderModule().newSneakingSetting.getValue() || this.entity == null || this.level == null) {
         return;
      }
      callback.cancel();
      this.eyeHeightOld = this.eyeHeight;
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
      // Vanilla Camera.tick() calls tickFov() unconditionally (outside its
      // level/entity guard); cancelling the whole tick used to freeze
      // fovModifier/oldFovModifier while the legacy sneaking camera was on.
      this.tickFov();
   }

   @Inject(method = "move", at = @At("HEAD"), cancellable = true)
   private void applySmoothViewClipMove(float forward, float vertical, float sideways, CallbackInfo callback) {
      if (cnclient$CameraMixin$getViewClip().isToggled() && cnclient$CameraMixin$getViewClip().smoothSetting.getValue()) {
         double offsetX = (double)this.forwards.x() * forward + (double)this.up.x() * vertical + (double)this.left.x() * sideways;
         double offsetY = (double)this.forwards.y() * forward + (double)this.up.y() * vertical + (double)this.left.y() * sideways;
         double offsetZ = (double)this.forwards.z() * forward + (double)this.up.z() * vertical + (double)this.left.z() * sideways;
         float blend = cnclient$CameraMixin$getViewClip().clipAnimation.updateAndGet();
         this.setPosition(new Vec3(this.position.x + offsetX * blend, this.position.y + offsetY * blend, this.position.z + offsetZ * blend));
         callback.cancel();
      }
   }

   @ModifyArgs(method = "alignWithEntity(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"))
   private void modifySetupPosition(
      Args args
   ) {
      // MC 26.1.2: Camera.setup(...) se fusiono en alignWithEntity(F); la
      // entidad es el campo this.entity (ya no es argumento) y el partial tick
      // es el ARGUMENTO del metodo (capturado en captureAlignPartialTick):
      // usar RenderUtils.getPartialTick() aca quedaba un frame atras.
      CameraSetupEvent event = new CameraSetupEvent(
         this.entity,
         this.cnclient$alignPartialTick,
         args.<Double>get(0),
         args.<Double>get(1),
         args.<Double>get(2)
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         args.set(0, event.getPosition().x);
         args.set(1, event.getPosition().y);
         args.set(
            2,
            event.getPosition().z
         );
      }
   }

   @ModifyArgs(method = "alignWithEntity(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
   private void applyCameraSetupRotations(Args arguments) {
      if (cnclient$CameraMixin$getElytrafly().isToggled()
         && cnclient$CameraMixin$getElytrafly().modeSetting.getValue() == ElytraFlyModule.ModeChoice.BOUNCE
         && cnclient$CameraMixin$getElytrafly().pitchLockSetting.getValue()
         && !cnclient$CameraMixin$getElytrafly().silentSetting.getValue()) {
         arguments.set(1, cnclient$CameraMixin$getElytrafly().pitchSetting.getValue());
      }

      // 26.1.2: the alignWithEntity(F) argument captured at HEAD - RenderUtils
      // is one frame behind here, same reason as in modifySetupPosition above.
      float partialTick = this.cnclient$alignPartialTick;
      if (cnclient$CameraMixin$getFreecam().isToggled()) {
         arguments.set(
            0,
            (float)cnclient$CameraMixin$getFreecam().getInterpolatedYaw(partialTick)
         );
         arguments.set(
            1,
            (float)cnclient$CameraMixin$getFreecam().getInterpolatedPitch(partialTick)
         );
      }
   }

   @Inject(method = "alignWithEntity(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 1, shift = Shift.AFTER))
   public void applyFreeLookRotation(
      float partialTick, CallbackInfo callback
   ) {
      if (!cnclient$CameraMixin$getFreecam().isToggled() && cnclient$CameraMixin$getFreelook().isToggled() && this.entity instanceof EntityMotionAccess motionAccess) {
         this.setRotation(motionAccess.getCameraYaw(), motionAccess.getCameraPitch());
      }
   }

   /**
    * MC 26.1.2: migrado desde GameRendererMixin (applyZoomAndViewModelFov).
    * El FOV de manos/HUD-3D sigue un call-site useFovSetting=false en 1.21.11
    * (proyeccion de manos de GameRenderer.render); en 26.1.2 ese valor es
    * Camera.hudFov, calculado por calculateHudFov y consumido por la
    * proyeccion de manos de renderLevel y por extractRenderState.
    */
   @ModifyReturnValue(method = "calculateHudFov(F)F", at = @At("RETURN"))
   private float applyHandZoomAndViewModelFov(float originalFov) {
      float zoomScale = 1.0F - cnclient$CameraMixin$getZoom().getZoomBlend();
      return cnclient$CameraMixin$getViewmodel().isToggled() && cnclient$CameraMixin$getViewmodel().viewModelFovSetting.getValue()
         ? (cnclient$CameraMixin$getViewmodel().fovAmountSetting.getValue()).intValue() * zoomScale
         : originalFov * zoomScale;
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
   @Unique
   private static ZoomModule cnclient$CameraMixin$getZoom() {
      return ClientContext.getModule(ZoomModule.class);
   }
   @Unique
   private static ViewModelModule cnclient$CameraMixin$getViewmodel() {
      return ClientContext.getModule(ViewModelModule.class);
   }
}
