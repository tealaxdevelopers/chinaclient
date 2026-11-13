 















package grim.modules.combat;

import grim.game.BlockHit;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TeamManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.KeybindSetting;
import grim.settings.ModeSetting;
import grim.settings.RangeSetting;
import grim.util.MathUtil;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;

public final class SpearLunge extends Module {
    
    private final BoolSetting checkCooldown = new BoolSetting("Check Cooldown", false);
    private final GroupSetting slotSwap = new GroupSetting("Slot Swap");
    private final RangeSetting switchDelay = new RangeSetting(this.slotSwap, "Switch Delay", 0.0, 1000.0, 50.0);
    private final ModeSetting swapType = new ModeSetting(this.slotSwap, "Swap Type", "Visible", "Visible", "Silent");
    private final BoolSetting switchBack = new BoolSetting(this.slotSwap, "Switch Back", true);
    private final ModeSetting mode = new ModeSetting(this.slotSwap, "Mode", "Auto", "Auto", "Manual");
    private final RangeSetting switchBackDelay = new RangeSetting(this.slotSwap, "Switch Back Delay", 0.0, 1000.0, 10.0);
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final BoolSetting changeArmor = new BoolSetting("Change Armor", false);
    private final BoolSetting restoreArmor = new BoolSetting("Restore Armor", false);
    private final BoolSetting startFlyingAfterRestore = new BoolSetting("Start Flying After Restore", false);

    private static final double LUNGE_RANGE = 6.0;
    private static final double AIM_ANGLE = 28.0;

    private final Timer actionTimer = new Timer();
    private long nextActionAt;
    private int previousSlot = -1;
    private int silentSlot = -1;
    private int silentSource = -1;
    private ItemStack silentOriginal = ItemStack.EMPTY;
    private ItemStack savedChest = ItemStack.EMPTY;
    private int savedChestSlot = -1;
    private boolean armorChanged;
    private boolean restoreArmorPending;
    private boolean startFlyingPending;
    private boolean usingSpear;
    private long restoreAt;

