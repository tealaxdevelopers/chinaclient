/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.bootstrap;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.events.ClientInitializationEvent;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneAdapter;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneAdapter;
import dev.tealaxdev.china.client.integrations.baritone.DisabledBaritoneBridge;
import dev.tealaxdev.china.client.integrations.xaero.DisabledWaypointAdapter;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.managers.AutoPresetRegistry;
import dev.tealaxdev.china.client.managers.BlockColorRegistry;
import dev.tealaxdev.china.client.managers.ChatFilterRegistry;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.managers.ConfigurationManager;
import dev.tealaxdev.china.client.managers.CrystalInteractionManager;
import dev.tealaxdev.china.client.managers.GlintRegistry;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.managers.HudModuleRegistry;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.managers.KitRegistry;
import dev.tealaxdev.china.client.managers.MacroRegistry;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.managers.MovementPredictionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.managers.SoundManager;
import dev.tealaxdev.china.client.managers.StashRegistry;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.managers.TickRateController;
import dev.tealaxdev.china.client.managers.TradeRegistry;
import dev.tealaxdev.china.client.managers.WaypointRegistry;
import dev.tealaxdev.china.client.managers.WebhookManager;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.render.FeatureBoxRenderer;
import dev.tealaxdev.china.client.render.FontSupport;
import dev.tealaxdev.china.client.render.text.LanguageTable;
import dev.tealaxdev.china.client.utils.FrameTiming;
import dev.tealaxdev.china.client.utils.combat.TotemPopTracker;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.inventory.CustomItemRegistries;
import dev.tealaxdev.china.client.utils.movement.MovementSpeedTracker;
import dev.tealaxdev.china.client.utils.world.BlockBreakTracker;
import dev.tealaxdev.china.client.utils.world.MapDataCache;
import java.util.Locale;
import java.util.Locale.Category;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public final class ClientInitializer {
   private boolean managersInitialized;
   private boolean clientInitialized;
   private boolean deferredReloadDone;

   public void initialize() {
      System.setProperty("java.awt.headless", "true");
      requireEnvironment();
      if (this.managersInitialized) {
         return;
      }
      // Constructors publish services in dependency order before modules bind to them.
      ClientContext.baritoneBridge = FabricLoader.getInstance().isModLoaded("baritone")
         || FabricLoader.getInstance().isModLoaded("baritone-meteor")
         ? new BaritoneAdapter() : new DisabledBaritoneBridge();
      ClientContext.waypointAdapter = new DisabledWaypointAdapter();
      // FontSupport uses AWT font enumeration; the headless client does not need it.
      ClientContext.languageTable = new LanguageTable();
      ClientContext.inputOverrides = new InputOverrideManager();
      ClientContext.blockColorRegistry = new BlockColorRegistry();
      ClientContext.playerStateTracker = new PlayerStateTracker();
      ClientContext.serverStateManager = new ServerStateManager();
      ClientContext.blockBreakTracker = new BlockBreakTracker();
      ClientContext.tickRateController = new TickRateController();
      ClientContext.playerTickController = new TickRateController.PlayerTicks();
      ClientContext.movementPredictionManager = new MovementPredictionManager();
      ClientContext.holeManager = new HoleManager();
      ClientContext.totemPopTracker = new TotemPopTracker();
      ClientContext.movementSpeedTracker = new MovementSpeedTracker();
      ClientContext.rotationManager = new RotationManager();
      ClientContext.waypointRegistry = new WaypointRegistry();
      ClientContext.featureBoxRenderer = new FeatureBoxRenderer();
      ClientContext.taskScheduler = new TaskScheduler();
      ClientContext.moduleRegistry = new ModuleRegistry();
      ClientContext.hudModuleRegistry = new HudModuleRegistry();
      ClientContext.tradeRegistry = new TradeRegistry();
      ClientContext.commandRegistry = new CommandRegistry();
      ClientContext.frameTiming = new FrameTiming();
      ClientContext.macroRegistry = new MacroRegistry();
      ClientContext.socialRegistry = new SocialRegistry();
      ClientContext.soundManager = new SoundManager();
      ClientContext.inventoryStateManager = new InventoryStateManager();
      ClientContext.stashRegistry = new StashRegistry();
      ClientContext.webhookManager = new WebhookManager();
      ClientContext.worldStateManager = new WorldStateManager();
      ClientContext.crystalInteractionManager = new CrystalInteractionManager();
      ClientContext.mapDataCache = new MapDataCache();
      ClientContext.kitRegistry = new KitRegistry();
      ClientContext.aliasRegistry = new AliasRegistry();
      ClientContext.chatFilterRegistry = new ChatFilterRegistry();
      ClientContext.glintRegistry = new GlintRegistry();
      ClientContext.autoPresetRegistry = new AutoPresetRegistry();
      ClientContext.swingManager = new SwingInteractionManager();
      Locale.setDefault(Category.FORMAT, Locale.US);
      this.managersInitialized = true;
      CNClient.LOGGER.info("cnclient main initialization completed.");
   }

   public void initializeClient() {
      requireEnvironment();
      if (!this.managersInitialized) {
         throw new IllegalStateException("cnclient client initialization requires the main phase.");
      }
      if (this.clientInitialized) {
         return;
      }
      ModuleDependencies.bind(ClientContext.moduleRegistry);
      ClientAccess.eventBus.post(new ClientInitializationEvent());
      ItemComponentsBootstrapper.bindItemComponents();
      ClientContext.soundManager.reload();
      ClientContext.configurationManager = new ConfigurationManager();
      ConfigurationManager configuration = ClientContext.configurationManager;
      CustomItemRegistries.initialize();
      configuration.load();
      this.clientInitialized = true;
      CNClient.LOGGER.info("cnclient client initialization completed.");
   }

   /**
    * MC 26.1.2: called by RegistryDataCollectorMixin after vanilla binds data
    * components (first world join). Finishes pending custom-registry installation
    * and reloads configuration that could not be mapped to empty content at boot.
    */
   public static void onGameRegistriesComponentsBound() {
      if (!CustomItemRegistries.hasPendingInstall()) {
         return;
      }

      ClientInitializer initializer = CNClient.getInitializer();
      CustomItemRegistries.retryPendingInstall();
      initializer.reloadDeferredConfiguration();
   }

   private synchronized void reloadDeferredConfiguration() {
      if (!this.clientInitialized || this.deferredReloadDone) {
         return;
      }

      this.deferredReloadDone = true;
      CNClient.LOGGER.info("Game registries bound; reloading configuration for deferred custom registries.");
      ClientContext.configurationManager.load();
   }

   private static void requireEnvironment() {
      FabricLoader fabric = FabricLoader.getInstance();
      if (fabric.getEnvironmentType() != EnvType.CLIENT || Runtime.version().feature() < 25) {
         throw new IllegalStateException("cnclient requires the Fabric client environment and Java 25 or newer.");
      }
      String minecraft = fabric.getModContainer("minecraft")
         .orElseThrow(() -> new IllegalStateException("Minecraft mod container is missing."))
         .getMetadata().getVersion().getFriendlyString();
      if (!"26.1.2".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 26.1.2; found " + minecraft);
      }
   }
}
