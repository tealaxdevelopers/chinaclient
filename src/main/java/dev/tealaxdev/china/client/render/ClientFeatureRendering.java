//#if MC_26_2
package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.mixin.FeatureRenderDispatcherAccessor;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

/**
 * Draws the client's own feature dispatchers on 26.2.
 *
 * <p>Every {@link FeatureRenderDispatcher} takes the staged vertex buffer of the
 * game's {@code RenderBuffers}. While the level renders, vanilla's frame has
 * already uploaded that buffer, so a client draw fails with "Cannot append draw
 * after upload". Client dispatchers therefore get a buffer of their own.
 */
public final class ClientFeatureRendering {
   private static StagedVertexBuffer vertexBuffer;

   private ClientFeatureRendering() {
   }

   public static void render(FeatureRenderDispatcher dispatcher, SubmitNodeStorage nodes) {
      if (vertexBuffer == null) {
         vertexBuffer = new StagedVertexBuffer(() -> "CNClient feature buffer", 786432);
      }
      FeatureRenderDispatcherAccessor accessor = (FeatureRenderDispatcherAccessor) dispatcher;
      accessor.cnclient$setStagedVertexBuffer(vertexBuffer);
      try {
         RenderUtils.drawWithVanillaDepth(() -> dispatcher.renderAllFeatures(nodes));
      } catch (RuntimeException failure) {
         // A failed prepare leaves the frame open, and every later draw would
         // then fail with "PreparedFrame already in use".
         try {
            accessor.cnclient$getPreparedFrame().close();
         } catch (RuntimeException alreadyClosed) {
            failure.addSuppressed(alreadyClosed);
         }
         throw failure;
      } finally {
         nodes.getSubmitsPerOrder().clear();
      }
   }

   /** Recycles the buffer's GPU pools, as {@code RenderBuffers.endFrame} does for vanilla's. */
   public static void endFrame() {
      if (vertexBuffer != null) {
         vertexBuffer.endFrame();
      }
   }
}
//#else
package dev.tealaxdev.china.client.render;
//#endif
