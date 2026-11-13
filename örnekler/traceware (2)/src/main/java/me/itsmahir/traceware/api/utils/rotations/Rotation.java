package me.itsmahir.traceware.api.utils.rotations;

import lombok.Getter;
import lombok.Setter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.client.modules.Module;
import net.minecraft.util.math.MathHelper;

@Getter @Setter
public class Rotation implements IMinecraft {

    private float yaw, pitch;
    private final Module module;
    private final int priority;
    private long time;

    public Rotation(float yaw, float pitch, int priority) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.module = null;
        this.priority = priority;
        this.time = System.currentTimeMillis();
    }

    public Rotation(float yaw, float pitch, Module module, int priority) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.module = module;
        this.priority = priority;
        this.time = System.currentTimeMillis();
    }

    /**
     * Shoreline-style GCD fix - MUCH simpler and more accurate than Kami's approach!
     * Uses modulo to snap rotation to nearest GCD-aligned value.
     * This prevents lagback without causing placement issues.
     * 
     * Based on Shoreline's implementation which is proven to work perfectly.
     */
    public Rotation fix() {
        if (mc.player == null) return this;
        
        // Get server rotation (last rotation we sent)
        float serverYaw = TraceWare.ROTATION_MANAGER.getServerYaw();
        float serverPitch = TraceWare.ROTATION_MANAGER.getServerPitch();
        
        // Calculate GCD fix value based on mouse sensitivity
        // This is the "step size" that mouse movements create
        // Formula from Shoreline: sensitivity^3 * 1.2
        double sensitivity = mc.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        double gcdFix = Math.pow(sensitivity, 3.0) * 1.2;
        
        // Snap rotation to nearest GCD-aligned value using modulo
        // This ensures the rotation is reachable by actual mouse movements
        // Formula: rotation - (rotation - server) % gcdFix
        float fixedYaw = (float) (this.yaw - (this.yaw - serverYaw) % gcdFix);
        float fixedPitch = (float) (this.pitch - (this.pitch - serverPitch) % gcdFix);
        
        // Clamp pitch to valid range (-90 to 90 degrees)
        fixedPitch = MathHelper.clamp(fixedPitch, -90.0f, 90.0f);
        
        return new Rotation(fixedYaw, fixedPitch, this.priority);
    }
}
