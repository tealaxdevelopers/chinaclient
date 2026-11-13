package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import net.minecraft.util.Formatting;

@RegisterModule(name = "Safety", description = "Shows whether you are currently safe (in a hole / inside a block) or unsafe. Looks cool in the arraylist.", category = Module.Category.MISCELLANEOUS)
public class SafetyModule extends Module {

    private SafetyMode safety = SafetyMode.UNSAFE;

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (getNull()) return;

        if (mc.world.getBlockState(mc.player.getBlockPos()).isSolid()) {
            safety = SafetyMode.SAFE;
            return;
        }

        if (HoleUtils.isPlayerInHole(mc.player)) {
            safety = SafetyMode.SAFE;
            return;
        }

        safety = SafetyMode.UNSAFE;
    }

    @Override
    public String getMetaData() {
        if (getNull()) return "";
        return safety.color + (safety.name().substring(0, 1).toUpperCase() + safety.name().substring(1).toLowerCase());
    }

    private enum SafetyMode {
        SAFE(Formatting.GREEN),
        UNSAFE(Formatting.RED);

        final Formatting color;

        SafetyMode(Formatting color) {
            this.color = color;
        }
    }
}