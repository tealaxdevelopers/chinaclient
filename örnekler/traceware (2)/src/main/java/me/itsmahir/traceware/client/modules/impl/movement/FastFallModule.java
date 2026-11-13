package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

@RegisterModule(name = "FastFall", description = "Falls down faster when stepping off blocks.", category = Module.Category.MOVEMENT)
public class FastFallModule extends Module {

    public ModeSetting mode = new ModeSetting("Mode", "The mode for falling down.", "Fast", new String[]{"Fast", "Strict"});
    public NumberSetting height = new NumberSetting("Height", "The maximum height to apply fast fall.", 10, 1, 20);
    public BooleanSetting noLag = new BooleanSetting("NoLag", "Reduces lagback by using less aggressive motion.", new ModeSetting.Visibility(mode, "Fast"), true);
    public BooleanSetting onlyHole = new BooleanSetting("OnlyHole", "Only applies fast fall when landing in a hole.", false);

    private final Timer lagTimer = new Timer();
    private boolean useTimer = false;

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        // Check basic conditions
        if (mc.player.isInsideWall()
                || mc.player.isTouchingWater()
                || mc.player.isInLava()
                || mc.player.isClimbing()
                || !lagTimer.hasTimeElapsed(1000)
                || mc.player.isSneaking()) {
            TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            return;
        }

        // Check if player is in cobweb
        if (mc.world.getBlockState(mc.player.getBlockPos()).getBlock() == Blocks.COBWEB) {
            TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            return;
        }

        // Fast mode
        if (mode.getValue().equalsIgnoreCase("Fast")) {
            // Get current distance to ground
            int distanceToGround = traceDown();

            // If distance is too high, don't apply fast fall
            if (distanceToGround > height.getValue().intValue()) {
                TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                return;
            }

            // OnlyHole check: If enabled, only apply fast fall when landing in a hole
            if (onlyHole.getValue()) {
                BlockPos landingPos = getLandingPosition();
                if (landingPos != null) {
                    // Check if landing position is a hole
                    HoleUtils.Hole hole = HoleUtils.getSingleHole(landingPos, distanceToGround);
                    boolean isDoubleHole = HoleUtils.getDoubleHole(landingPos, distanceToGround) != null;
                    boolean isQuadHole = HoleUtils.getQuadHole(landingPos, distanceToGround) != null;
                    
                    if (hole == null && !isDoubleHole && !isQuadHole) {
                        // Not landing in a hole, don't apply fast fall
                        TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                        return;
                    }
                }
            }

            if (mc.player.isOnGround()) {
                mc.player.setVelocity(
                    mc.player.getVelocity().x,
                    mc.player.getVelocity().y - (noLag.getValue() ? 0.62 : 1.0),
                    mc.player.getVelocity().z
                );
            }

            // Slow down horizontal movement when near ground
            if (distanceToGround != 0 && distanceToGround <= height.getValue().intValue() && trace() && mc.player.isOnGround()) {
                mc.player.setVelocity(
                    mc.player.getVelocity().x * 0.05,
                    mc.player.getVelocity().y,
                    mc.player.getVelocity().z * 0.05
                );
            }
            
            TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
        }

