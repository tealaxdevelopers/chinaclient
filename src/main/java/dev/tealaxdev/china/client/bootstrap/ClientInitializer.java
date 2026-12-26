package dev.tealaxdev.china.client.bootstrap;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.events.ClientInitializationEvent;
import dev.tealaxdev.china.client.integrations.baritone.BaritoneAdapter;
import dev.tealaxdev.china.client.integrations.baritone.DisabledBaritoneBridge;
import dev.tealaxdev.china.client.integrations.xaero.DisabledWaypointAdapter;
import dev.tealaxdev.china.client.integrations.xaero.WaypointAdapter;
import dev.tealaxdev.china.client.integrations.xaero.XaeroWaypointAdapter;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.managers.AltAccountManager;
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
import dev.tealaxdev.china.client.managers.ShaderRegistry;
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
import dev.tealaxdev.china.client.parity.ParityDump;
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
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class ClientInitializer {
   // onGameRegistriesComponentsBound() may run on a registry worker while the
   // client initializer is still publishing services. volatile + the shared
   // monitor give every reader a complete, up-to-date ClientContext.
   private volatile boolean managersInitialized;
   private volatile boolean clientInitialized;
//#if MC_1_21_11
//#else
   private boolean deferredReloadDone;
   // Guards against piling up reloads when several world joins queue one
   // before the client thread has run the previous reload.
   private boolean deferredReloadScheduled;
//#endif

   public synchronized void initialize() {
//#if MC_1_21_11
      // Only Linux needs AWT forced into headless mode here (font enumeration
      // probes the X server before a display exists). Forcing it on Windows
      // kills ExtraScreenshot's COPY mode: GraphicsEnvironment.isHeadless()
      // then downgrades the default Mode.COPY to Mode.NONE for the whole session.
      // MainMixin already sets the per-OS value at Main.main entry; keep it.
      if (System.getProperty("os.name", "").startsWith("Linux")) {
         System.setProperty("java.awt.headless", "true");
      }
//#else
//#endif
      requireEnvironment();
      if (this.managersInitialized) {
         return;
      }
      // Constructors publish services in dependency order before modules bind to them.
      // Baritone's API is compile-only: a version mismatch fails on first link
      // (LinkageError inside the constructor), so degrade to the disabled bridge
      // instead of aborting client startup - mirrors createWaypointAdapter().
      if (FabricLoader.getInstance().isModLoaded("baritone")
         || FabricLoader.getInstance().isModLoaded("baritone-meteor")) {
         try {
            ClientContext.baritoneBridge = new BaritoneAdapter();
         } catch (LinkageError | RuntimeException failure) {
            CNClient.LOGGER.warn("Baritone integration unavailable; pathing stays disabled.", failure);
            ClientContext.baritoneBridge = new DisabledBaritoneBridge();
         }
      } else {
         ClientContext.baritoneBridge = new DisabledBaritoneBridge();
      }
      ClientContext.waypointAdapter = createWaypointAdapter();
      // FontSupport uses AWT font enumeration; the headless client does not need it.
      ClientContext.languageTable = new LanguageTable();
      ClientContext.inputOverrides = new InputOverrideManager();
      ClientContext.blockColorRegistry = new BlockColorRegistry();
      ClientContext.playerStateTracker = new PlayerStateTracker();
      ClientContext.serverStateManager = new ServerStateManager();
      ClientContext.shaderRegistry = new ShaderRegistry();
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
      ClientContext.altAccountManager = new AltAccountManager();
      ClientContext.chatFilterRegistry = new ChatFilterRegistry();
      ClientContext.glintRegistry = new GlintRegistry();
      ClientContext.autoPresetRegistry = new AutoPresetRegistry();
      ClientContext.swingManager = new SwingInteractionManager();
      Locale.setDefault(Category.FORMAT, Locale.US);
      this.managersInitialized = true;
      CNClient.LOGGER.info("cnclient main initialization completed.");
   }

   public synchronized void initializeClient() {
      requireEnvironment();
      if (!this.managersInitialized) {
         throw new IllegalStateException("cnclient client initialization requires the main phase.");
      }
      if (this.clientInitialized) {
         return;
      }
      // Fail with a clear message before any binding happens if the main phase
      // did not publish the module registry (e.g. a failed initialize()).
      Objects.requireNonNull(ClientContext.moduleRegistry, "cnclient module registry is not initialized.");
      ModuleDependencies.bind(ClientContext.moduleRegistry);
      ClientAccess.eventBus.post(new ClientInitializationEvent());
//#if MC_1_21_11
//#else
      ItemComponentsBootstrapper.bindItemComponents();
//#endif
      ClientContext.soundManager.reload();
      ClientContext.configurationManager = new ConfigurationManager();
      ConfigurationManager configuration = ClientContext.configurationManager;
      CustomItemRegistries.initialize();
      // Must run before the configuration is applied so the dump captures
      // defaults, not the loaded values.
      ParityDump.dumpIfRequested();
      configuration.load();
      this.clientInitialized = true;
      CNClient.LOGGER.info("cnclient client initialization completed.");
   }

//#if MC_1_21_11
//#else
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
       // A retry can still fail before vanilla finishes binding every data
       // component. Keep the flag clear so a later world join retries the
       // reload once the custom registries actually hold their contents.
      if (!this.clientInitialized || this.deferredReloadDone || this.deferredReloadScheduled
         || CustomItemRegistries.hasPendingInstall()) {
         return;
      }

      ConfigurationManager configuration = ClientContext.configurationManager;
      if (configuration == null) {
         return;
      }
      // Registry data collection can run on a worker thread, but a reload
      // drives module enable/disable callbacks (event subscriptions, module
      // state) that belong to the client thread. Run it inline on the client
      // thread and queue it otherwise.
      Minecraft minecraft = ClientAccess.mc();
      if (minecraft == null) {
         return;
      }
      if (minecraft.isSameThread()) {
         this.runDeferredConfigurationReload();
         return;
      }
      this.deferredReloadScheduled = true;
      try {
         minecraft.execute(this::runDeferredConfigurationReload);
      } catch (RuntimeException rejected) {
         // The client is shutting down and rejected the task; clear the flag
         // so a later join is not blocked forever.
         this.deferredReloadScheduled = false;
         CNClient.LOGGER.warn("Could not queue the deferred configuration reload", rejected);
      }
   }

   private void runDeferredConfigurationReload() {
      synchronized (this) {
         this.deferredReloadScheduled = false;
         if (!this.clientInitialized || this.deferredReloadDone
            || CustomItemRegistries.hasPendingInstall()) {
            return;
         }
      }
      ConfigurationManager configuration = ClientContext.configurationManager;
      if (configuration == null) {
         return;
      }
      CNClient.LOGGER.info("Game registries bound; reloading configuration for deferred custom registries.");
      try {
         configuration.load();
      } catch (RuntimeException | LinkageError reloadFailure) {
         // Mark done only after a successful reload so a failed load retries on
         // the next world join instead of being skipped forever.
         CNClient.LOGGER.warn("Deferred configuration reload failed; it will retry on the next join", reloadFailure);
         return;
      }
      synchronized (this) {
         this.deferredReloadDone = true;
      }
   }

