package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.events.InputPressEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.ExperimentalFeatures;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneBridge;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.Keybind;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.BaritoneModule;
import dev.tealaxdev.china.client.modules.movement.ObstaclePasserModule;
import dev.tealaxdev.china.client.settings.JsonConfigurable;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ModuleRegistry extends Registry<Module> implements ClientAccess, JsonConfigurable {
   private final Object2ObjectOpenHashMap<Class<?>, Module> modulesByClass = new Object2ObjectOpenHashMap<>();

   public List<PlacementModule> getPlacementModules() {
      ArrayList<PlacementModule> placementModules = new ArrayList<>();
      List<Module> registeredModules = (List<Module>)this.entries;
      registeredModules.forEach((Consumer<Module>)module -> {
         if (module instanceof PlacementModule placementModule) {
            placementModules.add(placementModule);
         }
      });
      return placementModules;
   }

   private void registerPathfindingModules() {
      BaritoneBridge bridge = ClientContext.baritoneBridge;
//#if MC_1_21_11
//#else
      if (!bridge.isAvailable()) {
         ClientAccess.logger.info("Baritone is not installed; Baritone-dependent modules and settings stay disabled.");
         return;
      }
//#endif
      BaritoneModule baritoneModule = new BaritoneModule();
      this.registerModule(baritoneModule);
//#if MC_1_21_11
      if (bridge.isAvailable()) {
         ObstaclePasserModule obstaclePasserModule = new ObstaclePasserModule();
         this.registerModule(obstaclePasserModule);
      }
//#else
      ObstaclePasserModule obstaclePasserModule = new ObstaclePasserModule();
      this.registerModule(obstaclePasserModule);
//#endif
   }

   public ModuleRegistry() {
      ClientAccess.eventBus.subscribe(this);
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.AmbienceModule())) throw new IllegalStateException("Registration rejected AmbienceModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AnchorAuraModule())) throw new IllegalStateException("Registration rejected AnchorAuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.AstigmatismModule())) throw new IllegalStateException("Registration rejected AstigmatismModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.AnimationsModule())) throw new IllegalStateException("Registration rejected AnimationsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AnnouncerModule())) throw new IllegalStateException("Registration rejected AnnouncerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AntiAFKModule())) throw new IllegalStateException("Registration rejected AntiAFKModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AntiAimModule())) throw new IllegalStateException("Registration rejected AntiAimModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiBotModule())) throw new IllegalStateException("Registration rejected AntiBotModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.AntiCheatModule())) throw new IllegalStateException("Registration rejected AntiCheatModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AntiCyrillicModule())) throw new IllegalStateException("Registration rejected AntiCyrillicModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.AntiElytraTargetModule())) throw new IllegalStateException("Registration rejected AntiElytraTargetModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiFeetPlaceModule())) throw new IllegalStateException("Registration rejected AntiFeetPlaceModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.AntiHungerModule())) throw new IllegalStateException("Registration rejected AntiHungerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiPearlModule())) throw new IllegalStateException("Registration rejected AntiPearlModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiPhaseModule())) throw new IllegalStateException("Registration rejected AntiPhaseModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AntiQuitModule())) throw new IllegalStateException("Registration rejected AntiQuitModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiRegearModule())) throw new IllegalStateException("Registration rejected AntiRegearModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AntiWeaknessModule())) throw new IllegalStateException("Registration rejected AntiWeaknessModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.ArmorAlertModule())) throw new IllegalStateException("Registration rejected ArmorAlertModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AntiSpamModule())) throw new IllegalStateException("Registration rejected AntiSpamModule");
//#if MC_1_21_11
//#else
       if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.IgnoreModule())) throw new IllegalStateException("Registration rejected IgnoreModule");
