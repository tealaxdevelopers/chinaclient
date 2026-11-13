 









package grim.modules.visuals;

import grim.game.Entity;
import grim.game.LivingEntity;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.VisualFilter;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class PopChams extends Module {
    
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting timeToDisappear = new SliderSetting("Time To Disappear", 3.0, 1.0, 10.0, 1.0);
    private final SliderSetting flySpeed = new SliderSetting("Fly Speed", 0.4, -2.0, 2.0, 0.01);
    private final GroupSetting glass = new GroupSetting("Glass");
    private final SliderSetting splay = new SliderSetting(this.glass, "Splay", 30.0, 0.0, 100.0, 1.0);
    private final SliderSetting lightAngle = new SliderSetting(this.glass, "Light Angle", -45.0, -180.0, 180.0, 1.0);
    private final ColorSetting tintColor = new ColorSetting(this.glass, "Tint Color", new Color(0, 0, 0, 0));
    private final ColorSetting bevelColor = new ColorSetting(this.glass, "Bevel Color", new Color(255, 255, 255, 204));
    private final SliderSetting lightIntensity = new SliderSetting(this.glass, "Light Intensity", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting curve = new SliderSetting(this.glass, "Curve", 50.0, 0.0, 100.0, 1.0);
    private final SliderSetting depth = new SliderSetting(this.glass, "Depth", 20.0, 1.0, 100.0, 1.0);
    private final SliderSetting frost = new SliderSetting(this.glass, "Frost", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting dispersion = new SliderSetting(this.glass, "Dispersion", 0.0, 0.0, 100.0, 1.0);
    private final SliderSetting refraction = new SliderSetting(this.glass, "Refraction", 50.0, 0.0, 100.0, 1.0);
    private final GroupSetting water = new GroupSetting("Water");
    private final SliderSetting flowScale = new SliderSetting(this.water, "Flow Scale", 3.0, 1.0, 10.0, 0.5);
    private final SliderSetting waterRefraction = new SliderSetting(this.water, "Refraction", 30.0, 0.0, 100.0, 1.0);
    private final SliderSetting specular = new SliderSetting(this.water, "Specular", 0.6, 0.0, 2.0, 0.1);
    private final SliderSetting waveFreq = new SliderSetting(this.water, "Wave Freq", 0.24, 0.05, 1.0, 0.01);
    private final ColorSetting waterColor = new ColorSetting(this.water, "Color", new Color(25, 76, 178, 255));
    private final SliderSetting flowSpeed = new SliderSetting(this.water, "Flow Speed", 1.0, 0.1, 5.0, 0.1);
    private final SliderSetting choppiness = new SliderSetting(this.water, "Choppiness", 3.0, 1.0, 8.0, 0.5);
    private final SliderSetting waveHeight = new SliderSetting(this.water, "Wave Height", 0.5, 0.1, 1.5, 0.05);
    private final GroupSetting chrome = new GroupSetting("Chrome");
    private final SliderSetting speed = new SliderSetting(this.chrome, "Speed", 1.0, 0.1, 5.0, 0.1);
    private final SliderSetting rimIntensity = new SliderSetting(this.chrome, "Rim Intensity", 2.0, 0.0, 3.0, 0.1);
    private final ColorSetting tint = new ColorSetting(this.chrome, "Tint", new Color(216, 216, 230, 255));
    private final SliderSetting rimSharpness = new SliderSetting(this.chrome, "Rim Sharpness", 3.0, 1.0, 10.0, 0.5);
    private final GroupSetting liquidMetal = new GroupSetting("Liquid Metal");
    private final GroupSetting warp = new GroupSetting(this.liquidMetal, "Warp");
    private final SliderSetting redShift = new SliderSetting(this.liquidMetal, "Red Shift", 0.0, -3.0, 3.0, 0.05);
    private final SliderSetting contour = new SliderSetting(this.liquidMetal, "Contour", 0.0, 0.0, 2.0, 0.05);
    private final ColorSetting colorOne = new ColorSetting(this.liquidMetal, "Color One", new Color(179, 179, 179, 255));
    private final SliderSetting softness = new SliderSetting(this.liquidMetal, "Softness", 1.0, 0.1, 4.0, 0.05);
    private final SliderSetting liquidMetalSpeed = new SliderSetting(this.liquidMetal, "Speed", 0.0, 0.0, 5.0, 0.1);
    private final SliderSetting freqX2 = new SliderSetting(this.liquidMetal, "Freq X2", 5.8, 0.1, 20.0, 0.1);
    private final ColorSetting colorTwo = new ColorSetting(this.liquidMetal, "Color Two", new Color(32, 32, 32, 255));
    private final SliderSetting intensityX = new SliderSetting(this.liquidMetal, "Intensity X", 0.6, -5.0, 5.0, 0.05);
    private final ColorSetting colorThree = new ColorSetting(this.liquidMetal, "Color Three", new Color(37, 37, 37, 255));
    private final ColorSetting colorFour = new ColorSetting(this.liquidMetal, "Color Four", new Color(49, 49, 49, 255));
    private final GroupSetting noise = new GroupSetting(this.liquidMetal, "Noise");
    private final SliderSetting intensityY = new SliderSetting(this.liquidMetal, "Intensity Y", 1.0, -5.0, 5.0, 0.05);
    private final SliderSetting freqY = new SliderSetting(this.liquidMetal, "Freq Y", 7.9, 0.1, 20.0, 0.1);
    private final SliderSetting freqY2 = new SliderSetting(this.liquidMetal, "Freq Y2", 4.5, 0.1, 20.0, 0.1);
    private final SliderSetting scale = new SliderSetting(this.liquidMetal, "Scale", 1.0, 0.5, 20.0, 0.1);
    private final GroupSetting colors = new GroupSetting(this.liquidMetal, "Colors");
    private final SliderSetting brightness = new SliderSetting(this.liquidMetal, "Brightness", 1.0, 0.1, 10.0, 0.1);
    private final ModeSetting preset = new ModeSetting(this.liquidMetal, "Preset", "Default", "Default", "Neon", "Chrome", "Ocean", "Toxic", "Fire");
    private final SliderSetting blueShift = new SliderSetting(this.liquidMetal, "Blue Shift", 0.0, -3.0, 3.0, 0.05);
    private final SliderSetting freqX = new SliderSetting(this.liquidMetal, "Freq X", 1.7, 0.1, 20.0, 0.1);
    private final GroupSetting mirror = new GroupSetting("Mirror");
    private final BoolSetting flip = new BoolSetting(this.mirror, "Flip", true);
    private final ColorSetting mirrorTint = new ColorSetting(this.mirror, "Tint", new Color(255, 255, 255, 255));
    private final SliderSetting blur = new SliderSetting(this.mirror, "Blur", 30.0, 0.0, 100.0, 1.0);
    private final SliderSetting opacity = new SliderSetting(this.mirror, "Opacity", 0.19, 0.0, 1.0, 0.01);
    private final ModeSetting mode = new ModeSetting("Mode", "Glass", "Glass", "Water", "Chrome", "Mirror", "Liquid Metal");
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

    private final List<Ghost> ghosts = new ArrayList<>();

    public PopChams() {
        super("Pop Chams", "Renders a ghost when a player dies", Category.VISUALS);
        registerSettings(color, timeToDisappear, flySpeed, glass, splay, lightAngle, tintColor, bevelColor,
                lightIntensity, curve, depth, frost, dispersion, refraction, water, flowScale, waterRefraction,
                specular, waveFreq, waterColor, flowSpeed, choppiness, waveHeight, chrome, speed, rimIntensity,
                tint, rimSharpness, liquidMetal, warp, redShift, contour, colorOne, softness, liquidMetalSpeed,
                freqX2, colorTwo, intensityX, colorThree, colorFour, noise, intensityY, freqY, freqY2, scale,
                colors, brightness, preset, blueShift, freqX, mirror, flip, mirrorTint, blur, opacity, mode,
                filters, showForSelf, filterMode, onlyForTarget, filterRange, range, showForEntities, conditions,
                showFor, onlyForSelf);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        ghosts.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        ghosts.clear();
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (!isEnabled() || !(entity instanceof PlayerEntity player)) {
            return;
        }
        if (!VisualFilter.test(player, showForSelf.get(), onlyForTarget.get(), filterRange.get(),
                range.get(), onlyForSelf.get())) {
            return;
        }
        ghosts.add(new Ghost(player.getPos(), player.getBox(), System.currentTimeMillis()));
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            ghosts.clear();
            return;
        }
        long now = System.currentTimeMillis();
        ghosts.removeIf(ghost -> now - ghost.start > (long) (timeToDisappear.get() * 1000.0));
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Ghost ghost : ghosts) {
            double age = (now - ghost.start) / 1000.0;
            float progress = (float) Math.min(1.0, age / Math.max(0.01, timeToDisappear.get()));
            Box box = ghost.box.offset(0.0, flySpeed.get() * age, 0.0);
            Color drawColor = ColorUtil.multiplyAlpha(color.get(), 1.0f - progress);
            context.drawBox(box, drawColor, drawColor, true, true);
        }
    }

    private record Ghost(grim.render.Vec3d position, Box box, long start) {
    }
}
