//#if MC_1_21_8
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import dev.tealaxdev.china.mixin.GameRendererAccessor;
import java.awt.Color;
import java.util.OptionalInt;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL32C;

public final class RenderUtils implements ClientAccess {
   public static final RenderUtils INSTANCE = new RenderUtils();
   public static final Matrix4f WORLD_PROJECTION_MATRIX = new Matrix4f();
   // Opaque white start: a zeros array multiplies every RenderType draw by
   // alpha 0 in RenderTypeColorMixin until a caller sets a color.
   private static final int[] renderColor = {255, 255, 255, 255};
   private static float partialTick;
   private static boolean inverseViewBobbing;

   public static void setColorAlpha(int alpha) {
      setColorComponents(
         renderColor[0],
         renderColor[1],
         renderColor[2],
         alpha
      );
   }

   public static BufferSource getEntityBuffers() {
      return ClientAccess.mc().renderBuffers().bufferSource();
   }

   private static GraphicsBackend graphicsBackend;

   /**
    * Graphics backend of the running game.
    *
    * <p>1.21.x has no vanilla Vulkan backend, but VulkanMod is not the only
    * possible Vulkan engine: any mod may replace the blaze3d device. The
    * device class is therefore the authoritative signal once it exists,
    * VulkanMod presence stays the early hint. An inconclusive early answer
    * (no device yet) is not cached.
    *
    * @return the detected backend, never null
    */
   public static GraphicsBackend graphicsBackend() {
      GraphicsBackend cached = graphicsBackend;
      if (cached != null) {
         return cached;
      }
      GraphicsBackend detected = detectGraphicsBackend();
      if (detected != null) {
         graphicsBackend = detected;
         return detected;
      }
      // No GPU device yet; answer for this call only.
      return GraphicsBackend.OPENGL;
   }

   private static GraphicsBackend detectGraphicsBackend() {
      if (isVulkanModLoaded()) {
         return GraphicsBackend.VULKAN_VULKANMOD;
      }
      GpuDevice device = RenderSystem.tryGetDevice();
      if (device == null) {
         return null;
      }
      return isGlDevice(device) ? GraphicsBackend.OPENGL : GraphicsBackend.UNKNOWN_NON_OPENGL;
   }

   /**
    * Whether the device is Minecraft's OpenGL implementation (or a subclass
    * of it). Any other {@link GpuDevice} means raw GL calls are not safe.
    */
   private static boolean isGlDevice(GpuDevice device) {
      for (Class<?> type = device.getClass(); type != null; type = type.getSuperclass()) {
         // Named mappings use the full name; the production Fabric runtime
         // uses the intermediary name net.minecraft.class_10865 for the same
         // class on every 1.21.x version.
         if (type.getName().equals("com.mojang.blaze3d.opengl.GlDevice")
            || type.getName().equals("net.minecraft.class_10865")) {
            return true;
         }
      }
      return false;
   }

   private static boolean isVulkanModLoaded() {
      // The mod list may not be complete this early; class presence is a
      // reliable second signal.
      return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("vulkanmod")
         || isClassPresent("net.vulkanmod.Initializer");
   }

