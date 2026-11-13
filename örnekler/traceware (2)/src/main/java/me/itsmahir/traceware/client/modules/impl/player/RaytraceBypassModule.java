package me.itsmahir.traceware.client.modules.impl.player;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketSendEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.rotations.RotationUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * RaytraceBypass - Bypasses NCP (NoCheatPlus) raytrace checks for block interactions
 * NOTE: Patched in newer NCP versions
 */
@RegisterModule(name = "RaytraceBypass", description = "Bypasses NCP raytrace checks", category = Module.Category.PLAYER)
public class RaytraceBypassModule extends Module {
    
    // Offset vectors for brute-force (decoded from original Float.intBitsToFloat values)
    private static final Vec2f[] OFFSET_VECTORS = {
        new Vec2f(-1.0f, 1.0f), new Vec2f(0.0f, 1.0f), new Vec2f(1.0f, 1.0f),
        new Vec2f(-1.0f, 0.0f), new Vec2f(1.0f, 0.0f), new Vec2f(-1.0f, 0.0f),
        new Vec2f(0.0f, 0.0f), new Vec2f(1.0f, 0.0f)
    };
    
    // Settings
    private final BooleanSetting always = new BooleanSetting("Always", "Always apply raytrace bypass.", false);
    private final ModeSetting rotationMode = new ModeSetting("Rotations", "How to send rotations.", "Packet", new String[]{"Packet", "Client"});
    private final NumberSetting delay = new NumberSetting("Delay", "Delay in milliseconds.", 50, 0, 500);
    private final NumberSetting yOffset = new NumberSetting("Offset", "Y offset for target.", 1, -5, 5);
    
    private final BooleanSetting newNCP = new BooleanSetting("New", "Bypass for newer NCP versions.", false);
    private final NumberSetting microPitch = new NumberSetting("MicroPitch", "Micro pitch adjustment.", new BooleanSetting.Visibility(newNCP, true), 0.05f, 0.01f, 0.5f);
    private final NumberSetting attempts = new NumberSetting("Attempts", "Number of attempts.", new BooleanSetting.Visibility(newNCP, true), 3, 1, 10);
    private final NumberSetting attemptDelay = new NumberSetting("AttemptDelay", "Delay between attempts (ms).", new BooleanSetting.Visibility(newNCP, true), 10, 0, 100);
    
    private final BooleanSetting resolver = new BooleanSetting("Resolver", "Use resolver.", new BooleanSetting.Visibility(newNCP, false), true);
    private final NumberSetting bruteOffset = new NumberSetting("BruteOffset", "Brute offset.", new BooleanSetting.Visibility(resolver, true), 0.1f, 0.01f, 1.0f);
    private final NumberSetting iterations = new NumberSetting("Iterations", "Iterations.", new BooleanSetting.Visibility(resolver, true), 3, 1, 10);
    private final NumberSetting bruteStep = new NumberSetting("BruteStep", "Brute step.", new BooleanSetting.Visibility(resolver, true), 5.0f, 1.0f, 20.0f);
    private final NumberSetting basePitch = new NumberSetting("BasePitch", "Base pitch.", new BooleanSetting.Visibility(resolver, true), 75.0f, 30.0f, 90.0f);
    
    private final BooleanSetting backup = new BooleanSetting("Backup", "Use backup.", new BooleanSetting.Visibility(resolver, true), true);
    private final NumberSetting backupPitch = new NumberSetting("BackupPitch", "Backup pitch.", new BooleanSetting.Visibility(backup, true), -45.0f, -90.0f, 0.0f);
    
    private final BooleanSetting debug = new BooleanSetting("Debug", "Enable debug logging.", false);
    
    private final Timer timer = new Timer();
    private int currentAttempt = 0;
    private long lastInteractionTime = 0;
    private BlockPos lastTargetPos = null;
    
