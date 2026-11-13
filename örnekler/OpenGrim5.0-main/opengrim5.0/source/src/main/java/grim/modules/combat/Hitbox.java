 














package grim.modules.combat;

import grim.render.Box;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiSelectIntSetting;
import grim.settings.SliderSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Hitbox extends Module {
    
    private final SliderSetting width = new SliderSetting("Width", 0.0, 0.0, 2.0, 0.01);
    private final SliderSetting height = new SliderSetting(this.width, "Height", 0.0, 0.0, 2.0, 0.01);
    private final BoolSetting ignoreFriends = new BoolSetting(this.width, "Ignore Friends", false);
    private final BoolSetting disableIfHoldingCobweb = new BoolSetting(this.width, "Disable If Holding Cobweb", false);
    private final BoolSetting onlyForSlots = new BoolSetting(this.width, "Only For Slots", false);
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.width, "Slots");
    private final BoolSetting invisible = new BoolSetting(this.width, "Invisible", false);
    private final BoolSetting visible = new BoolSetting(this.width, "Visible", false);
    private final SliderSetting retryTimeout = new SliderSetting(this.width, "Retry Timeout", 100.0, 0.0, 1000.0, 10.0);
    private final BoolSetting staticHeight = new BoolSetting(this.width, "Static Height", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla", "Silent");

    
    private final Map<Integer, Box> originalBoxes = new HashMap<>();
    private final Timer retryTimer = new Timer();

    public Hitbox() {
        super("Hitbox", "Displays visible entity hitboxes", Category.COMBAT);
        registerSettings(width, height, ignoreFriends, disableIfHoldingCobweb, onlyForSlots, slots, invisible, visible, retryTimeout, staticHeight, mode);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        originalBoxes.clear();
        retryTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreAll();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreAll();
    }

    @Override
    public void onEntityRemove(Entity entity) {
        if (entity == null) {
            return;
        }
        Box original = originalBoxes.remove(entity.getId());
        if (original != null) {
            entity.setBox(original);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        if (disableIfHoldingCobweb.get() && self.getMainHandStack().is("cobweb")) {
            restoreAll();
            return;
        }
        if (!retryTimer.hasElapsed(Math.max(25L, Math.round(retryTimeout.get())))) {
            return;
        }
        retryTimer.reset();
        boolean slotAllowed = !onlyForSlots.get() || isWeapon(self.getMainHandStack());
        if (!slotAllowed) {
            restoreAll();
            return;
        }
        List<PlayerEntity> players = world.getPlayersInRange(self.getPos(), 64.0);
        Set<Integer> seen = new HashSet<>();
        int examined = 0;
        for (PlayerEntity player : players) {
            if (++examined > 256) {
                break;
            }
            if (player == self || !player.isAlive()) {
                continue;
            }
            if (ignoreFriends.get() && (FriendManager.isFriend(player) || TeamManager.isTeammate(player))) {
                continue;
            }
            if (!passesVisibility(player)) {
                continue;
            }
            if (mode.is("Silent") && !isAimedAt(self, player)) {
                continue;
            }
            seen.add(player.getId());
            applyBox(player);
        }
        restoreUnseen(world, seen);
    }

    private boolean isWeapon(ItemStack stack) {
        return stack.isSword() || stack.isAxe() || stack.isMace() || stack.isSpear() || stack.isTrident();
    }

    private boolean passesVisibility(PlayerEntity player) {
        boolean onlyInvisible = invisible.get() && !visible.get();
        boolean onlyVisible = visible.get() && !invisible.get();
        if (onlyInvisible) {
            return player.isInvisible();
        }
        if (onlyVisible) {
            return !player.isInvisible();
        }
        return true;
    }

    private boolean isAimedAt(PlayerEntity self, PlayerEntity player) {
        if (self.getPos().distanceTo(player.getPos()) > 6.0) {
            return false;
        }
        Vec3d eye = self.getEyePos();
        Vec3d target = player.getPos().add(0.0, Math.max(0.9, player.getBox().sizeY() * 0.5), 0.0);
        float yawDelta = Math.abs(MathUtil.wrapDegrees(RotationUtil.yawTo(eye, target) - self.getYaw()));
        float pitchDelta = Math.abs(RotationUtil.pitchTo(eye, target) - self.getPitch());
        return yawDelta <= 12.0f && pitchDelta <= 12.0f;
    }

    private void applyBox(PlayerEntity player) {
        Box original = originalBoxes.get(player.getId());
        if (original == null) {
            original = player.getBox();
            originalBoxes.put(player.getId(), original);
        }
        double baseWidth = Math.max(0.6, original.sizeX());
        double baseHeight = staticHeight.get() ? 1.8 : Math.max(1.6, original.sizeY());
        double newWidth = Math.max(0.1, baseWidth + width.get());
        double newHeight = Math.max(0.2, baseHeight + height.get());
        Vec3d pos = player.getPos();
        Box expanded = new Box(pos.x - newWidth * 0.5, pos.y, pos.z - newWidth * 0.5,
                pos.x + newWidth * 0.5, pos.y + newHeight, pos.z + newWidth * 0.5);
        player.setBox(expanded);
    }

    private void restoreUnseen(World world, Set<Integer> seen) {
        var iterator = originalBoxes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Box> entry = iterator.next();
            if (seen.contains(entry.getKey())) {
                continue;
            }
            Entity entity = world.getEntityById(entry.getKey());
            if (entity != null) {
                entity.setBox(entry.getValue());
            }
            iterator.remove();
        }
    }

    private void restoreAll() {
        MinecraftClient client = MinecraftClient.getInstance();
        World world = client.getWorld();
        for (Map.Entry<Integer, Box> entry : originalBoxes.entrySet()) {
            if (world == null) {
                continue;
            }
            Entity entity = world.getEntityById(entry.getKey());
            if (entity != null) {
                entity.setBox(entry.getValue());
            }
        }
        originalBoxes.clear();
    }
}