   private static boolean isClassPresent(String name) {
      try {
         Class.forName(name, false, RenderUtils.class.getClassLoader());
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   /**
    * Whether raw OpenGL calls must be avoided.
    *
    * <p>True for every non-OpenGL backend, including one that could not be
    * identified by name: calling GL without a GL context is far worse than
    * taking the blaze3d path.
    *
    * @return true when the backend is not OpenGL
    */
   public static boolean isVulkan() {
      return !graphicsBackend().isOpenGl();
   }

   /**
    * Whether VulkanMod-specific workarounds apply.
    *
    * @return true only on the VulkanMod backend
    */
   public static boolean isVulkanMod() {
      return graphicsBackend().isVulkanMod();
   }

   public static void setLineSmoothing(boolean enabled) {
      if (isVulkan()) {
         return;
      }
      if (enabled) {
         GL32C.glEnable(GL32C.GL_LINE_SMOOTH);
      } else {
         GL32C.glDisable(GL32C.GL_LINE_SMOOTH);
      }
   }

   public static void setPartialTick(float framePartialTick) {
      partialTick = framePartialTick;
   }

   private RenderUtils() {
   }

   public static float getPartialTick() {
      return partialTick;
   }

   public static void setLineWidth(float width) {
      if (isVulkan()) {
         return;
      }
      GL32C.glLineWidth(width);
   }

   public void renderEntity(
      Entity entity, float partialTick, PoseStack poses, MultiBufferSource buffers
   ) {
      // Other render modules guard this explicitly before touching the
      // submit-node storage; world-available checks alone do not cover a
      // gameRenderer that is being torn down during a reload/logout frame.
      if (ClientAccess.mc().gameRenderer == null
         || ClientAccess.mc().gameRenderer.getMainCamera() == null) {
         return;
      }
      EntityRenderDispatcher dispatcher = ClientAccess.mc().getEntityRenderDispatcher();
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer
         .getMainCamera()
         .position();
      double entityX = Mth.lerp(partialTick, entity.xOld, entity.getX());
      double entityY = Mth.lerp(partialTick, entity.yOld, entity.getY());
      double entityZ = Mth.lerp(partialTick, entity.zOld, entity.getZ());
      dispatcher.render(
         entity,
         entityX - cameraPosition.x,
         entityY - cameraPosition.y,
         entityZ - cameraPosition.z,
         partialTick,
         poses,
         buffers,
         dispatcher.getPackedLightCoords(entity, partialTick)
      );
   }

   public static void clearColor(RenderTarget target, Color color) {
      if (isVulkan() && !VulkanShaderProgram.supported()) {
         return;
      }
      int clearColor = ARGB.color(0, color.getRed(), color.getGreen(), color.getBlue());
      var encoder = RenderSystem.getDevice().createCommandEncoder();
      // Only VulkanMod needs this: its encoder keeps one shared framebuffer
      // per encoder and clearColorTexture only re-attaches the colour image,
      // so the depth image of a previous target can survive a resize and crash
      // beginRendering. The vanilla Vulkan backend attaches both correctly.
      com.mojang.blaze3d.textures.GpuTexture depthTexture = isVulkanMod() ? target.getDepthTexture() : null;
      if (depthTexture != null) {
         encoder.clearColorAndDepthTextures(target.getColorTexture(), clearColor, depthTexture, 1.0D);
      } else {
         encoder.clearColorTexture(target.getColorTexture(), clearColor);
      }
   }

   public static void clearColor(RenderTarget target) {
      clearColor(target, Color.white);
   }

   public static void translateToCamera(PoseStack poses, Vec3 position) {
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer
         .getMainCamera()
         .position();
      double relativeX = position.x - cameraPosition.x;
      double relativeY = position.y - cameraPosition.y;
      double relativeZ = position.z - cameraPosition.z;
      poses.translate(relativeX, relativeY, relativeZ);
   }

   public void drawRectOutline(
      PoseStack poses, float left, float top, float right, float bottom, Color color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      this.drawHorizontalLine(poses, left, right, top, color);
      this.drawVerticalLine(poses, right, top, bottom, color);
      this.drawHorizontalLine(poses, left, right, bottom, color);
      this.drawVerticalLine(poses, left, top, bottom, color);
   }

   protected void drawHorizontalLine(
      PoseStack poses, float left, float right, float y, Color color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      this.fillRect(
         poses, left, y, right + 1.0F, y + 1.0F, color
      );
   }

   public static void applyInverseViewBobbing(PoseStack poses, float partialTick) {
      inverseViewBobbing = true;
      if (ClientAccess.mc().options.bobView().get()) {
         ((GameRendererAccessor)ClientAccess.mc().gameRenderer)
            .cnclient$bobView(poses, partialTick);
      }

      inverseViewBobbing = false;
   }

   public static void blitToMain(RenderTarget target, RenderPipeline pipeline) {
      blitToMain(target, pipeline, FilterMode.NEAREST);
   }

   public static void blitToMain(RenderTarget target, RenderPipeline pipeline, FilterMode filter) {
      if (isVulkan()) {
         if (VulkanShaderProgram.supported()) {
            VulkanShaderProgram.blit(target, pipeline, filter);
         }
         return;
      }
      GpuTextureView outputTexture = ClientAccess.mc().getMainRenderTarget().getColorTextureView();

//#if MC_1_21_5
      if (pipeline == null) {
         return;
      }
      try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(outputTexture, OptionalInt.empty())) {
         renderPass.setPipeline(pipeline);
//#else
      try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blit render target", outputTexture, OptionalInt.empty())) {
         renderPass.setPipeline(pipeline);
         RenderSystem.bindDefaultUniforms(renderPass);
//#endif
//#if MC_1_21_5
         renderPass.bindSampler("InSampler", target.getColorTextureView());
         renderPass.draw(0, 3);
//#else
         var indices = RenderSystem.getSequentialBuffer(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS);
         renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
         renderPass.setIndexBuffer(indices.getBuffer(6), indices.type());
         renderPass.bindSampler("InSampler", target.getColorTextureView());
         renderPass.drawIndexed(0, 0, 6, 1);
//#endif
      }
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, double scale, Color color, boolean shadow
   ) {
      this.drawWorldText(poses, text, position, 0.0F, 0.0F, scale, color, shadow);
   }

   public void drawWorldTexture(
      PoseStack poses, Vec3 position, float width, float height, double scale, Color color, Identifier texture
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, 1.0F);
      int halfWidth = (int)(width / 2.0F);
      int halfHeight = (int)(height / 2.0F);
      GuiDrawUtils.drawTexture(
         poses, texture, -halfWidth, -halfHeight, 0.0F, 0.0F, (int)width, (int)height, (int)width, (int)height, color.hashCode()
      );
      getEntityBuffers().endLastBatch();
      poses.popPose();
   }

