package me.itsmahir.traceware.client.modules.impl.visuals.particles;

import lombok.Getter;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.entity.AttackEntityEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerPopEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

@RegisterModule(name = "Particles", description = "Custom particle effects for totem pops and entity hits.", category = Module.Category.VISUALS)
public class ParticlesModule extends Module {

    @Getter
    private final ParticleManager particleManager = new ParticleManager();

    public CategorySetting totemCategory = new CategorySetting("Totem", "Settings for totem pop particle effects.");
    public BooleanSetting totemEnable = new BooleanSetting("TotemEnable", "Enable", "Enables totem particle customization.", new CategorySetting.Visibility(totemCategory), true);
    public ModeSetting totemMode = new ModeSetting("TotemMode", "Mode", "Particle mode for totem pops.", new BooleanSetting.Visibility(totemEnable, true), "Vanilla", new String[]{"Vanilla", "Custom"});
    public ColorSetting totemColorA = new ColorSetting("TotemColorA", "Color A", "Primary particle color.", new BooleanSetting.Visibility(totemEnable, true), new ColorSetting.Color(new Color(255, 255, 255, 255), false, false));
    public ColorSetting totemColorB = new ColorSetting("TotemColorB", "Color B", "Secondary particle color.", new BooleanSetting.Visibility(totemEnable, true), new ColorSetting.Color(new Color(255, 255, 255, 255), false, false));
    public BooleanSetting totemGlow = new BooleanSetting("TotemGlow", "Glow", "Adds a glow effect to totem particles.", new ModeSetting.Visibility(totemMode, "Custom"), true);
    public BooleanSetting totemPhysics = new BooleanSetting("TotemPhysics", "Physics", "Enables gravity and bouncing for totem particles.", new ModeSetting.Visibility(totemMode, "Custom"), true);
    public NumberSetting totemCount = new NumberSetting("TotemCount", "Count", "Amount of particles per totem pop.", new BooleanSetting.Visibility(totemEnable, true), 15, 1, 50);
    public NumberSetting totemVelocityX = new NumberSetting("TotemVelocityX", "X", "X velocity multiplier.", new BooleanSetting.Visibility(totemEnable, true), 1.0, -5.0, 5.0);
    public NumberSetting totemVelocityY = new NumberSetting("TotemVelocityY", "Y", "Y velocity multiplier.", new BooleanSetting.Visibility(totemEnable, true), 1.0, -5.0, 5.0);
    public NumberSetting totemVelocityZ = new NumberSetting("TotemVelocityZ", "Z", "Z velocity multiplier.", new BooleanSetting.Visibility(totemEnable, true), 1.0, -5.0, 5.0);

    public CategorySetting hitCategory = new CategorySetting("Hit", "Settings for hit particle effects.");
    public BooleanSetting hitEnable = new BooleanSetting("HitEnable", "Enable", "Enables hit particles.", new CategorySetting.Visibility(hitCategory), true);
    public ColorSetting hitColorA = new ColorSetting("HitColorA", "Color A", "Primary particle color.", new BooleanSetting.Visibility(hitEnable, true), new ColorSetting.Color(new Color(255, 255, 255, 255), false, false));
    public ColorSetting hitColorB = new ColorSetting("HitColorB", "Color B", "Secondary particle color.", new BooleanSetting.Visibility(hitEnable, true), new ColorSetting.Color(new Color(255, 255, 255, 255), false, false));
    public BooleanSetting hitGlow = new BooleanSetting("HitGlow", "Glow", "Adds a glow effect to hit particles.", new BooleanSetting.Visibility(hitEnable, true), true);
    public BooleanSetting hitPhysics = new BooleanSetting("HitPhysics", "Physics", "Enables gravity and bouncing for hit particles.", new BooleanSetting.Visibility(hitEnable, true), false);
    public NumberSetting hitCount = new NumberSetting("HitCount", "Count", "Amount of particles per hit.", new BooleanSetting.Visibility(hitEnable, true), 15, 1, 50);

    @SubscribeEvent
    public void onPlayerPop(PlayerPopEvent event) {
        if (!totemEnable.getValue()) return;
        if (!totemMode.getValue().equals("Custom")) return;

        Vec3d pos = event.getPlayer().getBoundingBox().getCenter();
        Vec3d velocity = new Vec3d(totemVelocityX.getValue().doubleValue(), totemVelocityY.getValue().doubleValue(), totemVelocityZ.getValue().doubleValue());
        spawnTotemParticles(pos, velocity);
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (!hitEnable.getValue()) return;

        Vec3d pos = event.getTarget().getBoundingBox().getCenter();
        spawnHitParticles(pos);
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.world == null || mc.player == null) {
            particleManager.clear();
            return;
        }
        particleManager.tick();
    }

    @SubscribeEvent
    public void onRenderWorldPost(RenderWorldEvent.Post event) {
        if (particleManager.isEmpty()) return;
        particleManager.render(event.getMatrices(), event.getTickDelta());
    }

    private void spawnTotemParticles(Vec3d pos, Vec3d velocityMultiplier) {
        int color = totemColorA.getColor().getRGB();
        int shadowColor = totemColorB.getColor().getRGB();
        boolean glow = totemGlow.getValue();
        boolean physics = totemPhysics.getValue();
        int count = totemCount.getValue().intValue();

        for (int i = 0; i < count; i++) {
            Vec3d motion = ParticleManager.randomMotion(0.5 * (0.75 + Math.random() * 0.25));
            motion = new Vec3d(motion.x * velocityMultiplier.x, motion.y * velocityMultiplier.y, motion.z * velocityMultiplier.z);
            if (physics) {
                particleManager.addBouncy(pos, motion, 1.5, color, shadowColor, glow);
            } else {
                particleManager.addFriction(pos, motion, 0.9, 1.5, color, shadowColor, glow);
            }
        }
    }

    private void spawnHitParticles(Vec3d pos) {
        int color = hitColorA.getColor().getRGB();
        int shadowColor = hitColorB.getColor().getRGB();
        boolean glow = hitGlow.getValue();
        boolean physics = hitPhysics.getValue();
        int count = hitCount.getValue().intValue();

        for (int i = 0; i < count; i++) {
            Vec3d motion = ParticleManager.randomMotion(0.5 * (0.75 + Math.random() * 0.25));
            if (physics) {
                particleManager.addBouncy(pos, motion, 1.0, color, shadowColor, glow);
            } else {
                particleManager.addFriction(pos, motion, 0.9, 1.0, color, shadowColor, glow);
            }
        }
    }
}