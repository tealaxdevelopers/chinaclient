 

















package grim.mixins;

import a.je;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import grim.mixin.Mixin;
import java.util.Optional;
import org.joml.Vector4fc;

@Mixin(target = "com.mojang.blaze3d.systems.RenderPass")
public abstract class RenderPassMixin {
    
    
    public void setPipeline(RenderPipeline renderPipeline) {
        RenderPipeline renderPipeline2 = renderPipeline;
        ColorTargetState[] colorTargetStateArray = (renderPipeline = je.c((RenderPipeline)renderPipeline2)).getColorTargetStates();
        if (colorTargetStateArray.length != this.colorAttachments.size()) {
            throw new IllegalStateException("Render pass color attachment count must match pipeline color target state count.");
        }
        for (int i = 0; i < this.colorAttachments.size(); ++i) {
            ColorTargetState colorTargetState;
            RenderPassDescriptor.Attachment<Optional<Vector4fc>> attachment = this.colorAttachments.get(i);
            if (attachment == null || (colorTargetState = colorTargetStateArray[i]) != null && colorTargetState.format() == attachment.textureView().texture().getFormat()) continue;
            throw new IllegalStateException("Render pass color attachment " + i + " format doesn't match pipeline format.");
        }
        this.backend.setPipeline(renderPipeline);
        CancellableEvent event = new CancellableEvent(false);
        je.d((RenderPass)this);
        if (event.isCancelled()) {
            return;
        }
    }

}
