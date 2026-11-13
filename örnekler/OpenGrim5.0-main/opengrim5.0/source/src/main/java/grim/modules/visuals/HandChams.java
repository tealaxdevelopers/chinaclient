 










package grim.modules.visuals;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.*;

import java.awt.Color;

public final class HandChams extends Module {
    
    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Zero", "Zero", "One", "Two", "Three");
    private final ColorSetting bloomColor = new ColorSetting("Bloom Color", new Color(151, 71, 255, 255));
    private final SliderSetting saturation = new SliderSetting("Saturation", 0.7, 0.0, 5.0, 0.1);
    private final SliderSetting glowRadius = new SliderSetting("Glow Radius", 4.3, 1.0, 16.0, 0.1);
    private final MultiKeybindSetting postEffects = new MultiKeybindSetting("Post Effects", "Flame", "Bloom");
    private final GroupSetting flame = new GroupSetting("Flame");
    private final SliderSetting bloomIntensity = new SliderSetting(this.flame, "Bloom Intensity", 0.5, 0.5, 4.0, 0.1);
    private final SliderSetting fadeRate = new SliderSetting(this.flame, "Fade Rate", 80.0, 0.0, 80.0, 1.0);
    private final SliderSetting heatHaze = new SliderSetting(this.flame, "Heat Haze", 100.0, 0.0, 100.0, 1.0);
    private final SliderSetting riseSpeed = new SliderSetting(this.flame, "Rise Speed", 0.9, 0.5, 1.0, 0.1);
    private final SliderSetting wobble = new SliderSetting(this.flame, "Wobble", 5.0, 0.0, 5.0, 0.1);
    private final ColorSetting color = new ColorSetting(this.flame, "Color", new Color(151, 71, 255, 255));
    private final SliderSetting bloomSize = new SliderSetting(this.flame, "Bloom Size", 1.0, 0.05, 1.0, 0.05);
    private final SliderSetting fillAlphaMultiplier = new SliderSetting("Fill Alpha Multiplier", 0.3, 0.0, 1.0, 0.01);
    private final ColorSetting color2 = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final SliderSetting brightness = new SliderSetting("Brightness", 2.0, 0.0, 50.0, 0.1);
    private final ColorSetting secondColor = new ColorSetting("Second Color", new Color(151, 71, 255, 255));
    private final ModeSetting effect = new ModeSetting("Effect", "Outline", "Outline", "Glass", "Water", "Chrome", "Mirror", "Liquid Metal", "None");
    private final SliderSetting glowAlphaMultiplier = new SliderSetting("Glow Alpha Multiplier", 1.0, 0.0, 4.0, 0.1);
    private final SliderSetting animationSpeed = new SliderSetting("Animation Speed", 1.5, 0.0, 3.0, 0.1);
    private final SliderSetting glowQuality = new SliderSetting("Glow Quality", 2.0, 1.0, 4.0, 1.0);
    private final BoolSetting itemColor = new BoolSetting("Item Color", false);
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
    private final SliderSetting liquidMetalBrightness = new SliderSetting(this.liquidMetal, "Brightness", 1.0, 0.1, 10.0, 0.1);
    private final ModeSetting preset = new ModeSetting(this.liquidMetal, "Preset", "Default", "Default", "Neon", "Chrome", "Ocean", "Toxic", "Fire");
    private final SliderSetting blueShift = new SliderSetting(this.liquidMetal, "Blue Shift", 0.0, -3.0, 3.0, 0.05);
    private final SliderSetting freqX = new SliderSetting(this.liquidMetal, "Freq X", 1.7, 0.1, 20.0, 0.1);
    private final GroupSetting mirror = new GroupSetting("Mirror");
    private final BoolSetting flip = new BoolSetting(this.mirror, "Flip", true);
    private final ColorSetting mirrorTint = new ColorSetting(this.mirror, "Tint", new Color(255, 255, 255, 255));
    private final SliderSetting blur = new SliderSetting(this.mirror, "Blur", 30.0, 0.0, 100.0, 1.0);
    private final SliderSetting opacity = new SliderSetting(this.mirror, "Opacity", 0.19, 0.0, 1.0, 0.01);
    private final SliderSetting bloomSize2 = new SliderSetting("Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity2 = new SliderSetting("Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting("Bloom Downsample", 1.0, 1.0, 4.0, 1.0);

    public HandChams() {
        super("Hand Chams", "Renders the held item with a custom shader effect", Category.VISUALS);
        registerSettings(colorMode, bloomColor, saturation, glowRadius, postEffects, flame, bloomIntensity,
                fadeRate, heatHaze, riseSpeed, wobble, color, bloomSize, fillAlphaMultiplier, color2, brightness,
                secondColor, effect, glowAlphaMultiplier, animationSpeed, glowQuality, itemColor, glass, splay,
                lightAngle, tintColor, bevelColor, lightIntensity, curve, depth, frost, dispersion, refraction,
                water, flowScale, waterRefraction, specular, waveFreq, waterColor, flowSpeed, choppiness,
                waveHeight, chrome, speed, rimIntensity, tint, rimSharpness, liquidMetal, warp, redShift,
                contour, colorOne, softness, liquidMetalSpeed, freqX2, colorTwo, intensityX, colorThree,
                colorFour, noise, intensityY, freqY, freqY2, scale, colors, liquidMetalBrightness, preset,
                blueShift, freqX, mirror, flip, mirrorTint, blur, opacity, bloomSize2, bloomIntensity2,
                bloomDownsample);
    }

    public boolean shouldRenderHand() {
        return isEnabled() && !effect.is("None");
    }

    public boolean shouldColorItem() {
        return itemColor.get();
    }

    public Color getHandColor() {
        return switch (colorMode.get()) {
            case "One" -> secondColor.get();
            case "Two" -> color2.get();
            case "Three" -> color.get();
            default -> color.get();
        };
    }

    public String getEffect() {
        return effect.get();
    }
}
