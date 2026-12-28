//#if MC_26_2
package dev.tealaxdev.china.mixin;

import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FeatureRenderDispatcher.class)
public interface FeatureRenderDispatcherAccessor {
   @Mutable
   @Accessor("stagedVertexBuffer")
   void cnclient$setStagedVertexBuffer(StagedVertexBuffer buffer);

   @Accessor("preparedFrame")
   FeatureRenderDispatcher.PreparedFrame cnclient$getPreparedFrame();
}
//#else
// Only 26.2 shares one staged vertex buffer between feature dispatchers.
package dev.tealaxdev.china.mixin;
//#endif
