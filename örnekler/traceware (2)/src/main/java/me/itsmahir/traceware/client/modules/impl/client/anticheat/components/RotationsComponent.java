package me.itsmahir.traceware.client.modules.impl.client.anticheat.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.AntiCheatModule;

public class RotationsComponent {

    public static boolean getMovementFix() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.movementFix.getValue();
    }
    
    /**
     * Gets the movement fix mode: "Motion" or "Silent"
     * Motion: Current velocity-based approach
     * Silent: Legacy-style apply/restore pattern
     */
    public static String getMovementFixMode() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        // Check if module has movementFixMode setting, fallback to "Motion"
        try {
            return module.movementFixMode != null ? module.movementFixMode.getValue() : "Motion";
        } catch (Exception e) {
            return "Motion";
        }
    }
    
    /**
     * Gets whether packet rewrite is enabled.
     * Packet rewrite modifies existing packets instead of sending new ones.
     */
    public static boolean getPacketRewrite() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        try {
            return module.packetRewrite != null ? module.packetRewrite.getValue() : true;
        } catch (Exception e) {
            return true;
        }
    }

    public static boolean getSnapBack() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.snapBack.getValue();
    }

    public static double getKeepTicks() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.keepTicks.getValue().doubleValue();
    }

    public static double getAnimationTime() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.animationTime.getValue().doubleValue();
    }
}
