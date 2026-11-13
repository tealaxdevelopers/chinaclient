package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.utils.animations.Animation;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.movement.SurgeModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer2D;
import me.itsmahir.traceware.api.utils.minecraft.MovementUtils;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

@RegisterModule(name = "Crosshair", description = "Renders a custom crosshair.", category = Module.Category.VISUALS)
public class CrosshairModule extends Module {

    public NumberSetting width = new NumberSetting("Width", "The width of the crosshair.", 1.5f, 0.0f, 5.0f);
    public NumberSetting height = new NumberSetting("Height", "The height of the crosshair.", 4.0f, 0.0f, 10.0f);
    public NumberSetting gap = new NumberSetting("Gap", "The gap of the crosshair.", 2.0f, 0.0f, 10.0f);
    public BooleanSetting dynamic = new BooleanSetting("Dynamic", "Makes the crosshair dynamic.", false);
    public BooleanSetting outline = new BooleanSetting("Outline", "Whether or not to render an outline for the crosshair.", true);
    public ColorSetting color = new ColorSetting("Color", "The color used for the rendering.", ColorUtils.getDefaultColor());
    public BooleanSetting tickShiftBar = new BooleanSetting("TickShift", "Renders a bar below the crosshair indicating the TickShift charge.", false);

    private final Animation tickShiftAnim = new Animation(200, Easing.Method.EASE_OUT_QUART);

    @SubscribeEvent
    public void onRenderOverlay(RenderOverlayEvent event) {
        if(getNull()) return;

        MatrixStack matrices = event.getMatrices();

        float x = mc.getWindow().getScaledWidth()/2f;
        float y = mc.getWindow().getScaledHeight()/2f;

        float w = width.getValue().floatValue()/2f;
        float h = height.getValue().floatValue();
        float g = gap.getValue().floatValue() + (moving() ? 2 : 0);

        Renderer2D.renderQuad(matrices, x - w, y - h - g, x + w, y - g, color.getColor()); // N
        Renderer2D.renderQuad(matrices, x + g, y - w, x + h + g, y + w, color.getColor()); // E
        Renderer2D.renderQuad(matrices, x - w, y + g, x + w, y + h + g, color.getColor()); // S
        Renderer2D.renderQuad(matrices, x - h - g, y - w, x - g, y + w, color.getColor()); // W

        if (outline.getValue()) {
            Renderer2D.renderOutline(matrices, x - w, y - h - g, x + w, y - g, Color.BLACK); // N
            Renderer2D.renderOutline(matrices, x + g, y - w, x + h + g, y + w, Color.BLACK); // E
            Renderer2D.renderOutline(matrices, x - w, y + g, x + w, y + h + g, Color.BLACK); // S
            Renderer2D.renderOutline(matrices, x - h - g, y - w, x - g, y + w, Color.BLACK); // W
        }

        if (tickShiftBar.getValue()) {
            renderTickShiftBar(matrices, x, y, h, g);
        }
    }

    private void renderTickShiftBar(MatrixStack matrices, float x, float y, float h, float g) {
        SurgeModule tickShift = TraceWare.MODULE_MANAGER.getModule(SurgeModule.class);
        if (tickShift == null || !tickShift.isToggled()) return;

        int maxTicks = tickShift.getMaxTicksValue();
        int currentTicks = tickShift.getTicks();
        float target = maxTicks > 0 ? (float) currentTicks / (float) maxTicks : 0.0f;

        float progress = tickShiftAnim.get(Math.max(0.0f, Math.min(1.0f, target)));

        float barWidth = 16.0f;
        float barHeight = Math.max(1.0f, width.getValue().floatValue());
        float barX = x - barWidth / 2.0f;
        float barY = y + h + g + 3.0f;

        Renderer2D.renderQuad(matrices, barX, barY, barX + barWidth, barY + barHeight, new Color(0, 0, 0, 140));

        if (progress > 0.0f) {
            Renderer2D.renderQuad(matrices, barX, barY, barX + barWidth * progress, barY + barHeight, color.getColor());
        }

        if (outline.getValue()) {
            Renderer2D.renderOutline(matrices, barX, barY, barX + barWidth, barY + barHeight, Color.BLACK);
        }
    }

    private boolean moving() {
        return (mc.player.isSneaking() || MovementUtils.isMoving() || !mc.player.isOnGround()) && dynamic.getValue();
    }
}