    public SpearLunge() {
        super("Spear Lunge", "Automatically performs lunges with a spear", Category.COMBAT);
        registerSettings(checkCooldown, slotSwap, switchDelay, swapType, switchBack, mode, switchBackDelay,
                activationKey, changeArmor, restoreArmor, startFlyingAfterRestore);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreArmorPending = armorChanged;
        startFlyingPending = false;
        completeRestore();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreArmorPending = armorChanged;
        startFlyingPending = false;
        completeRestore();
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
            completeRestore();
            return;
        }
        if (client.getCurrentScreen() != null) {
            return;
        }
        if (restoreAt > 0L && System.currentTimeMillis() >= restoreAt) {
            completeRestore();
        }
        if (!actionTimer.hasElapsed(250) || System.currentTimeMillis() < nextActionAt) {
            return;
        }
        PlayerEntity target = findTarget(self, world);
        if (target == null) {
            return;
        }
        if (!isActivationDown()) {
            return;
        }
        if (mode.is("Manual") && !self.getMainHandStack().isSpear()) {
            return;
        }
        if (checkCooldown.get() && client.getAttackCooldown() < 0.9) {
            return;
        }
        int slot = findSpearSlot(self);
        if (slot < 0) {
            return;
        }
        Vec3d aim = target.getPos().add(0.0, Math.max(0.9, target.getHeight() * 0.6), 0.0);
        self.setRotation(RotationUtil.yawTo(self.getEyePos(), aim), RotationUtil.pitchTo(self.getEyePos(), aim));
        if (changeArmor.get()) {
            equipElytra(self);
        }
        int useSlot = applySwap(self, slot);
        ItemStack spear = self.getInventory().getStack(useSlot);
        if (spear.isEmpty() || !spear.isSpear()) {
            return;
        }
        if (InteractionManager.getInstance().useItem(spear, useSlot)) {
            InteractionManager.getInstance().swingHand(true);
            actionTimer.reset();
            usingSpear = true;
            nextActionAt = System.currentTimeMillis() + Math.max(250L, randomBetween(switchDelay));
            restoreArmorPending = restoreArmor.get() && armorChanged;
            startFlyingPending = startFlyingAfterRestore.get();
            restoreAt = System.currentTimeMillis() + Math.max(50L, randomBetween(switchBackDelay));
        }
    }

    private boolean isActivationDown() {
        String key = activationKey.get();
        if (key == null || key.isBlank() || key.equalsIgnoreCase("Unbound")) {
            return true;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        String normalized = key.trim().toUpperCase(java.util.Locale.ROOT);
        if (normalized.equals("MOUSE RIGHT")) {
            return client.isMouseDown(1);
        }
        if (normalized.equals("MOUSE LEFT")) {
            return client.isMouseDown(0);
        }
        if (normalized.equals("MOUSE MIDDLE")) {
            return client.isMouseDown(2);
        }
        if (normalized.length() == 1) {
            return client.isKeyDown(Character.toUpperCase(normalized.charAt(0)));
        }
        return switch (normalized) {
            case "SPACE" -> client.isKeyDown(32);
            case "TAB" -> client.isKeyDown(258);
            case "ENTER" -> client.isKeyDown(257);
            case "ESCAPE" -> client.isKeyDown(256);
            case "LEFT SHIFT" -> client.isKeyDown(340);
            case "LEFT CONTROL" -> client.isKeyDown(341);
            case "LEFT ALT" -> client.isKeyDown(342);
            case "RIGHT SHIFT" -> client.isKeyDown(344);
            default -> false;
        };
    }

    private PlayerEntity findTarget(PlayerEntity self, World world) {        PlayerEntity best = null;
        double bestAngle = AIM_ANGLE;
        Vec3d look = RotationUtil.lookVector(self.getYaw(), self.getPitch());
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), LUNGE_RANGE)) {
            if (candidate == self || !candidate.isAlive() || candidate.isBot()) {
                continue;
            }
            if (FriendManager.isFriend(candidate) || TeamManager.isTeammate(candidate)) {
                continue;
            }
            Vec3d delta = candidate.getPos().add(0.0, 1.0, 0.0).subtract(self.getEyePos());
            double distance = delta.length();
            if (distance > LUNGE_RANGE || distance < 1.0) {
                continue;
            }
            double angle = Math.toDegrees(Math.acos(MathUtil.clamp(delta.normalize().dot(look), -1.0, 1.0)));
            if (angle > bestAngle || !hasLineOfSight(self, candidate)) {
                continue;
            }
            bestAngle = angle;
            best = candidate;
        }
        return best;
    }

    private boolean hasLineOfSight(PlayerEntity self, PlayerEntity candidate) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return true;
        }
        BlockHit hit = world.raycast(self.getEyePos(), candidate.getEyePos(), 0.25);
        return hit == null || hit.isEmpty();
    }

    private int findSpearSlot(PlayerEntity self) {
        if (self.getMainHandStack().isSpear()) {
            return self.getInventory().getSelectedSlot();
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isSpear()) {
                return i;
            }
        }
        for (int i = 9; i < main.size(); i++) {
            if (!main.get(i).isSpear()) {
                continue;
            }
            int hotbar = findEmptyHotbarSlot(self);
            if (hotbar < 0) {
                hotbar = self.getInventory().getSelectedSlot();
            }
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, main.get(i));
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private int findEmptyHotbarSlot(PlayerEntity self) {
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < Math.min(9, main.size()); i++) {
            if (main.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private int applySwap(PlayerEntity self, int slot) {
        if (self.getInventory().getSelectedSlot() == slot) {
            return slot;
        }
        if (swapType.is("Silent")) {
            int hotbar = self.getInventory().getSelectedSlot();
            silentOriginal = self.getInventory().getStack(hotbar);
            silentSlot = hotbar;
            silentSource = slot;
            self.getInventory().setStack(hotbar, self.getInventory().getStack(slot));
            self.getInventory().setStack(slot, silentOriginal);
            return hotbar;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
        return slot;
    }

    private void equipElytra(PlayerEntity self) {
        if (self.getArmorItems()[2].isElytra()) {
            return;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty() || !stack.isElytra()) {
                continue;
            }
            savedChest = self.getArmorItems()[2];
            savedChestSlot = i;
            self.getArmorItems()[2] = stack;
            self.getInventory().setStack(i, savedChest);
            armorChanged = true;
            return;
        }
    }

    private void restoreArmor(PlayerEntity self) {
        if (!armorChanged) {
            return;
        }
        if (self.getArmorItems()[2].isElytra()) {
            ItemStack elytra = self.getArmorItems()[2];
            self.getArmorItems()[2] = savedChest;
            if (savedChestSlot >= 0) {
                self.getInventory().setStack(savedChestSlot, elytra);
            }
        }
        savedChest = ItemStack.EMPTY;
        savedChestSlot = -1;
        armorChanged = false;
    }

    private void startGliding(PlayerEntity self) {
        if (self.isOnGround() || !self.getArmorItems()[2].isElytra()) {
            return;
        }
        self.setSprinting(false);
        self.setFallFlying(true);
        InteractionManager.getInstance().useItem(self.getArmorItems()[2], -1);
    }

    private void completeRestore() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null) {
            if (restoreArmorPending) {
                restoreArmor(self);
            }
            if (usingSpear && !startFlyingPending) {
                InteractionManager.getInstance().stopUsingItem();
                usingSpear = false;
            }
            if (silentSlot >= 0 && silentSource >= 0) {
                ItemStack spear = self.getInventory().getStack(silentSlot);
                self.getInventory().setStack(silentSlot, silentOriginal);
                self.getInventory().setStack(silentSource, spear);
            } else if (switchBack.get() && previousSlot >= 0) {
                self.getInventory().setSelectedSlot(previousSlot);
            }
            if (startFlyingPending) {
                startGliding(self);
            }
        }
        previousSlot = -1;
        silentSlot = -1;
        silentSource = -1;
        silentOriginal = ItemStack.EMPTY;
        restoreArmorPending = false;
        startFlyingPending = false;
        usingSpear = false;
        restoreAt = 0L;
    }

    private long randomBetween(RangeSetting setting) {
        double low = Math.max(0.0, setting.getLow());
        double high = Math.max(low, setting.getHigh());
        return (long) (low + Math.random() * (high - low));
    }
}
