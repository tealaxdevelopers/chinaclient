package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.VertexConsumer;
//#if MC_1_21_8
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
//#endif
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;

public class NoOpOutlineBufferSource extends OutlineBufferSource {
   public static final NoOpOutlineBufferSource INSTANCE = new NoOpOutlineBufferSource();

   @Override
   public void endOutlineBatch() {
   }

   private NoOpOutlineBufferSource() {
      //#if MC_1_21_8
      super(ClientAccess.cnclientMinecraft.renderBuffers().bufferSource());
      //#endif
   }

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }
}
