 
















package com.mojang.blaze3d.systems;

import a.F0;
import a.oR;
import b.b;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import org.joml.Vector4fc;
import org.slf4j.Logger;

public class CommandEncoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GpuDeviceBackend device;
    private final CommandEncoderBackend backend;
    private boolean isInRenderPass;
    private final TracyGpuProfiler profiler;

    public CommandEncoder(TracyGpuProfiler tracyGpuProfiler, GpuDeviceBackend gpuDeviceBackend, CommandEncoderBackend commandEncoderBackend) {
        this.profiler = tracyGpuProfiler;
        this.device = gpuDeviceBackend;
        this.backend = commandEncoderBackend;
    }

    protected CommandEncoderBackend backend() {
        return this.backend;
    }

    public void submit() {
        b b2 = new b(false);
        F0.w();
        b b3 = new b(false);
        oR.p();
        this.backend.submit();
        if (this.profiler != null) {
            this.profiler.endFrame();
        }
        b b4 = new b(false);
        oR.K();
        if (b4.a()) {
            return;
        }
    }

    public void clearColorAndDepthTextures(GpuTexture gpuTexture, Vector4fc vector4fc, GpuTexture gpuTexture2, double d, int n, int n2, int n3, int n4) {
        b b2 = new b(false);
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
        b b2 = new b(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyColorTexture(gpuTexture);
        this.verifyDepthTexture(gpuTexture2);
        this.backend.clearColorAndDepthTextures(gpuTexture, vector4fc, gpuTexture2, d);
    }

    public GpuFence createFence() {
        b b2 = new b(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        return this.backend.createFence();
    }

    public TransientMemory transientMemory() {
        return this.backend.transientMemory();
    }

    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n) {
        b b2 = new b(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        this.backend.copyTextureToBuffer(gpuTexture, gpuBuffer, l, runnable, n);
    }

    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n, int n2, int n3, int n4, int n5) {
        b b2 = new b(false);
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
        b b2 = new b(false);
        F0.w();
        if (n < 0 || n > gpuQueryPool.size()) {
            throw new IllegalStateException("Index " + n + " is out of range for query pool of size " + gpuQueryPool.size());
        }
        this.backend.writeTimestamp(gpuQueryPool, n);
    }

    public void writeToBuffer(GpuBufferSlice gpuBufferSlice, ByteBuffer byteBuffer) {
        b b2 = new b(false);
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

    public void writeToTexture(GpuTexture gpuTexture, NativeImage nativeImage, int n, int n2, int n3, int n4) {
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }
        if (gpuTexture.getFormat().componentType() != GpuFormat.ComponentType.UNORM_8) {
            throw new IllegalArgumentException("Destination texture for NativeImage writes must have component type of UNORM_8");
        }
        if (gpuTexture.getFormat().componentCount() != nativeImage.format().components()) {
            throw new IllegalArgumentException("Destination(" + String.valueOf(gpuTexture.getFormat()) + ") texture for NativeImage(" + String.valueOf(nativeImage.format()) + ") write must have channel count matching source");
        }
        if (n < 0 || n >= gpuTexture.getMipLevels()) {
            throw new IllegalArgumentException("Invalid mipLevel " + n + ", must be >= 0 and < " + gpuTexture.getMipLevels());
        }
        if (n3 + nativeImage.getWidth() > gpuTexture.getWidth(n) || n4 + nativeImage.getHeight() > gpuTexture.getHeight(n)) {
            throw new IllegalArgumentException("Dest texture (" + nativeImage.getWidth() + "x" + nativeImage.getHeight() + ") is not large enough to write a rectangle of " + nativeImage.getWidth() + "x" + nativeImage.getHeight() + " at " + n3 + "x" + n4 + " (at mip level " + n + ")");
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
        this.writeToTexture(gpuTexture, nativeImage.getPixelBytes(), n, n2, n3, n4, nativeImage.getWidth(), nativeImage.getHeight());
    }

    public void writeToTexture(GpuTexture gpuTexture, ByteBuffer byteBuffer, int n, int n2, int n3, int n4, int n5, int n6) {
        b b2 = new b(false);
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

    public void writeToTexture(GpuTexture gpuTexture, NativeImage nativeImage) {
        int n = gpuTexture.getWidth(0);
        int n2 = gpuTexture.getHeight(0);
        if (nativeImage.getWidth() != n || nativeImage.getHeight() != n2) {
            throw new IllegalArgumentException("Cannot replace texture of size " + n + "x" + n2 + " with image of size " + nativeImage.getWidth() + "x" + nativeImage.getHeight());
        }
        this.writeToTexture(gpuTexture, nativeImage, 0, 0, 0, 0);
    }

    public void clearColorTexture(GpuTexture gpuTexture, Vector4fc vector4fc) {
        b b2 = new b(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyColorTexture(gpuTexture);
        this.backend.clearColorTexture(gpuTexture, vector4fc);
    }

    public void copyBufferToTexture(GpuBufferSlice gpuBufferSlice, int n, int n2, int n3, int n4, GpuTexture gpuTexture, int n5, int n6, int n7, int n8, int n9, int n10) {
        b b2 = new b(false);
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
        b b2 = new b(false);
        F0.w();
        if (this.isInRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }
        this.verifyDepthTexture(gpuTexture);
        this.backend.clearDepthTexture(gpuTexture, d);
    }

    public void copyTextureToTexture(GpuTexture gpuTexture, GpuTexture gpuTexture2, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        b b2 = new b(false);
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

    public RenderPass createRenderPass(Supplier<String> supplier, GpuTextureView gpuTextureView, Optional<Vector4fc> optional) {
        return this.createRenderPass(supplier, gpuTextureView, optional, null, OptionalDouble.empty());
    }

    public RenderPass createRenderPass(Supplier<String> supplier, GpuTextureView gpuTextureView, Optional<Vector4fc> optional, GpuTextureView gpuTextureView2, OptionalDouble optionalDouble) {
        return this.createRenderPass(supplier, gpuTextureView, optional, gpuTextureView2, optionalDouble, new RenderPass.RenderArea(0, 0, gpuTextureView.getWidth(0), gpuTextureView.getHeight(0)));
    }

    public RenderPass createRenderPass(Supplier<String> supplier, GpuTextureView gpuTextureView, Optional<Vector4fc> optional, GpuTextureView gpuTextureView2, OptionalDouble optionalDouble, RenderPass.RenderArea renderArea) {
        RenderPassDescriptor renderPassDescriptor = RenderPassDescriptor.create(supplier).withColorAttachment(gpuTextureView, optional);
        if (gpuTextureView2 != null) {
            renderPassDescriptor.withDepthAttachment(gpuTextureView2, optionalDouble);
        }
        renderPassDescriptor.withRenderArea(renderArea);
        return this.createRenderPass(renderPassDescriptor);
    }

    public RenderPass createRenderPass(RenderPassDescriptor renderPassDescriptor) {
        int n;
        int n2;
        b b2 = new b(false);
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
        b b2 = new b(false);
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

    protected void submitRenderPass() {
        if (!this.isInRenderPass) {
            throw new IllegalStateException("Can't submit a render pass if one isn't open");
        }
        this.isInRenderPass = false;
        this.backend.submitRenderPass();
        if (this.profiler != null) {
            this.profiler.popZone(this);
        }
    }

    protected boolean isInRenderPass() {
        return this.isInRenderPass;
    }

    private void verifyColorTexture(GpuTexture gpuTexture) {
        if (!gpuTexture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }
        if ((gpuTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }
        if ((gpuTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST");
        }
        if (gpuTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyRegion(GpuTexture gpuTexture, int n, int n2, int n3, int n4) {
        if (n < 0 || n >= gpuTexture.getWidth(0)) {
            throw new IllegalArgumentException("regionX should not be outside of the texture");
        }
        if (n2 < 0 || n2 >= gpuTexture.getHeight(0)) {
            throw new IllegalArgumentException("regionY should not be outside of the texture");
        }
        if (n3 <= 0) {
            throw new IllegalArgumentException("regionWidth should be greater than 0");
        }
        if (n + n3 > gpuTexture.getWidth(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture width");
        }
        if (n4 <= 0) {
            throw new IllegalArgumentException("regionHeight should be greater than 0");
        }
        if (n2 + n4 > gpuTexture.getHeight(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture height");
        }
    }

    private void verifyDepthTexture(GpuTexture gpuTexture) {
        if (!gpuTexture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }
        if (gpuTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }
        if ((gpuTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
        }
        if ((gpuTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_COPY_DST");
        }
        if (gpuTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }
}
