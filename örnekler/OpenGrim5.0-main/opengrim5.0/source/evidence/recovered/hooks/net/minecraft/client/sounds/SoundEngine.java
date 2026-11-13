 
















package net.minecraft.client.sounds;

import a.Db;
import a.Dr;
import a.YI;
import b.b;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.DeviceList;
import com.mojang.blaze3d.audio.DeviceTracker;
import com.mojang.blaze3d.audio.Library;
import com.mojang.blaze3d.audio.Listener;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class SoundEngine {
    private static final Marker MARKER = MarkerFactory.getMarker((String)"SOUNDS");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float PITCH_MIN = 0.5f;
    private static final float PITCH_MAX = 2.0f;
    private static final float VOLUME_MIN = 0.0f;
    private static final float VOLUME_MAX = 1.0f;
    private static final int MIN_SOURCE_LIFETIME = 20;
    private static final Set<Identifier> ONLY_WARN_ONCE = Sets.newHashSet();
    public static final String MISSING_SOUND = "FOR THE DEBUG!";
    public static final String OPEN_AL_SOFT_PREFIX = "OpenAL Soft on ";
    public static final int OPEN_AL_SOFT_PREFIX_LENGTH = "OpenAL Soft on ".length();
    private final SoundManager soundManager;
    private final Options options;
    private boolean loaded;
    private final Library library = new Library();
    private final Listener listener = this.library.getListener();
    private final SoundBufferLibrary soundBuffers;
    private final SoundEngineExecutor executor = new SoundEngineExecutor();
    private final ChannelAccess channelAccess = new ChannelAccess(this.library, (Executor)this.executor);
    private int tickCount;
    private DeviceList lastSeenDevices;
    private final DeviceTracker deviceTracker = Library.createDeviceTracker();
    private final Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel = Maps.newHashMap();
    private final Multimap<SoundSource, SoundInstance> instanceBySource = HashMultimap.create();
    private final Object2FloatMap<SoundSource> gainBySource = (Object2FloatMap)Util.make((Object)new Object2FloatOpenHashMap(), object2FloatOpenHashMap -> object2FloatOpenHashMap.defaultReturnValue(1.0f));
    private final List<TickableSoundInstance> tickingSounds = Lists.newArrayList();
    private final Map<SoundInstance, Integer> queuedSounds = Maps.newHashMap();
    private final Map<SoundInstance, Integer> soundDeleteTime = Maps.newHashMap();
    private final List<SoundEventListener> listeners = Lists.newArrayList();
    private final List<TickableSoundInstance> queuedTickableSounds = Lists.newArrayList();
    private final List<Sound> preloadQueue = Lists.newArrayList();

    public SoundEngine(SoundManager soundManager, Options options, ResourceProvider resourceProvider) {
        this.soundManager = soundManager;
        this.options = options;
        this.soundBuffers = new SoundBufferLibrary(resourceProvider);
        this.lastSeenDevices = this.deviceTracker.currentDevices();
    }

    private synchronized void loadLibrary() {
        if (this.loaded) {
            return;
        }
        try {
            String string = (String)this.options.soundDevice().get();
            DeviceList deviceList = this.deviceTracker.currentDevices();
            this.library.init(Options.isSoundDeviceDefault((String)string) ? null : string, deviceList, ((Boolean)this.options.directionalAudio().get()).booleanValue());
            this.listener.reset();
            this.soundBuffers.preload(this.preloadQueue).thenRun(this.preloadQueue::clear);
            this.loaded = true;
            LOGGER.info(MARKER, "Sound engine started");
        }
        catch (RuntimeException runtimeException) {
            LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", (Throwable)runtimeException);
        }
    }

    public void stop(SoundInstance soundInstance) {
        ChannelAccess.ChannelHandle channelHandle;
        if (this.loaded && (channelHandle = this.instanceToChannel.get(soundInstance)) != null) {
            channelHandle.execute(Channel::stop);
        }
    }

    public void stop(Identifier identifier, SoundSource soundSource) {
        if (soundSource != null) {
            for (SoundInstance soundInstance : this.instanceBySource.get((Object)soundSource)) {
                if (identifier != null && !soundInstance.getIdentifier().equals((Object)identifier)) continue;
                this.stop(soundInstance);
            }
        } else if (identifier == null) {
            this.stopAll();
        } else {
            for (SoundInstance soundInstance : this.instanceToChannel.keySet()) {
                if (!soundInstance.getIdentifier().equals((Object)identifier)) continue;
                this.stop(soundInstance);
            }
        }
    }

    public void destroy() {
        if (this.loaded) {
            this.stopAll();
            this.soundBuffers.clear();
            this.library.cleanup();
            this.loaded = false;
        }
    }

    public boolean isActive(SoundInstance soundInstance) {
        if (!this.loaded) {
            return false;
        }
        if (this.soundDeleteTime.containsKey(soundInstance) && this.soundDeleteTime.get(soundInstance) <= this.tickCount) {
            return true;
        }
        return this.instanceToChannel.containsKey(soundInstance);
    }

    public void tick(boolean bl) {
        if (this.shouldChangeDevice()) {
            this.reload();
        }
        if (!bl) {
            this.tickInGameSound();
        } else {
            this.tickMusicWhenPaused();
        }
        this.channelAccess.scheduleTick();
    }

    public void reload() {
        ONLY_WARN_ONCE.clear();
        for (SoundEvent soundEvent : BuiltInRegistries.SOUND_EVENT) {
            Identifier identifier;
            if (soundEvent == SoundEvents.EMPTY || this.soundManager.getSoundEvent(identifier = soundEvent.location()) != null) continue;
            LOGGER.warn("Missing sound for event: {}", (Object)BuiltInRegistries.SOUND_EVENT.getKey((Object)soundEvent));
            ONLY_WARN_ONCE.add(identifier);
        }
        this.destroy();
        this.loadLibrary();
    }

    public void removeEventListener(SoundEventListener soundEventListener) {
        this.listeners.remove(soundEventListener);
    }

    public void addEventListener(SoundEventListener soundEventListener) {
        this.listeners.add(soundEventListener);
    }

    public void updateSource(Camera camera) {
        if (!this.loaded || !camera.isInitialized()) {
            return;
        }
        ListenerTransform listenerTransform = new ListenerTransform(camera.position(), new Vec3(camera.forwardVector()), new Vec3(camera.upVector()));
        this.executor.execute(() -> this.listener.setTransform(listenerTransform));
    }

    public void refreshCategoryVolume(SoundSource soundSource) {
        if (!this.loaded) {
            return;
        }
        this.instanceToChannel.forEach((soundInstance, channelHandle) -> {
            if (soundSource == soundInstance.getSource() || soundSource == SoundSource.MASTER) {
                float f = this.calculateVolume((SoundInstance)soundInstance);
                channelHandle.execute(channel -> channel.setVolume(f));
            }
        });
    }

    public List<String> getAvailableSoundDevices() {
        return this.deviceTracker.currentDevices().allDevices();
    }

    public void getSoundCacheDebugStats(SoundBufferLibrary.DebugOutput debugOutput) {
        this.soundBuffers.enumerate(debugOutput);
    }

    public void emergencyShutdown() {
        if (this.loaded) {
            this.library.cleanup();
        }
    }

    public void pauseAllExcept(SoundSource ... soundSourceArray) {
        if (!this.loaded) {
            return;
        }
        for (Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> entry : this.instanceToChannel.entrySet()) {
            if (List.of(soundSourceArray).contains(entry.getKey().getSource())) continue;
            entry.getValue().execute(Channel::pause);
        }
    }

    private static boolean shouldLoopManually(SoundInstance soundInstance) {
        return soundInstance.isLooping() && SoundEngine.requiresManualLooping(soundInstance);
    }

    private void tickInGameSound() {
        ++this.tickCount;
        this.queuedTickableSounds.stream().filter(SoundInstance::canPlaySound).forEach(this::play);
        this.queuedTickableSounds.clear();
        for (TickableSoundInstance object2 : this.tickingSounds) {
            if (!object2.canPlaySound()) {
                this.stop((SoundInstance)object2);
            }
            object2.tick();
            if (object2.isStopped()) {
                this.stop((SoundInstance)object2);
                continue;
            }
            float f = this.calculateVolume((SoundInstance)object2);
            float f2 = this.calculatePitch((SoundInstance)object2);
            Vec3 vec3 = new Vec3(object2.getX(), object2.getY(), object2.getZ());
            ChannelAccess.ChannelHandle channelHandle = this.instanceToChannel.get(object2);
            if (channelHandle == null) continue;
            channelHandle.execute(channel -> {
                channel.setVolume(f);
                channel.setPitch(f2);
                channel.setSelfPosition(vec3);
            });
        }
        Iterator<Object> iterator = this.instanceToChannel.entrySet().iterator();
        while (iterator.hasNext()) {
            int n;
            Map.Entry entry = (Map.Entry)iterator.next();
            ChannelAccess.ChannelHandle channelHandle = (ChannelAccess.ChannelHandle)entry.getValue();
            SoundInstance soundInstance = (SoundInstance)entry.getKey();
            if (!channelHandle.isStopped() || (n = this.soundDeleteTime.get(soundInstance).intValue()) > this.tickCount) continue;
            if (SoundEngine.shouldLoopManually(soundInstance)) {
                this.queuedSounds.put(soundInstance, this.tickCount + soundInstance.getDelay());
            }
            iterator.remove();
            LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", (Object)channelHandle);
            this.soundDeleteTime.remove(soundInstance);
            try {
                this.instanceBySource.remove((Object)soundInstance.getSource(), (Object)soundInstance);
            }
            catch (RuntimeException runtimeException) {
            }
            if (!(soundInstance instanceof TickableSoundInstance)) continue;
            this.tickingSounds.remove(soundInstance);
        }
        Iterator<Map.Entry<SoundInstance, Integer>> iterator2 = this.queuedSounds.entrySet().iterator();
        while (iterator2.hasNext()) {
            Map.Entry<SoundInstance, Integer> entry = iterator2.next();
            if (this.tickCount < entry.getValue()) continue;
            SoundInstance soundInstance = entry.getKey();
            if (soundInstance instanceof TickableSoundInstance) {
                TickableSoundInstance tickableSoundInstance = (TickableSoundInstance)soundInstance;
                tickableSoundInstance.tick();
            }
            this.play(soundInstance);
            iterator2.remove();
        }
    }

    private static boolean requiresManualLooping(SoundInstance soundInstance) {
        return soundInstance.getDelay() > 0;
    }

    private static boolean shouldLoopAutomatically(SoundInstance soundInstance) {
        return soundInstance.isLooping() && !SoundEngine.requiresManualLooping(soundInstance);
    }

    private boolean shouldChangeDevice() {
        if (this.library.isCurrentDeviceDisconnected()) {
            LOGGER.info("Audio device was lost!");
            this.deviceTracker.forceRefresh();
            return true;
        }
        this.deviceTracker.tick();
        boolean bl = false;
        DeviceList deviceList = this.deviceTracker.currentDevices();
        if (!deviceList.equals((Object)this.lastSeenDevices)) {
            String string;
            String string2 = this.library.currentDeviceName();
            if (!deviceList.allDevices().contains(string2)) {
                LOGGER.info("Current audio device has disapeared!");
                bl = true;
            }
            if (Options.isSoundDeviceDefault((String)(string = (String)this.options.soundDevice().get()))) {
                String string3 = deviceList.defaultDevice();
                if (!Objects.equals(string2, string3)) {
                    LOGGER.info("System default audio device has changed!");
                    bl = true;
                }
            } else if (!Objects.equals(string2, string) && deviceList.allDevices().contains(string)) {
                LOGGER.info("Preferred audio device has become available!");
                bl = true;
            }
            this.lastSeenDevices = deviceList;
        }
        return bl;
    }

    private void tickMusicWhenPaused() {
        Iterator<Map.Entry<SoundInstance, ChannelAccess.ChannelHandle>> iterator = this.instanceToChannel.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> entry = iterator.next();
            ChannelAccess.ChannelHandle channelHandle = entry.getValue();
            SoundInstance soundInstance = entry.getKey();
            if (soundInstance.getSource() != SoundSource.MUSIC || !channelHandle.isStopped()) continue;
            iterator.remove();
            LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", (Object)channelHandle);
            this.soundDeleteTime.remove(soundInstance);
            this.instanceBySource.remove((Object)soundInstance.getSource(), (Object)soundInstance);
        }
    }

    private float calculatePitch(SoundInstance soundInstance) {
        return Mth.clamp((float)soundInstance.getPitch(), (float)0.5f, (float)2.0f);
    }

    private float calculateVolume(float f, SoundSource soundSource) {
        return Mth.clamp((float)f, (float)0.0f, (float)1.0f) * Mth.clamp((float)this.options.getFinalSoundSourceVolume(soundSource), (float)0.0f, (float)1.0f) * this.gainBySource.getFloat((Object)soundSource);
    }

    private float calculateVolume(SoundInstance soundInstance) {
        return this.calculateVolume(soundInstance.getVolume(), soundInstance.getSource());
    }

    public ListenerTransform getListenerTransform() {
        return this.listener.getTransform();
    }

    public void requestPreload(Sound sound) {
        this.preloadQueue.add(sound);
    }

    public PlayResult play(SoundInstance soundInstance) {
        Sound sound;
        b b2 = new b(true);
        if (Dr.p()) {
            b2.d((Object)PlayResult.NOT_STARTED);
        } else {
            YI yI = new YI(Db.C((SoundInstance)soundInstance));
            yI.R();
            if (yI.w()) {
                b2.d((Object)PlayResult.NOT_STARTED);
            }
        }
        if (b2.a()) {
            return (PlayResult)b2.b();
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
            this.redirect$bdf000$fabric-sound-api-v1$getStream(soundBufferLibrary, identifier2, bl5, soundInstance).thenAccept(audioStream -> channelHandle.execute(channel -> {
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

    public void stopAll() {
        if (this.loaded) {
            this.executor.shutDown();
            this.instanceToChannel.clear();
            this.channelAccess.clear();
            this.queuedSounds.clear();
            this.tickingSounds.clear();
            this.instanceBySource.clear();
            this.soundDeleteTime.clear();
            this.queuedTickableSounds.clear();
            this.gainBySource.clear();
            this.executor.startUp();
        }
    }

    public void playDelayed(SoundInstance soundInstance, int n) {
        b b2 = new b(true);
        if (Dr.p()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.queuedSounds.put(soundInstance, this.tickCount + n);
    }

    public void queueTickingSound(TickableSoundInstance tickableSoundInstance) {
        b b2 = new b(true);
        if (Dr.p()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.queuedTickableSounds.add(tickableSoundInstance);
    }

    
    private CompletableFuture redirect$bdf000$fabric-sound-api-v1$getStream(SoundBufferLibrary soundBufferLibrary, Identifier identifier, boolean bl, SoundInstance soundInstance) {
        return soundInstance.getAudioStream(soundBufferLibrary, identifier, bl);
    }

    public String getChannelDebugString() {
        return this.library.getChannelDebugString();
    }

    public void resume() {
        if (this.loaded) {
            this.channelAccess.executeOnChannels(stream -> stream.forEach(Channel::unpause));
        }
    }

    public void updateCategoryVolume(SoundSource soundSource, float f) {
        this.gainBySource.put((Object)soundSource, Mth.clamp((float)f, (float)0.0f, (float)1.0f));
        this.refreshCategoryVolume(soundSource);
    }
}
