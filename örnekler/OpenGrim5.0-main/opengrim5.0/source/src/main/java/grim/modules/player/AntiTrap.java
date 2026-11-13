 












package grim.modules.player;

import grim.game.Entity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.MultiKeybindSetting;
import grim.util.Timer;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class AntiTrap extends Module {
    
    private final MultiKeybindSetting hide = new MultiKeybindSetting("Hide", "Paintings", "Signs", "Banners", "Armor Stands", "Minecarts", "Falling Blocks");

    private static final double SCAN_RANGE = 32.0;
    private final Set<UUID> hidden = new HashSet<>();
    private final Timer scanTimer = new Timer();

    public AntiTrap() {
        super("Anti Trap", "Hides rendering of selected entities", Category.PLAYER);
        registerSettings(hide);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        hidden.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        hidden.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            hidden.clear();
            return;
        }
        if (!scanTimer.hasElapsed(200L)) {
            return;
        }
        scanTimer.reset();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null || MinecraftClient.getInstance().getWorld() == null) {
            hidden.clear();
            return;
        }
        hidden.clear();
        List<Entity> nearby = MinecraftClient.getInstance().getWorld()
                .getEntitiesInRange(player.getPos(), SCAN_RANGE);
        for (Entity entity : nearby) {
            if (entity != player && matchesHiddenCategory(entity)) {
                hidden.add(entity.getUuid());
            }
        }
    }

    @Override
    public void onEntitySpawn(Entity entity) {
        if (!isEnabled() || entity == null) {
            return;
        }
        if (matchesHiddenCategory(entity)) {
            hidden.add(entity.getUuid());
        }
    }

    @Override
    public void onEntityRemove(Entity entity) {
        if (entity != null) {
            hidden.remove(entity.getUuid());
        }
    }

     
    public boolean shouldRender(Entity entity) {
        return !isEnabled() || entity == null || !hidden.contains(entity.getUuid());
    }

    private boolean matchesHiddenCategory(Entity entity) {
        String name = normalize(entity.getName());
        if (name.isEmpty()) {
            return false;
        }
        if (hide.isEnabled("Paintings") && name.contains("painting")) {
            return true;
        }
        if (hide.isEnabled("Signs") && (name.contains("sign") || name.contains("hanging_sign"))) {
            return true;
        }
        if (hide.isEnabled("Banners") && name.contains("banner")) {
            return true;
        }
        if (hide.isEnabled("Armor Stands") && name.contains("armor_stand")) {
            return true;
        }
        if (hide.isEnabled("Minecarts") && name.contains("minecart")) {
            return true;
        }
        return hide.isEnabled("Falling Blocks")
                && (name.contains("falling_block") || name.contains("falling_sand") || name.contains("anvil"));
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
    }
}
