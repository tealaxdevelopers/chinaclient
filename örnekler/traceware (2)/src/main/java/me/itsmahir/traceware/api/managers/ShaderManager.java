package me.itsmahir.traceware.api.managers;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
  
import me.itsmahir.traceware.api.mixins.accessors.render.*;
import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.client.gl.*;
import net.minecraft.client.render.*;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Getter
public class ShaderManager implements IMinecraft {

    private final OutlineVertexConsumerProvider vertexConsumerProvider = new OutlineVertexConsumerProvider(VertexConsumerProvider.immediate(new BufferAllocator(256)));
    private final Framebuffer framebuffer;

    private final RenderPhase.Target target;
    private final Function<RenderPhase.TextureBase, RenderLayer> layerCreator;

    public ShaderManager() {
        framebuffer = new SimpleFramebuffer(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight(), true);
        framebuffer.setClearColor(0.0f, 0.0f, 0.0f, 0.0f);

        target = new RenderPhase.Target("shader_target", () -> framebuffer.beginWrite(false), () -> mc.getFramebuffer().beginWrite(false));
        layerCreator = memoizeTexture(texture -> RenderLayer.of("zen_overlay", VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS, 1536, RenderLayer.MultiPhaseParameters.builder().program(RenderPhase.OUTLINE_PROGRAM).texture(texture).depthTest(RenderPhase.ALWAYS_DEPTH_TEST).target(target).build(RenderLayer.OutlineMode.IS_OUTLINE)));
    }

    public void prepare() {
        framebuffer.setClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        framebuffer.clear();

        mc.getFramebuffer().beginWrite(false);
    }

    private static final long startTime = System.currentTimeMillis();

    private int fillMode;
    private float gradientR, gradientG, gradientB, gradientA;
    private float gradientFactor;

    public void setFillSettings(int fillMode, float gradientR, float gradientG, float gradientB, float gradientA, float gradientFactor) {
        this.fillMode = fillMode;
        this.gradientR = gradientR;
        this.gradientG = gradientG;
        this.gradientB = gradientB;
        this.gradientA = gradientA;
        this.gradientFactor = gradientFactor;
    }

    private void applyFillUniforms(ShaderProgram program) {
        setUniform(program, "u_FillMode", fillMode);
        Uniform gColor = program.getUniform("u_GradientColor");
        if (gColor != null) gColor.set(gradientR, gradientG, gradientB, gradientA);
        setUniform(program, "u_GradientFactor", gradientFactor);
    }

    public void render(int renderMode, float fillOpacity, Color outlineColor, float outlineWidth, Color friendColor) {
        PostEffectProcessor shader = mc.getShaderLoader().loadPostEffect(Identifier.of(TraceWare.MOD_ID, "outline"), DefaultFramebufferSet.MAIN_ONLY);
        ShaderProgram program = ((PostEffectProcessorAccessor) shader).getPasses().getFirst().getProgram();

        program.addSamplerTexture("DiffuseSampler", framebuffer.getColorAttachment());
        program.getUniform("RenderMode").set(renderMode);
        program.getUniform("FillOpacity").set(fillOpacity);
        program.getUniform("OutlineColor").set(outlineColor.getRed() / 255.0f, outlineColor.getGreen() / 255.0f, outlineColor.getBlue() / 255.0f, outlineColor.getAlpha() / 255.0f);

        if (friendColor != null) {
            program.getUniform("FriendColor").set(friendColor.getRed() / 255.0f, friendColor.getGreen() / 255.0f, friendColor.getBlue() / 255.0f, friendColor.getAlpha() / 255.0f);
        } else {
            program.getUniform("FriendColor").set(-1.0f, -1.0f, -1.0f, -1.0f);
        }

        program.getUniform("OutlineWidth").set(outlineWidth);
        setUniform(program, "u_ShaderTime", (float) (System.currentTimeMillis() - startTime));
        setUniform(program, "u_Resolution", new float[]{mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight()});
        applyFillUniforms(program);

        shader.render(framebuffer, ((GameRendererAccessor) mc.gameRenderer).getPool());
        mc.getFramebuffer().beginWrite(false);

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);

