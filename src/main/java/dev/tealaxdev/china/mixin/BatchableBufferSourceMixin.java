//#if MC_26_2
package dev.tealaxdev.china.mixin;

// ImmediatelyFast 26.2 no longer exposes BatchableBufferSource; the cleanup mixin has no target.
public class BatchableBufferSourceMixin {
}
//#else
//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

/**
 * ImmediatelyFast 1.12.x (1.21.8) exposes its pending-buffer field as a
 * non-private field, which Mixin refuses to alias in a {@code @Shadow}, and it
 * has no {@code ByteBufferBuilderPool} to hand the builders back to. The mixin
 * is therefore dropped from the 1.21.x metadata; BufferSourceUtils guards the
 * cleanup with an {@code instanceof BufferSourceCleanup} check, so vanilla
 * buffer sources still get cleaned.
 */
public class BatchableBufferSourceMixin {
}
//#else
package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import dev.tealaxdev.china.client.render.BufferSourceCleanup;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.raphimc.immediatelyfast.feature.core.BatchableBufferSource;
import net.raphimc.immediatelyfast.feature.core.ByteBufferBuilderPool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(BatchableBufferSource.class)
public class BatchableBufferSourceMixin implements BufferSourceCleanup {
   // ImmediatelyFast renamed these fields (dynamicBuffers/activeRenderTypes -> pendingBuffers/activeLayers).
   // aliases keep older IF builds working without a second mixin.
   @Shadow(remap = false, aliases = {"pendingBuffers"})
   @Final
   private Map dynamicBuffers;
   @Shadow(remap = false, aliases = {"activeLayers"})
   @Final
   private Set activeRenderTypes;

   @Override
   public void cnclient$cleanAll() {
      for (Object activeRenderType : this.activeRenderTypes) {
         RenderType renderType = (RenderType)activeRenderType;
         ReferenceSet builders = (ReferenceSet)this.dynamicBuffers.remove(renderType);
         if (builders != null) {
            for (Object activeBuilder : builders) {
               BufferBuilder builder = (BufferBuilder)activeBuilder;
               MeshData mesh = builder.build();
               if (mesh != null) {
                  mesh.close();
               }
               // Same order as ImmediatelyFast's own BatchableBufferSource.close():
               // the mesh still owns the buffer until it is closed, so the
               // builder may only go back to the pool afterwards.
               ByteBufferBuilderPool.returnBufferBuilderSafe(builder.buffer);
            }

            builders.clear();
         }
      }
   }
}
//#endif
//#endif