   public void drawWorldRect(
      PoseStack poses, Vec3 position, float offsetX, float offsetY, float width, float height, double scale, Color color
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.translate(offsetX, offsetY, 0.0F);
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, (float)(0.025F * scale));
      int halfWidth = (int)(width / 2.0F);
      this.fillRect(
         poses, -halfWidth, 0.0F, (int)(width - halfWidth), (int)height, color
      );
      poses.popPose();
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, int z, int color
   ) {
      if (left > right) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      if (top > bottom) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      //#if MC_26_2
      // The swap above reassigns the parameters, so capture the normalised
      // values before handing them to the submit lambda.
      float finalLeft = left;
      float finalTop = top;
      float finalRight = right;
      float finalBottom = bottom;
      ClientAccess.mc().gameRenderer.handAndScreenSubmitNodeStorage.submitCustomGeometry(
         poses, ClientRenderTypes.gui(), (pose, vertices) -> {
            vertices.addVertex(pose, finalLeft, finalBottom, z).setColor(color);
            vertices.addVertex(pose, finalRight, finalBottom, z).setColor(color);
            vertices.addVertex(pose, finalRight, finalTop, z).setColor(color);
            vertices.addVertex(pose, finalLeft, finalTop, z).setColor(color);
         }
      );
      //#else
      BufferBuilder vertices = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      vertices.addVertex(poses.last().pose(), left, bottom, z).setColor(color);
      vertices.addVertex(poses.last().pose(), right, bottom, z).setColor(color);
      vertices.addVertex(poses.last().pose(), right, top, z).setColor(color);
      vertices.addVertex(poses.last().pose(), left, top, z).setColor(color);
      ClientRenderTypes.gui().draw(vertices.buildOrThrow());
      //#endif
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, int color
   ) {
      this.fillRect(poses, left, top, right, bottom, 0, color);
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, float offsetX, float offsetY, float textX, float textY, double scale, Color color, boolean shadow
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.translate(offsetX, offsetY, 0.0F);
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, (float)(0.025F * scale));
      if (shadow) {
         FontRenderer.INSTANCE
            .drawWithShadow(poses, text, textX, textY, color, DisplayMode.SEE_THROUGH);
      } else {
         FontRenderer.INSTANCE
            .drawWithoutShadow(poses, text, textX, textY, color.hashCode(), DisplayMode.SEE_THROUGH);
      }

      poses.popPose();
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, float offsetX, float offsetY, double scale, Color color, boolean shadow
   ) {
      this.drawWorldText(
         poses,
         text,
         position,
         offsetX,
         offsetY,
         -FontRenderer.INSTANCE
               .getWidth(text)
            / 2.0F,
         0.0F,
         scale,
         color,
         shadow
      );
   }

   public void addWorldLine(
      PoseStack poses, BufferBuilder vertices, Vec3 from, Vec3 to, float width, int startColor, int endColor
   ) {
      Vec3 cameraPosition = ClientAccess.mc().getEntityRenderDispatcher()
         .camera
         .position();
      float fromX = (float)(from.x() - cameraPosition.x());
      float fromY = (float)(from.y() - cameraPosition.y());
      float fromZ = (float)(from.z() - cameraPosition.z());
      float toX = (float)(to.x() - cameraPosition.x());
      float toY = (float)(to.y() - cameraPosition.y());
      float toZ = (float)(to.z() - cameraPosition.z());
      VertexGeometry.appendLine(vertices, poses.last(), fromX, fromY, fromZ, toX, toY, toZ, width, startColor, endColor);
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, Color color
   ) {
      this.fillRect(poses, left, top, right, bottom, color.hashCode());
   }

   public static void setRenderColor(
      float red, float green, float blue, float alpha
   ) {
      renderColor[0] = (int)(red * 255.0F);
      renderColor[1] = (int)(green * 255.0F);
      renderColor[2] = (int)(blue * 255.0F);
      renderColor[3] = (int)(alpha * 255.0F);
   }

   public static void clearDepth(RenderTarget target) {
      RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(target.getDepthTexture(), 1.0);
   }

   protected void drawVerticalLine(
      PoseStack poses, float x, float top, float bottom, Color color
   ) {
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      this.fillRect(
         poses, x, top + 1.0F, x + 1.0F, bottom, color
      );
   }

   public void flushEntities() {
      ClientAccess.mc().renderBuffers().bufferSource().endBatch();
   }

   public static int[] getRenderColor() {
      return renderColor;
   }

   public static void setColorComponents(
      int red, int green, int blue, int alpha
   ) {
      renderColor[0] = red;
      renderColor[1] = green;
      renderColor[2] = blue;
      renderColor[3] = alpha;
   }

   public static void applyCameraRotation(PoseStack poses) {
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      poses.mulPose(Axis.XP.rotationDegrees(camera.xRot()));
      poses.mulPose(Axis.YP.rotationDegrees(camera.yRot() + 180.0F));
   }

   public static void applyCameraRotation(Matrix4f matrix) {
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      matrix.rotate(Axis.XP.rotationDegrees(camera.xRot()));
      matrix.rotate(Axis.YP.rotationDegrees(camera.yRot() + 180.0F));
   }

   public static void blitToMain(RenderTarget target) {
      blitToMain(
         target, ClientRenderPipelines.BLIT_TRANSLUCENT
      );
   }

   public static void setColorAlpha(float alpha) {
      setColorComponents(
         renderColor[0],
         renderColor[1],
         renderColor[2],
         (int)(alpha * 255.0F)
      );
   }

   public static boolean isInverseViewBobbing() {
      return inverseViewBobbing;
   }

}
//#else
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import dev.tealaxdev.china.mixin.GameRendererAccessor;
import java.awt.Color;
import java.util.OptionalInt;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
//#if MC_1_21_11
import net.minecraft.client.renderer.state.CameraRenderState;
//#else
import net.minecraft.client.renderer.state.level.CameraRenderState;
//#endif
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL32C;

