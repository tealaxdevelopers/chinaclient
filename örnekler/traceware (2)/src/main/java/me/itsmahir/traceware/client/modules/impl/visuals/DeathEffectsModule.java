package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerDeathEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;

@RegisterModule(name = "DeathEffects", description = "Renders certain effects on players when they die.", category = Module.Category.VISUALS)
public class DeathEffectsModule extends Module {

    public ModeSetting mode = new ModeSetting("Mode", "The effect that will be rendered.", "Lightning", new String[]{"Lightning"});

    @SubscribeEvent
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (mode.getValue().equals("Lightning")) {
            LightningEntity entity = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);

            entity.setPosition(event.getPlayer().getPos());
            entity.setId(-701);

            mc.world.addEntity(entity);
        }
    }
}