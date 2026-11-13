 












package grim.modules.combat;

import grim.game.BlockPos;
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

public final class CartAssist extends Module {
    
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final SliderSetting slot = new SliderSetting("Slot", 1.0, 1.0, 9.0, 1.0);
    private final ModeSetting returnTo = new ModeSetting("Return To", "Bow", "Bow", "Slot");
    private final MultiKeybindSetting actions = new MultiKeybindSetting("Actions", "Place Rail", "Place Minecart");

    private final Timer actionTimer = new Timer();
    private final Timer swapTimer = new Timer();
    private BlockPos currentRail;
    private long railTime;
    private boolean railPlaced;
    private int previousSlot = -1;
    private int bowSlot = -1;
    private long nextCartAt;

    public CartAssist() {
        super("Cart Assist", "Automatically performs insta-cart attacks", Category.COMBAT);
        registerSettings(rotations, rotationMode, horizontalSpeed, resetThreshold, considerInventory, resetAfterTicks,
                smoothMode, verticalSpeed, movementCorrection, slot, returnTo, actions);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        currentRail = null;
        railPlaced = false;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        currentRail = null;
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
        PlayerEntity self = client.getPlayer();
        World world = client.getWorld();
        if (self == null || world == null) {
            return;
        }
        PlayerEntity target = findTarget(self);
        if (target == null) {
            currentRail = null;
            railPlaced = false;
            return;
        }
        rememberBow(self);
        if (railPlaced && (System.currentTimeMillis() - railTime > 1500L || currentRail == null)) {
            railPlaced = false;
            currentRail = null;
        }
        if (railPlaced && currentRail != null && actions.isEnabled("Place Minecart")
                && placeMinecart(self, currentRail)) {
            actionTimer.reset();
            finish();
            return;
        }
        if (actions.isEnabled("Place Rail") && !railPlaced) {
            currentRail = findRailPosition(self, target);
            if (currentRail == null) {
                return;
            }
            rotateTo(self, currentRail.center());
            int railSlot = findConfiguredOrItem(self, "rail");
            if (railSlot >= 0 && selectSlot(self, railSlot)) {
                InteractionManager.getInstance().placeBlock(currentRail, railSlot);
                railTime = System.currentTimeMillis();
                railPlaced = true;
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

    private BlockPos findRailPosition(PlayerEntity self, PlayerEntity target) {
        World world = MinecraftClient.getInstance().getWorld();
        if (world == null) {
            return null;
        }
        BlockPos base = target.getBlockPos();
        Vec3d towardSelf = self.getPos().subtract(target.getPos()).normalize();
        BlockPos toward = new BlockPos((int) Math.floor(target.getPos().x + towardSelf.x),
                base.y(), (int) Math.floor(target.getPos().z + towardSelf.z));
        for (BlockPos candidate : new BlockPos[]{toward, base, base.down(), toward.down()}) {
            if (world.getBlockState(candidate).isReplaceable() && world.isSolid(candidate.down())) {
                return candidate;
            }
        }
        return null;
    }

    private boolean placeMinecart(PlayerEntity self, BlockPos rail) {
        int cartSlot = findConfiguredOrItem(self, "tnt_minecart");
        if (cartSlot < 0) {
            cartSlot = findConfiguredOrItem(self, "minecart");
        }
        if (cartSlot < 0) {
            return false;
        }
        if (!selectSlot(self, cartSlot)) {
            return false;
        }
        rotateTo(self, rail.center());
        ItemStack stack = self.getInventory().getStack(cartSlot);
        return InteractionManager.getInstance().useItemOnBlock(rail, stack, cartSlot);
    }

    private void finish() {
        currentRail = null;
        railPlaced = false;
        nextCartAt = System.currentTimeMillis() + 1200L;
        if (returnTo.is("Bow") && bowSlot >= 0) {
            previousSlot = bowSlot;
        } else {
            previousSlot = (int) slot.get() - 1;
        }
        restoreSlot();
    }

    private void rememberBow(PlayerEntity self) {
        if (bowSlot >= 0) {
            return;
        }
        for (int i = 0; i < Math.min(9, self.getInventory().getMain().size()); i++) {
            ItemStack stack = self.getInventory().getStack(i);
            if (!stack.isEmpty() && (stack.isBow() || stack.isCrossbow())) {
                bowSlot = i;
                return;
            }
        }
    }

    private int findConfiguredOrItem(PlayerEntity self, String path) {
        int configured = (int) slot.get() - 1;
        if (configured >= 0 && configured < 9) {
            ItemStack stack = self.getInventory().getStack(configured);
            if (!stack.isEmpty() && stack.getItemId().path().equals(path)) {
                return configured;
            }
        }
        int hotbar = self.getInventory().findHotbarSlot(path);
        if (hotbar >= 0) {
            return hotbar;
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
            int target = configured >= 0 && configured < 9 ? configured : self.getInventory().getSelectedSlot();
            ItemStack displaced = self.getInventory().getStack(target);
            self.getInventory().setStack(target, stack);
            self.getInventory().setStack(i, displaced);
            return target;
        }
        return -1;
    }

    private boolean selectSlot(PlayerEntity self, int target) {
        if (self.getInventory().getSelectedSlot() == target) {
            return true;
        }
        if (!swapTimer.hasElapsed(50)) {
            return false;
        }
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(target);
        swapTimer.reset();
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
