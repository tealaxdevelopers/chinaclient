 














package grim.modules.combat;

import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.LivingEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;

public final class MaceElytraTarget extends Module {
    
    private final ModeSetting fireworkUseMode = new ModeSetting("Firework Use Mode", "None", "None", "On Bind", "Auto");
    private final SliderSetting flyUpFor = new SliderSetting("Fly Up For", 12.0, 7.0, 25.0, 0.1);
    private final KeybindSetting fireworkKey = new KeybindSetting("Firework Key", "Unbound");
    private final ModeSetting hitMode = new ModeSetting("Hit Mode", "Armor Swap", "Armor Swap", "Force Smash");
    private final SliderSetting followDistance = new SliderSetting("Follow Distance", 15.0, 0.0, 100.0, 1.0);
    private final SliderSetting fireworkCooldown = new SliderSetting("Firework Cooldown", 10.0, 0.0, 60.0, 1.0);

    
    private static final int CHEST_SLOT = 2;

    private final Timer fireworkTimer = new Timer();
    private final Timer hitTimer = new Timer();
    private final Timer flyTimer = new Timer();
    private Entity target;
    private ItemStack originalChest = ItemStack.EMPTY;
    private int elytraOriginSlot = -1;
    private boolean equippedByModule;
    private boolean wasOnGround = true;
    private boolean fireworkThrottle;

