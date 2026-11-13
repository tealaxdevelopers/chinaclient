package me.itsmahir.traceware.client.modules.impl.client.optimizations.components;

import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.chat.ChatUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import me.itsmahir.traceware.api.utils.system.ZeroTimer;
import me.itsmahir.traceware.client.modules.impl.client.optimizations.OptimizationsModule;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class FastLatencyComponent extends OptimizationsComponent {

    public NumberSetting delay;
    public BooleanSetting spikeNotifier;
    public NumberSetting threshold;

    private final Timer timer = new Timer();
    private final ZeroTimer receivedTimer = new ZeroTimer();

    private long time;
    @Getter private int latency;

    public FastLatencyComponent(OptimizationsModule module) {
        super(module, "FastLatency", "The category containing all settings related to FastLatency.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        delay = new NumberSetting("FastLatency Delay", "Delay", "The amount of milliseconds that have to be waited for before resolving your ping again.", vis, 100L, 0, 1000L);
        spikeNotifier = new BooleanSetting("FastLatency SpikeNotifier", "SpikeNotifier", "Notifies you in chat whenever your ping spikes.", vis, false);
        threshold = new NumberSetting("FastLatency Threshold", "Threshold", "The amount of milliseconds that your ping has to increase for before notifying you.", new BooleanSetting.Visibility(spikeNotifier, true), 30, 0, 1000);

        module.addSetting(delay);
        module.addSetting(spikeNotifier);
        module.addSetting(threshold);
    }

    @Override
    public void onTick(TickEvent event) {
        if (mc.player == null) return;

        if (receivedTimer.hasTimeElapsed(1000L) && timer.hasTimeElapsed(delay.getValue().longValue())) {
            mc.getNetworkHandler().sendPacket(new RequestCommandCompletionsC2SPacket(1000, "/w "));
            time = System.currentTimeMillis();

            receivedTimer.reset();
            timer.reset();
        }
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof CommandSuggestionsS2CPacket packet) {
            if (packet.id() == 1000) {
                int ping = (int) (System.currentTimeMillis() - time);
                if (spikeNotifier.getValue() && ping - latency > threshold.getValue().intValue()) {
                    TraceWare.CHAT_MANAGER.message("Your ping has spiked to " + ChatUtils.getPrimary() + ping + "ms" + ChatUtils.getSecondary() + " from " + ChatUtils.getPrimary() + latency + "ms" + ChatUtils.getSecondary() + "!", "module-optimizations-fastlatency-spike");
                }

                latency = ping;
                receivedTimer.zero();
            }
        }
    }

    @Override
    public String getMetaData() {
        return latency + "ms";
    }
}