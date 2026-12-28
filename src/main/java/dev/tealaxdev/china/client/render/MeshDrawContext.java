package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.rendertype.RenderType;
//#if MC_26_2
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import dev.tealaxdev.china.client.ClientAccess;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.renderer.StagedVertexBuffer;
//#endif

public final class MeshDrawContext {
   private static final MeshBuffer SHARED_BUFFER = MeshBuffer.create();
   private static RenderType currentRenderType;
//#if MC_26_2
   private static StagedVertexBuffer stagedBuffer;
//#endif

   public static RenderType getRenderType() {
      return currentRenderType;
   }

   public static void draw(MeshData mesh) {
      RenderSystem.assertOnRenderThread();
//#if MC_1_21_11
      getRenderType().draw(mesh);
//#else
      // MC 26.1.2: acumular; GameRendererMixin drena despues del pase gui.
      GuiDeferredDraws.submit(getRenderType(), mesh);
//#endif
   }

//#if MC_26_2
   /**
    * Draws {@code mesh} with {@code renderType} right away and releases the mesh.
    *
    * <p>26.2 removed {@code RenderType#draw(MeshData)}; the mesh is replayed into
    * a staged vertex draw and executed against the current projection/model-view
    * state, which keeps every immediate draw working on that target.
    *
    * @param renderType render type whose pipeline/textures should draw
    * @param mesh built vertex data; closed by this method
    */
   public static void draw(RenderType renderType, MeshData mesh) {
      if (mesh == null) {
         return;
      }
      if (renderType == null) {
         mesh.close();
         return;
      }
      com.mojang.blaze3d.systems.ScissorState scissor = RenderSystem.getScissorStateForRenderTypeDraws();
      boolean clipped = scissor.enabled();
      int clipX = scissor.x();
      int clipY = scissor.y();
      int clipWidth = scissor.width();
      int clipHeight = scissor.height();
      // 26.2 rejects a scissor that is empty or leaves the render area, which
      // happens with GUI panels that hang off the screen or are fully collapsed.
      int left = 0;
      int bottom = 0;
      int right = 0;
      int top = 0;
      if (clipped) {
         var target = renderType.outputTarget().getRenderTarget();
         left = Math.max(clipX, 0);
         bottom = Math.max(clipY, 0);
         right = Math.min(clipX + clipWidth, target.width);
         top = Math.min(clipY + clipHeight, target.height);
         if (right <= left || top <= bottom) {
            mesh.close();
            return;
         }
      }
      StagedVertexBuffer staged = staged();
      try {
         if (clipped) {
            // prepare() snapshots the scissor state, so clamp it first.
            scissor.enable(left, bottom, right - left, top - bottom);
         }
         MeshData.DrawState state = mesh.drawState();
         StagedVertexBuffer.Draw draw = staged.appendDraw(state.format(), state.primitiveTopology());
         replay(mesh, state, staged.getVertexBuilder(draw));
         staged.upload();
         StagedVertexBuffer.ExecuteInfo executeInfo = staged.getExecuteInfo(draw);
         if (executeInfo != null) {
            renderType.prepare().drawFromBuffer(executeInfo);
         }
      } catch (RuntimeException failure) {
         ClientAccess.logger.warn("cnclient: dropped a " + renderType + " mesh that could not be replayed", failure);
      } finally {
         mesh.close();
         staged.endDraw();
         if (clipped) {
            scissor.enable(clipX, clipY, clipWidth, clipHeight);
         }
      }
   }

   /**
    * Releases the staging buffers used by the previous frame. Called once per
    * rendered frame; a pool is only recycled after its GPU fence has signalled.
    */
   public static void endFrame() {
      if (stagedBuffer != null) {
         stagedBuffer.endFrame();
      }
   }

   private static StagedVertexBuffer staged() {
      if (stagedBuffer == null) {
         // A private staging buffer keeps the client's immediate draws out of
         // the vanilla per-frame one: the GUI frame still owns that buffer
         // between upload() and endDraw() while deferred draws drain.
         stagedBuffer = new StagedVertexBuffer(() -> "cnclient immediate", 1048576);
      }
      return stagedBuffer;
   }

   /**
    * Replays the raw vertex data of a mesh into a {@link VertexConsumer} using
    * the element layout recorded by the buffer builder.
    */
   private static void replay(MeshData mesh, MeshData.DrawState state, VertexConsumer out) {
      VertexFormat format = state.format();
      int vertexSize = format.getVertexSize();
      ByteBuffer buffer = mesh.vertexBuffer().duplicate().order(ByteOrder.nativeOrder());
      int base = buffer.position();
      for (int vertex = 0; vertex < state.vertexCount(); vertex++) {
         int vertexOffset = base + vertex * vertexSize;
         for (VertexFormatElement element : format.getElements()) {
            int offset = vertexOffset + element.offset();
            switch (element.name()) {
               case "Position" -> out.addVertex(
                  buffer.getFloat(offset),
                  buffer.getFloat(offset + 4),
                  buffer.getFloat(offset + 8)
               );
               // Stored as R, G, B, A bytes; setColor(int) expects ARGB, so an int
               // read would swap red and blue.
               case "Color" -> out.setColor(
                  buffer.get(offset) & 0xFF,
                  buffer.get(offset + 1) & 0xFF,
                  buffer.get(offset + 2) & 0xFF,
                  buffer.get(offset + 3) & 0xFF
               );
               case "UV0" -> out.setUv(
                  buffer.getFloat(offset),
                  buffer.getFloat(offset + 4)
               );
               case "UV1" -> {
                  int packed = buffer.getInt(offset);
                  out.setUv1(packed & 0xFFFF, packed >>> 16);
               }
               case "UV2" -> {
                  int packed = buffer.getInt(offset);
                  out.setUv2(packed & 0xFFFF, packed >>> 16);
               }
               case "Normal" -> out.setNormal(
                  buffer.get(offset) / 127.0F,
                  buffer.get(offset + 1) / 127.0F,
                  buffer.get(offset + 2) / 127.0F
               );
               case "LineWidth" -> out.setLineWidth(buffer.getFloat(offset));
               default -> throw new IllegalStateException("Unknown vertex element " + element.name());
            }
         }
      }
   }

//#endif
   public static void setRenderType(RenderType renderType) {
      currentRenderType = renderType;
   }

   public static void draw(BufferBuilder builder) {
      draw(builder.buildOrThrow());
   }

   public static MeshBuffer getBuffer() {
      return SHARED_BUFFER;
   }
}

