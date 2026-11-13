/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.client;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PermanentModule;
import dev.tealaxdev.china.client.modules.movement.SafeWalkModule;
import dev.tealaxdev.china.client.modules.movement.StepModule;
import dev.tealaxdev.china.client.modules.player.AutoToolModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.Setting;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.IWorldData;
import baritone.api.cache.Waypoint;
import baritone.api.utils.BetterBlockPos;
import java.awt.Color;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;

public class BaritoneModule extends PermanentModule {
   private static StepModule step;
   private static AutoToolModule autoTool;
   private static SafeWalkModule safeWalk;
   private final Setting<Boolean> freeLookSetting;
   private final Setting<Boolean> backFillSetting;
   private final Setting<Boolean> logOnArrivalSetting;
   private final Setting<Boolean> assumeEnabledSetting;
   private final Setting<Boolean> censorCoordsSetting;
   private final Setting<Boolean> replaceColorsSetting;
   private final Setting<Color> colorSetting;
   private final Setting<Color> goalSetting;
   private final Setting<Boolean> deathWaypointsSetting;
   private BlockPos pendingDeathPosition;
   private List<AssumedSetting> assumedSettings;

   static {

      step = ClientContext.getModule(StepModule.class);
      autoTool = ClientContext.getModule(AutoToolModule.class);
      safeWalk = ClientContext.getModule(SafeWalkModule.class);
   }

   private List<AssumedSetting> getAssumedSettings() {
      if (this.assumedSettings == null) {
         this.assumedSettings = AssumedSetting.create(step, autoTool, safeWalk);
      }

      return this.assumedSettings;
   }

   @EventHandler
   private void onMinecraftTick(MinecraftTickEvent event) {
      if (!ClientContext.baritoneBridge.isAvailable()) {
         return;
      }
      Settings settings = BaritoneAPI.getSettings();

      Settings.Setting targetSetting = settings.disconnectOnArrival;
      targetSetting.value = this.logOnArrivalSetting.getValue();
      targetSetting = settings.backfill;
      Setting<Boolean> backFillSetting = this.backFillSetting;
      targetSetting.value = backFillSetting.getValue();
      targetSetting = settings.freeLook;
      Setting<Boolean> freeLookSetting = this.freeLookSetting;
      targetSetting.value = freeLookSetting.getValue();
      targetSetting = settings.censorCoordinates;
      targetSetting.value = this.censorCoordsSetting.getValue();
      targetSetting = settings.censorRanCommands;
      targetSetting.value = this.censorCoordsSetting.getValue();
      Setting<Boolean> replaceColorsSetting = this.replaceColorsSetting;
      Boolean replaceColors = replaceColorsSetting.getValue();
      if (replaceColors) {
         Setting<Color> pathColorSetting = this.colorSetting;
         Color configuredPathColor = pathColorSetting.getValue();

         Color pathColor = ColorUtils.withAlpha(
            configuredPathColor, 255
         );
         Setting<Color> goalColorSetting = this.goalSetting;
         Color configuredGoalColor = goalColorSetting.getValue();

         Color goalColor = ColorUtils.withAlpha(
            configuredGoalColor, 255
         );
         settings.colorBestPathSoFar.value = pathColor;
         settings.colorGoalBox.value = goalColor;
         settings.colorInvertedGoalBox.value = goalColor;
         settings.colorCurrentPath.value = pathColor;
         settings.colorMostRecentConsidered.value = pathColor;
         settings.colorBlocksToBreak.value = pathColor;
         settings.colorBlocksToPlace.value = pathColor;
         settings.colorBlocksToWalkInto.value = pathColor;
         settings.colorNextPath.value = pathColor;
         targetSetting = settings.pathRenderLineWidthPixels;

         targetSetting.value = (1.5F);
         targetSetting = settings.goalRenderLineWidthPixels;

         targetSetting.value = (1.5F);
      }

      Setting<Boolean> assumeEnabledSetting = this.assumeEnabledSetting;
      Boolean assumeEnabled = assumeEnabledSetting.getValue();
      if (assumeEnabled) {
         this.getAssumedSettings().forEach(AssumedSetting::sync);
      }

      // Keep Baritone's own death listener in sync with the client setting and
      // add the waypoint ourselves if that listener missed this death.
      settings.doDeathWaypoints.value = this.deathWaypointsSetting.getValue();
      this.savePendingDeathWaypoint();
   }

   @EventHandler(priority = -100)
   private void onPacketReceive(PacketEvent.Receive event) {
      if (!(event.getPacket() instanceof ClientboundPlayerCombatKillPacket packet)) {
         return;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null || packet.playerId() != player.getId()) {
         return;
      }
      // Remembered here and written on the next tick: Baritone's own death
      // listener runs while the packet is handled and must win the race so we
      // do not create a duplicate waypoint.
      this.pendingDeathPosition = player.blockPosition();
   }

