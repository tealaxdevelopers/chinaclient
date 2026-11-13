 











package grim.modules.client;

import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;

import java.util.HashSet;
import java.util.Set;

public final class Teams extends Module {
    private final Set<PlayerEntity> teammates = new HashSet<>();
    private static boolean enabled;

    public Teams() {
        super("Teams", "Prevents combat modules from targeting teammates", Category.CLIENT);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        teammates.clear();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        teammates.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        teammates.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        teammates.clear();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self == null || MinecraftClient.getInstance().getWorld() == null) {
            return;
        }
        String ownTeam = self.getTeamName();
        int ownColor = self.getTeamColor();
        for (PlayerEntity player : MinecraftClient.getInstance().getWorld().getPlayers()) {
            if (player == self) {
                continue;
            }
            boolean sameName = ownTeam != null && !ownTeam.isEmpty() && ownTeam.equals(player.getTeamName());
            boolean sameColor = ownColor >= 0 && ownColor == player.getTeamColor();
            if (sameName || sameColor) {
                teammates.add(player);
            }
        }
    }

    public boolean isTeammate(PlayerEntity player) {
        return isEnabled() && teammates.contains(player);
    }

    public static void setTeamCheckEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isTeamCheckEnabled() {
        return enabled;
    }

    public static boolean isTeamCheckDisabled() {
        return !enabled;
    }
}
