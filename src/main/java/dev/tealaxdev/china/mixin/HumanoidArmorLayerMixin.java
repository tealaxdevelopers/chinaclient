package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {

   @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V", at = @At("HEAD"), cancellable = true)
   private void suppressArmorSubmission(
      PoseStack poses, SubmitNodeCollector collector, int packedLight, HumanoidRenderState renderState, float ignoredRenderFloat1, float ignoredRenderFloat2, CallbackInfo callback
   ) {
      // Only the NoRender "Armor = hidden" path may cancel the layer. When the
      // module is off the layer must stay fully vanilla.
      if (cnclient$HumanoidArmorLayerMixin$getNoRenderModule() != null
         && cnclient$HumanoidArmorLayerMixin$getNoRenderModule().isToggled()
         && cnclient$HumanoidArmorLayerMixin$getNoRenderModule().getArmorOpacity() == 0.0F) {
         callback.cancel();
      }
   }
   @Unique
   private static NoRenderModule cnclient$HumanoidArmorLayerMixin$getNoRenderModule() {
      return ClientContext.getModule(NoRenderModule.class);
   }
}
