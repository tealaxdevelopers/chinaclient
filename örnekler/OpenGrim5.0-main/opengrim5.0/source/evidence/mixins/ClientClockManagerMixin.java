 

















package grim.mixins;

import grim.mixin.Mixin;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;

@Mixin(target = "net.minecraft.client.ClientClockManager")
public abstract class ClientClockManagerMixin {
    
    
    public long getTotalTicks(Holder<WorldClock> holder) {
        long l = this.getInstance(holder).totalTicks;
        return HookBridge.q(holder, l);
    }

}
