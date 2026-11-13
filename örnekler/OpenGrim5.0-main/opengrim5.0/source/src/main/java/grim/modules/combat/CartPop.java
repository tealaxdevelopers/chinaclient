 













package grim.modules.combat;

import grim.game.BlockPos;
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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CartPop extends Module {
    
    private final SliderSetting range = new SliderSetting("Range", 5.0, 2.0, 8.0, 0.1);
    private final BoolSetting placeProtect = new BoolSetting("Place Protect", true);
    private final SliderSetting cartDistance = new SliderSetting("Cart Distance", 2.0, 1.0, 3.0, 0.1);
    private final GroupSetting rotations = new GroupSetting("Rotations");
    private final ModeSetting rotationMode = new ModeSetting(this.rotations, "Rotation Mode", "Silent", "Silent", "Client");
    private final RangeSetting horizontalSpeed = new RangeSetting(this.rotations, "Horizontal Speed", 0.0, 180.0, 0.1);
    private final SliderSetting resetThreshold = new SliderSetting(this.rotations, "Reset Threshold", 2.0, 1.0, 180.0, 0.1);
    private final BoolSetting considerInventory = new BoolSetting(this.rotations, "Consider Inventory", false);
    private final SliderSetting resetAfterTicks = new SliderSetting(this.rotations, "Reset After Ticks", 2.0, 1.0, 30.0, 1.0);
    private final ModeSetting smoothMode = new ModeSetting(this.rotations, "Smooth Mode", "Linear", "Linear", "Smooth", "Eased", "Orbit", "Latch", "Learned");
    private final RangeSetting verticalSpeed = new RangeSetting(this.rotations, "Vertical Speed", 0.0, 180.0, 0.1);
    private final ModeSetting movementCorrection = new ModeSetting(this.rotations, "Movement Correction", "Silent", "None", "Focused", "Silent");
    private final BoolSetting ignoreFriends = new BoolSetting("Ignore Friends", true);

    private final Map<UUID, Float> lastHealth = new HashMap<>();
    private final Map<UUID, Float> lastAbsorption = new HashMap<>();
    private final Map<UUID, Pop> pops = new HashMap<>();
    private final Timer actionTimer = new Timer();
    private int previousSlot = -1;

    public CartPop() {
        super("Cart Pop", "Automatically carts enemies after they pop a totem", Category.COMBAT);
        registerSettings(range, placeProtect, cartDistance, rotations, rotationMode, horizontalSpeed, resetThreshold,
                considerInventory, resetAfterTicks, smoothMode, verticalSpeed, movementCorrection, ignoreFriends);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        restoreSlot();
        pops.clear();
        lastHealth.clear();
        lastAbsorption.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        restoreSlot();
        pops.clear();
        lastHealth.clear();
        lastAbsorption.clear();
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
        trackPops(self, world);
        if (!actionTimer.hasElapsed(120)) {
            return;
        }
        Iterator<Map.Entry<UUID, Pop>> iterator = pops.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Pop> entry = iterator.next();
            Pop pop = entry.getValue();
            if (System.currentTimeMillis() - pop.time > 1600L) {
                iterator.remove();
                continue;
            }
            if (placeCart(self, world, pop.position)) {
                iterator.remove();
                actionTimer.reset();
                break;
            }
        }
    }

    private void trackPops(PlayerEntity self, World world) {
        long now = System.currentTimeMillis();
        for (PlayerEntity player : world.getPlayersInRange(self.getPos(), range.get())) {
            if (player == self || !player.isAlive() || player.isBot()) {
                continue;
            }
            if (ignoreFriends.get() && (FriendManager.isFriend(player) || grim.game.TeamManager.isTeammate(player))) {
                continue;
            }
            UUID id = player.getUuid();
            float health = player.getHealth();
            float absorption = player.getAbsorption();
            Float previousHealth = lastHealth.get(id);
            Float previousAbsorption = lastAbsorption.get(id);
            boolean popped = previousAbsorption != null && previousAbsorption > absorption + 0.5f
                    && health <= 12.0f
                    || previousHealth != null && previousHealth <= 8.0f && health >= previousHealth + 4.0f;
            if (popped) {
                pops.put(id, new Pop(player.getPos(), now));
            }
            lastHealth.put(id, health);
            lastAbsorption.put(id, absorption);
        }
    }

    private boolean placeCart(PlayerEntity self, World world, Vec3d targetPos) {
        BlockPos cartPos = findCartPosition(self, world, targetPos);
        if (cartPos == null) {
            return false;
        }
        if (placeProtect.get() && !world.isSolid(cartPos.down())) {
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
            return false;
        }
        rotateTo(self, cartPos.center());
        InteractionManager.getInstance().placeBlock(cartPos, railSlot);
        int cartSlot = findSlot(self, "tnt_minecart");
        if (cartSlot < 0) {
            cartSlot = findSlot(self, "minecart");
        }
        if (cartSlot < 0 || !selectSlot(self, cartSlot)) {
            return false;
        }
        InteractionManager.getInstance().useItemOnBlock(cartPos, self.getInventory().getStack(cartSlot), cartSlot);
        return true;
    }

    private BlockPos findCartPosition(PlayerEntity self, World world, Vec3d targetPos) {
        Vec3d direction = self.getPos().subtract(targetPos).normalize();
        double distance = cartDistance.get();
        BlockPos preferred = new BlockPos(
                (int) Math.floor(targetPos.x + direction.x * distance),
                (int) Math.floor(targetPos.y),
                (int) Math.floor(targetPos.z + direction.z * distance));
        BlockPos base = new BlockPos((int) Math.floor(targetPos.x), (int) Math.floor(targetPos.y),
                (int) Math.floor(targetPos.z));
        for (BlockPos candidate : new BlockPos[]{preferred, base, base.down()}) {
            if (!world.getBlockState(candidate).isReplaceable()) {
                continue;
            }
            if (world.isSolid(candidate.down()) || placeProtect.get()) {
                return candidate;
            }
        }
        return null;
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

    private record Pop(Vec3d position, long time) {
    }
}
