package dev.tealaxdev.china.client.modules;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.Toggleable;
import dev.tealaxdev.china.client.render.text.LanguageTable;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.utils.inventory.RegistryContainer;
import dev.tealaxdev.china.client.events.ModuleToggleEvent;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.Setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.ChatFormatting;

public class Module extends NamedFeature implements Toggleable, ClientAccess, RegistryContainer, JsonConfigurable {
   private final String descriptionTranslationKey;
   private final ModuleCategory category;
   private final List<Setting<?>> settings;
   private final String[] aliases;
   private Keybind keybind;
   private Keybind secondaryKeybind;
   private boolean enabled;
   private boolean drawn;
   private boolean workInProgress;
   private boolean ignoreEnabledState;
   // Config load runs inside the Minecraft constructor: options, renderer and
   // world fields are still unassigned there, so enable() only records the
   // module as enabled and the side effects (event subscription, onToggle,
   // onEnable) run from the first client tick.
   private static volatile boolean clientReady;
   private boolean activationPending;

   public Module(String name, String description, ModuleCategory category, String... aliases) {
      super(name);
      this.descriptionTranslationKey = "descriptions.modules." + this.getName();
      this.settings = new ArrayList<>();
      this.keybind = Keybind.UNBOUND;
      this.secondaryKeybind = Keybind.UNBOUND;
      this.drawn = true;
      this.category = category;
      this.setDescription(description);
      String[] suppliedAliases = Objects.requireNonNullElseGet(aliases, () -> new String[0]);
      this.aliases = Arrays.copyOf(suppliedAliases, suppliedAliases.length + 1);
      this.aliases[suppliedAliases.length] = name;
   }

   public Module(String name, ModuleCategory category, String... aliases) {
      this(name, "", category, aliases);
   }

   public <S extends Setting<?>> S add(S setting) {
      this.register(setting);
      return setting;
   }

   public <S extends Setting<?>> S add(S setting, Setting<?> precedingSetting) {
      int precedingIndex = this.settings.indexOf(precedingSetting);
      int insertionIndex = precedingIndex < 0 ? this.settings.size() : precedingIndex + 1;
      this.settings.add(insertionIndex, setting);
      return setting;
   }

   public boolean register(Setting<?> setting) {
      return this.settings.add(setting);
   }

   @Override
   public void enable() {
      if (this.isToggled()) {
         return;
      }
      this.enabled = true;
      if (!clientReady) {
         this.activationPending = true;
         return;
      }
      this.applyActivation();
   }

   /**
    * Whether the client finished constructing and reached its first tick.
    *
    * <p>Modules restored from config are enabled while {@code Minecraft} is
    * still inside its constructor; enabling side effects must wait until the
    * client fields they touch exist.</p>
    */
   public static boolean isClientReady() {
      return clientReady;
   }

   /**
    * Opens the activation gate. Called once from the first client tick.
    */
   public static void markClientReady() {
      clientReady = true;
   }

   /**
    * Runs the deferred enable side effects after the client became ready.
    *
    * <p>No-op for modules that were not enabled while the gate was closed,
    * were disabled again in the meantime, or already activated.</p>
    */
   public void applyPendingActivation() {
      if (this.activationPending && this.enabled) {
         this.applyActivation();
      }
   }

   private void applyActivation() {
      this.activationPending = false;
      ClientAccess.eventBus.subscribe(this);
      EventBus eventBus = ClientAccess.eventBus;
      ModuleToggleEvent toggleEvent = new ModuleToggleEvent(this);
      eventBus.post(toggleEvent);
      this.onToggle();
      this.onEnable();
   }

   public boolean unregister(Setting<?> setting) {
      return this.settings.remove(setting);
   }

   public String[] getAliases() {
      return this.aliases;
   }

   public String getInfo() {
      return null;
   }

   @Override
   public boolean isToggled() {
      return this.enabled;
   }

   public void onEnable() {
   }

   public void onToggle() {
   }

   public boolean isWip() {
      return this.workInProgress;
   }

   public boolean isDrawn() {
      return this.drawn;
   }

   public void setKeybind(Keybind keybind) {
      this.keybind = keybind;
   }

   protected void setWip(boolean workInProgress) {
      this.workInProgress = workInProgress;
   }

   public Keybind getKeybind() {
      return this.keybind;
   }

   public Keybind getSecondaryKeybind() {
      return this.secondaryKeybind;
   }

   public void modifySecondaryKeybind(Function<Keybind, Keybind> modifier) {
      this.secondaryKeybind = modifier.apply(this.secondaryKeybind);
   }

   public void onDisable() {
   }

   public void setDrawn(boolean drawn) {
      this.drawn = drawn;
   }