//#endif
   /**
    * Binds the Xaero's Minimap waypoint bridge when the minimap is installed.
    *
    * <p>The adapter is compile-only, so its class is only touched after the mod
    * id check; a failed link (older/newer Xaero API) degrades to the disabled
    * adapter instead of aborting client startup.
    *
    * @return the minimap-backed adapter, or a no-op adapter when unavailable
    */
   private static WaypointAdapter createWaypointAdapter() {
      if (!FabricLoader.getInstance().isModLoaded("xaerominimap")) {
         return new DisabledWaypointAdapter();
      }
      try {
         return new XaeroWaypointAdapter();
      } catch (LinkageError | RuntimeException failure) {
         CNClient.LOGGER.warn(
            "Xaero's Minimap waypoint integration unavailable; waypoints stay disabled.", failure
         );
         return new DisabledWaypointAdapter();
      }
   }

   private static void requireEnvironment() {
      FabricLoader fabric = FabricLoader.getInstance();
//#if MC_1_21_11
      if (fabric.getEnvironmentType() != EnvType.CLIENT || Runtime.version().feature() < 21) {
         throw new IllegalStateException("cnclient requires the Fabric client environment and Java 21 or newer.");
//#else
      if (fabric.getEnvironmentType() != EnvType.CLIENT || Runtime.version().feature() < 25) {
         throw new IllegalStateException("cnclient requires the Fabric client environment and Java 25 or newer.");
//#endif
      }
      String minecraft = fabric.getModContainer("minecraft")
         .orElseThrow(() -> new IllegalStateException("Minecraft mod container is missing."))
         .getMetadata().getVersion().getFriendlyString();
//#if MC_1_21_8
//#if MC_1_21_5
      if (!"1.21.5".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 1.21.5; found " + minecraft);
//#else
      if (!"1.21.8".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 1.21.8; found " + minecraft);
//#endif
//#else
//#if MC_1_21_11
      if (!"1.21.11".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 1.21.11; found " + minecraft);
//#else
//#if MC_26_2
      if (!"26.2".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 26.2; found " + minecraft);
//#else
//#if MC_26_1
      if (!"26.1".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 26.1; found " + minecraft);
//#else
      if (!"26.1.2".equals(minecraft)) {
         throw new IllegalStateException("cnclient requires Minecraft 26.1.2; found " + minecraft);
//#endif
//#endif
//#endif
//#endif
      }
   }
}

