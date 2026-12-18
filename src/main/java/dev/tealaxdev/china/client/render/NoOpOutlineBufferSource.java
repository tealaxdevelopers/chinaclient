package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.VertexConsumer;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.OutlineBufferSource;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;

//#if MC_26_2
// 26.2 removed MultiBufferSource/OutlineBufferSource: outlines are submitted
// through SubmitNodeCollector instead.
public class NoOpOutlineBufferSource {
//#else
public class NoOpOutlineBufferSource extends OutlineBufferSource {
//#endif
   public static final NoOpOutlineBufferSource INSTANCE = new NoOpOutlineBufferSource();

//#if MC_26_2
//#else
   @Override
//#endif
   public void endOutlineBatch() {
   }

   private NoOpOutlineBufferSource() {
//#if MC_1_21_8
      super(ClientAccess.mc().renderBuffers().bufferSource());
//#endif
   }

//#if MC_26_2
//#else
   @Override
//#endif
   public VertexConsumer getBuffer(RenderType renderType) {
      return NoOpVertexConsumer.INSTANCE;
   }
}
