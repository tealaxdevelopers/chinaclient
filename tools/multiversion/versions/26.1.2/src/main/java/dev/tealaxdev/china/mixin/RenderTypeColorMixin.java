/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.mixin;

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

@Mixin(value = RenderType.class, priority = 1500)
public class RenderTypeColorMixin {
   private static GlintModule glintModule = ClientContext.getModule(GlintModule.class);
   private static ChamsModule chamsGlintModule = ClientContext.getModule(ChamsModule.class);
   @Shadow
   @Final
   public RenderSetup state;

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
         && glintModule.isToggled()) {
         mutableColor.mul(glintModule.getGlintColor());
      }

      if (ClientRenderPipelines.isGlint(this.state.pipeline)
         && ChamsModule.renderingGlintBatch) {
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

   @Unique
   private static void cnclient$bindRenderTypeColorModules(ModuleRegistry moduleRegistry) {
      glintModule = (GlintModule)moduleRegistry.getModule(
         GlintModule.class
      );
      chamsGlintModule = (ChamsModule)moduleRegistry.getModule(
         ChamsModule.class
      );
   }
}
