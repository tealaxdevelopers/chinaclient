 

















package grim.mixins;

import a.F0;
import a.oR;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import grim.mixin.Mixin;
import java.nio.ByteBuffer;
import org.joml.Vector4fc;

@Mixin(target = "com.mojang.blaze3d.systems.CommandEncoder")
public abstract class CommandEncoderMixin {
    
    
    public void submit() {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        CancellableEvent event2 = new CancellableEvent(false);
        oR.p();
        this.backend.submit();
        if (this.profiler != null) {
            this.profiler.endFrame();
        }
        CancellableEvent event3 = new CancellableEvent(false);
        oR.K();
        if (event3.isCancelled()) {
            return;
        }
    }

    
    public void clearColorAndDepthTextures(GpuTexture gpuTexture, Vector4fc vector4fc, GpuTexture gpuTexture2, double d, int n, int n2, int n3, int n4) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyColorTexture(gpuTexture);
        this.verifyDepthTexture(gpuTexture2);
        this.verifyRegion(gpuTexture, n, n2, n3, n4);
        this.backend.clearColorAndDepthTextures(gpuTexture, vector4fc, gpuTexture2, d, n, n2, n3, n4);
    }

    
    public void clearColorAndDepthTextures(GpuTexture gpuTexture, Vector4fc vector4fc, GpuTexture gpuTexture2, double d) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyColorTexture(gpuTexture);
        this.verifyDepthTexture(gpuTexture2);
        this.backend.clearColorAndDepthTextures(gpuTexture, vector4fc, gpuTexture2, d);
    }

    
    public GpuFence createFence() {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        return this.backend.createFence();
    }

    
    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        this.backend.copyTextureToBuffer(gpuTexture, gpuBuffer, l, runnable, n);
    }

    
    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n, int n2, int n3, int n4, int n5) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (n < 0 || n >= gpuTexture.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel " + n + ", must be >= 0 and < " + gpuTexture.getMipLevels());
        }
        if ((long)n4 * (long)n5 * (long)gpuTexture.getFormat().blockSize() + l > gpuBuffer.size()) {
            throw new IllegalArgumentException("Buffer of size " + gpuBuffer.size() + " is not large enough to hold " + n4 + "x" + n5 + " pixels (" + gpuTexture.getFormat().blockSize() + " bytes each) starting from offset " + l);
        }
        if ((gpuTexture.usage() & 2) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
        }
        if ((gpuBuffer.usage() & 8) == 0) {
            throw new IllegalArgumentException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }
        if (n2 + n4 > gpuTexture.getWidth(n) || n3 + n5 > gpuTexture.getHeight(n)) {
            throw new IllegalArgumentException("Copy source texture (" + gpuTexture.getWidth(n) + "x" + gpuTexture.getHeight(n) + ") is not large enough to read a rectangle of " + n4 + "x" + n5 + " from " + n2 + "," + n3);
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Source texture is closed");
        }
        if (gpuBuffer.isClosed()) {
            throw new IllegalStateException("Destination buffer is closed");
        }
        if (gpuTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
        }
        this.backend.copyTextureToBuffer(gpuTexture, gpuBuffer, l, runnable, n, n2, n3, n4, n5);
    }

    
    public void writeTimestamp(GpuQueryPool gpuQueryPool, int n) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (n < 0 || n > gpuQueryPool.size()) {
            throw new IllegalStateException("Index " + n + " is out of range for query pool of size " + gpuQueryPool.size());
        }
        this.backend.writeTimestamp(gpuQueryPool, n);
    }

    
    public void writeToBuffer(GpuBufferSlice gpuBufferSlice, ByteBuffer byteBuffer) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        GpuBuffer gpuBuffer = gpuBufferSlice.buffer();
        if (gpuBuffer.isClosed()) {
            throw new IllegalStateException("Buffer already closed");
        }
        if ((gpuBuffer.usage() & 8) == 0) {
            throw new IllegalStateException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }
        int n = byteBuffer.remaining();
        if ((long)n > gpuBufferSlice.length()) {
            throw new IllegalArgumentException("Cannot write more data than the slice allows (attempting to write " + n + " bytes into a slice of length " + gpuBufferSlice.length() + ")");
        }
        if (gpuBufferSlice.length() + gpuBufferSlice.offset() > gpuBuffer.size()) {
            throw new IllegalArgumentException("Cannot write more data than this buffer can hold (attempting to write " + n + " bytes at offset " + gpuBufferSlice.offset() + " to " + gpuBuffer.size() + " size buffer)");
        }
        this.backend.writeToBuffer(gpuBufferSlice, byteBuffer);
    }

    
    public void writeToTexture(GpuTexture gpuTexture, ByteBuffer byteBuffer, int n, int n2, int n3, int n4, int n5, int n6) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (n < 0 || n >= gpuTexture.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + gpuTexture.getMipLevels());
        }
        if (n5 * n6 * gpuTexture.getFormat().blockSize() > byteBuffer.remaining()) {
            throw new IllegalArgumentException("Copy would overrun the source buffer (remaining length of " + byteBuffer.remaining() + ", but copy is " + n5 + "x" + n6 + " of format " + String.valueOf(gpuTexture.getFormat()) + ")");
        }
        if (n3 + n5 > gpuTexture.getWidth(n) || n4 + n6 > gpuTexture.getHeight(n)) {
            throw new IllegalArgumentException("Dest texture (" + gpuTexture.getWidth(n) + "x" + gpuTexture.getHeight(n) + ") is not large enough to write a rectangle of " + n5 + "x" + n6 + " at " + n3 + "x" + n4);
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }
        if ((gpuTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }
        if (n2 >= gpuTexture.getDepthOrLayers()) {
            throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + gpuTexture.getDepthOrLayers());
        }
        this.backend.writeToTexture(gpuTexture, byteBuffer, n, n2, n3, n4, n5, n6);
    }

    
    public void clearColorTexture(GpuTexture gpuTexture, Vector4fc vector4fc) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyColorTexture(gpuTexture);
        this.backend.clearColorTexture(gpuTexture, vector4fc);
    }

    
    public void copyBufferToTexture(GpuBufferSlice gpuBufferSlice, int n, int n2, int n3, int n4, GpuTexture gpuTexture, int n5, int n6, int n7, int n8, int n9, int n10) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (n9 < 0 || n9 >= gpuTexture.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + gpuTexture.getMipLevels());
        }
        if (n + n7 > n3 || n2 + n8 > n4) {
            throw new IllegalArgumentException("Copy source (" + n3 + "x" + n4 + ") is not large enough to read a rectangle of " + n7 + "x" + n8 + " from " + n + "x" + n2);
        }
        if ((long)n3 * (long)n8 * (long)gpuTexture.getFormat().blockSize() > gpuBufferSlice.length()) {
            throw new IllegalArgumentException("Copy would overrun the source buffer (remaining length of " + gpuBufferSlice.length() + ", but copy is " + n7 + "x" + n8 + " of format " + String.valueOf(gpuTexture.getFormat()) + ")");
        }
        if (n5 + n7 > gpuTexture.getWidth(n9) || n6 + n8 > gpuTexture.getHeight(n9)) {
            throw new IllegalArgumentException("Dest texture (" + gpuTexture.getWidth(n9) + "x" + gpuTexture.getHeight(n9) + ") is not large enough to write a rectangle of " + n7 + "x" + n8 + " at " + n5 + "x" + n6);
        }
        if (gpuBufferSlice.buffer().isClosed()) {
            throw new IllegalStateException("Source buffer is closed");
        }
        if ((gpuBufferSlice.buffer().usage() & 0x10) == 0) {
            throw new IllegalStateException("Source buffer must have USAGE_COPY_SRC to be a source for a read");
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }
        if ((gpuTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }
        if (n10 >= gpuTexture.getDepthOrLayers()) {
            throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + gpuTexture.getDepthOrLayers());
        }
        this.backend.copyBufferToTexture(gpuBufferSlice, n, n2, n3, n4, gpuTexture, n5, n6, n7, n8, n9, n10);
    }

    
    public void clearDepthTexture(GpuTexture gpuTexture, double d) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyDepthTexture(gpuTexture);
        this.backend.clearDepthTexture(gpuTexture, d);
    }

    
    public void copyTextureToTexture(GpuTexture gpuTexture, GpuTexture gpuTexture2, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (n < 0 || n >= gpuTexture.getMipLevels() || n >= gpuTexture2.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel " + n + ", must be >= 0 and < " + gpuTexture.getMipLevels() + " and < " + gpuTexture2.getMipLevels());
        }
        if (n2 + n6 > gpuTexture2.getWidth(n) || n3 + n7 > gpuTexture2.getHeight(n)) {
            throw new IllegalArgumentException("Dest texture (" + gpuTexture2.getWidth(n) + "x" + gpuTexture2.getHeight(n) + ") is not large enough to write a rectangle of " + n6 + "x" + n7 + " at " + n2 + "x" + n3);
        }
        if (n4 + n6 > gpuTexture.getWidth(n) || n5 + n7 > gpuTexture.getHeight(n)) {
            throw new IllegalArgumentException("Source texture (" + gpuTexture.getWidth(n) + "x" + gpuTexture.getHeight(n) + ") is not large enough to read a rectangle of " + n6 + "x" + n7 + " at " + n4 + "x" + n5);
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Source texture is closed");
        }
        if (gpuTexture2.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }
        if ((gpuTexture.usage() & 2) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
        }
        if ((gpuTexture2.usage() & 1) == 0) {
            throw new IllegalArgumentException("Texture needs USAGE_COPY_DST to be a destination for a copy");
        }
        if (gpuTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
        }
        if (gpuTexture2.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
        }
        this.backend.copyTextureToTexture(gpuTexture, gpuTexture2, n, n2, n3, n4, n5, n6, n7);
    }

    
    public RenderPass createRenderPass(RenderPassDescriptor renderPassDescriptor) {
        int n;
        int n2;
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        int n3 = RenderSystem.getDevice().getDeviceInfo().limits().maxColorAttachments();
        int n4 = renderPassDescriptor.colorAttachments.size();
        if (n4 > n3) {
            throw new IllegalStateException("Render pass created with " + n4 + " color attachments but device only supports " + n3);
        }
        int n5 = n4 + (renderPassDescriptor.depthAttachment != null ? 1 : 0);
        if (n5 == 0) {
            throw new IllegalArgumentException("At least one attachment (depth or color) must be specified");
        }
        if (n4 != 0) {
            RenderPassDescriptor.Attachment attachment = (RenderPassDescriptor.Attachment)renderPassDescriptor.colorAttachments.getFirst();
            assert (attachment != null);
            n2 = attachment.textureView().getWidth(0);
            n = attachment.textureView().getHeight(0);
        } else {
            n2 = renderPassDescriptor.depthAttachment.textureView().getWidth(0);
            n = renderPassDescriptor.depthAttachment.textureView().getHeight(0);
        }
        if (renderPassDescriptor.renderArea == null) {
            throw new IllegalArgumentException("RenderPassDescriptor.renderArea must be provided");
        }
        if (renderPassDescriptor.renderArea.x() < 0 || renderPassDescriptor.renderArea.y() < 0 || renderPassDescriptor.renderArea.x() + renderPassDescriptor.renderArea.width() > n2 || renderPassDescriptor.renderArea.y() + renderPassDescriptor.renderArea.height() > n) {
            throw new IllegalArgumentException("RenderPass render area " + String.valueOf(renderPassDescriptor.renderArea) + " is out of bounds for texture of " + n2 + "x" + n);
        }
        for (int i = 0; i < n4; ++i) {
            RenderPassDescriptor.Attachment attachment = (RenderPassDescriptor.Attachment)renderPassDescriptor.colorAttachments.get(i);
            if (attachment == null) continue;
            GpuTextureView gpuTextureView = attachment.textureView();
            if (gpuTextureView.isClosed()) {
                throw new IllegalStateException("Color texture " + i + " is closed");
            }
            if ((gpuTextureView.texture().usage() & 8) == 0) {
                throw new IllegalStateException("Color texture " + i + " must have USAGE_RENDER_ATTACHMENT");
            }
            if (gpuTextureView.texture().getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Color texture " + i + ": Textures with multiple depths or layers are not yet supported as an attachment");
            }
            if (gpuTextureView.getWidth(0) == n2 && gpuTextureView.getHeight(0) == n) continue;
            throw new IllegalArgumentException("Color texture " + i + ": size does not match expected attachment size. Is " + gpuTextureView.getWidth(0) + "x" + gpuTextureView.getHeight(0) + " expected " + n2 + "x" + n);
        }
        if (renderPassDescriptor.depthAttachment != null) {
            GpuTextureView gpuTextureView = renderPassDescriptor.depthAttachment.textureView();
            if (gpuTextureView.isClosed()) {
                throw new IllegalStateException("Depth texture is closed");
            }
            if ((gpuTextureView.texture().usage() & 8) == 0) {
                throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
            }
            if (gpuTextureView.texture().getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Depth texture: Textures with multiple depths or layers are not yet supported as an attachment");
            }
            if (gpuTextureView.getWidth(0) != n2 || gpuTextureView.getHeight(0) != n) {
                throw new IllegalArgumentException("Depth texture: size does not match expected attachment size. Is " + gpuTextureView.getWidth(0) + "x" + gpuTextureView.getHeight(0) + " expected " + n2 + "x" + n);
            }
        }
        this.isInRenderPass = true;
        if (this.profiler != null) {
            this.profiler.pushZone(this, (String)renderPassDescriptor.label().get());
        }
        return new RenderPass(this.backend.createRenderPass(renderPassDescriptor), this.device, renderPassDescriptor.colorAttachments, this::submitRenderPass, renderPassDescriptor.renderArea);
    }

    
    public void copyToBuffer(GpuBufferSlice gpuBufferSlice, GpuBufferSlice gpuBufferSlice2) {
        CancellableEvent event = new CancellableEvent(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        GpuBuffer gpuBuffer = gpuBufferSlice.buffer();
        if (gpuBuffer.isClosed()) {
            throw new IllegalStateException("Source buffer already closed");
        }
        if ((gpuBuffer.usage() & 0x10) == 0) {
            throw new IllegalStateException("Source buffer needs USAGE_COPY_SRC to be a source for a copy");
        }
        GpuBuffer gpuBuffer2 = gpuBufferSlice2.buffer();
        if (gpuBuffer2.isClosed()) {
            throw new IllegalStateException("Target buffer already closed");
        }
        if ((gpuBuffer2.usage() & 8) == 0) {
            throw new IllegalStateException("Target buffer needs USAGE_COPY_DST to be a destination for a copy");
        }
        if (gpuBufferSlice.length() != gpuBufferSlice2.length()) {
            throw new IllegalArgumentException("Cannot copy from slice of size " + gpuBufferSlice.length() + " to slice of size " + gpuBufferSlice2.length() + ", they must be equal");
        }
        if (gpuBufferSlice.offset() + gpuBufferSlice.length() > gpuBuffer.size()) {
            throw new IllegalArgumentException("Cannot copy more data than the source buffer holds (attempting to copy " + gpuBufferSlice.length() + " bytes at offset " + gpuBufferSlice.offset() + " from " + gpuBuffer.size() + " size buffer)");
        }
        if (gpuBufferSlice2.offset() + gpuBufferSlice2.length() > gpuBuffer2.size()) {
            throw new IllegalArgumentException("Cannot copy more data than the target buffer can hold (attempting to copy " + gpuBufferSlice2.length() + " bytes at offset " + gpuBufferSlice2.offset() + " to " + gpuBuffer2.size() + " size buffer)");
        }
        this.backend.copyToBuffer(gpuBufferSlice, gpuBufferSlice2);
    }

}
