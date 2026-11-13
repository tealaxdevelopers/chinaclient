package me.itsmahir.traceware.api.mixins.world;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.entity.EntitySpawnEvent;
import me.itsmahir.traceware.client.modules.impl.miscellaneous.SoundBlockerModule;
import me.itsmahir.traceware.client.modules.impl.visuals.atmosphere.AtmosphereModule;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void getSkyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> info) {
        if (TraceWare.MODULE_MANAGER.getModule(AtmosphereModule.class).isToggled() && TraceWare.MODULE_MANAGER.getModule(AtmosphereModule.class).modifySky.getValue()) {
            info.setReturnValue(TraceWare.MODULE_MANAGER.getModule(AtmosphereModule.class).skyTint.getColor().getRGB());
        }
    }

    @Inject(method = "addEntity", at = @At(value = "HEAD"))
    private void addEntity(Entity entity, CallbackInfo info) {
        TraceWare.EVENT_HANDLER.post(new EntitySpawnEvent(entity));
    }

    private static boolean shouldCancelSound(SoundBlockerModule module, Identifier soundId) {
        if (!module.isToggled() || soundId == null) return false;
        String id = soundId.toString();
        for (String whitelistId : module.sounds.getWhitelistIds()) {
            if (whitelistId.equals(id)) return true;
        }
        return false;
    }

    @Inject(method = "playSound(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V", at = @At("HEAD"), cancellable = true)
    private void playSound(double x, double y, double z, SoundEvent sound, SoundCategory category, float volume, float pitch, boolean useDistance, CallbackInfo info) {
        if (shouldCancelSound(TraceWare.MODULE_MANAGER.getModule(SoundBlockerModule.class), Registries.SOUND_EVENT.getId(sound))) {
            info.cancel();
        }
    }

    @Inject(method = "playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V", at = @At("HEAD"), cancellable = true)
    private void playSound(PlayerEntity except, double x, double y, double z, RegistryEntry<SoundEvent> sound, SoundCategory category, float volume, float pitch, long seed, CallbackInfo info) {
        if (shouldCancelSound(TraceWare.MODULE_MANAGER.getModule(SoundBlockerModule.class), sound.getKey().map(key -> key.getValue()).orElse(null))) {
            info.cancel();
        }
    }

    @Inject(method = "playSoundFromEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V", at = @At("HEAD"), cancellable = true)
    private void playSoundFromEntity(PlayerEntity except, Entity entity, RegistryEntry<SoundEvent> sound, SoundCategory category, float volume, float pitch, long seed, CallbackInfo info) {
        if (shouldCancelSound(TraceWare.MODULE_MANAGER.getModule(SoundBlockerModule.class), sound.getKey().map(key -> key.getValue()).orElse(null))) {
            info.cancel();
        }
    }

    @Inject(method = "playSoundFromEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V", at = @At("HEAD"), cancellable = true)
    private void playSoundFromEntity(Entity entity, SoundEvent sound, SoundCategory category, float volume, float pitch, CallbackInfo info) {
        if (shouldCancelSound(TraceWare.MODULE_MANAGER.getModule(SoundBlockerModule.class), Registries.SOUND_EVENT.getId(sound))) {
            info.cancel();
        }
    }
}