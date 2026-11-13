package me.itsmahir.traceware.client.modules.impl.combat;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerJumpEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerUpdateEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.components.RangeComponent;
import me.itsmahir.traceware.client.modules.impl.movement.HitboxShiftModule;
import me.itsmahir.traceware.client.modules.impl.movement.SpeedModule;
import me.itsmahir.traceware.client.modules.impl.movement.StepModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.minecraft.InventoryUtils;
import me.itsmahir.traceware.api.utils.minecraft.PositionUtils;
import me.itsmahir.traceware.api.utils.minecraft.WorldUtils;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RegisterModule(name = "FeetTrap", description = "Automatically places blocks at your feet to prevent crystal damage.", category = Module.Category.COMBAT)
public class FeetTrapModule extends Module {

    public ModeSetting autoSwitch = new ModeSetting("Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", InventoryUtils.SWITCH_MODES);
    public ModeSetting timing = new ModeSetting("Timing", "The timing that will be used in replacing broken surround blocks.", "Sequential", new String[]{"Vanilla", "Sequential"});
    public NumberSetting limit = new NumberSetting("Limit", "The maximum number of blocks that can be placed each group.", 4, 1, 20);
    public NumberSetting delay = new NumberSetting("Delay", "The delay in ticks between each group of placements.", 0, 0, 20);
    public BooleanSetting await = new BooleanSetting("Await", "Waits for blocks to be registered by the client before placing on them.", false);
    public ModeSetting rotate = new ModeSetting("Rotate", "The rotation mode that will be used when placing.", "Packet", new String[]{"None", "Normal", "Packet"});
    public BooleanSetting strictDirection = new BooleanSetting("StrictDirection", "Only places using directions that face you.", false);
    public BooleanSetting crystalDestruction = new BooleanSetting("CrystalDestruction", "Destroys any crystals that interfere with block placement.", true);
    public BooleanSetting center = new BooleanSetting("Center", "Puts you in the center of the block when you surround.", false);
    public BooleanSetting floor = new BooleanSetting("Floor", "Places blocks under your feet as well.", true);
    public BooleanSetting extension = new BooleanSetting("Extension", "Extends the surround if there are entities obstructing block placement.", true);
    public BooleanSetting whileEating = new BooleanSetting("WhileEating", "Places blocks normally while eating.", true);

    public BooleanSetting selfDisable = new BooleanSetting("SelfDisable", "Toggles off the module once it is finished with placing.", false);
    public BooleanSetting jumpDisable = new BooleanSetting("JumpDisable", "Toggles off the module whenever your Y level changes.", true);
    public BooleanSetting itemDisable = new BooleanSetting("ItemDisable", "Toggles off the module whenever you run out of items to place with.", true);

    public BooleanSetting stepToggle = new BooleanSetting("StepToggle", "Toggles the step module when you surround.", false);
    public BooleanSetting speedToggle = new BooleanSetting("SpeedToggle", "Toggles the speed module when you surround.", false);

    public BooleanSetting render = new BooleanSetting("Render", "Whether or not to render the place position.", true);
    public BooleanSetting debugRender = new BooleanSetting("DebugRender", "Renders visual debug information for placements.", false);

    private Set<BlockPos> targetPositions = new HashSet<>();
    private BlockPos lastPosition = null;
    
    // Debug render data
    private final List<DebugRenderData> debugRenderList = new ArrayList<>();

    private int ticks = 0;
    private int blocksPlaced = 0;
    
    private static class DebugRenderData {
        BlockPos rotatePos;
        BlockPos interactPos;
        Vec3d raytraceStart;
        Vec3d raytraceEnd;
        long timestamp;
        
        DebugRenderData(BlockPos rotatePos, BlockPos interactPos, Vec3d raytraceStart, Vec3d raytraceEnd) {
            this.rotatePos = rotatePos;
            this.interactPos = interactPos;
            this.raytraceStart = raytraceStart;
            this.raytraceEnd = raytraceEnd;
            this.timestamp = System.currentTimeMillis();
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 2000; // 2 seconds
        }
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) return;
        lastPosition = PositionUtils.getFlooredPosition(mc.player);