//#endif
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.AntiVanishModule())) throw new IllegalStateException("Registration rejected AntiVanishModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.AvoidModule())) throw new IllegalStateException("Registration rejected AvoidModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.ArrowsModule())) throw new IllegalStateException("Registration rejected ArrowsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AuraModule())) throw new IllegalStateException("Registration rejected AuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoArmorModule())) throw new IllegalStateException("Registration rejected AutoArmorModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoBowReleaseModule())) throw new IllegalStateException("Registration rejected AutoBowReleaseModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AutoLoginModule())) throw new IllegalStateException("Registration rejected AutoLoginModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AutoAcceptModule())) throw new IllegalStateException("Registration rejected AutoAcceptModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoBreedModule())) throw new IllegalStateException("Registration rejected AutoBreedModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoClickerModule())) throw new IllegalStateException("Registration rejected AutoClickerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoCraftModule())) throw new IllegalStateException("Registration rejected AutoCraftModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoCrystalModule())) throw new IllegalStateException("Registration rejected AutoCrystalModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoDropModule())) throw new IllegalStateException("Registration rejected AutoDropModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoEatModule())) throw new IllegalStateException("Registration rejected AutoEatModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoExpModule())) throw new IllegalStateException("Registration rejected AutoExpModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoFarmModule())) throw new IllegalStateException("Registration rejected AutoFarmModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoFishModule())) throw new IllegalStateException("Registration rejected AutoFishModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoLogModule())) throw new IllegalStateException("Registration rejected AutoLogModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoMaceModule())) throw new IllegalStateException("Registration rejected AutoMaceModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoMineModule())) throw new IllegalStateException("Registration rejected AutoMineModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoMountModule())) throw new IllegalStateException("Registration rejected AutoMountModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoNameTagModule())) throw new IllegalStateException("Registration rejected AutoNameTagModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoPotModule())) throw new IllegalStateException("Registration rejected AutoPotModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoShieldModule())) throw new IllegalStateException("Registration rejected AutoShieldModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AiBridgeModule())) throw new IllegalStateException("Registration rejected AiBridgeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AutoReconnectModule())) throw new IllegalStateException("Registration rejected AutoReconnectModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AutoRespawnModule())) throw new IllegalStateException("Registration rejected AutoRespawnModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.AutoSignModule())) throw new IllegalStateException("Registration rejected AutoSignModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.PacketMonitorModule())) throw new IllegalStateException("Registration rejected PacketMonitorModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoTameModule())) throw new IllegalStateException("Registration rejected AutoTameModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoToolModule())) throw new IllegalStateException("Registration rejected AutoToolModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoTradeModule())) throw new IllegalStateException("Registration rejected AutoTradeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AutoTrapModule())) throw new IllegalStateException("Registration rejected AutoTrapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.AutoTemplateModule())) throw new IllegalStateException("Registration rejected AutoTemplateModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.AutoWalkModule())) throw new IllegalStateException("Registration rejected AutoWalkModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.BedAuraModule())) throw new IllegalStateException("Registration rejected BedAuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.BetterChatModule())) throw new IllegalStateException("Registration rejected BetterChatModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.BlockerModule())) throw new IllegalStateException("Registration rejected BlockerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.BlurModule())) throw new IllegalStateException("Registration rejected BlurModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.BordersModule())) throw new IllegalStateException("Registration rejected BordersModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.BowAimModule())) throw new IllegalStateException("Registration rejected BowAimModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.BreakHighlightModule())) throw new IllegalStateException("Registration rejected BreakHighlightModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.CapesModule())) throw new IllegalStateException("Registration rejected CapesModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ChamsModule())) throw new IllegalStateException("Registration rejected ChamsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.ChatFilterModule())) throw new IllegalStateException("Registration rejected ChatFilterModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.ChestSearchBarModule())) throw new IllegalStateException("Registration rejected ChestSearchBarModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.ChestStealerModule())) throw new IllegalStateException("Registration rejected ChestStealerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.ChestSwapModule())) throw new IllegalStateException("Registration rejected ChestSwapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.ChorusControlModule())) throw new IllegalStateException("Registration rejected ChorusControlModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.ClickTPModule())) throw new IllegalStateException("Registration rejected ClickTPModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.ColorsModule())) throw new IllegalStateException("Registration rejected ColorsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.CoordLoggerModule())) throw new IllegalStateException("Registration rejected CoordLoggerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.CrawlTrapModule())) throw new IllegalStateException("Registration rejected CrawlTrapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.CriticalsModule())) throw new IllegalStateException("Registration rejected CriticalsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.CrosshairModule())) throw new IllegalStateException("Registration rejected CrosshairModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.CustomDeathTextModule())) throw new IllegalStateException("Registration rejected CustomDeathTextModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.DiscordModule())) throw new IllegalStateException("Registration rejected DiscordModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.WebhookNotifsModule())) throw new IllegalStateException("Registration rejected WebhookNotifsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ESPModule())) throw new IllegalStateException("Registration rejected ESPModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.ElytraFlyModule())) throw new IllegalStateException("Registration rejected ElytraFlyModule");
//#if MC_1_21_11
//#else
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.ElytraTargetModule())) throw new IllegalStateException("Registration rejected ElytraTargetModule");
//#endif
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.EntityControlModule())) throw new IllegalStateException("Registration rejected EntityControlModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.ExtraScreenshotModule())) throw new IllegalStateException("Registration rejected ExtraScreenshotModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.ExtraTabModule())) throw new IllegalStateException("Registration rejected ExtraTabModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FakeLagModule())) throw new IllegalStateException("Registration rejected FakeLagModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.FakeVanillaModule())) throw new IllegalStateException("Registration rejected FakeVanillaModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FastClimbModule())) throw new IllegalStateException("Registration rejected FastClimbModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FastFallModule())) throw new IllegalStateException("Registration rejected FastFallModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.FastLatencyModule())) throw new IllegalStateException("Registration rejected FastLatencyModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.FastProjectileModule())) throw new IllegalStateException("Registration rejected FastProjectileModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.FastPlaceModule())) throw new IllegalStateException("Registration rejected FastPlaceModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FastStairsModule())) throw new IllegalStateException("Registration rejected FastStairsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FastSwimModule())) throw new IllegalStateException("Registration rejected FastSwimModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FastWebModule())) throw new IllegalStateException("Registration rejected FastWebModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.FeetPlaceModule())) throw new IllegalStateException("Registration rejected FeetPlaceModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FireworksModule())) throw new IllegalStateException("Registration rejected FireworksModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.FishTrapModule())) throw new IllegalStateException("Registration rejected FishTrapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FlightModule())) throw new IllegalStateException("Registration rejected FlightModule");
//#if MC_1_21_11
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.FollowerModule())) throw new IllegalStateException("Registration rejected FollowerModule");
//#else
//#endif
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.FontsModule())) throw new IllegalStateException("Registration rejected FontsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.GamesModule())) throw new IllegalStateException("Registration rejected GamesModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.MinesweeperModule())) throw new IllegalStateException("Registration rejected MinesweeperModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.FreeLookModule())) throw new IllegalStateException("Registration rejected FreeLookModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.FreecamModule())) throw new IllegalStateException("Registration rejected FreecamModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.GhostHandModule())) throw new IllegalStateException("Registration rejected GhostHandModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.GlintModule())) throw new IllegalStateException("Registration rejected GlintModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.HUDModule())) throw new IllegalStateException("Registration rejected HUDModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.HeavenModule())) throw new IllegalStateException("Registration rejected HeavenModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.HighJumpModule())) throw new IllegalStateException("Registration rejected HighJumpModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.HighlightModule())) throw new IllegalStateException("Registration rejected HighlightModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.HitboxDesyncModule())) throw new IllegalStateException("Registration rejected HitboxDesyncModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.HitmarkerModule())) throw new IllegalStateException("Registration rejected HitmarkerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.HoleESPModule())) throw new IllegalStateException("Registration rejected HoleESPModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.HoleFillModule())) throw new IllegalStateException("Registration rejected HoleFillModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.HoleSnapModule())) throw new IllegalStateException("Registration rejected HoleSnapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.IllegalDisconnectModule())) throw new IllegalStateException("Registration rejected IllegalDisconnectModule");
//#if MC_1_21_11
//#else
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.ItemFrameDupeModule())) throw new IllegalStateException("Registration rejected ItemFrameDupeModule");
//#endif
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.InstantStopModule())) throw new IllegalStateException("Registration rejected InstantStopModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.InventoryCleanerModule())) throw new IllegalStateException("Registration rejected InventoryCleanerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.InventorySorterModule())) throw new IllegalStateException("Registration rejected InventorySorterModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.InventoryTweaksModule())) throw new IllegalStateException("Registration rejected InventoryTweaksModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.ItemSaverModule())) throw new IllegalStateException("Registration rejected ItemSaverModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.JesusModule())) throw new IllegalStateException("Registration rejected JesusModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.KeyPearlModule())) throw new IllegalStateException("Registration rejected KeyPearlModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.KillEffectsModule())) throw new IllegalStateException("Registration rejected KillEffectsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.LegitCrystalModule())) throw new IllegalStateException("Registration rejected LegitCrystalModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.LogoutSpotsModule())) throw new IllegalStateException("Registration rejected LogoutSpotsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.LongJumpModule())) throw new IllegalStateException("Registration rejected LongJumpModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.MainhandModule())) throw new IllegalStateException("Registration rejected MainhandModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.MoreKBModule())) throw new IllegalStateException("Registration rejected MoreKBModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.MiddleClickModule())) throw new IllegalStateException("Registration rejected MiddleClickModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.MultiTaskModule())) throw new IllegalStateException("Registration rejected MultiTaskModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.NameProtectModule())) throw new IllegalStateException("Registration rejected NameProtectModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.NameTagsModule())) throw new IllegalStateException("Registration rejected NameTagsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.NewChunksModule())) throw new IllegalStateException("Registration rejected NewChunksModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.NoBobModule())) throw new IllegalStateException("Registration rejected NoBobModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.NoEffectsModule())) throw new IllegalStateException("Registration rejected NoEffectsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.NoFallModule())) throw new IllegalStateException("Registration rejected NoFallModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.NoGlitchBlocksModule())) throw new IllegalStateException("Registration rejected NoGlitchBlocksModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.NoHitDelayModule())) throw new IllegalStateException("Registration rejected NoHitDelayModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.NoInteractModule())) throw new IllegalStateException("Registration rejected NoInteractModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.NoJumpDelayModule())) throw new IllegalStateException("Registration rejected NoJumpDelayModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.NoMineAnimationModule())) throw new IllegalStateException("Registration rejected NoMineAnimationModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.NoNarratorModule())) throw new IllegalStateException("Registration rejected NoNarratorModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.NoPeekModule())) throw new IllegalStateException("Registration rejected NoPeekModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.NoPacketKickModule())) throw new IllegalStateException("Registration rejected NoPacketKickModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.NoPushModule())) throw new IllegalStateException("Registration rejected NoPushModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.NoRenderModule())) throw new IllegalStateException("Registration rejected NoRenderModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.NoRotateModule())) throw new IllegalStateException("Registration rejected NoRotateModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.NoSlowModule())) throw new IllegalStateException("Registration rejected NoSlowModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.NotificationsModule())) throw new IllegalStateException("Registration rejected NotificationsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.NukerModule())) throw new IllegalStateException("Registration rejected NukerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.OffhandModule())) throw new IllegalStateException("Registration rejected OffhandModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.PenetrateModule())) throw new IllegalStateException("Registration rejected PenetrateModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ParticlesModule())) throw new IllegalStateException("Registration rejected ParticlesModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.PhaseModule())) throw new IllegalStateException("Registration rejected PhaseModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.PhaseESPModule())) throw new IllegalStateException("Registration rejected PhaseESPModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.PingBypassModule())) throw new IllegalStateException("Registration rejected PingBypassModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.PingOptimizerModule())) throw new IllegalStateException("Registration rejected PingOptimizerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.PingSpoofModule())) throw new IllegalStateException("Registration rejected PingSpoofModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.PortalGodModeModule())) throw new IllegalStateException("Registration rejected PortalGodModeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.PistonCrystalModule())) throw new IllegalStateException("Registration rejected PistonCrystalModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.PistonKickModule())) throw new IllegalStateException("Registration rejected PistonKickModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.PusherModule())) throw new IllegalStateException("Registration rejected PusherModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.RaytraceBypassModule())) throw new IllegalStateException("Registration rejected RaytraceBypassModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.ReachModule())) throw new IllegalStateException("Registration rejected ReachModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.ReplenishModule())) throw new IllegalStateException("Registration rejected ReplenishModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.RocketExtenderModule())) throw new IllegalStateException("Registration rejected RocketExtenderModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.RotationLockModule())) throw new IllegalStateException("Registration rejected RotationLockModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.SafeWalkModule())) throw new IllegalStateException("Registration rejected SafeWalkModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.ScaffoldModule())) throw new IllegalStateException("Registration rejected ScaffoldModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.SearchModule())) throw new IllegalStateException("Registration rejected SearchModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.SecretCloseModule())) throw new IllegalStateException("Registration rejected SecretCloseModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.SelfFillModule())) throw new IllegalStateException("Registration rejected SelfFillModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.SelfTrapModule())) throw new IllegalStateException("Registration rejected SelfTrapModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.SelfWebModule())) throw new IllegalStateException("Registration rejected SelfWebModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.ShieldBreakerModule())) throw new IllegalStateException("Registration rejected ShieldBreakerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.ShieldDrainModule())) throw new IllegalStateException("Registration rejected ShieldDrainModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.KeybindsModule())) throw new IllegalStateException("Registration rejected KeybindsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.SettingsModule())) throw new IllegalStateException("Registration rejected SettingsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ShaderModule())) throw new IllegalStateException("Registration rejected ShaderModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.SkeletonModule())) throw new IllegalStateException("Registration rejected SkeletonModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.SkinFlickerModule())) throw new IllegalStateException("Registration rejected SkinFlickerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.SkyboxModule())) throw new IllegalStateException("Registration rejected SkyboxModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.SoundBlockerModule())) throw new IllegalStateException("Registration rejected SoundBlockerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.SourceFillModule())) throw new IllegalStateException("Registration rejected SourceFillModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.SpammerModule())) throw new IllegalStateException("Registration rejected SpammerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.SpeedModule())) throw new IllegalStateException("Registration rejected SpeedModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.SpearAuraModule())) throw new IllegalStateException("Registration rejected SpearAuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.StunWebModule())) throw new IllegalStateException("Registration rejected StunWebModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.SpeedMineModule())) throw new IllegalStateException("Registration rejected SpeedMineModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.player.SlotLockModule())) throw new IllegalStateException("Registration rejected SlotLockModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.SprintModule())) throw new IllegalStateException("Registration rejected SprintModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.StashFinderModule())) throw new IllegalStateException("Registration rejected StashFinderModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.StepModule())) throw new IllegalStateException("Registration rejected StepModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.SwingModule())) throw new IllegalStateException("Registration rejected SwingModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.TimerModule())) throw new IllegalStateException("Registration rejected TimerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.TNTAuraModule())) throw new IllegalStateException("Registration rejected TNTAuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.TooltipsModule())) throw new IllegalStateException("Registration rejected TooltipsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.TracersModule())) throw new IllegalStateException("Registration rejected TracersModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.TrailsModule())) throw new IllegalStateException("Registration rejected TrailsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.TargetStrafeModule())) throw new IllegalStateException("Registration rejected TargetStrafeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.TrajectoriesModule())) throw new IllegalStateException("Registration rejected TrajectoriesModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.TridentModule())) throw new IllegalStateException("Registration rejected TridentModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.TunnelsModule())) throw new IllegalStateException("Registration rejected TunnelsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.client.UIModule())) throw new IllegalStateException("Registration rejected UIModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.UnfocusedFPSModule())) throw new IllegalStateException("Registration rejected UnfocusedFPSModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.ForceVelocityModule())) throw new IllegalStateException("Registration rejected ForceVelocityModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.VelocityElytraModule())) throw new IllegalStateException("Registration rejected VelocityElytraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.VelocityModule())) throw new IllegalStateException("Registration rejected VelocityModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ViewClipModule())) throw new IllegalStateException("Registration rejected ViewClipModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ViewModelModule())) throw new IllegalStateException("Registration rejected ViewModelModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.VisualRangeModule())) throw new IllegalStateException("Registration rejected VisualRangeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.VoidESPModule())) throw new IllegalStateException("Registration rejected VoidESPModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.WarpModule())) throw new IllegalStateException("Registration rejected WarpModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.WaypointsModule())) throw new IllegalStateException("Registration rejected WaypointsModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.WebAuraModule())) throw new IllegalStateException("Registration rejected WebAuraModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.WindChargeDeflectModule())) throw new IllegalStateException("Registration rejected WindChargeDeflectModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.XCarryModule())) throw new IllegalStateException("Registration rejected XCarryModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.XrayModule())) throw new IllegalStateException("Registration rejected XrayModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.render.ZoomModule())) throw new IllegalStateException("Registration rejected ZoomModule");
//#if MC_1_21_11
//#else
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.GhostBlockModule())) throw new IllegalStateException("Registration rejected GhostBlockModule");
//#endif
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.GrimDisablerModule())) throw new IllegalStateException("Registration rejected GrimDisablerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.AimAssistModule())) throw new IllegalStateException("Registration rejected AimAssistModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.combat.TriggerModule())) throw new IllegalStateException("Registration rejected TriggerModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.SpiralModule())) throw new IllegalStateException("Registration rejected SpiralModule");

//#if MC_1_21_11
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.misc.IgnoreModule())) throw new IllegalStateException("Registration rejected IgnoreModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.ItemFrameDupeModule())) throw new IllegalStateException("Registration rejected ItemFrameDupeModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.exploit.GhostBlockModule())) throw new IllegalStateException("Registration rejected GhostBlockModule");
      if (!this.registerModule(new dev.tealaxdev.china.client.modules.movement.ElytraTargetModule())) throw new IllegalStateException("Registration rejected ElytraTargetModule");

