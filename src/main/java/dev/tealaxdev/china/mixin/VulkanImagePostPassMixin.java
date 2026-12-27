package dev.tealaxdev.china.mixin;

import java.lang.reflect.Method;
import net.minecraft.client.renderer.PostPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * VulkanMod's post pass hook (menu background blur) clears a pending input by
 * starting a render pass and then changes that image's layout while the pass is
 * still open. Vulkan forbids this and the NVIDIA driver crashes on it, so the
 * pass is ended before the transition.
 */
@Pseudo
@Mixin(targets = "net.vulkanmod.vulkan.texture.VulkanImage", remap = false)
public abstract class VulkanImagePostPassMixin {
   /** VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL */
   @Unique
   private static final int CNCLIENT_SHADER_READ_ONLY = 5;

   @Shadow(remap = false)
   private int currentLayout;

   @Inject(method = "readOnlyLayout()V", at = @At("HEAD"), remap = false)
   private void cnclient$endRenderPassBeforePostPassTransition(CallbackInfo callback) {
      if (this.currentLayout == CNCLIENT_SHADER_READ_ONLY) {
         return;
      }
      // Texture binding calls this too, inside passes that must stay open.
      boolean fromPostPass = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
         .walk(frames -> frames
            .map(StackWalker.StackFrame::getDeclaringClass)
            .filter(type -> !type.getName().equals("net.vulkanmod.vulkan.texture.VulkanImage"))
            .findFirst()
            .orElse(null)) == PostPass.class;
      if (!fromPostPass) {
         return;
      }
      try {
         Class<?> rendererClass = Class.forName("net.vulkanmod.vulkan.Renderer");
         Method getInstance = rendererClass.getMethod("getInstance");
         rendererClass.getMethod("endRenderPass").invoke(getInstance.invoke(null));
      } catch (ReflectiveOperationException failure) {
         // A VulkanMod version without these methods keeps its own behaviour.
      }
   }
}
