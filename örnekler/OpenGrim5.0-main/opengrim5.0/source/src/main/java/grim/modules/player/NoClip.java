 












package grim.modules.player;

import grim.event.BlockUpdateEvent;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Entity;
import grim.game.InteractionManager;
import grim.game.ItemStack;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.game.World;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Vec3d;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.MultiSelectSetting;
import grim.util.RotationUtil;
import grim.util.Timer;

import java.util.Locale;
import java.util.Set;

public final class NoClip extends Module {
    
    private final GroupSetting entities = new GroupSetting("Entities");
    private final MultiSelectSetting allowedItems = new MultiSelectSetting(this.entities, "Allowed Items", "minecraft:stone", "minecraft:granite", "minecraft:polished_granite", "minecraft:diorite", "minecraft:polished_diorite", "minecraft:andesite", "minecraft:polished_andesite", "minecraft:deepslate", "minecraft:cobbled_deepslate", "minecraft:polished_deepslate", "minecraft:calcite", "minecraft:tuff", "minecraft:tuff_slab", "minecraft:tuff_stairs", "minecraft:tuff_wall", "minecraft:chiseled_tuff", "minecraft:polished_tuff", "minecraft:polished_tuff_slab", "minecraft:polished_tuff_stairs", "minecraft:polished_tuff_wall");
    private final GroupSetting blocks = new GroupSetting("Blocks");
    private final ModeSetting ignore = new ModeSetting(this.blocks, "Ignore", "All", "All", "Specified");
    private final MultiKeybindSetting workOn = new MultiKeybindSetting(this.blocks, "Work On", "Place", "Break");
    private final MultiSelectSetting blocksBlocks = new MultiSelectSetting(this.blocks, "Blocks", "minecraft:cobweb");

    private static final double REACH = 5.0;
    private static final Set<String> PROTECTED = Set.of(
            "bedrock", "barrier", "command_block", "chain_command_block", "repeating_command_block",
            "structure_block", "structure_void", "jigsaw", "end_portal", "end_portal_frame",
            "end_gateway", "nether_portal", "reinforced_deepslate");

    private final Timer breakTimer = new Timer();
    private final Timer placeTimer = new Timer();
    private BlockPos currentTarget;

    public NoClip() {
        super("No Clip", "Allows targeting through selected entities and blocks", Category.PLAYER);
        registerSettings(entities, allowedItems, blocks, ignore, workOn, blocksBlocks);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stopBreaking();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        stopBreaking();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.getPlayer();
        World world = client.getWorld();
        if (player == null || world == null || client.getCurrentScreen() != null) {
            stopBreaking();
            return;
        }
        BlockPos target = findPierceTarget(player, world);
        if (target == null) {
            stopBreaking();
            return;
        }
        BlockState state = world.getBlockState(target);
        if (state.isReplaceable()) {
            if (!workOn.isEnabled("Place") || !placeTimer.hasElapsed(100)) {
                return;
            }
            int slot = findPlaceSlot(player);
            if (slot < 0) {
                return;
            }
            placeTimer.reset();
            InteractionManager.getInstance().placeBlock(target, slot);
            return;
        }
        if (!workOn.isEnabled("Break") || isProtected(state)) {
            return;
        }
        if (!target.equals(currentTarget)) {
            stopBreaking();
            currentTarget = target;
            InteractionManager.getInstance().startBreaking(target);
        }
        if (breakTimer.hasElapsed(100)) {
            InteractionManager.getInstance().breakBlock(target);
            breakTimer.reset();
        }
    }

    @Override
    public void onBlockUpdate(BlockUpdateEvent event) {
        if (!isEnabled() || event == null || currentTarget == null) {
            return;
        }
        if (currentTarget.equals(event.getPos()) && event.getState().isAir()) {
            currentTarget = null;
        }
    }

     
    public boolean shouldIgnoreEntity(Entity entity) {
        if (!isEnabled() || entity == null) {
            return false;
        }
        if (entity instanceof PlayerEntity player) {
            ItemStack held = player.getMainHandStack();
            if (held.isEmpty()) {
                return false;
            }
            String path = normalize(held.getItemId().path());
            for (String allowed : allowedItems.getSelected()) {
                if (normalize(allowed).equals(path)) {
                    return true;
                }
            }
            return false;
        }
        return !entity.isLiving();
    }

    public boolean ignoresBlock(BlockState state) {
        if (state == null || state.isAir() || !ignore.is("Specified")) {
            return false;
        }
        String path = normalize(state.getBlock().getPath());
        for (String selected : blocksBlocks.getSelected()) {
            if (normalize(selected).equals(path)) {
                return true;
            }
        }
        return false;
    }

    public BlockPos getCurrentTarget() {
        return currentTarget;
    }

    private BlockPos findPierceTarget(PlayerEntity player, World world) {
        Vec3d eye = player.getEyePos();
        Vec3d direction = RotationUtil.lookVector(player.getYaw(), player.getPitch()).normalize();
        boolean pierced = false;
        BlockPos placeCandidate = null;
        BlockPos previous = null;
        for (double distance = 0.3; distance <= REACH; distance += 0.15) {
            BlockPos pos = new BlockPos(
                    (int) Math.floor(eye.x + direction.x * distance),
                    (int) Math.floor(eye.y + direction.y * distance),
                    (int) Math.floor(eye.z + direction.z * distance));
            if (pos.equals(previous)) {
                continue;
            }
            previous = pos;
            BlockState state = world.getBlockState(pos);
            if (state.isReplaceable()) {
                if (pierced && placeCandidate == null) {
                    placeCandidate = pos;
                }
                continue;
            }
            if (ignoresBlock(state)) {
                pierced = true;
                continue;
            }
            if (pierced) {
                return pos;
            }
            if (ignore.is("All")) {
                pierced = true;
                continue;
            }
            return null;
        }
        return placeCandidate;
    }

    private int findPlaceSlot(PlayerEntity player) {
        if (player.getMainHandStack().isBlockItem()) {
            return player.getInventory().getSelectedSlot();
        }
        for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getStack(slot).isBlockItem()) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isProtected(BlockState state) {
        String path = state.getBlock().getPath().toLowerCase(Locale.ROOT);
        return PROTECTED.contains(path) || state.isLiquid();
    }

    private String normalize(String identifier) {
        if (identifier == null) {
            return "";
        }
        String value = identifier.toLowerCase(Locale.ROOT);
        int colon = value.indexOf(':');
        return colon >= 0 ? value.substring(colon + 1) : value;
    }

    private void stopBreaking() {
        if (currentTarget != null) {
            InteractionManager.getInstance().stopBreaking(currentTarget);
            currentTarget = null;
        }
    }
}
