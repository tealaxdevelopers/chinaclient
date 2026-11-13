 









package grim.modules.visuals;

import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TrapESP extends Module {
    
    private final SliderSetting range = new SliderSetting("Range", 100.0, 1.0, 128.0, 1.0);
    private final MultiKeybindSetting scanFor = new MultiKeybindSetting("Scan For", "Paintings", "Signs", "Banners", "Armor Stands", "Minecarts", "Falling Blocks");
    private final SliderSetting minimalCount = new SliderSetting("Minimal Count", 6.0, 1.0, 100.0, 1.0);
    private final SliderSetting clusterRadius = new SliderSetting("Cluster Radius", 16.0, 8.0, 32.0, 1.0);

    private final List<Box> clusters = new ArrayList<>();
    private final Timer scanTimer = new Timer();

    public TrapESP() {
        super("Trap ESP", "Highlights clusters of trap entities", Category.VISUALS);
        registerSettings(range, scanFor, minimalCount, clusterRadius);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        clusters.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        clusters.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(500)) {
            return;
        }
        scanTimer.reset();
        clusters.clear();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null) {
            return;
        }
        List<Entity> candidates = new ArrayList<>();
        for (Entity entity : MinecraftClient.getInstance().getWorld().getEntities()) {
            if (entity == self || !matches(entity)) {
                continue;
            }
            if (entity.getPos().distanceTo(self.getPos()) <= range.get()) {
                candidates.add(entity);
            }
        }
        double radius = clusterRadius.get();
        boolean[] used = new boolean[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            if (used[i]) {
                continue;
            }
            Entity center = candidates.get(i);
            List<Entity> cluster = new ArrayList<>();
            for (int j = i; j < candidates.size(); j++) {
                if (!used[j] && candidates.get(j).getPos().distanceTo(center.getPos()) <= radius) {
                    used[j] = true;
                    cluster.add(candidates.get(j));
                }
            }
            if (cluster.size() >= minimalCount.getInt()) {
                clusters.add(bounds(cluster));
            }
        }
    }

    private Box bounds(List<Entity> entities) {
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Entity entity : entities) {
            Box box = entity.getBox();
            minX = Math.min(minX, box.minX);
            minY = Math.min(minY, box.minY);
            minZ = Math.min(minZ, box.minZ);
            maxX = Math.max(maxX, box.maxX);
            maxY = Math.max(maxY, box.maxY);
            maxZ = Math.max(maxZ, box.maxZ);
        }
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private boolean matches(Entity entity) {
        String name = entity.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return (scanFor.isEnabled("Paintings") && name.contains("painting"))
                || (scanFor.isEnabled("Signs") && name.contains("sign"))
                || (scanFor.isEnabled("Banners") && name.contains("banner"))
                || (scanFor.isEnabled("Armor Stands") && name.contains("armorstand"))
                || (scanFor.isEnabled("Minecarts") && name.contains("minecart"))
                || (scanFor.isEnabled("Falling Blocks") && name.contains("falling"));
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Box box : clusters) {
            context.drawBox(box.expand(0.1), new Color(255, 64, 64, 255), new Color(255, 64, 64, 70), true, true);
        }
    }

    public int getClusterCount() {
        return clusters.size();
    }
}
