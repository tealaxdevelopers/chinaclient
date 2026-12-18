//#if MC_26_2
package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.tealaxdev.china.client.render.MeshDrawContext;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;
import java.util.SequencedMap;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * 26.2 compatibility shim.
 *
 * <p>Vanilla 26.2 removed MultiBufferSource in favour of the SubmitNodeCollector
 * feature system. The shared client source still speaks this API, so the type is
 * re-declared here (only for the 26.2 target) and backed by real vertex builders:
 * {@link BufferSource} batches per render type and replays each finished mesh
 * through {@link MeshDrawContext}, which executes it on the 26.2 staged vertex
 * buffer. Geometry written through this shim therefore still draws.
 */
public interface MultiBufferSource {
   VertexConsumer getBuffer(RenderType renderType);

   static BufferSource immediate(ByteBufferBuilder buffer) {
      return new BufferSource(buffer, new Object2ObjectLinkedOpenHashMap<>());
   }

   class BufferSource implements MultiBufferSource {
      public final ByteBufferBuilder sharedBuffer;
      public final SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers;
      private final Map<RenderType, BufferBuilder> builders = new Object2ObjectLinkedOpenHashMap<>();

      public BufferSource(ByteBufferBuilder sharedBuffer, SequencedMap<RenderType, ByteBufferBuilder> fixedBuffers) {
         this.sharedBuffer = sharedBuffer;
         this.fixedBuffers = fixedBuffers;
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         BufferBuilder builder = this.builders.get(renderType);
         if (builder == null) {
            ByteBufferBuilder source = this.fixedBuffers.getOrDefault(renderType, this.sharedBuffer);
            builder = new BufferBuilder(source, renderType.primitiveTopology(), renderType.format());
            this.builders.put(renderType, builder);
         }
         return builder;
      }

      public void endBatch() {
         // endBatch(RenderType) removes from the map; iterate over a copy of the
         // keys so the order of the original writes is preserved.
         for (RenderType renderType : new java.util.ArrayList<>(this.builders.keySet())) {
            this.endBatch(renderType);
         }
      }

      public boolean hasPending() {
         return !this.builders.isEmpty();
      }

      public void endBatch(RenderType renderType) {
         BufferBuilder builder = this.builders.remove(renderType);
         if (builder == null) {
            return;
         }
         MeshData mesh = builder.build();
         if (mesh != null) {
            MeshDrawContext.draw(renderType, mesh);
         }
      }

      public void endLastBatch() {
         RenderType last = null;
         for (RenderType renderType : this.builders.keySet()) {
            last = renderType;
         }
         if (last != null) {
            this.endBatch(last);
         }
      }
   }
}
//#endif
