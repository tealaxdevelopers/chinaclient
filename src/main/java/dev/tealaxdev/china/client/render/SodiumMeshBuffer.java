package dev.tealaxdev.china.client.render;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import org.lwjgl.system.MemoryStack;

public class SodiumMeshBuffer extends MeshBuffer implements VertexBufferWriter {
   public SodiumMeshBuffer(int capacity) {
      super(capacity);
   }

   @Override
   public void push(MemoryStack stack, long vertices, int vertexCount, VertexFormat format) {
      // canUseIntrinsics() is false, so Sodium's VertexBufferWriter factories
      // never hand vertices to this writer. Fail loudly if a caller does
      // anyway instead of silently dropping the geometry.
      throw new UnsupportedOperationException("SodiumMeshBuffer does not accept intrinsic vertex pushes");
   }

   @Override
   public boolean canUseIntrinsics() {
      return false;
   }

}
