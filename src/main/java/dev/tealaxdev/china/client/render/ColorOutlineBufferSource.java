package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

//#if MC_26_2
//#else
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//#endif
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import java.util.function.Supplier;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.MultiBufferSource;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;

//#if MC_26_2
// 26.2 removed MultiBufferSource; geometry goes through SubmitNodeCollector.
// Keep the colour bookkeeping so shader passes compile, but hand out inert
// buffers: the outline pass draws nothing on this target.
public class ColorOutlineBufferSource {
//#else
public class ColorOutlineBufferSource implements MultiBufferSource {
//#endif
//#if MC_26_2
//#else
   private final BufferSource buffers = MultiBufferSource.immediate(
      new ByteBufferBuilder(1536)
   );
//#endif
   private int colorArgb;
   private boolean colorSet;

   public int getColorArgb() {
      return this.colorArgb;
   }

   public void endBatchAndClean() {
//#if MC_26_2
//#else
      this.buffers.endBatch();
      BufferSourceUtils.cleanup(
         this.buffers
      );
//#endif
   }

   public void reset() {
      this.colorSet = false;
   }

   public boolean hasColor() {
      return this.colorSet;
   }

//#if MC_26_2
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }
//#else
   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      if (renderType.isOutline()) {
         return new ColorOutlineBufferSource.OutlineVertexConsumer(
            this, this.buffers.getBuffer(renderType)
         );
      }

      Optional<RenderType> outlineType = renderType.outline();
      return outlineType.isPresent()
         ? new ColorOutlineBufferSource.OutlineVertexConsumer(
            this,
            this.buffers.getBuffer(outlineType.get())
         )
         : NoOpVertexConsumer.INSTANCE;
   }
//#endif

   public void setColorArgb(int argb) {
      this.colorArgb = argb;
      this.colorSet = true;
   }

//#if MC_26_2
   public static class SuppliedBufferSource {
      public SuppliedBufferSource(Supplier<? extends ColorOutlineBufferSource> sourceSupplier) {
      }

      public VertexConsumer getBuffer(RenderType renderType) {
         return NoOpVertexConsumer.INSTANCE;
      }
   }
//#else
   public static class SuppliedBufferSource extends BufferSource {
      private final Supplier<? extends MultiBufferSource> sourceSupplier;

      public SuppliedBufferSource(Supplier<? extends MultiBufferSource> sourceSupplier) {
         super(null, null);
         this.sourceSupplier = sourceSupplier;
      }

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         return this.sourceSupplier.get()
            .getBuffer(renderType);
      }

      @Override
      public void endBatch() {
      }

      @Override
      public void endBatch(RenderType renderType) {
      }

   }
//#endif

   private record OutlineVertexConsumer(
      ColorOutlineBufferSource source,
      VertexConsumer delegate
   ) implements VertexConsumer {

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate
            .addVertex(x, y, z)
            .setColor(
               this.source
                  .getColorArgb()
            );
         return this;
      }

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         return this;
      }

      @Override
      public VertexConsumer setColor(int argb) {
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }

      @Override
      public VertexConsumer setLineWidth(float width) {
         return this;
      }
   }
}
