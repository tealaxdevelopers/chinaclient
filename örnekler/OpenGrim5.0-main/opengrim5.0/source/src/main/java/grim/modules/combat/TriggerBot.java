 













package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class TriggerBot extends Module {
    
    private final GroupSetting cancelOnUse = new GroupSetting("Cancel On Use");
    private final MultiSelectSetting items = new MultiSelectSetting(this.cancelOnUse, "Items");
    private final ModeSetting mode = new ModeSetting(this.cancelOnUse, "Mode", "All Items", "All Items", "Allow Shielding", "Specific Items");
    private final BoolSetting cancelInScreens = new BoolSetting("Cancel In Screens", true);
    private final MultiKeybindSetting attackOptions = new MultiKeybindSetting("Attack Options", "Un Press Shield", "Simulate Mouse");
    private final GroupSetting range = new GroupSetting("Range");
    private final ModeSetting rangeMode = new ModeSetting(this.range, "Mode", "Expand", "Expand", "Simulate");
    private final RangeSetting distance = new RangeSetting(this.range, "Distance", 1.5, 6.0, 0.01);
    private final GroupSetting itemsToUse = new GroupSetting("Items To Use");
    private final MultiSelectIntSetting slots = new MultiSelectIntSetting(this.itemsToUse, "Slots");
    private final MultiSelectSetting itemsToUseItems = new MultiSelectSetting(this.itemsToUse, "Items");
    private final ModeSetting itemsToUseMode = new ModeSetting(this.itemsToUse, "Mode", "All", "All", "Weapons", "Specified Slots", "Specified Items");
    private final RangeSetting timer = new RangeSetting("Timer", 0.0, 1000.0, 1.0);
    private final KeybindSetting holdKey = new KeybindSetting("Hold Key", "Mouse Left");
    private final ModeSetting criticalMode = new ModeSetting("Critical Mode", "None", "None", "Prioritize Crits", "Only Crits");
    private final ModeSetting hitDelayMode = new ModeSetting("Hit Delay Mode", "Item Cooldown", "Item Cooldown", "Timer");
    private final MultiSelectSetting target = new MultiSelectSetting("Target", "minecraft:player");
    private final RangeSetting cooldown = new RangeSetting("Cooldown", 0.0, 1.0, 0.01);
    private final MultiKeybindSetting targetOptions = new MultiKeybindSetting("Target Options", "Ignore Walls", "Ignore Friends", "Ignore Naked", "Ignore In Damage Tick", "Ignore When Shielding");
    private final BoolSetting upperCut = new BoolSetting("Upper Cut", false);
    private final BoolSetting whenHolding = new BoolSetting("When Holding", false);

    private final Timer attackTimer = new Timer();
    private long nextAttackDelay;

    public TriggerBot() {
        super("Trigger Bot", "Automatically hits entities when in range", Category.COMBAT);
        registerSettings(cancelOnUse, items, mode, cancelInScreens, attackOptions, range, rangeMode, distance, itemsToUse, slots, itemsToUseItems, itemsToUseMode, timer, holdKey, criticalMode, hitDelayMode, target, cooldown, targetOptions, upperCut, whenHolding);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        attackTimer.reset();
        nextAttackDelay = randomBetween(timer);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        nextAttackDelay = 0L;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        nextAttackDelay = 0L;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity self = client.getPlayer();
        if (self == null) {
            return;
        }
        if (cancelInScreens.get() && client.getCurrentScreen() != null) {
            return;
        }
        if (!holdKeyActive(client, self)) {
            return;
        }
        if (whenHolding.get() && !holdingWeapon(self)) {
            return;
        }
        if (cancelOnUse(self)) {
            return;
        }
        if (!delayReady(client)) {
            return;
        }
        if (criticalMode.is("Only Crits") && !canCrit(self)) {
            return;
        }
        if (criticalMode.is("Prioritize Crits") && !canCrit(self) && attackTimer.elapsed() < 250L) {
            return;
        }
        Entity targetEntity = findTarget(self);
        if (targetEntity == null) {
            return;
        }
        if (upperCut.get()) {
            aim(self, targetEntity.getEyePos().add(0.0, 0.25, 0.0));
        }
        if (attackOptions.isEnabled("Un Press Shield")) {
            self.setUsingItem(false);
        }
        InteractionManager.getInstance().attack(targetEntity);
        if (attackOptions.isEnabled("Simulate Mouse")) {
            InteractionManager.getInstance().swingHand(true);
        }
        TargetManager.setCurrent(targetEntity);
        attackTimer.reset();
        nextAttackDelay = randomBetween(timer);
    }

    private boolean holdKeyActive(MinecraftClient client, PlayerEntity self) {
        String key = holdKey.get() == null ? "" : holdKey.get().toLowerCase(Locale.ROOT);
        if (key.contains("left")) {
            return true;
        }
        return client.getCurrentScreen() == null && !self.isUsingItem();
    }

    private boolean delayReady(MinecraftClient client) {
        double value = client.getAttackCooldown();
        boolean cooldownReady = value >= cooldown.getLow() && value <= cooldown.getHigh();
        if (!hitDelayMode.is("Timer")) {
            return cooldownReady && attackTimer.hasElapsed(100L);
        }
        return cooldownReady && attackTimer.hasElapsed(Math.max(50L, nextAttackDelay));
    }

    private boolean cancelOnUse(PlayerEntity self) {
        if (!self.isUsingItem()) {
            return false;
        }
        if (mode.is("All Items")) {
            return true;
        }
        if (mode.is("Allow Shielding")) {
            return !self.isShielded();
        }
        if (mode.is("Specific Items")) {
            for (String selected : items.getSelected()) {
                if (matchesItem(self.getMainHandStack(), selected) || matchesItem(self.getOffHandStack(), selected)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean matchesItem(ItemStack stack, String selected) {
        if (stack == null || stack.isEmpty() || selected == null || selected.isBlank()) {
            return false;
        }
        String normalized = selected.toLowerCase(Locale.ROOT);
        int colon = normalized.indexOf(':');
        String path = colon >= 0 ? normalized.substring(colon + 1) : normalized;
        return stack.getItemId().path().equals(path) || stack.getItemId().toString().equals(normalized);
    }

    private Entity findTarget(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        double max = rangeMode.is("Simulate") ? Math.min(distance.getHigh(), 3.0) : distance.getHigh();
        List<Entity> candidates = new ArrayList<>(world.getPlayersInRange(self.getPos(), max));
        for (Entity entity : world.getEntitiesInRange(self.getPos(), max)) {
            if (!(entity instanceof PlayerEntity)) {
                candidates.add(entity);
            }
        }
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity candidate : candidates) {
            if (!accepts(self, candidate)) {
                continue;
            }
            double delta = candidate.getPos().distanceTo(self.getPos());
            if (delta < bestDistance) {
                bestDistance = delta;
                best = candidate;
            }
        }
        return best;
    }

    private boolean accepts(PlayerEntity self, Entity candidate) {
        if (candidate == self || !candidate.isAlive() || !matchesTarget(candidate)) {
            return false;
        }
        double delta = candidate.getPos().distanceTo(self.getPos());
        if (delta < distance.getLow() || delta > distance.getHigh()) {
            return false;
        }
        if (candidate instanceof PlayerEntity player) {
            if (player.isBot()) {
                return false;
            }
            if (targetOptions.isEnabled("Ignore Friends")
                    && (FriendManager.isFriend(player) || TeamManager.isTeammate(player))) {
                return false;
            }
            if (targetOptions.isEnabled("Ignore Naked") && player.getArmorValue() <= 0) {
                return false;
            }
            if (targetOptions.isEnabled("Ignore When Shielding") && player.isBlocking()) {
                return false;
            }
        }
        if (targetOptions.isEnabled("Ignore In Damage Tick") && candidate instanceof PlayerEntity player
                && player.getHurtTime() > 0) {
            return false;
        }
        return !targetOptions.isEnabled("Ignore Walls") || hasLineOfSight(self, candidate);
    }

    private boolean matchesTarget(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return target.isEnabled("minecraft:player") || target.getSelected().stream()
                    .anyMatch(value -> value.toLowerCase(Locale.ROOT).contains("player"));
        }
        String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
        for (String selected : target.getSelected()) {
            String normalized = selected.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals(name) || name.contains(normalized)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasLineOfSight(PlayerEntity self, Entity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        Vec3d from = self.getEyePos();
        Vec3d to = target.getEyePos();
        BlockHit hit = world.raycast(from, to, 0.25);
        if (hit == null || hit.pos() == null) {
            return true;
        }
        return hit.hitPos().distanceTo(from) >= to.distanceTo(from) - 0.25;
    }

    private boolean holdingWeapon(PlayerEntity self) {
        ItemStack held = self.getMainHandStack();
        return !held.isEmpty() && (held.isSword() || held.isAxe() || held.isSpear()
                || held.isMace() || held.isTrident());
    }

    private boolean canCrit(PlayerEntity self) {
        return !self.isOnGround() && self.getVelocity().y < 0.0
                && !self.isInWater() && !self.isInLava() && !self.isUsingItem();
    }

    private void aim(PlayerEntity self, Vec3d point) {
        float yaw = RotationUtil.yawTo(self.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), point);
        MinecraftClient.getInstance().setRotation(yaw, pitch);
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + ThreadLocalRandom.current().nextDouble() * (high - low));
    }
}
