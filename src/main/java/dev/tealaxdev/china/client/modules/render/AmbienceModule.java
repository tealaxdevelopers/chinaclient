package dev.tealaxdev.china.client.modules.render;


import java.util.function.Predicate;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.render.ShaderPass;
import dev.tealaxdev.china.client.managers.ShaderRegistry;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.GameOptionsOverrides;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.tealaxdev.china.mixin.DimensionTypeAccessor;
import java.awt.Color;
import java.util.Calendar;
import java.util.function.Supplier;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.biome.Biome.Precipitation;

public class AmbienceModule extends Module {
   private static AmbienceModule instance;

   public static AmbienceModule getInstance() {
      if (instance == null) {
         instance = ClientContext.getModule(AmbienceModule.class);
      }
      return instance;
   }

   public final Setting<BrightnessChoice> brightnessSetting;
   public final Setting<Color> colorSetting;
   public final Setting<Boolean> occlusionSetting;
   public final Setting<Color> occlusionColorSetting;
   public final Setting<Boolean> worldTimeSetting;
   final Setting<Boolean> syncSetting;
   private final Setting<Float> timeSetting;
   public final Setting<Boolean> worldWeatherSetting;
   public final Setting<WeatherChoice> weatherSetting;
   public final Setting<Boolean> weatherAlwaysSetting;
   public final Setting<Integer> opacitySetting;
   public final Setting<Boolean> fieldDepthSetting;
   public final Setting<Float> strengthSetting;
   private RenderTarget depthRenderTarget;
   private AmbienceModule.BrightnessChoice previousBrightness;
   // Safe default: a disable that runs before the first capture must never
   // restore 0.0 (a pitch-black world) over the player's real gamma.
   private double savedGamma = 0.5D;
   private boolean weatherOverrideSuppressed;
   private float weatherOpacityMultiplier = 1.0F;
   private ServerTimeSnapshot serverTimeSnapshot;

   @Override
   public void onEnable() {
      instance = this;
      Options options = ClientAccess.mc().options;
//#if MC_1_21_11
      if (options != null) {
         OptionInstance<Double> gammaOption = options.gamma();
         if (gammaOption != null) {
            this.savedGamma = captureSafeGamma(gammaOption);
         }
      }
//#else
      if (options != null) {
         OptionInstance<Double> gammaOption = options.gamma();
         if (gammaOption != null) {
            this.savedGamma = captureSafeGamma(gammaOption);
         }
      }
//#endif
      if (ClientAccess.mc().level != null) {
         this.serverTimeSnapshot = new ServerTimeSnapshot(
//#if MC_1_21_11
            ClientAccess.mc().level.getGameTime(), ClientAccess.mc().level.getDayTime()
//#else
            ClientAccess.mc().level.getGameTime(), ClientAccess.mc().level.getOverworldClockTime()
//#endif
         );
      } else {
         this.serverTimeSnapshot = null;
      }
   }

   @Override
   public void onToggle() {
      this.refreshWeatherOpacity();
      if (ClientAccess.mc().levelRenderer != null) {
         Setting<BrightnessChoice> brightnessOption = this.brightnessSetting;
         if (brightnessOption.getValue() == AmbienceModule.BrightnessChoice.SCREEN) {
            LevelRenderer levelRenderer = ClientAccess.mc().levelRenderer;
            //#if MC_26_2
            levelRenderer.invalidateCompiledGeometry(
               ClientAccess.mc().level,
               ClientAccess.mc().options,
               ClientAccess.mc().gameRenderer.mainCamera(),
               ClientAccess.mc().getBlockColors()
            );
            //#else
            levelRenderer.allChanged();
            //#endif
         }
      }
   }

