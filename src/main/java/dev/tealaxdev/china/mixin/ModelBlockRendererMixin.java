package dev.tealaxdev.china.mixin;

//#if MC_1_21_11
//#else
import org.spongepowered.asm.mixin.Unique;
//#endif
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.XrayModule;
//#if MC_1_21_11
import java.util.List;
//#else
import net.minecraft.client.renderer.block.BlockQuadOutput;
//#endif
import net.minecraft.client.renderer.block.ModelBlockRenderer;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
//#endif
import net.minecraft.core.BlockPos;
//#if MC_1_21_11
import net.minecraft.world.level.BlockAndTintGetter;
//#else
import net.minecraft.client.renderer.block.BlockAndTintGetter;
//#endif
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
//#if MC_1_21_11
   private static final XrayModule xrayModule = ClientContext.getModule(XrayModule.class);
   private static final NoRenderModule noRenderModule = ClientContext.getModule(NoRenderModule.class);
//#else
//#endif

//#if MC_1_21_11
   @Inject(method = {"tesselateWithAO", "tesselateWithoutAO"}, at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
//#endif
   private void suppressHiddenBlockEntityMesh(
//#if MC_1_21_11
      BlockAndTintGetter level, List parts, BlockState blockState, BlockPos blockPos, PoseStack poses, VertexConsumer vertices, boolean checkSides, int packedOverlay, CallbackInfo callback
//#else
      BlockQuadOutput output,
      float quadOriginX,
      float quadOriginY,
      float quadOriginZ,
      BlockAndTintGetter level,
      BlockPos blockPos,
      BlockState blockState,
      BlockStateModel blockStateModel,
      long seed,
      CallbackInfo callback
//#endif
   ) {
      if (XrayModule.getInstance()
            .isToggled()
         && !XrayModule.getInstance()
            .shouldRenderBlock(
               blockPos,
               blockState.getBlock()
            )
         && XrayModule.getInstance()
            .shouldHideUnselectedBlocks()) {
         callback.cancel();
      } else {
//#if MC_1_21_11
         if (noRenderModule.shouldHideBlockEntity(blockState)) {
//#else
         if (cnclient$ModelBlockRendererMixin$getNoRenderModule().shouldHideBlockEntity(blockState)) {
//#endif
            callback.cancel();
         }
      }
   }

//#if MC_1_21_11
   @ModifyArgs(
      method = "putQuadData",
//#if MC_1_21_8
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[IIZ)V")
//#else
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[II)V")
//#endif
   )
   private void applyXrayQuadAlpha(
      Args arguments, @Local(argsOnly = true) BlockPos blockPos, @Local(argsOnly = true) BlockState blockState
   ) {
      if (xrayModule.isToggled()
         && !xrayModule.alphaSetting
            .isAtMinimum()
         && !xrayModule.alphaSetting
            .isAtMaximum()
         && !xrayModule.shouldRenderBlock(
            blockPos,
            blockState.getBlock()
         )) {
         arguments.set(
            6,
            (xrayModule.alphaSetting.getValue()).intValue()
               / 100.0F
         );
      }
//#else

   @Unique
   private static XrayModule cnclient$ModelBlockRendererMixin$getXrayModule() {
      return ClientContext.getModule(XrayModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$ModelBlockRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
//#endif
   }
}

