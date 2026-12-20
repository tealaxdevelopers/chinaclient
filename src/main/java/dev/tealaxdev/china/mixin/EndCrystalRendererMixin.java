//#if MC_1_21_8
package dev.tealaxdev.china.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.AnimationsModule;
import dev.tealaxdev.china.client.settings.options.AutoCrystalInstantChoice;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.EndCrystalState;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
   private static final AutoCrystalModule autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   private static final AnimationsModule animationsModule = ClientContext.getModule(AnimationsModule.class);
   @Shadow
   @Final
   private static Identifier END_CRYSTAL_LOCATION;
   @Unique
   private static EndCrystal renderedCrystal;

   @ModifyArgs(method = "render*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0))
   private void applyCrystalScale(Args arguments) {
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
         arguments.set(
            0,
            arguments.<Float>get(0)
               * animationsModule.crystalScaleSetting.getValue()
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
               * animationsModule.crystalScaleSetting.getValue()
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
               * animationsModule.crystalScaleSetting.getValue()
         );
      }
   }

   @ModifyExpressionValue(method = "render(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EndCrystalRenderer;RENDER_TYPE:Lnet/minecraft/client/renderer/RenderType;"))
   private RenderType selectCrystalRenderType(RenderType originalType) {
      return chamsModule.isToggled()
            && chamsModule.shouldRenderEntityInRange(
               renderedCrystal
            )
            && chamsModule.xQZSetting.getValue()
            && (ClientContext.shaderRegistry == null || !ClientContext.shaderRegistry.renderingIntoTarget)
         ? ClientRenderTypes.armorCutoutNoCull(END_CRYSTAL_LOCATION)
         : originalType;
   }

   @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
   private void onCrystalRenderSubmit(
      EndCrystalRenderState renderState, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      renderedCrystal = (EndCrystal)EntityRenderStateAccess.getEntity(
         renderState
      );
      if (renderedCrystal != null) {
         if (System.currentTimeMillis()
                  - ((EndCrystalState)renderedCrystal).getSpawnTime()
               > Math.max(
                  ClientContext.serverStateManager != null
                     ? ClientContext.serverStateManager.getLatencyMillis()
                     : 0,
                  50
               )
            && renderedCrystal.tickCount
               < 10
            && autoCrystalModule.isToggled()
            && (autoCrystalModule.instantSetting
                  .getValue())
               .isEnabled()
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            // Drop the crystal reference before skipping the render so it (and
            // through it the whole ClientLevel) is not kept reachable when the
            // render is cancelled.
            renderedCrystal = null;
            callback.cancel();
         }
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("RETURN"))
   private void clearRenderedCrystal(
      EndCrystalRenderState renderState, PoseStack poses, MultiBufferSource collector, int packedLight, CallbackInfo callback
   ) {
      // Never keep the last crystal (and through it the whole ClientLevel)
      // reachable after the render or a disconnect.
      renderedCrystal = null;
   }

   @Inject(method = "getY", at = @At("HEAD"), cancellable = true)
   private static void applyCrystalBobOffset(
      float age, CallbackInfoReturnable<Float> callback
   ) {
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
         float bobOffset = Mth.sin(age * 0.2F) / 2.0F + 0.5F;
         float floatFactor = 1.0F;
         if (animationsModule.isToggled()
            && animationsModule.crystalsSetting.getValue()) {
            floatFactor = animationsModule.floatFactorSetting.getValue();
         }

         if (age < 10.0F
            && autoCrystalModule.isToggled()
            && animationsModule.floatFactorSetting.getValue()
               != 0.0F
            && (autoCrystalModule.instantSetting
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
}
//#else
package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//#else
//#endif
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.modules.render.AnimationsModule;
import dev.tealaxdev.china.client.settings.options.AutoCrystalInstantChoice;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.EndCrystalState;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
//#if MC_1_21_11
//#else
import net.minecraft.client.model.Model;
//#endif
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
//#endif
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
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
//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.injection.Redirect;
//#endif
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
//#if MC_1_21_11
   private static final AutoCrystalModule autoCrystalModule = ClientContext.getModule(AutoCrystalModule.class);
   private static final ChamsModule chamsModule = ClientContext.getModule(ChamsModule.class);
   private static final AnimationsModule animationsModule = ClientContext.getModule(AnimationsModule.class);
//#else
//#endif
   @Shadow
   @Final
   private static Identifier END_CRYSTAL_LOCATION;
   @Unique
   private static EndCrystal renderedCrystal;

   @ModifyArgs(method = "submit*", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", ordinal = 0))
   private void applyCrystalScale(Args arguments) {
//#if MC_1_21_11
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
//#else
      if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
         && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
//#endif
         arguments.set(
            0,
            arguments.<Float>get(0)
//#if MC_1_21_11
               * animationsModule.crystalScaleSetting.getValue()
//#else
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
//#endif
         );
         arguments.set(
            1,
            arguments.<Float>get(1)
//#if MC_1_21_11
               * animationsModule.crystalScaleSetting.getValue()
//#else
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
//#endif
         );
         arguments.set(
            2,
            arguments.<Float>get(2)
//#if MC_1_21_11
               * animationsModule.crystalScaleSetting.getValue()
//#else
               * cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalScaleSetting.getValue()
//#endif
         );
      }
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EndCrystalRenderer;RENDER_TYPE:Lnet/minecraft/client/renderer/rendertype/RenderType;"))
   private RenderType selectCrystalRenderType(RenderType originalType) {
      return chamsModule.isToggled()
            && chamsModule.shouldRenderEntityInRange(
//#else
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
//#endif
               renderedCrystal
            )
//#if MC_1_21_11
            && chamsModule.xQZSetting.getValue()
            && (ClientContext.shaderRegistry == null || !ClientContext.shaderRegistry.renderingIntoTarget)
         ? ClientRenderTypes.armorCutoutNoCull(END_CRYSTAL_LOCATION)
         : originalType;
//#else
            && cnclient$EndCrystalRendererMixin$getChamsModule().xQZSetting.getValue()
            && (ClientContext.shaderRegistry == null || !ClientContext.shaderRegistry.renderingIntoTarget)) {
         renderType = ClientRenderTypes.armorCutoutNoCull(END_CRYSTAL_LOCATION);
      }
      collector.submitModel(
         model, modelState, poses, renderType,
         packedLight, packedOverlay, -1, null, color, crumblingOverlay
      );
//#endif
   }

//#if MC_1_21_11
   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
//#endif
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
                  ClientContext.serverStateManager != null
                     ? ClientContext.serverStateManager.getLatencyMillis()
                     : 0,
                  50
               )
            && renderedCrystal.tickCount
               < 10
//#if MC_1_21_11
            && autoCrystalModule.isToggled()
            && (autoCrystalModule.instantSetting
//#else
            && cnclient$EndCrystalRendererMixin$getAutoCrystalModule().isToggled()
            && (cnclient$EndCrystalRendererMixin$getAutoCrystalModule().instantSetting
//#endif
                  .getValue())
               .isEnabled()
            && ((EndCrystalState)renderedCrystal).isClientAttacked()) {
            // Drop the crystal reference before skipping the render so it (and
            // through it the whole ClientLevel) is not kept reachable when the
            // submit is cancelled.
            renderedCrystal = null;
            callback.cancel();
         }
      }
   }

