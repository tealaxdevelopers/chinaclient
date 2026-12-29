package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.gui.GuiStyle;
import dev.tealaxdev.china.client.gui.screens.ClickGuiScreen;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.gui.CursorType;
import dev.tealaxdev.china.client.render.text.LanguageTable;
import dev.tealaxdev.china.client.utils.world.Season;
import dev.tealaxdev.china.client.audio.BuiltinSound;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.IdentifierSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.platform.Window;
import java.awt.Color;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import org.lwjgl.glfw.GLFW;

public final class UIModule extends Module {
   public static UIModule INSTANCE;
   private final AtomicBoolean panelResetPending = new AtomicBoolean(false);
   private final Setting<Boolean> resetSetting;
   public final Setting<ShapeChoice> shapeSetting;
   public final Setting<StyleChoice> styleSetting;
   public final Setting<Float> animSpeedSetting;
   public final Setting<Float> scaleSetting;
   public final Setting<Boolean> snowSetting;
   public final Setting<Boolean> descriptionsSetting;
   final Setting<LanguageChoice> languageSetting;
   public final Setting<Boolean> settingsSetting;
   public final Setting<Boolean> elementsSetting;
   public final Setting<Boolean> aeroSetting;
   public final Setting<Boolean> liquidGlassSetting;
   public final Setting<Boolean> frostedSetting;
   public final Setting<Boolean> elementGradientSetting;
   public final Setting<Boolean> lineSetting;
   public final Setting<Boolean> bindsSetting;
   public final Setting<Boolean> gearSetting;
   public final Setting<Boolean> soundsSetting;
   public final Setting<Boolean> hoverSetting;
   public final Setting<NamedIdentifier> hoverSoundSetting;
   public final Setting<Float> hoverVolumeSetting;
   public final Setting<Boolean> leftClickSetting;
   public final Setting<NamedIdentifier> leftClickSoundSetting;
   public final Setting<Float> leftClickVolumeSetting;
   public final Setting<Boolean> rightClickSetting;
   public final Setting<NamedIdentifier> rightClickSoundSetting;
   public final Setting<Float> rightClickVolumeSetting;
   public final Setting<Boolean> textSetting;
   public final Setting<Color> textColorSetting;
   public final Setting<Color> enabledColorSetting;
   final Setting<Boolean> colorsSetting;
   public final Setting<Color> colorSetting;
   public final Setting<Color> backgroundSetting;
   public final Setting<Color> buttonSetting;
   public final Setting<Color> enabledSetting;
   public final Setting<Color> tintSetting;
   public final Setting<Color> gradientColorSetting;

   @Override
   public void onEnable() {
      if (this.isWorldUnavailable() || ClientAccess.mc().screen instanceof ClickGuiScreen) {
         return;
      }
      if (ClientAccess.mc().screen instanceof ChatScreen) {
         TaskScheduler guiScheduler = ClientContext.taskScheduler;
         Runnable guiOpenTask = () -> {
            ClickGuiScreen deferredScreen = ClientContext.getClickGui();
            deferredScreen.open();
         };
         guiScheduler.scheduleRotationTask(guiOpenTask, 0);
      } else {
         ClickGuiScreen screen = ClientContext.getClickGui();
         screen.open();
      }
   }

   @Override
   public Keybind getKeybind() {
      Keybind keybind = super.getKeybind();
      if (keybind.mode() != Keybind.Mode.TOGGLE) {
         keybind = keybind.withMode(Keybind.Mode.TOGGLE);
         this.setKeybind(keybind);
      }
      return keybind;
   }

   @Override
   public void onDisable() {
      if (ClientAccess.mc().screen instanceof ClickGuiScreen) {
         ClientContext.getClickGui()
            .closeWithTransition();
      }
   }

   @EventHandler
   private void onMinecraftTick(MinecraftTickEvent event) {
      Minecraft minecraft = ClientAccess.mc();
      Window window = minecraft.getWindow();
      if (window == null) {
         return;
      }
      long windowHandle = window.handle();
      if (GLFW.glfwGetMouseButton(windowHandle, 0) == 1) {
         return;
      }
      AtomicBoolean pendingReset = this.panelResetPending;
      if (!pendingReset.get()) {
         return;
      }
      ClickGuiScreen screen = ClientContext.getClickGui();
      screen.resetPanelPositions();
      this.resetSetting.setValue(true);
      this.panelResetPending.set(false);
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (!(ClientAccess.mc().screen instanceof ClientScreen)) {
         this.toggle();
      }
   }

