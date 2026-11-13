 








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
import java.util.Random;

public final class Particles extends Module {
    
    private final SliderSetting scale = new SliderSetting("Scale", 3.0, 1.0, 10.0, 0.01);
    private final SliderSetting amount = new SliderSetting("Amount", 200.0, 20.0, 800.0, 10.0);
    private final ColorSetting color = new ColorSetting("Color", new Color(151, 71, 255, 255));
    private final MultiKeybindSetting addOn = new MultiKeybindSetting("Add on", "Idle");
    private final ModeSetting particles = new ModeSetting("Particles", "Stars", "Stars", "Snowflakes", "Ghost", "Hearts", "Diamonds", "Thunders", "Moons", "Clouds");
    private final GroupSetting bloom = new GroupSetting("Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.bloom, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.bloom, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.bloom, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.bloom, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting bloomBloomSize = new SliderSetting(this.bloom, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.bloom, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.bloom, "Bloom Color", new Color(151, 71, 255, 255));
    private final ModeSetting physics = new ModeSetting("Physics", "Fly", "Fly", "Drop");

    private final List<Particle> spawnedParticles = new ArrayList<>();
    private final Random random = new Random();

    public Particles() {
        super("Particles", "Renders ambient particles around the player", Category.VISUALS);
        registerSettings(scale, amount, color, addOn, particles, bloom, bloomMode, bloomSize, bloomIntensity,
                bloomDownsample, bloomBloomSize, bloomAmount, bloomColor, physics);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        spawnedParticles.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        spawnedParticles.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            spawnedParticles.clear();
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        int spawn = Math.min(12, Math.max(1, (int) (amount.get() / 50.0)));
        for (int i = 0; i < spawn; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = 0.5 + random.nextDouble() * 1.5;
            Vec3d position = player.getPos().add(Math.cos(angle) * radius, random.nextDouble() * 2.0, Math.sin(angle) * radius);
            Vec3d velocity = physics.is("Drop")
                    ? new Vec3d(0.0, -0.03 - random.nextDouble() * 0.02, 0.0)
                    : new Vec3d((random.nextDouble() - 0.5) * 0.02, 0.01 + random.nextDouble() * 0.02,
                    (random.nextDouble() - 0.5) * 0.02);
            spawnedParticles.add(new Particle(position, velocity, System.currentTimeMillis()));
        }
        long now = System.currentTimeMillis();
        spawnedParticles.removeIf(p -> now - p.start > 5000);
        int excess = spawnedParticles.size() - Math.min(600, amount.getInt());
        if (excess > 0) {
            spawnedParticles.subList(0, excess).clear();
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        float size = scale.getFloat() * 0.02f;
        for (Particle particle : spawnedParticles) {
            double age = (now - particle.start) / 1000.0;
            Vec3d position = particle.position.add(particle.velocity.multiply(age * 20.0));
            float alpha = Math.max(0.0f, 1.0f - (float) age / 5.0f);
            context.drawSphere(position, size, ColorUtil.multiplyAlpha(color.get(), alpha));
        }
    }

    private record Particle(Vec3d position, Vec3d velocity, long start) {
    }
}
