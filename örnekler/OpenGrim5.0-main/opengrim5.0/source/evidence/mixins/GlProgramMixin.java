 

















package grim.mixins;

import a.c0;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import grim.mixin.Mixin;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.renderer.ShaderManager;
import org.lwjgl.opengl.GL33C;
import recovery.perf.RecoveredRenderFix;

@Mixin(target = "com.mojang.blaze3d.opengl.GlProgram")
public abstract class GlProgramMixin {
    
    
    public void close() {
        CancellableEvent event = new CancellableEvent(false);
        c0.d((GlProgram)this);
        this.uniformsByName.values().forEach(Uniform::close);
        GlStateManager.glDeleteProgram((int)this.programId);
    }

    
    public static GlProgram link(GlShaderModule glShaderModule, GlShaderModule glShaderModule2, VertexFormat[] vertexFormatArray, String string) throws ShaderManager.CompilationException {
        int n = GlStateManager.glCreateProgram();
        if (n <= 0) {
            throw new ShaderManager.CompilationException("Could not create shader program (returned program ID " + n + ")");
        }
        int n2 = 0;
        String string2 = null;
        for (VertexFormat vertexFormat : vertexFormatArray) {
            if (vertexFormat == null) continue;
            for (VertexFormatElement vertexFormatElement : vertexFormat.getElements()) {
                String string3 = vertexFormatElement.name();
                if (!string3.equals(string2)) {
                    GlStateManager._glBindAttribLocation((int)n, (int)n2, (CharSequence)string3);
                }
                string2 = string3;
                ++n2;
            }
        }
        GlStateManager.glAttachShader((int)n, (int)glShaderModule.getShaderId());
        GlStateManager.glAttachShader((int)n, (int)glShaderModule2.getShaderId());
        GlStateManager.glLinkProgram((int)n);
        int n3 = GlStateManager.glGetProgrami((int)n, (int)35714);
        String string4 = GlStateManager.glGetProgramInfoLog((int)n, (int)32768);
        if (n3 == 0 || string4.contains("Failed for unknown reason")) {
            throw new ShaderManager.CompilationException("Error encountered when linking program containing VS " + String.valueOf(glShaderModule.getId()) + " and FS " + String.valueOf(glShaderModule2.getId()) + ". Log output: " + string4);
        }
        if (!string4.isEmpty()) {
            LOGGER.info("Info log when linking program containing VS {} and FS {}. Log output: {}", new Object[]{glShaderModule.getId(), glShaderModule2.getId(), string4});
        }
        GlProgram glProgram = new GlProgram(n, string);
        CancellableEvent event = new CancellableEvent(false, (Object)glProgram);
        c0.C((GlProgram)((GlProgram)event.getReturnValue()), (GlShaderModule)glShaderModule, (GlShaderModule)glShaderModule2);
        return event.isCancelled() ? (GlProgram)event.getReturnValue() : glProgram;
    }

    
    public void setupBindGroupLayouts(List<BindGroupLayout> list) {
        CancellableEvent event = new CancellableEvent(true);
        if (c0.h((GlProgram)this, list)) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            RecoveredRenderFix.repairUniforms((GlProgram)this);
            return;
        }
        BindGroupLayout.ensureCompatible(list);
        List list2 = BindGroupLayout.flattenUniforms(list);
        List list3 = BindGroupLayout.flattenSamplers(list);
        int n = 0;
        int n2 = 0;
        for (Object object : list2) {
            String string = object.name();
            Uniform.Utb utb = switch ($SwitchMap$com$mojang$blaze3d$shaders$UniformType[object.type().ordinal()]) {
                default -> throw new MatchException(null, null);
                case 1 -> {
                    int local10_17 = GL33C.glGetUniformBlockIndex((int)this.programId, (CharSequence)string);
                    if (local10_17 == -1) {
                        yield null;
                    }
                    int local11_18 = n++;
                    GL33C.glUniformBlockBinding((int)this.programId, (int)local10_17, (int)local11_18);
                    yield new Uniform.Ubo(local11_18);
                }
                case 2 -> {
                    int local10_17 = GlStateManager._glGetUniformLocation((int)this.programId, (CharSequence)string);
                    if (local10_17 == -1) {
                        LOGGER.warn("{} shader program does not use utb {} defined in the pipeline. This might be a bug.", (Object)this.debugLabel, (Object)string);
                        yield null;
                    }
                    int local11_18 = n2++;
                    yield new Uniform.Utb(local10_17, local11_18, Objects.requireNonNull(object.gpuFormat()));
                }
            };
            if (utb == null) continue;
            this.uniformsByName.put(string, (Uniform)utb);
        }
        for (Object object : list3) {
            int n3 = GlStateManager._glGetUniformLocation((int)this.programId, (CharSequence)object);
            if (n3 == -1) {
                LOGGER.warn("{} shader program does not use sampler {} defined in the pipeline. This might be a bug.", (Object)this.debugLabel, object);
                continue;
            }
            int n4 = n2++;
            this.uniformsByName.put((String)object, (Uniform)new Uniform.Sampler(n3, n4));
        }
        int n5 = GlStateManager.glGetProgrami((int)this.programId, (int)35382);
        for (int i = 0; i < n5; ++i) {
            String string = GL33C.glGetActiveUniformBlockName((int)this.programId, (int)i);
            if (this.uniformsByName.containsKey(string)) continue;
            if (!list3.contains(string) && BUILT_IN_UNIFORMS.contains(string)) {
                int n6 = n++;
                GL33C.glUniformBlockBinding((int)this.programId, (int)i, (int)n6);
                this.uniformsByName.put(string, (Uniform)new Uniform.Ubo(n6));
                continue;
            }
            LOGGER.warn("Found unknown and unsupported uniform {} in {}", (Object)string, (Object)this.debugLabel);
        }
        RecoveredRenderFix.repairUniforms((GlProgram)this);
    }

}
