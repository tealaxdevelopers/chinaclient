package grim.game;

public final class TeamManager {
    private static boolean enabled;

    private TeamManager() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isTeammate(PlayerEntity player) {
        return enabled && player.isTeammate();
    }
}
