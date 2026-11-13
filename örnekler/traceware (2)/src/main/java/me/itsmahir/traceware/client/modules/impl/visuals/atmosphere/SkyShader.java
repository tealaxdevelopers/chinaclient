package me.itsmahir.traceware.client.modules.impl.visuals.atmosphere;

import com.mojang.blaze3d.systems.RenderSystem;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.mixins.accessors.render.WorldRendererAccessor;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;

import java.awt.*;

public class SkyShader {

    private static final ShaderProgramKey NEBULA_SHADER =
            new ShaderProgramKey(
                    Identifier.of(TraceWare.MOD_ID, "program/sky/sky_shader"),
                    VertexFormats.POSITION,
                    Defines.EMPTY
            );

    private static final ShaderProgramKey SMOKE_SHADER =
            new ShaderProgramKey(
                    Identifier.of(TraceWare.MOD_ID, "program/smoke/smoke"),
                    VertexFormats.POSITION,
                    Defines.EMPTY
            );

    private static float time = 0f;

    public static void renderFullSky(
            FrameGraphBuilder frameGraphBuilder,
            Camera camera,
            float tickDelta,
            Fog fog
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow().getFramebufferWidth() <= 0 || mc.getWindow().getFramebufferHeight() <= 0) return;
        WorldRenderer worldRenderer = mc.worldRenderer;
        WorldRendererAccessor accessor = (WorldRendererAccessor) worldRenderer;

        RenderPass pass = frameGraphBuilder.createPass("zen_sky_shader");

        accessor.getFramebufferSet().mainFramebuffer =
                pass.transfer(accessor.getFramebufferSet().mainFramebuffer);

        AtmosphereModule atmosphere = TraceWare.MODULE_MANAGER.getModule(AtmosphereModule.class);

        pass.setRenderer(() -> {
            RenderSystem.setShaderFog(fog);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();

            String customMode = atmosphere.customSkyMode.getValue();

            if (customMode.equals("Smoke")) {
                renderSmoke(mc, atmosphere);
            } else {
                renderNebula(mc, atmosphere);
            }

            restoreState();
            time += mc.getRenderTickCounter().getTickDelta(false) * 0.05f;
        });
    }

    private static void renderNebula(MinecraftClient mc, AtmosphereModule atmosphere) {
        ShaderProgram program = RenderSystem.setShader(NEBULA_SHADER);
        if (program == null) return;

        setUniform(program, "u_Time", time * atmosphere.speed.getValue().floatValue());
        setUniform(program, "u_Intensity", atmosphere.intensity.getValue().floatValue());

        setUniformSafeResolution(program,
                mc.getWindow().getFramebufferWidth(),
                mc.getWindow().getFramebufferHeight());

        Color tint = atmosphere.skyTint.getColor();
        setUniform(program, "u_Tint",
                tint.getRed() / 255f,
                tint.getGreen() / 255f,
                tint.getBlue() / 255f
        );

        drawFullScreenQuad();
    }

    private static void renderSmoke(MinecraftClient mc, AtmosphereModule atmosphere) {
        ShaderProgram program = RenderSystem.setShader(SMOKE_SHADER);
        if (program == null) return;

        setUniform(program, "u_Time", time * atmosphere.speed.getValue().floatValue());
        setUniform(program, "u_Speed", 1.0f);

        setUniformSafeResolution(program,
                mc.getWindow().getFramebufferWidth(),
                mc.getWindow().getFramebufferHeight());

        Color tint = atmosphere.skyTint.getColor();
        float r = tint.getRed() / 255f;
        float g = tint.getGreen() / 255f;
        float b = tint.getBlue() / 255f;
        setUniform(program, "u_Color1", r * 0.1f, g * 0.1f, b * 0.1f, 1.0f);
        setUniform(program, "u_Color2", r * 0.8f, g * 0.8f, b * 0.8f, 1.0f);

        drawFullScreenQuad();
    }

    private static void drawFullScreenQuad() {
        BufferBuilder buffer = RenderSystem
                .renderThreadTesselator()
                .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);

        buffer.vertex(-1.0f, -1.0f, 0.0f);
        buffer.vertex( 1.0f, -1.0f, 0.0f);
        buffer.vertex( 1.0f,  1.0f, 0.0f);
        buffer.vertex(-1.0f,  1.0f, 0.0f);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void setUniformSafeResolution(ShaderProgram program, int width, int height) {
        if (program == null) return;

        var uniform = program.getUniform("u_Resolution");

        if (uniform == null) return;

        try {
            uniform.set((float) width, (float) height);
        } catch (Exception ignored) {
        }
    }

    private static void restoreState() {
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.clearShader();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    private static void setUniform(ShaderProgram program, String name, float v) {
        var u = program.getUniform(name);
        if (u != null) u.set(v);
    }

    private static void setUniform(ShaderProgram program, String name, int v) {
        var u = program.getUniform(name);
        if (u != null) u.set(v);
    }

    private static void setUniform(ShaderProgram program, String name, float x, float y, float z) {
        var u = program.getUniform(name);
        if (u != null) u.set(x, y, z);
    }

    private static void setUniform(ShaderProgram program, String name, float x, float y, float z, float w) {
        var u = program.getUniform(name);
        if (u != null) u.set(x, y, z, w);
    }
}