        framebuffer.drawInternal(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());

        RenderSystem.disableBlend();
    }

    public void render(String shaderName, int renderMode, float fillOpacity, int glowInside, int glowQuality, float glowMultiplier, float width, float outlineAlpha, float shaderTime) {
        PostEffectProcessor shader = mc.getShaderLoader().loadPostEffect(Identifier.of(TraceWare.MOD_ID, shaderName), DefaultFramebufferSet.MAIN_ONLY);
        ShaderProgram program = ((PostEffectProcessorAccessor) shader).getPasses().getFirst().getProgram();

        program.addSamplerTexture("DiffuseSampler", framebuffer.getColorAttachment());

        setUniform(program, "RenderMode", renderMode);
        setUniform(program, "FillOpacity", fillOpacity);
        setUniform(program, "u_GlowInside", glowInside);
        setUniform(program, "u_GlowQuality", glowQuality);
        setUniform(program, "u_GlowMultiplier", glowMultiplier);
        setUniform(program, "u_Width", width);
        setUniform(program, "u_OutlineAlpha", outlineAlpha);
        setUniform(program, "u_FillAlpha", fillOpacity);
        setUniform(program, "u_ShaderTime", shaderTime);
        setUniform(program, "u_Resolution", new float[]{mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight()});
        applyFillUniforms(program);

        shader.render(framebuffer, ((GameRendererAccessor) mc.gameRenderer).getPool());
        mc.getFramebuffer().beginWrite(false);

        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);

        framebuffer.drawInternal(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());

        RenderSystem.disableBlend();
    }

    private void setUniform(ShaderProgram program, String name, int value) {
        Uniform uniform = program.getUniform(name);
        if (uniform != null) uniform.set(value);
    }

    private void setUniform(ShaderProgram program, String name, float value) {
        Uniform uniform = program.getUniform(name);
        if (uniform != null) uniform.set(value);
    }

    private void setUniform(ShaderProgram program, String name, float[] value) {
        Uniform uniform = program.getUniform(name);
        if (uniform != null) uniform.set(value);
    }

    public void resize(int width, int height) {
        if (framebuffer != null) framebuffer.resize(width, height);
    }

    public VertexConsumerProvider create(VertexConsumerProvider parent, Color color) {
        return layer -> {
            VertexConsumer parentBuffer = parent.getBuffer(layer);

            if (!(layer instanceof RenderLayer.MultiPhase) || ((RenderLayerMultiPhaseParametersAccessor) (Object) ((RenderLayerMultiPhaseAccessor) layer).invokeGetPhases()).getOutlineMode() == RenderLayer.OutlineMode.NONE) {
                return parentBuffer;
            }

            vertexConsumerProvider.setColor(color.getRed(), color.getGreen(), color.getBlue(), 255);

            VertexConsumer outlineBuffer = vertexConsumerProvider.getBuffer(layerCreator.apply(((RenderLayerMultiPhaseParametersAccessor) (Object) ((RenderLayerMultiPhaseAccessor) layer).invokeGetPhases()).getTexture()));
            return outlineBuffer != null ? VertexConsumers.union(outlineBuffer, parentBuffer) : parentBuffer;
        };
    }

    private Function<RenderPhase.TextureBase, RenderLayer> memoizeTexture(Function<RenderPhase.TextureBase, RenderLayer> function) {
        return new Function<>() {
            private final Map<Identifier, RenderLayer> cache = new HashMap<>();

            public RenderLayer apply(RenderPhase.TextureBase texture) {
                return this.cache.computeIfAbsent(((RenderPhaseTextureBaseAccessor) texture).invokeGetId().get(), id -> function.apply(texture));
            }
        };
    }
}