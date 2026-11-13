 

















package grim.mixins;

import a.Db;
import a.Dr;
import a.YI;
import com.mojang.blaze3d.audio.Library;
import grim.mixin.Mixin;
import java.util.concurrent.CompletableFuture;
import net.minecraft.SharedConstants;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.client.sounds.SoundEngine")
public abstract class SoundEngineMixin {
    
    
    
    private CompletableFuture redirectGetStream(SoundBufferLibrary soundBufferLibrary, Identifier identifier, boolean bl, SoundInstance soundInstance) {
        return soundInstance.getAudioStream(soundBufferLibrary, identifier, bl);
    }

    
    
    public PlayResult play(SoundInstance soundInstance) {
        Sound sound;
        CancellableEvent event = new CancellableEvent(true);
        if (Dr.p()) {
            event.setReturnValue((Object)PlayResult.NOT_STARTED);
        } else {
            YI yI = new YI(Db.C((SoundInstance)soundInstance));
            yI.R();
            if (yI.w()) {
                event.setReturnValue((Object)PlayResult.NOT_STARTED);
            }
        }
        if (event.isCancelled()) {
            return (PlayResult)event.getReturnValue();
        }
        if (!this.loaded) {
            return PlayResult.NOT_STARTED;
        }
        if (!soundInstance.canPlaySound()) {
            return PlayResult.NOT_STARTED;
        }
        WeighedSoundEvents weighedSoundEvents = soundInstance.resolve(this.soundManager);
        Identifier identifier = soundInstance.getIdentifier();
        if (weighedSoundEvents == null) {
            if (ONLY_WARN_ONCE.add(identifier)) {
                LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", (Object)identifier);
            }
            if (!SharedConstants.DEBUG_SUBTITLES) {
                return PlayResult.NOT_STARTED;
            }
            weighedSoundEvents = new WeighedSoundEvents(identifier, MISSING_SOUND);
        }
        if ((sound = soundInstance.getSound()) == SoundManager.INTENTIONALLY_EMPTY_SOUND) {
            return PlayResult.NOT_STARTED;
        }
        if (sound == SoundManager.EMPTY_SOUND) {
            if (ONLY_WARN_ONCE.add(identifier)) {
                LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", (Object)identifier);
            }
            return PlayResult.NOT_STARTED;
        }
        float f = soundInstance.getVolume();
        float f2 = Math.max(f, 1.0f) * (float)sound.getAttenuationDistance();
        SoundSource soundSource = soundInstance.getSource();
        float f3 = this.calculateVolume(f, soundSource);
        float f4 = this.calculatePitch(soundInstance);
        SoundInstance.Attenuation attenuation = soundInstance.getAttenuation();
        boolean bl = soundInstance.isRelative();
        if (!this.listeners.isEmpty()) {
            float f5 = bl || attenuation == SoundInstance.Attenuation.NONE ? Float.POSITIVE_INFINITY : f2;
            for (SoundEventListener soundEventListener : this.listeners) {
                soundEventListener.onPlaySound(soundInstance, weighedSoundEvents, f5);
            }
        }
        boolean bl2 = false;
        if (f3 == 0.0f) {
            if (soundInstance.canStartSilent() || soundSource == SoundSource.MUSIC) {
                bl2 = true;
            } else {
                LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", (Object)sound.getLocation());
                return PlayResult.NOT_STARTED;
            }
        }
        Vec3 vec3 = new Vec3(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ());
        boolean bl3 = SoundEngine.shouldLoopAutomatically(soundInstance);
        boolean bl4 = sound.shouldStream();
        CompletableFuture completableFuture = this.channelAccess.createHandle(sound.shouldStream() ? Library.Pool.STREAMING : Library.Pool.STATIC);
        ChannelAccess.ChannelHandle channelHandle = (ChannelAccess.ChannelHandle)completableFuture.join();
        if (channelHandle == null) {
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                LOGGER.warn("Failed to create new sound handle");
            }
            return PlayResult.NOT_STARTED;
        }
        LOGGER.debug(MARKER, "Playing sound {} for event {}", (Object)sound.getLocation(), (Object)identifier);
        this.soundDeleteTime.put(soundInstance, this.tickCount + 20);
        this.instanceToChannel.put(soundInstance, channelHandle);
        this.instanceBySource.put((Object)soundSource, (Object)soundInstance);
        channelHandle.execute(channel -> {
            channel.setPitch(f4);
            channel.setVolume(f3);
            if (attenuation == SoundInstance.Attenuation.LINEAR) {
                channel.linearAttenuation(f2);
            } else {
                channel.disableAttenuation();
            }
            channel.setLooping(bl3 && !bl4);
            channel.setSelfPosition(vec3);
            channel.setRelative(bl);
        });
        if (!bl4) {
            this.soundBuffers.getCompleteBuffer(sound.getPath()).thenAccept(soundBuffer -> channelHandle.execute(channel -> {
                channel.attachStaticBuffer(soundBuffer);
                channel.play();
            }));
        } else {
            boolean bl5 = bl3;
            Identifier identifier2 = sound.getPath();
            SoundBufferLibrary soundBufferLibrary = this.soundBuffers;
            this.redirectGetStream(soundBufferLibrary, identifier2, bl5, soundInstance).thenAccept(audioStream -> channelHandle.execute(channel -> {
                channel.attachBufferStream(audioStream);
                channel.play();
            }));
        }
        if (soundInstance instanceof TickableSoundInstance) {
            TickableSoundInstance tickableSoundInstance = (TickableSoundInstance)soundInstance;
            this.tickingSounds.add(tickableSoundInstance);
        }
        if (bl2) {
            return PlayResult.STARTED_SILENTLY;
        }
        return PlayResult.STARTED;
    }

    
    public void playDelayed(SoundInstance soundInstance, int n) {
        CancellableEvent event = new CancellableEvent(true);
        if (Dr.p()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.queuedSounds.put(soundInstance, this.tickCount + n);
    }

    
    public void queueTickingSound(TickableSoundInstance tickableSoundInstance) {
        CancellableEvent event = new CancellableEvent(true);
        if (Dr.p()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.queuedTickableSounds.add(tickableSoundInstance);
    }

}
