 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.TargetManager;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;

import java.awt.Color;

public final class TargetESP extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Soul",
            "Circle", "Soul", "Ghosts", "Crystals", "Jello", "Capture Mark",
            "Capture Rounded", "Capture Triangle", "Dashed Triangle", "Wave");
    private final SliderSetting blur = new SliderSetting(this.mode, "Blur", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting waveAmount = new SliderSetting(this.mode, "Wave Amount", 35.0, 0.0, 100.0, 1.0);
    private final SliderSetting waveRefraction = new SliderSetting(this.mode, "Wave Refraction", 40.0, 0.0, 100.0, 1.0);
    private final SliderSetting waveFrost = new SliderSetting(this.mode, "Wave Frost", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting refraction = new SliderSetting(this.mode, "Refraction", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting dispersion = new SliderSetting(this.mode, "Dispersion", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting hazeSize = new SliderSetting(this.mode, "Haze Size", 2.0, 1.0, 6.0, 0.1);
    private final SliderSetting speed = new SliderSetting(this.mode, "Speed", 10.0, 1.0, 20.0, 1.0);
    private final BoolSetting look = new BoolSetting(this.mode, "Look", true);
    private final BoolSetting ignoreWalls = new BoolSetting(this.mode, "Ignore Walls", false);
    private final GroupSetting bloom = new GroupSetting(this.mode, "Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.mode, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.mode, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.mode, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.mode, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting modeBloomSize = new SliderSetting(this.mode, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.mode, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.mode, "Bloom Color", new Color(151, 71, 255, 255));
    private final GroupSetting hurtAnimation = new GroupSetting(this.mode, "Hurt Animation");
    private final ColorSetting hurtColor = new ColorSetting(this.mode, "Hurt Color", new Color(255, 64, 64, 255));
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));

    public TargetESP() {
        super("Target ESP", "Highlights the current combat target", Category.VISUALS);
        registerSettings(mode, blur, waveAmount, waveRefraction, waveFrost, refraction, dispersion, hazeSize,
                speed, look, ignoreWalls, bloom, bloomMode, bloomSize, bloomIntensity, bloomDownsample,
                modeBloomSize, bloomAmount, bloomColor, hurtAnimation, hurtColor, color);
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        Entity target = TargetManager.current();
        if (!isEnabled() || target == null) {
            return;
        }
        if (!ignoreWalls.get() && !isVisible(context, target)) {
            return;
        }
        Color drawColor = target instanceof grim.game.LivingEntity living && living.getHealth() < living.getMaxHealth()
                ? hurtColor.get()
                : color.get();
        Box box = target.getBox(tickDelta);
        Vec3d center = box.center();
        float radius = (float) Math.max(box.sizeX(), box.sizeZ()) * 0.9f;

        switch (mode.get()) {
            case "Circle" -> context.drawCircle(target.getPos(), radius, drawColor, 2.0f);
            case "Ghosts" -> {
                for (int i = 0; i < 3; i++) {
                    double offset = (System.currentTimeMillis() % 1000L) / 1000.0 * 0.6 + i * 0.25;
                    Box ghost = box.offset(0.0, offset, 0.0);
                    context.drawBox(ghost, drawColor, Color.WHITE, true, false);
                }
            }
            case "Crystals" -> {
                context.drawLine(target.getPos(), center.add(0.0, 0.8, 0.0), drawColor, 1.5f);
                context.drawCircle(center.add(0.0, 0.8, 0.0), radius * 0.5f, drawColor, 1.5f);
            }
            case "Capture Mark", "Capture Rounded", "Capture Triangle", "Dashed Triangle" ->
                    context.drawBox(box.expand(0.08), drawColor, drawColor, true, false);
            case "Wave" -> {
                double phase = (System.currentTimeMillis() % 1000L) / 1000.0;
                context.drawCircle(target.getPos(), (float) (radius * (1.0 + phase)), drawColor, 2.0f);
                context.drawCircle(target.getPos(), (float) (radius * (1.0 + phase) * 0.75), drawColor, 1.0f);
            }
            default -> context.drawCircle(target.getPos(), radius, drawColor, 2.0f);
        }
    }

    private boolean isVisible(RenderContext context, Entity target) {
        Vec3d eye = context.cameraPos();
        return context.world().getBlockState((int) Math.floor(target.getPos().x),
                (int) Math.floor(target.getPos().y + target.getBox().sizeY() * 0.5),
                (int) Math.floor(target.getPos().z)).isAir();
    }
}
