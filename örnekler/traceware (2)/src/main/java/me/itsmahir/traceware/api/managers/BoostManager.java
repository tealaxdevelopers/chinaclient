package me.itsmahir.traceware.api.managers;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.utils.IMinecraft;
import me.itsmahir.traceware.api.utils.minecraft.MovementUtils;
import me.itsmahir.traceware.api.utils.system.Timer;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public class BoostManager implements IMinecraft {

    public static BoostManager INSTANCE;

    private final Timer explosionTimer = new Timer();
    private final Timer longjumpTimer = new Timer();

    double boostExplosionSpeed;
    boolean canLongjump = false;

    public BoostManager() {
        INSTANCE = this;
        TraceWare.EVENT_HANDLER.subscribe(this);
        boostExplosionSpeed = 0;
    }

    @SubscribeEvent(priority = 100)
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (event.getPacket() instanceof ExplosionS2CPacket packet) {
            if (mc.player.getPos().distanceTo(packet.center()) <= 6.0) {
                packet.playerKnockback().ifPresent(kb -> {
                    if (kb.x != 0 || kb.z != 0) {
                        explosionTimer.reset();
                        boostExplosionSpeed = Math.hypot(kb.x, kb.z);
                        canLongjump = true;
                        longjumpTimer.reset();
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!MovementUtils.isMoving()) {
            boostExplosionSpeed = 0;
            canLongjump = false;
        }
        if (explosionTimer.timeElapsed() >= 400) {
            boostExplosionSpeed = 0;
        }
        if (longjumpTimer.timeElapsed() >= 500) {
            canLongjump = false;
        }
    }

    public double getBoostSpeed(boolean slow) {
        return boostExplosionSpeed;
    }

    public boolean canDoLongjump() {
        return canLongjump;
    }
}