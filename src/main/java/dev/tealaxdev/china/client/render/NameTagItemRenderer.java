package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientAccess;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
//#endif
//#if MC_1_21_8
//#else
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;

public final class NameTagItemRenderer {
//#if MC_1_21_8
   private static final NameTagBufferSource buffers = new NameTagBufferSource();

   private NameTagItemRenderer() {
   }

   public static BufferSource getBuffers() {
      return buffers;
   }

   public static void flush() {
      buffers.endBatch();
   }
//#else
   private static final SubmitNodeStorage submitNodes = new SubmitNodeStorage();
//#if MC_26_2
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      ClientAccess.mc().gameRenderer.renderBuffers(),
      ClientAccess.mc().getModelManager(),
      ClientAccess.mc().getAtlasManager(),
      ClientAccess.mc().font,
      ClientAccess.mc().gameRenderer.gameRenderState()
   );
//#else
   private static final NameTagBufferSource buffers = new NameTagBufferSource();
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      submitNodes,
//#if MC_1_21_11
      ClientAccess.mc().getBlockRenderer(),
//#else
      ClientAccess.mc().getModelManager(),
//#endif
      buffers,
      ClientAccess.mc().getAtlasManager(),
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

   private NameTagItemRenderer() {
   }

   public static SubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static void flush() {
//#if MC_26_2
      RenderUtils.drawWithVanillaDepth(() -> featureDispatcher.renderAllFeatures(submitNodes));
      submitNodes.getSubmitsPerOrder().clear();
//#else
      featureDispatcher.renderAllFeatures();
      buffers.endBatch();
      submitNodes.endFrame();
//#endif
   }
//#endif

//#if MC_26_2
//#else
   private static final class NameTagBufferSource extends BufferSource {
      private NameTagBufferSource() {
         super(new ByteBufferBuilder(786432), new Object2ObjectLinkedOpenHashMap<>());
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         RenderType itemType = ClientRenderTypes.nameTagItem(renderType);
//#if MC_1_21_8
         // ItemRenderer.getFoilBuffer asks for the glint buffer and the item buffer at the same
         // time and writes into both. Glint types must therefore own a fixed buffer; as shared
         // types the item request would end the glint builder mid-write, which dropped every
         // enchanted item (armor) from the nametag.
         if (isGlintType(itemType)) {
            this.fixedBuffers.computeIfAbsent(itemType, type -> new ByteBufferBuilder(type.bufferSize()));
         }
//#else
         if (ClientRenderPipelines.isGlint(itemType.state.pipeline)) {
            this.fixedBuffers.computeIfAbsent(itemType, type -> new ByteBufferBuilder(type.bufferSize()));
         }
//#endif
         return super.getBuffer(itemType);
      }
//#if MC_1_21_8
      private static boolean isGlintType(RenderType renderType) {
         return renderType == RenderType.glint()
            || renderType == RenderType.glintTranslucent()
            || renderType == RenderType.entityGlint()
            || renderType == RenderType.armorEntityGlint();
      }
//#endif
   }
//#endif
}