//#if MC_1_21_11
   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("RETURN"))
//#else
   @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("RETURN"))
//#endif
   private void clearRenderedCrystal(
      EndCrystalRenderState renderState, PoseStack poses, SubmitNodeCollector collector, CameraRenderState cameraState, CallbackInfo callback
   ) {
      // Never keep the last crystal (and through it the whole ClientLevel)
      // reachable after the render or a disconnect.
      renderedCrystal = null;
   }

   @Inject(method = "getY", at = @At("HEAD"), cancellable = true)
   private static void applyCrystalBobOffset(
      float age, CallbackInfoReturnable<Float> callback
   ) {
//#if MC_1_21_11
      if (animationsModule.isToggled()
         && animationsModule.crystalsSetting.getValue()) {
//#else
      if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
         && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
//#endif
         float bobOffset = Mth.sin(age * 0.2F) / 2.0F + 0.5F;
         float floatFactor = 1.0F;
//#if MC_1_21_11
         if (animationsModule.isToggled()
            && animationsModule.crystalsSetting.getValue()) {
            floatFactor = animationsModule.floatFactorSetting.getValue();
//#else
         if (cnclient$EndCrystalRendererMixin$getAnimationsModule().isToggled()
            && cnclient$EndCrystalRendererMixin$getAnimationsModule().crystalsSetting.getValue()) {
            floatFactor = cnclient$EndCrystalRendererMixin$getAnimationsModule().floatFactorSetting.getValue();
//#endif
         }

         if (age < 10.0F
//#if MC_1_21_11
            && autoCrystalModule.isToggled()
            && animationsModule.floatFactorSetting.getValue()
//#else
            && cnclient$EndCrystalRendererMixin$getAutoCrystalModule().isToggled()
            && cnclient$EndCrystalRendererMixin$getAnimationsModule().floatFactorSetting.getValue()
//#endif
               != 0.0F
//#if MC_1_21_11
            && (autoCrystalModule.instantSetting
//#else
            && (cnclient$EndCrystalRendererMixin$getAutoCrystalModule().instantSetting
//#endif
                  .getValue())
               .isEnabled()
            // getY is also called from EnderDragonRenderer for crystal beams,
            // where no crystal was bound to a render state yet.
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
//#if MC_1_21_11
//#else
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
//#endif
}
//#endif
