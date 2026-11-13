package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerPopEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.StaticPlayerEntity;

import java.awt.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RegisterModule(name = "PopChams", description = "Renders chams when an entity pops a totem.", category = Module.Category.VISUALS)
public class PopChamsModule extends Module {

    public NumberSetting fadeStart = new NumberSetting("FadeStart", "Delay in ms before the fade begins.", 0, 0, 5000);
    public NumberSetting duration = new NumberSetting("Duration", "Total time in ms the pop cham is visible.", 1500, 0, 5000);
    public NumberSetting animationDuration = new NumberSetting("AnimationDuration", "Duration of the scale animation in ms.", 1500, 0, 5000);
    public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the pop chams.", "Both", new String[]{"Fill", "Outline", "Both"});
    public ModeSetting animation = new ModeSetting("Animation", "The animation type for the pop chams.", "None", new String[]{"Bounce", "Shrink", "None"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "The color used for the fill rendering.", new ModeSetting.Visibility(mode, "Fill", "Both"), ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "The color used for the outline rendering.", new ModeSetting.Visibility(mode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());

    private final List<PopCham> popChams = new CopyOnWriteArrayList<>();

    @SubscribeEvent
    public void onPlayerPop(PlayerPopEvent event) {
        if(event.getPlayer() == mc.player) return;
        popChams.add(new PopCham(new StaticPlayerEntity(event.getPlayer()), System.currentTimeMillis()));
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (getNull()) return;

        long now = System.currentTimeMillis();
        for (PopCham popCham : popChams) {
            long elapsed = now - popCham.startTime;
            String animMode = animation.getValue();

            int totalDuration = duration.getValue().intValue();
            int animDuration = animationDuration.getValue().intValue();
            int fadeDelay = fadeStart.getValue().intValue();

            if (elapsed > totalDuration) {
                popChams.remove(popCham);
                continue;
            }

            float scale = 1.0f;
            if (animMode.equals("Bounce")) {
                if (animDuration > 0) {
                    float t = Math.min(1f, elapsed / (float) animDuration);
                    float eased = Easing.ease(t, Easing.Method.EASE_OUT_CUBIC);
                    float amplitude = 0.4f * (1.0f - eased);
                    scale = 1.0f + amplitude * (float) Math.sin(eased * Math.PI * 5.0f);
                }
            } else if (animMode.equals("Shrink")) {
                if (animDuration > 0) {
                    float t = Math.min(1f, elapsed / (float) animDuration);
                    scale = 1.0f - t;
                }
            }

            float alpha = 1.0f;
            if (elapsed >= fadeDelay) {
                int fadeDuration = totalDuration - fadeDelay;
                if (fadeDuration > 0) {
                    float t = Math.min(1f, (elapsed - fadeDelay) / (float) fadeDuration);
                    alpha = 1.0f - t;
                } else {
                    alpha = 0.0f;
                }
            }

            if (!Renderer3D.isFrustumVisible(popCham.model.getBoundingBox())) {
                continue;
            }

            Color fill = ColorUtils.getColor(fillColor.getColor(), (int) (fillColor.getColor().getAlpha() * alpha));
            Color out = ColorUtils.getColor(outlineColor.getColor(), (int) (outlineColor.getColor().getAlpha() * alpha));

            popCham.model.render(event, scale,
                    mode.getValue().equals("Fill") || mode.getValue().equals("Both"), fill,
                    mode.getValue().equals("Outline") || mode.getValue().equals("Both"), out);
        }
    }

    private static class PopCham {
        final StaticPlayerEntity model;
        final long startTime;

        PopCham(StaticPlayerEntity model, long startTime) {
            this.model = model;
            this.startTime = startTime;
        }
    }
}