package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.AnimationsModule;
import dev.tealaxdev.china.client.settings.options.AutoCrystalInstantChoice;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.EndCrystalState;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
   @Shadow
   @Final
   private static Identifier END_CRYSTAL_LOCATION;
   @Unique
   private static EndCrystal renderedCrystal;

   @ModifyArgs(method = "submit*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0))
   private void applyCrystalScale(Args arguments) {
      if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
         && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
         arguments.set(
            0,
            arguments.<Float>get(0)
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
         );
      }
   }

   @Redirect(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
   )
   private void selectCrystalRenderType(
      SubmitNodeCollector collector, Model model, Object modelState, PoseStack poses,
      Identifier texture, int packedLight, int packedOverlay, int color, CrumblingOverlay crumblingOverlay
   ) {
      RenderType renderType = model.renderType(texture);
      if (cnclient$EndCrystalRendererMixin$getChamsModule().isToggled()
            && cnclient$EndCrystalRendererMixin$getChamsModule().shouldRenderEntityInRange(
               renderedCrystal
            )
            && cnclient$EndCrystalRendererMixin$getChamsModule().xQZSetting.getValue()
            && !ClientContext.shaderRegistry.renderingIntoTarget) {
         renderType = ClientRenderTypes.armorCutoutNoCull(END_CRYSTAL_LOCATION);
      }
      collector.submitModel(
         model, modelState, poses, renderType,
         packedLight, packedOverlay, -1, null, color, crumblingOverlay
      );
   }

   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
   private void onCrystalRenderSubmit(
      EndCrystalRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
   ) {
      renderedCrystal = (EndCrystal)EntityRenderStateAccess.getEntity(
         renderState
      );
      if (renderedCrystal != null) {
         if (System.currentTimeMillis()
                  - ((EndCrystalState)renderedCrystal).getSpawnTime()
               > Math.max(
                  ClientContext.serverStateManager
                     .getLatencyMillis(),
                  50
               )
            && renderedCrystal.tickCount
               < 10
            && cnclient$EndCrystalRendererMixin$getAutoCrystalModule().isToggled()
            && (cnclient$EndCrystalRendererMixin$getAutoCrystalModule().instantSetting
                  .getValue())
               .isEnabled()
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            callback.cancel();
         }
      }
   }

   @Inject(method = "getY", at = @At("HEAD"), cancellable = true)
   private static void applyCrystalBobOffset(
      float age, CallbackInfoReturnable<Float> callback
   ) {
      if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
         && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
         float bobOffset = Mth.sin(age * 0.2F) / 2.0F + 0.5F;
         float floatFactor = 1.0F;
         if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
            && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
            floatFactor = cnclient$EndCrystalRendererMixin$getAnimationsModule().floatFactorSetting.getValue();
         }

         if (age < 10.0F
            && cnclient$EndCrystalRendererMixin$getAutoCrystalModule().isToggled()
            && cnclient$EndCrystalRendererMixin$getAnimationsModule().floatFactorSetting.getValue()
               != 0.0F
            && (cnclient$EndCrystalRendererMixin$getAutoCrystalModule().instantSetting
                  .getValue())
               .isEnabled()
            && renderedCrystal != null
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            floatFactor *= ((EndCrystalState)renderedCrystal).getSpawnTime() % 2L
                  == 0L
               ? 0.0F
               : 1.0F;
         }

         bobOffset = (bobOffset * bobOffset + bobOffset) * floatFactor;
         callback.cancel();
         callback.setReturnValue(bobOffset - 1.4F);
      }
   }
   @Unique
   private static AutoCrystalModule cnclient$EndCrystalRendererMixin$getAutoCrystalModule() {
      return ClientContext.getModule(AutoCrystalModule.class);
   }
   @Unique
   private static ChamsModule cnclient$EndCrystalRendererMixin$getChamsModule() {
      return ClientContext.getModule(ChamsModule.class);
   }
   @Unique
   private static AnimationsModule cnclient$EndCrystalRendererMixin$getAnimationsModule() {
      return ClientContext.getModule(AnimationsModule.class);
   }
}
