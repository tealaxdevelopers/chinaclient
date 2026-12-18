//#if MC_26_2
package dev.tealaxdev.china.mixin;

// 26.2 removed OutlineBufferSource; the accessor has no target.
public class OutlineBufferSourceAccessor {
}
//#else
package dev.tealaxdev.china.mixin;

import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(OutlineBufferSource.class)
public interface OutlineBufferSourceAccessor {
   @Accessor("outlineBufferSource")
   BufferSource getParent();
}
//#endif
