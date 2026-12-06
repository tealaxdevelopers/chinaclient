package dev.tealaxdev.china.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import dev.tealaxdev.china.client.render.BufferSourceCleanup;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.raphimc.immediatelyfast.feature.core.BatchableBufferSource;
//#if MC_1_21_8
import net.raphimc.immediatelyfast.feature.core.BufferAllocatorPool;
//#else
import net.raphimc.immediatelyfast.feature.core.ByteBufferBuilderPool;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(BatchableBufferSource.class)
public class BatchableBufferSourceMixin implements BufferSourceCleanup {
   // ImmediatelyFast renamed these fields (dynamicBuffers/activeRenderTypes -> pendingBuffers/activeLayers).
   // aliases keep older IF builds working without a second mixin.
   @Shadow(remap = false, aliases = {"dynamicBuffers"})
   @Final
   protected Map pendingBuffers;
   @Shadow(remap = false, aliases = {"activeRenderTypes"})
   @Final
   protected Set activeLayers;

   @Override
   public void cnclient$cleanAll() {
      for (Object activeRenderType : this.activeLayers) {
         RenderType renderType = (RenderType)activeRenderType;
         ReferenceSet builders = (ReferenceSet)this.pendingBuffers.remove(renderType);
         if (builders != null) {
            for (Object activeBuilder : builders) {
               BufferBuilder builder = (BufferBuilder)activeBuilder;
               MeshData mesh = builder.build();
               //#if MC_1_21_8
               BufferAllocatorPool.returnBufferAllocatorSafe(builder.buffer);
               //#else
               ByteBufferBuilderPool.returnBufferBuilderSafe(builder.buffer);
               //#endif
               if (mesh != null) {
                  mesh.close();
               }
            }

            builders.clear();
         }
      }
   }
}