    @SubscribeEvent
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.world == null) return;
        
        // Debug: Log all outgoing packets
        if (debug.getValue()) {
            if (event.getPacket() instanceof PlayerMoveC2SPacket packet) {
                if (packet.changesLook()) {
                    logDebug("§e[SEND] PlayerMoveC2SPacket:");
                    logDebug("  Yaw: " + packet.getYaw(0) + ", Pitch: " + packet.getPitch(0));
                    logDebug("  OnGround: " + packet.isOnGround());
                }
            }
        }
        
        // Handle block placement - MUST ROTATE BEFORE PACKET SENDS!
        if (event.getPacket() instanceof PlayerInteractBlockC2SPacket packet) {
            if (timer.hasTimeElapsed(delay.getValue().floatValue())) {
                // Calculate and send rotation SYNCHRONOUSLY before this packet goes out
                lastInteractionTime = System.currentTimeMillis();
                lastTargetPos = packet.getBlockHitResult().getBlockPos();
                
                // Send rotation BEFORE interaction packet
                applyBypassRotation(packet.getHand(), packet.getBlockHitResult());
                
                if (debug.getValue()) {
                    logDebug("§a[SEND] PlayerInteractBlockC2SPacket:");
                    logDebug("  BlockPos: " + packet.getBlockHitResult().getBlockPos());
                    logDebug("  Side: " + packet.getBlockHitResult().getSide());
                    logDebug("  Hand: " + packet.getHand());
                    logDebug("  HitVec: " + packet.getBlockHitResult().getPos());
                }
            }
        }
        
        // Handle block breaking - MUST ROTATE BEFORE PACKET SENDS!
        if (event.getPacket() instanceof PlayerActionC2SPacket packet) {
            if (packet.getAction() == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK) {
                lastInteractionTime = System.currentTimeMillis();
                lastTargetPos = packet.getPos();
                
                // Send rotation BEFORE action packet
                applyBypassRotation(Hand.MAIN_HAND, new BlockHitResult(
                    packet.getPos().toCenterPos(),
                    null,
                    packet.getPos(),
                    false
                ));
                
                if (debug.getValue()) {
                    logDebug("§c[SEND] PlayerActionC2SPacket (START_DESTROY_BLOCK):");
                    logDebug("  BlockPos: " + packet.getPos());
                    logDebug("  Direction: " + packet.getDirection());
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!debug.getValue()) return;
        
        // Debug: Log important server packets
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket packet) {
            long timeSinceInteraction = System.currentTimeMillis() - lastInteractionTime;
            logDebug("§4[RECEIVE] PlayerPositionLookS2CPacket (RUBBERBAND!):");
            logDebug("  Time since last interaction: " + timeSinceInteraction + "ms");
            logDebug("  Last target block: " + (lastTargetPos != null ? lastTargetPos : "null"));
        }
        
        if (event.getPacket() instanceof BlockUpdateS2CPacket packet) {
            if (lastTargetPos != null && packet.getPos().equals(lastTargetPos)) {
                long timeSinceInteraction = System.currentTimeMillis() - lastInteractionTime;
                logDebug("§2[RECEIVE] BlockUpdateS2CPacket (Target block updated):");
                logDebug("  Time since interaction: " + timeSinceInteraction + "ms");
                logDebug("  BlockPos: " + packet.getPos());
                logDebug("  BlockState: " + packet.getState());
            }
        }
    }
    
    /**
     * Applies bypass rotation - called BEFORE the interaction packet is sent
     */
    private void applyBypassRotation(Hand hand, BlockHitResult hitResult) {
        BlockPos targetPos = hitResult.getBlockPos();
        
        if (debug.getValue()) {
            logDebug("§6[BYPASS] Applying rotation BEFORE interaction packet");
        }
        
        if (debug.getValue()) {
            logDebug("§b========== HANDLE BLOCK INTERACTION ==========");
            logDebug("§bTarget BlockPos: " + targetPos);
            logDebug("§bPlayer Pos: " + mc.player.getPos());
            logDebug("§bPlayer Eye Pos: " + mc.player.getEyePos());
            logDebug("§bPlayer Yaw: " + mc.player.getYaw() + ", Pitch: " + mc.player.getPitch());
            logDebug("§bDistance: " + mc.player.getPos().distanceTo(targetPos.toCenterPos()));
        }
        
        // Check if bypass needed
        boolean canSee = canSeeBlock(targetPos);
        if (debug.getValue()) {
            logDebug("§bCan see block: " + canSee);
            logDebug("§bAlways mode: " + always.getValue());
        }
        
        if (!always.getValue() && canSee) {
            if (debug.getValue()) {
                logDebug("§bBlock is visible, no bypass needed");
            }
            return;
        }
        
        // Don't bypass when using XP bottles
        if (mc.player.isUsingItem() && mc.player.getStackInHand(hand).isOf(Items.EXPERIENCE_BOTTLE)) {
            if (debug.getValue()) {
                logDebug("§bSkipping bypass (using XP bottle)");
            }
            return;
        }
        
        // New NCP bypass (strict raytrace + timing)
        if (newNCP.getValue()) {
            if (debug.getValue()) {
                logDebug("§bUsing NEW NCP bypass mode");
            }
            handleNewNCPBypass(targetPos);
            return;
        }
        
        if (debug.getValue()) {
            logDebug("§bUsing OLD NCP bypass mode");
        }
        
        // Old NCP bypass (original method)
        Vec3d targetVec;
        boolean failed = false;
        
        if (resolver.getValue()) {
            // Get rotations to offset target
            Vec3d offsetTarget = targetPos.toCenterPos().add(0.0, yOffset.getValue().doubleValue(), 0.0);
            float[] rot = RotationUtils.getRotationsTo(mc.player.getEyePos(), offsetTarget);
            
            if (debug.getValue()) {
                logDebug("§bResolver enabled");
                logDebug("§bOffset target: " + offsetTarget);
                logDebug("§bCalculated rot: Yaw=" + rot[0] + ", Pitch=" + rot[1]);
            }
            
            // Try raytrace with calculated rotation
            HitResult result = performRaytrace(rot[0], rot[1]);
            
            if (debug.getValue()) {
                logDebug("§bRaytrace result type: " + (result != null ? result.getType() : "null"));
                if (result != null && result.getType() == HitResult.Type.MISS) {
                    logDebug("§aRaytrace MISS - Good!");
                } else if (result != null) {
                    logDebug("§cRaytrace HIT - Need brute force");
                    logDebug("§cHit pos: " + result.getPos());
                }
            }
            
            if (!isRaytraceMiss(result)) {
                // Failed, try brute force with base yaw + 180 degrees (like original)
                float baseYaw = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPos.toCenterPos())[0];
                
                if (debug.getValue()) {
                    logDebug("§eStarting brute force with base yaw: " + baseYaw + " + 180 = " + (baseYaw + 180.0f));
                }
                
                result = bruteForceRotation(baseYaw + 180.0f);
                
                if (debug.getValue()) {
                    logDebug("§eBrute force result: " + (result != null ? result.getType() : "null"));
                }
            }
            
            if (result == null || !isRaytraceMiss(result)) {
                failed = true;
            }
            
            if (failed && !backup.getValue()) {
                return;
            }
            
            if (failed && backup.getValue()) {
                // Use backup
                float[] backupRot = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetPos.toCenterPos());
                applyRotation(new float[]{backupRot[0], backupPitch.getValue().floatValue()});
                return;
            }
            
            targetVec = result.getPos();
        } else {
            // Simple mode
            targetVec = targetPos.toCenterPos().add(0.0, yOffset.getValue().doubleValue(), 0.0);
        }
        
        if (targetVec == null) {
            return;
        }
        
        float[] finalRot = RotationUtils.getRotationsTo(mc.player.getEyePos(), targetVec);
        applyRotation(finalRot);
    }
    
    /**
     * New NCP bypass - looks PAST the target block to avoid hitting intermediate blocks
     * Strategy: Calculate rotation to a point BEYOND the target (opposite side)
     */
    private void handleNewNCPBypass(BlockPos targetPos) {
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetCenter = targetPos.toCenterPos();
        
        // Calculate direction from eye to target
        Vec3d direction = targetCenter.subtract(eyePos).normalize();
        
        // Extend the point BEYOND the target block (to avoid hitting blocks in between)
        double extensionDistance = 2.0; // Look 2 blocks beyond
        Vec3d extendedTarget = targetCenter.add(direction.multiply(extensionDistance));
        
        float[] baseRot = RotationUtils.getRotationsTo(eyePos, extendedTarget);
        
        if (debug.getValue()) {
            logDebug("§d=== NEW NCP BYPASS START (EXTENDED TARGET) ===");
            logDebug("§dTarget center: " + targetCenter);
            logDebug("§dExtended target: " + extendedTarget);
            logDebug("§dDirection: " + direction);
            logDebug("§dBase rotation: Yaw=" + baseRot[0] + ", Pitch=" + baseRot[1]);
            logDebug("§dAttempts: " + attempts.getValue().intValue());
            logDebug("§dMicro pitch: " + microPitch.getValue().floatValue());
        }
        
        // Try multiple variations around this extended target
        for (int i = 0; i < attempts.getValue().intValue(); i++) {
            // Vary both yaw and pitch slightly to find a clean line
            float yawOffset = ((i % 3) - 1) * microPitch.getValue().floatValue() * 2; // -2x, 0, +2x
            float pitchOffset = ((i / 3) - 1) * microPitch.getValue().floatValue(); // -1x, 0, +1x
            
            float[] adjustedRot = new float[]{baseRot[0] + yawOffset, baseRot[1] + pitchOffset};
            
            if (debug.getValue()) {
                logDebug("§dAttempt " + (i + 1) + "/" + attempts.getValue().intValue());
                logDebug("§d  Yaw offset: " + yawOffset + ", Pitch offset: " + pitchOffset);
                logDebug("§d  Final rot: Yaw=" + adjustedRot[0] + ", Pitch=" + adjustedRot[1]);
                
                // Test raytrace
                HitResult testResult = performRaytrace(adjustedRot[0], adjustedRot[1]);
                if (testResult != null) {
                    logDebug("§d  Raytrace test: " + testResult.getType());
                    if (testResult.getType() == HitResult.Type.BLOCK) {
                        BlockHitResult blockHit = (BlockHitResult) testResult;
                        logDebug("§d  Hit block: " + blockHit.getBlockPos());
                    }
                }
            }
            
            // Send rotation
            applyRotation(adjustedRot);
            
            // Small delay between attempts
            if (i < attempts.getValue().intValue() - 1 && attemptDelay.getValue().intValue() > 0) {
                try {
                    Thread.sleep(attemptDelay.getValue().longValue());
                } catch (InterruptedException e) {
                    if (debug.getValue()) {
                        logDebug("§d  Interrupted!");
                    }
                    break;
                }
            }
        }
        
        currentAttempt++;
        
        if (debug.getValue()) {
            logDebug("§d=== NEW NCP BYPASS END (Total attempts: " + currentAttempt + ") ===");
        }
    }
    
    private void applyRotation(float[] rotation) {
        if (rotationMode.getValue().equalsIgnoreCase("Packet")) {
            mc.player.networkHandler.sendPacket(
                new PlayerMoveC2SPacket.Full(
                    mc.player.getX(),
                    mc.player.getY(),
                    mc.player.getZ(),
                    rotation[0],
                    rotation[1],
                    mc.player.isOnGround(),
                    mc.player.horizontalCollision
                )
            );
        } else if (rotationMode.getValue().equalsIgnoreCase("Client")) {
            mc.player.setYaw(rotation[0]);
            mc.player.setPitch(rotation[1]);
        }
        
        timer.reset();
    }
    
    private HitResult performRaytrace(float yaw, float pitch) {
        Vec3d eyePos = mc.player.getCameraPosVec(1.0f);
        
        float pitchRad = pitch * 0.017453292f;
        float yawRad = (-yaw) * 0.017453292f;
        
        float cosYaw = MathHelper.cos(yawRad);
        float sinYaw = MathHelper.sin(yawRad);
        float cosPitch = MathHelper.cos(pitchRad);
        float sinPitch = MathHelper.sin(pitchRad);
        
        // Use proper reach distance (4.5 for survival, 5.0 for creative)
        float reach = mc.player.isCreative() ? 5.0f : 4.5f;
        Vec3d direction = new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
        Vec3d endPos = eyePos.add(direction.x * reach, direction.y * reach, direction.z * reach);
        
        return mc.world.raycast(new RaycastContext(
            eyePos,
            endPos,
            RaycastContext.ShapeType.OUTLINE,
            RaycastContext.FluidHandling.NONE,
            mc.player
        ));
    }
    
    private HitResult bruteForceRotation(float baseYaw) {
        // Yaw range: baseYaw - bruteStep to baseYaw + bruteStep
        float yawStart = baseYaw - bruteStep.getValue().floatValue();
        float yawEnd = baseYaw + bruteStep.getValue().floatValue();
        
        for (float yaw = yawStart; yaw <= yawEnd; yaw += bruteStep.getValue().floatValue()) {
            // Pitch range: 0 to -basePitch (like original: ~0 to -75)
            for (float pitch = 0.0f; pitch > -basePitch.getValue().floatValue(); pitch -= bruteStep.getValue().floatValue()) {
                HitResult result = bruteForceVerify(yaw, pitch);
                if (result != null && isRaytraceMiss(result)) {
                    return result;
                }
            }
        }
        
        return null;
    }
    
    private HitResult bruteForceVerify(float yaw, float pitch) {
        HitResult initialResult = performRaytrace(yaw, pitch);
        
        if (!isRaytraceMiss(initialResult)) {
            return null;
        }
        
        // Verify with offset vectors
        for (Vec2f offset : OFFSET_VECTORS) {
            for (int i = 0; i < iterations.getValue().intValue(); i++) {
                float offsetYaw = yaw + (offset.x * bruteOffset.getValue().floatValue() * i);
                float offsetPitch = pitch + (offset.y * bruteOffset.getValue().floatValue() * i);
                
                if (!isRaytraceMiss(performRaytrace(offsetYaw, offsetPitch))) {
                    return null;
                }
            }
        }
        
        return initialResult;
    }
    
    private boolean isRaytraceMiss(HitResult result) {
        return result != null && result.getType() == HitResult.Type.MISS;
    }
    
    private boolean canSeeBlock(BlockPos pos) {
        Vec3d eyePos = mc.player.getCameraPosVec(1.0f);
        
        // Check all 8 corners of the block instead of just center
        double[] offsets = {0.1, 0.9};
        for (double x : offsets) {
            for (double y : offsets) {
                for (double z : offsets) {
                    Vec3d targetPos = pos.toCenterPos().add(x - 0.5, y - 0.5, z - 0.5);
                    
                    HitResult result = mc.world.raycast(new RaycastContext(
                        eyePos,
                        targetPos,
                        RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.NONE,
                        mc.player
                    ));
                    
                    if (result != null && result.getType() == HitResult.Type.BLOCK 
                        && ((BlockHitResult) result).getBlockPos().equals(pos)) {
                        return true; // At least one corner is visible
                    }
                }
            }
        }
        
        return false;
    }
    
    private void logDebug(String message) {
        if (mc.player != null) {
            mc.player.sendMessage(net.minecraft.text.Text.literal(message), false);
        }
        System.out.println("[RaytraceBypass] " + message);
    }
    
    @Override
    public void onDisable() {
        currentAttempt = 0;
        lastInteractionTime = 0;
        lastTargetPos = null;
    }
    
    @Override
    public String getMetaData() {
        return rotationMode.getValue() + (newNCP.getValue() ? " [New]" : " [Old]");
    }
}
