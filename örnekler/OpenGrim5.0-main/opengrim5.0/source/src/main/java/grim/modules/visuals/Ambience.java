 









package grim.modules.visuals;

import grim.game.MinecraftClient;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;

import java.awt.Color;
import java.util.Calendar;

public final class Ambience extends Module {
    
    private final GroupSetting fog = new GroupSetting("Fog");
    private final ModeSetting mode = new ModeSetting(this.fog, "Mode", "Override", "Clear", "Override", "Blur");
    private final ColorSetting color = new ColorSetting(this.fog, "Color", new Color(151, 71, 255, 255));
    private final RangeSetting range = new RangeSetting(this.fog, "Range", 0.0, 256.0, 1.0);
    private final SliderSetting blurStrength = new SliderSetting(this.fog, "Blur Strength", 1.0, 0.1, 10.0, 0.05);
    private final SliderSetting blurOffset = new SliderSetting(this.fog, "Blur Offset", 5.0, 1.0, 12.0, 0.5);
    private final BoolSetting noSkyBlur = new BoolSetting(this.fog, "No Sky Blur", false);
    private final BoolSetting syncWithSky = new BoolSetting(this.fog, "Sync With Sky", true);
    private final GroupSetting time = new GroupSetting("Time");
    private final ModeSetting timeMode = new ModeSetting(this.time, "Mode", "Presets", "Presets", "Custom");
    private final ModeSetting preset = new ModeSetting(this.time, "Preset", "Dawn", "Dawn", "Morning", "Day", "Evening", "Sunset", "Night", "Real Time");
    private final SliderSetting value = new SliderSetting(this.time, "Value", 0.0, 0.0, 24000.0, 100.0);
    private final GroupSetting weather = new GroupSetting("Weather");
    private final ModeSetting type = new ModeSetting(this.weather, "Type", "Clear", "Clear", "Rain", "Thunder", "Snow");
    private final GroupSetting particles = new GroupSetting("Particles");
    private final ModeSetting particlesType = new ModeSetting(this.particles, "Type", "Triangles", "Triangles", "Cubes");
    private final ColorSetting particlesColor = new ColorSetting(this.particles, "Color", new Color(151, 71, 255, 255));
    private final GroupSetting bloom = new GroupSetting(this.particles, "Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.particles, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.particles, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.particles, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.particles, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting particlesBloomSize = new SliderSetting(this.particles, "Bloom Size", 4.0, 1.0, 8.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.particles, "Bloom Amount", 40.0, 1.0, 100.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.particles, "Bloom Color", new Color(151, 71, 255, 255));

    private long previousTime = -1;
    private String previousWeather;

    public Ambience() {
        super("Ambience", "Changes the world's time, weather and fog", Category.VISUALS);
        registerSettings(fog, mode, color, range, blurStrength, blurOffset, noSkyBlur, syncWithSky, time, timeMode,
                preset, value, weather, type, particles, particlesType, particlesColor, bloom, bloomMode,
                bloomSize, bloomIntensity, bloomDownsample, particlesBloomSize, bloomAmount, bloomColor);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        World world = MinecraftClient.getInstance().getWorld();
        if (world != null) {
            previousTime = world.getTime();
            previousWeather = world.getWeather();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        World world = MinecraftClient.getInstance().getWorld();
        if (world != null) {
            if (previousTime >= 0) {
                world.setTime(previousTime);
            }
            if (previousWeather != null) {
                world.setWeather(previousWeather);
            }
        }
        if (MinecraftClient.getInstance().getWorld() != null) {
            
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return;
        }
        world.setTime(resolveTime());
        world.setWeather(type.get());
    }

    private long resolveTime() {
        if (timeMode.is("Custom")) {
            return (long) value.get();
        }
        return switch (preset.get()) {
            case "Dawn" -> 23000L;
            case "Morning" -> 0L;
            case "Day" -> 6000L;
            case "Evening" -> 12000L;
            case "Sunset" -> 13000L;
            case "Night" -> 18000L;
            case "Real Time" -> {
                Calendar calendar = Calendar.getInstance();
                int hour = calendar.get(Calendar.HOUR_OF_DAY);
                int minute = calendar.get(Calendar.MINUTE);
                yield (hour * 1000L + minute * 1000L / 60L) % 24000L;
            }
            default -> 0L;
        };
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        if (mode.is("Clear")) {
            context.clearFog();
            return;
        }
        Color fogColor = syncWithSky.get()
                ? ColorUtil.withAlpha(color.get(), 180)
                : color.get();
        float start = range.getLowFloat();
        float end = range.getHighFloat();
        if (mode.is("Blur")) {
            end = Math.max(start + 1.0f, end - blurOffset.getFloat());
        }
        context.setFog(fogColor, start, end);
    }

    public boolean isFogActive() {
        return isEnabled() && !mode.is("Clear");
    }
}
