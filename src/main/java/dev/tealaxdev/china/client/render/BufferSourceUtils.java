package dev.tealaxdev.china.client.render;

import net.minecraft.client.renderer.MultiBufferSource;

public final class BufferSourceUtils {
   private BufferSourceUtils() {
   }

//#if MC_26_2
   private static final MultiBufferSource.BufferSource GAME_BUFFERS =
      MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.ByteBufferBuilder(786432));

   public static MultiBufferSource.BufferSource getEntityBuffers() {
      return GAME_BUFFERS;
   }

   public static boolean hasPending() {
      return GAME_BUFFERS.hasPending();
   }
//#else
   public static void cleanup(MultiBufferSource source) {
      if (source instanceof BufferSourceCleanup cleanup) {
         cleanup.cnclient$cleanAll();
      }
   }
//#endif
}