   private void savePendingDeathWaypoint() {
      if (this.pendingDeathPosition == null) {
         return;
      }
      BlockPos deathPosition = this.pendingDeathPosition;
      this.pendingDeathPosition = null;
      if (!this.deathWaypointsSetting.getValue()) {
         return;
      }

      try {
         IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
         IWorldData world = baritone.getWorldProvider().getCurrentWorld();
         if (world == null || world.getWaypoints() == null) {
            return;
         }

         BetterBlockPos death = new BetterBlockPos(deathPosition);
         long now = System.currentTimeMillis();
         for (IWaypoint waypoint : world.getWaypoints().getByTag(IWaypoint.Tag.DEATH)) {
            // Baritone saves during packet handling; a fresh DEATH waypoint is
            // that save, even if its rounded position differs by one block.
            if (waypoint.getLocation().equals(death)
               || now - waypoint.getCreationTimestamp() < 5000L) {
               return;
            }
         }

         world.getWaypoints().addWaypoint(new Waypoint("death", IWaypoint.Tag.DEATH, death));
         ChatUtils.printChat(
            Component.literal("Death position saved."),
            ChatUtils.createSignature(0xDEA7),
            ChatUtils.MessagePriority.HIGH
         );
      } catch (Throwable failure) {
         ClientAccess.logger.warn("Could not save the Baritone death waypoint", failure);
      }
   }

   public static void bindModuleDependencies(ModuleRegistry registry) {
      step = (StepModule)registry.getModule(
         StepModule.class
      );
      autoTool = (AutoToolModule)registry.getModule(
         AutoToolModule.class
      );
      safeWalk = (SafeWalkModule)registry.getModule(
         SafeWalkModule.class
      );
   }

   public BaritoneModule() {
      super("Baritone", "Manages baritone settings.", ModuleCategory.CLIENT, new String[0]);
      this.freeLookSetting = this.add(new BooleanSetting(("FreeLook"), true));
      this.backFillSetting = this.add(new BooleanSetting("BackFill", false));
      this.logOnArrivalSetting = this.add(new BooleanSetting("LogOnArrival", false));
      this.deathWaypointsSetting = this.add(new BooleanSetting("DeathWaypoints", false));
      this.assumeEnabledSetting = this.add(new BooleanSetting("AssumeEnabled", false));
      this.censorCoordsSetting = this.add(new BooleanSetting("CensorCoords", false));
      BooleanSetting replaceColorsSetting = new BooleanSetting("ReplaceColors", true);
      replaceColorsSetting.markVisibilityDependency();
      this.replaceColorsSetting = this.add(replaceColorsSetting);
      this.colorSetting = this.add(new ColorSetting(("Color"), new Color(-4351489, true)).dependsOn(this.replaceColorsSetting));
      this.goalSetting = this.add(new ColorSetting("Goal", new Color(-4351489, true)).dependsOn(this.replaceColorsSetting));
      if (ClientContext.baritoneBridge.isAvailable()) {
         Settings.Setting chatControlSetting = BaritoneAPI.getSettings().chatControl;
         chatControlSetting.value = (false);
      }
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   private static class AssumedSetting {
      private final Function<Settings, Settings.Setting<Boolean>> settingSelector;
      private final Supplier<Boolean> moduleEnabled;
      private boolean lastEnabledValue;

      private static List<AssumedSetting> create(StepModule step, AutoToolModule autoTool, SafeWalkModule safeWalk) {
         return List.of(
            new AssumedSetting(settings -> settings.assumeStep, step::isToggled),
            new AssumedSetting(settings -> settings.assumeExternalAutoTool, autoTool::isToggled),
            new AssumedSetting(settings -> settings.assumeSafeWalk, safeWalk::isToggled)
         );
      }

      private AssumedSetting(Function<Settings, Settings.Setting<Boolean>> settingSelector, Supplier<Boolean> moduleEnabled) {
         this.settingSelector = settingSelector;
         this.moduleEnabled = moduleEnabled;
         this.lastEnabledValue = this.getSetting().value;
      }

      public void sync() {
         boolean enabled = this.moduleEnabled.get();
         if (enabled) {
            this.getSetting().value = true;
            this.lastEnabledValue = true;
         } else if (this.lastEnabledValue) {
            this.getSetting().value = false;
            this.lastEnabledValue = false;
         }
      }

      private Settings.Setting<Boolean> getSetting() {
         return this.settingSelector.apply(BaritoneAPI.getSettings());
      }

   }
}
