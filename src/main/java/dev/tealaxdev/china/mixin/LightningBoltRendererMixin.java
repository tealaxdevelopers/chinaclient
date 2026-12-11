package dev.tealaxdev.china.mixin;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.ClientLightningState;
import dev.tealaxdev.china.client.modules.misc.KillEffectsModule;
import java.awt.Color;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import net.minecraft.client.renderer.entity.state.LightningBoltRenderState;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LightningBoltRenderer.class)
public final class LightningBoltRendererMixin {
   // Weak: a strong static kept the last bolt (and through it the whole
   // ClientLevel) alive after disconnecting from the server.
   @Unique
   private static java.lang.ref.WeakReference<LightningBolt> renderedLightningBolt = new java.lang.ref.WeakReference<>(null);

   @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LightningBolt;Lnet/minecraft/client/renderer/entity/state/LightningBoltRenderState;F)V", at = @At("HEAD"))
   private void captureRenderedLightningBolt(
      LightningBolt lightning, LightningBoltRenderState renderState, float partialTick, CallbackInfo callback
   ) {
      renderedLightningBolt = new java.lang.ref.WeakReference<>(lightning);
   }

   @ModifyArgs(method = "quad", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
   private static void overrideClientLightningTint(Args arguments) {
      LightningBolt bolt = renderedLightningBolt.get();
      if (bolt != null) {
         if (((ClientLightningState)bolt).cnclient$isClient()
            && cnclient$LightningBoltRendererMixin$getKillEffectsModule().isToggled()
            && cnclient$LightningBoltRendererMixin$getKillEffectsModule().thunderSetting.getValue()) {
            Color lightningColor = cnclient$LightningBoltRendererMixin$getKillEffectsModule().colorSetting.getValue();
            arguments.set(0, lightningColor.getRed() / 255.0F);
            arguments.set(1, lightningColor.getGreen() / 255.0F);
            arguments.set(
               2,
               lightningColor.getBlue() / 255.0F
            );
         }
      }
   }
   @Unique
   private static KillEffectsModule cnclient$LightningBoltRendererMixin$getKillEffectsModule() {
      return ClientContext.getModule(KillEffectsModule.class);
   }
}
