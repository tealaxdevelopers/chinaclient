//#if MC_26_2
package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.SequencedMap;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * 26.2 compatibility shim.
 *
 * <p>Vanilla 26.2 removed MultiBufferSource in favour of the SubmitNodeCollector
 * feature system. The shared client source still speaks this API, so the type is
 * re-declared here (only for the 26.2 target) to keep it compiling. The buffers
 * are inert: geometry routed through them draws nothing on 26.2 until the
 * individual features are ported to SubmitNodeCollector.
 */
public interface MultiBufferSource {
   VertexConsumer getBuffer(RenderType renderType);

   static BufferSource immediate(ByteBufferBuilder buffer) {
      return new BufferSource(buffer, new Object2ObjectLinkedOpenHashMap<>());
   }

   class BufferSource implements MultiBufferSource {
      public final ByteBufferBuilder sharedBuffer;
      public final SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers;

      public BufferSource(ByteBufferBuilder sharedBuffer, SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers) {
         this.sharedBuffer = sharedBuffer;
         this.fixedBuffers = fixedBuffers;
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         return NoOpVertexConsumer.INSTANCE;
      }

      public void endBatch() {
      }

      public void endBatch(RenderType renderType) {
      }

      public void endLastBatch() {
      }
   }
}
//#endif