   @Override
   public void onDisable() {
      if (!this.isWorldUnavailable()) {
         LocalPlayer effectPlayer = ClientAccess.mc().player;
         Holder nightVision = MobEffects.NIGHT_VISION;
         MobEffectInstance effect = effectPlayer.getEffect(nightVision);
         if (effect != null && effect.getAmplifier() == getNightVisionAmplifier()) {
            effectPlayer.removeEffect(nightVision);
         }
      }

      if (this.serverTimeSnapshot != null && ClientAccess.mc().level != null) {
//#if MC_1_21_11
         ClientAccess.mc().level.setTimeFromServer(
            this.serverTimeSnapshot.gameTime(), this.serverTimeSnapshot.dayTime(), true
         );
//#else
         ClientAccess.mc().level.setTimeFromServer(this.serverTimeSnapshot.dayTime());
//#endif
      }

      Options options = ClientAccess.mc().options;
//#if MC_1_21_11
      if (options != null) {
         OptionInstance<Double> gammaOption = options.gamma();
         if (gammaOption != null) {
            double gammaToRestore = this.savedGamma;
            GameOptionsOverrides.forceSetOptionValue(gammaOption, gammaToRestore);
         }
      }
//#else
      if (options != null) {
         OptionInstance<Double> gammaOption = options.gamma();
         if (gammaOption != null) {
            double gammaToRestore = this.savedGamma;
            GameOptionsOverrides.forceSetOptionValue(gammaOption, gammaToRestore);
         }
      }
//#endif
   }

   /**
    * The fullbright override (1000.0) is deliberately outside the vanilla
    * gamma slider range. It must never become the value we later restore as
    * the player's own brightness, otherwise disabling the module would leave
    * fullbright active (and the saved value would keep failing to serialize).
    */
   private static double captureSafeGamma(OptionInstance<Double> gammaOption) {
      double capturedGamma = gammaOption.get();
      return capturedGamma >= 0.0D && capturedGamma <= 1.0D ? capturedGamma : 0.5D;
   }

   /**
    * Applies the fullbright gamma every render frame in addition to the local
    * player tick. A window focus change can pause/stall local ticks while the
    * renderer keeps running; without this the lightmap uniform can briefly
    * fall back to a stale, non-fullbright gamma and produce the periodic
    * flash seen on the Vulkan instance. Idempotent, no callback side effects.
    */
   private boolean usesGammaOverride() {
      AmbienceModule.BrightnessChoice brightness = this.brightnessSetting.getValue();
      return brightness == AmbienceModule.BrightnessChoice.GAMMA
         || (brightness == AmbienceModule.BrightnessChoice.SCREEN && RenderUtils.isVulkan());
   }

   public void applyGammaOverride() {
      // This runs from the per-frame render hook for the whole session, so the
      // module toggle must be part of the gate. Without it the default GAMMA
      // strategy forced the fullbright value on even with Ambience disabled;
      // on 26.1.2 the lightmap shader uses the gamma value as an unbounded mix
      // factor, so the stale out-of-range value saturated the entire world to
      // white (HUD unaffected, it never samples the lightmap).
      if (this.isWorldUnavailable()
         || !this.isToggled()
         || !this.usesGammaOverride()) {
         return;
      }
      Options options = ClientAccess.mc().options;
      if (options == null) {
         return;
      }
      OptionInstance<Double> gammaOption = options.gamma();
      if (gammaOption != null) {
         GameOptionsOverrides.forceSetOptionValue(gammaOption, 1000.0D);
      }
   }

   public static void applyGammaOverrideFromRender() {
      AmbienceModule ambience = ClientContext.getModule(AmbienceModule.class);
      if (ambience != null) {
         ambience.applyGammaOverride();
      }
   }

   public void updateServerTimeSnapshot(long gameTime, long dayTime) {
      this.serverTimeSnapshot = new ServerTimeSnapshot(gameTime, dayTime);
   }

   public long getWorldTime() {
      Setting<Boolean> syncOption = this.syncSetting;
      if (syncOption.getValue()) {
         Calendar calendar = Calendar.getInstance();

         float timeTicks = calendar.get(11);

         float minutes = calendar.get(12);

         timeTicks += minutes / 6e+01F;

         timeTicks *= 1e+03F;

         return (long)(timeTicks + 1.8e+04F);
      } else {
         float configuredTimeTicks = this.timeSetting.getValue();

         configuredTimeTicks *= 1e+03F;

         return (long)(configuredTimeTicks + 1.8e+04F);
      }
   }

   public RenderTarget getDepthRenderTarget() {
      return this.depthRenderTarget;
   }

   public boolean isWeatherOverrideSuppressed() {
      return this.weatherOverrideSuppressed;
   }

   /**
    * Precomputed weather opacity multiplier. The weather renderer asks for
    * this for every rain column, so the setting lookups are done once per
    * tick instead of in the hot path.
    */
   public float getWeatherOpacityMultiplier() {
      return this.weatherOpacityMultiplier;
   }

