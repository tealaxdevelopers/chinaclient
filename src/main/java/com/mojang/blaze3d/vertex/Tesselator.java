//#if MC_26_2
package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.PrimitiveTopology;

/**
 * 26.2 compatibility shim.
 *
 * <p>Vanilla 26.2 removed Tesselator together with the immediate-mode upload
 * path. The shared client source still creates BufferBuilders through it, so a
 * minimal replacement is provided for the 26.2 target only. The builders are
 * real (backed by a segmented ByteBufferBuilder); whatever draws their meshes
 * is responsible for closing them.
 */
public final class Tesselator {
   private static final Tesselator INSTANCE = new Tesselator();

   private Tesselator() {
   }

   public static Tesselator getInstance() {
      return INSTANCE;
   }

   public BufferBuilder begin(PrimitiveTopology topology, VertexFormat format) {
      return new BufferBuilder(new ByteBufferBuilder(786432), topology, format);
   }
}
//#endif
