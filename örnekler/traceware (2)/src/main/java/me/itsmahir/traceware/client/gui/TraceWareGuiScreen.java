package me.itsmahir.traceware.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.client.modules.impl.client.TraceWareGuiModule;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

import java.awt.*;

public class TraceWareGuiScreen extends GuiScreen {

    private static final ShaderProgramKey SMOKE_SHADER =
            new ShaderProgramKey(
                    Identifier.of(TraceWare.MOD_ID, "program/smoke/smoke"),
                    VertexFormats.POSITION,
                    Defines.EMPTY
            );
    private float shaderTime = 0f;
    private float currentScale;

    public TraceWareGuiScreen() {
        super();
        TraceWareGuiModule guiModule = TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class);
        this.currentScale = guiModule != null ? guiModule.scale.getValue().floatValue() : 1.0f;
    }

    public float getCurrentScale() {
        return this.currentScale;
    }

    public void resetSlide() {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.currentScale != 1.0f) {
            mouseX /= this.currentScale;
            mouseY /= this.currentScale;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.currentScale != 1.0f) {
            mouseX /= this.currentScale;
            mouseY /= this.currentScale;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.currentScale != 1.0f) {
            mouseX /= this.currentScale;
            mouseY /= this.currentScale;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.currentScale != 1.0f) {
            mouseX /= this.currentScale;
            mouseY /= this.currentScale;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.shaderTime += 0.05f;
        
        // Apply scale transformation
        if (this.currentScale != 1.0f) {
            context.getMatrices().push();
            context.getMatrices().scale(this.currentScale, this.currentScale, 1.0f);
            
            // Adjust mouse coordinates for scale
            int scaledMouseX = (int) (mouseX / this.currentScale);
            int scaledMouseY = (int) (mouseY / this.currentScale);
            
            super.render(context, scaledMouseX, scaledMouseY, delta);
            
            context.getMatrices().pop();
        } else {
            super.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (this.client.world == null) {
            super.renderBackground(context, mouseX, mouseY, delta);
        } else {
            // Render darkening with scale support
            if (this.currentScale != 1.0f) {
                // Pop the scale matrix temporarily to render full-screen darkening
                context.getMatrices().pop();
                this.renderDarkening(context);
                // Push scale matrix back
                context.getMatrices().push();
                context.getMatrices().scale(this.currentScale, this.currentScale, 1.0f);
            } else {
                this.renderDarkening(context);
            }
        }
    }

    public static Color getButtonColor(int index, int alpha) {
        return ColorUtils.getColor(Color.WHITE, alpha);
    }

    public static boolean isShaderEnabled() {
        return TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class).shader.getValue();
    }

    public void renderShaderQuad(float left, float top, float right, float bottom) {
        // Apply scale to coordinates before converting to NDC
        float scaledLeft = left * this.currentScale;
        float scaledTop = top * this.currentScale;
        float scaledRight = right * this.currentScale;
        float scaledBottom = bottom * this.currentScale;
        
        // Convert to NDC using actual window dimensions
        float ndcLeft = (scaledLeft / this.width) * 2.0f - 1.0f;
        float ndcRight = (scaledRight / this.width) * 2.0f - 1.0f;
        float ndcTop = -(scaledTop / this.height) * 2.0f + 1.0f;
        float ndcBottom = -(scaledBottom / this.height) * 2.0f + 1.0f;

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        ShaderProgram program = RenderSystem.setShader(SMOKE_SHADER);
        if (program != null) {
            setUniform(program, "u_Time", shaderTime);
            setUniform(program, "u_Speed", TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class).shaderSpeed.getValue().floatValue());
            setUniformResolution(program, this.width, this.height);
            Color clickGuiColor = TraceWare.MODULE_MANAGER.getModule(TraceWareGuiModule.class).color.getColor();
            float r = clickGuiColor.getRed() / 255f;
            float g = clickGuiColor.getGreen() / 255f;
            float b = clickGuiColor.getBlue() / 255f;
            setUniform(program, "u_Color1", r * 0.3f, g * 0.3f, b * 0.3f, 1.0f);
            setUniform(program, "u_Color2", r, g, b, 1.0f);

            BufferBuilder buffer = RenderSystem
                    .renderThreadTesselator()
                    .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);

            buffer.vertex(ndcLeft, ndcTop, 0.0f);
            buffer.vertex(ndcLeft, ndcBottom, 0.0f);
            buffer.vertex(ndcRight, ndcBottom, 0.0f);
            buffer.vertex(ndcRight, ndcTop, 0.0f);

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.clearShader();
    }

    private static void setUniformResolution(ShaderProgram program, int w, int h) {
        var uniform = program.getUniform("u_Resolution");
        if (uniform != null) uniform.set((float) w, (float) h);
    }

    private static void setUniform(ShaderProgram program, String name, float v) {
        var u = program.getUniform(name);
        if (u != null) u.set(v);
    }

    private static void setUniform(ShaderProgram program, String name, float x, float y, float z, float w) {
        var u = program.getUniform(name);
        if (u != null) u.set(x, y, z, w);
    }
}
