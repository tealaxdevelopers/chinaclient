 
















package com.mojang.blaze3d.systems;

import a.je;
import b.b;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.IntBuffer;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.mixin.core.RenderPassAccessor;
import org.joml.Vector4fc;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VkDrawIndexedIndirectCommand;
import org.lwjgl.vulkan.VkDrawIndirectCommand;

public class RenderPass
implements AutoCloseable,
RenderPassAccessor {
    public static final int MAX_VERTEX_BUFFERS = 16;
    private final RenderPassBackend backend;
    private final GpuDeviceBackend device;
    private final DeviceFeatures deviceFeatures;
    private final DeviceLimits deviceLimits;
    private final Runnable onFinish;
    private final RenderArea renderArea;
    private boolean isClosed;
    private int pushedDebugGroups;
    private final List<RenderPassDescriptor.Attachment<Optional<Vector4fc>>> colorAttachments;

    public RenderPass(RenderPassBackend renderPassBackend, GpuDeviceBackend gpuDeviceBackend, List<RenderPassDescriptor.Attachment<Optional<Vector4fc>>> list, Runnable runnable, RenderArea renderArea) {
        this.backend = renderPassBackend;
        this.device = gpuDeviceBackend;
        this.deviceFeatures = gpuDeviceBackend.getDeviceInfo().features();
        this.deviceLimits = gpuDeviceBackend.getDeviceInfo().limits();
        this.colorAttachments = list;
        this.onFinish = runnable;
        this.renderArea = renderArea;
    }

    @Override
    public void close() {
        if (!this.isClosed) {
            this.isClosed = true;
            if (this.pushedDebugGroups > 0) {
                throw new IllegalStateException("Render pass had debug groups left open!");
            }
            this.onFinish.run();
        }
    }

    public void draw(int n, int n2, int n3, int n4) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (n4 != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        this.backend.draw(n, n2, n3, n4);
    }

    public void bindTexture(String string, GpuTextureView gpuTextureView, GpuSampler gpuSampler) {
        this.backend.bindTexture(string, gpuTextureView, gpuSampler);
    }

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
        b b2 = new b(false);
        je.d((RenderPass)this);
        if (b2.a()) {
            return;
        }
    }

    public void pushDebugGroup(Supplier<String> supplier) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        ++this.pushedDebugGroups;
        this.backend.pushDebugGroup(supplier);
    }

    public void popDebugGroup() {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (this.pushedDebugGroups == 0) {
            throw new IllegalStateException("Can't pop more debug groups than was pushed!");
        }
        --this.pushedDebugGroups;
        this.backend.popDebugGroup();
    }

    public void drawIndirect(GpuBufferSlice gpuBufferSlice, int n) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.drawIndirect()) {
            throw new UnsupportedOperationException("device does not support drawIndirect");
        }
        if (n > 1 && !this.deviceFeatures.multiDrawIndirect()) {
            throw new UnsupportedOperationException("drawCount must be one when device does not support multiDrawIndirect");
        }
        if ((gpuBufferSlice.buffer().usage() & 0x200) == 0) {
            throw new IllegalArgumentException("Indirect commands buffer must have GpuBuffer.USAGE_INDIRECT_PARAMETERS flag");
        }
        if (gpuBufferSlice.length() < (long)n * (long)VkDrawIndirectCommand.SIZEOF) {
            throw new IllegalArgumentException("Commands buffer is not large enough to hold requested draw count at the given offset");
        }
        if (gpuBufferSlice.offset() % 4L != 0L) {
            throw new IllegalArgumentException("Commands offset must be multiple of 4");
        }
        this.backend.drawIndirect(gpuBufferSlice, n);
    }

    public void setIndexBuffer(GpuBuffer gpuBuffer, IndexType indexType) {
        this.backend.setIndexBuffer(gpuBuffer, indexType);
    }

    public void setVertexBuffer(int n, GpuBufferSlice gpuBufferSlice) {
        if (n < 0 || n >= 16) {
            throw new IllegalArgumentException("Vertex buffer slot is out of range: " + n);
        }
        if (gpuBufferSlice != null && gpuBufferSlice.buffer().isClosed()) {
            throw new IllegalStateException("Vertex buffer at slot " + n + " has been closed!");
        }
        if (gpuBufferSlice != null && (gpuBufferSlice.buffer().usage() & 0x20) == 0) {
            throw new IllegalStateException("Vertex buffer at slot " + n + " doesn't have GpuBuffer.USAGE_VERTEX flag!");
        }
        this.backend.setVertexBuffer(n, gpuBufferSlice);
    }

    public void writeTimestamp(GpuQueryPool gpuQueryPool, int n) {
        if (n < 0 || n > gpuQueryPool.size()) {
            throw new IllegalStateException("Index " + n + " is out of range for query pool of size " + gpuQueryPool.size());
        }
        this.backend.writeTimestamp(gpuQueryPool, n);
    }

    public void multiDraw(IntBuffer intBuffer, int n, int n2, int n3) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectInterleaved()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectInterleaved");
        }
        if (n2 != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        if (n3 > this.deviceLimits.maxMultiDrawDirectInterleavedDrawCount()) {
            throw new IllegalArgumentException("May not exceed maxMultiDrawDirectInterleavedDrawCount draws in a single multiDrawDirectInterleaved call");
        }
        if (intBuffer.remaining() < n3 * 2) {
            throw new IllegalArgumentException("Not enough elements in drawParameters for drawCount draws");
        }
        this.backend.multiDraw(intBuffer, n, n2, n3);
    }

    public void multiDraw(IntBuffer intBuffer, IntBuffer intBuffer2, int n) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectSeparate()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectSeparate");
        }
        if (intBuffer.remaining() < n) {
            throw new IllegalArgumentException("firstVertices does not contain enough elements for drawCount draws");
        }
        if (intBuffer2.remaining() < n) {
            throw new IllegalArgumentException("vertexCounts does not contain enough elements for drawCount draws");
        }
        this.backend.multiDraw(intBuffer, intBuffer2, n);
    }

    public void setUniform(String string, GpuBufferSlice gpuBufferSlice) {
        int n = this.device.getDeviceInfo().limits().minUniformOffsetAlignment();
        if (gpuBufferSlice.offset() % (long)n > 0L) {
            throw new IllegalArgumentException("Uniform buffer offset must be aligned to " + n);
        }
        this.backend.setUniform(string, gpuBufferSlice);
    }

    public void setUniform(String string, GpuBuffer gpuBuffer) {
        this.backend.setUniform(string, gpuBuffer);
    }

    public void multiDrawIndexed(IntBuffer intBuffer, int n, int n2, int n3) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectInterleaved()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectInterleaved");
        }
        if (n2 != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        if (n3 > this.deviceLimits.maxMultiDrawDirectInterleavedDrawCount()) {
            throw new IllegalArgumentException("May not exceed maxMultiDrawDirectInterleavedDrawCount draws in a single multiDrawDirectInterleaved call");
        }
        if (intBuffer.remaining() < n3 * 3) {
            throw new IllegalArgumentException("Not enough elements in drawParameters for drawCount draws");
        }
        this.backend.multiDrawIndexed(intBuffer, n, n2, n3);
    }

    public void multiDrawIndexed(PointerBuffer pointerBuffer, IntBuffer intBuffer, IntBuffer intBuffer2, int n) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.multiDrawDirectSeparate()) {
            throw new UnsupportedOperationException("device does not support multiDrawDirectSeparate");
        }
        if (pointerBuffer.remaining() < n) {
            throw new IllegalArgumentException("firstIndexOffsets does not contain enough elements for drawCount draws");
        }
        if (intBuffer.remaining() < n) {
            throw new IllegalArgumentException("indexCounts does not contain enough elements for drawCount draws");
        }
        if (intBuffer2.remaining() < n) {
            throw new IllegalArgumentException("vertexOffsets does not contain enough elements for drawCount draws");
        }
        this.backend.multiDrawIndexed(pointerBuffer, intBuffer, intBuffer2, n);
    }

    public void drawIndexedIndirect(GpuBufferSlice gpuBufferSlice, int n) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (!this.deviceFeatures.drawIndirect()) {
            throw new UnsupportedOperationException("device does not support drawIndirect");
        }
        if (n > 1 && !this.deviceFeatures.multiDrawIndirect()) {
            throw new UnsupportedOperationException("drawCount must be one when device does not support multiDrawIndirect");
        }
        if ((gpuBufferSlice.buffer().usage() & 0x200) == 0) {
            throw new IllegalArgumentException("Indirect commands buffer must have GpuBuffer.USAGE_INDIRECT_PARAMETERS flag");
        }
        if (gpuBufferSlice.length() < (long)n * (long)VkDrawIndexedIndirectCommand.SIZEOF) {
            throw new IllegalArgumentException("Commands buffer is not large enough to hold requested draw count at the given offset");
        }
        if (gpuBufferSlice.offset() % 4L != 0L) {
            throw new IllegalArgumentException("Commands offset must be multiple of 4");
        }
        this.backend.drawIndexedIndirect(gpuBufferSlice, n);
    }

    public RenderPassBackend getBackend() {
        return this.backend;
    }

    public void drawIndexed(int n, int n2, int n3, int n4, int n5) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        if (n5 != 0 && !this.deviceFeatures.nonZeroFirstInstance()) {
            throw new UnsupportedOperationException("firstInstance must be zero on when device does not support nonZeroFirstInstance");
        }
        this.backend.drawIndexed(n, n2, n3, n4, n5);
    }

    public void disableScissor() {
        this.backend.disableScissor();
    }

    public void enableScissor(int n, int n2, int n3, int n4) {
        if (n3 <= 0 || n4 <= 0) {
            throw new IllegalArgumentException("Scissor size must be >0, was " + n3 + "x" + n4);
        }
        if (n < this.renderArea.x() || n2 < this.renderArea.y() || n + n3 > this.renderArea.x() + this.renderArea.width() || n2 + n4 > this.renderArea.height()) {
            throw new IllegalArgumentException("Scissor at " + n + ", " + n2 + " with size " + n3 + "x" + n4 + " is out of bounds for render area " + String.valueOf(this.renderArea));
        }
        this.backend.enableScissor(n, n2, n3, n4);
    }

    public <T> void drawMultipleIndexed(Collection<Draw<T>> collection, GpuBuffer gpuBuffer, IndexType indexType, Collection<String> collection2, T t) {
        if (this.isClosed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }
        this.backend.drawMultipleIndexed(collection, gpuBuffer, indexType, collection2, t);
    }
}
