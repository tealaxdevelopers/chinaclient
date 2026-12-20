package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.SoundEnginePlayEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class SoundBlockerModule extends Module {
   private final Setting<Set<SoundEvent>> soundsSetting;

   public SoundBlockerModule() {
      super("SoundBlocker", "Blocks certain sounds from being played.", ModuleCategory.MISC, new String[0]);
      this.soundsSetting = this.add(new RegistrySetSetting<>("Sounds", BuiltInRegistries.SOUND_EVENT, new SoundEvent[0]));
   }

   @EventHandler
   private void onSoundEnginePlayEvent(SoundEnginePlayEvent event) {
      // Runs on the sound thread while the ClickGUI can edit the live set.
      Set<SoundEvent> blockedSounds = new HashSet<>(this.soundsSetting.getValue());
      for (SoundEvent sound : blockedSounds) {
         Identifier blockedIdentifier = sound.location();
         SoundInstance playingSound = event.getSoundInstance();
         if (playingSound != null && blockedIdentifier.equals(playingSound.getIdentifier())) {
            event.cancel();
            break;
         }
      }
   }
}
