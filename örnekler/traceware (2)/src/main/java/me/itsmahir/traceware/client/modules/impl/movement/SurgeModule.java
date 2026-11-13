package me.itsmahir.traceware.client.modules.impl.movement;

import lombok.Getter;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import net.minecraft.util.Formatting;

@RegisterModule(name = "Surge", description = "Manipulates minecraft timer to give you a small speed boost.", category = Module.Category.MOVEMENT)
public class SurgeModule extends Module {

    public NumberSetting maxTicks = new NumberSetting("MaxTicks", "The maximum amount of ticks that the boost will be charging for.", 1, 1, 40);
    public NumberSetting delay = new NumberSetting("Delay", "The delay between each tick.", 4, 1, 10);
    public NumberSetting speed = new NumberSetting("Speed", "The speed of charging each tick.", 2.0f, 1.0f, 10.0f);
    public BooleanSetting air = new BooleanSetting("Air", "Allows TickShift to function and apply to the Speed module.", false);
    public BooleanSetting autoDisable = new BooleanSetting("AutoDisable", "Toggles off the module after the boost is fully consumed.", false);

    @Getter
    int ticks = 0;
    int wait = 0;

    @Override
    public void onEnable() {
        if (getNull()) return;
        charge();
    }

    @Override
    public void onDisable() {
        if (getNull()) return;
        charge();
    }

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (getNull()) return;

        if (mc.player.fallDistance >= 5.0f)
            return;

        boolean speedEnabled = TraceWare.MODULE_MANAGER.getModule(SpeedModule.class).isToggled();

        if ((mc.player.sidewaysSpeed == 0.0f && mc.player.forwardSpeed == 0.0f && mc.player.fallDistance == 0.0f) || EntityUtils.getSpeed(mc.player, EntityUtils.SpeedUnit.KILOMETERS) <= 5) {
            if (!speedEnabled) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
            if (wait >= delay.getValue().intValue()) {
                if (ticks < maxTicks.getValue().intValue()) {
                    ticks++;
                }
                wait = 0;
            }
            wait++;
        } else {
            if (speedEnabled && !air.getValue()) {
                return;
            }

            if (ticks > 0) {
                if (!mc.options.jumpKey.isPressed()) {
                    TraceWare.WORLD_MANAGER.setTimerMultiplier(speed.getValue().floatValue());
                } else {
                    if (!speedEnabled) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                }
                ticks--;
            } else {
                if (autoDisable.getValue()) {
                    setToggled(false);
                } else {
                    if (!speedEnabled) TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
                    wait = 0;
                }
            }
        }
    }

    public void charge() {
        TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);
        ticks = maxTicks.getValue().intValue();
        wait = 0;
    }

    public int getMaxTicksValue() {
        return maxTicks.getValue().intValue();
    }

    @Override
    public String getMetaData() {
        return (ticks >= maxTicks.getValue().intValue() ? Formatting.GREEN + "" : "") + ticks + Formatting.RESET;
    }
}