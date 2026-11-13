 













package grim.modules.combat;

import grim.game.BlockPos;
import grim.game.Entity;
import grim.game.FriendManager;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CartPearlCatch extends Module {
    
    private final SliderSetting cartDistance = new SliderSetting("Cart Distance", 2.0, 1.0, 3.0, 0.1);
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);
    private final ModeSetting mode = new ModeSetting("Mode", "Auto X-Bow", "Auto X-Bow", "Cart Assist");
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final BoolSetting placeProtect = new BoolSetting("Place Protect", true);

    private final Timer actionTimer = new Timer();
    private final Timer shotTimer = new Timer();
    private final Map<BlockPos, Long> placed = new HashMap<>();
    private BlockPos lastCart;
    private int previousSlot = -1;

    public CartPearlCatch() {
        super("Cart Pearl Catch", "Places TNT carts where enemy pearls land", Category.COMBAT);
        registerSettings(cartDistance, ignoreFriends, mode, rotations, rotationMode, horizontalSpeed, resetThreshold,
                considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, placeProtect);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        placed.clear();
        lastCart = null;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        placed.clear();
        lastCart = null;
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
        placed.entrySet().removeIf(entry -> System.currentTimeMillis() - entry.getValue() > 2500L);
        if (mode.is("Auto X-Bow") && lastCart != null && shotTimer.hasElapsed(250)) {
            shootCart(self);
        }
        if (!actionTimer.hasElapsed(150)) {
            return;
        }
        Entity pearl = findPearl(world, self);
        if (pearl == null) {
            return;
        }
        BlockPos landing = predictLanding(world, pearl);
        if (landing == null || placed.containsKey(landing)) {
            return;
        }
        BlockPos cartPos = offsetTowardPlayer(self, landing);
        if (!world.getBlockState(cartPos).isReplaceable()) {
            cartPos = landing;
        }
        if (!world.getBlockState(cartPos).isReplaceable() || placed.containsKey(cartPos)) {
            return;
        }
        if (ignoreFriends.get() && friendNear(world, cartPos)) {
            return;
        }
        if (!world.isSolid(cartPos.down())) {
            if (!placeProtect.get()) {
                return;
            }
            int protect = findSlot(self, "obsidian");
            if (protect < 0) {
                protect = findSlot(self, "cobblestone");
            }
            if (protect >= 0 && selectSlot(self, protect)) {
                InteractionManager.getInstance().placeBlock(cartPos.down(), protect);
            }
        }
        int railSlot = findSlot(self, "rail");
        if (railSlot < 0 || !selectSlot(self, railSlot)) {
            return;
        }
        rotateTo(self, cartPos.center());
        InteractionManager.getInstance().placeBlock(cartPos, railSlot);
        int cartSlot = findSlot(self, "tnt_minecart");
        if (cartSlot < 0) {
            cartSlot = findSlot(self, "minecart");
        }
        if (cartSlot >= 0 && selectSlot(self, cartSlot)) {
            InteractionManager.getInstance().useItemOnBlock(cartPos,
                    self.getInventory().getStack(cartSlot), cartSlot);
            placed.put(cartPos, System.currentTimeMillis());
            lastCart = cartPos;
            actionTimer.reset();
        }
    }

    private Entity findPearl(World world, PlayerEntity self) {
        Entity best = null;
        double bestDistance = 24.0 * 24.0;
        for (Entity entity : world.getEntitiesInRange(self.getPos(), 24.0)) {
            String name = entity.getName() == null ? "" : entity.getName().toLowerCase(Locale.ROOT);
            if (!name.contains("pearl")) {
                continue;
            }
            double distance = entity.getPos().squaredDistanceTo(self.getPos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private BlockPos predictLanding(World world, Entity pearl) {
        Vec3d position = pearl.getPos();
        Vec3d velocity = pearl.getVelocity();
        double vx = velocity.x;
        double vy = velocity.y;
        double vz = velocity.z;
        for (int tick = 0; tick < 80; tick++) {
            double nx = position.x + vx;
            double ny = position.y + vy;
            double nz = position.z + vz;
            vy -= 0.03;
            vx *= 0.99;
            vz *= 0.99;
            position = new Vec3d(nx, ny, nz);
            BlockPos below = new BlockPos((int) Math.floor(nx), (int) Math.floor(ny) - 1,
                    (int) Math.floor(nz));
            BlockPos inside = new BlockPos((int) Math.floor(nx), (int) Math.floor(ny),
                    (int) Math.floor(nz));
            if (world.getBlockState(inside).isSolid()) {
                return new BlockPos(inside.x(), inside.y() + 1, inside.z());
            }
            if (world.getBlockState(below).isSolid()) {
                return new BlockPos(below.x(), below.y() + 1, below.z());
            }
            if (ny < -64.0) {
                return null;
            }
        }
        return position.y > -64.0
                ? new BlockPos((int) Math.floor(position.x), (int) Math.floor(position.y), (int) Math.floor(position.z))
                : null;
    }

    private BlockPos offsetTowardPlayer(PlayerEntity self, BlockPos landing) {
        Vec3d direction = self.getPos().subtract(landing.center()).normalize();
        double distance = cartDistance.get();
        return new BlockPos(
                (int) Math.floor(landing.center().x + direction.x * distance),
                landing.y(),
                (int) Math.floor(landing.center().z + direction.z * distance));
    }

    private boolean friendNear(World world, BlockPos pos) {
        for (PlayerEntity player : world.getPlayersInRange(pos.center(), 3.0)) {
            if (FriendManager.isFriend(player)) {
                return true;
            }
        }
        return false;
    }
    private void shootCart(PlayerEntity self) {
        int crossbow = findSlot(self, "crossbow");
        if (crossbow < 0 || !selectSlot(self, crossbow) || lastCart == null) {
            return;
        }
        rotateTo(self, lastCart.center());
        InteractionManager.getInstance().useItem(self.getInventory().getStack(crossbow), crossbow);
        shotTimer.reset();
        lastCart = null;
    }

    private int findSlot(PlayerEntity self, String path) {
        if (!self.getMainHandStack().isEmpty() && self.getMainHandStack().getItemId().path().equals(path)) {
            return self.getInventory().getSelectedSlot();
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
            int target = self.getInventory().getSelectedSlot();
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
        if (previousSlot < 0) {
            previousSlot = self.getInventory().getSelectedSlot();
        }
        self.getInventory().setSelectedSlot(target);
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
