 









package grim.modules.visuals;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class JumpCircle extends Module {
    
    private final SliderSetting radius = new SliderSetting("Radius", 1.5, 0.5, 5.0, 0.1);
    private final SliderSetting ringThickness = new SliderSetting("Ring Thickness", 0.12, 0.01, 0.5, 0.01);
    private final SliderSetting domeHeight = new SliderSetting("Dome Height", 0.35, 0.05, 2.0, 0.05);
    private final GroupSetting bloom = new GroupSetting("Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.bloom, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.bloom, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.bloom, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.bloom, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting bloomBloomSize = new SliderSetting(this.bloom, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.bloom, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.bloom, "Bloom Color", new Color(151, 71, 255, 255));
    private final SliderSetting fade = new SliderSetting("Fade", 700.0, 100.0, 2000.0, 25.0);
    private final GroupSetting filters = new GroupSetting("Filters");
    private final BoolSetting showForSelf = new BoolSetting(this.filters, "Show For Self", true);
    private final ModeSetting filterMode = new ModeSetting(this.filters, "Filter Mode", "Simple", "Simple", "Complex");
    private final BoolSetting onlyForTarget = new BoolSetting(this.filters, "Only For Target", false);
    private final BoolSetting filterRange = new BoolSetting(this.filters, "Filter Range", false);
    private final SliderSetting range = new SliderSetting(this.filters, "Range", 128.0, 1.0, 512.0, 1.0);
    private final MultiSelectSetting showForEntities = new MultiSelectSetting(this.filters, "Show For Entities", "minecraft:player");
    private final MultiKeybindSetting conditions = new MultiKeybindSetting(this.filters, "Conditions", "Not Bot", "Not Friend", "Not Invisible", "Not Naked");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.filters, "Show For", "Players");
    private final BoolSetting onlyForSelf = new BoolSetting(this.filters, "Only For Self", false);
    private final GroupSetting glassStyle = new GroupSetting("Glass Style");
    private final SliderSetting splay = new SliderSetting(this.glassStyle, "Splay", 40.0, 0.0, 100.0, 1.0);
    private final SliderSetting curve = new SliderSetting(this.glassStyle, "Curve", 50.0, 0.0, 100.0, 1.0);
    private final SliderSetting depth = new SliderSetting(this.glassStyle, "Depth", 35.0, 0.0, 100.0, 1.0);
    private final SliderSetting frost = new SliderSetting(this.glassStyle, "Frost", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting dispersion = new SliderSetting(this.glassStyle, "Dispersion", 40.0, 0.0, 100.0, 1.0);
    private final SliderSetting refraction = new SliderSetting(this.glassStyle, "Refraction", 60.0, 0.0, 100.0, 1.0);
    private final ColorSetting circleColor = new ColorSetting("Circle Color", new Color(151, 71, 255, 255));
    private final SliderSetting expand = new SliderSetting("Expand", 600.0, 100.0, 1500.0, 25.0);

    private final List<Ring> rings = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCircle() {
        super("Jump Circle", "Renders a circle when the player jumps", Category.VISUALS);
        registerSettings(radius, ringThickness, domeHeight, bloom, bloomMode, bloomSize, bloomIntensity,
                bloomDownsample, bloomBloomSize, bloomAmount, bloomColor, fade, filters, showForSelf, filterMode,
                onlyForTarget, filterRange, range, showForEntities, conditions, showFor, onlyForSelf, glassStyle,
                splay, curve, depth, frost, dispersion, refraction, circleColor, expand);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        rings.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        rings.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            rings.clear();
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        boolean onGround = player.isOnGround();
        if (wasOnGround && !onGround && showForSelf.get()) {
            rings.add(new Ring(player.getPos(), System.currentTimeMillis()));
        }
        wasOnGround = onGround;
        long now = System.currentTimeMillis();
        rings.removeIf(ring -> now - ring.start > (long) fade.get());
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Ring ring : rings) {
            long age = now - ring.start;
            float progress = Math.min(1.0f, age / (float) Math.max(1.0, fade.get()));
            float currentRadius = (float) (radius.get() + progress * (expand.get() / 200.0));
            float alpha = 1.0f - progress;
            Color drawColor = ColorUtil.multiplyAlpha(circleColor.get(), alpha);
            context.drawCircle(ring.position.add(0.0, domeHeight.get(), 0.0), currentRadius, drawColor,
                    ringThickness.getFloat() * 20.0f);
        }
    }

    private record Ring(Vec3d position, long start) {
    }
}
