package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import dev.tealaxdev.china.client.ClientAccess;
import net.minecraft.client.renderer.rendertype.RenderType;

public class MeshBuffer implements VertexConsumer {
   private final ByteBufferBuilder byteBuffer;
   protected BufferBuilder builder;
   private Mode mode;
   private VertexFormat format;

   public static MeshBuffer create(int capacity) {
      return new MeshBuffer(capacity);
   }

   public BufferBuilder getBuilder() {
      if (this.builder == null) {
         if (this.mode == null
            || this.format == null) {
            throw new IllegalArgumentException("Tried to invoke empty not caching buffer");
         }

         this.builder = new BufferBuilder(
            this.byteBuffer,
            this.mode,
            this.format
         );
      }

      return this.builder;
   }

   public boolean isBuilding() {
      return this.builder != null;
   }

   public MeshData build() {
      if (this.builder == null) {
         throw new IllegalArgumentException("Tried to end empty buffer");
      }

      MeshData mesh = this.builder.build();
      this.builder = null;
      return mesh;
   }

   public static MeshBuffer create() {
      return create(786432);
   }

   @Override
   public VertexConsumer setNormal(float x, float y, float z) {
      return this.getBuilder().setNormal(x, y, z);
   }

   @Override
   public VertexConsumer addVertex(float x, float y, float z) {
      return this.getBuilder().addVertex(x, y, z);
   }

   @Override
   public VertexConsumer setLineWidth(float lineWidth) {
      //#if MC_1_21_8
      return this;
      //#else
      return this.getBuilder().setLineWidth(lineWidth);
      //#endif
   }

   @Override
   public VertexConsumer setColor(int color) {
      return this.getBuilder().setColor(color);
   }

   @Override
   public VertexConsumer setUv(float u, float v) {
      return this.getBuilder().setUv(u, v);
   }

   protected MeshBuffer(int capacity) {
      this.byteBuffer = new ByteBufferBuilder(capacity);
   }

   public boolean isEmpty() {
      return this.builder == null;
   }

   public MeshBuffer setFormat(
      Mode mode, VertexFormat format
   ) {
      this.mode = mode;
      this.format = format;
      return this;
   }

   public static void draw(BufferBuilder builder) {
      if (builder != null) {
         try {
            MeshData mesh = builder.build();
            if (mesh != null) {
               MeshDrawContext.draw(mesh);
            }
         } catch (IllegalStateException failure) {
            // Buffer was never begun or already flushed; nothing to draw.
            ClientAccess.logger.warn("MeshBuffer: dropping geometry that could not be built", failure);
         }
      }
   }

   public static void draw(MeshBuffer buffer) {
      if (buffer.isBuilding()) {
         draw(
            buffer.builder
         );
         buffer.builder = null;
      }
   }

   public BufferBuilder begin(Mode mode, VertexFormat format) {
      // Starting a new mesh abandons the previous builder; release the bytes
      // it reserved in the shared ByteBufferBuilder first, otherwise every
      // unfinished frame leaks a chunk of the buffer.
      this.abort();
      this.builder = new BufferBuilder(
         this.byteBuffer, mode, format
      );
      return this.builder;
   }

   public void draw(RenderType renderType) {
      if (this.builder != null) {
         // Only a failed build may reclaim the reserved bytes: a draw failure
         // happens after the mesh owns that region, so it must not touch the
         // shared ByteBufferBuilder's write pointer again.
         MeshData mesh;
         try {
            mesh = this.builder.build();
         } catch (IllegalStateException failure) {
            // Hand the reserved bytes back so the next mesh does not inherit them.
            ByteBufferBuilder.Result leftover = this.byteBuffer.build();
            if (leftover != null) {
               leftover.close();
            }
            ClientAccess.logger.warn("MeshBuffer: dropping geometry that could not be built", failure);
            return;
         } finally {
            this.builder = null;
         }
         if (mesh != null) {
            //#if MC_26_2
            MeshDrawContext.draw(renderType, mesh);
            //#else
            renderType.draw(mesh);
            //#endif
         }
      }
   }

   @Override
   public VertexConsumer setUv1(int overlayU, int overlayV) {
      return this.getBuilder().setUv1(overlayU, overlayV);
   }

   @Override
   public VertexConsumer setColor(int red, int green, int blue, int alpha) {
      return this.getBuilder().setColor(red, green, blue, alpha);
   }

   @Override
   public VertexConsumer setUv2(int lightU, int lightV) {
      return this.getBuilder().setUv2(lightU, lightV);
   }

   public void draw() {
      if (this.builder != null) {
         draw(
            this.builder
         );
         this.builder = null;
      }
   }

   /**
    * Releases an unfinished builder without drawing its content.
    *
    * <p>The reserved bytes are still handed back to the shared
    * {@link ByteBufferBuilder} so the next {@link #begin} starts at a clean
    * boundary; otherwise the leftover vertices would be folded into the next
    * mesh and shift every vertex after them.
    */
   public void abort() {
      if (this.builder != null) {
         try {
            MeshData mesh = this.builder.build();
            if (mesh != null) {
               mesh.close();
            }
         } catch (IllegalStateException failure) {
            // A half-written vertex cannot be built; reclaim the bytes it
            // reserved so the next mesh does not start with that vertex.
            ByteBufferBuilder.Result leftover = this.byteBuffer.build();
            if (leftover != null) {
               leftover.close();
            }
            ClientAccess.logger.warn("MeshBuffer: aborting geometry that could not be built", failure);
         } finally {
            this.builder = null;
         }
      }
   }

}
