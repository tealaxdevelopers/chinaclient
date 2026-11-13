 
















package com.mojang.blaze3d.opengl;

import a.ve;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.BlendOp;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.platform.PolygonMode;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.systems.GpuQueryPool;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderPassBackend;
import com.mojang.blaze3d.systems.RenderPassDescriptor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.systems.TransientMemory;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.logging.LogUtils;
import java.lang.runtime.SwitchBootstraps;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;
import org.joml.Vector4fc;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.ARBBaseInstance;
import org.lwjgl.opengl.ARBDrawIndirect;
import org.lwjgl.opengl.ARBMultiDrawIndirect;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.CustomBuffer;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

class GlCommandEncoder
implements CommandEncoderBackend,
AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_SUBMITS_IN_FLIGHT = 2;
    private static final long NO_FENCE = 0L;
    private final GlDevice device;
    private final GlTransientMemory transientMemory;
    private final long[] fences = new long[2];
    private long currentSubmitIndex = 2L;
    private final int readFbo;
    private final int drawFbo;
    private RenderPipeline lastPipeline;
    private GlProgram lastProgram;
    private VertexArrayCache.VertexArray lastVertexArray;
    private final List<FrameBufferAttachment> renderPassColorTextures = new ArrayList<FrameBufferAttachment>();

    protected GlCommandEncoder(GlDevice glDevice) {
        this.device = glDevice;
        this.transientMemory = glDevice.getDeviceInfo().features().persistentMapping() ? new GlTransientMemory.PersistentMapping(glDevice, this) : new GlTransientMemory.Fallback(glDevice, this);
        this.readFbo = glDevice.directStateAccess().createFrameBufferObject();
        this.drawFbo = glDevice.directStateAccess().createFrameBufferObject();
    }

    @Override
    public void close() {
        this.transientMemory.close();
    }

    public void submit() {
        this.fences[this.currentSubmitSlot()] = GL33C.glFenceSync((int)37143, (int)0);
        ++this.currentSubmitIndex;
        if (!this.awaitSubmit(this.currentSubmitIndex - 2L, Long.MAX_VALUE)) {
            throw new IllegalStateException("Failed to wait for frame completion");
        }
        this.transientMemory.rotate();
    }

    public void clearColorAndDepthTextures(GpuTexture gpuTexture, Vector4fc vector4fc, GpuTexture gpuTexture2, double d, int n, int n2, int n3, int n4) {
        int n5 = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), Collections.singletonList((GlTexture)gpuTexture), (FrameBufferAttachment)((GlTexture)gpuTexture2));
        GlStateManager._glBindFramebuffer((int)36160, (int)n5);
        GlStateManager._scissorBox((int)n, (int)n2, (int)n3, (int)n4);
        GlStateManager._enableScissorTest();
        GL33C.glClearDepth((double)d);
        GL33C.glClearColor((float)vector4fc.x(), (float)vector4fc.y(), (float)vector4fc.z(), (float)vector4fc.w());
        GlStateManager._depthMask((boolean)true);
        GlStateManager._colorMask((int)15);
        GlStateManager._clear((int)16640);
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
    }

    public void clearColorAndDepthTextures(GpuTexture gpuTexture, Vector4fc vector4fc, GpuTexture gpuTexture2, double d) {
        int n = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), Collections.singletonList((GlTexture)gpuTexture), (FrameBufferAttachment)((GlTexture)gpuTexture2));
        GlStateManager._glBindFramebuffer((int)36160, (int)n);
        GlStateManager._disableScissorTest();
        GL33C.glClearDepth((double)d);
        GL33C.glClearColor((float)vector4fc.x(), (float)vector4fc.y(), (float)vector4fc.z(), (float)vector4fc.w());
        GlStateManager._depthMask((boolean)true);
        GlStateManager._colorMask((int)15);
        GlStateManager._clear((int)16640);
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
    }

    public GpuFence createFence() {
        return new GlFence(this);
    }

    private void drawFromBuffers(GlRenderPass glRenderPass, int n, int n2, int n3, IndexType indexType, GlRenderPipeline glRenderPipeline, int n4, int n5) {
        if (indexType != null) {
            GlStateManager._glBindBuffer((int)34963, (int)((GlBuffer)glRenderPass.indexBuffer).handle());
            if (n5 > 0) {
                ARBBaseInstance.glDrawElementsInstancedBaseVertexBaseInstance((int)GlConst.toGl((PrimitiveTopology)glRenderPipeline.info().getPrimitiveTopology()), (int)n3, (int)GlConst.toGl((IndexType)indexType), (long)((long)n2 * (long)indexType.bytes), (int)n4, (int)n, (int)n5);
            } else {
                GL33C.glDrawElementsInstancedBaseVertex((int)GlConst.toGl((PrimitiveTopology)glRenderPipeline.info().getPrimitiveTopology()), (int)n3, (int)GlConst.toGl((IndexType)indexType), (long)((long)n2 * (long)indexType.bytes), (int)n4, (int)n);
            }
        } else if (n5 > 0) {
            ARBBaseInstance.glDrawArraysInstancedBaseInstance((int)GlConst.toGl((PrimitiveTopology)glRenderPipeline.info().getPrimitiveTopology()), (int)n, (int)n3, (int)n4, (int)n5);
        } else {
            GL33C.glDrawArraysInstanced((int)GlConst.toGl((PrimitiveTopology)glRenderPipeline.info().getPrimitiveTopology()), (int)n, (int)n3, (int)n4);
        }
    }

    public TransientMemory transientMemory() {
        return this.transientMemory;
    }

    public int currentSubmitSlot() {
        return (int)(this.currentSubmitIndex % 2L);
    }

    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n) {
        this.copyTextureToBuffer(gpuTexture, gpuBuffer, l, runnable, n, 0, 0, gpuTexture.getWidth(n), gpuTexture.getHeight(n));
    }

    public void copyTextureToBuffer(GpuTexture gpuTexture, GpuBuffer gpuBuffer, long l, Runnable runnable, int n, int n2, int n3, int n4, int n5) {
        ((GlBuffer)gpuBuffer).checkCanBeUsed();
        GlStateManager.clearGlErrors();
        this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, ((GlTexture)gpuTexture).glId(), 0, n, 36008);
        GlStateManager._glBindBuffer((int)35051, (int)((GlBuffer)gpuBuffer).handle());
        GlStateManager._pixelStore((int)3330, (int)n4);
        GlStateManager._readPixels((int)n2, (int)n3, (int)n4, (int)n5, (int)GlConst.toGlExternalId((GpuFormat)gpuTexture.getFormat()), (int)GlConst.toGlType((GpuFormat)gpuTexture.getFormat()), (long)l);
        RenderSystem.queueFencedTask((Runnable)runnable);
        GlStateManager._glFramebufferTexture2D((int)36008, (int)36064, (int)3553, (int)0, (int)n);
        GlStateManager._glBindFramebuffer((int)36008, (int)0);
        GlStateManager._glBindBuffer((int)35051, (int)0);
        int n6 = GlStateManager._getError();
        if (n6 != 0) {
            throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + gpuTexture.getLabel() + ": GL error " + n6);
        }
    }

    public boolean awaitSubmit(long l, long l2) {
        if (this.currentSubmitIndex > l + 2L) {
            return true;
        }
        if (l == this.currentSubmitIndex) {
            if (l2 == 0L) {
                return false;
            }
            throw new IllegalStateException("Cannot wait on a fence for the current submit");
        }
        int n = (int)(l % 2L);
        long l3 = this.fences[n];
        if (l3 == 0L) {
            return true;
        }
        int n2 = GlStateManager._glClientWaitSync((long)l3, (int)1, (long)l2);
        if (n2 == 37147) {
            return false;
        }
        if (n2 == 37149) {
            throw new IllegalStateException("Failed to complete GPU fence: " + GlStateManager._getError());
        }
        GL33C.glDeleteSync((long)this.fences[n]);
        this.fences[n] = 0L;
        return true;
    }

    public long currentSubmitIndex() {
        return this.currentSubmitIndex;
    }

    public void writeTimestamp(GpuQueryPool gpuQueryPool, int n) {
        ((GlQueryPool)gpuQueryPool).writeTimestamp(n);
    }

    private void applyPipelineState(RenderPipeline renderPipeline) {
        ColorTargetState colorTargetState;
        int n;
        if (this.lastPipeline == renderPipeline) {
            return;
        }
        this.lastPipeline = renderPipeline;
        DepthStencilState depthStencilState = renderPipeline.getDepthStencilState();
        if (depthStencilState != null) {
            GlStateManager._enableDepthTest();
            GlStateManager._depthFunc((int)GlConst.toGl((CompareOp)depthStencilState.depthTest()));
            GlStateManager._depthMask((boolean)depthStencilState.writeDepth());
            if (depthStencilState.depthBiasConstant() != 0.0f || depthStencilState.depthBiasScaleFactor() != 0.0f) {
                GlStateManager._polygonOffset((float)depthStencilState.depthBiasScaleFactor(), (float)depthStencilState.depthBiasConstant());
                GlStateManager._enablePolygonOffset();
            } else {
                GlStateManager._disablePolygonOffset();
            }
        } else {
            GlStateManager._disableDepthTest();
            GlStateManager._depthMask((boolean)false);
            GlStateManager._disablePolygonOffset();
        }
        if (renderPipeline.isCull()) {
            GlStateManager._enableCull();
        } else {
            GlStateManager._disableCull();
        }
        ColorTargetState[] colorTargetStateArray = renderPipeline.getColorTargetStates();
        for (n = 0; n < colorTargetStateArray.length; ++n) {
            colorTargetState = colorTargetStateArray[n];
            if (colorTargetState == null) continue;
            if (colorTargetState.blendFunction().isPresent()) {
                GlStateManager._enableBlend((int)n);
                BlendFunction blendFunction = (BlendFunction)colorTargetState.blendFunction().get();
                GlStateManager._blendFuncSeparate((int)GlConst.toGl((BlendFactor)blendFunction.color().sourceFactor()), (int)GlConst.toGl((BlendFactor)blendFunction.color().destFactor()), (int)GlConst.toGl((BlendFactor)blendFunction.alpha().sourceFactor()), (int)GlConst.toGl((BlendFactor)blendFunction.alpha().destFactor()));
                GlStateManager._blendEquationSeparate((int)GlConst.toGl((BlendOp)blendFunction.color().op()), (int)GlConst.toGl((BlendOp)blendFunction.alpha().op()));
                continue;
            }
            GlStateManager._disableBlend((int)n);
        }
        GlStateManager._polygonMode((int)1032, (int)GlConst.toGl((PolygonMode)renderPipeline.getPolygonMode()));
        for (n = 0; n < colorTargetStateArray.length; ++n) {
            colorTargetState = colorTargetStateArray[n];
            if (colorTargetState == null) continue;
            GlStateManager._colorMask((int)n, (int)colorTargetState.writeMask());
        }
    }

    private void validateDraw(GlRenderPass glRenderPass, IndexType indexType) {
        if (GlRenderPass.VALIDATION) {
            if (indexType != null) {
                if (glRenderPass.indexBuffer == null) {
                    throw new IllegalStateException("Missing index buffer");
                }
                ((GlBuffer)glRenderPass.indexBuffer).checkCanBeUsed();
                if (glRenderPass.indexBuffer.isClosed()) {
                    throw new IllegalStateException("Index buffer has been closed!");
                }
                if ((glRenderPass.indexBuffer.usage() & 0x40) == 0) {
                    throw new IllegalStateException("Index buffer must have GpuBuffer.USAGE_INDEX!");
                }
            }
            GlRenderPipeline glRenderPipeline = glRenderPass.pipeline;
            for (int i = 0; i < 16; ++i) {
                if (glRenderPass.vertexBuffers[i] == null && glRenderPipeline != null && glRenderPipeline.info().getVertexFormatBindings()[i] != null) {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot " + i + " is null");
                }
                if (glRenderPass.vertexBuffers[i] == null) continue;
                ((GlBuffer)glRenderPass.vertexBuffers[i].buffer()).checkCanBeUsed();
            }
        }
    }

    public void writeToBuffer(GpuBufferSlice gpuBufferSlice, ByteBuffer byteBuffer) {
        GlBuffer glBuffer = (GlBuffer)gpuBufferSlice.buffer();
        glBuffer.checkCanBeUsed();
        this.device.directStateAccess().bufferSubData(glBuffer.handle(), gpuBufferSlice.offset(), byteBuffer, glBuffer.usage());
    }

    public void writeToTexture(GpuTexture gpuTexture, ByteBuffer byteBuffer, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        if ((gpuTexture.usage() & 0x10) != 0) {
            n7 = GlConst.CUBEMAP_TARGETS[n2 % 6];
            GL33C.glBindTexture((int)34067, (int)((GlTexture)gpuTexture).id);
        } else {
            n7 = 3553;
            GlStateManager._bindTexture((int)((GlTexture)gpuTexture).id);
        }
        GlStateManager._pixelStore((int)3314, (int)n5);
        GlStateManager._pixelStore((int)3316, (int)0);
        GlStateManager._pixelStore((int)3315, (int)0);
        GpuFormat gpuFormat = gpuTexture.getFormat();
        GlStateManager._pixelStore((int)3317, (int)ve.g((GpuFormat)gpuFormat));
        GlStateManager._texSubImage2D((int)n7, (int)n, (int)n3, (int)n4, (int)n5, (int)n6, (int)GlConst.toGlExternalId((GpuFormat)gpuTexture.getFormat()), (int)5121, (ByteBuffer)byteBuffer);
    }

    public void presentTexture(GpuTextureView gpuTextureView, int n, int n2) {
        int n3 = Math.max(0, n2 - gpuTextureView.getHeight(0));
        int n4 = Math.min(n, gpuTextureView.getWidth(0));
        int n5 = Math.min(n2, gpuTextureView.getHeight(0));
        GlStateManager._disableScissorTest();
        GlStateManager._viewport((int)0, (int)0, (int)gpuTextureView.getWidth(0), (int)gpuTextureView.getHeight(0));
        GlStateManager._depthMask((boolean)true);
        GlStateManager._colorMask((int)15);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)gpuTextureView.texture()).glId(), 0, 0, 0);
        this.device.directStateAccess().blitFrameBuffers(this.drawFbo, 0, 0, 0, n4, n5, 0, n3, n4, n5 + n3, 16384, 9728);
    }

    protected <T> void executeDrawMultiple(GlRenderPass glRenderPass, Collection<RenderPass.Draw<T>> collection, GpuBuffer gpuBuffer, IndexType indexType, Collection<String> collection2, T t) {
        if (!this.trySetup(glRenderPass, collection2)) {
            return;
        }
        if (indexType == null) {
            indexType = IndexType.SHORT;
        }
        for (RenderPass.Draw<T> draw : collection) {
            BiConsumer biConsumer;
            IndexType indexType2 = draw.indexType() == null ? indexType : draw.indexType();
            glRenderPass.setIndexBuffer(draw.indexBuffer() == null ? gpuBuffer : draw.indexBuffer(), indexType2);
            glRenderPass.setVertexBuffer(draw.slot(), draw.vertexBuffer().slice());
            if (GlRenderPass.VALIDATION) {
                if (glRenderPass.indexBuffer == null) {
                    throw new IllegalStateException("Missing index buffer");
                }
                ((GlBuffer)glRenderPass.indexBuffer).checkCanBeUsed();
                if (glRenderPass.indexBuffer.isClosed()) {
                    throw new IllegalStateException("Index buffer has been closed!");
                }
                if (draw.slot() < 0 || draw.slot() >= 16) {
                    throw new IllegalStateException("Vertex buffer slot must be between 0 and 16");
                }
                if (glRenderPass.vertexBuffers[draw.slot()] != null) {
                    ((GlBuffer)glRenderPass.vertexBuffers[draw.slot()].buffer()).checkCanBeUsed();
                }
                if (glRenderPass.vertexBuffers[draw.slot()] == null) {
                    throw new IllegalStateException("Missing vertex buffer at slot " + draw.slot());
                }
                if (glRenderPass.vertexBuffers[draw.slot()].buffer().isClosed()) {
                    throw new IllegalStateException("Vertex buffer at slot " + draw.slot() + " has been closed!");
                }
            }
            if ((biConsumer = draw.uniformUploaderConsumer()) != null) {
                biConsumer.accept(t, (string, gpuBufferSlice) -> {
                    block3: {
                        ((GlBuffer)gpuBufferSlice.buffer()).checkCanBeUsed();
                        Uniform uniform = glRenderPass.pipeline.program().getUniform(string);
                        if (uniform instanceof Uniform.Ubo) {
                            int n;
                            Uniform.Ubo ubo = (Uniform.Ubo)uniform;
                            try {
                                int n2;
                                int n3 = n2 = ubo.blockBinding();
                                if (!true) break block3;
                                n = n2;
                            }
                            catch (Throwable throwable) {
                                throw new MatchException(throwable.toString(), throwable);
                            }
                            GL33C.glBindBufferRange((int)35345, (int)n, (int)((GlBuffer)gpuBufferSlice.buffer()).handle(), (long)gpuBufferSlice.offset(), (long)gpuBufferSlice.length());
                        }
                    }
                });
            }
            if (glRenderPass.vertexBufferDirty) {
                this.lastVertexArray = this.device.vertexArrayCache().bindVertexArray(glRenderPass.pipeline.info().getVertexFormatBindings(), glRenderPass.vertexBuffers, null);
                glRenderPass.vertexBufferDirty = false;
            }
            this.drawFromBuffers(glRenderPass, draw.baseVertex(), draw.firstIndex(), draw.indexCount(), indexType2, glRenderPass.pipeline, 1, 0);
        }
    }

    public void clearColorTexture(GpuTexture gpuTexture, Vector4fc vector4fc) {
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)gpuTexture).id, 0, 0, 36160);
        GL33C.glClearColor((float)vector4fc.x(), (float)vector4fc.y(), (float)vector4fc.z(), (float)vector4fc.w());
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask((int)15);
        GlStateManager._clear((int)16384);
        GlStateManager._glFramebufferTexture2D((int)36160, (int)36064, (int)3553, (int)0, (int)0);
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
    }

    public void copyBufferToTexture(GpuBufferSlice gpuBufferSlice, int n, int n2, int n3, int n4, GpuTexture gpuTexture, int n5, int n6, int n7, int n8, int n9, int n10) {
        int n11;
        if ((gpuTexture.usage() & 0x10) != 0) {
            n11 = GlConst.CUBEMAP_TARGETS[n10 % 6];
            GL33C.glBindTexture((int)34067, (int)((GlTexture)gpuTexture).id);
        } else {
            n11 = 3553;
            GlStateManager._bindTexture((int)((GlTexture)gpuTexture).id);
        }
        int n12 = gpuTexture.getFormat().blockSize();
        long l = (long)n + (long)n2 * (long)n3;
        long l2 = l * (long)n12;
        GlBuffer glBuffer = (GlBuffer)gpuBufferSlice.buffer();
        GlStateManager._glBindBuffer((int)35052, (int)glBuffer.handle());
        GlStateManager._pixelStore((int)3314, (int)n3);
        GlStateManager._pixelStore((int)32878, (int)n4);
        GlStateManager._pixelStore((int)3316, (int)0);
        GlStateManager._pixelStore((int)3315, (int)0);
        GlStateManager._pixelStore((int)3317, (int)gpuTexture.getFormat().byteAlignment());
        GlStateManager._texSubImage2D((int)n11, (int)n9, (int)n5, (int)n6, (int)n7, (int)n8, (int)GlConst.toGlExternalId((GpuFormat)gpuTexture.getFormat()), (int)GlConst.toGlType((GpuFormat)gpuTexture.getFormat()), (long)(gpuBufferSlice.offset() + l2));
        GlStateManager._glBindBuffer((int)35052, (int)0);
    }

    protected void executeDraw(GlRenderPass glRenderPass, int n, int n2, int n3, IndexType indexType, int n4, int n5) {
        if (!this.trySetup(glRenderPass, Collections.emptyList())) {
            return;
        }
        this.validateDraw(glRenderPass, indexType);
        this.lastVertexArray = this.device.vertexArrayCache().bindVertexArray(glRenderPass.pipeline.info().getVertexFormatBindings(), glRenderPass.vertexBuffers, glRenderPass.vertexBufferDirty ? null : this.lastVertexArray);
        glRenderPass.vertexBufferDirty = false;
        this.drawFromBuffers(glRenderPass, n, n2, n3, indexType, glRenderPass.pipeline, n4, n5);
    }

    public void clearDepthTexture(GpuTexture gpuTexture, double d) {
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, 0, ((GlTexture)gpuTexture).id, 0, 36160);
        GL33C.glDrawBuffer((int)0);
        GL33C.glClearDepth((double)d);
        GlStateManager._depthMask((boolean)true);
        GlStateManager._disableScissorTest();
        GlStateManager._clear((int)256);
        GL33C.glDrawBuffer((int)36064);
        GlStateManager._glFramebufferTexture2D((int)36160, (int)36096, (int)3553, (int)0, (int)0);
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
    }

    public void copyTextureToTexture(GpuTexture gpuTexture, GpuTexture gpuTexture2, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        GlStateManager.clearGlErrors();
        GlStateManager._disableScissorTest();
        boolean bl = gpuTexture.getFormat().hasDepthAspect();
        int n8 = ((GlTexture)gpuTexture).glId();
        int n9 = ((GlTexture)gpuTexture2).glId();
        this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, bl ? 0 : n8, bl ? n8 : 0, 0, 0);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, bl ? 0 : n9, bl ? n9 : 0, 0, 0);
        this.device.directStateAccess().blitFrameBuffers(this.readFbo, this.drawFbo, n4, n5, n6, n7, n2, n3, n6, n7, bl ? 256 : 16384, 9728);
        int n10 = GlStateManager._getError();
        if (n10 != 0) {
            throw new IllegalStateException("Couldn't perform copyToTexture for texture " + gpuTexture.getLabel() + " to " + gpuTexture2.getLabel() + ": GL error " + n10);
        }
    }

    protected void executeDrawIndirect(GlRenderPass glRenderPass, IndexType indexType, GlBuffer glBuffer, long l, int n) {
        if (!this.trySetup(glRenderPass, Collections.emptyList())) {
            return;
        }
        this.validateDraw(glRenderPass, indexType);
        this.lastVertexArray = this.device.vertexArrayCache().bindVertexArray(glRenderPass.pipeline.info().getVertexFormatBindings(), glRenderPass.vertexBuffers, glRenderPass.vertexBufferDirty ? null : this.lastVertexArray);
        glRenderPass.vertexBufferDirty = false;
        GlStateManager._glBindBuffer((int)36671, (int)glBuffer.handle());
        if (indexType == null) {
            if (n > 1) {
                ARBMultiDrawIndirect.glMultiDrawArraysIndirect((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (long)l, (int)n, (int)0);
            } else {
                ARBDrawIndirect.glDrawArraysIndirect((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (long)l);
            }
        } else {
            GlStateManager._glBindBuffer((int)34963, (int)((GlBuffer)glRenderPass.indexBuffer).handle());
            if (n > 1) {
                ARBMultiDrawIndirect.glMultiDrawElementsIndirect((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (int)GlConst.toGl((IndexType)indexType), (long)l, (int)n, (int)0);
            } else {
                ARBDrawIndirect.glDrawElementsIndirect((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (int)GlConst.toGl((IndexType)indexType), (long)l);
            }
        }
    }

    public RenderPassBackend createRenderPass(RenderPassDescriptor renderPassDescriptor) {
        OptionalDouble optionalDouble;
        Object object;
        int n;
        this.device.debugLabels().pushDebugGroup(renderPassDescriptor.label());
        List list = renderPassDescriptor.colorAttachments();
        this.renderPassColorTextures.clear();
        for (RenderPassDescriptor.Attachment attachment : list) {
            this.renderPassColorTextures.add((FrameBufferAttachment)(attachment != null ? (GlTextureView)attachment.textureView() : null));
        }
        RenderPassDescriptor.Attachment attachment = renderPassDescriptor.depthAttachment();
        int n2 = this.device.frameBufferCache().getFbo(this.device.directStateAccess(), this.renderPassColorTextures, attachment == null ? null : (GlTextureView)attachment.textureView());
        GlStateManager._glBindFramebuffer((int)36160, (int)n2);
        assert (renderPassDescriptor.renderArea != null);
        GlStateManager._enableScissorTest();
        GlStateManager._scissorBox((int)renderPassDescriptor.renderArea.x(), (int)renderPassDescriptor.renderArea.y(), (int)renderPassDescriptor.renderArea.width(), (int)renderPassDescriptor.renderArea.height());
        for (n = 0; n < list.size(); ++n) {
            RenderPassDescriptor.Attachment attachment2 = (RenderPassDescriptor.Attachment)list.get(n);
            if (attachment2 == null || !((Optional)(object = (Optional)attachment2.clearValue())).isPresent()) continue;
            GlStateManager._colorMask((int)n, (int)15);
            GlStateManager._clearBuffer((int)n, (Vector4fc)((Vector4fc)((Optional)object).get()));
        }
        if (attachment != null && (optionalDouble = (OptionalDouble)attachment.clearValue()).isPresent()) {
            GlStateManager._depthMask((boolean)true);
            GlStateManager._clearBuffer((double)optionalDouble.getAsDouble());
        }
        n = 0;
        int n3 = 0;
        if (!list.isEmpty()) {
            for (RenderPassDescriptor.Attachment attachment3 : list) {
                if (attachment3 == null) continue;
                GpuTextureView gpuTextureView = attachment3.textureView();
                n = gpuTextureView.getWidth(0);
                n3 = gpuTextureView.getHeight(0);
            }
        } else if (attachment != null) {
            n = attachment.textureView().getWidth(0);
            n3 = attachment.textureView().getHeight(0);
        }
        GlStateManager._viewport((int)0, (int)0, (int)n, (int)n3);
        this.lastPipeline = null;
        object = new ScissorState();
        object.enable(renderPassDescriptor.renderArea.x(), renderPassDescriptor.renderArea.y(), renderPassDescriptor.renderArea.width(), renderPassDescriptor.renderArea.height());
        return new GlRenderPass(this, this.device, attachment != null, this.renderPassColorTextures.size(), (ScissorState)object);
    }

    public void executeDraws(GlRenderPass glRenderPass, IndexType indexType, PointerBuffer pointerBuffer, IntBuffer intBuffer, IntBuffer intBuffer2, int n) {
        if (!this.trySetup(glRenderPass, Collections.emptyList())) {
            return;
        }
        this.validateDraw(glRenderPass, indexType);
        this.lastVertexArray = this.device.vertexArrayCache().bindVertexArray(glRenderPass.pipeline.info().getVertexFormatBindings(), glRenderPass.vertexBuffers, glRenderPass.vertexBufferDirty ? null : this.lastVertexArray);
        glRenderPass.vertexBufferDirty = false;
        if (indexType == null) {
            GL33C.nglMultiDrawArrays((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (long)MemoryUtil.memAddress((IntBuffer)intBuffer2), (long)MemoryUtil.memAddress((IntBuffer)intBuffer), (int)n);
        } else {
            GlStateManager._glBindBuffer((int)34963, (int)((GlBuffer)glRenderPass.indexBuffer).handle());
            assert (pointerBuffer != null);
            GL33C.nglMultiDrawElementsBaseVertex((int)GlConst.toGl((PrimitiveTopology)glRenderPass.pipeline.info().getPrimitiveTopology()), (long)MemoryUtil.memAddress((IntBuffer)intBuffer), (int)GlConst.toGl((IndexType)indexType), (long)MemoryUtil.memAddress((CustomBuffer)pointerBuffer), (int)n, (long)MemoryUtil.memAddress((IntBuffer)intBuffer2));
        }
    }

    public void copyToBuffer(GpuBufferSlice gpuBufferSlice, GpuBufferSlice gpuBufferSlice2) {
        GlBuffer glBuffer = (GlBuffer)gpuBufferSlice.buffer();
        GlBuffer glBuffer2 = (GlBuffer)gpuBufferSlice2.buffer();
        glBuffer.checkCanBeUsed();
        glBuffer2.checkCanBeUsed();
        this.device.directStateAccess().copyBufferSubData(glBuffer.handle(), glBuffer2.handle(), gpuBufferSlice.offset(), gpuBufferSlice2.offset(), gpuBufferSlice.length());
    }

    public void submitRenderPass() {
        GlStateManager._glBindFramebuffer((int)36160, (int)0);
        this.device.debugLabels().popDebugGroup();
    }

    private boolean trySetup(GlRenderPass glRenderPass, Collection<String> collection) {
        void local7_17;
        boolean bl;
        Object object;
        if (GlRenderPass.VALIDATION) {
            if (glRenderPass.pipeline == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }
            if (glRenderPass.pipeline.program() == GlProgram.INVALID_PROGRAM) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }
            for (BindGroupLayout.UniformDescription uniformDescription : BindGroupLayout.flattenUniforms((List)glRenderPass.pipeline.info().getBindGroupLayouts())) {
                GpuBufferSlice gpuBufferSlice = (GpuBufferSlice)glRenderPass.uniforms.get(uniformDescription.name());
                if (collection.contains(uniformDescription.name())) continue;
                if (gpuBufferSlice == null) {
                    throw new IllegalStateException("Missing uniform " + uniformDescription.name() + " (should be " + String.valueOf(uniformDescription.type()) + ")");
                }
                ((GlBuffer)gpuBufferSlice.buffer()).checkCanBeUsed();
                if (uniformDescription.type() == UniformType.UNIFORM_BUFFER) {
                    if (gpuBufferSlice.buffer().isClosed()) {
                        throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " is already closed");
                    }
                    if ((gpuBufferSlice.buffer().usage() & 0x80) == 0) {
                        throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " must have GpuBuffer.USAGE_UNIFORM");
                    }
                }
                if (uniformDescription.type() != UniformType.TEXEL_BUFFER) continue;
                if (gpuBufferSlice.offset() != 0L) throw new IllegalStateException("Uniform texel buffers do not support a slice of a buffer, must be entire buffer");
                if (gpuBufferSlice.length() != gpuBufferSlice.buffer().size()) {
                    throw new IllegalStateException("Uniform texel buffers do not support a slice of a buffer, must be entire buffer");
                }
                if ((gpuBufferSlice.buffer().usage() & 0x100) == 0) {
                    throw new IllegalStateException("Uniform texel buffer " + uniformDescription.name() + " must have GpuBuffer.USAGE_UNIFORM_TEXEL_BUFFER");
                }
                if (uniformDescription.gpuFormat() != null) continue;
                throw new IllegalStateException("Invalid uniform texel buffer " + uniformDescription.name() + " (missing a texture format)");
            }
            for (Map.Entry entry : glRenderPass.pipeline.program().getUniforms().entrySet()) {
                if (!(entry.getValue() instanceof Uniform.Sampler)) continue;
                String string = (String)entry.getKey();
                object = (GlRenderPass.TextureViewAndSampler)glRenderPass.samplers.get(string);
                if (object == null) {
                    throw new IllegalStateException("Missing sampler " + string);
                }
                GlTextureView glTextureView = object.view();
                if (glTextureView.isClosed()) {
                    throw new IllegalStateException("Texture view " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
                }
                if ((glTextureView.texture().usage() & 4) == 0) {
                    throw new IllegalStateException("Texture view " + string + " (" + glTextureView.texture().getLabel() + ") must have USAGE_TEXTURE_BINDING!");
                }
                if (!object.sampler().isClosed()) continue;
                throw new IllegalStateException("Sampler for " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
            }
            if (glRenderPass.pipeline.info().wantsDepthTexture() && !glRenderPass.hasDepthTexture()) {
                LOGGER.warn("Render pipeline {} wants a depth texture but none was provided - this is probably a bug", (Object)glRenderPass.pipeline.info().getLocation());
            }
        } else {
            if (glRenderPass.pipeline == null) return false;
            if (glRenderPass.pipeline.program() == GlProgram.INVALID_PROGRAM) {
                return false;
            }
        }
        RenderPipeline renderPipeline = glRenderPass.pipeline.info();
        GlProgram glProgram = glRenderPass.pipeline.program();
        this.applyPipelineState(renderPipeline);
        boolean bl2 = bl = this.lastProgram != glProgram;
        if (bl) {
            GlStateManager._glUseProgram((int)glProgram.getProgramId());
            this.lastProgram = glProgram;
        }
        block11: for (Map.Entry<String, Uniform> entry : glProgram.getUniforms().entrySet()) {
            int n;
            int n2;
            int n3;
            int n4;
            Uniform uniform;
            String string = entry.getKey();
            boolean bl3 = glRenderPass.dirtyUniforms.contains(string);
            Objects.requireNonNull(entry.getValue());
            int n5 = 0;
            switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{Uniform.Ubo.class, Uniform.Utb.class, Uniform.Sampler.class}, (Uniform)uniform, n5)) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    int n6;
                    Uniform.Ubo ubo = (Uniform.Ubo)uniform;
                    try {
                        n6 = n4 = ubo.blockBinding();
                    }
                    catch (Throwable throwable) {
                        throw new MatchException(throwable.toString(), throwable);
                    }
                }
                int n7 = n4;
                if (!bl3) continue block11;
                GpuBufferSlice gpuBufferSlice = (GpuBufferSlice)glRenderPass.uniforms.get(string);
                GL33C.glBindBufferRange((int)35345, (int)n7, (int)((GlBuffer)gpuBufferSlice.buffer()).handle(), (long)gpuBufferSlice.offset(), (long)gpuBufferSlice.length());
                continue block11;
                case 1: {
                    GpuFormat gpuFormat;
                    int n8;
                    int n9;
                    int n6;
                    Uniform.Utb utb = (Uniform.Utb)uniform;
                    {
                        GpuFormat gpuFormat2;
                        n3 = n9 = utb.location();
                        n6 = n9;
                        n3 = n9 = utb.samplerIndex();
                        n8 = n9;
                        gpuFormat = gpuFormat2 = utb.format();
                        n3 = n9 = utb.texture();
                    }
                    int n10 = n9;
                    if (bl || bl3) {
                        GlStateManager._glUniform1i((int)n6, (int)n8);
                    }
                    GlStateManager._activeTexture((int)(33984 + n8));
                    GL33C.glBindTexture((int)35882, (int)n10);
                    if (!bl3) continue block11;
                    GpuBufferSlice gpuBufferSlice2 = (GpuBufferSlice)glRenderPass.uniforms.get(string);
                    GL33C.glTexBuffer((int)35882, (int)GlConst.toGlInternalId((GpuFormat)gpuFormat), (int)((GlBuffer)gpuBufferSlice2.buffer()).handle());
                    continue block11;
                }
                case 2:
            }
            Uniform.Sampler sampler = (Uniform.Sampler)uniform;
            {
                int n11 = n2 = sampler.location();
                n3 = n2;
                n11 = n2 = sampler.samplerIndex();
            }
            int n12 = n2;
            GlRenderPass.TextureViewAndSampler textureViewAndSampler = (GlRenderPass.TextureViewAndSampler)glRenderPass.samplers.get(string);
            if (textureViewAndSampler == null) continue;
            GlTextureView glTextureView = textureViewAndSampler.view();
            if (bl || bl3) {
                GlStateManager._glUniform1i((int)n3, (int)n12);
            }
            GlStateManager._activeTexture((int)(33984 + n12));
            GlTexture glTexture = glTextureView.texture();
            if ((glTexture.usage() & 0x10) != 0) {
                n = 34067;
                GL33C.glBindTexture((int)34067, (int)glTexture.id);
            } else {
                n = 3553;
                GlStateManager._bindTexture((int)glTexture.id);
            }
            GL33C.glBindSampler((int)n12, (int)textureViewAndSampler.sampler().getId());
            GlStateManager._texParameter((int)n, (int)33084, (int)glTextureView.baseMipLevel());
            GlStateManager._texParameter((int)n, (int)33085, (int)(glTextureView.baseMipLevel() + glTextureView.mipLevels() - 1));
        }
        glRenderPass.dirtyUniforms.clear();
        object = new int[glRenderPass.colorAttachmentCount];
        boolean bl4 = false;
        while (local7_17 < glRenderPass.colorAttachmentCount) {
            object[local7_17] = 36064 + local7_17;
            ++local7_17;
        }
        GL33C.glDrawBuffers((int[])object);
        if (glRenderPass.isScissorEnabled()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox((int)glRenderPass.getScissorX(), (int)glRenderPass.getScissorY(), (int)glRenderPass.getScissorWidth(), (int)glRenderPass.getScissorHeight());
            return true;
        }
        GlStateManager._disableScissorTest();
        return true;
    }
}