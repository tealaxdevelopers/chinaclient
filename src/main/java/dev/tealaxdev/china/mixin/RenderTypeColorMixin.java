package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;

// 1.21.8 has no render-pipeline state object to recolor. The shared global
// render color stays in force for glint batches; no modern-only hook is
// injected here.
@Mixin(value = RenderType.class, priority = 1500)
public class RenderTypeColorMixin {
}
//#else

import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.modules.render.GlintModule;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.render.ClientRenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.glintModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.chamsGlintModule;

@Mixin(value = RenderType.class, priority = 1500)
public class RenderTypeColorMixin {
   @Shadow
   @Final
   public RenderSetup state;

//#if MC_26_2
   // 26.2's RenderType.prepare() writes the transform through
   // DynamicUniforms.writeTransform(Matrix4f, Matrix4f) - the colour argument
   // this hook modifies no longer exists on the render type path.
//#else
   @ModifyArg(
      method = "draw",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      ),
      index = 1
   )
   private Vector4fc applyRenderColorModifiers(Vector4fc originalColor) {
      Vector4f mutableColor = new Vector4f(originalColor);
      if (ClientRenderPipelines.isGlint(this.state.pipeline)
         && glintModule != null
         && glintModule.isToggled()) {
         mutableColor.mul(glintModule.getGlintColor());
      }

      if (ClientRenderPipelines.isGlint(this.state.pipeline)
         && ChamsModule.renderingGlintBatch
         && chamsGlintModule != null) {
         mutableColor.set(
            chamsGlintModule.getGlintColor(),
            1.0F
         );
      }

      if (RenderUtils.getRenderColor()[3]
         != 255) {
         mutableColor.mul(
            1.0F,
            1.0F,
            1.0F,
            Mth.clamp(
               RenderUtils.getRenderColor()[3]
                  / 255.0F,
               0.0F,
               1.0F
            )
         );
      }

      return mutableColor;
   }
//#endif

}
//#endif
