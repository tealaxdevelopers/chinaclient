 
















package net.minecraft.client.renderer.rendertype;

import a.F0;
import b.b;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.StagedVertexBuffer;

public record PreparedRenderType(RenderPipeline pipeline, OutputTarget outputTarget, GpuBufferSlice dynamicTransforms, ScissorState scissorState, List<Texture> textures) {
    public void drawFromBuffer(StagedVertexBuffer.ExecuteInfo executeInfo) {
        this.drawFromBuffer(executeInfo.vertexBuffer(), executeInfo.indexBuffer(), executeInfo.indexType(), executeInfo.baseVertex(), executeInfo.firstIndex(), executeInfo.indexCount());
    }

    public void drawFromBuffer(GpuBuffer gpuBuffer, GpuBuffer gpuBuffer2, IndexType indexType, int n, int n2, int n3) {
        GpuTextureView gpuTextureView;
        b b2 = new b(true);
        if (F0.E((PreparedRenderType)this, (GpuBuffer)gpuBuffer, (GpuBuffer)gpuBuffer2, (IndexType)indexType, (int)n, (int)n2, (int)n3)) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        RenderTarget renderTarget = this.outputTarget.getRenderTarget();
        GpuTextureView gpuTextureView2 = gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : renderTarget.getColorTextureView();
        GpuTextureView gpuTextureView3 = renderTarget.useDepth ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : renderTarget.getDepthTextureView()) : null;
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Immediate draw with " + String.valueOf(this.pipeline), gpuTextureView, Optional.empty(), gpuTextureView3, OptionalDouble.empty());){
            renderPass.setPipeline(this.pipeline);
            if (this.scissorState.enabled()) {
                renderPass.enableScissor(this.scissorState.x(), this.scissorState.y(), this.scissorState.width(), this.scissorState.height());
            }
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("DynamicTransforms", this.dynamicTransforms);
            renderPass.setVertexBuffer(0, gpuBuffer.slice());
            for (Texture texture : this.textures) {
                renderPass.bindTexture(texture.name, texture.textureView, texture.sampler);
            }
            renderPass.setIndexBuffer(gpuBuffer2, indexType);
            renderPass.drawIndexed(n3, 1, n2, n, 0);
        }
    }
}
