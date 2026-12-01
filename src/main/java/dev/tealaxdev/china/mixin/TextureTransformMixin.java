package dev.tealaxdev.china.mixin;

//#if MC_1_21_8
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.GlintTextureTransformEvent;
import net.minecraft.client.renderer.RenderStateShard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.chamsModule;

@Mixin(RenderStateShard.class)
public class TextureTransformMixin {
   @ModifyArgs(
      method = "setupGlintTexturing",
      at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;scale(F)Lorg/joml/Matrix4f;", remap = false)
   )
   private static void modifyGlintScale(Args arguments) {
      GlintTextureTransformEvent event = GlintTextureTransformEvent.resetAndGet();
      ClientAccess.eventBus.post(event);
      arguments.set(0, arguments.<Float>get(0) * event.getScale());
   }

   @ModifyArgs(
      method = "setupGlintTexturing",
      at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;translation(FFF)Lorg/joml/Matrix4f;", remap = false)
   )
   private static void applyGlintProgressTranslation(Args arguments) {
      if (chamsModule != null
         && chamsModule.speedSetting.isAtMinimum()
         && dev.tealaxdev.china.client.modules.render.ChamsModule.renderingGlintBatch) {
         float progress = chamsModule.progressSetting.getValue().intValue() / 100.0F;
         arguments.set(0, -progress);
         arguments.set(1, progress);
      }
   }
}
//#else

import dev.tealaxdev.china.client.modules.render.ChamsModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.GlintTextureTransformEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.chamsModule;

@Mixin(TextureTransform.class)
public class TextureTransformMixin {

   @ModifyArgs(method = "setupGlintTexturing", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;scale(F)Lorg/joml/Matrix4f;", remap = false))
   private static void modifyGlintScale(Args arguments) {
      GlintTextureTransformEvent event = GlintTextureTransformEvent.resetAndGet();
      ClientAccess.eventBus.post(event);
      arguments.set(0, arguments.<Float>get(0) * event.getScale());
   }

   @ModifyArgs(method = "setupGlintTexturing", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;translation(FFF)Lorg/joml/Matrix4f;", remap = false))
   private static void applyGlintProgressTranslation(Args arguments) {
      if (chamsModule != null
         && chamsModule.speedSetting
            .isAtMinimum()
         && ChamsModule.renderingGlintBatch) {
         float progress = (chamsModule.progressSetting.getValue())
               .intValue()
            / 100.0F;
         arguments.set(0, -progress);
         arguments.set(1, progress);
      }
   }

}
//#endif
