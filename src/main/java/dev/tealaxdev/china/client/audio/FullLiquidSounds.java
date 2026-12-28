package dev.tealaxdev.china.client.audio;

import dev.tealaxdev.china.client.ClientAccess;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import net.minecraft.sounds.SoundSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * UI sounds copied from water.wtf (UiSounds). The same bundled WAV files are
 * played through javax.sound with the same volume per sound and the game's
 * master volume. Used only in the Full Liquid style.
 */
public final class FullLiquidSounds {
   private static final Logger LOGGER = LogManager.getLogger("cnclient Full Liquid Sounds");

   public enum Sound {
      OPEN("woosh.wav", 0.35F),
      CLOSE("woosh.wav", 0.22F),
      CLICK("pop3.wav", 0.55F),
      TOGGLE_ON("pop.wav", 0.5F),
      TOGGLE_OFF("pop3.wav", 0.45F),
      TAB("pop2.wav", 0.35F),
      HOVER("hover.wav", 0.12F),
      DROPDOWN("dropdown.wav", 0.3F),
      POPUP("popup.wav", 0.3F),
      SUCCESS("success.wav", 0.3F);

      final String file;
      final float volume;

      Sound(String file, float volume) {
         this.file = file;
         this.volume = volume;
      }
   }

   private static final String RESOURCE_ROOT = "/assets/cnclient/ui/";
   private static final int POOL = 3;
   private static final long HOVER_GAP_MS = 45L;
   private static final Map<Sound, Clip[]> CLIPS = new EnumMap<>(Sound.class);
   private static final Map<Sound, Integer> NEXT = new EnumMap<>(Sound.class);
   private static boolean loaded;
   private static boolean broken;
   private static long lastHover;

   public static boolean enabled = true;

   private FullLiquidSounds() {
   }

   public static void play(Sound sound) {
      if (!enabled || broken) {
         return;
      }
      if (sound == Sound.HOVER) {
         long now = System.currentTimeMillis();
         if (now - lastHover < HOVER_GAP_MS) {
            return;
         }
         lastHover = now;
      }
      load();
      Clip[] pool = CLIPS.get(sound);
      if (pool == null) {
         return;
      }
      int i = NEXT.getOrDefault(sound, 0);
      NEXT.put(sound, (i + 1) % pool.length);
      Clip clip = pool[i];
      try {
         clip.stop();
         clip.setFramePosition(0);
         gain(clip, sound.volume * master());
         clip.start();
      } catch (Throwable ignored) {
         // A failed clip must never break input handling.
      }
   }

   private static float master() {
      try {
         return ClientAccess.mc().options.getSoundSourceVolume(SoundSource.MASTER);
      } catch (Throwable failure) {
         return 1.0F;
      }
   }

   private static void gain(Clip clip, float linear) {
      if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
         return;
      }
      FloatControl control = (FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
      float db = linear <= 0.0001F ? control.getMinimum() : (float)(20.0D * Math.log10(linear));
      control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), db)));
   }

   private static synchronized void load() {
      if (loaded) {
         return;
      }
      loaded = true;
      int ok = 0;
      for (Sound sound : Sound.values()) {
         Clip[] pool = new Clip[sound == Sound.HOVER || sound == Sound.CLICK ? POOL : 2];
         try {
            for (int i = 0; i < pool.length; i++) {
               try (InputStream raw = FullLiquidSounds.class.getResourceAsStream(RESOURCE_ROOT + sound.file)) {
                  if (raw == null) {
                     throw new IllegalStateException("missing " + sound.file);
                  }
                  AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                  Clip clip = AudioSystem.getClip();
                  clip.open(in);
                  pool[i] = clip;
               }
            }
            CLIPS.put(sound, pool);
            ok++;
         } catch (Throwable failure) {
            LOGGER.warn("UI sound {} unavailable: {}", sound.file, failure.toString());
         }
      }
      if (ok == 0) {
         broken = true;
      }
      LOGGER.info("Full Liquid UI sounds loaded: {}/{}", ok, Sound.values().length);
   }
}