//#else
//#endif
      this.registerPathfindingModules();
      List<Module> registeredModules = (List<Module>)this.entries;
      registeredModules.sort(Comparator.comparing((Function<Module, String>)NamedFeature::getName));
   }

   @Override
   public boolean register(Object entry) {
      Module module = (Module)entry;
      return this.registerModule(module);
   }

   @Override
   public boolean unregister(Object entry) {
      Module module = (Module)entry;

      return this.unregisterModule(module);
   }

   public boolean unregisterModule(Module module) {
      Object2ObjectOpenHashMap<Class<?>, Module> cache = this.modulesByClass;
      Class moduleClass = module.getClass();
      cache.remove(moduleClass, module);
      return super.unregisterEntry(module);
   }

   @Override
   public void fromJson(JsonElement config) {
      List<Module> registeredModules = (List<Module>)this.getRegistry();
      Iterator<Module> modulesIterator = registeredModules.iterator();

      while (modulesIterator.hasNext()) {
         Module module = modulesIterator.next();
         if (!(module instanceof HudWidgetModule)) {
            try {
               JsonObject configObject = config.getAsJsonObject();
               String moduleConfigName = module.getConfigName();
               JsonElement moduleConfig = dev.tealaxdev.china.client.config.LegacyBranding.findModuleConfig(configObject, moduleConfigName);
               if (moduleConfig == null || moduleConfig.isJsonNull()) {
                  continue;
               }
               module.fromJson(moduleConfig);
            } catch (Exception loadFailure) {
               ClientAccess.logger.warn("Could not load config of module {}", module.getConfigName(), loadFailure);
            }
         }
      }
   }

   @Override
   public JsonElement toJson() {
      JsonObject config = new JsonObject();

      config.addProperty("client", "cnclient-fabric");

      config.addProperty("category", "all");
      List<Module> registeredModules = (List<Module>)this.getRegistry();
      Iterator<Module> modulesIterator = registeredModules.iterator();

      while (modulesIterator.hasNext()) {
         Module module = modulesIterator.next();
         if (!(module instanceof HudWidgetModule)) {
            try {
               String moduleConfigName = module.getConfigName();
               JsonElement moduleConfig = module.toJson();
               config.add(moduleConfigName, moduleConfig);
            } catch (Exception saveFailure) {
               ClientAccess.logger.warn("Could not save config of module {}", module.getConfigName(), saveFailure);
            }
         }
      }

      return config;
   }

