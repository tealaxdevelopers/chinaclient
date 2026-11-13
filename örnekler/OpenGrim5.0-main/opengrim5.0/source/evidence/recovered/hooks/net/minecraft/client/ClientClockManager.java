 
















package net.minecraft.client;

import a.Li;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.ClockNetworkState;
import net.minecraft.world.clock.WorldClock;

public class ClientClockManager
implements ClockManager {
    private final Map<Holder<WorldClock>, ClockInstance> clocks = new HashMap<Holder<WorldClock>, ClockInstance>();
    private long lastTickGameTime;

    private ClockInstance getInstance(Holder<WorldClock> holder2) {
        return this.clocks.computeIfAbsent(holder2, holder -> new ClockInstance());
    }

    public void tick(long l) {
        long l2 = l - this.lastTickGameTime;
        this.lastTickGameTime = l;
        for (ClockInstance clockInstance : this.clocks.values()) {
            double d = (double)clockInstance.partialTick + (double)l2 * (double)clockInstance.rate;
            long l3 = Mth.floor((double)d);
            clockInstance.partialTick = (float)(d - (double)l3);
            clockInstance.totalTicks += l3;
        }
    }

    public long getTotalTicks(Holder<WorldClock> holder) {
        long l = this.getInstance(holder).totalTicks;
        return Li.q(holder, l);
    }

    public void handleUpdates(long l, Map<Holder<WorldClock>, ClockNetworkState> map) {
        this.tick(l);
        map.forEach((holder, clockNetworkState) -> {
            ClockInstance clockInstance = this.getInstance((Holder<WorldClock>)holder);
            clockInstance.totalTicks = clockNetworkState.totalTicks();
            clockInstance.partialTick = clockNetworkState.partialTick();
            clockInstance.rate = clockNetworkState.rate();
        });
    }
}
