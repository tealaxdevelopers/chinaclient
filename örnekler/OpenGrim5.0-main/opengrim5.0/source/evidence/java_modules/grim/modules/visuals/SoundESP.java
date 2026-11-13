 










package grim.modules.visuals;

import grim.event.SoundEvent;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.SliderSetting;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class SoundESP extends Module {
    
    private final SliderSetting quantityLimit = new SliderSetting("Quantity Limit", 10.0, 1.0, 100.0, 1.0);
    private final SliderSetting maxDistance = new SliderSetting("Max Distance", 32.0, 1.0, 128.0, 1.0);
    private final SliderSetting timeBeforeDisappear = new SliderSetting("Time Before Disappear", 8.0, 1.0, 15.0, 1.0);

    private final List<SoundSpot> spots = new ArrayList<>();
    private long nextId;

    public SoundESP() {
        super("Sound ESP", "Highlights locations of nearby sounds", Category.VISUALS);
        registerSettings(quantityLimit, maxDistance, timeBeforeDisappear);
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
    public void onSound(SoundEvent event) {
        if (!isEnabled()) {
            return;
        }
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || event.getPosition().distanceTo(player.getPos()) > maxDistance.get()) {
            return;
        }
        String name = event.getIdentifier();
        int colon = name.indexOf(':');
        if (colon >= 0) {
            name = name.substring(colon + 1);
        }
        if (name.endsWith(".ogg")) {
            name = name.substring(0, name.length() - 4);
        }
        spots.add(new SoundSpot(nextId++, name.replace('_', ' '), event.getPosition(), System.currentTimeMillis()));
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
        for (SoundSpot spot : spots) {
            context.drawText(spot.name, spot.position, Color.WHITE, 0.55f, true);
        }
    }

    private record SoundSpot(long id, String name, Vec3d position, long createdAt) {
    }
}
