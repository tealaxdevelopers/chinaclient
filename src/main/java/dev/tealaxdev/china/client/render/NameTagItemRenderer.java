/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.ClientAccess;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class NameTagItemRenderer {
   private static final SubmitNodeStorage submitNodes = new SubmitNodeStorage();
   private static final NameTagBufferSource buffers = new NameTagBufferSource();
   private static final FeatureRenderDispatcher featureDispatcher = new FeatureRenderDispatcher(
      submitNodes,
      ClientAccess.cnclientMinecraft.getModelManager(),
      buffers,
      ClientAccess.cnclientMinecraft.getAtlasManager(),
      NoOpOutlineBufferSource.INSTANCE,
      DiscardingBufferSource.INSTANCE,
      ClientAccess.cnclientMinecraft.font,
      ClientAccess.cnclientMinecraft.gameRenderer.getGameRenderState()
   );

   private NameTagItemRenderer() {
   }

   public static SubmitNodeStorage getSubmitNodes() {
      return submitNodes;
   }

   public static void flush() {
      featureDispatcher.renderAllFeatures();
      buffers.endBatch();
      submitNodes.endFrame();
   }

   private static final class NameTagBufferSource extends BufferSource {
      private NameTagBufferSource() {
         super(new ByteBufferBuilder(786432), new Object2ObjectLinkedOpenHashMap<>());
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         RenderType itemType = ClientRenderTypes.nameTagItem(renderType);
         if (ClientRenderPipelines.isGlint(itemType.state.pipeline)) {
            this.fixedBuffers.computeIfAbsent(itemType, type -> new ByteBufferBuilder(type.bufferSize()));
         }
         return super.getBuffer(itemType);
      }
   }
}