public final class RenderUtils implements ClientAccess {
   public static final RenderUtils INSTANCE = new RenderUtils();
   public static final Matrix4f WORLD_PROJECTION_MATRIX = new Matrix4f();
   // renderColor DEBE iniciarse en blanco opaco en TODAS las versiones. El
   // estado zeros (arranque sin setear) hacia que RenderTypeColorMixin
   // multiplicara el color de TODO RenderType.draw por alpha 0: el primer
   // frame quedaba 100% transparente (y el bake de los slots del GuiItemAtlas
   // en 26.1.2 quedaba cacheado asi para siempre). Los paths que
   // setean/restauran el color no cambian su semantica con este default.
   private static final int[] renderColor = {255, 255, 255, 255};
   private static float partialTick;
   private static boolean inverseViewBobbing;

   public static void setColorAlpha(int alpha) {
      setColorComponents(
         renderColor[0],
         renderColor[1],
         renderColor[2],
         alpha
      );
   }

   public static BufferSource getEntityBuffers() {
      return ClientAccess.mc().renderBuffers().bufferSource();
   }

   private static GraphicsBackend graphicsBackend;

   /**
    * Graphics backend of the running game.
    *
    * <p>On 26.x the GPU device (or, before it exists, the window it was
    * created for) reports the active backend, so Minecraft 26.2's Vulkan and
    * OpenGL backends are both recognised. On 1.21.x there is no vanilla
    * Vulkan backend, but VulkanMod or another engine mod may replace the
    * blaze3d device, so the device implementation is classified instead of
    * trusting a single mod name. An inconclusive early answer is not cached.
    *
    * @return the detected backend, never null
    */
   public static GraphicsBackend graphicsBackend() {
      GraphicsBackend cached = graphicsBackend;
      if (cached != null) {
         return cached;
      }
      GraphicsBackend detected = detectGraphicsBackend();
      if (detected != null) {
         graphicsBackend = detected;
         return detected;
      }
      // The window/device does not exist yet; answer for this call but do not
      // cache, the real backend is picked up as soon as it can be queried.
      return isVulkanModLoaded() ? GraphicsBackend.VULKAN_VULKANMOD : GraphicsBackend.OPENGL;
   }

