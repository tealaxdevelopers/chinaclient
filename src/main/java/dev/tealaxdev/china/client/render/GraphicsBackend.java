package dev.tealaxdev.china.client.render;

/**
 * Graphics backend the running game renders with.
 *
 * <p>Only {@link #OPENGL} has a real OpenGL context: raw LWJGL OpenGL calls
 * are valid there and nowhere else. VulkanMod (1.21.x) and Minecraft 26.2's
 * built-in Vulkan backend both replace the GL device with the blaze3d
 * {@code GpuDevice} abstraction instead, so rendering code has to go through
 * {@code RenderPipeline}/{@code RenderPass} on those.
 *
 * <p>{@link #UNKNOWN_NON_OPENGL} is the conservative fallback for a backend
 * that identified itself as something other than OpenGL but is not one we
 * know: raw GL is still avoided, exactly as for a Vulkan backend.
 */
public enum GraphicsBackend {
   OPENGL,
   VULKAN_VANILLA,
   VULKAN_VULKANMOD,
   UNKNOWN_NON_OPENGL;

   /**
    * Whether raw OpenGL calls are valid.
    *
    * @return true only for a positively identified OpenGL backend
    */
   public boolean isOpenGl() {
      return this == OPENGL;
   }

   /**
    * Whether this is VulkanMod rather than another Vulkan implementation.
    *
    * @return true for the VulkanMod backend only
    */
   public boolean isVulkanMod() {
      return this == VULKAN_VULKANMOD;
   }

   /**
    * Whether this is a known Vulkan backend.
    *
    * @return true for VulkanMod or the vanilla Vulkan backend
    */
   public boolean isVulkan() {
      return this == VULKAN_VANILLA || this == VULKAN_VULKANMOD;
   }
}