    public MaceElytraTarget() {
        super("Mace Elytra Target", "Follows targets with fireworks and mace attacks", Category.COMBAT);
        registerSettings(fireworkUseMode, flyUpFor, fireworkKey, hitMode, followDistance, fireworkCooldown);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        target = null;
        originalChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
        equippedByModule = false;
        wasOnGround = true;
        fireworkThrottle = false;
        fireworkTimer.reset();
        hitTimer.reset();
        flyTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && equippedByModule) {
            restoreChest(self);
        }
        target = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        target = null;
        equippedByModule = false;
        originalChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
    }

    @Override
    public void onEntityDeath(LivingEntity entity) {
        if (entity == target) {
            target = null;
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
        Entity found = findTarget(world, self);
        if (found == null) {
            target = null;
            if (self.isOnGround() && equippedByModule) {
                restoreChest(self);
            }
            return;
        }
        target = found;
        if (self.isOnGround()) {
            wasOnGround = true;
            if (equippedByModule) {
                restoreChest(self);
            }
            return;
        }
        if (wasOnGround) {
            wasOnGround = false;
            flyTimer.reset();
        }
        if (!ensureElytra(self)) {
            return;
        }
        rotateToward(self, target);
        boolean climbing = flyTimer.elapsed() < Math.max(500L, Math.round(flyUpFor.get() * 1000.0));
        if (shouldUseFirework(self, target, climbing)) {
            if (useFirework(self)) {
                fireworkThrottle = true;
                fireworkTimer.reset();
            }
        }
        tryHit(client, self, target);
    }

    private Entity findTarget(World world, PlayerEntity self) {
        double range = Math.max(4.0, followDistance.get()) + 16.0;
        List<PlayerEntity> players = world.getPlayersInRange(self.getPos(), range);
        PlayerEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        int examined = 0;
        for (PlayerEntity player : players) {
            if (++examined > 128) {
                break;
            }
            if (player == self || !player.isAlive()
                    || FriendManager.isFriend(player) || TeamManager.isTeammate(player)) {
                continue;
            }
            double distance = self.getPos().squaredDistanceTo(player.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private void rotateToward(PlayerEntity self, Entity candidate) {
        Vec3d aim = candidate.getPos().add(0.0, Math.max(1.0, candidate.getBox().sizeY() * 0.6), 0.0);
        float yaw = RotationUtil.yawTo(self.getEyePos(), aim);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), aim);
        float yawDelta = MathUtil.wrapDegrees(yaw - self.getYaw());
        float pitchDelta = pitch - self.getPitch();
        self.setRotation(self.getYaw() + yawDelta * 0.35f, self.getPitch() + pitchDelta * 0.35f);
    }

    private boolean shouldUseFirework(PlayerEntity self, Entity candidate, boolean climbing) {
        if (!fireworkUseMode.is("Auto")) {
            return false;
        }
        if (fireworkThrottle && !fireworkTimer.hasElapsed(fireworkCooldownMillis())) {
            return false;
        }
        if (climbing) {
            return self.getPos().y < candidate.getPos().y + 8.0 || self.getVelocity().y < -0.2;
        }
        return self.getPos().distanceTo(candidate.getPos()) > Math.max(3.0, followDistance.get());
    }

    private boolean ensureElytra(PlayerEntity self) {
        ItemStack[] armor = self.getArmorItems();
        if (armor[CHEST_SLOT].isElytra()) {
            return true;
        }
        int slot = findItemSlot(self, "elytra");
        if (slot < 0) {
            return false;
        }
        originalChest = armor[CHEST_SLOT];
        elytraOriginSlot = slot;
        ItemStack elytra = self.getInventory().getStack(slot);
        armor[CHEST_SLOT] = elytra;
        self.getInventory().setStack(slot, originalChest.isEmpty() ? ItemStack.EMPTY : originalChest);
        equippedByModule = true;
        return true;
    }

    private void restoreChest(PlayerEntity self) {
        ItemStack[] armor = self.getArmorItems();
        if (!armor[CHEST_SLOT].isElytra()) {
            equippedByModule = false;
            return;
        }
        ItemStack chestplate = originalChest;
        if (chestplate.isEmpty() || chestplate.isElytra()) {
            int slot = findChestplateSlot(self);
            chestplate = slot < 0 ? ItemStack.EMPTY : self.getInventory().getStack(slot);
            if (slot >= 0) {
                elytraOriginSlot = slot;
            }
        }
        if (chestplate.isEmpty()) {
            return;
        }
        int destination = elytraOriginSlot;
        if (destination < 0 || !self.getInventory().getStack(destination).isEmpty()) {
            destination = findEmptySlot(self);
        }
        if (destination < 0) {
            return;
        }
        ItemStack elytra = armor[CHEST_SLOT];
        armor[CHEST_SLOT] = chestplate;
        self.getInventory().setStack(destination, elytra);
        originalChest = ItemStack.EMPTY;
        elytraOriginSlot = -1;
        equippedByModule = false;
    }

    private void tryHit(MinecraftClient client, PlayerEntity self, Entity candidate) {
        if (!hitTimer.hasElapsed(500L)) {
            return;
        }
        if (self.getPos().y <= candidate.getPos().y + 1.5) {
            return;
        }
        if (self.getVelocity().y >= 0.0) {
            return;
        }
        if (self.getFallDistance() < 2.5 || self.getPos().distanceTo(candidate.getPos()) > 4.0) {
            return;
        }
        if (!self.getInventory().getStack(self.getInventory().getSelectedSlot()).isMace()) {
            if (!selectMace(self)) {
                return;
            }
        }
        boolean swapped = false;
        if (hitMode.is("Armor Swap") && self.getArmorItems()[CHEST_SLOT].isElytra()) {
            swapped = swapToChestplate(self);
        }
        client.setRotation(RotationUtil.yawTo(self.getEyePos(), candidate.getEyePos()),
                RotationUtil.pitchTo(self.getEyePos(), candidate.getEyePos()));
        InteractionManager.getInstance().attack(candidate);
        if (swapped) {
            swapBackToElytra(self);
        }
        self.setFallDistance(0.0);
        hitTimer.reset();
    }

    private boolean swapToChestplate(PlayerEntity self) {
        int slot = findChestplateSlot(self);
        if (slot < 0) {
            return false;
        }
        ItemStack[] armor = self.getArmorItems();
        ItemStack chestplate = self.getInventory().getStack(slot);
        ItemStack elytra = armor[CHEST_SLOT];
        armor[CHEST_SLOT] = chestplate;
        self.getInventory().setStack(slot, elytra);
        elytraOriginSlot = slot;
        return true;
    }

    private void swapBackToElytra(PlayerEntity self) {
        int slot = elytraOriginSlot;
        if (slot < 0 || !self.getInventory().getStack(slot).isElytra()) {
            slot = findItemSlot(self, "elytra");
        }
        if (slot < 0) {
            return;
        }
        ItemStack[] armor = self.getArmorItems();
        ItemStack elytra = self.getInventory().getStack(slot);
        ItemStack chestplate = armor[CHEST_SLOT];
        armor[CHEST_SLOT] = elytra;
        self.getInventory().setStack(slot, chestplate.isEmpty() ? ItemStack.EMPTY : chestplate);
        elytraOriginSlot = -1;
    }

    private boolean selectMace(PlayerEntity self) {
        for (int i = 0; i < 9; i++) {
            if (self.getInventory().getStack(i).isMace()) {
                self.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        List<ItemStack> main = self.getInventory().getMain();
        int selected = self.getInventory().getSelectedSlot();
        for (int i = 9; i < main.size() && i < 36; i++) {
            if (main.get(i).isMace()) {
                ItemStack mace = main.get(i);
                ItemStack previous = main.get(selected);
                self.getInventory().setStack(selected, mace);
                self.getInventory().setStack(i, previous.isEmpty() ? ItemStack.EMPTY : previous);
                return true;
            }
        }
        return false;
    }

    private boolean useFirework(PlayerEntity self) {
        int slot = findItemSlot(self, "firework_rocket");
        if (slot < 0) {
            return false;
        }
        ItemStack firework = self.getInventory().getStack(slot);
        if (firework.isEmpty()) {
            return false;
        }
        if (slot < 9) {
            self.getInventory().setSelectedSlot(slot);
        }
        return InteractionManager.getInstance().useItem(firework, slot);
    }

    private int findItemSlot(PlayerEntity self, String suffix) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size() && i < 41; i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && stack.getItemId().path().toLowerCase(Locale.ROOT).endsWith(suffix)) {
                return i;
            }
        }
        return -1;
    }

    private int findChestplateSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size() && i < 41; i++) {
            ItemStack stack = main.get(i);
            if (!stack.isEmpty() && !stack.isElytra() && stack.isArmor()
                    && stack.getItemId().path().toLowerCase(Locale.ROOT).contains("chestplate")) {
                return i;
            }
        }
        return -1;
    }

    private int findEmptySlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size() && i < 36; i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private long fireworkCooldownMillis() {
        return Math.max(250L, Math.round(Math.max(0.0, fireworkCooldown.get()) * 1000.0));
    }
}
