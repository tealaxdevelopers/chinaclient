 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.TargetManager;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.List;
import java.util.Locale;

public final class AutoXBow extends Module {
    
    private final KeybindSetting doubleCartKey = new KeybindSetting("Double Cart Key", "Unbound");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final KeybindSetting activationKey = new KeybindSetting("Activation Key", "Unbound");
    private final MultiKeybindSetting actions = new MultiKeybindSetting("Actions", "Place Rail", "Place Fire", "Place Protect");

    private final Timer actionTimer = new Timer();
    private final Timer shotTimer = new Timer();
    private int previousSlot = -1;
    private BlockPos preparedRail;
    private boolean railPlaced;
    private long railPlacedAt;
    private long nextCartAt;

    public AutoXBow() {
        super("Auto X-Bow", "Automatically performs crossbow cart attacks", Category.COMBAT);
        registerSettings(doubleCartKey, rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory,
                resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, activationKey, actions);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        preparedRail = null;
        railPlaced = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        preparedRail = null;
        railPlaced = false;
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        if (!actionTimer.hasElapsed(120)) {
            return;
        }
        if (System.currentTimeMillis() < nextCartAt) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        final PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        PlayerEntity target = findTarget(self);
        if (target == null) {
            preparedRail = null;
            railPlaced = false;
            return;
        }
        if (railPlaced && System.currentTimeMillis() - railPlacedAt > 2000L) {
            railPlaced = false;
            preparedRail = null;
        }
        Entity cart = findCart(world, target);
        if (cart != null) {
            shootCart(self, cart);
            actionTimer.reset();
            return;
        }
        if (preparedRail == null || (!railPlaced && !world.getBlockState(preparedRail).isAir())) {
            preparedRail = findRailPosition(self, target);
            railPlaced = false;
        }
        if (preparedRail == null) {
            return;
        }
        if (actions.isEnabled("Place Protect")) {
            placeProtect(self, preparedRail);
        }
        if (actions.isEnabled("Place Rail") && !railPlaced && world.getBlockState(preparedRail).isAir()) {
            int slot = findSlot(self, "rail");
            if (slot >= 0) {
                if (selectSlot(self, slot)) {
                    rotateTo(self, preparedRail.center());
                    InteractionManager.getInstance().placeBlock(preparedRail, slot);
                    railPlaced = true;
                    railPlacedAt = System.currentTimeMillis();
                }
                actionTimer.reset();
            }
        }
        if (actions.isEnabled("Place Fire") && railPlaced) {
            int slot = findSlot(self, "tnt_minecart");
            if (slot < 0) {
                slot = findSlot(self, "minecart");
            }
            if (slot >= 0) {
                rotateTo(self, preparedRail.center());
                InteractionManager.getInstance().useItemOnBlock(preparedRail,
                        self.getInventory().getStack(slot), slot);
                railPlaced = false;
                preparedRail = null;
                nextCartAt = System.currentTimeMillis() + 1000L;
                actionTimer.reset();
            }
        }
    }

    private PlayerEntity findTarget(PlayerEntity self) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        if (TargetManager.current() instanceof PlayerEntity current && valid(self, current)) {
            return current;
        }
        PlayerEntity best = null;
        double bestDistance = 5.0 * 5.0;
        for (PlayerEntity candidate : world.getPlayersInRange(self.getPos(), 5.0)) {
            if (!valid(self, candidate)) {
                continue;
            }
            double distance = candidate.getPos().squaredDistanceTo(self.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean valid(PlayerEntity self, PlayerEntity target) {
        return target != self && target.isAlive() && !target.isBot()
                && !grim.game.FriendManager.isFriend(target)
                && !grim.game.TeamManager.isTeammate(target)
                && target.getPos().distanceTo(self.getPos()) <= 5.0;
    }

    private Entity findCart(World world, PlayerEntity target) {
        Entity best = null;
        double bestDistance = 4.0 * 4.0;
        for (Entity entity : world.getEntitiesInRange(target.getPos(), 4.0)) {
            String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
            if (!name.contains("minecart")) {
                continue;
            }
            double distance = entity.getPos().squaredDistanceTo(target.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private void shootCart(PlayerEntity self, Entity cart) {
        int crossbow = findSlot(self, "crossbow");
        if (crossbow < 0) {
            return;
        }
        if (!shotTimer.hasElapsed(220)) {
            return;
        }
        if (!selectSlot(self, crossbow)) {
            return;
        }
        Vec3d aim = cart.getPos().add(0.0, 0.5, 0.0);
        rotateTo(self, aim);
        InteractionManager.getInstance().useItem(self.getInventory().getStack(crossbow), crossbow);
        shotTimer.reset();
        preparedRail = null;
        railPlaced = false;
        nextCartAt = System.currentTimeMillis() + 1000L;
    }

    private BlockPos findRailPosition(PlayerEntity self, PlayerEntity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        BlockPos base = target.getBlockPos();
        Vec3d towardSelf = self.getPos().subtract(target.getPos()).normalize();
        BlockPos toward = new BlockPos((int) Math.floor(target.getPos().x + towardSelf.x),
                base.y(), (int) Math.floor(target.getPos().z + towardSelf.z));
        BlockPos[] candidates = {base, toward, base.down(), toward.down()};
        for (BlockPos candidate : candidates) {
            if (!world.getBlockState(candidate).isReplaceable()) {
                continue;
            }
            if (!world.isSolid(candidate.down())) {
                continue;
            }
            return candidate;
        }
        return null;
    }

    private void placeProtect(PlayerEntity self, BlockPos rail) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null || world.isSolid(rail.down())) {
            return;
        }
        int slot = findSlot(self, "obsidian");
        if (slot < 0) {
            slot = findSlot(self, "cobblestone");
        }
        if (slot >= 0 && selectSlot(self, slot)) {
            InteractionManager.getInstance().placeBlock(rail.down(), slot);
        }
    }

    private int findSlot(PlayerEntity self, String path) {
        if (!self.getMainHandStack().isEmpty() && self.getMainHandStack().getItemId().path().equals(path)) {
            return self.getInventory().getSelectedSlot();
        }
        for (int i = 0; i < Math.min(9, self.getInventory().getMain().size()); i++) {
            ItemStack stack = self.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItemId().path().equals(path)) {
                return i;
            }
        }
        if (!considerInventory.get()) {
            return -1;
        }
        List<ItemStack> main = self.getInventory().getMain();
        for (int i = 9; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack.isEmpty() || !stack.getItemId().path().equals(path)) {
                continue;
            }
            int hotbar = self.getInventory().getSelectedSlot();
            ItemStack displaced = self.getInventory().getStack(hotbar);
            self.getInventory().setStack(hotbar, stack);
            self.getInventory().setStack(i, displaced);
            return hotbar;
        }
        return -1;
    }

    private boolean selectSlot(PlayerEntity self, int slot) {
        if (self.getInventory().getSelectedSlot() == slot) {
            return true;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(slot);
        return true;
    }

    private void rotateTo(PlayerEntity self, Vec3d point) {
        float yaw = RotationUtil.yawTo(self.getEyePos(), point);
        float pitch = RotationUtil.pitchTo(self.getEyePos(), point);
        if (rotationMode.is("Client")) {
            self.setRotation(yaw, pitch);
        } else {
            MinecraftClient.getInstance().setRotation(yaw, pitch);
        }
    }

    private void restoreSlot() {
        PlayerEntity self = MinecraftClient.getInstance().getPlayer();
        if (self != null && previousSlot >= 0) {
            self.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }
}
