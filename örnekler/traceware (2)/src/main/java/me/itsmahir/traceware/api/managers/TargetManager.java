package me.itsmahir.traceware.api.managers;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.network.ClientConnectEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerDeathEvent;
import me.itsmahir.traceware.api.events.impl.entity.TargetDeathEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.client.modules.impl.combat.AuraModule;
import me.itsmahir.traceware.client.modules.impl.combat.AutoCrystalModule;
import me.itsmahir.traceware.api.utils.IMinecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;

public class TargetManager implements IMinecraft {

    private final ArrayList<Target> targets = new ArrayList<>();

    public TargetManager() {
        TraceWare.EVENT_HANDLER.subscribe(this);
    }

    @SubscribeEvent
    public void onClientConnect(ClientConnectEvent event) {
        targets.clear();
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if(mc.player == null || mc.world == null) return;

        PlayerEntity caTarget = TraceWare.MODULE_MANAGER.getModule(AutoCrystalModule.class).getTarget();
        Entity kaTarget = TraceWare.MODULE_MANAGER.getModule(AuraModule.class).target;

        synchronized (targets) {
            targets.removeIf(t -> System.currentTimeMillis() - t.time > 15000); // Remove targets if 15 seconds since last time they were targeted has passed

            if(caTarget != null) targets.add(new Target(caTarget));

            if(kaTarget instanceof PlayerEntity) targets.add(new Target((PlayerEntity) kaTarget));
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(mc.player == null || mc.world == null || !isTarget(event.getPlayer())) return;

        synchronized (targets) {
            TraceWare.EVENT_HANDLER.post(new TargetDeathEvent(event.getPlayer()));
            targets.remove(getTarget(event.getPlayer()));
        }
    }

    private Target getTarget(PlayerEntity player) {
        for(Target target : targets) {
            if(target.player == player) return target;
        }
        return null;
    }

    public boolean isTarget(PlayerEntity player) {
        for(Target target : targets) {
            if(target.player == player) return true;
        }
        return false;
    }

    private class Target {
        private final PlayerEntity player;
        private final long time;

        public Target(PlayerEntity player) {
            this.player = player;
            this.time = System.currentTimeMillis();
        }
    }
}