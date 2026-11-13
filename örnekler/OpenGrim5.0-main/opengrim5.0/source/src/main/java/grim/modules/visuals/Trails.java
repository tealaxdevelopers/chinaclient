 










package grim.modules.visuals;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.ColorUtil;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Trails extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Ribbon", "Ribbon", "Particles");
    private final MultiKeybindSetting showFor = new MultiKeybindSetting(this.mode, "Show For", "Self");
    private final ColorSetting color = new ColorSetting(this.mode, "Color", new Color(151, 71, 255, 255));
    private final BoolSetting sampleModel = new BoolSetting(this.mode, "Sample Model", false);
    private final SliderSetting step = new SliderSetting(this.mode, "Step", 1.0, 1.0, 3.0, 0.05);
    private final SliderSetting length = new SliderSetting(this.mode, "Length", 3.0, 2.0, 5.0, 0.01);
    private final GroupSetting bloom = new GroupSetting(this.mode, "Bloom");
    private final ModeSetting bloomMode = new ModeSetting(this.mode, "Bloom Mode", "Texture", "Texture", "Shader");
    private final SliderSetting bloomSize = new SliderSetting(this.mode, "Bloom Size", 0.5, 0.05, 1.0, 0.01);
    private final SliderSetting bloomIntensity = new SliderSetting(this.mode, "Bloom Intensity", 1.2, 0.1, 6.0, 0.1);
    private final SliderSetting bloomDownsample = new SliderSetting(this.mode, "Bloom Downsample", 1.0, 1.0, 4.0, 1.0);
    private final SliderSetting modeBloomSize = new SliderSetting(this.mode, "Bloom Size", 3.0, 1.0, 4.0, 0.01);
    private final SliderSetting bloomAmount = new SliderSetting(this.mode, "Bloom Amount", 5.0, 1.0, 5.0, 1.0);
    private final ColorSetting bloomColor = new ColorSetting(this.mode, "Bloom Color", new Color(151, 71, 255, 255));
    private final BoolSetting ignoreWalls = new BoolSetting(this.mode, "Ignore Walls", false);
    private final SliderSetting fade = new SliderSetting(this.mode, "Fade", 1.0, 0.0, 4.0, 0.05);
    private final SliderSetting duration = new SliderSetting(this.mode, "Duration", 2.0, 0.5, 2.5, 0.1);
    private final SliderSetting density = new SliderSetting(this.mode, "Density", 500.0, 100.0, 1000.0, 1.0);
    private final SliderSetting size = new SliderSetting(this.mode, "Size", 0.08, 0.02, 0.5, 0.01);
    private final SliderSetting dispersion = new SliderSetting(this.mode, "Dispersion", 0.15, 0.0, 0.15, 0.01);

    private final Map<UUID, Deque<Sample>> trails = new HashMap<>();

    public Trails() {
        super("Trails", "Leaves a trail behind players", Category.VISUALS);
        registerSettings(mode, showFor, color, sampleModel, step, length, bloom, bloomMode, bloomSize,
                bloomIntensity, bloomDownsample, modeBloomSize, bloomAmount, bloomColor, ignoreWalls, fade,
                duration, density, size, dispersion);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        trails.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        trails.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            trails.clear();
            return;
        }
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long lifetime = (long) (length.get() * 1000.0);
        for (Entity entity : MinecraftClient.getInstance().getWorld().getEntities()) {
            if (!(entity instanceof PlayerEntity player) || !shouldRender(player, self)) {
                continue;
            }
            Deque<Sample> samples = trails.computeIfAbsent(player.getUuid(), key -> new ArrayDeque<>());
            Sample last = samples.peekLast();
            if (last == null || last.position.distanceTo(player.getPos()) >= step.get() * 0.1) {
                samples.addLast(new Sample(player.getPos(), now));
            }
            while (!samples.isEmpty() && now - samples.peekFirst().time > lifetime) {
                samples.removeFirst();
            }
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        long lifetime = (long) (length.get() * 1000.0);
        Color drawColor = color.get();
        for (Deque<Sample> samples : trails.values()) {
            Sample previous = null;
            for (Sample sample : samples) {
                if (previous != null) {
                    float life = 1.0f - (now - sample.time) / (float) Math.max(1L, lifetime);
                    Color faded = ColorUtil.multiplyAlpha(drawColor, Math.max(0.0f, life));
                    if (mode.is("Particles")) {
                        int count = Math.min(6, (int) Math.max(1, density.get() / 200.0));
                        for (int i = 0; i < count; i++) {
                            context.drawSphere(sample.position, size.getFloat(), faded);
                        }
                    } else {
                        context.drawLine(previous.position, sample.position, faded, Math.max(1.0f, 2.0f * (float) (length.get() - 2.0)));
                    }
                }
                previous = sample;
            }
        }
    }

    private boolean shouldRender(PlayerEntity player, PlayerEntity self) {
        if (player == self) {
            return showFor.isEnabled("Self");
        }
        if (FriendManager.isFriend(player)) {
            return showFor.isEnabled("Friends");
        }
        return showFor.isEnabled("Others");
    }

    private record Sample(Vec3d position, long time) {
    }
}