   private void refreshWeatherOpacity() {
      boolean active = this.isToggled()
         && this.worldWeatherSetting != null && this.worldWeatherSetting.getValue()
         && this.opacitySetting != null;
      this.weatherOpacityMultiplier = active ? this.opacitySetting.getValue() / 100.0F : 1.0F;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.refreshWeatherOpacity();
      if (this.isWorldUnavailable()) {
         return;
      }
      Setting<Boolean> worldTimeOption = this.worldTimeSetting;
//#if MC_1_21_11
      if (worldTimeOption != null && worldTimeOption.getValue() && ClientAccess.mc().level != null) {

//#else
      if (worldTimeOption != null && worldTimeOption.getValue() && ClientAccess.mc().level != null) {
//#endif
         long worldTime = this.getWorldTime();
         DimensionTypeAccessor dimensionType = (DimensionTypeAccessor)(Object)ClientAccess.mc().level.dimensionType();
//#if MC_1_21_11
         ClientAccess.mc().level.setTimeFromServer(worldTime, worldTime, false);
//#else
         ClientAccess.mc().level.setTimeFromServer(worldTime);
//#endif
         if (dimensionType != null) {
//#if MC_1_21_8
            dimensionType.cnclient$setFixedTime(java.util.OptionalLong.empty());
//#else
            dimensionType.cnclient$setFixedTime(false);
//#endif
         }
      }

      Setting<BrightnessChoice> gammaBrightnessOption = this.brightnessSetting;
//#if MC_1_21_11
      if (this.usesGammaOverride()) {
//#else
      if (gammaBrightnessOption != null && gammaBrightnessOption.getValue() == AmbienceModule.BrightnessChoice.GAMMA) {
//#endif
         Options options = ClientAccess.mc().options;
//#if MC_1_21_11
         OptionInstance<Double> gammaOption = options.gamma();
         GameOptionsOverrides.forceSetOptionValue(gammaOption, 1000.0D);
      } else {
         Setting<BrightnessChoice> potionBrightnessOption = this.brightnessSetting;
         if (potionBrightnessOption.getValue() == AmbienceModule.BrightnessChoice.POTION) {
            LocalPlayer playerToCheck = ClientAccess.mc().player;
//#else
         if (options != null) {
            OptionInstance<Double> gammaOption = options.gamma();
            if (gammaOption != null) {
               GameOptionsOverrides.forceSetOptionValue(gammaOption, 1000.0D);
            }
         }
      } else if (gammaBrightnessOption != null && gammaBrightnessOption.getValue() == AmbienceModule.BrightnessChoice.POTION) {
         LocalPlayer playerToCheck = ClientAccess.mc().player;
         if (playerToCheck != null) {
//#endif
            Holder effectToCheck = MobEffects.NIGHT_VISION;
            if (!playerToCheck.hasEffect(effectToCheck)) {
//#if MC_1_21_11
               LocalPlayer effectPlayerCapture = ClientAccess.mc().player;
//#else
//#endif
               MobEffectInstance nightVisionEffect = new MobEffectInstance(
                  MobEffects.NIGHT_VISION, -1, getNightVisionAmplifier()
               );
//#if MC_1_21_11
               effectPlayerCapture.addEffect(nightVisionEffect);
//#else
               playerToCheck.addEffect(nightVisionEffect);
//#endif
            }
         }
      }
   }

   private static int getNightVisionAmplifier() {
      return 68;
   }

   @EventHandler(priority = 10)
   public void onBeforeDepthClear(WorldRenderEvent.BeforeDepthClear event) {
      Setting<Boolean> depthOption = this.fieldDepthSetting;
//#if MC_1_21_11
      if (depthOption != null && depthOption.getValue()) {
//#else
      if (depthOption != null && depthOption.getValue()) {
//#endif
         this.depthRenderTarget = ClientAccess.mc().getMainRenderTarget();
//#if MC_1_21_11
         if (event != null && event.getPoseStack() != null) {
            RenderUtils renderUtils = RenderUtils.INSTANCE;
            renderUtils.fillRect(
               event.getPoseStack(), 0.0F, 0.0F, 0.0F, 0.0F, -1
            );
         }
//#else
         if (event != null && event.getPoseStack() != null) {
            RenderUtils renderUtils = RenderUtils.INSTANCE;
            renderUtils.fillRect(
               event.getPoseStack(), 0.0F, 0.0F, 0.0F, 0.0F, -1
            );
         }
//#endif
         ShaderRegistry registry = ClientContext.shaderRegistry;
//#if MC_1_21_11
         if (registry == null) {
            return;
//#else
         if (registry != null) {
            String shaderName = "dof";
            ShaderPass depthPass = registry.getPass(shaderName);
            if (depthPass != null) {
               Runnable depthDraw = () -> {};
               depthPass.render(depthDraw);
            }
//#endif
         }
//#if MC_1_21_11
         String shaderName = "dof";
         ShaderPass depthPass = registry.getPass(shaderName);
         if (depthPass == null) {
            return;
         }
         Runnable depthDraw = () -> {};
         depthPass.render(depthDraw);
//#else
//#endif
      }
   }

   public Object withWeatherOverrideSuppressed(Supplier supplier) {
      this.weatherOverrideSuppressed = true;
//#if MC_1_21_11
      Object result;
      try {
         result = supplier.get();
      } finally {
         // A throw must not leave weather override suppressed for the rest
         // of the session (the 26.1.2 branch already used try/finally).
         this.weatherOverrideSuppressed = false;
      }
      return result;
//#else
      try {
         return supplier.get();
      } finally {
         this.weatherOverrideSuppressed = false;
      }
//#endif
   }

   public AmbienceModule() {
      super(
         "Ambience",
         "Changes several ambient things.",
         ModuleCategory.RENDER,
         new String[]{"fullbright"}
      );
//#if MC_1_21_11
//#else
      instance = this;
//#endif
      this.brightnessSetting = this.add(new EnumSetting<>("Brightness", AmbienceModule.BrightnessChoice.GAMMA));
      Predicate<Object> screenColorVisibility = ignored -> this.brightnessSetting.getValue() == AmbienceModule.BrightnessChoice.SCREEN;
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-1, true), screenColorVisibility));
      Predicate<Object> occlusionVisibility = ignored -> (this.brightnessSetting.getValue()).supportsOcclusion();
      this.occlusionSetting = this.add(new BooleanSetting("Occlusion", false, occlusionVisibility).markVisibilityDependency());
      this.occlusionColorSetting = this.add(new ColorSetting("Color", new Color(-1, true)).dependsOn(this.occlusionSetting));
      this.worldTimeSetting = this.add(new BooleanSetting("WorldTime", false).markVisibilityDependency());
      this.syncSetting = this.add(new BooleanSetting("Sync", false).dependsOn(this.worldTimeSetting));
      Predicate<Object> timeVisibility = ignored -> this.worldTimeSetting.isExpanded() && !this.syncSetting.getValue();
      this.timeSetting = this.add(new NumberSetting<>("Time", 0.0F, 0.0F, 24.0F, timeVisibility).withUnit("h"));
      this.worldWeatherSetting = this.add(new BooleanSetting("WorldWeather", false).markVisibilityDependency());
      this.weatherSetting = this.add(new EnumSetting<>("Weather", AmbienceModule.WeatherChoice.CLEAR).dependsOn(this.worldWeatherSetting));
      Predicate<Object> alwaysVisibility = ignored -> (this.weatherSetting.getValue()).supportsPrecipitation();
      this.weatherAlwaysSetting = this.add(new BooleanSetting("Always", false, alwaysVisibility).dependsOn(this.worldWeatherSetting));
      this.opacitySetting = this.add(new NumberSetting<>("Opacity", 100, 0, 100).withUnit("%").dependsOn(this.worldWeatherSetting));
      this.worldWeatherSetting.setChangeCallback(this::refreshWeatherOpacity);
      this.opacitySetting.setChangeCallback(this::refreshWeatherOpacity);
      this.fieldDepthSetting = this.add(new BooleanSetting("FieldDepth", false).markVisibilityDependency());
      this.strengthSetting = this.add(new NumberSetting<>("Strength", 10.0F, 1.0F, 20.0F).dependsOn(this.fieldDepthSetting));
      Setting<BrightnessChoice> brightnessForCallback = this.brightnessSetting;
      Runnable brightnessChangeCallback = () -> {
         AmbienceModule.BrightnessChoice previousBrightnessCapture = this.previousBrightness;
         Setting<BrightnessChoice> changedBrightnessOption = this.brightnessSetting;
//#if MC_1_21_11
//#else
         Options options = ClientAccess.mc().options;
//#endif
         if (previousBrightnessCapture != changedBrightnessOption.getValue()
            && (this.previousBrightness
               == AmbienceModule.BrightnessChoice.GAMMA
               || (this.previousBrightness == AmbienceModule.BrightnessChoice.SCREEN && RenderUtils.isVulkan()))) {
//#if MC_1_21_11
            if (ClientAccess.mc().options != null) {
               OptionInstance<Double> restoreGammaOption = ClientAccess.mc().options.gamma();
               if (restoreGammaOption != null) {
                  double gammaToRestore = this.savedGamma;
                  GameOptionsOverrides.forceSetOptionValue(restoreGammaOption, gammaToRestore);
               }
            }
         } else if (ClientAccess.mc().options != null) {
            OptionInstance<Double> captureGammaOption = ClientAccess.mc().options.gamma();
            if (captureGammaOption != null) {
               this.savedGamma = captureSafeGamma(captureGammaOption);
            }
//#else
            if (options != null) {
               OptionInstance<Double> restoreGammaOption = options.gamma();
               if (restoreGammaOption != null) {
                  double gammaToRestore = this.savedGamma;
                  GameOptionsOverrides.forceSetOptionValue(restoreGammaOption, gammaToRestore);
               }
            }
         } else if (options != null) {
            OptionInstance<Double> captureGammaOption = options.gamma();
            if (captureGammaOption != null) {
               this.savedGamma = captureSafeGamma(captureGammaOption);
            }
//#endif
         }

         this.previousBrightness = this.brightnessSetting.getValue();
         if (!this.isWorldUnavailable()) {
            LocalPlayer playerToCheck = ClientAccess.mc().player;
            Holder effectToCheck = MobEffects.NIGHT_VISION;
            if (playerToCheck.hasEffect(effectToCheck)) {
               LocalPlayer playerForEffect = ClientAccess.mc().player;
               Holder effectToGet = MobEffects.NIGHT_VISION;
               MobEffectInstance nightVisionEffect = playerForEffect.getEffect(effectToGet);
               int effectAmplifier = nightVisionEffect.getAmplifier();

               int expectedAmplifier = 68;
               if (effectAmplifier == expectedAmplifier) {
                  LocalPlayer playerForRemoval = ClientAccess.mc().player;
                  Holder effectToRemove = MobEffects.NIGHT_VISION;
                  playerForRemoval.removeEffect(effectToRemove);
               }
            }
         }
      };
      brightnessForCallback.setChangeCallback(brightnessChangeCallback);
      Setting<Boolean> worldTimeForCallback = this.worldTimeSetting;
      Runnable worldTimeChangeCallback = () -> {
         Setting<Boolean> worldTimeOption = this.worldTimeSetting;
         if (worldTimeOption.getValue()) {
            return;
         }
         if (this.serverTimeSnapshot != null && ClientAccess.mc().level != null) {
//#if MC_1_21_11
            ClientAccess.mc().level.setTimeFromServer(
               this.serverTimeSnapshot.gameTime(), this.serverTimeSnapshot.dayTime(), false
            );
//#else
            ClientAccess.mc().level.setTimeFromServer(this.serverTimeSnapshot.dayTime());
//#endif
            this.serverTimeSnapshot = null;
         }
      };
      worldTimeForCallback.setChangeCallback(worldTimeChangeCallback);
      this.previousBrightness = this.brightnessSetting.getValue();
      this.occlusionColorSetting.setConfigName("OcclusionColor");

      this.setDrawn(false);
   }

   private record ServerTimeSnapshot(long gameTime, long dayTime) {
   }

   public enum BrightnessChoice implements NamedEntry {
      SCREEN("Screen"),
      GAMMA("Gamma"),
      POTION("Potion"),
      NONE("None");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      BrightnessChoice(String displayName) {
         this.displayName = displayName;
      }

      public boolean supportsOcclusion() {
         return this == NONE || this == POTION;
      }
   }

   public enum WeatherChoice implements NamedEntry {
      VANILLA("Vanilla", null),
      CLEAR("Clear", Precipitation.NONE),
      SNOW("Snow", Precipitation.SNOW),
      RAIN("Rain", Precipitation.RAIN);

      private final String displayName;
      private final Precipitation precipitation;

      public Precipitation getPrecipitation() {
         return this.precipitation;
      }

      public boolean supportsPrecipitation() {
         return this.getPrecipitation() != null && this.getPrecipitation() != Precipitation.NONE;
      }

      @Override
      public String getName() {
         return this.displayName;
      }

      WeatherChoice(String displayName, Precipitation precipitation) {
         this.displayName = displayName;
         this.precipitation = precipitation;
      }
   }
}

