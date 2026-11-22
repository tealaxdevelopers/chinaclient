package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.utils.math.MathConstants;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.tealaxdev.china.client.modules.render.AnimationsModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.events.NameTagRenderEvent;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin extends LivingEntityRenderer {
   @Unique
   AbstractClientPlayer cachedScalingPlayer;

   public AvatarRendererMixin(Context context, PlayerModel playerModel, float shadowRadius) {
      super(context, playerModel, shadowRadius);
   }

   @Inject(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
   private void applyRemotePlayerSneakOffset(
      AvatarRenderState renderState, CallbackInfoReturnable<Vec3> callback
   ) {
      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isSneakingAnimationEnabled()
         && !ClientAccess.isLocalPlayer(
            EntityRenderStateAccess.getEntity(renderState)
         )) {
         callback.setReturnValue(new Vec3(0.0, renderState.scale * -2.0F / 16.0, 0.0));
      }
   }

   @Inject(method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At("HEAD"))
   private void captureScalingPlayer(
      AvatarRenderState renderState, PoseStack poses, CallbackInfo callback
   ) {
      if (EntityRenderStateAccess.getEntity(renderState) instanceof AbstractClientPlayer scalingPlayer) {
         this.cachedScalingPlayer = scalingPlayer;
      }
   }

   @ModifyArgs(method = "scale", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
   private void applyPlayerScaleAndSneakState(
      Args arguments, @Local(argsOnly = true) AvatarRenderState renderState
   ) {
      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isToggled()
         && cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isPlayerScalingEnabled()
         && this.cachedScalingPlayer != Minecraft.getInstance().player) {
         arguments.set(
            0,
            arguments.<Float>get(0)
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
         );
      }

      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isSneakingAnimationEnabled()
         && !ClientAccess.isLocalPlayer(
            this.cachedScalingPlayer
         )) {
         renderState.isCrouching = true;
         renderState.isDiscrete = true;
      }
   }

   @ModifyArgs(method = "setupRotations", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
   private void applySilentElytraPitch(Args arguments) {
      if (cnclient$AvatarRendererMixin$getElytraFlyModule().isToggled()) {
         if (cnclient$AvatarRendererMixin$getElytraFlyModule().modeSetting.getValue()
               == ElytraFlyModule.ModeChoice.BOUNCE
            && cnclient$AvatarRendererMixin$getElytraFlyModule().canStartFlightFromJump()
            && cnclient$AvatarRendererMixin$getElytraFlyModule().pitchLockSetting.getValue()
            && cnclient$AvatarRendererMixin$getElytraFlyModule().silentSetting.getValue()) {
            arguments.set(
               0,
               Axis.XP
                  .rotationDegrees(-MathConstants.FORTY_FIVE_DEGREES)
            );
         }
      }
   }

   @ModifyExpressionValue(
      method = "renderHand",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityTranslucent(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
   )
   private RenderType applyAvatarHandShaderType(
      RenderType originalType, @Local(argsOnly = true) Identifier texture
   ) {
      return cnclient$AvatarRendererMixin$getNoRenderModule().isToggled()
            && cnclient$AvatarRendererMixin$getNoRenderModule().handsSetting.getValue()
            && ClientContext.shaderRegistry.renderingIntoTarget
         ? RenderTypes.entitySolid(texture)
         : originalType;
   }

   @ModifyExpressionValue(
      method = "renderHand",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityTranslucent(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
   )
   private RenderType applyAvatarHandOpacity(
      RenderType originalType, @Local(argsOnly = true) Identifier texture
   ) {
      return cnclient$AvatarRendererMixin$getNoRenderModule().getHandOpacity()
            != 1.0F
         ? ClientRenderTypes.entitySolid(texture)
         : originalType;
   }


   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void suppressAvatarVanillaNameTag(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
   ) {
      boolean hide = ClientContext.shaderRegistry.renderingIntoTarget;
      if (!hide) {
         NameTagRenderEvent event = new NameTagRenderEvent(null, entity);
         ClientAccess.eventBus.post(event);
         hide = event.isCancelled();
      }

      if (hide) {
         renderState.nameTag = null;
      }
   }

   @Override
   protected float getShadowRadius(EntityRenderState renderState) {
      return super.getShadowRadius((LivingEntityRenderState)renderState);
   }
   @Unique
   private static AnimationsModule cnclient$AvatarRendererMixin$getAvatarAnimationsModule() {
      return ClientContext.getModule(AnimationsModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$AvatarRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
   @Unique
   private static ElytraFlyModule cnclient$AvatarRendererMixin$getElytraFlyModule() {
      return ClientContext.getModule(ElytraFlyModule.class);
   }
}
