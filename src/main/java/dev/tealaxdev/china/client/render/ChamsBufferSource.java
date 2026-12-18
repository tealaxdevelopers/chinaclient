package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
//#if MC_26_2
//#else
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
//#endif
import net.minecraft.client.renderer.rendertype.RenderType;

//#if MC_26_2
// 26.2 removed MultiBufferSource: chams geometry is submitted through the
// SubmitNodeCollector path instead, so this class only keeps its capture map.
public final class ChamsBufferSource {
//#else
public final class ChamsBufferSource extends BufferSource {
//#endif
   public static final ChamsBufferSource INSTANCE = new ChamsBufferSource();
   private final Object2ObjectOpenHashMap<RenderType, VertexConsumer> consumersByRenderType = new Object2ObjectOpenHashMap<>();

   ChamsBufferSource() {
//#if MC_26_2
//#else
      super(null, null);
//#endif
   }

//#if MC_26_2
//#else
   @Override
//#endif
   public VertexConsumer getBuffer(RenderType renderType) {
      // OutputTarget/ITEM_ENTITY_TARGET was introduced with the render-type
      // rewrite in 1.21.9; without it all chams consumers stay local.
      return this.consumersByRenderType.computeIfAbsent(renderType, ignored -> new ChamsVertexConsumer());
   }

   public void clear() {
      this.consumersByRenderType.clear();
   }

//#if MC_26_2
//#else
   // The shared BufferSource would dereference the null sharedBuffer/fixedBuffers
   // passed to super(); every consumer here is capture-only, so there is never a
   // real batch to end. Layers that end their batch mid-render must not NPE.
   @Override
   public void endBatch() {
   }

   @Override
   public void endBatch(RenderType renderType) {
   }

   @Override
   public void endLastBatch() {
   }
//#endif
}
