package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.render.XrayModule;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {

   @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
   private void suppressHiddenBlockEntityMesh(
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
         if (cnclient$ModelBlockRendererMixin$getNoRenderModule().shouldHideBlockEntity(blockState)) {
            callback.cancel();
         }
      }
   }


   @Unique
   private static XrayModule cnclient$ModelBlockRendererMixin$getXrayModule() {
      return ClientContext.getModule(XrayModule.class);
   }
   @Unique
   private static NoRenderModule cnclient$ModelBlockRendererMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