   @EventHandler
   private static void onCursorTick(MinecraftTickEvent event) {
      if (!(ClientAccess.mc().screen instanceof ClientScreen)) {
         CursorType cursor = CursorType.STANDARD;
         cursor.apply();
      }
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundDisconnectPacket) {
         // Receive is posted from the network thread; disable() runs the module
         // lifecycle and may close the ClickGui screen, which is client-thread
         // work only.
         ClientAccess.mc().execute(this::disable);
      }
   }

   public boolean isLiquidGlassActive() {
      return this.liquidGlassSetting.getValue() && !GuiStyle.isFuturePlus()
         || this.styleSetting.getValue() == StyleChoice.FULLLIQUID;
   }

   public float getAnimationSpeed() {
      return this.animSpeedSetting.getValue();
   }

   public UIModule() {
      super("UI", "Displays the client's click gui.", ModuleCategory.CLIENT, new String[0]);
      this.resetSetting = this.add(new BooleanSetting(("Reset"), true));
      this.shapeSetting = this.add(new EnumSetting<>("Shape", UIModule.ShapeChoice.CURRENT));
      this.styleSetting = this.add(new EnumSetting<>(("Style"), UIModule.StyleChoice.PLAIN));
      this.animSpeedSetting = this.add(new NumberSetting<>("AnimSpeed", 1.0F, 0.5F, 2.5F));
      this.scaleSetting = this.add(new NumberSetting<>("Scale", 1.0F, 0.1F, 2.0F,
         ignored -> !GuiStyle.isFuturePlus()));
      this.snowSetting = this.add(new BooleanSetting("Snow", true));
      BooleanSetting descriptionsOption = new BooleanSetting("Descriptions", true);
      descriptionsOption.markVisibilityDependency();
      this.descriptionsSetting = this.add(descriptionsOption);
      this.languageSetting = this.add(new EnumSetting<>("Language", UIModule.LanguageChoice.ENGLISH)
         .dependsOn(this.descriptionsSetting));
      this.settingsSetting = this.add(new BooleanSetting("Settings", true)
         .dependsOn(this.descriptionsSetting));
      BooleanSetting elementsOption = new BooleanSetting("Elements", true);
      elementsOption.markAsGroup();
      elementsOption.markVisibilityDependency();
      this.elementsSetting = this.add(elementsOption);
      this.aeroSetting = this.add(new BooleanSetting("Aero", true,
         ignored -> !GuiStyle.isFullLiquid() && !GuiStyle.isFuturePlus() && this.elementsSetting.isExpanded()));
      this.liquidGlassSetting = this.add(new BooleanSetting("LiquidGlass", true,
         ignored -> !GuiStyle.isFullLiquid() && !GuiStyle.isFuturePlus() && this.elementsSetting.isExpanded()));
      this.frostedSetting = this.add(new BooleanSetting("Frosted", false,
         ignored -> this.elementsSetting.isExpanded() && this.isLiquidGlassActive()));
      this.elementGradientSetting = this.add(new BooleanSetting("Gradient", true,
         ignored -> !GuiStyle.isFullLiquid() && this.elementsSetting.isExpanded()));
      Predicate<Object> lineVisibility = ignored -> this.elementsSetting.isExpanded()
         && !GuiStyle.isFullLiquid();
      this.lineSetting = this.add(new BooleanSetting("Line", true, lineVisibility));
      Predicate<Object> bindsVisibility = ignored -> this.elementsSetting.isExpanded();
      this.bindsSetting = this.add(new BooleanSetting("Binds", false, bindsVisibility));
      Predicate<Object> gearVisibility = ignored -> this.elementsSetting.isExpanded()
         && !GuiStyle.isFullLiquid() && !GuiStyle.isFuturePlus();
      this.gearSetting = this.add(new BooleanSetting("Gear", true, gearVisibility));
      BooleanSetting soundsOption = new BooleanSetting("Sounds", true, ignored -> !GuiStyle.isFullLiquid());
      soundsOption.markAsGroup();
      soundsOption.markVisibilityDependency();
      this.soundsSetting = this.add(soundsOption);
      Predicate<Object> hoverVisibility = ignored -> this.soundsSetting.isExpanded();
      BooleanSetting hoverOption = new BooleanSetting("Hover", true, hoverVisibility);
      hoverOption.markVisibilityDependency();
      this.hoverSetting = this.add(hoverOption);
      String hoverSoundKey = "Sound";
      this.hoverSoundSetting = this.add(new IdentifierSetting(hoverSoundKey, BuiltinSound.HOVER.getIdentifier())
         .dependsOn(this.soundsSetting, this.hoverSetting));
      NumberSetting<Float> hoverVolumeOption = new NumberSetting<>("Volume", 0.5F, 0.0F, 1.0F);
      this.hoverVolumeSetting = this.add(hoverVolumeOption.dependsOn(this.soundsSetting, this.hoverSetting));
      Predicate<Object> leftClickVisibility = ignored -> this.soundsSetting.isExpanded();
      BooleanSetting leftClickOption = new BooleanSetting("LeftClick", true, leftClickVisibility);
      leftClickOption.markVisibilityDependency();
      this.leftClickSetting = this.add(leftClickOption);
      this.leftClickSoundSetting = this.add(new IdentifierSetting("Sound", BuiltinSound.CLICK.getIdentifier())
         .dependsOn(this.soundsSetting, this.leftClickSetting));
      NumberSetting<Float> leftClickVolumeOption = new NumberSetting<>("Volume", 0.5F, 0.0F, 1.0F);
      this.leftClickVolumeSetting = this.add(leftClickVolumeOption.dependsOn(this.soundsSetting, this.leftClickSetting));
      Predicate<Object> rightClickVisibility = ignored -> this.soundsSetting.isExpanded();
      BooleanSetting rightClickOption = new BooleanSetting("RightClick", true, rightClickVisibility);
      rightClickOption.markVisibilityDependency();
      this.rightClickSetting = this.add(rightClickOption);
      this.rightClickSoundSetting = this.add(new IdentifierSetting("Sound", BuiltinSound.RCLICK.getIdentifier())
         .dependsOn(this.soundsSetting, this.rightClickSetting));
      NumberSetting<Float> rightClickVolumeOption = new NumberSetting<>("Volume", 0.5F, 0.0F, 1.0F);
      this.rightClickVolumeSetting = this.add(rightClickVolumeOption.dependsOn(this.soundsSetting, this.rightClickSetting));
      BooleanSetting textOption = new BooleanSetting("Text", false, ignored -> !GuiStyle.isFullLiquid());
      textOption.markAsGroup();
      textOption.markVisibilityDependency();
      this.textSetting = this.add(textOption);
      String textColorKey = "TextColor";
      this.textColorSetting = this.add(new ColorSetting(textColorKey, new Color(-1973791, true))
         .dependsOn(this.textSetting));
      this.enabledColorSetting = this.add(new ColorSetting("EnabledColor", new Color(-1, true))
         .dependsOn(this.textSetting));
      BooleanSetting colorsOption = new BooleanSetting("Colors", false, ignored -> !GuiStyle.isFullLiquid());
      colorsOption.markAsGroup();
      colorsOption.markVisibilityDependency();
      this.colorsSetting = this.add(colorsOption);
      Predicate<Object> colorVisibility = ignored -> GuiStyle.isFullLiquid() || this.colorsSetting.isExpanded();
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-2100849420, true), colorVisibility));
      Predicate<Object> backgroundVisibility = ignored -> !GuiStyle.isFullLiquid() && this.colorsSetting.isExpanded();
      this.backgroundSetting = this.add(new ColorSetting("Background", new Color(516396276, true), backgroundVisibility));
      Predicate<Object> buttonVisibility = ignored -> !GuiStyle.isFullLiquid() && this.colorsSetting.isExpanded();
      this.buttonSetting = this.add(new ColorSetting("Button", new Color(1942459636, true), buttonVisibility));
      Predicate<Object> enabledVisibility = ignored -> !GuiStyle.isFullLiquid() && this.colorsSetting.isExpanded();
      this.enabledSetting = this.add(new ColorSetting("Enabled", new Color(1523029236, true), enabledVisibility));
      Predicate<Object> tintVisibility = ignored -> !GuiStyle.isFullLiquid() && this.colorsSetting.isExpanded();
      this.tintSetting = this.add(new ColorSetting("Tint", new Color(1679822128, true), tintVisibility));
      Predicate<Object> gradientColorVisibility = ignored -> !GuiStyle.isFullLiquid() && this.colorsSetting.isExpanded();
      this.gradientColorSetting = this.add(new ColorSetting("Gradient", new Color(264738036, true), gradientColorVisibility));
      Class<UIModule> eventOwner = UIModule.class;
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribeStatic(eventOwner);

      this.ignoreState();

      this.setDrawn(false);
      Function<Keybind, Keybind> keybindTransform = keybind -> {
         return keybind.withCode(344);
      };
      this.modifyKeybind(keybindTransform);
      INSTANCE = this;
      Setting<Boolean> resetCallbackSetting = this.resetSetting;
      Runnable resetChangeCallback = () -> {
         Setting<Boolean> reset = this.resetSetting;
         if (!(reset.getValue())) {
            this.resetSetting.setValue(true);
            if (ClientContext.clickGui != null) {

               ClickGuiScreen screen = ClientContext.getClickGui();

               screen.resetPanelPositions();
            }
         }
      };
      resetCallbackSetting.setChangeCallback(resetChangeCallback);
      Setting<StyleChoice> styleCallbackSetting = this.styleSetting;
      Runnable styleChangeCallback = () -> this.panelResetPending.set(true);
      styleCallbackSetting.setChangeCallback(styleChangeCallback);
      Setting<ShapeChoice> shapeCallbackSetting = this.shapeSetting;
      Runnable shapeChangeCallback = () -> this.panelResetPending.set(true);
      shapeCallbackSetting.setChangeCallback(shapeChangeCallback);
      Setting<LanguageChoice> languageCallbackSetting = this.languageSetting;
      Runnable languageChangeCallback = () -> {
         LanguageTable tableCapture = ClientContext.languageTable;
         Setting<LanguageChoice> language = this.languageSetting;
         UIModule.LanguageChoice selectedLanguage = language.getValue();
         try (InputStream languageStream = selectedLanguage.openStream()) {
            if (languageStream == null) {
               return;
            }
            tableCapture.load(languageStream);
         } catch (java.io.IOException ignored) {
         }
         if (selectedLanguage == LanguageChoice.CHINESE && FontsModule.INSTANCE.isToggled()) {
            FontsModule.INSTANCE.validateFont(false);
         }
      };
      languageCallbackSetting.setChangeCallback(languageChangeCallback);
      this.hoverSoundSetting.setConfigName("HoverSound");
      this.hoverVolumeSetting.setConfigName("HoverVolume");
      this.leftClickSoundSetting.setConfigName("LeftClickSound");
      this.leftClickVolumeSetting.setConfigName("LeftClickVolume");
      this.rightClickSoundSetting.setConfigName("RightClickSound");
      this.rightClickVolumeSetting.setConfigName("RightClickVolume");
      this.backgroundSetting.setConfigName("BgColor");
      this.buttonSetting.setConfigName("BgButton");
      this.enabledSetting.setConfigName("BgEnabled");
      this.gradientColorSetting.setConfigName("GradientColor");
      Season winterCapture = Season.WINTER;
      LocalDate today = LocalDate.now();
      int month = today.getMonthValue();
      if (!winterCapture.containsMonth(month)) {
         this.snowSetting.setValue(false);
         this.unregister(this.snowSetting);
      }
   }

   public enum LanguageChoice implements NamedEntry {
      ENGLISH("English", "en_us"),
      CHINESE("Chinese", "zh_cn"),
      TURKISH("Türkçe", "tr_tr"),
      RUSSIAN("Русский", "ru_ru");

      private final String displayName;
      private final String languageCode;

      public InputStream openStream() {
         String languageCode = this.languageCode;
         return CNClient.class.getResourceAsStream("/assets/cnclient/lang/%s.ini".formatted(languageCode));
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      LanguageChoice(String displayName, String languageCode) {
         this.displayName = displayName;
         this.languageCode = languageCode;
      }
   }

   /**
    * ClickGUI layout shape. CURRENT is the normal row of panels. BOX is a very
    * experimental centered window with categories on the left and modules in
    * two columns; it works with the normal colors and with the full liquid
    * glass look.
    */
   public enum ShapeChoice implements NamedEntry {
      CURRENT("Current"),
      BOX("Box (Experimental)");

      private final String displayName;

      @Override
      public String[] getAliases() {
         if (this == BOX) {
            return new String[]{"Box", "Box (Very Experimental)", "VeryExperimental"};
         }
         return new String[]{"Panels", "Normal"};
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      ShapeChoice(String displayName) {
         this.displayName = displayName;
      }
   }

   public enum StyleChoice implements NamedEntry {
      PLAIN("Plain"),
      SLIM("Slim"),
      EXETER("Exeter"),
      FUTUREPLUS("Future+"),
      FULLLIQUID("Full Liquid");

      private final String displayName;

      public int getHeightPadding() {
         return switch (this) {
            case SLIM, EXETER, FUTUREPLUS -> 3;
            default -> 4;
         };
      }

      public int getWidthPadding() {
         return switch (this) {
            case SLIM -> 4;
            case EXETER, FUTUREPLUS -> 5;
            default -> 7;
         };
      }

      @Override
      public String[] getAliases() {
         if (this == FUTUREPLUS) {
            return new String[]{"FuturePlus", "Future"};
         }
         if (this == FULLLIQUID) {
            return new String[]{"FullLiquid"};
         }
         return new String[0];
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      StyleChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}
