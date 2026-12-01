package dev.tealaxdev.china.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import java.awt.Color;
import net.minecraft.client.model.Model;
//#if MC_1_21_8
import net.minecraft.client.renderer.MultiBufferSource;
//#else
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
   @Unique
   private LayerType currentLayerType;

   //#if MC_1_21_8
   @Inject(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V",
      at = @At("HEAD")
   )
   private void captureEquipmentLayerType(
      LayerType layerType, ResourceKey<EquipmentAsset> assetId, Model model, ItemStack stack,
      PoseStack poses, MultiBufferSource buffers, int packedLight, @Nullable Identifier texture, CallbackInfo callback
   //#else
   @Inject(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      at = @At("HEAD")
   )
   private <S> void captureEquipmentLayerType(
      LayerType layerType,
      ResourceKey<EquipmentAsset> assetId,
      Model<? super S> model,
      S modelState,
      ItemStack stack,
      PoseStack poses,
      SubmitNodeCollector collector,
      int packedLight,
      @Nullable Identifier texture,
      int ignoredLayerInt1,
      int ignoredLayerInt2,
      CallbackInfo callback
   //#endif
   ) {
      this.currentLayerType = layerType;
   }

   //#if MC_1_21_8
   @ModifyArgs(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V")
   )
   //#else
   @ModifyArgs(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
      )
   )
   //#endif
   private void applyEquipmentSubmissionOpacity(Args arguments) {
      if (cnclient$EquipmentLayerRendererMixin$getNoRenderModule() == null
         || !cnclient$EquipmentLayerRendererMixin$getNoRenderModule().isToggled()
         || this.isNonHumanoidEquipmentLayer()) {
         return;
      }
      //#if MC_1_21_8
      Color originalColor = new Color(arguments.<Integer>get(4));
      //#else
      Color originalColor = new Color(
         arguments.<Integer>get(6)
      );
      //#endif
      float opacity = cnclient$EquipmentLayerRendererMixin$getNoRenderModule().getArmorOpacity()
         * cnclient$EquipmentLayerRendererMixin$getNoRenderModule().getEntityAlpha();
      //#if MC_1_21_8
      arguments.set(4, ColorUtils.withAlpha(originalColor, opacity).hashCode());
      //#else
      arguments.set(
         6,
         ColorUtils.withAlpha(originalColor, opacity).hashCode()
      );
      //#endif
   }

   @ModifyExpressionValue(
      //#if MC_1_21_8
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V",
      //#else
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      //#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
   )
   private RenderType applyEquipmentColorOpacity(
      RenderType originalType, @Local(ordinal = 1) Identifier texture
   ) {
      if (cnclient$EquipmentLayerRendererMixin$getNoRenderModule() == null
         || !cnclient$EquipmentLayerRendererMixin$getNoRenderModule().isToggled()
         || this.isNonHumanoidEquipmentLayer()) {
         return originalType;
      }

      float opacity = cnclient$EquipmentLayerRendererMixin$getNoRenderModule().getArmorOpacity()
         * cnclient$EquipmentLayerRendererMixin$getNoRenderModule().getEntityAlpha();
      return opacity == 1.0F ? originalType : RenderTypes.entityTranslucent(texture);
   }

   @ModifyExpressionValue(
      //#if MC_1_21_8
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V",
      //#else
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      //#endif
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
   )
   private Object suppressArmorTrim(Object originalTrim) {
      return cnclient$EquipmentLayerRendererMixin$getNoRenderModule() != null
            && cnclient$EquipmentLayerRendererMixin$getNoRenderModule().isToggled()
            && cnclient$EquipmentLayerRendererMixin$getNoRenderModule().armorTrimSetting.getValue()
         ? null
         : originalTrim;
   }

   @Unique
   private boolean isNonHumanoidEquipmentLayer() {
      return this.currentLayerType == null
         ? false
         : this.currentLayerType != LayerType.HUMANOID
            && this.currentLayerType != LayerType.HUMANOID_LEGGINGS;
   }
   @Unique
   private static NoRenderModule cnclient$EquipmentLayerRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
