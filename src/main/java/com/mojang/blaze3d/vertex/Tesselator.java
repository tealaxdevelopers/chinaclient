//#if MC_26_2
package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.PrimitiveTopology;

/**
 * 26.2 compatibility shim.
 *
 * <p>Vanilla 26.2 removed Tesselator together with the immediate-mode upload
 * path. The shared client source still creates BufferBuilders through it, so a
 * minimal replacement is provided for the 26.2 target only. One shared
 * {@link ByteBufferBuilder} backs every builder (like vanilla's old
 * Tesselator); whatever draws their meshes is responsible for closing them,
 * which releases the bytes back for the next begin.
 */
public final class Tesselator {
   private static final Tesselator INSTANCE = new Tesselator();
   private final ByteBufferBuilder buffer = new ByteBufferBuilder(786432);

   private Tesselator() {
   }

   public static Tesselator getInstance() {
      return INSTANCE;
   }

   public BufferBuilder begin(PrimitiveTopology topology, VertexFormat format) {
      return new BufferBuilder(this.buffer, topology, format);
   }
}
//#endif
