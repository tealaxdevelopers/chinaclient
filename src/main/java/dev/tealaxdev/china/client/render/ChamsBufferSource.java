package dev.tealaxdev.china.client.render;

import dev.tealaxdev.china.client.utils.inventory.NoOpVertexConsumer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ChamsBufferSource extends BufferSource {
   public static final ChamsBufferSource INSTANCE = new ChamsBufferSource();
   private final Object2ObjectOpenHashMap<RenderType, VertexConsumer> consumersByRenderType = new Object2ObjectOpenHashMap<>();

   ChamsBufferSource() {
      super(null, null);
   }

   @Override
   public VertexConsumer getBuffer(RenderType renderType) {
      // OutputTarget/ITEM_ENTITY_TARGET was introduced with the render-type
      // rewrite in 1.21.9; without it all chams consumers stay local.
      return this.consumersByRenderType.computeIfAbsent(renderType, ignored -> new ChamsVertexConsumer());
   }

   public void clear() {
      this.consumersByRenderType.clear();
   }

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
}
