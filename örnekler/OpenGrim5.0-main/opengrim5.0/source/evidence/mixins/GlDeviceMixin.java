 

















package grim.mixins;

import a.c0;
import a.mg;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.GpuDebugOptions;
import com.mojang.blaze3d.shaders.ShaderSource;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.vertex.VertexFormat;
import grim.mixin.Mixin;
import java.util.HashSet;
import java.util.Locale;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.ARBClipControl;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "com.mojang.blaze3d.opengl.GlDevice")
public abstract class GlDeviceMixin {
    
    
    
    private void onDisableBufferStorage(long l, ShaderSource shaderSource, GpuDebugOptions gpuDebugOptions, CallbackInfo callbackInfo) {
        String string = GlStateManager._getString((int)7936);
        String string2 = GlStateManager._getString((int)7937);
        boolean bl = string2.toLowerCase(Locale.ROOT).contains("nvidia");
        boolean bl2 = !string.contains("intel") ? false : (string2.contains("2500") ? true : (string2.contains("4000") ? true : string2.contains("hd graphics (byt)") || string2.endsWith("hd graphics")));
        USE_GL_ARB_buffer_storage = !bl && !bl2;
    }

    
    
    private void recovered$init(long l, ShaderSource shaderSource, GpuDebugOptions gpuDebugOptions) {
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
        this.onDisableBufferStorage(l, shaderSource, gpuDebugOptions, null);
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

    
    protected GlShaderModule getOrCompileShader(Identifier identifier, ShaderType shaderType, ShaderDefines shaderDefines, ShaderSource shaderSource) {
        CancellableEvent event = new CancellableEvent(true);
        GlShaderModule glShaderModule = c0.p((Identifier)identifier, (ShaderType)shaderType, (ShaderDefines)shaderDefines);
        if (glShaderModule != null) {
            event.setReturnValue((Object)glShaderModule);
        }
        if (event.isCancelled()) {
            return (GlShaderModule)event.getReturnValue();
        }
        ShaderCompilationKey shaderCompilationKey2 = new ShaderCompilationKey(identifier, shaderType, shaderDefines);
        return this.shaderCache.computeIfAbsent(shaderCompilationKey2, shaderCompilationKey -> this.compileShader((ShaderCompilationKey)shaderCompilationKey, shaderSource));
    }

}
