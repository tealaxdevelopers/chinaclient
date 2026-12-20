package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.gui.screens.PresetScreen;
import dev.tealaxdev.china.client.audio.BuiltinSound;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PermanentModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.IdentifierSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

public class SettingsModule extends PermanentModule {
   public final Setting<String> prefixSetting;
   private final Setting<NamedIdentifier> startupSetting;
   private final Setting<Boolean> presetsSetting;

   private static void updateCommandPrefix(SettingsModule owner, String prefixValue) {
      if (prefixValue == null || prefixValue.isBlank()) {
         // CommandRegistry ignores a blank prefix and keeps the old one, so the
         // setting would silently diverge from the live prefix (and an empty
         // prefix makes every chat input look like a command). Restore it.
         owner.prefixSetting.setValue(CommandRegistry.getPrefix());
         return;
      }
      if (!prefixValue.equals(CommandRegistry.getPrefix())) {
         CommandRegistry.setPrefix(prefixValue);
      }
   }

   public NamedIdentifier getStartupSound() {
      return this.startupSetting.getValue();
   }

   public SettingsModule() {
      super("Settings", "Client's global settings.", ModuleCategory.CLIENT, new String[0]);
      this.prefixSetting = this.add(new StringSetting(("Prefix"), ";"));
      this.startupSetting = this.add(new IdentifierSetting(("Startup"), BuiltinSound.BLIP.getIdentifier()));
      this.presetsSetting = this.add(new BooleanSetting(("Presets"), true));
      this.prefixSetting.setChangeCallback(() -> {
         String prefixValue = this.prefixSetting.getValue();
         updateCommandPrefix(this, prefixValue);
      });
      this.presetsSetting.setChangeCallback(() -> {
         if (!this.presetsSetting.getValue()) {
            this.presetsSetting.setValue(true);
            // Config load runs inside the Minecraft constructor: no screen
            // can be opened before the client is fully initialized.
            if (Module.isClientReady()) {
               (new PresetScreen()).open();
            }
         }
      });
      this.prefixSetting.setExcludedFromConfig(true);
   }

   public enum MultiplierOption implements NamedEntry {
      NONE("None", 0),
      X2("X2", 2),
      X4("X4", 4),
      X8("X8", 8);

      private final String displayName;
      private final int multiplier;

      MultiplierOption(String displayName, int multiplier) {
         this.displayName = displayName;
         this.multiplier = multiplier;
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      public int getMultiplier() {
         return this.multiplier;
      }
   }
}