   private static GraphicsBackend detectGraphicsBackend() {
//#if MC_26_1_2
//#if MC_26_2
      // 26.2 can run on either backend; the device knows which one created it.
      var device = RenderSystem.tryGetDevice();
      if (device != null) {
         GraphicsBackend fromDevice = classifyBackendName(device.getDeviceInfo().backendName());
         if (fromDevice != null) {
            return fromDevice;
         }
      }
//#endif
      // Before the device exists the window already knows which backend it
      // was created with (the same GpuBackend later creates the device).
      var client = ClientAccess.mc();
      if (client != null && client.getWindow() != null) {
         try {
            GraphicsBackend fromWindow = classifyBackendName(client.getWindow().backend().getName());
            if (fromWindow != null) {
               return fromWindow;
            }
         } catch (Throwable ignored) {
            // Fall back to the VulkanMod hint below.
         }
      }
      return isVulkanModLoaded() ? GraphicsBackend.VULKAN_VULKANMOD : null;
//#else
      if (isVulkanModLoaded()) {
         return GraphicsBackend.VULKAN_VULKANMOD;
      }
      return classifyDevice();
//#endif
   }

   private static GraphicsBackend classifyBackendName(String name) {
      if (name == null || name.isBlank()) {
         return null;
      }
      // Match on substrings: engine mods decorate the vanilla names
      // ("Vulkan (VulkanMod)", "OpenGL 4.6 core") and the exact spelling is
      // not an API contract. Vulkan is checked first on purpose: when a name
      // mentions both, avoiding raw GL is the safe choice.
      String normalized = name.toLowerCase(java.util.Locale.ROOT);
      if (normalized.contains("vulkan")) {
         return isVulkanModLoaded() ? GraphicsBackend.VULKAN_VULKANMOD : GraphicsBackend.VULKAN_VANILLA;
      }
      if (normalized.contains("opengl") || normalized.equals("gl")) {
         return GraphicsBackend.OPENGL;
      }
      return GraphicsBackend.UNKNOWN_NON_OPENGL;
   }

//#if MC_1_21_11
   /**
    * Classifies the current {@link GpuDevice} implementation.
    *
    * @return OPENGL for {@code GlDevice} (or a subclass), a Vulkan flavour
    *         when VulkanMod is loaded, {@code UNKNOWN_NON_OPENGL} for any
    *         other device, or null when no device exists yet
    */
   private static GraphicsBackend classifyDevice() {
      GpuDevice device = RenderSystem.tryGetDevice();
      if (device == null) {
         return null;
      }
      if (isGlDevice(device)) {
         return GraphicsBackend.OPENGL;
      }
      return isVulkanModLoaded() ? GraphicsBackend.VULKAN_VULKANMOD : GraphicsBackend.UNKNOWN_NON_OPENGL;
   }

   private static boolean isGlDevice(GpuDevice device) {
      for (Class<?> type = device.getClass(); type != null; type = type.getSuperclass()) {
         // Named mappings use the full name; the production Fabric runtime
         // uses the intermediary name net.minecraft.class_10865 for the same
         // class on every 1.21.x version.
         if (type.getName().equals("com.mojang.blaze3d.opengl.GlDevice")
            || type.getName().equals("net.minecraft.class_10865")) {
            return true;
         }
      }
      return false;
   }
//#endif

   private static boolean isVulkanModLoaded() {
      // The mod list may not be complete this early; class presence is a
      // reliable second signal.
      return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("vulkanmod")
         || isClassPresent("net.vulkanmod.Initializer");
   }

   private static boolean isClassPresent(String name) {
      try {
         Class.forName(name, false, RenderUtils.class.getClassLoader());
         return true;
      } catch (Throwable ignored) {
         return false;
      }
   }

   /**
    * Whether raw OpenGL calls must be avoided.
    *
    * <p>True for every non-OpenGL backend, including one that could not be
    * identified by name: calling GL without a GL context is far worse than
    * taking the blaze3d path.
    *
    * @return true when the backend is not OpenGL
    */
   public static boolean isVulkan() {
      return !graphicsBackend().isOpenGl();
   }

   /**
    * Whether VulkanMod-specific workarounds apply.
    *
    * @return true only on the VulkanMod backend
    */
   public static boolean isVulkanMod() {
      return graphicsBackend().isVulkanMod();
   }

   public static void setLineSmoothing(boolean enabled) {
      if (isVulkan()) {
         return;
      }
      if (enabled) {
         GL32C.glEnable(GL32C.GL_LINE_SMOOTH);
      } else {
         GL32C.glDisable(GL32C.GL_LINE_SMOOTH);
      }
   }

   public static void setPartialTick(float framePartialTick) {
      partialTick = framePartialTick;
   }

   private RenderUtils() {
   }

   public static float getPartialTick() {
      return partialTick;
   }

   public static void setLineWidth(float width) {
      if (isVulkan()) {
         return;
      }
      GL32C.glLineWidth(width);
   }

