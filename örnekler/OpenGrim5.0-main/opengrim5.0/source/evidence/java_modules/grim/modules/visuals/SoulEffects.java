 









package grim.modules.visuals;

import grim.game.Entity;
import grim.game.LivingEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SoulEffects extends Module {
    
    private final GroupSetting bloom = new GroupSetting("Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.bloom, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.bloom, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.bloom, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.bloom, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting bloomBloomSize = new SliderSetting(this.bloom, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.bloom, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.bloom, "Bloom Color", new Color(151, 71, 255, 255));
    private final SliderSetting size = new SliderSetting("Size", 0.08, 0.02, 0.5, 0.01);
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", true);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot", "Not Friend", "Not Invisible", "Not Naked");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players", "Animals", "Mobs");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final SliderSetting dispersion = new SliderSetting("Dispersion", 1.0, 0.0, 1.0, 0.01);
    private final BoolSetting ignoreWalls = new BoolSetting("Ignore Walls", false);
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting particleCount = new SliderSetting("Particle Count", 1500.0, 100.0, 3000.0, 1.0);
    private final SliderSetting duration = new SliderSetting("Duration", 2.5, 0.5, 5.0, 0.1);

    private final List<Soul> souls = new ArrayList<>();
    private final Random random = new Random();

    public SoulEffects() {
        super("Soul Effects", "Spawns soul particles when entities die", Category.VISUALS);
        registerSettings(bloom, bloomMode, bloomSize, bloomIntensity, bloomDownsample, bloomBloomSize, bloomAmount,
                bloomColor, size, filters, showForSelf, filterMode, onlyForTarget, filterRange, range,
                showForEntities, conditions, showFor, onlyForSelf, dispersion, ignoreWalls, color, particleCount,
                duration);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        souls.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        souls.clear();
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (!isEnabled() || entity == null) {
            return;
        }
        if (!VisualFilter.test(entity, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                range.get(), onlyForSelf.get())) {
            return;
        }
        souls.add(new Soul(entity.getPos(), System.currentTimeMillis()));
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        souls.removeIf(soul -> now - soul.start > (long) (duration.get() * 1000.0));
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        int count = Math.min(180, particleCount.getInt());
        float scale = size.getFloat();
        for (Soul soul : souls) {
            float progress = (now - soul.start) / (float) Math.max(1.0, duration.get() * 1000.0);
            float alpha = Math.max(0.0f, 1.0f - progress);
            Color drawColor = ColorUtil.multiplyAlpha(color.get(), alpha);
            for (int i = 0; i < count; i++) {
                double angle = (i * 2.399963229728653) + soul.start * 0.0001;
                double radius = dispersion.get() * (0.2 + (i % 17) / 17.0);
                Vec3d position = soul.position.add(Math.cos(angle) * radius,
                        0.3 + (i % 11) / 11.0 + progress * 0.6, Math.sin(angle) * radius);
                context.drawSphere(position, scale, drawColor);
            }
        }
    }

    private record Soul(Vec3d position, long start) {
    }
}
