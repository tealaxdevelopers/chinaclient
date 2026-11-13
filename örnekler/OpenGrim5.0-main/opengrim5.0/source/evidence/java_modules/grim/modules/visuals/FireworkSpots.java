 








package grim.modules.visuals;

import grim.game.Entity;
import grim.game.Identifier;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.SliderSetting;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class FireworkSpots extends Module {
    
    private final SliderSetting timeBeforeDisappear = new SliderSetting("Time Before Disappear", 8.0, 1.0, 15.0, 1.0);
    private final SliderSetting quantityLimit = new SliderSetting("Quantity Limit", 10.0, 1.0, 100.0, 1.0);

    private final List<Spot> spots = new ArrayList<>();
    private long nextId;

    public FireworkSpots() {
        super("Firework Spots", "Marks locations where fireworks were used", Category.VISUALS);
        registerSettings(timeBeforeDisappear, quantityLimit);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        spots.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        spots.clear();
    }

    @Override
    public void onEntitySpawn(Entity entity) {
        if (!isEnabled() || entity == null) {
            return;
        }
        String name = entity.getClass().getSimpleName().toLowerCase();
        Identifier id = Identifier.of(name);
        if (name.contains("firework")) {
            spots.add(new Spot(nextId++, entity.getPos(), System.currentTimeMillis()));
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            spots.clear();
            return;
        }
        long now = System.currentTimeMillis();
        long lifetime = (long) (timeBeforeDisappear.get() * 1000.0);
        spots.removeIf(spot -> now - spot.createdAt > lifetime);
        int excess = spots.size() - quantityLimit.getInt();
        if (excess > 0) {
            spots.subList(0, excess).clear();
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Spot spot : spots) {
            context.drawText("Firework", spot.position.add(0.0, 0.4, 0.0), Color.WHITE, 0.55f, true);
            context.drawCircle(spot.position, 0.35f, new Color(255, 220, 80, 180), 1.5f);
        }
    }

    private record Spot(long id, Vec3d position, long createdAt) {
    }
}