   public void renderEntity(
      Entity entity, float partialTick, PoseStack poses, MultiBufferSource buffers
   ) {
      // Other render modules guard this explicitly before touching the
      // submit-node storage; world-available checks alone do not cover a
      // gameRenderer that is being torn down during a reload/logout frame.
      if (ClientAccess.mc().gameRenderer == null
         || ClientAccess.mc().gameRenderer.getMainCamera() == null) {
         return;
      }
      EntityRenderDispatcher dispatcher = ClientAccess.mc().getEntityRenderDispatcher();
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer
         .getMainCamera()
         .position();
      double entityX = Mth.lerp(partialTick, entity.xOld, entity.getX());
      double entityY = Mth.lerp(partialTick, entity.yOld, entity.getY());
      double entityZ = Mth.lerp(partialTick, entity.zOld, entity.getZ());
      EntityRenderState renderState = dispatcher.extractEntity(entity, partialTick);
//#if MC_1_21_11
      CameraRenderState cameraRenderState = ClientAccess.mc().gameRenderer.getLevelRenderState().cameraRenderState;
//#else
      CameraRenderState cameraRenderState = ClientAccess.mc().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
//#endif
      dispatcher.submit(
         renderState,
         cameraRenderState,
         entityX - cameraPosition.x,
         entityY - cameraPosition.y,
         entityZ - cameraPosition.z,
         poses,
         ClientAccess.mc().gameRenderer.getSubmitNodeStorage()
      );
   }

   public static void clearColor(RenderTarget target, Color color) {
      if (isVulkan() && !VulkanShaderProgram.supported()) {
         return;
      }
      int clearColor = ARGB.color(0, color.getRed(), color.getGreen(), color.getBlue());
      var encoder = RenderSystem.getDevice().createCommandEncoder();
      // Only VulkanMod needs this: its encoder keeps one shared framebuffer
      // per encoder and clearColorTexture only re-attaches the colour image,
      // so the depth image of a previous target can survive a resize and crash
      // beginRendering. The vanilla Vulkan backend attaches both correctly.
      com.mojang.blaze3d.textures.GpuTexture depthTexture = isVulkanMod() ? target.getDepthTexture() : null;
      if (depthTexture != null) {
         encoder.clearColorAndDepthTextures(target.getColorTexture(), clearColor, depthTexture, 1.0D);
      } else {
         encoder.clearColorTexture(target.getColorTexture(), clearColor);
      }
   }

   public static void clearColor(RenderTarget target) {
      clearColor(target, Color.white);
   }

   public static void translateToCamera(PoseStack poses, Vec3 position) {
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer
         .getMainCamera()
         .position();
      double relativeX = position.x - cameraPosition.x;
      double relativeY = position.y - cameraPosition.y;
      double relativeZ = position.z - cameraPosition.z;
      poses.translate(relativeX, relativeY, relativeZ);
   }

   public void drawRectOutline(
      PoseStack poses, float left, float top, float right, float bottom, Color color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      this.drawHorizontalLine(poses, left, right, top, color);
      this.drawVerticalLine(poses, right, top, bottom, color);
      this.drawHorizontalLine(poses, left, right, bottom, color);
      this.drawVerticalLine(poses, left, top, bottom, color);
   }

   protected void drawHorizontalLine(
      PoseStack poses, float left, float right, float y, Color color
   ) {
      if (right < left) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      this.fillRect(
         poses, left, y, right + 1.0F, y + 1.0F, color
      );
   }

   public static void applyInverseViewBobbing(PoseStack poses, float partialTick) {
      inverseViewBobbing = true;
      if (ClientAccess.mc().options.bobView().get()) {
//#if MC_1_21_11
//#else
         // MC 26.1.2: bobView consume CameraRenderState (interpolacion y
         // walk distance viven en el estado extraido); el partialTick del
         // argumento persiste por paridad de API pero ya no se reubica.
         CameraRenderState cameraState = ClientAccess.mc().gameRenderer
            .getGameRenderState().levelRenderState.cameraRenderState;
//#endif
         ((GameRendererAccessor)ClientAccess.mc().gameRenderer)
//#if MC_1_21_11
            .cnclient$bobView(poses, partialTick);
//#else
            .cnclient$bobView(cameraState, poses);
//#endif
      }

      inverseViewBobbing = false;
   }

   public static void blitToMain(RenderTarget target, RenderPipeline pipeline) {
      blitToMain(target, pipeline, FilterMode.NEAREST);
   }

