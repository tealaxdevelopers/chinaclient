 
















package grim.modules.combat;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.KeybindSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.SliderSetting;
import grim.settings.TextSetting;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;

public final class AutoLogout extends Module {
    
    private final MultiKeybindSetting logoutFrom = new MultiKeybindSetting("Logout From", "Pearls", "Snowballs", "Arrows", "Fish Rods", "Potions");
    private final SliderSetting distance = new SliderSetting("Distance", 16.0, 1.0, 100.0, 1.0);
    private final KeybindSetting logoutKey = new KeybindSetting("Logout Key", "Unbound");
    private final BoolSetting invisible = new BoolSetting("Invisible", false);
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);
    private final BoolSetting logoutOnKey = new BoolSetting("Logout on Key", false);
    private final BoolSetting disableOnLogout = new BoolSetting("Disable On Logout", false);
    private final TextSetting disconnectMessage = new TextSetting("Disconnect Message", "Disconnected");

    private final Timer scanTimer = new Timer();
    private boolean loggedOut;
    private boolean firstAction = true;
    private String lastDisconnectMessage = "Disconnected";

    public AutoLogout() {
        super("Auto Logout", "Logs you out when a player is nearby", Category.COMBAT);
        registerSettings(logoutFrom, distance, logoutKey, invisible, ignoreFriends, logoutOnKey, disableOnLogout, disconnectMessage);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        loggedOut = false;
        firstAction = true;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        loggedOut = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled() || loggedOut) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        if (logoutOnKey.get() && isLogoutKeyPressed(self)) {
            performLogout();
            return;
        }
        if (!scanTimer.hasElapsed(100) && !firstAction) {
            return;
        }
        scanTimer.reset();
        firstAction = false;
        if (hasNearbyPlayer(self, world) || hasNearbyProjectile(self, world)) {
            performLogout();
        }
    }

    private boolean isLogoutKeyPressed(PlayerEntity self) {
        return !"Unbound".equalsIgnoreCase(logoutKey.get()) && self.isSneaking();
    }

    private boolean hasNearbyPlayer(PlayerEntity self, World world) {
        List<PlayerEntity> players = world.getPlayersInRange(self.getPos(), distance.get());
        for (PlayerEntity candidate : players) {
            if (candidate == null || candidate.equals(self) || !candidate.isAlive()) {
                continue;
            }
            if (!invisible.get() && candidate.isInvisible()) {
                continue;
            }
            if (ignoreFriends.get() && (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate))) {
                continue;
            }
            return true;
        }
        return false;
    }

    private boolean hasNearbyProjectile(PlayerEntity self, World world) {
        if (logoutFrom.getSelected().isEmpty()) {
            return false;
        }
        List<Entity> entities = world.getEntitiesInRange(self.getPos(), distance.get());
        for (Entity entity : entities) {
            if (entity == null || entity.equals(self) || !entity.isAlive()) {
                continue;
            }
            if (matchesLogoutFrom(entity.getDisplayName())) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesLogoutFrom(String displayName) {
        String name = displayName == null ? "" : displayName.toLowerCase(Locale.ROOT);
        return (logoutFrom.isEnabled("Pearls") && (name.contains("pearl")))
                || (logoutFrom.isEnabled("Snowballs") && name.contains("snowball"))
                || (logoutFrom.isEnabled("Arrows") && (name.contains("arrow") || name.contains("spectral")))
                || (logoutFrom.isEnabled("Fish Rods") && (name.contains("fish") || name.contains("bobber") || name.contains("hook")))
                || (logoutFrom.isEnabled("Potions") && name.contains("potion"));
    }

    private void performLogout() {
        loggedOut = true;
        MinecraftClient client = MinecraftClient.getInstance();
        if (disableOnLogout.get()) {
            setEnabled(false);
        }
        String reason = disconnectMessage.get();
        lastDisconnectMessage = reason == null || reason.isBlank() ? "Disconnected" : reason;
        client.sendCommand("logout");
    }

    public boolean hasLoggedOut() {
        return loggedOut;
    }

    public String getDisconnectMessage() {
        return lastDisconnectMessage;
    }
}
