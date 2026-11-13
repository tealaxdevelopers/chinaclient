package me.itsmahir.traceware.api.managers;

import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;

import me.itsmahir.traceware.api.events.impl.input.*;
import me.itsmahir.traceware.api.events.impl.network.*;
import me.itsmahir.traceware.api.events.impl.player.*;
import me.itsmahir.traceware.api.mixins.accessors.entity.EntityAccessor;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.components.RotationsComponent;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import me.itsmahir.traceware.api.utils.rotations.Rotation;
import me.itsmahir.traceware.api.utils.system.MathUtils;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.concurrent.PriorityBlockingQueue;

public class RotationManager implements IMinecraft {

    private final PriorityBlockingQueue<Rotation> queue = new PriorityBlockingQueue<>(11, this::compareRotations);
    @Getter private Rotation rotation = null;

    private float prevFixYaw;

    private float prevYaw;
    private float prevPitch;
    
    // Legacy-style: Store head and body yaw for full rotation sync
    private float prevHeadYaw;
    private float prevBodyYaw;

    @Getter private float serverYaw;
    @Getter private float serverPitch;
    
    // Legacy-style: Track if we actually have a server rotation set
    @Getter private boolean hasServerRotation = false;
    private boolean requestedThisTick = false;
    
    // Prevent infinite loop in packet rewrite
    private boolean isRewritingPacket = false;

    private float prevRenderYaw, prevRenderPitch;
    private long lastRenderTime = 0L;

    private static final HashMap<String, Integer> PRIORITIES = new HashMap<>();
    static {
        PRIORITIES.put("FeetTrap", 11);
        PRIORITIES.put("Blocker", 10);
        PRIORITIES.put("Burrow", 9);
        PRIORITIES.put("SelfTrap", 8);
        PRIORITIES.put("AutoTrap", 7);
        PRIORITIES.put("HoleFill", 6);
        PRIORITIES.put("AutoWeb", 5);
        PRIORITIES.put("SpeedMine", 4);
        PRIORITIES.put("AutoCrystal", 3);
        PRIORITIES.put("AutoMace", 2);
        PRIORITIES.put("Aura", 1);
    }

