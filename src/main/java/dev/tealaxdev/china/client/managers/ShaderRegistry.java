//#if MC_1_21_8
package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.gui.components.ColorSubmitNodeStorage;
import dev.tealaxdev.china.client.render.BaseShaderPass;
import dev.tealaxdev.china.client.render.BloomMaskPipeline;
import dev.tealaxdev.china.client.render.BloomShaderPass;
import dev.tealaxdev.china.client.render.BlurMaskPipeline;
import dev.tealaxdev.china.client.render.ColorOutlineBufferSource;
import dev.tealaxdev.china.client.render.CustomShaderPass;
import dev.tealaxdev.china.client.render.DepthOfFieldPipeline;
import dev.tealaxdev.china.client.render.DiscardingBufferSource;
import dev.tealaxdev.china.client.render.ESPOutlineShaderPass;
import dev.tealaxdev.china.client.render.GradientShaderPass;
import dev.tealaxdev.china.client.render.GlowyShaderPipeline;
import dev.tealaxdev.china.client.render.FullLiquidPipeline;
import dev.tealaxdev.china.client.render.LiquidGlassPipeline;
import dev.tealaxdev.china.client.render.NoOpOutlineBufferSource;
import dev.tealaxdev.china.client.render.RainbowShaderPass;
import dev.tealaxdev.china.client.render.ReloadableShaderPass;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ShaderPass;
import dev.tealaxdev.china.client.render.SkyboxShaderPass;
import dev.tealaxdev.china.client.render.SolidShaderPass;
import dev.tealaxdev.china.client.render.VulkanShaderProgram;

import dev.tealaxdev.china.client.ClientAccess;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

public final class ShaderRegistry implements ClientAccess {
   private static final ColorSubmitNodeStorage submitNodes;
   private static ColorOutlineBufferSource bufferSource;
   private final Object2ObjectOpenHashMap<String, ShaderPass> passes = new Object2ObjectOpenHashMap<>();
   public boolean renderingIntoTarget;
   public boolean renderingHands;


   public static ColorSubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static ColorOutlineBufferSource getBufferSource() {
      if (bufferSource == null) {
         bufferSource = new ColorOutlineBufferSource();
      }

      return bufferSource;
   }

   public ShaderRegistry() {
      if ((RenderUtils.isVulkan() && !VulkanShaderProgram.supported()) || ClientAccess.mc() == null || ClientAccess.mc().getWindow() == null) {
         return;
      }

      this.register("outline", new ESPOutlineShaderPass());

      this.register("solid", new SolidShaderPass());

      this.register("rainbow", new RainbowShaderPass());

      this.register("gradient", new GradientShaderPass());

      this.register("bloom", new BloomShaderPass());

      this.register("custom", new CustomShaderPass());

      this.register("sky", new SkyboxShaderPass());

      this.register("dof", new DepthOfFieldPipeline());

      this.register("blur_mask", new BlurMaskPipeline());

      this.register("bloom_mask", new BloomMaskPipeline());

      this.register("glowy", new GlowyShaderPipeline());

      this.register("liquid_glass", new LiquidGlassPipeline());

      this.register("full_liquid", new FullLiquidPipeline());
   }

   static {
      submitNodes = new ColorSubmitNodeStorage();
   }

   public ShaderPass getPass(String id) {
      return this.passes.get(id);
   }

   public void reloadAll() {
      for (ShaderPass pass : this.passes.values()) {
         if (pass instanceof ReloadableShaderPass reloadable) {
            reloadable.reload((BaseShaderPass)pass);
         }
      }
   }

   private void register(String id, ShaderPass pass) {
      this.passes.put(id, pass);
   }

   public void render(String id, Runnable draw) {
      ShaderPass pass = this.getPass(id);
      if (pass != null) {
         pass.render(draw);
      } else if (draw != null && !RenderUtils.isVulkan()) {
         // VulkanMod: no shader passes are registered. Running the draw
         // unflushed piled vertices into ColorOutlineBufferSource every frame
         // until BufferBuilder overflowed (>16777215) and crashed the client.
         draw.run();
      }
   }

   public static void finishFeatureRendering() {
      // No feature dispatcher on 1.21.8; the submit-node stub is inert.
      getSubmitNodes().endFrame();
   }

   public static void setRenderColor(int color) {

      getBufferSource()
         .setColorArgb(color);
      getSubmitNodes()
         .setColorArgb(color);
   }

}
//#else
package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.gui.components.ColorSubmitNodeStorage;
import dev.tealaxdev.china.client.render.BaseShaderPass;
import dev.tealaxdev.china.client.render.BloomMaskPipeline;
import dev.tealaxdev.china.client.render.BloomShaderPass;
import dev.tealaxdev.china.client.render.BlurMaskPipeline;
import dev.tealaxdev.china.client.render.ColorOutlineBufferSource;
import dev.tealaxdev.china.client.render.CustomShaderPass;
import dev.tealaxdev.china.client.render.DepthOfFieldPipeline;
import dev.tealaxdev.china.client.render.DiscardingBufferSource;
import dev.tealaxdev.china.client.render.ESPOutlineShaderPass;
import dev.tealaxdev.china.client.render.GradientShaderPass;
import dev.tealaxdev.china.client.render.GlowyShaderPipeline;
import dev.tealaxdev.china.client.render.FullLiquidPipeline;
import dev.tealaxdev.china.client.render.LiquidGlassPipeline;
import dev.tealaxdev.china.client.render.NoOpOutlineBufferSource;
import dev.tealaxdev.china.client.render.RainbowShaderPass;
import dev.tealaxdev.china.client.render.ReloadableShaderPass;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ShaderPass;
import dev.tealaxdev.china.client.render.SkyboxShaderPass;
import dev.tealaxdev.china.client.render.SolidShaderPass;
import dev.tealaxdev.china.client.render.VulkanShaderProgram;

