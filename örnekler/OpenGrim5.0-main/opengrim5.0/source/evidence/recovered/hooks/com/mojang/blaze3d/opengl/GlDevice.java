 
















package com.mojang.blaze3d.opengl;

import a.c0;
import a.mg;
import b.b;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.GpuOutOfMemoryException;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.GpuDebugOptions;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.systems.DeviceInfo;
import com.mojang.blaze3d.systems.GpuDeviceBackend;
import com.mojang.blaze3d.systems.GpuQueryPool;
import com.mojang.blaze3d.systems.GpuSurfaceBackend;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.ARBClipControl;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class GlDevice
implements GpuDeviceBackend {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected static boolean USE_GL_ARB_vertex_attrib_binding = true;
    protected static boolean USE_GL_KHR_debug = true;
    protected static boolean USE_GL_EXT_debug_label = true;
    protected static boolean USE_GL_ARB_debug_output = true;
    protected static boolean USE_GL_ARB_direct_state_access = true;
    protected static boolean USE_GL_ARB_buffer_storage = true;
    protected static boolean USE_GL_ARB_base_instance = true;
    protected static boolean USE_GL_ARB_draw_indirect = true;
    protected static boolean USE_GL_ARB_multi_draw_indirect = true;
    protected static boolean USE_GL_ARB_shader_draw_parameters = true;
    private final GlCommandEncoder encoder;
    private final GlDebug debugLog;
    private final GlDebugLabel debugLabels;
    private final DirectStateAccess directStateAccess;
    private final ShaderSource defaultShaderSource;
    private final Map<RenderPipeline, GlRenderPipeline> pipelineCache = new IdentityHashMap<RenderPipeline, GlRenderPipeline>();
    private final Map<ShaderCompilationKey, GlShaderModule> shaderCache = new HashMap<ShaderCompilationKey, GlShaderModule>();
    private final FrameBufferCache frameBufferCache = new FrameBufferCache();
    private final VertexArrayCache vertexArrayCache;
    private final BufferStorage bufferStorage;
    private final DeviceInfo deviceInfo;

    public GlDevice(long l, ShaderSource shaderSource, GpuDebugOptions gpuDebugOptions) {
        int n;
        GLFW.glfwMakeContextCurrent((long)l);
        GLCapabilities gLCapabilities = GL.createCapabilities();
        HashSet<String> hashSet = new HashSet<String>();
        if (gLCapabilities.GL_EXT_texture_filter_anisotropic) {
            n = Mth.floor((float)GL33C.glGetFloat((int)34047));
            hashSet.add("GL_EXT_texture_filter_anisotropic");
        } else {
            n = 1;
        }
        GlHeuristics glHeuristics = new GlHeuristics(GlStateManager._getString((int)7937));
        this.debugLog = GlDebug.enableDebugCallback((int)gpuDebugOptions.logLevel(), (boolean)gpuDebugOptions.synchronousLogs(), hashSet);
        this.debugLabels = GlDebugLabel.create((GLCapabilities)gLCapabilities, (boolean)gpuDebugOptions.useLabels(), hashSet);
        this.vertexArrayCache = VertexArrayCache.create((GLCapabilities)gLCapabilities, (GlDebugLabel)this.debugLabels, hashSet);
        this.handler$bef000$sodium$disableBufferStorage(l, shaderSource, gpuDebugOptions, null);
        this.bufferStorage = BufferStorage.create((GLCapabilities)gLCapabilities, hashSet);
        this.directStateAccess = DirectStateAccess.create((GLCapabilities)gLCapabilities, hashSet, (GlHeuristics)glHeuristics);
        this.defaultShaderSource = shaderSource;
        GL33C.glEnable((int)34895);
        GL33C.glEnable((int)34370);
        if (gLCapabilities.GL_ARB_clip_control) {
            ARBClipControl.glClipControl((int)36001, (int)37727);
            hashSet.add("GL_ARB_clip_control");
        }
        if (gLCapabilities.GL_ARB_shader_draw_parameters && USE_GL_ARB_shader_draw_parameters) {
            hashSet.add("GL_ARB_shader_draw_parameters");
        }
        if (gLCapabilities.GL_ARB_draw_indirect && USE_GL_ARB_draw_indirect) {
            hashSet.add("GL_ARB_draw_indirect");
            if (gLCapabilities.GL_ARB_multi_draw_indirect && USE_GL_ARB_multi_draw_indirect) {
                hashSet.add("GL_ARB_multi_draw_indirect");
            }
        }
        if (gLCapabilities.GL_ARB_base_instance && USE_GL_ARB_base_instance) {
            hashSet.add("GL_ARB_base_instance");
        }
        this.deviceInfo = glHeuristics.createDeviceInfo(gLCapabilities, n, hashSet);
        this.encoder = new GlCommandEncoder(this);
    }

    public void close() {
        this.clearPipelineCache();
        this.encoder.close();
    }

    public CommandEncoderBackend createCommandEncoder() {
        return this.encoder;
    }

    public GpuSampler createSampler(AddressMode addressMode, AddressMode addressMode2, FilterMode filterMode, FilterMode filterMode2, int n, OptionalDouble optionalDouble) {
        return new GlSampler(addressMode, addressMode2, filterMode, filterMode2, n, optionalDouble);
    }

    public GpuBuffer createBuffer(Supplier<String> supplier, int n, long l) {
        GlStateManager.clearGlErrors();
        GlBuffer glBuffer = this.bufferStorage.createBuffer(this.directStateAccess, n, l);
        int n2 = GlStateManager._getError();
        if (n2 == 1285) {
            throw new GpuOutOfMemoryException("Could not allocate buffer of " + l + " for " + String.valueOf(supplier));
        }
        if (n2 != 0) {
            throw new IllegalStateException("OpenGL error " + n2);
        }
        this.debugLabels.applyLabel(glBuffer, supplier);
        return glBuffer;
    }

    public GpuBuffer createBuffer(Supplier<String> supplier, int n, ByteBuffer byteBuffer) {
        GlStateManager.clearGlErrors();
        long l = byteBuffer.remaining();
        GlBuffer glBuffer = this.bufferStorage.createBuffer(this.directStateAccess, n, byteBuffer);
        int n2 = GlStateManager._getError();
        if (n2 == 1285) {
            throw new GpuOutOfMemoryException("Could not allocate buffer of " + l + " for " + String.valueOf(supplier));
        }
        if (n2 != 0) {
            throw new IllegalStateException("OpenGL error " + n2);
        }
        this.debugLabels.applyLabel(glBuffer, supplier);
        return glBuffer;
    }

    public DeviceInfo getDeviceInfo() {
        return this.deviceInfo;
    }

    public GpuSurfaceBackend createSurface(long l) {
        return new GlSurface(l);
    }

    public List<String> getLastDebugMessages() {
        return this.debugLog == null ? Collections.emptyList() : this.debugLog.getLastOpenGlDebugMessages();
    }

    
    private void handler$bef000$sodium$disableBufferStorage(long l, ShaderSource shaderSource, GpuDebugOptions gpuDebugOptions, CallbackInfo callbackInfo) {
        String string = GlStateManager._getString((int)7936);
        String string2 = GlStateManager._getString((int)7937);
        boolean bl = string2.toLowerCase(Locale.ROOT).contains("nvidia");
        boolean bl2 = !string.contains("intel") ? false : (string2.contains("2500") ? true : (string2.contains("4000") ? true : string2.contains("hd graphics (byt)") || string2.endsWith("hd graphics")));
        USE_GL_ARB_buffer_storage = !bl && !bl2;
    }

    private static void sacrificeShaderToOpenGlAndAmd() {
        int n = GlStateManager.glCreateShader((int)35633);
        int n2 = GlStateManager.glCreateProgram();
        GlStateManager.glAttachShader((int)n2, (int)n);
        GlStateManager.glDeleteShader((int)n);
        GlStateManager.glDeleteProgram((int)n2);
    }

    public GpuTexture createTexture(String string, int n, GpuFormat gpuFormat, int n2, int n3, int n4, int n5) {
        int n6;
        int n7;
        boolean bl;
        GlStateManager.clearGlErrors();
        int n8 = GlStateManager._genTexture();
        if (string == null) {
            string = String.valueOf(n8);
        }
        boolean bl2 = bl = (n & 0x10) != 0;
        if (bl) {
            GL33C.glBindTexture((int)34067, (int)n8);
            n7 = 34067;
        } else {
            GlStateManager._bindTexture((int)n8);
            n7 = 3553;
        }
        GlStateManager._texParameter((int)n7, (int)33085, (int)(n5 - 1));
        GlStateManager._texParameter((int)n7, (int)33082, (int)0);
        GlStateManager._texParameter((int)n7, (int)33083, (int)(n5 - 1));
        if (gpuFormat.hasDepthAspect()) {
            GlStateManager._texParameter((int)n7, (int)34892, (int)0);
        }
        int n9 = GlConst.toGlInternalId((GpuFormat)gpuFormat);
        int n10 = GlConst.toGlExternalId((GpuFormat)gpuFormat);
        int n11 = GlConst.toGlType((GpuFormat)gpuFormat);
        if (n9 == 0 || n10 == 0 || n11 == 0) {
            throw new IllegalArgumentException(String.valueOf(gpuFormat) + " format cannot be used to create textures");
        }
        if (bl) {
            for (int n12 : GlConst.CUBEMAP_TARGETS) {
                for (int i = 0; i < n5; ++i) {
                    GlStateManager._texImage2D((int)n12, (int)i, (int)n9, (int)(n2 >> i), (int)(n3 >> i), (int)0, (int)n10, (int)n11, null);
                }
            }
        } else {
            for (int i = 0; i < n5; ++i) {
                GlStateManager._texImage2D((int)n7, (int)i, (int)n9, (int)(n2 >> i), (int)(n3 >> i), (int)0, (int)n10, (int)n11, null);
            }
        }
        if ((n6 = GlStateManager._getError()) == 1285) {
            throw new GpuOutOfMemoryException("Could not allocate texture of " + n2 + "x" + n3 + " for " + string);
        }
        if (n6 != 0) {
            throw new IllegalStateException("OpenGL error " + n6);
        }
        GlTexture glTexture = new GlTexture(n, string, gpuFormat, n2, n3, n4, n5, n8, this.frameBufferCache);
        this.debugLabels.applyLabel(glTexture);
        return glTexture;
    }

    public GpuTexture createTexture(Supplier<String> supplier, int n, GpuFormat gpuFormat, int n2, int n3, int n4, int n5) {
        return this.createTexture(this.debugLabels.exists() && supplier != null ? supplier.get() : null, n, gpuFormat, n2, n3, n4, n5);
    }

    public GlRenderPipeline precompilePipeline(RenderPipeline renderPipeline2, ShaderSource shaderSource) {
        ShaderSource shaderSource2 = shaderSource == null ? this.defaultShaderSource : shaderSource;
        return this.pipelineCache.computeIfAbsent(renderPipeline2, renderPipeline -> this.compilePipeline((RenderPipeline)renderPipeline, shaderSource2));
    }

    public GpuQueryPool createTimestampQueryPool(int n) {
        return new GlQueryPool(n);
    }

    public GpuTextureView createTextureView(GpuTexture gpuTexture, int n, int n2) {
        return new GlTextureView((GlTexture)gpuTexture, n, n2, this.frameBufferCache);
    }

    public GpuTextureView createTextureView(GpuTexture gpuTexture) {
        return this.createTextureView(gpuTexture, 0, gpuTexture.getMipLevels());
    }

    public void clearPipelineCache() {
        for (GlRenderPipeline glRenderPipeline : this.pipelineCache.values()) {
            if (glRenderPipeline.program() == GlProgram.INVALID_PROGRAM) continue;
            glRenderPipeline.program().close();
        }
        this.pipelineCache.clear();
        for (GlShaderModule glShaderModule : this.shaderCache.values()) {
            if (glShaderModule == GlShaderModule.INVALID_SHADER) continue;
            glShaderModule.close();
        }
        this.shaderCache.clear();
        String string = GlStateManager._getString((int)7937);
        if (string.contains("AMD")) {
            GlDevice.sacrificeShaderToOpenGlAndAmd();
        }
    }

    public long getTimestampNow() {
        return GL33C.glGetInteger64((int)36392);
    }

    private GlProgram compileProgram(RenderPipeline renderPipeline, ShaderSource shaderSource) {
        GlShaderModule glShaderModule = this.getOrCompileShader(renderPipeline.getVertexShader(), ShaderType.VERTEX, renderPipeline.getShaderDefines(), shaderSource);
        GlShaderModule glShaderModule2 = this.getOrCompileShader(renderPipeline.getFragmentShader(), ShaderType.FRAGMENT, renderPipeline.getShaderDefines(), shaderSource);
        if (glShaderModule == GlShaderModule.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: vertex shader {} was invalid", (Object)renderPipeline.getLocation(), (Object)renderPipeline.getVertexShader());
            return GlProgram.INVALID_PROGRAM;
        }
        if (glShaderModule2 == GlShaderModule.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: fragment shader {} was invalid", (Object)renderPipeline.getLocation(), (Object)renderPipeline.getFragmentShader());
            return GlProgram.INVALID_PROGRAM;
        }
        try {
            GlProgram glProgram;
            Object[] objectArray;
            Object local10_5 = null;
            String string = renderPipeline.getLocation().toString();
            VertexFormat[] vertexFormatArray = renderPipeline.getVertexFormatBindings();
            GlShaderModule glShaderModule3 = glShaderModule2;
            GlShaderModule glShaderModule4 = glShaderModule;
            try {
                objectArray = new Object[]{glShaderModule4, glShaderModule3, vertexFormatArray, string};
                glProgram = GlProgram.link((GlShaderModule)objectArray[0], (GlShaderModule)objectArray[1], (VertexFormat[])objectArray[2], (String)objectArray[3]);
            }
            catch (Exception exception) {
                if (!(exception instanceof ShaderManager.CompilationException)) {
                    throw exception;
                }
                try (mg mg2 = c0.v((GlShaderModule)glShaderModule4, (GlShaderModule)glShaderModule3);){
                    if (mg2 == null) {
                        throw exception;
                    }
                    objectArray = new Object[]{mg2.H0(), mg2.Hi(), vertexFormatArray, string};
                    GlProgram glProgram2 = GlProgram.link((GlShaderModule)objectArray[0], (GlShaderModule)objectArray[1], (VertexFormat[])objectArray[2], (String)objectArray[3]);
                    glProgram = glProgram2;
                }
            }
            GlProgram glProgram3 = glProgram;
            glProgram3.setupBindGroupLayouts(renderPipeline.getBindGroupLayouts());
            this.debugLabels.applyLabel(glProgram3);
            return glProgram3;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.error("Couldn't compile program for pipeline {}: {}", (Object)renderPipeline.getLocation(), (Object)illegalArgumentException.getMessage());
            return GlProgram.INVALID_PROGRAM;
        }
        catch (ShaderManager.CompilationException compilationException) {
            LOGGER.error("Couldn't compile program for pipeline {}: {}", (Object)renderPipeline.getLocation(), (Object)compilationException);
            return GlProgram.INVALID_PROGRAM;
        }
    }

    public DirectStateAccess directStateAccess() {
        return this.directStateAccess;
    }

    protected GlShaderModule getOrCompileShader(Identifier identifier, ShaderType shaderType, ShaderDefines shaderDefines, ShaderSource shaderSource) {
        b b2 = new b(true);
        GlShaderModule glShaderModule = c0.p((Identifier)identifier, (ShaderType)shaderType, (ShaderDefines)shaderDefines);
        if (glShaderModule != null) {
            b2.d((Object)glShaderModule);
        }
        if (b2.a()) {
            return (GlShaderModule)b2.b();
        }
        ShaderCompilationKey shaderCompilationKey2 = new ShaderCompilationKey(identifier, shaderType, shaderDefines);
        return this.shaderCache.computeIfAbsent(shaderCompilationKey2, shaderCompilationKey -> this.compileShader((ShaderCompilationKey)shaderCompilationKey, shaderSource));
    }

    private GlShaderModule compileShader(ShaderCompilationKey shaderCompilationKey, ShaderSource shaderSource) {
        String string = shaderSource.get(shaderCompilationKey.id, shaderCompilationKey.type);
        if (string == null) {
            LOGGER.error("Couldn't find source for {} shader ({})", (Object)shaderCompilationKey.type, (Object)shaderCompilationKey.id);
            return GlShaderModule.INVALID_SHADER;
        }
        String string2 = GlslPreprocessor.injectDefines((String)string, (ShaderDefines)shaderCompilationKey.defines);
        int n = GlStateManager.glCreateShader((int)GlConst.toGl((ShaderType)shaderCompilationKey.type));
        GlStateManager.glShaderSource((int)n, (String)string2);
        GlStateManager.glCompileShader((int)n);
        if (GlStateManager.glGetShaderi((int)n, (int)35713) == 0) {
            String string3 = StringUtils.trim((String)GlStateManager.glGetShaderInfoLog((int)n, (int)32768));
            LOGGER.error("Couldn't compile {} shader ({}): {}", new Object[]{shaderCompilationKey.type.getName(), shaderCompilationKey.id, string3});
            return GlShaderModule.INVALID_SHADER;
        }
        GlShaderModule glShaderModule = new GlShaderModule(n, shaderCompilationKey.id, shaderCompilationKey.type);
        this.debugLabels.applyLabel(glShaderModule);
        return glShaderModule;
    }

    public FrameBufferCache frameBufferCache() {
        return this.frameBufferCache;
    }

    public VertexArrayCache vertexArrayCache() {
        return this.vertexArrayCache;
    }

    private GlRenderPipeline compilePipeline(RenderPipeline renderPipeline, ShaderSource shaderSource) {
        return new GlRenderPipeline(renderPipeline, this.compileProgram(renderPipeline, shaderSource));
    }

    public BufferStorage getBufferStorage() {
        return this.bufferStorage;
    }

    public GlDebugLabel debugLabels() {
        return this.debugLabels;
    }

    protected GlRenderPipeline getOrCompilePipeline(RenderPipeline renderPipeline2) {
        return this.pipelineCache.computeIfAbsent(renderPipeline2, renderPipeline -> this.compilePipeline((RenderPipeline)renderPipeline, this.defaultShaderSource));
    }

    public boolean isDebuggingEnabled() {
        return this.debugLog != null;
    }
}