    public RotationManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);
    }

    @SubscribeEvent(priority = Integer.MIN_VALUE)
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        // Legacy-style: Begin rotation tick
        beginRotationTick();
        
        long keepTime = (long) (RotationsComponent.getKeepTicks() * 50.0);
        queue.removeIf(rotation -> System.currentTimeMillis() - rotation.getTime() > keepTime);
        rotation = queue.peek();

        if (rotation == null) return;
        lastRenderTime = System.currentTimeMillis();
    }
    
    @SubscribeEvent(priority = Integer.MAX_VALUE - 1)
    public void onPlayerUpdatePost(PlayerUpdateEvent.Post event) {
        // Legacy-style: End rotation tick - sync if no rotation was requested
        endRotationTick();
    }

    @SubscribeEvent(priority = Integer.MAX_VALUE)
    public void onUpdateMovement(UpdateMovementEvent event) {
        if (rotation == null) return;
        
        // Choose movement fix mode based on settings
        String movementFixMode = RotationsComponent.getMovementFixMode();
        
        if ("Silent".equalsIgnoreCase(movementFixMode)) {
            // Legacy Silent mode: Apply rotations directly to player
            applyRotations();
        } else if ("Motion".equalsIgnoreCase(movementFixMode)) {
            // Motion mode: Save and override (current behavior)
            prevYaw = mc.player.getYaw();
            prevPitch = mc.player.getPitch();

            mc.player.setYaw(rotation.getYaw());
            mc.player.setPitch(rotation.getPitch());
        }
    }

    @SubscribeEvent(priority = Integer.MIN_VALUE)
    public void onUpdateMovement$POST(UpdateMovementEvent.Post event) {
        if (rotation == null) return;
        
        String movementFixMode = RotationsComponent.getMovementFixMode();
        
        if ("Silent".equalsIgnoreCase(movementFixMode)) {
            // Legacy Silent mode: Restore rotations after movement calculation
            restoreRotations();
        } else if ("Motion".equalsIgnoreCase(movementFixMode)) {
            // Motion mode: Restore saved rotations
            mc.player.setYaw(prevYaw);
            mc.player.setPitch(prevPitch);
        }
    }

    @SubscribeEvent
    public void onUpdateVelocity(UpdateVelocityEvent event) {
        if (mc.player == null) return;
        if (!RotationsComponent.getMovementFix()) return;
        if (rotation == null) return;
        
        // Only apply velocity fix in Motion mode
        String movementFixMode = RotationsComponent.getMovementFixMode();
        if (!"Motion".equalsIgnoreCase(movementFixMode)) return;

        event.setVelocity(EntityAccessor.invokeMovementInputToVelocity(event.getMovementInput(), event.getSpeed(), rotation.getYaw()));
        event.setCancelled(true);
    }

    @SubscribeEvent
    public void onKeyboardTick(KeyboardTickEvent event) {
        if (mc.player == null || mc.world == null || mc.player.isRiding()) return;
        if (!RotationsComponent.getMovementFix()) return;
        if (rotation == null) return;
        
        // Only apply keyboard fix in Motion mode
        String movementFixMode = RotationsComponent.getMovementFixMode();
        if (!"Motion".equalsIgnoreCase(movementFixMode)) return;

        float movementForward = event.getMovementForward();
        float movementSideways = event.getMovementSideways();

        float delta = (mc.player.getYaw() - rotation.getYaw()) * MathHelper.RADIANS_PER_DEGREE;

        float cos = MathHelper.cos(delta);
        float sin = MathHelper.sin(delta);

        event.setMovementForward(Math.round(movementForward * cos + movementSideways * sin));
        event.setMovementSideways(Math.round(movementSideways * cos - movementForward * sin));
        event.setCancelled(true);
    }

    @SubscribeEvent
    public void onPlayerJump(PlayerJumpEvent event) {
        if (mc.player == null || mc.world == null || mc.player.isRiding()) return;
        if (!RotationsComponent.getMovementFix()) return;
        if (rotation == null) return;

        prevFixYaw = mc.player.getYaw();
        mc.player.setYaw(rotation.getYaw());
    }

    @SubscribeEvent
    public void onPlayerJump$POST(PlayerJumpEvent.Post event) {
        if (mc.player == null || mc.world == null || mc.player.isRiding()) return;
        if (!RotationsComponent.getMovementFix()) return;
        if (rotation == null) return;

        mc.player.setYaw(prevFixYaw);
    }

    @SubscribeEvent
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof PlayerMoveC2SPacket packet) {
            // CRITICAL: Prevent infinite loop - skip if we're already rewriting
            if (isRewritingPacket) return;
            
            // Legacy-style: Rewrite packet with server rotation if available
            if (hasServerRotation && RotationsComponent.getPacketRewrite()) {
                PlayerMoveC2SPacket rewritten = rewriteMovementPacket(packet);
                if (rewritten != packet) {
                    event.setCancelled(true);
                    
                    // Set flag to prevent recursive event triggering
                    isRewritingPacket = true;
                    try {
                        mc.player.networkHandler.sendPacket(rewritten);
                    } finally {
                        isRewritingPacket = false;
                    }
                    return; // Don't update serverYaw/Pitch for cancelled packets
                }
            }
            
            if (!packet.changesLook()) return;

            serverYaw = packet.getYaw(mc.player.getYaw());
            serverPitch = packet.getPitch(mc.player.getPitch());
            hasServerRotation = true;
        }
    }
    
    /**
     * Legacy-style packet rewriting: Modify existing packet instead of creating new one.
     * This is more anticheat-friendly as it maintains packet timing and order.
     */
    private PlayerMoveC2SPacket rewriteMovementPacket(PlayerMoveC2SPacket packet) {
        if (!hasServerRotation) return packet;
        
        boolean onGround = packet.isOnGround();
        
        // Apply GCD correction to server rotation
        Rotation targetRotation = new Rotation(serverYaw, serverPitch, Integer.MAX_VALUE);
        Rotation corrected = targetRotation.fix();
        
        // Rewrite packet with corrected rotation
        if (packet.changesPosition() && packet.changesLook()) {
            // Full packet: position + rotation
            return new PlayerMoveC2SPacket.Full(
                packet.getX(mc.player.getX()),
                packet.getY(mc.player.getY()),
                packet.getZ(mc.player.getZ()),
                corrected.getYaw(),
                corrected.getPitch(),
                onGround,
                mc.player.horizontalCollision
            );
        } else if (packet.changesLook()) {
            // Look-only packet
            return new PlayerMoveC2SPacket.LookAndOnGround(
                corrected.getYaw(),
                corrected.getPitch(),
                onGround,
                mc.player.horizontalCollision
            );
        }
        
        // Don't modify position-only or status packets
        return packet;
    }
    
    /**
     * Legacy-style: Apply server rotation to all player rotation fields.
     * Used in Silent movement fix mode.
     */
    private void applyRotations() {
        if (!hasServerRotation || mc.player == null) return;
        
        // Save current rotations
        prevYaw = mc.player.getYaw();
        prevPitch = mc.player.getPitch();
        prevHeadYaw = mc.player.headYaw;
        prevBodyYaw = mc.player.bodyYaw;
        
        // Apply server rotation to all rotation fields
        mc.player.setYaw(serverYaw);
        mc.player.setPitch(serverPitch);
        mc.player.headYaw = serverYaw;
        mc.player.bodyYaw = serverYaw;
    }
    
    /**
     * Legacy-style: Restore player rotations after movement calculation.
     * Used in Silent movement fix mode.
     */
    private void restoreRotations() {
        if (mc.player == null) return;
        
        mc.player.setYaw(prevYaw);
        mc.player.setPitch(prevPitch);
        mc.player.headYaw = prevHeadYaw;
        mc.player.bodyYaw = prevBodyYaw;
    }
    
    /**
     * Legacy-style: Called at the beginning of each rotation tick.
     */
    private void beginRotationTick() {
        requestedThisTick = false;
    }
    
    /**
     * Legacy-style: Called at the end of each rotation tick.
     * If no rotation was requested this tick, sync to client camera.
     */
    private void endRotationTick() {
        if (requestedThisTick || !hasServerRotation || mc.player == null || mc.world == null) return;
        syncToClientCamera();
    }
    
    /**
     * Legacy-style: Sync server rotation to client camera rotation.
     * Called when rotation expires.
     */
    public void syncToClientCamera() {
        if (mc.player == null) return;
        this.serverYaw = mc.player.getYaw();
        this.serverPitch = mc.player.getPitch();
        this.hasServerRotation = false;
        this.requestedThisTick = false;
    }

    public void rotate(float[] rotations, int priority) {
        rotate(rotations[0], rotations[1], priority);
    }

    public void rotate(float yaw, float pitch, int priority) {
        queue.removeIf(rotation -> rotation.getModule() == null && rotation.getPriority() == priority);
        queue.add(new Rotation(yaw, pitch, priority));
        requestedThisTick = true;
    }

    public void rotate(float[] rotations, Module module) {
        rotate(rotations[0], rotations[1], module);
    }

    public void rotate(float yaw, float pitch, Module module) {
        queue.removeIf(rotation -> rotation.getModule() == module);
        queue.add(new Rotation(yaw, pitch, module, getModulePriority(module)));
        requestedThisTick = true;
    }

    public void rotate(float[] rotations, Module module, int priority) {
        rotate(rotations[0], rotations[1], module, priority);
    }

    public void rotate(float yaw, float pitch, Module module, int priority) {
        queue.removeIf(rotation -> rotation.getModule() == module);
        queue.add(new Rotation(yaw, pitch, module, priority));
        requestedThisTick = true;
    }

    public void packetRotate(float[] rotations) {
        packetRotate(rotations[0], rotations[1]);
    }

    public void packetRotate(float yaw, float pitch) {
        if (mc.player == null) return;
        
        // CRITICAL FIX: Initialize serverYaw/serverPitch on first use
        if (!hasServerRotation) {
            serverYaw = mc.player.getYaw();
            serverPitch = mc.player.getPitch();
        }
        
        // Create rotation object for GCD correction
        Rotation targetRotation = new Rotation(yaw, pitch, Integer.MAX_VALUE);
        
        // Apply GCD correction to prevent lagback/rubberband
        Rotation correctedRotation = targetRotation.fix();
        
        float correctedYaw = correctedRotation.getYaw();
        float correctedPitch = correctedRotation.getPitch();
        
        // CRITICAL: Use tolerance to avoid spam
        float yawDelta = Math.abs(serverYaw - correctedYaw);
        float pitchDelta = Math.abs(serverPitch - correctedPitch);
        
        // Skip if rotation is very close (within 0.5 degrees tolerance)
        if (yawDelta < 0.5f && pitchDelta < 0.5f) return;
        
        // Update server rotation state
        serverYaw = correctedYaw;
        serverPitch = correctedPitch;
        hasServerRotation = true;
        requestedThisTick = true;
        
        // Use Full packet for better server sync
        NetworkUtils.sendPacket(new PlayerMoveC2SPacket.Full(
            mc.player.getX(),
            mc.player.getY(),
            mc.player.getZ(),
            correctedYaw,
            correctedPitch,
            mc.player.isOnGround(),
            mc.player.horizontalCollision
        ));
    }
    
    /**
     * Silent packet rotation - sends rotation without triggering other events.
     * Useful for preventing infinite rotation loops.
     */
    public void silentPacketRotate(float[] rotations) {
        silentPacketRotate(rotations[0], rotations[1]);
    }
    
    public void silentPacketRotate(float yaw, float pitch) {
        if (mc.player == null) return;
        
        // Initialize if needed
        if (!hasServerRotation) {
            serverYaw = mc.player.getYaw();
            serverPitch = mc.player.getPitch();
        }
        
        // Apply GCD correction
        Rotation targetRotation = new Rotation(yaw, pitch, Integer.MAX_VALUE);
        Rotation correctedRotation = targetRotation.fix();
        
        float correctedYaw = correctedRotation.getYaw();
        float correctedPitch = correctedRotation.getPitch();
        
        // Use tolerance
        float yawDelta = Math.abs(serverYaw - correctedYaw);
        float pitchDelta = Math.abs(serverPitch - correctedPitch);
        
        if (yawDelta < 0.5f && pitchDelta < 0.5f) return;
        
        // Update state
        serverYaw = correctedYaw;
        serverPitch = correctedPitch;
        hasServerRotation = true;
        requestedThisTick = true;
        
        // Send as "quiet" packet (won't trigger PacketSendEvent)
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(
            mc.player.getX(),
            mc.player.getY(),
            mc.player.getZ(),
            correctedYaw,
            correctedPitch,
            mc.player.isOnGround(),
            mc.player.horizontalCollision
        ));
    }

    public boolean inRenderTime() {
        long animTime = (long) RotationsComponent.getAnimationTime();
        return System.currentTimeMillis() - lastRenderTime < animTime;
    }

    public float[] getRenderRotations() {
        int animTime = Math.max(1, (int) RotationsComponent.getAnimationTime());

        float from = MathUtils.wrapAngle(prevRenderYaw), to = MathUtils.wrapAngle(rotation == null ? mc.player.getYaw() : getServerYaw());
        float delta = to - from;
        if(delta > 180) delta -= 380;
        else if(delta < -180) delta += 360;

        float yaw = MathHelper.lerp(Easing.toDelta(lastRenderTime, animTime), from, from + delta);
        float pitch = MathHelper.lerp(Easing.toDelta(lastRenderTime, animTime), prevRenderPitch, rotation == null ? mc.player.getPitch() : getServerPitch());
        prevRenderYaw = yaw;
        prevRenderPitch = pitch;

        return new float[]{yaw, pitch};
    }

    public int getModulePriority(Module module) {
        return PRIORITIES.getOrDefault(module.getName(), 0);
    }

    private int compareRotations(Rotation target, Rotation rotation) {
        if (target.getPriority() == rotation.getPriority()) return -Long.compare(target.getTime(), rotation.getTime());
        return -Integer.compare(target.getPriority(), rotation.getPriority());
    }
}