   @Override
   public String getDescription() {
      LanguageTable languageTable = ClientContext.languageTable;
      String translationKey = this.descriptionTranslationKey;
      String defaultDescription = super.getDescription();
      return languageTable.getTranslationOrDefault(translationKey, defaultDescription);
   }

   private static JsonElement findSettingJson(JsonObject settingsJson, String targetName) {
      if (settingsJson.has(targetName)) {
         return settingsJson.get(targetName);
      }
      String cleanTarget = targetName.replace(" ", "").replace("-", "").replace("_", "").toLowerCase(java.util.Locale.ROOT);
      for (java.util.Map.Entry<String, JsonElement> entry : settingsJson.entrySet()) {
         String key = entry.getKey();
         if (key.equalsIgnoreCase(targetName)) {
            return entry.getValue();
         }
         String cleanKey = key.replace(" ", "").replace("-", "").replace("_", "").toLowerCase(java.util.Locale.ROOT);
         if (cleanKey.equals(cleanTarget)) {
            return entry.getValue();
         }
      }
      return null;
   }

   protected static String defaultSignature(Setting<?> setting) {
      Object defaultValue = setting.getDefaultValue();
      if (defaultValue instanceof Number number) {
         return Double.toString(number.doubleValue());
      }
      if (defaultValue instanceof Boolean || defaultValue instanceof String) {
         return String.valueOf(defaultValue);
      }
      return null;
   }

   private static boolean isUntouchedOldDefault(JsonObject moduleJson, Setting<?> setting, JsonElement savedValue) {
      String currentDefault = defaultSignature(setting);
      if (currentDefault == null || !(moduleJson.get("defaults") instanceof JsonObject defaultsJson)) {
         return false;
      }
      JsonElement savedDefault = defaultsJson.get(setting.getConfigName());
      if (savedDefault == null || !savedDefault.isJsonPrimitive() || !savedValue.isJsonPrimitive()) {
         return false;
      }
      String oldDefault = savedDefault.getAsString();
      if (oldDefault.equals(currentDefault)) {
         return false;
      }
      try {
         if (setting.getDefaultValue() instanceof Number) {
            return Double.compare(savedValue.getAsDouble(), Double.parseDouble(oldDefault)) == 0;
         }
         return savedValue.getAsString().equals(oldDefault);
      } catch (RuntimeException invalid) {
         return false;
      }
   }