import dev.tealaxdev.china.client.ClientAccess;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
//#if MC_1_21_11
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
//#else
import net.minecraft.client.resources.model.ModelManager;
//#endif
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
//#if MC_1_21_11
import net.minecraft.client.resources.model.AtlasManager;
//#else
import net.minecraft.client.resources.model.sprite.AtlasManager;
//#endif

public final class ShaderRegistry implements ClientAccess {
   private static final ColorSubmitNodeStorage submitNodes;
   private static FeatureRenderDispatcher featureDispatcher;
   private static ColorOutlineBufferSource bufferSource;
   private final Object2ObjectOpenHashMap<String, ShaderPass> passes = new Object2ObjectOpenHashMap<>();
   public boolean renderingIntoTarget;
   public boolean renderingHands;

   private static FeatureRenderDispatcher getFeatureDispatcher() {
      if (featureDispatcher == null) {
         //#if MC_26_2
         featureDispatcher = new FeatureRenderDispatcher(
            ClientAccess.mc().gameRenderer.renderBuffers(),
            readModelManager(),
            readAtlasManager(),
            ClientAccess.mc().font,
            ClientAccess.mc().gameRenderer.gameRenderState()
         );
         //#else
         featureDispatcher = new FeatureRenderDispatcher(
            submitNodes,
//#if MC_1_21_11
            readBlockRenderer(),
//#else
            readModelManager(),
//#endif
            new ColorOutlineBufferSource.SuppliedBufferSource(ShaderRegistry::getBufferSource),
            readAtlasManager(),
            NoOpOutlineBufferSource.INSTANCE,
            DiscardingBufferSource.INSTANCE,
//#if MC_1_21_11
            ClientAccess.mc().font
//#else
            ClientAccess.mc().font,
            ClientAccess.mc().gameRenderer.getGameRenderState()
//#endif
         );
         //#endif
      }

      return featureDispatcher;
   }

//#if MC_1_21_11
   private static BlockRenderDispatcher readBlockRenderer() {
      return ClientAccess.mc().getBlockRenderer();
//#else
   private static ModelManager readModelManager() {
      return ClientAccess.mc().getModelManager();
//#endif
   }

   private static AtlasManager readAtlasManager() {
      return ClientAccess.mc().getAtlasManager();
   }

   public static ColorSubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static ColorOutlineBufferSource getBufferSource() {
      if (bufferSource == null) {
         bufferSource = new ColorOutlineBufferSource();
      }

      return bufferSource;
   }

   public ShaderRegistry() {
      if ((RenderUtils.isVulkan() && !VulkanShaderProgram.supported()) || ClientAccess.mc() == null || ClientAccess.mc().getWindow() == null) {
         return;
      }

      this.register("outline", new ESPOutlineShaderPass());

      this.register("solid", new SolidShaderPass());

      this.register("rainbow", new RainbowShaderPass());

      this.register("gradient", new GradientShaderPass());

      this.register("bloom", new BloomShaderPass());

      this.register("custom", new CustomShaderPass());

      this.register("sky", new SkyboxShaderPass());

      this.register("dof", new DepthOfFieldPipeline());

      this.register("blur_mask", new BlurMaskPipeline());

      this.register("bloom_mask", new BloomMaskPipeline());

      this.register("glowy", new GlowyShaderPipeline());

      this.register("liquid_glass", new LiquidGlassPipeline());

      this.register("full_liquid", new FullLiquidPipeline());
   }

   static {
      submitNodes = new ColorSubmitNodeStorage();
   }

   public ShaderPass getPass(String id) {
      return this.passes.get(id);
   }

   public void reloadAll() {
      for (ShaderPass pass : this.passes.values()) {
         if (pass instanceof ReloadableShaderPass reloadable) {
            reloadable.reload((BaseShaderPass)pass);
         }
      }
   }

   private void register(String id, ShaderPass pass) {
      this.passes.put(id, pass);
   }

   public void render(String id, Runnable draw) {
      ShaderPass pass = this.getPass(id);
      if (pass != null) {
         pass.render(draw);
      } else if (draw != null && !RenderUtils.isVulkan()) {
         // VulkanMod: no shader passes are registered. Running the draw
         // unflushed piled vertices into ColorOutlineBufferSource every frame
         // until BufferBuilder overflowed (>16777215) and crashed the client.
         draw.run();
      }
   }

   public static void finishFeatureRendering() {

      FeatureRenderDispatcher dispatcher = getFeatureDispatcher();
      //#if MC_26_2
      dev.tealaxdev.china.client.render.RenderUtils.drawWithVanillaDepth(
         () -> dispatcher.renderAllFeatures(getSubmitNodes()));
      //#else
      dispatcher.renderAllFeatures();
      //#endif

      ColorSubmitNodeStorage nodes = getSubmitNodes();
      //#if MC_26_2
      nodes.getSubmitsPerOrder().clear();
      //#else
      nodes.endFrame();
      //#endif
   }

   public static void setRenderColor(int color) {

      getBufferSource()
         .setColorArgb(color);
      getSubmitNodes()
         .setColorArgb(color);
   }

}
//#endif
