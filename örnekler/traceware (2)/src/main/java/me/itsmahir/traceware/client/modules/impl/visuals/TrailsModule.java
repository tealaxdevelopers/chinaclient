package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.*;
import java.util.List;

@RegisterModule(name = "Trails", description = "Draws fading trails behind projectiles.", category = Module.Category.VISUALS)
public class TrailsModule extends Module {

    public BooleanSetting pearls = new BooleanSetting("Pearls", "Renders trails behind ender pearls.", true);
    public BooleanSetting arrows = new BooleanSetting("Arrows", "Renders trails behind arrows.", true);
    public BooleanSetting xp = new BooleanSetting("XP", "Renders trails behind XP bottles.", true);
    public ColorSetting color = new ColorSetting("Color", "The color of the trail.", ColorUtils.getDefaultOutlineColor());
    public NumberSetting length = new NumberSetting("Length", "The maximum length of the trail in ticks.", 20, 3, 100);

    private final Map<Entity, List<Vec3d>> trailMap = new IdentityHashMap<>();

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.world == null) return;

        trailMap.keySet().removeIf(e -> !e.isAlive());

        for (Entity entity : mc.world.getEntities()) {
            if (!shouldTrack(entity)) continue;
            trailMap.computeIfAbsent(entity, k -> new ArrayList<>()).add(entity.getPos());
            List<Vec3d> trail = trailMap.get(entity);
            while (trail.size() > length.getValue().intValue()) {
                trail.removeFirst();
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;

        Matrix4f matrix = event.getMatrices().peek().getPositionMatrix();
        Vec3d camera = mc.gameRenderer.getCamera().getPos();
        Color baseColor = color.getColor();

        for (List<Vec3d> trail : trailMap.values()) {
            int size = trail.size();
            if (size < 2) continue;

            for (int i = 0; i < size - 1; i++) {
                float progress = (float) i / (size - 1);
                int alpha = (int) (progress * baseColor.getAlpha());
                Color segmentColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), alpha);

                Vec3d current = trail.get(i);
                Vec3d next = trail.get(i + 1);

                Renderer3D.DEBUG_LINES.add(new Renderer3D.VertexCollection(
                        new Renderer3D.Vertex(matrix, (float) (current.x - camera.x), (float) (current.y - camera.y), (float) (current.z - camera.z), segmentColor.getRGB()),
                        new Renderer3D.Vertex(matrix, (float) (next.x - camera.x), (float) (next.y - camera.y), (float) (next.z - camera.z), segmentColor.getRGB())));
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        trailMap.clear();
    }

    private boolean shouldTrack(Entity entity) {
        if (entity instanceof EnderPearlEntity) return pearls.getValue();
        if (entity instanceof ArrowEntity) return arrows.getValue();
        if (entity instanceof ExperienceBottleEntity) return xp.getValue();
        return false;
    }
}