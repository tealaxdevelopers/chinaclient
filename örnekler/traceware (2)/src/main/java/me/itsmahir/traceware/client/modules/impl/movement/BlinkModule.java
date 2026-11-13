package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketSendEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.system.Timer;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

import java.util.ArrayList;
import java.util.List;

@RegisterModule(name = "Blink", description = "Cancels movement packets to make it seem like you are lagging.", category = Module.Category.MOVEMENT)
public class BlinkModule extends Module {

    public BooleanSetting pulse = new BooleanSetting("Pulse", "Releases packets in increments rather than all at once.", false);
    public NumberSetting pulseDelay = new NumberSetting("PulseDelay", "The delay in milliseconds between pulse releases.", new BooleanSetting.Visibility(pulse, true), 200.0, 50.0, 1000.0);
    public ModeSetting autoDisable = new ModeSetting("AutoDisable", "When to automatically disable blink.", "None", new String[]{"None", "Distance", "Time"});
    public NumberSetting distance = new NumberSetting("Distance", "Distance", "The distance to travel before disabling.", new ModeSetting.Visibility(autoDisable, "Distance"), 5.0, 1.0, 100.0);
    public NumberSetting time = new NumberSetting("Time", "Time", "The time in milliseconds before disabling.", new ModeSetting.Visibility(autoDisable, "Time"), 1000.0, 100.0, 10000.0);

    private final List<Packet<?>> packets = new ArrayList<>();
    private double startX, startZ;
    private long startTime;
    private boolean flushing = false;
    private final Timer pulseTimer = new Timer();

    @Override
    public void onEnable() {
        if (getNull()) return;
        packets.clear();
        startX = mc.player.getX();
        startZ = mc.player.getZ();
        startTime = System.currentTimeMillis();
        pulseTimer.reset();
    }

    @Override
    public void onDisable() {
        if (getNull()) return;
        flushPackets();
    }

    @SubscribeEvent
    public void onPacketSend(PacketSendEvent event) {
        if (flushing) return;

        if (event.getPacket() instanceof PlayerMoveC2SPacket || event.getPacket() instanceof VehicleMoveC2SPacket) {
            event.setCancelled(true);
            packets.add(event.getPacket());
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (getNull() || !pulse.getValue()) return;

        if (event.getPacket() instanceof PlayerPositionLookS2CPacket || event.getPacket() instanceof DisconnectS2CPacket || event.getPacket() instanceof HealthUpdateS2CPacket packet && packet.getHealth() <= 0) {
            flushPackets();
            pulseTimer.reset();
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (getNull()) return;

        if (pulse.getValue() && !packets.isEmpty() && pulseTimer.hasTimeElapsed((int) pulseDelay.getValue().doubleValue())) {
            flushPackets();
            pulseTimer.reset();
        }

        if (autoDisable.getValue().equalsIgnoreCase("Distance")) {
            double traveled = Math.sqrt(Math.pow(mc.player.getX() - startX, 2) + Math.pow(mc.player.getZ() - startZ, 2));
            if (traveled >= distance.getValue().doubleValue()) {
                setToggled(false);
            }
        } else if (autoDisable.getValue().equalsIgnoreCase("Time")) {
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed >= time.getValue().doubleValue()) {
                setToggled(false);
            }
        }
    }

    private void flushPackets() {
        if (packets.isEmpty()) return;
        flushing = true;
        for (Packet<?> packet : packets) {
            mc.getNetworkHandler().sendPacket(packet);
        }
        flushing = false;
        packets.clear();
    }
}