   public static void blitToMain(RenderTarget target, RenderPipeline pipeline, FilterMode filter) {
      if (isVulkan()) {
         if (VulkanShaderProgram.supported()) {
            VulkanShaderProgram.blit(target, pipeline, filter);
         }
         return;
      }
      GpuTextureView outputTexture = ClientAccess.mc().getMainRenderTarget().getColorTextureView();

      try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Blit render target", outputTexture, OptionalInt.empty())) {
         renderPass.setPipeline(pipeline);
         RenderSystem.bindDefaultUniforms(renderPass);
         renderPass.bindTexture("InSampler", target.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(filter));
         renderPass.draw(0, 3);
      }
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, double scale, Color color, boolean shadow
   ) {
      this.drawWorldText(poses, text, position, 0.0F, 0.0F, scale, color, shadow);
   }

   public void drawWorldTexture(
      PoseStack poses, Vec3 position, float width, float height, double scale, Color color, Identifier texture
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, 1.0F);
      int halfWidth = (int)(width / 2.0F);
      int halfHeight = (int)(height / 2.0F);
      GuiDrawUtils.drawTexture(
         poses, texture, -halfWidth, -halfHeight, 0.0F, 0.0F, (int)width, (int)height, (int)width, (int)height, color.hashCode()
      );
      getEntityBuffers().endLastBatch();
      poses.popPose();
   }

   public void drawWorldRect(
      PoseStack poses, Vec3 position, float offsetX, float offsetY, float width, float height, double scale, Color color
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.translate(offsetX, offsetY, 0.0F);
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, (float)(0.025F * scale));
      int halfWidth = (int)(width / 2.0F);
      this.fillRect(
         poses, -halfWidth, 0.0F, (int)(width - halfWidth), (int)height, color
      );
      poses.popPose();
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, int z, int color
   ) {
      if (left > right) {
         float previousLeft = left;
         left = right;
         right = previousLeft;
      }

      if (top > bottom) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      //#if MC_26_2
      // The swap above reassigns the parameters, so capture the normalised
      // values before handing them to the submit lambda.
      float finalLeft = left;
      float finalTop = top;
      float finalRight = right;
      float finalBottom = bottom;
      ClientAccess.mc().gameRenderer.handAndScreenSubmitNodeStorage.submitCustomGeometry(
         poses, ClientRenderTypes.gui(), (pose, vertices) -> {
            vertices.addVertex(pose, finalLeft, finalBottom, z).setColor(color);
            vertices.addVertex(pose, finalRight, finalBottom, z).setColor(color);
            vertices.addVertex(pose, finalRight, finalTop, z).setColor(color);
            vertices.addVertex(pose, finalLeft, finalTop, z).setColor(color);
         }
      );
      //#else
      BufferBuilder vertices = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      vertices.addVertex(poses.last().pose(), left, bottom, z).setColor(color);
      vertices.addVertex(poses.last().pose(), right, bottom, z).setColor(color);
      vertices.addVertex(poses.last().pose(), right, top, z).setColor(color);
      vertices.addVertex(poses.last().pose(), left, top, z).setColor(color);
      ClientRenderTypes.gui().draw(vertices.buildOrThrow());
      //#endif
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, int color
   ) {
      this.fillRect(poses, left, top, right, bottom, 0, color);
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, float offsetX, float offsetY, float textX, float textY, double scale, Color color, boolean shadow
   ) {
      poses.pushPose();
      translateToCamera(poses, position);
      poses.mulPose(
         ClientAccess.mc().getEntityRenderDispatcher().camera.rotation()
      );
      poses.translate(offsetX, offsetY, 0.0F);
      poses.scale(0.025F * (float)scale, -0.025F * (float)scale, (float)(0.025F * scale));
      if (shadow) {
         FontRenderer.INSTANCE
            .drawWithShadow(poses, text, textX, textY, color, DisplayMode.SEE_THROUGH);
      } else {
         FontRenderer.INSTANCE
            .drawWithoutShadow(poses, text, textX, textY, color.hashCode(), DisplayMode.SEE_THROUGH);
      }

      poses.popPose();
   }

   public void drawWorldText(
      PoseStack poses, String text, Vec3 position, float offsetX, float offsetY, double scale, Color color, boolean shadow
   ) {
      this.drawWorldText(
         poses,
         text,
         position,
         offsetX,
         offsetY,
         -FontRenderer.INSTANCE
               .getWidth(text)
            / 2.0F,
         0.0F,
         scale,
         color,
         shadow
      );
   }

   public void addWorldLine(
      PoseStack poses, BufferBuilder vertices, Vec3 from, Vec3 to, float width, int startColor, int endColor
   ) {
      Vec3 cameraPosition = ClientAccess.mc().getEntityRenderDispatcher()
         .camera
         .position();
      float fromX = (float)(from.x() - cameraPosition.x());
      float fromY = (float)(from.y() - cameraPosition.y());
      float fromZ = (float)(from.z() - cameraPosition.z());
      float toX = (float)(to.x() - cameraPosition.x());
      float toY = (float)(to.y() - cameraPosition.y());
      float toZ = (float)(to.z() - cameraPosition.z());
      VertexGeometry.appendLine(vertices, poses.last(), fromX, fromY, fromZ, toX, toY, toZ, width, startColor, endColor);
   }

   public void fillRect(
      PoseStack poses, float left, float top, float right, float bottom, Color color
   ) {
      this.fillRect(poses, left, top, right, bottom, color.hashCode());
   }

   public static void setRenderColor(
      float red, float green, float blue, float alpha
   ) {
      renderColor[0] = (int)(red * 255.0F);
      renderColor[1] = (int)(green * 255.0F);
      renderColor[2] = (int)(blue * 255.0F);
      renderColor[3] = (int)(alpha * 255.0F);
   }

   public static void clearDepth(RenderTarget target) {
      RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(target.getDepthTexture(), 1.0);
   }