   @Override
   public void fromJson(JsonElement json) {
      json = dev.tealaxdev.china.client.config.LegacyBranding.migrateModule(getName(), json);
      if (!(json instanceof JsonObject moduleJson)) {
         return;
      }
      if (moduleJson.has("settings") && moduleJson.get("settings") instanceof JsonObject settingsJson) {
         Iterator<Setting<?>> settingsIterator = this.getSettings().iterator();
         while (settingsIterator.hasNext()) {
            Setting<?> setting = settingsIterator.next();
            if (setting.isExcludedFromConfig()) {
               continue;
            }
            JsonElement settingJson = findSettingJson(settingsJson, setting.getConfigName());
            if (settingJson == null) {
               continue;
            }
            if (isUntouchedOldDefault(moduleJson, setting, settingJson)) {
               // The user never changed this setting and its default has since been updated: keep the new default.
               continue;
            }
            try {
               setting.fromJson(settingJson);
            } catch (Exception invalidSetting) {
               // One malformed setting must not abort loading the rest of the module.
            }
         }
      }
      if (moduleJson.has("drawn")) {
         this.setDrawn(moduleJson.get("drawn").getAsBoolean());
      }
      if (moduleJson.has("key")) {
         Function<Keybind, Keybind> keybindModifier = keybind -> {
            int keyCode = moduleJson.get("key").getAsInt();
            Keybind codedKeybind = keybind.withCode(keyCode);
            Keybind.Mode mode = moduleJson.has("state")
               ? Keybind.Mode.fromSerializedName(moduleJson.get("state").getAsString())
               : Keybind.Mode.TOGGLE;
            return codedKeybind.withMode(mode);
         };
         this.modifyKeybind(keybindModifier);
      }
      if (moduleJson.has("mouse")) {
         Function<Keybind, Keybind> mouseModifier = keybind -> keybind.withMouse(moduleJson.get("mouse").getAsBoolean());
         this.modifyKeybind(mouseModifier);
      }
      if (moduleJson.has("key2")) {
         Function<Keybind, Keybind> secondaryModifier = keybind -> {
            int keyCode = moduleJson.get("key2").getAsInt();
            Keybind codedKeybind = keybind.withCode(keyCode);
            Keybind.Mode mode = moduleJson.has("state2")
               ? Keybind.Mode.fromSerializedName(moduleJson.get("state2").getAsString())
               : Keybind.Mode.TOGGLE;
            return codedKeybind.withMode(mode);
         };
         this.modifySecondaryKeybind(secondaryModifier);
      }
      if (moduleJson.has("mouse2")) {
         Function<Keybind, Keybind> secondaryMouseModifier = keybind -> keybind.withMouse(moduleJson.get("mouse2").getAsBoolean());
         this.modifySecondaryKeybind(secondaryMouseModifier);
      }
      if (moduleJson.has("enabled") && !this.ignoreEnabledState) {
         this.setToggled(moduleJson.get("enabled").getAsBoolean());
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject moduleJson = new JsonObject();
      if (!this.ignoreEnabledState) {
         moduleJson.addProperty("enabled", this.enabled);
      }
      moduleJson.addProperty("key", this.keybind.code());
      moduleJson.addProperty("state", this.keybind.mode().getSerializedName());
      moduleJson.addProperty("mouse", this.keybind.mouse());
      moduleJson.addProperty("key2", this.secondaryKeybind.code());
      moduleJson.addProperty("state2", this.secondaryKeybind.mode().getSerializedName());
      moduleJson.addProperty("mouse2", this.secondaryKeybind.mouse());
      moduleJson.addProperty("drawn", this.drawn);
      JsonObject settingsJson = new JsonObject();
      Iterator<Setting<?>> settingsIterator = this.getSettings().iterator();
      while (settingsIterator.hasNext()) {
         Setting<?> setting = settingsIterator.next();
         if (!setting.isExcludedFromConfig()) {
            String configName = setting.getConfigName();
            JsonElement settingJson = setting.toJson();
            settingsJson.add(configName, settingJson);
         }
      }
      moduleJson.add("settings", settingsJson);
      JsonObject defaultsJson = new JsonObject();
      for (Setting<?> setting : this.getSettings()) {
         String signature = defaultSignature(setting);
         if (signature != null && !setting.isExcludedFromConfig()) {
            defaultsJson.addProperty(setting.getConfigName(), signature);
         }
      }
      moduleJson.add("defaults", defaultsJson);
      return moduleJson;
   }

   public JsonElement toPresetJson() {
      JsonElement base = this.toJson();
      if (!(base instanceof JsonObject moduleJson)) {
         return base;
      }
      moduleJson.remove("defaults");
      JsonElement settingsElement = moduleJson.get("settings");
      if (settingsElement instanceof JsonObject settingsJson) {
         for (Setting<?> setting : this.getSettings()) {
            if (setting.isExcludedFromPresets()) {
               settingsJson.remove(setting.getConfigName());
            }
         }
      }
      return moduleJson;
   }

   public ModuleCategory getCategory() {
      return this.category;
   }

   @Override
   public void disable() {
      if (!this.isToggled()) {
         return;
      }
      if (this.activationPending) {
         // Never activated: drop the queued activation without firing the
         // enable/disable lifecycle the module never observed.
         this.activationPending = false;
         this.enabled = false;
         return;
      }
      ClientAccess.eventBus.unsubscribe(this);
      this.enabled = false;
      EventBus eventBus = ClientAccess.eventBus;
      ModuleToggleEvent toggleEvent = new ModuleToggleEvent(this);
      eventBus.post(toggleEvent);
      this.onToggle();
      this.onDisable();
   }

   public String getInfoString() {
      AliasRegistry aliasRegistry = ClientContext.aliasRegistry;
      String moduleAlias = AliasRegistry.getModuleAlias(aliasRegistry, this);
      String infoSuffix;
      if (this.getInfo() != null) {
         String openingColor = String.valueOf(ChatFormatting.GRAY);
         String infoColor = String.valueOf(ChatFormatting.WHITE);
         String info = this.getInfo();
         String closingColor = String.valueOf(ChatFormatting.GRAY);
         infoSuffix = openingColor + " [" + infoColor + info + closingColor + "]";
      } else {
         infoSuffix = "";
      }
      return moduleAlias + infoSuffix;
   }

   public void modifyKeybind(Function<Keybind, Keybind> modifier) {
      this.keybind = modifier.apply(this.keybind);
   }

   @Override
   public String getConfigName() {
      return this.getName();
   }

   protected void ignoreState() {
      this.ignoreEnabledState = true;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   @Override
   public boolean unregister(Object entry) {
      return this.unregister((Setting<?>)entry);
   }

   @Override
   public boolean register(Object entry) {
      return this.register((Setting<?>)entry);
   }

   @Override
   public Collection getRegistry() {
      return this.getSettings();
   }

}
