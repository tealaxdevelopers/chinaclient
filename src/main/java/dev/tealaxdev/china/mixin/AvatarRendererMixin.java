//#if MC_1_21_8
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
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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
   private static final AnimationsModule avatarAnimationsModule = ClientContext.getModule(AnimationsModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final ElytraFlyModule elytraFlyModule = ClientContext.getModule(ElytraFlyModule.class);
   @Unique
   AbstractClientPlayer cachedScalingPlayer;

   public AvatarRendererMixin(Context context, PlayerModel playerModel, float shadowRadius) {
      super(context, playerModel, shadowRadius);
   }

   @Inject(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
   private void applyRemotePlayerSneakOffset(
      AvatarRenderState renderState, CallbackInfoReturnable<Vec3> callback
   ) {
      if (avatarAnimationsModule.isSneakingAnimationEnabled()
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

   @ModifyArgs(method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
   private void applyPlayerScaleAndSneakState(
      Args arguments, @Local(argsOnly = true) AvatarRenderState renderState
   ) {
      if (avatarAnimationsModule.isToggled()
         && avatarAnimationsModule.isPlayerScalingEnabled()
         && this.cachedScalingPlayer != Minecraft.getInstance().player) {
         arguments.set(
            0,
            arguments.<Float>get(0)
               * avatarAnimationsModule.playerScaleSetting.getValue()
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
               * avatarAnimationsModule.playerScaleSetting.getValue()
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
               * avatarAnimationsModule.playerScaleSetting.getValue()
         );
      }

      if (avatarAnimationsModule.isSneakingAnimationEnabled()
         && !ClientAccess.isLocalPlayer(
            this.cachedScalingPlayer
         )) {
         renderState.isCrouching = true;
         renderState.isDiscrete = true;
      }
   }

   @ModifyArgs(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
   private void applySilentElytraPitch(Args arguments) {
      if (elytraFlyModule.isToggled()) {
         if (elytraFlyModule.modeSetting.getValue()
               == ElytraFlyModule.ModeChoice.BOUNCE
            && elytraFlyModule.canStartFlightFromJump()
            && elytraFlyModule.pitchLockSetting.getValue()
            && elytraFlyModule.silentSetting.getValue()) {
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
      return noRenderModule.isToggled()
            && noRenderModule.handsSetting.getValue()
            && ClientContext.shaderRegistry != null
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
      return noRenderModule.getHandOpacity()
            != 1.0F
         ? ClientRenderTypes.entitySolid(texture)
         : originalType;
   }

   @Inject(method = "renderNameTag(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
   private void onAvatarNameTag(
      AvatarRenderState renderState, Component nameTag, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      if (ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget) {
         callback.cancel();
         return;
      }

      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      NameTagRenderEvent event = new NameTagRenderEvent(poses, entity);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Override
   protected float getShadowRadius(EntityRenderState renderState) {
      return super.getShadowRadius((LivingEntityRenderState)renderState);
   }
}
//#else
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
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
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
//#if MC_1_21_11
   private static final AnimationsModule avatarAnimationsModule = ClientContext.getModule(AnimationsModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
   private static final ElytraFlyModule elytraFlyModule = ClientContext.getModule(ElytraFlyModule.class);
//#else
//#endif
   @Unique
   AbstractClientPlayer cachedScalingPlayer;

   public AvatarRendererMixin(Context context, PlayerModel playerModel, float shadowRadius) {
      super(context, playerModel, shadowRadius);
   }

   @Inject(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
   private void applyRemotePlayerSneakOffset(
      AvatarRenderState renderState, CallbackInfoReturnable<Vec3> callback
   ) {
//#if MC_1_21_11
      if (avatarAnimationsModule.isSneakingAnimationEnabled()
//#else
      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isSneakingAnimationEnabled()
//#endif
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

   @ModifyArgs(method = "scale(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
   private void applyPlayerScaleAndSneakState(
      Args arguments, @Local(argsOnly = true) AvatarRenderState renderState
   ) {
//#if MC_1_21_11
      if (avatarAnimationsModule.isToggled()
         && avatarAnimationsModule.isPlayerScalingEnabled()
//#else
      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isToggled()
         && cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isPlayerScalingEnabled()
//#endif
         && this.cachedScalingPlayer != Minecraft.getInstance().player) {
         arguments.set(
            0,
            arguments.<Float>get(0)
//#if MC_1_21_11
               * avatarAnimationsModule.playerScaleSetting.getValue()
//#else
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
//#endif
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
//#if MC_1_21_11
               * avatarAnimationsModule.playerScaleSetting.getValue()
//#else
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
//#endif
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
//#if MC_1_21_11
               * avatarAnimationsModule.playerScaleSetting.getValue()
//#else
               * cnclient$AvatarRendererMixin$getAvatarAnimationsModule().playerScaleSetting.getValue()
//#endif
         );
      }

//#if MC_1_21_11
      if (avatarAnimationsModule.isSneakingAnimationEnabled()
//#else
      if (cnclient$AvatarRendererMixin$getAvatarAnimationsModule().isSneakingAnimationEnabled()
//#endif
         && !ClientAccess.isLocalPlayer(
            this.cachedScalingPlayer
         )) {
         renderState.isCrouching = true;
         renderState.isDiscrete = true;
      }
   }

   // ordinal = 0 pins the fall-flying pitch mulPose: setupRotations also applies a
   // flying-yaw mulPose (and a swim pitch one) in other branches, and rewriting
   // every match replaced the yaw rotation with a second X rotation.
   @ModifyArgs(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V", ordinal = 0))
   private void applySilentElytraPitch(Args arguments) {
//#if MC_1_21_11
      if (elytraFlyModule.isToggled()) {
         if (elytraFlyModule.modeSetting.getValue()
//#else
      if (cnclient$AvatarRendererMixin$getElytraFlyModule().isToggled()) {
         if (cnclient$AvatarRendererMixin$getElytraFlyModule().modeSetting.getValue()
//#endif
               == ElytraFlyModule.ModeChoice.BOUNCE
//#if MC_1_21_11
            && elytraFlyModule.canStartFlightFromJump()
            && elytraFlyModule.pitchLockSetting.getValue()
            && elytraFlyModule.silentSetting.getValue()) {
//#else
            && cnclient$AvatarRendererMixin$getElytraFlyModule().canStartFlightFromJump()
            && cnclient$AvatarRendererMixin$getElytraFlyModule().pitchLockSetting.getValue()
            && cnclient$AvatarRendererMixin$getElytraFlyModule().silentSetting.getValue()) {
//#endif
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
//#if MC_1_21_11
      return noRenderModule.isToggled()
            && noRenderModule.handsSetting.getValue()
//#else
      return cnclient$AvatarRendererMixin$getNoRenderModule().isToggled()
            && cnclient$AvatarRendererMixin$getNoRenderModule().handsSetting.getValue()
//#endif
            && ClientContext.shaderRegistry != null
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
//#if MC_1_21_11
      return noRenderModule.getHandOpacity()
//#else
      return cnclient$AvatarRendererMixin$getNoRenderModule().getHandOpacity()
//#endif
            != 1.0F
         ? ClientRenderTypes.entitySolid(texture)
         : originalType;
   }

//#if MC_1_21_11
   @Inject(method = "submitNameTag(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
   private void onAvatarNameTag(
      AvatarRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
//#else

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void suppressAvatarVanillaNameTag(
      Entity entity, EntityRenderState renderState, float partialTick, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget) {
         callback.cancel();
         return;
//#else
      boolean hide = ClientContext.shaderRegistry != null && ClientContext.shaderRegistry.renderingIntoTarget;
      if (!hide) {
         NameTagRenderEvent event = new NameTagRenderEvent(null, entity);
         ClientAccess.eventBus.post(event);
         hide = event.isCancelled();
//#endif
      }

//#if MC_1_21_11
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      NameTagRenderEvent event = new NameTagRenderEvent(poses, entity);
      ClientAccess.eventBus.post(event);
      if (event.isCancelled()) {
         callback.cancel();
//#else
      if (hide) {
         renderState.nameTag = null;
//#endif
      }
   }

   @Override
   protected float getShadowRadius(EntityRenderState renderState) {
      return super.getShadowRadius((LivingEntityRenderState)renderState);
   }
//#if MC_1_21_11
//#else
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
//#endif
}
//#endif
