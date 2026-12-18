package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.VertexConsumer;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;

//#if MC_26_2
// 26.2 removed MultiBufferSource: there is no batch to discard any more.
public class DiscardingBufferSource {
//#else
public class DiscardingBufferSource extends BufferSource {
//#endif
   public static final DiscardingBufferSource INSTANCE = new DiscardingBufferSource();

//#if MC_26_2
//#else
   @Override
//#endif
   public void endBatch(RenderType renderType) {
   }

   private DiscardingBufferSource() {
//#if MC_26_2
//#else
      super(null, null);
//#endif
   }

//#if MC_26_2
//#else
   @Override
//#endif
   public void endBatch() {
   }

//#if MC_26_2
//#else
   @Override
//#endif
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }
}