//#if MC_1_21_11
//#else
   public JsonElement toPresetJson() {
      JsonObject config = new JsonObject();
      config.addProperty("client", "cnclient-fabric");
      config.addProperty("category", "all");
      for (Module module : (List<Module>)this.getRegistry()) {
         if (!(module instanceof HudWidgetModule)) {
            try {
               config.add(module.getConfigName(), module.toPresetJson());
            } catch (Exception ignoredFailure) {
            }
         }
      }
      return config;
   }

//#endif
   @Override
   public String getConfigName() {

      return "modules.json";
   }

   @Override
   public boolean registerEntry(NamedEntry entry) {
      Module module = (Module)entry;
      return this.registerModule(module);
   }

   @Deprecated
   @Override
   public NamedEntry getByClass(Class moduleType) {
      return this.getModule(moduleType);
   }

   public List getModulesByCategory(ModuleCategory category) {
      List<Module> registeredModules = (List<Module>)this.entries;
      Stream<Module> modules = registeredModules.stream();
      return modules.filter(module -> module.getCategory() == category).collect(Collectors.toList());
   }

   @EventHandler
   private void onInputPress(InputPressEvent inputEvent) {

      if (KeyUtils.isPhysicalKeyDown(292)) {
         return;
      }
      List<Module> registeredModules = (List<Module>)this.entries;
      Iterator<Module> modulesIterator = registeredModules.iterator();

      while (modulesIterator.hasNext()) {
         Module module = modulesIterator.next();
         if (this.isTogglePress(module.getKeybind(), inputEvent)
            || this.isTogglePress(module.getSecondaryKeybind(), inputEvent)) {
            module.toggle();
         }
      }
   }

   private boolean isTogglePress(Keybind keybind, InputPressEvent inputEvent) {
      if (keybind.isUnbound()) {
         return false;
      }
      if (keybind.mouse() != inputEvent.isMouse()) {
         return false;
      }
      if (keybind.code() != inputEvent.getCode()) {
         return false;
      }
      return keybind.mode() == Keybind.Mode.TOGGLE;
   }

   /**
    * Applies the module enables that were queued while Minecraft was still
    * constructing (config load happens inside the constructor, before
    * options/world/renderer fields exist). Runs once: the gate is opened on
    * the first tick and later enables apply immediately.
    */
   // ThreadDeath is deprecated for removal, but a thread being killed must
   // still propagate instead of being logged like a broken module.
   @SuppressWarnings("removal")
   @EventHandler(priority = 1000)
   private void onMinecraftTick(MinecraftTickEvent event) {
      if (Module.isClientReady()) {
         return;
      }
      Module.markClientReady();
      List<Module> registeredModules = (List<Module>)this.entries;
      for (Module module : registeredModules) {
         try {
            module.applyPendingActivation();
         } catch (VirtualMachineError | ThreadDeath fatal) {
            throw fatal;
         } catch (Throwable activationFailure) {
            // One broken module must not keep the rest queued forever.
            ClientAccess.logger.warn("Could not restore module {} from config", module.getConfigName(), activationFailure);
         }
      }
   }

   @EventHandler(priority = -200)
   private void onWorldRender(WorldRenderEvent.Main renderEvent) {
      List<Module> registeredModules = (List<Module>)this.entries;
      Iterator<Module> modulesIterator = registeredModules.iterator();

      while (modulesIterator.hasNext()) {
         Module module = modulesIterator.next();
         Keybind keybind = module.getKeybind();
         Keybind secondaryKeybind = module.getSecondaryKeybind();
         boolean primaryHold = !keybind.isUnbound() && keybind.mode() != Keybind.Mode.TOGGLE;
         boolean secondaryHold = !secondaryKeybind.isUnbound()
            && secondaryKeybind.mode() != Keybind.Mode.TOGGLE;
         if (!primaryHold && !secondaryHold) {
            continue;
         }
         if (ClientAccess.mc().screen != null && !module.isToggled()) {
            // While a screen is open a hold binding may only be released,
            // never activated: otherwise opening a GUI would turn a
            // HOLD_REVERSE module on (it rests in the toggled state).
            continue;
         }
         boolean shouldToggle = false;
         if (primaryHold) {
            boolean holdBinding = keybind.mode() == Keybind.Mode.HOLD;
            shouldToggle = holdBinding == KeyUtils.isPhysicallyDown(keybind);
         }
         if (secondaryHold) {
            boolean secondaryIsHold = secondaryKeybind.mode() == Keybind.Mode.HOLD;
            boolean secondaryToggle = secondaryIsHold == KeyUtils.isPhysicallyDown(secondaryKeybind);
            shouldToggle = primaryHold ? shouldToggle || secondaryToggle : secondaryToggle;
         }
         module.setToggled(shouldToggle);
      }
   }

   @Override
   public boolean unregisterEntry(NamedEntry entry) {
      Module module = (Module)entry;

      return this.unregisterModule(module);
   }

   public boolean registerModule(Module module) {
      Class moduleType = module.getClass();
      if (ExperimentalFeatures.isClassHidden(moduleType)) {
         // A hidden experimental module is intentionally absent, not a
         // registration failure; every constructor call treats false as fatal.
         return true;
      }
      ExperimentalFeatures.unregisterHiddenSettings(module);
      if (!super.registerEntry(module)) {
         ClientAccess.logger.warn("Rejected duplicate module name '{}' from {}", module.getName(), moduleType.getName());
         return false;
      }
      // Only cache modules that actually made it into the registry, otherwise
      // getModule(Class) would hand out instances the client can never reach.
      this.modulesByClass.put(moduleType, module);
      return true;
   }

   public Module getModule(Class moduleType) {
      Object2ObjectOpenHashMap<Class<?>, Module> cache = this.modulesByClass;
      return cache.get(moduleType);
   }

}