        if(stepToggle.getValue() && TraceWare.MODULE_MANAGER.getModule(StepModule.class).isToggled()) TraceWare.MODULE_MANAGER.getModule(StepModule.class).setToggled(false);
        if(speedToggle.getValue() && TraceWare.MODULE_MANAGER.getModule(SpeedModule.class).isToggled()) TraceWare.MODULE_MANAGER.getModule(SpeedModule.class).setToggled(false);
        if(center.getValue()) mc.player.setPosition(lastPosition.getX() + 0.5, lastPosition.getY(), lastPosition.getZ() + 0.5);
    }

    @SubscribeEvent
    public void onPlayerJump(PlayerJumpEvent event) {
        if (jumpDisable.getValue()) {
            setToggled(false);
        }
    }

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (jumpDisable.getValue() && (mc.player.fallDistance > 2.0f || ((TraceWare.MODULE_MANAGER.getModule(StepModule.class).isToggled() || TraceWare.MODULE_MANAGER.getModule(SpeedModule.class).isToggled()) && (lastPosition == null || lastPosition.getY() != PositionUtils.getFlooredPosition(mc.player).getY())))) {
            setToggled(false);
            return;
        }

        if (!whileEating.getValue() && mc.player.isUsingItem()) return;
        blocksPlaced = 0;

        if (ticks < delay.getValue().intValue()) {
            ticks++;
            return;
        }

        if (autoSwitch.getValue().equalsIgnoreCase("None") && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) {
            if (itemDisable.getValue()) {
                TraceWare.CHAT_MANAGER.tagged("You are currently not holding any blocks.", getName());
                setToggled(false);
            }

            targetPositions.clear();
            return;
        }

        int slot = InventoryUtils.findHardestBlock(0, 8);
        int previousSlot = mc.player.getInventory().selectedSlot;

        if (slot == -1) {
            if (itemDisable.getValue()) {
                TraceWare.CHAT_MANAGER.tagged("No blocks could be found in your hotbar.", getName());
                setToggled(false);
            }

            targetPositions.clear();
            return;
        }

        targetPositions = HoleUtils.getFeetPositions(mc.player, extension.getValue(), floor.getValue(), false);

        HitboxShiftModule module = TraceWare.MODULE_MANAGER.getModule(HitboxShiftModule.class);
        double rangeSq = MathHelper.square(RangeComponent.getRange());
        double wallsRangeSq = MathHelper.square(RangeComponent.getWallsRange());

        List<BlockPos> positions = targetPositions.stream().filter(position -> {
            double distSq = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(position));
            if (distSq > rangeSq) return false;
            if (!WorldUtils.canSee(position) && distSq > wallsRangeSq) return false;
            return WorldUtils.isPlaceable(position, module.isToggled() && !module.close.getValue());
        }).toList();

        if (positions.isEmpty()) {
            if (selfDisable.getValue()) setToggled(false);
            return;
        }

        InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);

        List<BlockPos> placedPositions = new ArrayList<>();
        for (BlockPos position : positions) {
            if (blocksPlaced >= limit.getValue().intValue()) break;

            Direction direction = WorldUtils.getDirection(position, placedPositions, strictDirection.getValue());
            if (direction == null) {
                BlockPos supportPosition = position.add(0, -1, 0);
                if (!WorldUtils.isPlaceable(supportPosition)) continue;

                Direction supportDirection = WorldUtils.getDirection(supportPosition, placedPositions, strictDirection.getValue());
                if (supportDirection == null) continue;

                WorldUtils.placeBlockWithDebug(supportPosition, supportDirection, Hand.MAIN_HAND, null, this, rotate.getValue(), crystalDestruction.getValue(), render.getValue(), true, debugData -> {
                    if (debugRender.getValue()) {
                        debugRenderList.add(new DebugRenderData(debugData.rotateTarget, debugData.interactTarget, debugData.raytraceStart, debugData.raytraceEnd));
                    }
                });
                placedPositions.add(supportPosition);
                blocksPlaced++;

                if (blocksPlaced >= limit.getValue().intValue()) break;
                if (await.getValue()) continue;

                direction = WorldUtils.getDirection(position, placedPositions, strictDirection.getValue());
                if (direction == null) continue;
            }

            WorldUtils.placeBlockWithDebug(position, direction, Hand.MAIN_HAND, null, this, rotate.getValue(), crystalDestruction.getValue(), render.getValue(), true, debugData -> {
                if (debugRender.getValue()) {
                    debugRenderList.add(new DebugRenderData(debugData.rotateTarget, debugData.interactTarget, debugData.raytraceStart, debugData.raytraceEnd));
                }
            });
            placedPositions.add(position);
            blocksPlaced++;
        }

        InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);

        ticks = 0;
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!timing.getValue().equalsIgnoreCase("Sequential"))
            return;

        if (event.getPacket() instanceof EntitySpawnS2CPacket packet && packet.getEntityType().equals(EntityType.END_CRYSTAL)) {
            EndCrystalEntity crystal = new EndCrystalEntity(mc.world, packet.getX(), packet.getY(), packet.getZ());

            for (BlockPos position : targetPositions) {
                if (new Box(position).intersects(crystal.getBoundingBox()) && targetPositions.contains(position)) {

                    if (blocksPlaced > limit.getValue().intValue()) return;
                    if (!whileEating.getValue() && mc.player.isUsingItem()) return;

                    int slot = InventoryUtils.findHardestBlock(0, autoSwitch.getValue().equalsIgnoreCase("AltSwap") || autoSwitch.getValue().equalsIgnoreCase("AltPickup") ? 35 : 8);
                    int previousSlot = mc.player.getInventory().selectedSlot;

                    if (slot == -1) return;

                    Direction direction = WorldUtils.getDirection(position, strictDirection.getValue());
                    if (direction == null) return;

                    InventoryUtils.switchSlot(autoSwitch.getValue(), slot, previousSlot);

                    WorldUtils.placeBlockWithDebug(position, direction, Hand.MAIN_HAND, () -> {
                        mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
                        mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                    }, this, rotate.getValue(), false, render.getValue(), true, debugData -> {
                        if (debugRender.getValue()) {
                            debugRenderList.add(new DebugRenderData(debugData.rotateTarget, debugData.interactTarget, debugData.raytraceStart, debugData.raytraceEnd));
                        }
                    });
                    blocksPlaced++;

                    InventoryUtils.switchBack(autoSwitch.getValue(), slot, previousSlot);

                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public void onDisable() {
        lastPosition = null;
        targetPositions.clear();
        debugRenderList.clear();

        ticks = 0;
        blocksPlaced = 0;
        
        // Clear virtual blocks when module is disabled
        if (TraceWare.VIRTUAL_BLOCK_MANAGER != null) {
            TraceWare.VIRTUAL_BLOCK_MANAGER.clear();
        }
    }
    
    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (!debugRender.getValue()) return;
        if (mc.player == null || mc.world == null) return;
        
        // Remove expired debug data
        debugRenderList.removeIf(DebugRenderData::isExpired);
        
        // Render debug visualization
        for (DebugRenderData data : debugRenderList) {
            // Blue box for rotation target position
            if (data.rotatePos != null) {
                Box rotateBox = new Box(data.rotatePos);
                Renderer3D.renderBoxOutline(event.getMatrices(), rotateBox, new Color(0, 100, 255, 200));
            }
            
            // Green box for interact position
            if (data.interactPos != null) {
                Box interactBox = new Box(data.interactPos);
                Renderer3D.renderBoxOutline(event.getMatrices(), interactBox, new Color(0, 255, 0, 200));
            }
            
            // Red line for raytrace (from player eye to target)
            if (data.raytraceStart != null && data.raytraceEnd != null) {
                Renderer3D.renderLine(event.getMatrices(), data.raytraceStart, data.raytraceEnd, new Color(255, 0, 0, 200));
            }
        }
    }

    @Override
    public String getMetaData() {
        return String.valueOf(targetPositions.size());
    }
}