        // Strict mode
        if (mode.getValue().equalsIgnoreCase("Strict")) {
            // Get current distance to ground
            int distanceToGround = traceDown();

            // If distance is too high, don't apply fast fall
            if (distanceToGround > height.getValue().intValue()) {
                TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                useTimer = false;
                return;
            }

            // OnlyHole check: If enabled, only apply fast fall when landing in a hole
            if (onlyHole.getValue()) {
                BlockPos landingPos = getLandingPosition();
                if (landingPos != null) {
                    // Check if landing position is a hole
                    HoleUtils.Hole hole = HoleUtils.getSingleHole(landingPos, distanceToGround);
                    boolean isDoubleHole = HoleUtils.getDoubleHole(landingPos, distanceToGround) != null;
                    boolean isQuadHole = HoleUtils.getQuadHole(landingPos, distanceToGround) != null;
                    
                    if (hole == null && !isDoubleHole && !isQuadHole) {
                        // Not landing in a hole, don't apply fast fall
                        TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                        useTimer = false;
                        return;
                    }
                }
            }

            if (!mc.player.isOnGround()) {
                if (mc.player.getVelocity().y < 0 && useTimer) {
                    TraceWare.WORLD_MANAGER.setTimerMultiplier(2.5f);
                } else {
                    TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                    useTimer = false;
                }
            } else {
                mc.player.setVelocity(
                    mc.player.getVelocity().x,
                    -0.08,
                    mc.player.getVelocity().z
                );
                useTimer = true;
                TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            }
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;
        
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            lagTimer.reset();
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            useTimer = false;
        }
    }

    @Override
    public String getMetaData() {
        return mode.getValue();
    }

    /**
     * Traces down to find distance to ground
     */
    private int traceDown() {
        int retval = 0;
        int y = (int) Math.round(mc.player.getY()) - 1;

        for (int tracey = y; tracey >= 0; tracey--) {
            HitResult trace = mc.world.raycast(
                new net.minecraft.world.RaycastContext(
                    mc.player.getPos(),
                    new Vec3d(mc.player.getX(), tracey, mc.player.getZ()),
                    net.minecraft.world.RaycastContext.ShapeType.OUTLINE,
                    net.minecraft.world.RaycastContext.FluidHandling.NONE,
                    mc.player
                )
            );

            if (trace != null && trace.getType() == HitResult.Type.BLOCK) {
                return retval;
            }

            retval++;
        }
        return retval;
    }

    /**
     * Traces around player bounding box to check for blocks below
     */
    private boolean trace() {
        Box bbox = mc.player.getBoundingBox();
        Vec3d basepos = bbox.getCenter();

        double minX = bbox.minX;
        double minZ = bbox.minZ;
        double maxX = bbox.maxX;
        double maxZ = bbox.maxZ;

        Map<Vec3d, Vec3d> positions = new HashMap<>();

        positions.put(basepos, new Vec3d(basepos.x, basepos.y - 1, basepos.z));
        positions.put(new Vec3d(minX, basepos.y, minZ), new Vec3d(minX, basepos.y - 1, minZ));
        positions.put(new Vec3d(maxX, basepos.y, minZ), new Vec3d(maxX, basepos.y - 1, minZ));
        positions.put(new Vec3d(minX, basepos.y, maxZ), new Vec3d(minX, basepos.y - 1, maxZ));
        positions.put(new Vec3d(maxX, basepos.y, maxZ), new Vec3d(maxX, basepos.y - 1, maxZ));

        for (Vec3d key : positions.keySet()) {
            HitResult result = mc.world.raycast(
                new net.minecraft.world.RaycastContext(
                    key,
                    positions.get(key),
                    net.minecraft.world.RaycastContext.ShapeType.OUTLINE,
                    net.minecraft.world.RaycastContext.FluidHandling.ANY,
                    mc.player
                )
            );

            if (result != null && result.getType() == HitResult.Type.BLOCK) {
                return false;
            }
        }

        BlockPos blockPos = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 1, mc.player.getZ());
        return mc.world.getBlockState(blockPos).getBlock() == Blocks.AIR;
    }

    /**
     * Gets the position where the player will land
     */
    private BlockPos getLandingPosition() {
        // Trace down from player position to find where they will land
        for (int y = (int) Math.round(mc.player.getY()) - 1; y >= 0; y--) {
            BlockPos checkPos = BlockPos.ofFloored(mc.player.getX(), y, mc.player.getZ());
            
            // If we hit a solid block, the landing position is above it
            if (!mc.world.getBlockState(checkPos).isReplaceable()) {
                return checkPos.up();
            }
        }
        
        return null;
    }
}