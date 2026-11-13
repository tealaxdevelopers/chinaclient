 









package grim.modules.visuals;

import grim.game.ClientPlayerEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class LogoutSpots extends Module {
    
    private final SliderSetting refreshTimer = new SliderSetting("Refresh Timer", 5.0, 0.0, 100.0, 1.0);
    private final BoolSetting loginNotification = new BoolSetting("Login Notification", false);
    private final BoolSetting label = new BoolSetting("Label", true);
    private final SliderSetting height = new SliderSetting("Height", 2.8, 0.1, 3.0, 0.1);
    private final ModeSetting positionRenderMode = new ModeSetting("Position Render Mode", "Simple", "Simple", "Textured");
    private final KeybindSetting clearSpots = new KeybindSetting("Clear Spots", "Unbound");
    private final ColorSetting positionColor = new ColorSetting("Position Color", new Color(255, 255, 255, 255));

    private final Map<UUID, Spot> spots = new LinkedHashMap<>();

    public LogoutSpots() {
        super("Logout Spots", "Marks where players logged out", Category.VISUALS);
        registerSettings(refreshTimer, loginNotification, label, height, positionRenderMode, clearSpots, positionColor);
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        spots.clear();
    }

    @Override
    public void onPlayerLeave(PlayerEntity player) {
        if (!isEnabled() || player == null) {
            return;
        }
        if (player == MinecraftClient.getInstance().getPlayer()) {
            return;
        }
        spots.put(player.getUuid(), new Spot(player.getName(), player.getPos(), System.currentTimeMillis()));
    }

    @Override
    public void onPlayerJoin(PlayerEntity player) {
        if (!isEnabled() || player == null) {
            return;
        }
        Spot spot = spots.remove(player.getUuid());
        if (spot != null && loginNotification.get() && MinecraftClient.getInstance().getPlayer() instanceof ClientPlayerEntity self) {
            self.sendChatMessage(player.getName() + " logged back in at "
                    + (int) spot.position.x + ", " + (int) spot.position.y + ", " + (int) spot.position.z);
        }
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (Spot spot : spots.values()) {
            Box box = new Box(spot.position.x - 0.35, spot.position.y, spot.position.z - 0.35,
                    spot.position.x + 0.35, spot.position.y + 1.8, spot.position.z + 0.35);
            context.drawBox(box, positionColor.get(), positionColor.get(), true, false);
            if (label.get()) {
                context.drawText(spot.name, spot.position.add(0.0, height.get(), 0.0), positionColor.get(), 0.7f, true);
            }
        }
    }

    public void clearSpots() {
        spots.clear();
    }

    public int getSpotCount() {
        return spots.size();
    }

    private record Spot(String name, Vec3d position, long createdAt) {
    }
}
