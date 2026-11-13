package me.itsmahir.traceware.client.modules.impl.client.anticheat.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.client.modules.impl.client.anticheat.AntiCheatModule;

public class RangeComponent {

    public static double getRange() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.range.getValue().doubleValue();
    }

    public static double getWallsRange() {
        AntiCheatModule module = TraceWare.MODULE_MANAGER.getModule(AntiCheatModule.class);
        return module.wallsRange.getValue().doubleValue();
    }
}