//#if MC_26_2
   /** Set while the level's main pass is running: its depth must not be cleared. */
   public static boolean keepWorldDepth;

   /**
    * Runs a draw that uses vanilla pipelines on top of the world.
    *
    * <p>26.2 reversed the depth buffer: vanilla pipelines pass on
    * GREATER_THAN_OR_EQUAL, so against the 1.0 that {@link #clearDepth} writes for
    * client geometry every fragment is rejected. Clear to 0.0 for the draw and
    * put 1.0 back for the client draws that follow.
    */
   public static void drawWithVanillaDepth(Runnable draw) {
      if (keepWorldDepth) {
         draw.run();
         return;
      }
      RenderTarget target = ClientAccess.mc().getMainRenderTarget();
      RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(target.getDepthTexture(), 0.0);
      try {
         draw.run();
      } finally {
         clearDepth(target);
      }
   }
//#endif

   protected void drawVerticalLine(
      PoseStack poses, float x, float top, float bottom, Color color
   ) {
      if (bottom < top) {
         float previousTop = top;
         top = bottom;
         bottom = previousTop;
      }

      this.fillRect(
         poses, x, top + 1.0F, x + 1.0F, bottom, color
      );
   }

   public void flushEntities() {
//#if MC_1_21_11
//#else
      // 26.1.2: durante extractGui el pintado real ocurre en el dren; si hay
      // deferral activo, el flush se rejugua como TaskAction para conservar el
      // orden frente a quads/texto del dren (los items quedaban bajo el fondo
      // translucido/blur de los paneles del ClickGUI y se veian "sombreados").
      // Fuera del extract (mundo, ej. ChamsModule) sigue inmediato.
      if (GuiDeferredDraws.deferEnabled) {
         GuiDeferredDraws.submitTask(this::doFlushEntities);
      } else {
         doFlushEntities();
      }
   }

   private void doFlushEntities() {
//#endif
      //#if MC_26_2
      drawWithVanillaDepth(() -> GuiProjectionUtils.drawWithReversedDepth(
         () -> ClientAccess.mc().gameRenderer.featureRenderDispatcher().renderAllFeatures(ClientAccess.mc().gameRenderer.handAndScreenSubmitNodeStorage)));
      //#else
      ClientAccess.mc().gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
      //#endif
      ClientAccess.mc().renderBuffers().bufferSource().endBatch();
   }

   public static int[] getRenderColor() {
      return renderColor;
   }

   public static void setColorComponents(
      int red, int green, int blue, int alpha
   ) {
      renderColor[0] = red;
      renderColor[1] = green;
      renderColor[2] = blue;
      renderColor[3] = alpha;
   }

   public static void applyCameraRotation(PoseStack poses) {
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      poses.mulPose(Axis.XP.rotationDegrees(camera.xRot()));
      poses.mulPose(Axis.YP.rotationDegrees(camera.yRot() + 180.0F));
   }

   public static void applyCameraRotation(Matrix4f matrix) {
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      matrix.rotate(Axis.XP.rotationDegrees(camera.xRot()));
      matrix.rotate(Axis.YP.rotationDegrees(camera.yRot() + 180.0F));
   }

   public static void blitToMain(RenderTarget target) {
      blitToMain(
         target, ClientRenderPipelines.BLIT_TRANSLUCENT
      );
   }

   public static void setColorAlpha(float alpha) {
      setColorComponents(
         renderColor[0],
         renderColor[1],
         renderColor[2],
         (int)(alpha * 255.0F)
      );
   }

   public static boolean isInverseViewBobbing() {
      return inverseViewBobbing;
   }

}
//#endif
