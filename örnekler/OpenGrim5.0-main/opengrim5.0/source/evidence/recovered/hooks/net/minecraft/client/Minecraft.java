 




















package net.minecraft.client;

import a.C;
import a.C0l;
import a.D6;
import a.Jf;
import a.L1;
import a.Li;
import a.NW;
import a.Y1;
import a.Y5;
import a.YF;
import a.Ya;
import a.Ye;
import a.Yn;
import a.Yr;
import a.Yw;
import a.Yy;
import a._M;
import a._P;
import a.aD;
import a.fR;
import a.k3;
import a.mR;
import a.mf;
import a.oR;
import b.b;
import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.FriendsService;
import com.mojang.authlib.yggdrasil.ProfileActionType;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.TracyFrameCapture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.blaze3d.platform.MonitorManager;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowEventHandler;
import com.mojang.blaze3d.shaders.GpuDebugOptions;
import com.mojang.blaze3d.systems.BackendCreationException;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.DeviceInfo;
import com.mojang.blaze3d.systems.GpuBackend;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.GpuSurface;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.SurfaceException;
import com.mojang.blaze3d.systems.TimerQuery;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vulkan.VulkanBackend;
import com.mojang.datafixers.DataFixer;
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.lang.runtime.SwitchBootstraps;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.checks.ResourcePackScanner;
import net.caffeinemc.mods.sodium.client.compatibility.environment.OsUtils;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.gui.SodiumConfigBuilder;
import net.caffeinemc.mods.sodium.client.gui.SodiumOptions;
import net.caffeinemc.mods.sodium.client.platform.PlatformHelper;
import net.caffeinemc.mods.sodium.client.util.FrameTimeStatistics;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.impl.client.screen.GuiExtensions;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.fabricmc.fabric.impl.registry.sync.RemapException;
import net.fabricmc.fabric.impl.registry.sync.RemappableRegistry;
import net.fabricmc.fabric.impl.registry.sync.trackers.vanilla.BlockInitTracker;
import net.fabricmc.fabric.mixin.event.interaction.client.KeyMappingAccessor;
import net.fabricmc.loader.impl.game.minecraft.Hooks;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.Optionull;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OnlineOptionsScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.multiplayer.chat.ChatRestriction;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.LocalPlayerResolver;
import net.minecraft.client.profiling.ClientMetricsSamplersProvider;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.DryFoliageColorReloadListener;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gizmos.GizmoCollector;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.SimpleGizmoCollector;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.KeybindResolver;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.Dialogs;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DialogTags;
import net.minecraft.util.FileUtil;
import net.minecraft.util.FileZipper;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.ModCheck;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.TimeSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.ContinuousProfiler;
import net.minecraft.util.profiling.EmptyProfileResults;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfileResults;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;
import net.minecraft.util.profiling.metrics.profiling.ActiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.InactiveMetricsRecorder;
import net.minecraft.util.profiling.metrics.profiling.MetricsRecorder;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.io.FileUtils;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class Minecraft
extends ReentrantBlockableEventLoop<Runnable>
implements WindowEventHandler {
    private static Minecraft instance;
    private static final Logger LOGGER;
    private static final int MAX_TICKS_PER_UPDATE = 10;
    public static final Identifier DEFAULT_FONT;
    private static final Identifier REGIONAL_COMPLIANCIES;
    private static final CompletableFuture<Unit> RESOURCE_RELOAD_INITIAL_TASK;
    public static final String UPDATE_DRIVERS_ADVICE = "Please make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions).";
    private final long canary = Double.doubleToLongBits(Math.PI);
    private final Path resourcePackDirectory;
    private final CompletableFuture<ProfileResult> profileFuture;
    private final TextureManager textureManager;
    private final ShaderManager shaderManager;
    private final DataFixer fixerUpper;
    private final MonitorManager monitorManager;
    private final Window window;
    private final GpuSurface windowSurface;
    private final TextInputManager textInputManager;
    private final DeltaTracker.Timer deltaTracker = new DeltaTracker.Timer(20.0f, 0L, this::getTickTargetMillis);
    public final LevelExtractor levelExtractor;
    public final LevelRenderer levelRenderer;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemModelResolver itemModelResolver;
    private final MapRenderer mapRenderer;
    public final ParticleEngine particleEngine;
    private final User user;
    public final Font font;
    public final Font fontFilterFishy;
    public final GameRenderer gameRenderer;
    public final Gui gui;
    public final Options options;
    public final DebugScreenEntryList debugEntries;
    private final HotbarManager hotbarManager;
    public final MouseHandler mouseHandler;
    public final KeyboardHandler keyboardHandler;
    private InputType lastInputType = InputType.NONE;
    public final File gameDirectory;
    private final String launchedVersion;
    private final Proxy proxy;
    private final boolean offlineDeveloperMode;
    private final LevelStorageSource levelSource;
    private final boolean demo;
    private final boolean allowsMultiplayer;
    private final boolean allowsChat;
    private final ReloadableResourceManager resourceManager;
    private final VanillaPackResources vanillaPackResources;
    private final DownloadedPackSource downloadedPackSource;
    private final PackRepository resourcePackRepository;
    private final LanguageManager languageManager;
    private final BlockColors blockColors;
    private final TracyFrameCapture tracyFrameCapture;
    private final SoundManager soundManager;
    private final MusicManager musicManager;
    private final FontManager fontManager;
    private final GpuWarnlistManager gpuWarnlistManager;
    private final PeriodicNotificationManager regionalCompliancies = new PeriodicNotificationManager(REGIONAL_COMPLIANCIES, Minecraft::countryEqualsISO3);
    private final UserApiService userApiService;
    private final CompletableFuture<UserApiService.UserProperties> userPropertiesFuture;
    private final SkinManager skinManager;
    private final AtlasManager atlasManager;
    private final ModelManager modelManager;
    private final MapTextureManager mapTextureManager;
    private final Tutorial tutorial;
    private final PlayerSocialManager playerSocialManager;
    private final RemoteFriendListUpdateHandler remoteFriendListUpdateHandler;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final ClientTelemetryManager telemetryManager;
    private final ProfileKeyPairManager profileKeyPairManager;
    private final RealmsDataFetcher realmsDataFetcher;
    private final QuickPlayLog quickPlayLog;
    private final Services services;
    private final PlayerSkinRenderCache playerSkinRenderCache;
    private final TimerQuery timerQuery;
    public MultiPlayerGameMode gameMode;
    public ClientLevel level;
    public LocalPlayer player;
    private IntegratedServer singleplayerServer;
    private Connection pendingConnection;
    private boolean isLocalServer;
    public Entity crosshairPickEntity;
    public HitResult hitResult;
    public int rightClickDelay;
    public int missTime;
    private volatile boolean pause;
    private long lastNanoTime = Util.getNanos();
    private long lastTime;
    private int frames;
    private Thread gameThread;
    private volatile boolean running;
    private static int fps;
    private long frameTimeNs;
    private final FramerateLimitTracker framerateLimitTracker;
    public boolean wireframe;
    public boolean smartCull = true;
    private long lastActiveTime = Util.getMillis();
    private CompletableFuture<Void> pendingReload;
    private int fpsPieRenderTicks;
    private final ContinuousProfiler fpsPieProfiler;
    private MetricsRecorder metricsRecorder = InactiveMetricsRecorder.INSTANCE;
    private final ResourceLoadStateTracker reloadStateTracker = new ResourceLoadStateTracker();
    private long savedCpuDuration;
    private double gpuUtilization;
    private final GameNarrator narrator;
    private ReportingContext reportingContext;
    private final DirectoryValidator directoryValidator;
    private boolean gameLoadFinished;
    private final long clientStartTimeMs;
    private long clientTickCount;
    private final PacketProcessor packetProcessor;
    private final SimpleGizmoCollector perTickGizmos = new SimpleGizmoCollector();
    private List<SimpleGizmoCollector.GizmoInstance> drainedLatestTickGizmos = new ArrayList<SimpleGizmoCollector.GizmoInstance>();
    private boolean windowSurfaceNeedsReconfiguring = true;
    private boolean surfaceIsInvalid = true;
    private BackendCreationException backendCreationException;
    private boolean attackCancelled;
    private GuiExtensions guiExtensions;

    public Minecraft(GameConfig gameConfig) {
        super("Client", true);
        List list;
        Object object;
        SkinTextureDownloader skinTextureDownloader;
        DeviceInfo deviceInfo;
        GpuBackend gpuBackend2;
        PreferredGraphicsApi preferredGraphicsApi;
        instance = this;
        this.clientStartTimeMs = System.currentTimeMillis();
        this.gameDirectory = gameConfig.location.gameDirectory;
        File file = gameConfig.location.assetDirectory;
        this.resourcePackDirectory = gameConfig.location.resourcePackDirectory.toPath();
        this.launchedVersion = gameConfig.game.launchVersion;
        Path path = this.gameDirectory.toPath();
        this.directoryValidator = LevelStorageSource.parseValidator((Path)path.resolve("allowed_symlinks.txt"));
        ClientPackSource clientPackSource = new ClientPackSource(gameConfig.location.getExternalAssetSource(), this.directoryValidator);
        this.downloadedPackSource = new DownloadedPackSource(this, path.resolve("downloads"), gameConfig.user);
        FolderRepositorySource folderRepositorySource = new FolderRepositorySource(this.resourcePackDirectory, PackType.CLIENT_RESOURCES, PackSource.DEFAULT, this.directoryValidator);
        this.resourcePackRepository = new PackRepository(new RepositorySource[]{clientPackSource, this.downloadedPackSource.createRepositorySource(), folderRepositorySource});
        this.vanillaPackResources = clientPackSource.getVanillaPack();
        this.proxy = gameConfig.user.proxy;
        this.offlineDeveloperMode = gameConfig.game.offlineDeveloperMode;
        YggdrasilAuthenticationService yggdrasilAuthenticationService = this.offlineDeveloperMode ? YggdrasilAuthenticationService.createOffline((Proxy)this.proxy) : new YggdrasilAuthenticationService(this.proxy);
        this.services = Services.create((YggdrasilAuthenticationService)yggdrasilAuthenticationService, (File)this.gameDirectory);
        this.user = gameConfig.user.user;
        this.profileFuture = this.offlineDeveloperMode ? CompletableFuture.completedFuture(null) : CompletableFuture.supplyAsync(() -> this.services.sessionService().fetchProfile(this.user.getProfileId(), true), (Executor)Util.nonCriticalIoPool());
        this.userApiService = Minecraft.createUserApiService(yggdrasilAuthenticationService, gameConfig);
        this.userPropertiesFuture = CompletableFuture.supplyAsync(() -> {
            try {
                return this.userApiService.fetchProperties();
            }
            catch (AuthenticationException authenticationException) {
                LOGGER.error("Failed to fetch user properties", (Throwable)authenticationException);
                return UserApiService.OFFLINE_PROPERTIES;
            }
        }, (Executor)Util.nonCriticalIoPool());
        LOGGER.info("Setting user: {}", (Object)this.user.getName());
        LOGGER.debug("(Session ID is {})", (Object)this.user.getSessionId());
        this.demo = gameConfig.game.demo;
        this.allowsMultiplayer = !gameConfig.game.disableMultiplayer;
        this.allowsChat = !gameConfig.game.disableChat;
        this.singleplayerServer = null;
        KeybindResolver.setKeyResolver(KeyMapping::createNameSupplier);
        this.fixerUpper = DataFixers.getDataFixer();
        Hooks.startClient((File)this.gameDirectory, (Object)((Object)this));
        this.handler$znj001$fabric-registry-sync-v0$afterModInit(null);
        this.gameThread = Thread.currentThread();
        this.options = new Options(this, this.gameDirectory);
        this.handler$beg000$sodium$setFullscreen(gameConfig, null);
        this.debugEntries = new DebugScreenEntryList(this.gameDirectory, this.fixerUpper);
        boolean bl = this.options.startedCleanly;
        this.options.startedCleanly = false;
        this.options.save();
        this.running = true;
        this.tutorial = new Tutorial(this, this.options);
        this.hotbarManager = new HotbarManager(path, this.fixerUpper);
        this.handler$zeb000$fabric-data-generation-api-v1$main(null);
        LOGGER.info("Backend library: {}", (Object)RenderSystem.getBackendDescription());
        DisplayData displayData = gameConfig.display;
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            displayData = gameConfig.display.withSize(this.options.overrideWidth, this.options.overrideHeight);
        }
        if (!bl) {
            displayData = displayData.withFullscreen(false);
            this.options.fullscreenVideoModeString = null;
            LOGGER.warn("Detected unexpected shutdown during last game startup: resetting fullscreen mode");
        }
        Util.setTimeSource((TimeSource.NanoTimeSource)RenderSystem.initBackendSystem());
        this.monitorManager = new MonitorManager();
        StringBuilder stringBuilder = new StringBuilder("No supported graphics backend was found.");
        Window window = null;
        GpuDevice gpuDevice = null;
        PreferredGraphicsApi preferredGraphicsApi2 = gameConfig.game.forcedGraphicsApi;
        if (preferredGraphicsApi2 != null) {
            LOGGER.warn("Graphics backend forced to {} by launch argument, in-game preferred graphics backend setting is ignored", (Object)preferredGraphicsApi2.getSerializedName());
        } else if (!bl) {
            if (this.options.preferredGraphicsBackend().get() == PreferredGraphicsApi.VULKAN) {
                LOGGER.warn("Detected unexpected shutdown during last game startup: resetting preferred graphics API to Default");
                this.options.preferredGraphicsBackend().set(PreferredGraphicsApi.DEFAULT);
                this.options.save();
            } else if (this.options.preferredGraphicsBackend().get() == PreferredGraphicsApi.DEFAULT) {
                LOGGER.warn("Detected unexpected shutdown during last game startup: forcing preferred graphics API to OpenGL");
                this.options.preferredGraphicsBackend().set(PreferredGraphicsApi.OPENGL);
            }
        }
        PreferredGraphicsApi preferredGraphicsApi3 = preferredGraphicsApi = preferredGraphicsApi2 == null ? (PreferredGraphicsApi)this.options.preferredGraphicsBackend().get() : preferredGraphicsApi2;
        if (preferredGraphicsApi == PreferredGraphicsApi.DEFAULT) {
            this.backendCreationException = VulkanBackend.checkBackendAvailable();
        }
        String string = this.createTitle();
        PreferredGraphicsApi preferredGraphicsApi4 = preferredGraphicsApi;
        for (GpuBackend gpuBackend2 : Li.F(preferredGraphicsApi4)) {
            try {
                GLFW.glfwDefaultWindowHints();
                GLFW.glfwWindowHint((int)131088, (int)GLX.glfwBool(((Boolean)this.options.exclusiveFullscreen().get() == false ? 1 : 0) != 0));
                window = new Window(this, displayData, this.options.fullscreenVideoModeString, (Boolean)this.options.exclusiveFullscreen().get(), string, this.monitorManager, gpuBackend2);
                gpuDevice = window.backend().createDevice(window.handle(), (identifier, shaderType) -> this.getShaderManager().getShader(identifier, shaderType), new GpuDebugOptions(this.options.glDebugVerbosity, SharedConstants.DEBUG_SYNCHRONOUS_GL_LOGS, gameConfig.game.renderDebugLabels, gameConfig.game.vulkanValidation), this::loadCriticalShaders);
                deviceInfo = gpuDevice.getDeviceInfo();
                int n = deviceInfo.limits().maxTextureSizeForFormat(GpuFormat.RGBA8_UNORM);
                GLFW.glfwSetWindowSizeLimits((long)window.handle(), (int)-1, (int)-1, (int)n, (int)n);
                RenderSystem.initRenderer((GpuDevice)gpuDevice);
                LOGGER.info("Using graphics backend {}, using drivers: {}", (Object)deviceInfo.backendName(), (Object)deviceInfo.driverInfo());
                LOGGER.info("Using graphics device: {} ({})", (Object)deviceInfo.name(), (Object)deviceInfo.vendorName());
                LOGGER.info("Using graphics device extensions: {}", (Object)String.join((CharSequence)", ", deviceInfo.underlyingExtensions()));
                break;
            }
            catch (BackendCreationException backendCreationException) {
                LOGGER.error("Failed to create backend {}", (Object)gpuBackend2.getName(), (Object)backendCreationException);
                stringBuilder.append("\n\n- Tried ").append(gpuBackend2.getName()).append(": \n  ").append(backendCreationException.getMessage());
                if (this.backendCreationException == null || backendCreationException.getReason() != BackendCreationException.Reason.OPENGL_MISSING) {
                    this.backendCreationException = backendCreationException;
                }
                if (window == null) continue;
                window.close();
                window = null;
            }
        }
        if (window == null) {
            skinTextureDownloader = stringBuilder.toString();
            MessageBox.error((String)skinTextureDownloader);
            throw new Window.WindowInitFailed((String)skinTextureDownloader);
        }
        this.window = window;
        this.windowSurface = gpuDevice.createSurface(this.window.handle());
        this.textInputManager = new TextInputManager(this.window);
        this.window.setWindowCloseCallback((Runnable)new  );
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS);
        try {
            this.window.setIcon((PackResources)this.vanillaPackResources, SharedConstants.getCurrentVersion().stable() ? IconSet.RELEASE : IconSet.SNAPSHOT);
        }
        catch (IOException iOException) {
            LOGGER.error("Couldn't set icon", (Throwable)iOException);
        }
        this.mouseHandler = new MouseHandler(this);
        this.mouseHandler.setup(this.window);
        this.keyboardHandler = new KeyboardHandler(this);
        this.keyboardHandler.setup(this.window);
        this.options.applyGraphicsPreset((GraphicsPreset)this.options.graphicsPreset().get());
        this.resourceManager = new ReloadableResourceManager(PackType.CLIENT_RESOURCES);
        this.resourcePackRepository.reload();
        this.options.loadSelectedResourcePacks(this.resourcePackRepository);
        this.languageManager = new LanguageManager(this.options.languageCode, clientLanguage -> {
            if (this.player != null) {
                this.player.connection.updateSearchTrees();
            }
        });
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.languageManager);
        this.textureManager = new TextureManager((ResourceManager)this.resourceManager);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.textureManager);
        this.shaderManager = new ShaderManager(this.textureManager, this::triggerResourcePackRecovery);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.shaderManager);
        skinTextureDownloader = new SkinTextureDownloader(this.proxy, this.textureManager, (Executor)((Object)this));
        this.skinManager = new SkinManager(file.toPath().resolve("skins"), this.services, skinTextureDownloader, (Executor)((Object)this));
        this.levelSource = new LevelStorageSource(path.resolve("saves"), path.resolve("backups"), this.directoryValidator, this.fixerUpper);
        this.musicManager = new MusicManager(this);
        this.soundManager = new SoundManager(this.options);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.soundManager);
        this.atlasManager = new AtlasManager(this.textureManager, ((Integer)this.options.mipmapLevels().get()).intValue());
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.atlasManager);
        LocalPlayerResolver localPlayerResolver = new LocalPlayerResolver(this, this.services.profileResolver());
        this.playerSkinRenderCache = new PlayerSkinRenderCache(this.textureManager, this.skinManager, (ProfileResolver)localPlayerResolver);
        ClientMannequin.registerOverrides((PlayerSkinRenderCache)this.playerSkinRenderCache);
        this.fontManager = new FontManager(this.textureManager, this.atlasManager, this.playerSkinRenderCache);
        this.font = this.fontManager.createFont();
        this.fontFilterFishy = this.fontManager.createFontFilterFishy();
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.fontManager);
        this.updateFontOptions();
        this.resourceManager.registerReloadListener((PreparableReloadListener)new GrassColorReloadListener());
        this.resourceManager.registerReloadListener((PreparableReloadListener)new FoliageColorReloadListener());
        this.resourceManager.registerReloadListener((PreparableReloadListener)new DryFoliageColorReloadListener());
        this.window.setErrorSection("Startup");
        RenderSystem.setupDefaultState();
        this.window.setErrorSection("Post startup");
        this.blockColors = BlockColors.createDefault();
        this.modelManager = new ModelManager(this.blockColors, this.atlasManager, this.playerSkinRenderCache);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.modelManager);
        EquipmentAssetManager equipmentAssetManager = new EquipmentAssetManager();
        this.resourceManager.registerReloadListener((PreparableReloadListener)equipmentAssetManager);
        gpuBackend2 = new BlockModelResolver(this.modelManager);
        this.itemModelResolver = new ItemModelResolver(this.modelManager);
        this.mapTextureManager = new MapTextureManager(this.textureManager);
        this.mapRenderer = new MapRenderer(this.atlasManager, this.mapTextureManager);
        deviceInfo = yggdrasilAuthenticationService.createFriendsService(this.user.getAccessToken());
        this.remoteFriendListUpdateHandler = new RemoteFriendListUpdateHandler((FriendsService)deviceInfo, this);
        this.playerSocialManager = new PlayerSocialManager(this, this.userApiService, (FriendsService)deviceInfo, this.remoteFriendListUpdateHandler);
        if (this.playerSocialManager.isFriendListEnabled()) {
            this.remoteFriendListUpdateHandler.start();
        }
        this.entityRenderDispatcher = new EntityRenderDispatcher(this, this.textureManager, (BlockModelResolver)gpuBackend2, this.itemModelResolver, this.mapRenderer, this.atlasManager, this.font, this.options, this.modelManager.entityModels(), equipmentAssetManager, this.playerSkinRenderCache);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.entityRenderDispatcher);
        this.blockEntityRenderDispatcher = new BlockEntityRenderDispatcher(this.font, this.modelManager.entityModels(), (BlockModelResolver)gpuBackend2, this.itemModelResolver, this.entityRenderDispatcher, (SpriteGetter)this.atlasManager, this.playerSkinRenderCache);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.blockEntityRenderDispatcher);
        ParticleResources particleResources = new ParticleResources();
        this.resourceManager.registerReloadListener((PreparableReloadListener)particleResources);
        this.particleEngine = new ParticleEngine(this.level, particleResources);
        particleResources.onReload(this.particleEngine::clearParticles);
        this.gameRenderer = new GameRenderer(this, this.entityRenderDispatcher.getItemInHandRenderer(), this.modelManager);
        WindowRenderState windowRenderState = this.gameRenderer.gameRenderState().windowRenderState;
        windowRenderState.width = this.window.getWidth();
        windowRenderState.height = this.window.getHeight();
        this.levelRenderer = new LevelRenderer(this.entityRenderDispatcher, this.blockEntityRenderDispatcher, this.modelManager, this.textureManager, this.atlasManager, this.shaderManager, this.gameRenderer, this.window.getWidth(), this.window.getHeight());
        this.levelExtractor = new LevelExtractor(this, this.gameRenderer.gameRenderState().levelRenderState, this.levelRenderer);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.levelExtractor);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.levelRenderer.cloudRenderer());
        this.gpuWarnlistManager = new GpuWarnlistManager();
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.gpuWarnlistManager);
        this.resourceManager.registerReloadListener((PreparableReloadListener)this.regionalCompliancies);
        this.gui = new Gui(this, new Hud(this), this.gameRenderer.gameRenderState().guiRenderState);
        this.gui.registerReloadListeners(this.resourceManager);
        RealmsClient realmsClient = RealmsClient.getOrCreate((Minecraft)this);
        this.realmsDataFetcher = new RealmsDataFetcher(realmsClient);
        RenderSystem.setErrorCallback(this::onFullscreenError);
        RenderTarget renderTarget = this.gameRenderer.mainRenderTarget();
        if (renderTarget.width != this.window.getWidth() || renderTarget.height != this.window.getHeight()) {
            object = new StringBuilder("Recovering from unsupported resolution (" + this.window.getWidth() + "x" + this.window.getHeight() + ").\nPlease make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions).");
            try {
                list = gpuDevice.getLastDebugMessages();
                if (!list.isEmpty()) {
                    ((StringBuilder)object).append("\n\nReported GL debug messages:\n").append(String.join((CharSequence)"\n", list));
                }
            }
            catch (Throwable throwable) {
            }
            this.window.setWindowed(renderTarget.width, renderTarget.height);
            MessageBox.error((String)((StringBuilder)object).toString());
        } else if (((Boolean)this.options.fullscreen().get()).booleanValue() && !this.window.isFullscreen()) {
            if (bl) {
                this.window.toggleFullScreen();
                this.options.fullscreen().set(this.window.isFullscreen());
            } else {
                this.options.fullscreen().set(false);
            }
        }
        this.window.updateRawMouseInput((Boolean)this.options.rawMouseInput().get());
        this.window.setAllowCursorChanges((Boolean)this.options.allowCursorChanges().get());
        this.window.setDefaultErrorCallback();
        GLFW.glfwShowWindow((long)window.handle());
        this.resizeGui();
        this.loadCriticalShaders();
        b b2 = new b(false);
        mR.l();
        this.telemetryManager = new ClientTelemetryManager(this, this.userApiService, this.user);
        this.profileKeyPairManager = this.offlineDeveloperMode ? ProfileKeyPairManager.EMPTY_KEY_MANAGER : ProfileKeyPairManager.create((UserApiService)this.userApiService, (User)this.user, (Path)path);
        this.narrator = new GameNarrator(this);
        this.narrator.checkStatus(this.options.narrator().get() != NarratorStatus.OFF);
        this.reportingContext = ReportingContext.create((ReportEnvironment)ReportEnvironment.local(), (UserApiService)this.userApiService);
        TitleScreen.registerTextures((TextureManager)this.textureManager);
        TextureManager textureManager = this.textureManager;
        this.wrapOperation$beg000$sodium$registerSodiumIcon(textureManager, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)1, (String)"[net.minecraft.client.renderer.texture.TextureManager]");
            LoadingOverlay.registerTextures((TextureManager)((TextureManager)objectArray[0]));
            return null;
        });
        this.gameRenderer.registerPanoramaTextures(this.textureManager);
        this.timerQuery = new TimerQuery();
        this.gui.setScreen((Screen)new GenericMessageScreen((Component)Component.translatable((String)"gui.loadingMinecraft")));
        object = this.resourcePackRepository.openAllSelected();
        this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.INITIAL, (List)object);
        list = this.resourceManager.createReload(Util.backgroundExecutor().forName("resourceLoad"), (Executor)((Object)this), RESOURCE_RELOAD_INITIAL_TASK, (List)object);
        GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
        GameLoadCookie gameLoadCookie = new GameLoadCookie(realmsClient, gameConfig.quickPlay);
        this.gui.setOverlay((Overlay)new LoadingOverlay(this, (ReloadInstance)list, optional -> Util.ifElse((Optional)optional, throwable -> this.rollbackResourcePacks((Throwable)throwable, gameLoadCookie), () -> {
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                this.selfTest();
            }
            this.reloadStateTracker.finishReload();
            this.onResourceLoadFinished(gameLoadCookie);
        }), false));
        this.quickPlayLog = QuickPlayLog.of((String)gameConfig.quickPlay.logPath());
        this.framerateLimitTracker = new FramerateLimitTracker(this.options, this);
        this.fpsPieProfiler = new ContinuousProfiler((LongSupplier)Util.timeSource(), () -> this.fpsPieRenderTicks, this.framerateLimitTracker::isHeavilyThrottled);
        this.tracyFrameCapture = TracyClient.isAvailable() && gameConfig.game.captureTracyImages ? new TracyFrameCapture() : null;
        this.packetProcessor = new PacketProcessor(this.gameThread);
        this.telemetryManager.getOutsideSessionSender().send(TelemetryEventType.GRAPHICS_CAPABILITIES, builder -> {
            builder.putIfNotNull(TelemetryProperty.BACKEND_NAME, (Object)RenderSystem.getDevice().getDeviceInfo().backendName());
            if (this.backendCreationException != null) {
                builder.put(TelemetryProperty.BACKEND_FAILURE_MESSAGE, (Object)this.backendCreationException.getMessage());
                builder.put(TelemetryProperty.BACKEND_FAILURE_REASON, (Object)this.backendCreationException.getReason().displayName());
                builder.put(TelemetryProperty.BACKEND_FAILURE_MISSING_CAPABILITIES, (Object)String.join((CharSequence)",", this.backendCreationException.getMissingCapabilities()));
            } else {
                builder.put(TelemetryProperty.BACKEND_FAILURE_MESSAGE, (Object)"");
                builder.put(TelemetryProperty.BACKEND_FAILURE_REASON, (Object)"");
                builder.put(TelemetryProperty.BACKEND_FAILURE_MISSING_CAPABILITIES, (Object)"");
            }
        });
        this.handler$bdc001$fabric-screen-api-v1$onInit(null);
    }

    static {
        LOGGER = LogUtils.getLogger();
        DEFAULT_FONT = Identifier.withDefaultNamespace((String)"default");
        REGIONAL_COMPLIANCIES = Identifier.withDefaultNamespace((String)"regional_compliancies.json");
        RESOURCE_RELOAD_INITIAL_TASK = CompletableFuture.completedFuture(Unit.INSTANCE);
    }

    public void run() {
        this.gameThread = Thread.currentThread();
        this.handler$zil000$fabric-lifecycle-events-v1$onStart(null);
        if (Runtime.getRuntime().availableProcessors() > 4) {
            this.gameThread.setPriority(10);
        }
        DiscontinuousFrame discontinuousFrame = TracyClient.createDiscontinuousFrame((String)"Client Tick");
        try {
            boolean bl = false;
            while (this.running) {
                try {
                    SingleTickProfiler singleTickProfiler = SingleTickProfiler.createTickProfiler((String)"Renderer");
                    boolean bl2 = this.getDebugOverlay().showProfilerChart();
                    try (Profiler.Scope scope = Profiler.use((ProfilerFiller)this.constructProfiler(bl2, singleTickProfiler));){
                        this.metricsRecorder.startTick();
                        discontinuousFrame.start();
                        RenderSystem.pollEvents();
                        this.runTick(!bl);
                        discontinuousFrame.end();
                        this.metricsRecorder.endTick();
                    }
                    this.finishProfilers(bl2, singleTickProfiler);
                }
                catch (OutOfMemoryError outOfMemoryError) {
                    if (bl) {
                        throw outOfMemoryError;
                    }
                    this.emergencySave();
                    this.gui.setScreen((Screen)new OutOfMemoryScreen());
                    System.gc();
                    LOGGER.error(LogUtils.FATAL_MARKER, "Out of memory", (Throwable)outOfMemoryError);
                    bl = true;
                }
            }
        }
        catch (ReportedException reportedException) {
            LOGGER.error(LogUtils.FATAL_MARKER, "Reported exception thrown!", (Throwable)reportedException);
            this.emergencySaveAndCrash(reportedException.getReport());
        }
        catch (Throwable throwable) {
            LOGGER.error(LogUtils.FATAL_MARKER, "Unreported exception thrown!", throwable);
            this.emergencySaveAndCrash(new CrashReport("Unexpected error", throwable));
        }
    }

    public static Minecraft getInstance() {
        return instance;
    }

    public void stop() {
        this.running = false;
    }

    public void close() {
        Util.shutdownTimeSource();
        try {
            this.remoteFriendListUpdateHandler.close();
            this.timerQuery.close();
            this.telemetryManager.close();
            this.regionalCompliancies.close();
            this.atlasManager.close();
            this.fontManager.close();
            this.gameRenderer.close();
            this.shaderManager.close();
            this.levelRenderer.close();
            this.soundManager.destroy();
            this.mapTextureManager.close();
            this.textureManager.close();
            this.resourceManager.close();
            if (this.tracyFrameCapture != null) {
                this.tracyFrameCapture.close();
            }
            this.narrator.destroy();
            FreeTypeUtil.destroy();
            Util.shutdownExecutors();
            this.windowSurface.close();
            b b2 = new b(false);
            C0l.i();
            RenderSystem.shutdownRenderer();
        }
        catch (Throwable throwable) {
            LOGGER.error("Shutdown failure!", throwable);
            throw throwable;
        }
        finally {
            this.window.close();
            this.monitorManager.close();
            GLFW.glfwTerminate();
        }
    }

    private void pick(float f) {
        Entity entity;
        b b2 = new b(true);
        Jf jf = new Jf(f);
        jf.R();
        if (jf.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        Entity entity2 = this.getCameraEntity();
        if (entity2 == null) {
            return;
        }
        if (this.level == null || this.player == null) {
            return;
        }
        Profiler.get().push("pick");
        HitResult hitResult = this.hitResult = this.player.raycastHitResult(f, entity2);
        if (hitResult instanceof EntityHitResult) {
            EntityHitResult entityHitResult = (EntityHitResult)hitResult;
            entity = entityHitResult.getEntity();
        } else {
            entity = null;
        }
        this.crosshairPickEntity = entity;
        Profiler.get().pop();
    }

    public Services services() {
        return this.services;
    }

    public ClientPacketListener getConnection() {
        return this.player == null ? null : this.player.connection;
    }

    private static void unmap() throws RemapException {
        for (Identifier identifier : BuiltInRegistries.REGISTRY.keySet()) {
            Registry registry = (Registry)BuiltInRegistries.REGISTRY.getValue(identifier);
            if (!(registry instanceof RemappableRegistry)) continue;
            ((RemappableRegistry)registry).unmap();
        }
    }

    public void tick() {
        b b2 = new b(false);
        aD.V();
        D6.d();
        new Y5().R();
        this.handler$zil000$fabric-lifecycle-events-v1$onStartTick(null);
        ++this.clientTickCount;
        if (this.level != null && !this.pause) {
            this.level.tickRateManager().tick();
        }
        if (this.rightClickDelay > 0) {
            --this.rightClickDelay;
        }
        ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("gameMode");
        if (!this.pause && this.level != null) {
            this.gameMode.tick();
        }
        profilerFiller.pop();
        this.pick(1.0f);
        b b3 = new b(false);
        new Ye().R();
        this.tutorial.onLookAt(this.level, this.hitResult);
        profilerFiller.push("gui");
        this.textInputManager.tick();
        this.gui.tick();
        if (this.gui.screen() != null) {
            this.missTime = 10000;
        }
        if (this.gui.overlay() == null && this.gui.screen() == null) {
            profilerFiller.popPush("Keybindings");
            this.handleKeybinds();
            if (this.missTime > 0) {
                --this.missTime;
            }
        }
        if (this.level != null) {
            if (!this.pause) {
                profilerFiller.popPush("gameRenderer");
                this.gameRenderer.tick();
                profilerFiller.popPush("entities");
                this.level.tickEntities();
                profilerFiller.popPush("blockEntities");
                this.level.tickBlockEntities();
            }
        } else if (this.gameRenderer.currentPostEffect() != null) {
            this.gameRenderer.clearPostEffect();
        }
        this.musicManager.tick();
        this.soundManager.tick(this.pause);
        if (this.level != null) {
            ClientPacketListener clientPacketListener;
            if (!this.pause) {
                profilerFiller.popPush("level");
                if (!this.options.joinedFirstServer && this.isMultiplayerServer()) {
                    this.gui.addSocialInteractionsToast();
                    this.options.joinedFirstServer = true;
                    this.options.save();
                }
                this.tutorial.tick();
                try {
                    this.level.tick(() -> true);
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Exception in world tick");
                    if (this.level == null) {
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level");
                        crashReportCategory.setDetail("Problem", (Object)"Level is null!");
                    } else {
                        this.level.fillReportDetails(crashReport);
                    }
                    throw new ReportedException(crashReport);
                }
            }
            profilerFiller.popPush("animateTick");
            if (!this.pause && this.isLevelRunningNormally()) {
                this.level.animateTick(this.player.getBlockX(), this.player.getBlockY(), this.player.getBlockZ());
            }
            profilerFiller.popPush("particles");
            if (!this.pause && this.isLevelRunningNormally()) {
                this.particleEngine.tick();
            }
            if ((clientPacketListener = this.getConnection()) != null && !this.pause) {
                clientPacketListener.send((Packet<?>)ServerboundClientTickEndPacket.INSTANCE);
            }
        } else if (this.pendingConnection != null) {
            profilerFiller.popPush("pendingConnection");
            this.pendingConnection.tick();
        }
        profilerFiller.popPush("keyboard");
        this.keyboardHandler.tick();
        profilerFiller.pop();
        this.handler$zil000$fabric-lifecycle-events-v1$onEndTick(null);
        b b4 = new b(false);
        new Yw().R();
        if (b4.a()) {
            return;
        }
    }

    public void setLevel(ClientLevel clientLevel) {
        this.level = clientLevel;
        this.updateLevelInEngines(clientLevel);
    }

    public boolean isRunning() {
        return this.running;
    }

    public final boolean isDemo() {
        return this.demo;
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public static String getLauncherBrand() {
        return System.getProperty("minecraft.launcher.brand");
    }

    public static void fillReport(Minecraft minecraft, LanguageManager languageManager, String string, Options options, CrashReport crashReport) {
        SystemReport systemReport = crashReport.getSystemReport();
        Minecraft.fillSystemReport(systemReport, minecraft, languageManager, string, options);
    }

    public CrashReport fillReport(CrashReport crashReport) {
        SystemReport systemReport = crashReport.getSystemReport();
        try {
            Minecraft.fillSystemReport(systemReport, this, this.languageManager, this.launchedVersion, this.options);
            this.fillUptime(crashReport.addCategory("Uptime"));
            if (this.level != null) {
                this.level.fillReportDetails(crashReport);
            }
            if (this.singleplayerServer != null) {
                this.singleplayerServer.fillSystemReport(systemReport);
            }
            this.reloadStateTracker.fillCrashReport(crashReport);
        }
        catch (Throwable throwable) {
            LOGGER.error("Failed to collect details", throwable);
        }
        return crashReport;
    }

    public static void crash(Minecraft minecraft, File file, CrashReport crashReport, int n) {
        int n2 = Minecraft.saveReportAndShutdownSoundManager(minecraft, file, crashReport, n);
        System.exit(n2);
    }

    public void exitWorldAndClose() {
        try {
            LOGGER.info("Stopping!");
            this.handler$zil000$fabric-lifecycle-events-v1$onStopping(null);
            if (this.level != null) {
                this.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            }
            this.disconnectWithProgressScreen();
            if (this.gui.screen() != null) {
                this.gui.screen().removed();
                this.handler$bdc000$fabric-screen-api-v1$onScreenRemoveBecauseStopping(null);
            }
        }
        finally {
            this.close();
        }
    }

    public DataFixer getFixerUpper() {
        return this.fixerUpper;
    }

    
    private void handler$zfp000$fabric-events-interaction-v0$injectHandleInputEventsForPreAttackCallback(CallbackInfo callbackInfo) {
        int n = ((KeyMappingAccessor)this.options.keyAttack).fabric_getTimesPressed();
        this.attackCancelled = this.options.keyAttack.isDown() || n != 0 ? ((ClientPreAttackCallback)ClientPreAttackCallback.EVENT.invoker()).onClientPlayerPreAttack(this, this.player, n) : false;
    }

    
    private void handler$zfp000$fabric-events-interaction-v0$injectHandleBlockBreakingForCancelling(boolean bl, CallbackInfo callbackInfo) {
        if (this.attackCancelled) {
            if (this.gameMode != null) {
                this.gameMode.stopDestroyBlock();
            }
            callbackInfo.cancel();
        }
    }

    public User getUser() {
        return this.user;
    }

    public void disconnect(Screen screen, boolean bl) {
        this.disconnect(screen, bl, true);
    }

    public void disconnect(Screen screen, boolean bl, boolean bl2) {
        ClientPacketListener clientPacketListener = this.getConnection();
        if (clientPacketListener != null) {
            this.dropAllTasks();
            clientPacketListener.close();
            if (!bl) {
                this.clearDownloadedResourcePacks();
            }
        }
        this.playerSocialManager.stopOnlineMode();
        if (this.metricsRecorder.isRecording()) {
            this.debugClientMetricsCancel();
        }
        IntegratedServer integratedServer = this.singleplayerServer;
        this.singleplayerServer = null;
        this.gameRenderer.resetData();
        this.gameMode = null;
        this.narrator.clear();
        this.gui.setClientLevelTeardownInProgress(true);
        try {
            if (this.level != null) {
                this.gui.hud.onDisconnected();
            }
            this.level = null;
            if (integratedServer != null) {
                integratedServer.halt(false);
                this.gui.setScreen((Screen)new GenericMessageScreen(Gui.SAVING_LEVEL));
                ProfilerFiller profilerFiller = Profiler.get();
                profilerFiller.push("waitForServer");
                while (!integratedServer.isShutdown()) {
                    this.renderFrame(false);
                }
                profilerFiller.pop();
            }
            this.setScreenAndShow(screen);
            this.isLocalServer = false;
            this.updateLevelInEngines(null, bl2);
            this.player = null;
        }
        finally {
            this.gui.setClientLevelTeardownInProgress(false);
        }
        this.handler$znj000$fabric-registry-sync-v0$disconnectAfter(screen, bl, bl2, null);
    }

    public boolean isBlocked(UUID uUID) {
        return !this.isLocalOrUnknownPlayer(uUID) && this.playerSocialManager.shouldHideMessageFrom(uUID);
    }

    public boolean isTextFilteringEnabled() {
        return this.userProperties().flag(UserApiService.UserFlag.PROFANITY_FILTER_ENABLED);
    }

    public float getMusicVolume() {
        if (this.gui.screen() != null && this.gui.screen().getBackgroundMusic() != null) {
            return 1.0f;
        }
        return ((Float)this.gameRenderer.mainCamera().attributeProbe().getValue(EnvironmentAttributes.MUSIC_VOLUME, 1.0f)).floatValue();
    }

    public FramerateLimitTracker getFramerateLimitTracker() {
        return this.framerateLimitTracker;
    }

    public SoundManager getSoundManager() {
        return this.soundManager;
    }

    public EntityRenderDispatcher getEntityRenderDispatcher() {
        return this.entityRenderDispatcher;
    }

    public boolean shouldEntityAppearGlowing(Entity entity) {
        b b2 = new b(true);
        if (NW.K()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return entity.isCurrentlyGlowing() || this.player != null && this.player.isSpectator() && this.options.keySpectatorOutlines.isDown() && entity.is(EntityTypes.PLAYER);
    }

    public LanguageManager getLanguageManager() {
        return this.languageManager;
    }

    public boolean isWindowActive() {
        return this.window.isFocused();
    }

    public BlockColors getBlockColors() {
        return this.blockColors;
    }

    public MapRenderer getMapRenderer() {
        return this.mapRenderer;
    }

    public DeltaTracker getDeltaTracker() {
        return this.deltaTracker;
    }

    public void updateMaxMipLevel(int n) {
        this.atlasManager.updateMaxMipLevel(n);
    }

    public void prepareForMultiplayer() {
        this.playerSocialManager.startOnlineMode();
        this.getProfileKeyPairManager().prepareKeyPair();
    }

    public Component grabPanoramixScreenshot(File file) {
        int n = 4;
        int n2 = 4096;
        int n3 = 4096;
        int n4 = this.window.getWidth();
        int n5 = this.window.getHeight();
        RenderTarget renderTarget = this.gameRenderer.mainRenderTarget();
        float f = this.player.getXRot();
        float f2 = this.player.getYRot();
        float f3 = this.player.xRotO;
        float f4 = this.player.yRotO;
        this.gameRenderer.setRenderBlockOutline(false);
        Camera camera = this.gameRenderer.mainCamera();
        try {
            camera.enablePanoramicMode();
            this.window.setWidth(4096);
            this.window.setHeight(4096);
            renderTarget.resize(4096, 4096);
            for (int i = 0; i < 6; ++i) {
                switch (i) {
                    case 0: {
                        this.player.setYRot(f2);
                        this.player.setXRot(0.0f);
                        break;
                    }
                    case 1: {
                        this.player.setYRot((f2 + 90.0f) % 360.0f);
                        this.player.setXRot(0.0f);
                        break;
                    }
                    case 2: {
                        this.player.setYRot((f2 + 180.0f) % 360.0f);
                        this.player.setXRot(0.0f);
                        break;
                    }
                    case 3: {
                        this.player.setYRot((f2 - 90.0f) % 360.0f);
                        this.player.setXRot(0.0f);
                        break;
                    }
                    case 4: {
                        this.player.setYRot(f2);
                        this.player.setXRot(-90.0f);
                        break;
                    }
                    default: {
                        this.player.setYRot(f2);
                        this.player.setXRot(90.0f);
                    }
                }
                this.player.yRotO = this.player.getYRot();
                this.player.xRotO = this.player.getXRot();
                this.gameRenderer.update(DeltaTracker.ONE);
                this.gameRenderer.extract(DeltaTracker.ONE, true);
                this.gameRenderer.renderLevel(DeltaTracker.ONE);
                try {
                    Thread.sleep(10L);
                }
                catch (InterruptedException interruptedException) {
                }
                Screenshot.grab((File)file, (String)("panorama_" + i + ".png"), (RenderTarget)renderTarget, (int)4, component -> {});
            }
            MutableComponent mutableComponent = Component.literal((String)file.getName()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> style.withClickEvent((ClickEvent)new ClickEvent.OpenFile(file.getAbsoluteFile())));
            MutableComponent mutableComponent2 = Component.translatable((String)"screenshot.success", (Object[])new Object[]{mutableComponent});
            return mutableComponent2;
        }
        catch (Exception exception) {
            LOGGER.error("Couldn't save image", (Throwable)exception);
            MutableComponent mutableComponent = Component.translatable((String)"screenshot.failure", (Object[])new Object[]{exception.getMessage()});
            return mutableComponent;
        }
        finally {
            this.player.setXRot(f);
            this.player.setYRot(f2);
            this.player.xRotO = f3;
            this.player.yRotO = f4;
            this.gameRenderer.setRenderBlockOutline(true);
            this.window.setWidth(n4);
            this.window.setHeight(n5);
            renderTarget.resize(n4, n5);
            camera.disablePanoramicMode();
        }
    }

    public Music getSituationalMusic() {
        Music music = (Music)Optionull.map((Object)this.gui.screen(), Screen::getBackgroundMusic);
        if (music != null) {
            return music;
        }
        Camera camera = this.gameRenderer.mainCamera();
        if (this.player != null) {
            Level level = this.player.level();
            if (level.dimension() == Level.END && this.gui.hud.getBossOverlay().shouldPlayMusic()) {
                return Musics.END_BOSS;
            }
            BackgroundMusic backgroundMusic = (BackgroundMusic)camera.attributeProbe().getValue(EnvironmentAttributes.BACKGROUND_MUSIC, 1.0f);
            boolean bl = this.player.getAbilities().instabuild && this.player.getAbilities().mayfly;
            boolean bl2 = this.player.isUnderWater();
            return backgroundMusic.select(bl, bl2).orElse(null);
        }
        return Musics.MENU;
    }

    public DownloadedPackSource getDownloadedPackSource() {
        return this.downloadedPackSource;
    }

    public EntityModelSet getEntityModels() {
        return (EntityModelSet)this.modelManager.entityModels().get();
    }

    public ReportingContext getReportingContext() {
        return this.reportingContext;
    }

    public Path getResourcePackDirectory() {
        return this.resourcePackDirectory;
    }

    public void showDebugChat(Component component) {
        this.gui.hud.getChat().addClientSystemMessage(component);
        this.getNarrator().saySystemQueued(component);
    }

    public boolean showOnlyReducedInfo() {
        return this.player != null && this.player.isReducedDebugInfo() || (Boolean)this.options.reducedDebugInfo().get() != false;
    }

    public AtlasManager getAtlasManager() {
        return this.atlasManager;
    }

    public void onTextInputFocusChange(GuiEventListener guiEventListener, boolean bl) {
        this.textInputManager.onTextInputFocusChange(bl);
        if (this.gui.screen() != null) {
            if (bl) {
                this.keyboardHandler.resubmitLastPreeditEvent(guiEventListener);
            } else {
                KeyboardHandler.submitPreeditEvent(guiEventListener, null);
            }
        }
    }

    public void setLastInputType(InputType inputType) {
        this.lastInputType = inputType;
    }

    public Thread getRunningThread() {
        return this.gameThread;
    }

    public Tutorial getTutorial() {
        return this.tutorial;
    }

    public SkinManager getSkinManager() {
        return this.skinManager;
    }

    public MapTextureManager getMapTextureManager() {
        return this.mapTextureManager;
    }

    public ItemModelResolver getItemModelResolver() {
        return this.itemModelResolver;
    }

    public boolean canInterruptScreen() {
        return this.gui.canInterruptScreen();
    }

    public Collection<SimpleGizmoCollector.GizmoInstance> getPerTickGizmos() {
        return this.drainedLatestTickGizmos;
    }

    public HotbarManager getHotbarManager() {
        return this.hotbarManager;
    }

    public InputType getLastInputType() {
        return this.lastInputType;
    }

    public GameNarrator getNarrator() {
        return this.narrator;
    }

    public IntegratedServer getSingleplayerServer() {
        return this.singleplayerServer;
    }

    private void onFullscreenError(int n, long l) {
        this.options.enableVsync().set(false);
        this.options.save();
    }

    public GpuSurface windowSurface() {
        return this.windowSurface;
    }

    public TextInputManager textInputManager() {
        return this.textInputManager;
    }

    public boolean allowsMultiplayer() {
        return this.allowsMultiplayer && this.userProperties().flag(UserApiService.UserFlag.SERVERS_ALLOWED) && this.multiplayerBan() == null && !this.isNameBanned();
    }

    private String createTitle() {
        StringBuilder stringBuilder = new StringBuilder("Minecraft");
        if (Minecraft.checkModStatus().shouldReportAsModified()) {
            stringBuilder.append("*");
        }
        stringBuilder.append(" ");
        stringBuilder.append(SharedConstants.getCurrentVersion().name());
        ClientPacketListener clientPacketListener = this.getConnection();
        if (clientPacketListener != null && clientPacketListener.getConnection().isConnected()) {
            stringBuilder.append(" - ");
            ServerData serverData = this.getCurrentServer();
            if (this.singleplayerServer != null && !this.singleplayerServer.isPublished()) {
                stringBuilder.append(I18n.get((String)"title.singleplayer", (Object[])new Object[0]));
            } else if (serverData != null && serverData.isRealm()) {
                stringBuilder.append(I18n.get((String)"title.multiplayer.realms", (Object[])new Object[0]));
            } else if (this.singleplayerServer != null || serverData != null && serverData.isLan()) {
                stringBuilder.append(I18n.get((String)"title.multiplayer.lan", (Object[])new Object[0]));
            } else {
                stringBuilder.append(I18n.get((String)"title.multiplayer.other", (Object[])new Object[0]));
            }
        }
        return stringBuilder.toString();
    }

    private void loadCriticalShaders() {
        this.gameRenderer.preloadUiShader(this.vanillaPackResources.asProvider());
    }

    private float getTickTargetMillis(float f) {
        TickRateManager tickRateManager;
        if (this.level != null && (tickRateManager = this.level.tickRateManager()).runsNormally()) {
            return Math.max(f, tickRateManager.millisecondsPerTick());
        }
        return f;
    }

    public DirectoryValidator directoryValidator() {
        return this.directoryValidator;
    }

    private static boolean countryEqualsISO3(Object object) {
        try {
            return Locale.getDefault().getISO3Country().equals(object);
        }
        catch (MissingResourceException missingResourceException) {
            return false;
        }
    }

    private static UserApiService createUserApiService(YggdrasilAuthenticationService yggdrasilAuthenticationService, GameConfig gameConfig) {
        if (gameConfig.game.offlineDeveloperMode) {
            return UserApiService.OFFLINE;
        }
        return yggdrasilAuthenticationService.createUserApiService(gameConfig.user.user.getAccessToken());
    }

    public QuickPlayLog quickPlayLog() {
        return this.quickPlayLog;
    }

    public RealmsDataFetcher realmsDataFetcher() {
        return this.realmsDataFetcher;
    }

    public PacketProcessor packetProcessor() {
        return this.packetProcessor;
    }

    public boolean hasControlDown() {
        Window window = this.getWindow();
        return InputConstants.isKeyDown((Window)window, (int)341) || InputConstants.isKeyDown((Window)window, (int)345);
    }

    private void onResourceLoadFinished(GameLoadCookie gameLoadCookie) {
        if (!this.gameLoadFinished) {
            this.gameLoadFinished = true;
            this.onGameLoadFinished(gameLoadCookie);
        }
    }

    private void onGameLoadFinished(GameLoadCookie gameLoadCookie) {
        this.handler$beg000$sodium$postInit(gameLoadCookie, null);
        Runnable runnable = this.gui.buildInitialScreens(gameLoadCookie);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS);
        GameLoadTimesEvent.INSTANCE.send(this.telemetryManager.getOutsideSessionSender());
        runnable.run();
        this.options.startedCleanly = true;
        this.options.save();
    }

    void updateFontOptions() {
        this.fontManager.updateOptions(this.options);
    }

    public void clearResourcePacksOnError(Throwable throwable, Component component, GameLoadCookie gameLoadCookie) {
        LOGGER.info("Caught error loading resourcepacks, removing all selected resourcepacks", throwable);
        this.reloadStateTracker.startRecovery(throwable);
        this.downloadedPackSource.onRecovery();
        this.resourcePackRepository.setSelected(Collections.emptyList());
        this.options.resourcePacks.clear();
        this.options.incompatibleResourcePacks.clear();
        this.options.save();
        this.reloadResourcePacks(true, gameLoadCookie).thenRunAsync(() -> this.addResourcePackLoadFailToast(component), (Executor)((Object)this));
    }

    private void rollbackResourcePacks(Throwable throwable, GameLoadCookie gameLoadCookie) {
        if (this.resourcePackRepository.getSelectedIds().size() > 1) {
            this.clearResourcePacksOnError(throwable, null, gameLoadCookie);
        } else {
            Util.throwAsRuntime((Throwable)throwable);
        }
    }

    private void abortResourcePackRecovery() {
        this.gui.setOverlay(null);
        if (this.level != null) {
            this.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            this.disconnectWithProgressScreen();
        }
        this.gui.setScreen((Screen)new TitleScreen());
        this.addResourcePackLoadFailToast(null);
    }

    public String getLaunchedVersion() {
        return this.launchedVersion;
    }

    public LevelStorageSource getLevelSource() {
        return this.levelSource;
    }

    public ServerData getCurrentServer() {
        return (ServerData)Optionull.map((Object)this.getConnection(), ClientPacketListener::getServerData);
    }

    private void finishProfilers(boolean bl, SingleTickProfiler singleTickProfiler) {
        if (singleTickProfiler != null) {
            singleTickProfiler.endTick();
        }
        ProfilerPieChart profilerPieChart = this.getDebugOverlay().getProfilerPieChart();
        if (bl) {
            profilerPieChart.setPieChartResults(this.fpsPieProfiler.getResults());
        } else {
            profilerPieChart.setPieChartResults(null);
        }
    }

    private void emergencySave() {
        MemoryReserve.release();
        try {
            if (this.isLocalServer && this.singleplayerServer != null) {
                this.singleplayerServer.halt(true);
            }
            this.disconnectWithSavingScreen();
        }
        catch (Throwable throwable) {
        }
        System.gc();
    }

    public static ModCheck checkModStatus() {
        return ModCheck.identify((String)"vanilla", ClientBrandRetriever::getClientModName, (String)"Client", Minecraft.class);
    }

    public boolean isEnforceUnicode() {
        return (Boolean)this.options.forceUnicodeFont().get();
    }

    public ModelManager getModelManager() {
        return this.modelManager;
    }

    public void updateTitle() {
        this.window.setTitle(this.createTitle());
    }

    public boolean isOfflineDeveloperMode() {
        return this.offlineDeveloperMode;
    }

    public void emergencySaveAndCrash(CrashReport crashReport) {
        MemoryReserve.release();
        CrashReport crashReport2 = this.fillReport(crashReport);
        int n = Minecraft.saveReportAndShutdownSoundManager(this, this.gameDirectory, crashReport2, -1);
        this.emergencySave();
        System.exit(n);
    }

    public DebugScreenOverlay getDebugOverlay() {
        return this.gui.hud.getDebugOverlay();
    }

    public CompletableFuture<Void> reloadResourcePacks() {
        CompletableFuture<Void> completableFuture = this.reloadResourcePacks(false, null);
        this.handler$beg000$sodium$postResourceReload(null);
        return completableFuture;
    }

    private CompletableFuture<Void> reloadResourcePacks(boolean bl, GameLoadCookie gameLoadCookie) {
        if (this.pendingReload != null) {
            return this.pendingReload;
        }
        CompletableFuture<Void> completableFuture = new CompletableFuture<Void>();
        if (!bl && this.gui.overlay() instanceof LoadingOverlay) {
            this.pendingReload = completableFuture;
            return completableFuture;
        }
        this.resourcePackRepository.reload();
        List list = this.resourcePackRepository.openAllSelected();
        if (!bl) {
            this.reloadStateTracker.startReload(ResourceLoadStateTracker.ReloadReason.MANUAL, list);
        }
        this.gui.setOverlay((Overlay)new LoadingOverlay(this, this.resourceManager.createReload(Util.backgroundExecutor().forName("resourceLoad"), (Executor)((Object)this), RESOURCE_RELOAD_INITIAL_TASK, list), optional -> Util.ifElse((Optional)optional, throwable -> {
            if (bl) {
                this.downloadedPackSource.onRecoveryFailure();
                this.abortResourcePackRecovery();
            } else {
                this.rollbackResourcePacks((Throwable)throwable, gameLoadCookie);
            }
        }, () -> {
            this.levelExtractor.allChanged();
            this.reloadStateTracker.finishReload();
            this.downloadedPackSource.onReloadSuccess();
            completableFuture.complete(null);
            this.onResourceLoadFinished(gameLoadCookie);
        }), !bl));
        return completableFuture;
    }

    private ProfilerFiller constructProfiler(boolean bl, SingleTickProfiler singleTickProfiler) {
        InactiveProfiler inactiveProfiler;
        if (!bl) {
            this.fpsPieProfiler.disable();
            if (!this.metricsRecorder.isRecording() && singleTickProfiler == null) {
                return InactiveProfiler.INSTANCE;
            }
        }
        if (bl) {
            if (!this.fpsPieProfiler.isEnabled()) {
                this.fpsPieRenderTicks = 0;
                this.fpsPieProfiler.enable();
            }
            ++this.fpsPieRenderTicks;
            inactiveProfiler = this.fpsPieProfiler.getFiller();
        } else {
            inactiveProfiler = InactiveProfiler.INSTANCE;
        }
        if (this.metricsRecorder.isRecording()) {
            inactiveProfiler = ProfilerFiller.combine((ProfilerFiller)inactiveProfiler, (ProfilerFiller)this.metricsRecorder.getProfiler());
        }
        return SingleTickProfiler.decorateFiller((ProfilerFiller)inactiveProfiler, (SingleTickProfiler)singleTickProfiler);
    }

    public boolean isGameLoadFinished() {
        return this.gameLoadFinished;
    }

    public Gizmos.TemporaryCollection collectPerTickGizmos() {
        return Gizmos.withCollector((GizmoCollector)this.perTickGizmos);
    }

    public void cursorEntered() {
        this.mouseHandler.cursorEntered();
    }

    public long getFrameTimeNs() {
        return this.frameTimeNs;
    }

    public void sendLowDiskSpaceWarning() {
        this.execute(() -> SystemToast.onLowDiskSpace((Minecraft)this));
    }

    public void disconnectWithSavingScreen() {
        this.disconnect((Screen)new GenericMessageScreen(Gui.SAVING_LEVEL), false);
    }

    private boolean isLevelRunningNormally() {
        return this.level == null || this.level.tickRateManager().runsNormally();
    }

    public boolean hasSingleplayerServer() {
        return this.isLocalServer && this.singleplayerServer != null;
    }

    private void pauseIfInactive() {
        if (this.window.isFocused() || !this.options.pauseOnLostFocus) {
            this.lastActiveTime = Util.getMillis();
        } else if (Util.getMillis() - this.lastActiveTime > 500L) {
            this.pauseGame(false);
        }
    }

    public void renderFrame(boolean bl) {
        long l;
        boolean bl2;
        FrameProbe.frame();
        b b2 = new b(false);
        oR.P();
        k3.s.c();
        k3.M.c();
        C0l.Y();
        _P.M().L(System.nanoTime());
        _P.y().C();
        if (this.windowSurface.isAcquired()) {
            return;
        }
        ProfilerFiller profilerFiller = Profiler.get();
        try (Gizmos.TemporaryCollection temporaryCollection = this.levelExtractor.collectPerFrameMainThreadGizmos();){
            profilerFiller.push("update window");
            this.window.updateFullscreenIfChanged();
            if (this.windowSurfaceNeedsReconfiguring || this.windowSurface.isSuboptimal() && !this.surfaceIsInvalid) {
                int[] nArray = new int[1];
                int[] nArray2 = new int[1];
                GLFW.glfwGetFramebufferSize((long)this.window.handle(), (int[])nArray, (int[])nArray2);
                if (nArray[0] != 0 || nArray2[0] != 0) {
                    GpuSurface.PresentMode presentMode = GpuSurface.PresentMode.getSupportedVsyncMode((Collection)this.windowSurface.supportedPresentModes(), (boolean)((Boolean)this.options.enableVsync().get()));
                    GpuSurface.Configuration configuration = new GpuSurface.Configuration(nArray[0], nArray2[0], presentMode);
                    try {
                        this.windowSurface.configure(configuration);
                        this.surfaceIsInvalid = false;
                    }
                    catch (SurfaceException surfaceException) {
                        LOGGER.warn("Couldn't configure surface to {}: {}", (Object)configuration, (Object)surfaceException);
                        this.surfaceIsInvalid = true;
                    }
                }
                this.windowSurfaceNeedsReconfiguring = false;
            }
            if (!this.surfaceIsInvalid && !this.window.isMinimized()) {
                try {
                    this.windowSurface.acquireNextTexture();
                }
                catch (SurfaceException surfaceException) {
                    LOGGER.warn("Couldn't acquire next surface texture with config {}: {}", (Object)this.windowSurface.currentConfiguration(), (Object)surfaceException);
                    this.surfaceIsInvalid = true;
                    this.windowSurfaceNeedsReconfiguring = true;
                }
            }
            profilerFiller.popPush("update");
            this.deltaTracker.advanceRealTime(Util.getMillis());
            if (this.debugEntries.isCurrentlyEnabled(DebugScreenEntries.GPU_UTILIZATION) || this.metricsRecorder.isRecording()) {
                boolean bl3 = bl2 = this.timerQuery.getStatus() == TimerQuery.Status.NOT_RECORDING;
                if (bl2) {
                    this.timerQuery.beginProfile();
                }
            } else {
                bl2 = false;
                this.gpuUtilization = 0.0;
            }
            l = Util.getNanos();
            this.pauseIfInactive();
            this.gui.update();
            if (this.isGameLoadFinished() && bl && this.level != null) {
                this.level.update();
            }
            this.gameRenderer.update(this.deltaTracker);
            float f = this.deltaTracker.getGameTimeDeltaPartialTick(false);
            this.pick(f);
            profilerFiller.popPush("extract");
            this.gameRenderer.gameRenderState().framerateLimit = this.framerateLimitTracker.getFramerateLimit();
            this.gameRenderer.extract(this.deltaTracker, bl);
        }
        temporaryCollection = this.levelRenderer.collectPerFrameRenderThreadGizmos();
        try {
            profilerFiller.popPush("gpuAsync");
            RenderSystem.executePendingTasks();
            profilerFiller.pop();
            this.gameRenderer.render(this.deltaTracker, bl);
        }
        finally {
            if (temporaryCollection != null) {
                temporaryCollection.close();
            }
        }
        profilerFiller.push("present");
        if (this.windowSurface.isAcquired()) {
            temporaryCollection = this.gameRenderer.mainRenderTarget().getColorTextureView();
            if (temporaryCollection == null) {
                throw new IllegalStateException("Can't blit to screen, color texture doesn't exist yet");
            }
            this.windowSurface.blitFromTexture(RenderSystem.getDevice().createCommandEncoder(), (GpuTextureView)temporaryCollection);
        }
        this.frameTimeNs = Util.getNanos() - l;
        if (bl2) {
            this.timerQuery.endProfile();
        }
        profilerFiller.popPush("swapBuffers");
        if (this.tracyFrameCapture != null) {
            this.tracyFrameCapture.upload();
            this.tracyFrameCapture.capture(this.gameRenderer.mainRenderTarget());
        }
        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        b b3 = new b(false);
        C0l.y((GpuSurface)this.windowSurface);
        oR.Y();
        commandEncoder.submit();
        if (this.windowSurface.isAcquired()) {
            GpuSurface gpuSurface = this.windowSurface;
            Li.C(gpuSurface);
        }
        if (this.tracyFrameCapture != null) {
            this.tracyFrameCapture.endFrame();
        }
        DynamicUniforms dynamicUniforms = RenderSystem.getDynamicUniforms();
        b b4 = new b(false);
        C.U();
        fR.G();
        mf.m();
        dynamicUniforms.reset();
        this.levelRenderer.endFrame();
        profilerFiller.popPush("frameLimiter");
        int n = this.gameRenderer.gameRenderState().framerateLimit;
        if (n < 260) {
            FramerateLimiter.limitDisplayFPS((int)n);
        }
        profilerFiller.popPush("fpsUpdate");
        ++this.frames;
        long l2 = Util.getNanos();
        long l3 = l2 - this.lastNanoTime;
        if (bl2) {
            this.savedCpuDuration = l3;
        }
        this.getDebugOverlay().logFrameDuration(l3);
        this.lastNanoTime = l2;
        this.gpuUtilization = (double)this.timerQuery.get() * 100.0 / (double)this.savedCpuDuration;
        while (Util.getMillis() >= this.lastTime + 1000L) {
            fps = this.frames;
            this.handler$bgd000$sodium$updatePercentileCache(bl, null);
            this.lastTime += 1000L;
            this.frames = 0;
        }
        profilerFiller.pop();
    }

    public void framebufferSizeChanged() {
        this.invalidateSurfaceConfiguration();
        this.resizeGui();
    }

    private void handleKeybinds() {
        int n;
        while (this.options.keyTogglePerspective.consumeClick()) {
            CameraType cameraType = this.options.getCameraType();
            this.options.setCameraType(this.options.getCameraType().cycle());
            if (cameraType.isFirstPerson() == this.options.getCameraType().isFirstPerson()) continue;
            this.gameRenderer.checkEntityPostEffect(this.options.getCameraType().isFirstPerson() ? this.getCameraEntity() : null);
        }
        while (this.options.keySmoothCamera.consumeClick()) {
            this.options.smoothCamera = !this.options.smoothCamera;
        }
        this.gui.handleKeybinds();
        while (this.options.keyToggleSpectatorShaderEffects.consumeClick()) {
            this.gameRenderer.togglePostEffect();
        }
        for (n = 0; n < 9; ++n) {
            boolean bl = this.options.keySaveHotbarActivator.isDown();
            boolean bl2 = this.options.keyLoadHotbarActivator.isDown();
            if (!this.options.keyHotbarSlots[n].consumeClick()) continue;
            if (this.player.isSpectator()) {
                this.gui.hud.getSpectatorGui().onHotbarSelected(n);
                continue;
            }
            if (this.player.hasInfiniteMaterials() && this.gui.screen() == null && (bl2 || bl)) {
                CreativeModeInventoryScreen.handleHotbarLoadOrSave((Minecraft)this, (int)n, (boolean)bl2, (boolean)bl);
                continue;
            }
            this.player.getInventory().setSelectedSlot(n);
        }
        while (this.options.keyInventory.consumeClick()) {
            if (this.gameMode.isServerControlledInventory()) {
                this.player.sendOpenInventory();
                continue;
            }
            this.tutorial.onOpenInventory();
            this.gui.setScreen((Screen)new InventoryScreen((Player)this.player));
        }
        while (this.options.keyQuickActions.consumeClick()) {
            this.getQuickActionsDialog().ifPresent(holder -> this.player.connection.showDialog((Holder<Dialog>)holder, this.gui.screen()));
        }
        while (this.options.keySwapOffhand.consumeClick()) {
            if (this.player.isSpectator()) continue;
            this.getConnection().send((Packet<?>)new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
        }
        while (this.options.keyDrop.consumeClick()) {
            if (this.player.isSpectator() || !this.player.drop(this.hasControlDown())) continue;
            this.player.swing(InteractionHand.MAIN_HAND);
        }
        n = 0;
        this.handler$zfp000$fabric-events-interaction-v0$injectHandleInputEventsForPreAttackCallback(null);
        if (this.player.isUsingItem()) {
            if (!this.options.keyUse.isDown()) {
                this.gameMode.releaseUsingItem(this.player);
            }
            while (this.options.keyAttack.consumeClick()) {
            }
            while (this.options.keyUse.consumeClick()) {
            }
            while (this.options.keyPickItem.consumeClick()) {
            }
        } else {
            while (this.options.keyAttack.consumeClick()) {
                n |= this.startAttack();
            }
            while (this.options.keyUse.consumeClick()) {
                this.startUseItem();
            }
            while (this.options.keyPickItem.consumeClick()) {
                this.pickBlockOrEntity();
            }
            if (this.player.isSpectator()) {
                while (this.options.keySpectatorHotbar.consumeClick()) {
                    this.gui.hud.getSpectatorGui().onHotbarActionKeyPressed();
                }
            }
        }
        if (this.options.keyUse.isDown() && this.rightClickDelay == 0 && !this.player.isUsingItem()) {
            this.startUseItem();
        }
        this.continueAttack(this.gui.screen() == null && n == 0 && this.options.keyAttack.isDown() && this.mouseHandler.isMouseGrabbed());
    }

    public boolean isMultiplayerServer() {
        return !this.isLocalServer || this.singleplayerServer != null && this.singleplayerServer.isPublished();
    }

    private Path archiveProfilingReport(SystemReport systemReport, List<Path> list) {
        Path path;
        Object object;
        String string = this.isLocalServer() ? this.getSingleplayerServer().getWorldData().getLevelName() : ((object = this.getCurrentServer()) != null ? ((ServerData)object).name : "unknown");
        try {
            object = String.format(Locale.ROOT, "%s-%s-%s", Util.getFilenameFormattedDateTime(), string, SharedConstants.getCurrentVersion().id());
            String object2 = FileUtil.findAvailableName((Path)MetricsPersister.PROFILING_RESULTS_DIR, (String)object, (String)".zip");
            path = MetricsPersister.PROFILING_RESULTS_DIR.resolve(object2);
        }
        catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
        try {
            object = new FileZipper(path);
            try {
                object.add(Paths.get("system.txt", new String[0]), systemReport.toLineSeparatedString());
                object.add(Paths.get("client", new String[0]).resolve(this.options.getFile().getName()), this.options.dumpOptionsForReport());
                list.forEach(arg_0 -> ((FileZipper)object).add(arg_0));
            }
            finally {
                object.close();
            }
        }
        catch (Throwable throwable) {
            for (Path path2 : list) {
                try {
                    FileUtils.forceDelete((File)path2.toFile());
                }
                catch (IOException iOException) {
                    LOGGER.warn("Failed to delete temporary profiling result {}", (Object)path2, (Object)iOException);
                }
            }
            throw throwable;
        }
        for (Path path3 : list) {
            try {
                FileUtils.forceDelete((File)path3.toFile());
            }
            catch (IOException iOException) {
                LOGGER.warn("Failed to delete temporary profiling result {}", (Object)path3, (Object)iOException);
            }
        }
        return path;
    }

    private static SystemReport fillSystemReport(SystemReport systemReport, Minecraft minecraft, LanguageManager languageManager, String string, Options options) {
        Object object;
        DeviceInfo deviceInfo;
        systemReport.setDetail("Launched Version", () -> string);
        String string2 = Minecraft.getLauncherBrand();
        if (string2 != null) {
            systemReport.setDetail("Launcher name", string2);
        }
        systemReport.setDetail("Backend library", RenderSystem::getBackendDescription);
        systemReport.setDetail("Window size", () -> minecraft != null ? minecraft.window.getWidth() + "x" + minecraft.window.getHeight() : "<not initialized>");
        systemReport.setDetail("Surface Info", () -> {
            if (minecraft == null || minecraft.windowSurface == null) {
                return "<no surface>";
            }
            StringBuilder stringBuilder = new StringBuilder();
            if (minecraft.windowSurface.isAcquired()) {
                stringBuilder.append("acquired, ");
            }
            if (minecraft.windowSurface.isSuboptimal()) {
                stringBuilder.append("suboptimal, ");
            }
            if (minecraft.windowSurface.currentConfiguration().isEmpty()) {
                stringBuilder.append("unconfigured");
            } else {
                GpuSurface.Configuration configuration = (GpuSurface.Configuration)minecraft.windowSurface.currentConfiguration().get();
                stringBuilder.append(configuration.presentMode()).append(", ");
                stringBuilder.append(configuration.width()).append(" x ").append(configuration.height());
            }
            return stringBuilder.toString();
        });
        systemReport.setDetail("GFLW Platform", Window::getPlatform);
        GpuDevice gpuDevice = RenderSystem.tryGetDevice();
        DeviceInfo deviceInfo2 = deviceInfo = gpuDevice == null ? null : gpuDevice.getDeviceInfo();
        if (deviceInfo != null) {
            systemReport.setDetail("Graphics Device", deviceInfo.name());
            systemReport.setDetail("Graphics Backend", deviceInfo.backendName());
            systemReport.setDetail("Graphics Vendor", deviceInfo.vendorName());
            systemReport.setDetail("Graphics Drivers", deviceInfo.driverInfo());
            systemReport.setDetail("Graphics Device Extensions", String.join((CharSequence)", ", deviceInfo.underlyingExtensions()));
            systemReport.setDetail("Graphics Device Type", deviceInfo.type().toString());
            systemReport.setDetail("Graphics Device Features", deviceInfo.features().toString());
        } else {
            systemReport.setDetail("Graphics Device", "<none>");
        }
        if (minecraft != null && minecraft.backendCreationException != null) {
            object = minecraft.backendCreationException;
            systemReport.setDetail("Backend failure message", object.getMessage());
            systemReport.setDetail("Backend failure reason", object.getReason().displayName());
            systemReport.setDetail("Backend failure missing capabilities", String.join((CharSequence)", ", object.getMissingCapabilities()));
        }
        systemReport.setDetail("GL debug messages", () -> {
            if (gpuDevice == null) {
                return "<no renderer available>";
            }
            if (gpuDevice.isDebuggingEnabled()) {
                return String.join((CharSequence)"\n", gpuDevice.getLastDebugMessages());
            }
            return "<debugging unavailable>";
        });
        systemReport.setDetail("Is Modded", () -> Minecraft.checkModStatus().fullDescription());
        systemReport.setDetail("Universe", () -> minecraft != null ? Long.toHexString(minecraft.canary) : "404");
        systemReport.setDetail("Type", "Client");
        if (options != null) {
            if (minecraft != null && (object = minecraft.getGpuWarnlistManager().getAllWarnings()) != null) {
                systemReport.setDetail("GPU Warnings", (String)object);
            }
            systemReport.setDetail("Transparency", (Boolean)options.improvedTransparency().get() != false ? "shader" : "regular");
            systemReport.setDetail("Render Distance", options.getEffectiveRenderDistance() + "/" + String.valueOf(options.renderDistance().get()) + " chunks");
            systemReport.setDetail("Narrator config", ((NarratorStatus)options.narrator().get()).toString());
        }
        if (minecraft != null) {
            systemReport.setDetail("Narrator status", () -> minecraft.narrator.isActive());
            systemReport.setDetail("Resource Packs", () -> PackRepository.displayPackList((Collection)minecraft.getResourcePackRepository().getSelectedPacks()));
            systemReport.setDetail("Sound Cache", () -> {
                SoundBufferLibrary.DebugOutput.Counter counter = new SoundBufferLibrary.DebugOutput.Counter();
                minecraft.getSoundManager().getSoundCacheDebugStats((SoundBufferLibrary.DebugOutput)counter);
                return String.format(Locale.ROOT, "%d bytes in %d buffers", counter.totalSize(), counter.totalCount());
            });
        }
        if (languageManager != null) {
            systemReport.setDetail("Current Language", () -> languageManager.getSelected());
        }
        systemReport.setDetail("Locale", String.valueOf(Locale.getDefault()));
        systemReport.setDetail("System encoding", () -> System.getProperty("sun.jnu.encoding", "<not set>"));
        systemReport.setDetail("File encoding", () -> System.getProperty("file.encoding", "<not set>"));
        systemReport.setDetail("CPU", GLX::_getCpuInfo);
        return systemReport;
    }

    private void debugClientMetricsCancel() {
        this.metricsRecorder.cancel();
        if (this.singleplayerServer != null) {
            this.singleplayerServer.cancelRecordingMetrics();
        }
    }

    private void continueAttack(boolean bl) {
        b b2 = new b(true);
        L1 l1 = _P.j();
        if (l1 != null && l1.T().c()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("continueAttack", true);
        this.handler$zfp000$fabric-events-interaction-v0$injectHandleBlockBreakingForCancelling(bl, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        if (!bl) {
            this.missTime = 0;
        }
        if (this.missTime > 0 || this.player.isUsingItem()) {
            return;
        }
        ItemStack itemStack = this.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (itemStack.has(DataComponents.PIERCING_WEAPON)) {
            return;
        }
        if (bl && this.hitResult != null && this.hitResult.getType() == HitResult.Type.BLOCK) {
            Direction direction;
            BlockHitResult blockHitResult = (BlockHitResult)this.hitResult;
            BlockPos blockPos = blockHitResult.getBlockPos();
            if (!this.level.getBlockState(blockPos).isAir() && this.gameMode.continueDestroyBlock(blockPos, direction = blockHitResult.getDirection())) {
                this.level.addBreakingBlockEffect(blockPos, direction);
                this.player.swing(InteractionHand.MAIN_HAND);
            }
            return;
        }
        this.gameMode.stopDestroyBlock();
    }

    public boolean debugClientMetricsStart(Consumer<Component> consumer) {
        Consumer<Path> consumer2;
        if (this.metricsRecorder.isRecording()) {
            this.debugClientMetricsStop();
            return false;
        }
        Consumer<ProfileResults> consumer3 = profileResults -> {
            if (profileResults == EmptyProfileResults.EMPTY) {
                return;
            }
            int n = profileResults.getTickDuration();
            double d = (double)profileResults.getNanoDuration() / (double)TimeUtil.NANOSECONDS_PER_SECOND;
            this.execute(() -> consumer.accept(Component.translatable((String)"commands.debug.stopped", (Object[])new Object[]{String.format(Locale.ROOT, "%.2f", d), n, String.format(Locale.ROOT, "%.2f", (double)n / d)})));
        };
        Consumer<Path> consumer4 = path -> {
            MutableComponent mutableComponent = Component.literal((String)path.toString()).withStyle(ChatFormatting.UNDERLINE).withStyle(style -> style.withClickEvent((ClickEvent)new ClickEvent.OpenFile(path.getParent())));
            this.execute(() -> consumer.accept(Component.translatable((String)"debug.profiling.stop", (Object[])new Object[]{mutableComponent})));
        };
        SystemReport systemReport = Minecraft.fillSystemReport(new SystemReport(), this, this.languageManager, this.launchedVersion, this.options);
        Consumer<List> consumer5 = list -> {
            Path path = this.archiveProfilingReport(systemReport, (List<Path>)list);
            consumer4.accept(path);
        };
        if (this.singleplayerServer == null) {
            consumer2 = path -> consumer5.accept((List)ImmutableList.of((Object)path));
        } else {
            this.singleplayerServer.fillSystemReport(systemReport);
            CompletableFuture completableFuture = new CompletableFuture();
            CompletableFuture completableFuture2 = new CompletableFuture();
            CompletableFuture.allOf(completableFuture, completableFuture2).thenRunAsync(() -> consumer5.accept((List)ImmutableList.of((Object)((Path)completableFuture.join()), (Object)((Path)completableFuture2.join()))), (Executor)Util.ioPool());
            this.singleplayerServer.startRecordingMetrics(profileResults -> {}, completableFuture2::complete);
            consumer2 = completableFuture::complete;
        }
        this.metricsRecorder = ActiveMetricsRecorder.createStarted((MetricsSamplerProvider)new ClientMetricsSamplersProvider((LongSupplier)Util.timeSource(), this.levelRenderer, this.levelExtractor), (LongSupplier)Util.timeSource(), (Executor)Util.ioPool(), (MetricsPersister)new MetricsPersister("client"), profileResults -> {
            this.metricsRecorder = InactiveMetricsRecorder.INSTANCE;
            consumer3.accept((ProfileResults)profileResults);
        }, consumer2);
        return true;
    }

    private void debugClientMetricsStop() {
        this.metricsRecorder.end();
        if (this.singleplayerServer != null) {
            this.singleplayerServer.finishRecordingMetrics();
        }
    }

    public MusicManager getMusicManager() {
        return this.musicManager;
    }

    private boolean startAttack() {
        b b2 = new b(true);
        _M.F();
        YF yF = new YF();
        yF.R();
        if (yF.w()) {
            b2.d((Object)false);
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("startAttack", true);
        this.handler$zfp000$fabric-events-interaction-v0$injectDoAttackForCancelling(callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        if (this.missTime > 0) {
            return false;
        }
        if (this.hitResult == null) {
            LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
            if (this.gameMode.hasMissTime()) {
                this.missTime = 10;
            }
            return false;
        }
        if (this.player.isHandsBusy()) {
            return false;
        }
        if (this.gameMode.isSpectator()) {
            HitResult hitResult = this.hitResult;
            if (hitResult instanceof EntityHitResult) {
                EntityHitResult entityHitResult = (EntityHitResult)hitResult;
                this.gameMode.spectate(entityHitResult.getEntity());
            } else {
                this.gameMode.spectatorNoAction();
            }
            return true;
        }
        ItemStack itemStack = this.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!itemStack.isItemEnabled(this.level.enabledFeatures())) {
            return false;
        }
        if (this.player.cannotAttackWithItem(itemStack, 0)) {
            return false;
        }
        boolean bl = false;
        PiercingWeapon piercingWeapon = (PiercingWeapon)itemStack.get(DataComponents.PIERCING_WEAPON);
        if (piercingWeapon != null) {
            PiercingWeapon piercingWeapon2 = piercingWeapon;
            MultiPlayerGameMode multiPlayerGameMode = this.gameMode;
            Li.U(multiPlayerGameMode, piercingWeapon2);
            InteractionHand interactionHand = InteractionHand.MAIN_HAND;
            LocalPlayer localPlayer = this.player;
            Li.f(localPlayer, interactionHand);
            return true;
        }
        switch (2.$SwitchMap$net$minecraft$world$phys$HitResult$Type[this.hitResult.getType().ordinal()]) {
            case 1: {
                AttackRange attackRange = (AttackRange)itemStack.get(DataComponents.ATTACK_RANGE);
                if (attackRange != null && !attackRange.isInRange((LivingEntity)((Object)this.player), this.hitResult.getLocation())) break;
                this.gameMode.attack(this.player, ((EntityHitResult)this.hitResult).getEntity());
                break;
            }
            case 2: {
                BlockHitResult blockHitResult = (BlockHitResult)this.hitResult;
                BlockPos blockPos = blockHitResult.getBlockPos();
                if (!this.level.getBlockState(blockPos).isAir()) {
                    this.gameMode.startDestroyBlock(blockPos, blockHitResult.getDirection());
                    if (!this.level.getBlockState(blockPos).isAir()) break;
                    bl = true;
                    break;
                }
            }
            case 3: {
                if (this.gameMode.hasMissTime()) {
                    this.missTime = 10;
                }
                this.player.resetAttackStrengthTicker();
            }
        }
        InteractionHand interactionHand = InteractionHand.MAIN_HAND;
        LocalPlayer localPlayer = this.player;
        Li.f(localPlayer, interactionHand);
        return bl;
    }

    private void startUseItem() {
        b b2 = new b(true);
        Yy yy = new Yy();
        yy.R();
        if (yy.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        if (this.gameMode.isDestroying()) {
            return;
        }
        this.rightClickDelay = 4;
        if (this.player.isHandsBusy()) {
            return;
        }
        if (this.hitResult == null) {
            LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
        }
        for (InteractionHand interactionHand : InteractionHand.values()) {
            InteractionHand interactionHand2;
            LocalPlayer localPlayer;
            MultiPlayerGameMode multiPlayerGameMode;
            Entity entity;
            EntityHitResult entityHitResult;
            ItemStack itemStack = this.player.getItemInHand(interactionHand);
            if (!itemStack.isItemEnabled(this.level.enabledFeatures())) {
                return;
            }
            if (this.hitResult != null) {
                switch (2.$SwitchMap$net$minecraft$world$phys$HitResult$Type[this.hitResult.getType().ordinal()]) {
                    case 1: {
                        entityHitResult = (EntityHitResult)this.hitResult;
                        entity = entityHitResult.getEntity();
                        if (!this.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
                            return;
                        }
                        if (!this.player.isWithinEntityInteractionRange(entity, 0.0)) break;
                        CallbackInfo callbackInfo = new CallbackInfo("startUseItem", true);
                        this.handler$zfp000$fabric-events-interaction-v0$injectUseEntityCallback(callbackInfo, interactionHand, entityHitResult, entity);
                        if (callbackInfo.isCancelled()) {
                            return;
                        }
                        MultiPlayerGameMode multiPlayerGameMode2 = this.gameMode;
                        LocalPlayer localPlayer2 = this.player;
                        Entity entity2 = entity;
                        EntityHitResult entityHitResult2 = entityHitResult;
                        InteractionHand interactionHand3 = interactionHand;
                        InteractionResult interactionResult = Li.J(multiPlayerGameMode2, localPlayer2, entity2, entityHitResult2, interactionHand3);
                        if (!(interactionResult instanceof InteractionResult.Success)) break;
                        InteractionResult.Success success = (InteractionResult.Success)interactionResult;
                        if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
                            this.player.swing(interactionHand);
                        }
                        return;
                    }
                    case 2: {
                        entityHitResult = (BlockHitResult)this.hitResult;
                        int n = itemStack.getCount();
                        EntityHitResult entityHitResult3 = entityHitResult;
                        InteractionHand interactionHand4 = interactionHand;
                        LocalPlayer localPlayer3 = this.player;
                        MultiPlayerGameMode multiPlayerGameMode3 = this.gameMode;
                        InteractionResult interactionResult = Li.C(multiPlayerGameMode3, localPlayer3, interactionHand4, (BlockHitResult)entityHitResult3);
                        if (interactionResult instanceof InteractionResult.Success) {
                            InteractionResult.Success success = (InteractionResult.Success)interactionResult;
                            if (success.swingSource() == InteractionResult.SwingSource.CLIENT) {
                                this.player.swing(interactionHand);
                                if (!itemStack.isEmpty() && (itemStack.getCount() != n || this.player.hasInfiniteMaterials())) {
                                    this.gameRenderer.itemInHandRenderer.itemUsed(interactionHand);
                                }
                            }
                            return;
                        }
                        if (!(interactionResult instanceof InteractionResult.Fail)) break;
                        return;
                    }
                }
            }
            if (itemStack.isEmpty() || !((entityHitResult = Li.m(multiPlayerGameMode = this.gameMode, localPlayer = this.player, interactionHand2 = interactionHand)) instanceof InteractionResult.Success)) continue;
            entity = (InteractionResult.Success)entityHitResult;
            if (entity.swingSource() == InteractionResult.SwingSource.CLIENT) {
                this.player.swing(interactionHand);
            }
            this.gameRenderer.itemInHandRenderer.itemUsed(interactionHand);
            return;
        }
        b b3 = new b(true);
        Y1 y1 = new Y1();
        y1.R();
        if (y1.w()) {
            b3.c(true);
        }
        if (b3.a()) {
            return;
        }
    }

    public void setScreenAndShow(Screen screen) {
        try (Zone zone = Profiler.get().zone("forcedTick");){
            this.gui.setScreen(screen);
            this.renderFrame(false);
        }
    }

    public void clearClientLevel(Screen screen) {
        b b2 = new b(false);
        new Yr().R();
        ClientPacketListener clientPacketListener = this.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.clearLevel();
        }
        if (this.metricsRecorder.isRecording()) {
            this.debugClientMetricsCancel();
        }
        this.gameRenderer.resetData();
        this.gameMode = null;
        this.narrator.clear();
        this.gui.setClientLevelTeardownInProgress(true);
        try {
            this.setScreenAndShow(screen);
            this.gui.hud.onDisconnected();
            this.level = null;
            this.updateLevelInEngines(null);
            this.player = null;
        }
        finally {
            this.gui.setClientLevelTeardownInProgress(false);
        }
    }

    public void setCameraEntity(Entity entity) {
        this.gameRenderer.mainCamera().setEntity(entity);
        this.gameRenderer.checkEntityPostEffect(entity);
    }

    private UserApiService.UserProperties userProperties() {
        return this.userPropertiesFuture.join();
    }

    public WorldOpenFlows createWorldOpenFlows() {
        return new WorldOpenFlows(this, this.levelSource);
    }

    private Optional<Holder<Dialog>> getQuickActionsDialog() {
        Registry registry = this.player.connection.registryAccess().lookupOrThrow(Registries.DIALOG);
        return registry.get(DialogTags.QUICK_ACTIONS).flatMap(named -> {
            if (named.size() == 0) {
                return Optional.empty();
            }
            if (named.size() == 1) {
                return Optional.of(named.get(0));
            }
            return registry.get(Dialogs.QUICK_ACTIONS);
        });
    }

    private void pickBlockOrEntity() {
        if (this.hitResult == null || this.hitResult.getType() == HitResult.Type.MISS) {
            return;
        }
        boolean bl = this.hasControlDown();
        HitResult hitResult = this.hitResult;
        Objects.requireNonNull(hitResult);
        HitResult hitResult2 = hitResult;
        int n = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{BlockHitResult.class, EntityHitResult.class}, (HitResult)hitResult2, n)) {
            case 0: {
                BlockHitResult blockHitResult = (BlockHitResult)hitResult2;
                this.gameMode.handlePickItemFromBlock(blockHitResult.getBlockPos(), bl);
                break;
            }
            case 1: {
                EntityHitResult entityHitResult = (EntityHitResult)hitResult2;
                this.gameMode.handlePickItemFromEntity(entityHitResult.getEntity(), bl);
                break;
            }
        }
    }

    public void doWorldLoad(LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, Optional<GameRules> optional, boolean bl) {
        LevelLoadListener levelLoadListener;
        this.disconnectWithProgressScreen();
        Instant instant = Instant.now();
        LevelLoadTracker levelLoadTracker = new LevelLoadTracker(bl ? 500L : 0L);
        LevelLoadingScreen levelLoadingScreen = new LevelLoadingScreen(levelLoadTracker, LevelLoadingScreen.Reason.OTHER);
        this.gui.setScreen((Screen)levelLoadingScreen);
        int n = Math.max(5, 3) + ChunkLevel.RADIUS_AROUND_FULL_CHUNK + 1;
        try {
            levelStorageAccess.saveDataTag(worldStem.worldDataAndGenSettings().data());
            levelLoadListener = LevelLoadListener.compose((LevelLoadListener)levelLoadTracker, (LevelLoadListener)LoggingLevelLoadListener.forSingleplayer());
            this.singleplayerServer = (IntegratedServer)MinecraftServer.spin(thread -> new IntegratedServer(thread, this, levelStorageAccess, packRepository, worldStem, optional, this.services, levelLoadListener));
            levelLoadTracker.setServerChunkStatusView(this.singleplayerServer.createChunkLoadStatusView(n));
            this.isLocalServer = true;
            this.updateReportEnvironment(ReportEnvironment.local());
            this.quickPlayLog.setWorldData(QuickPlayLog.Type.SINGLEPLAYER, levelStorageAccess.getLevelId(), worldStem.worldDataAndGenSettings().data().getLevelName());
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Starting integrated server");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Starting integrated server");
            crashReportCategory.setDetail("Level ID", (Object)levelStorageAccess.getLevelId());
            crashReportCategory.setDetail("Level Name", () -> worldStem.worldDataAndGenSettings().data().getLevelName());
            throw new ReportedException(crashReport);
        }
        levelLoadListener = Profiler.get();
        levelLoadListener.push("waitForServer");
        long l = TimeUnit.SECONDS.toNanos(1L) / 60L;
        while (!this.singleplayerServer.isReady() || this.gui.overlay() != null) {
            long l2 = Util.getNanos() + l;
            this.handler$bdc000$fabric-screen-api-v1$beforeLoadingScreenTick(null);
            levelLoadingScreen.tick();
            if (this.gui.overlay() != null) {
                this.gui.overlay().tick();
            }
            this.handler$bdc000$fabric-screen-api-v1$afterLoadingScreenTick(null);
            this.renderFrame(false);
            this.runAllTasks();
            this.managedBlock(() -> Util.getNanos() > l2);
        }
        levelLoadListener.pop();
        Duration duration = Duration.between(instant, Instant.now());
        SocketAddress socketAddress = this.singleplayerServer.getConnection().startMemoryChannel();
        Connection connection = Connection.connectToLocalServer(socketAddress);
        connection.initiateServerboundPlayConnection(socketAddress.toString(), 0, (ClientLoginPacketListener)new ClientHandshakePacketListenerImpl(connection, this, null, null, bl, duration, component -> {}, levelLoadTracker, null));
        connection.send((Packet<?>)new ServerboundHelloPacket(this.getUser().getName(), this.getUser().getProfileId()));
        this.pendingConnection = connection;
        this.getPlayerSocialManager().getPresenceHandler().tryUpdatePresence();
    }

    public MetricsRecorder getMetricsRecorder() {
        return this.metricsRecorder;
    }

    public ClientTelemetryManager getTelemetryManager() {
        return this.telemetryManager;
    }

    public void disconnectFromWorld(Component component) {
        boolean bl = this.isLocalServer();
        ServerData serverData = this.getCurrentServer();
        if (this.level != null) {
            this.level.disconnect(component);
        }
        if (bl) {
            this.disconnectWithSavingScreen();
        } else {
            this.disconnectWithProgressScreen();
        }
        TitleScreen titleScreen = new TitleScreen();
        if (bl) {
            this.gui.setScreen((Screen)titleScreen);
        } else if (serverData != null && serverData.isRealm()) {
            this.gui.setScreen((Screen)new RealmsMainScreen((Screen)titleScreen));
        } else {
            this.gui.setScreen((Screen)new JoinMultiplayerScreen((Screen)titleScreen));
        }
    }

    public void updateReportEnvironment(ReportEnvironment reportEnvironment) {
        if (!this.reportingContext.matches(reportEnvironment)) {
            this.reportingContext = ReportingContext.create((ReportEnvironment)reportEnvironment, (UserApiService)this.userApiService);
        }
    }

    public double getGpuUtilization() {
        return this.gpuUtilization;
    }

    public ProfileKeyPairManager getProfileKeyPairManager() {
        return this.profileKeyPairManager;
    }

    public PlayerSocialManager getPlayerSocialManager() {
        return this.playerSocialManager;
    }

    private void updateLevelInEngines(ClientLevel clientLevel, boolean bl) {
        b b2 = new b(false);
        NW.y();
        new Ya().R();
        if (bl) {
            this.soundManager.stop();
        }
        this.setCameraEntity(null);
        this.pendingConnection = null;
        this.levelExtractor.setLevel(clientLevel);
        this.particleEngine.setLevel(clientLevel);
        this.gameRenderer.setLevel(clientLevel);
        this.updateTitle();
        this.handler$zil000$fabric-lifecycle-events-v1$afterClientLevelChange(clientLevel, bl, null);
    }

    private void updateLevelInEngines(ClientLevel clientLevel) {
        this.updateLevelInEngines(clientLevel, true);
    }

    public boolean allowsTelemetry() {
        if (SharedConstants.IS_RUNNING_IN_IDE && !SharedConstants.DEBUG_FORCE_TELEMETRY) {
            return false;
        }
        return this.userProperties().flag(UserApiService.UserFlag.TELEMETRY_ENABLED);
    }

    public ChatAbilities computeChatAbilities() {
        ChatAbilities.Builder builder = new ChatAbilities.Builder();
        ChatVisiblity chatVisiblity = (ChatVisiblity)this.options.chatVisibility().get();
        if (chatVisiblity == ChatVisiblity.HIDDEN) {
            builder.addRestriction(ChatRestriction.CHAT_AND_COMMANDS_DISABLED_BY_OPTIONS);
        } else if (chatVisiblity == ChatVisiblity.SYSTEM) {
            builder.addRestriction(ChatRestriction.CHAT_DISABLED_BY_OPTIONS);
        }
        if (this.isMultiplayerServer()) {
            if (!this.allowsChat) {
                builder.addRestriction(ChatRestriction.DISABLED_BY_LAUNCHER);
            }
            if (SharedConstants.DEBUG_CHAT_DISABLED || !this.userProperties().flag(UserApiService.UserFlag.CHAT_ALLOWED)) {
                builder.addRestriction(ChatRestriction.DISABLED_BY_PROFILE);
            }
        }
        return builder.build();
    }

    public boolean friendsEnabled() {
        return this.userProperties().flag(UserApiService.UserFlag.FRIENDS_ENABLED);
    }

    public final boolean canSwitchGameMode() {
        return this.player != null && this.gameMode != null;
    }

    public boolean handleGlobalKeyPress(InputConstants.Key key, boolean bl) {
        if (this.options.keyDebugModifier.isDown()) {
            return false;
        }
        if (this.options.keyFullscreen.matches(key)) {
            this.toggleFullscreen();
            return true;
        }
        if (this.options.keyScreenshot.matches(key)) {
            Screenshot.grab((Minecraft)this, (boolean)bl);
            return true;
        }
        if (this.options.keyFriends.matches(key)) {
            return this.toggleFriendsScreen();
        }
        return false;
    }

    private boolean isLocalOrUnknownPlayer(UUID uUID) {
        if (uUID.equals(Util.NIL_UUID)) {
            return true;
        }
        return this.player != null && uUID.equals(this.player.getUUID());
    }

    private void toggleFullscreen() {
        Window window = this.getWindow();
        window.toggleFullScreen();
        boolean bl = window.isFullscreen();
        this.options.fullscreen().set(bl);
        this.options.save();
        Screen screen = this.gui.screen();
        if (screen instanceof VideoSettingsScreen) {
            VideoSettingsScreen videoSettingsScreen = (VideoSettingsScreen)screen;
            videoSettingsScreen.updateFullscreenButton(bl);
        }
    }

    public boolean isNameBanned() {
        ProfileResult profileResult = this.profileFuture.getNow(null);
        return profileResult != null && profileResult.actions().contains(ProfileActionType.FORCED_NAME_CHANGE);
    }

    public boolean allowsRealms() {
        return this.userProperties().flag(UserApiService.UserFlag.REALMS_ALLOWED) && this.multiplayerBan() == null;
    }

    public BanDetails multiplayerBan() {
        return (BanDetails)this.userProperties().bannedScopes().get("MULTIPLAYER");
    }

    public boolean allowFriendRequests() {
        return this.userProperties().flag(UserApiService.UserFlag.ACCEPT_FRIEND_INVITES);
    }

    private boolean toggleFriendsScreen() {
        if (this.isDemo()) {
            return false;
        }
        Screen screen = this.gui.screen();
        if (screen instanceof FriendsOverlayScreen) {
            FriendsOverlayScreen friendsOverlayScreen = (FriendsOverlayScreen)screen;
            ComponentPath componentPath = screen.getCurrentFocusPath();
            if (componentPath == null || !(componentPath.leafComponent() instanceof EditBox)) {
                friendsOverlayScreen.onClose();
                return true;
            }
        }
        if (screen == null || screen instanceof TitleScreen || screen instanceof PauseScreen) {
            OnlineOptionsScreen.confirmFriendsListEnabled((Minecraft)this, () -> this.gui.setScreen((Screen)new FriendsOverlayScreen(screen)), (Screen)screen);
            return true;
        }
        return false;
    }

    public boolean isFriendOnlyRestricted(UUID uUID) {
        if (!this.allowChatOnlyWithFriend()) {
            return false;
        }
        ClientPacketListener clientPacketListener = this.getConnection();
        if (clientPacketListener != null && clientPacketListener.getLocalGameProfile().id().equals(uUID)) {
            return false;
        }
        return !this.getPlayerSocialManager().isFriendListEnabled() || !this.getPlayerSocialManager().isFriend(uUID);
    }

    public boolean telemetryOptInExtra() {
        return this.extraTelemetryAvailable() && (Boolean)this.options.telemetryOptInExtra().get() != false;
    }

    public boolean extraTelemetryAvailable() {
        return this.allowsTelemetry() && this.userProperties().flag(UserApiService.UserFlag.OPTIONAL_TELEMETRY_AVAILABLE);
    }

    public boolean allowChatOnlyWithFriend() {
        return SharedConstants.DEBUG_CHAT_FRIENDS_ONLY || this.userProperties().flag(UserApiService.UserFlag.CHAT_FRIENDS_ONLY);
    }

    private static String formatSeconds(double d) {
        return String.format(Locale.ROOT, "%.3fs", d);
    }

    public ProfileResult getProfileResult() {
        return this.profileFuture.join();
    }

    public PackRepository getResourcePackRepository() {
        return this.resourcePackRepository;
    }

    public VanillaPackResources getVanillaPackResources() {
        return this.vanillaPackResources;
    }

    public TextureManager getTextureManager() {
        return this.textureManager;
    }

    public ShaderManager getShaderManager() {
        return this.shaderManager;
    }

    public GpuWarnlistManager getGpuWarnlistManager() {
        return this.gpuWarnlistManager;
    }

    public CompletableFuture<Void> delayTextureReload() {
        return this.submit(this::reloadResourcePacks).thenCompose(completableFuture -> completableFuture);
    }

    public Window getWindow() {
        return this.window;
    }

    
    private void handler$znj001$fabric-registry-sync-v0$afterModInit(CallbackInfo callbackInfo) {
        LOGGER.debug("Freezing registries");
        BuiltInRegistries.bootStrap();
        BlockInitTracker.postFreeze();
        CreativeModeTabs.validate();
    }

    
    private void handler$zeb000$fabric-data-generation-api-v1$main(CallbackInfo callbackInfo) {
        if (FabricDataGenHelper.ENABLED) {
            FabricDataGenHelper.run();
            System.exit(0);
        }
    }

    
    private void handler$zil000$fabric-lifecycle-events-v1$onStart(CallbackInfo callbackInfo) {
        ((ClientLifecycleEvents.ClientStarted)ClientLifecycleEvents.CLIENT_STARTED.invoker()).onClientStarted(this);
    }

    
    private void wrapOperation$beg000$sodium$registerSodiumIcon(TextureManager textureManager, Operation operation) {
        SodiumConfigBuilder.registerIcon((TextureManager)textureManager);
        operation.call(new Object[]{textureManager});
    }

    
    private void handler$zil000$fabric-lifecycle-events-v1$onStartTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.StartTick)ClientTickEvents.START_CLIENT_TICK.invoker()).onStartTick(this);
    }

    
    private void handler$bgd000$sodium$updatePercentileCache(boolean bl, CallbackInfo callbackInfo) {
        FrameTimeStatistics.INSTANCE.invalidate();
    }

    
    private void handler$bdc000$fabric-screen-api-v1$afterLoadingScreenTick(CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterTick)ScreenEvents.afterTick((Screen)this.guiExtensions.getTickingScreen()).invoker()).afterTick(this.guiExtensions.getTickingScreen());
        this.guiExtensions.setTickingScreen(null);
    }

    
    private void handler$zil000$fabric-lifecycle-events-v1$onEndTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.EndTick)ClientTickEvents.END_CLIENT_TICK.invoker()).onEndTick(this);
    }

    
    private void handler$zil000$fabric-lifecycle-events-v1$onStopping(CallbackInfo callbackInfo) {
        ((ClientLifecycleEvents.ClientStopping)ClientLifecycleEvents.CLIENT_STOPPING.invoker()).onClientStopping(this);
    }

    
    public void handler$znj000$fabric-registry-sync-v0$disconnectAfter(Screen screen, boolean bl, boolean bl2, CallbackInfo callbackInfo) {
        try {
            Minecraft.unmap();
        }
        catch (RemapException remapException) {
            LOGGER.warn("Failed to unmap Fabric registries!", (Throwable)remapException);
        }
    }

    public Runnable wrapRunnable(Runnable runnable) {
        return runnable;
    }

    
    private void handler$beg000$sodium$setFullscreen(GameConfig gameConfig, CallbackInfo callbackInfo) {
        if (!SodiumClientMod.options().notifications.hasEditedFullscreenOption) {
            SodiumClientMod.options().notifications.hasEditedFullscreenOption = true;
            try {
                SodiumOptions.writeToDisk((SodiumOptions)SodiumClientMod.options());
            }
            catch (IOException iOException) {
                SodiumClientMod.logger().error("Failed to update config file", (Throwable)iOException);
                return;
            }
            boolean bl = PlatformHelper.isUsingIME();
            Minecraft.getInstance().options.exclusiveFullscreen().set(!bl);
            if (bl) {
                SodiumClientMod.logger().info("Setting exclusive fullscreen to false by default, as the user is using Japanese/Chinese/Korean and likely needs IME support.");
            } else if (OsUtils.getOs() != OsUtils.OperatingSystem.WIN) {
                SodiumClientMod.logger().info("Setting exclusive fullscreen to true by default, as the user is not on Windows and the language cannot be guessed.");
            } else {
                SodiumClientMod.logger().info("Setting exclusive fullscreen to true by default, as the user is using a language that likely does not need an IME.");
            }
        }
    }

    
    private void handler$beg000$sodium$postResourceReload(CallbackInfoReturnable callbackInfoReturnable) {
        ResourcePackScanner.checkIfCoreShaderLoaded((ResourceManager)this.resourceManager);
    }

    
    private void handler$beg000$sodium$postInit(GameLoadCookie gameLoadCookie, CallbackInfo callbackInfo) {
        ResourcePackScanner.checkIfCoreShaderLoaded((ResourceManager)this.resourceManager);
        ConfigManager.registerConfigsLate();
    }

    
    private void handler$bdc001$fabric-screen-api-v1$onInit(CallbackInfo callbackInfo) {
        this.guiExtensions = this.gui;
    }

    private void addResourcePackLoadFailToast(Component component) {
        ToastManager toastManager = this.gui.toastManager();
        SystemToast.addOrUpdate((ToastManager)toastManager, (SystemToast.SystemToastId)SystemToast.SystemToastId.PACK_LOAD_FAILURE, (Component)Component.translatable((String)"resourcePack.load_fail"), (Component)component);
    }

    public static int saveReportAndShutdownSoundManager(Minecraft minecraft, File file, CrashReport crashReport, int n) {
        int n2 = Minecraft.saveReport(file, crashReport, n);
        if (minecraft != null) {
            minecraft.soundManager.emergencyShutdown();
        }
        return n2;
    }

    public void invalidateSurfaceConfiguration() {
        this.windowSurfaceNeedsReconfiguring = true;
    }

    public void triggerResourcePackRecovery(Exception exception) {
        if (!this.resourcePackRepository.isAbleToClearAnyPack()) {
            if (this.resourcePackRepository.getSelectedIds().size() <= 1) {
                LOGGER.error(LogUtils.FATAL_MARKER, exception.getMessage(), (Throwable)exception);
                this.emergencySaveAndCrash(new CrashReport(exception.getMessage(), (Throwable)exception));
            } else {
                this.schedule(this::abortResourcePackRecovery);
            }
            return;
        }
        this.clearResourcePacksOnError(exception, Component.translatable((String)"resourcePack.runtime_failure"), null);
    }

    public void disconnectWithProgressScreen() {
        this.disconnectWithProgressScreen(true);
    }

    public void disconnectWithProgressScreen(boolean bl) {
        this.disconnect((Screen)new ProgressScreen(true), false, bl);
    }

    public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
        return this.blockEntityRenderDispatcher;
    }

    public void clearDownloadedResourcePacks() {
        this.downloadedPackSource.cleanupAfterDisconnect();
        this.runAllTasks();
    }

    public Entity getCameraEntity() {
        return this.gameRenderer.mainCamera().entity();
    }

    public boolean hasShiftDown() {
        Window window = this.getWindow();
        return InputConstants.isKeyDown((Window)window, (int)340) || InputConstants.isKeyDown((Window)window, (int)344);
    }

    public boolean isLocalServer() {
        return this.isLocalServer;
    }

    public PlayerSkinRenderCache playerSkinRenderCache() {
        return this.playerSkinRenderCache;
    }

    public ResourceManager getResourceManager() {
        return this.resourceManager;
    }

    public boolean isLocalPlayer(UUID uUID) {
        return uUID.equals(this.getUser().getProfileId());
    }

    public GameProfile getGameProfile() {
        ProfileResult profileResult = this.profileFuture.join();
        if (profileResult != null) {
            return profileResult.profile();
        }
        return new GameProfile(this.user.getProfileId(), this.user.getName());
    }

    private void runTick(boolean bl) {
        CrashReport crashReport;
        this.window.setErrorSection("Pre render");
        if (this.window.shouldClose()) {
            this.stop();
        }
        if (this.pendingReload != null && !(this.gui.overlay() instanceof LoadingOverlay)) {
            CompletableFuture<Void> completableFuture = this.pendingReload;
            this.pendingReload = null;
            this.reloadResourcePacks().thenRun(() -> completableFuture.complete(null));
        }
        this.playerSocialManager.getPresenceHandler().tick();
        int n = bl ? this.deltaTracker.advanceGameTime(Util.getMillis()) : 0;
        ProfilerFiller profilerFiller = Profiler.get();
        if (bl) {
            try (Gizmos.TemporaryCollection temporaryCollection = this.collectPerTickGizmos();){
                profilerFiller.push("scheduledPacketProcessing");
                this.packetProcessor.processQueuedPackets();
                profilerFiller.popPush("scheduledExecutables");
                b b2 = new b(false);
                new Yn().R();
                this.runAllTasks();
                profilerFiller.pop();
            }
            profilerFiller.push("tick");
            if (n > 0 && this.isLevelRunningNormally()) {
                profilerFiller.push("textures");
                this.textureManager.tick();
                profilerFiller.pop();
            }
            for (int i = 0; i < Math.min(10, n); ++i) {
                profilerFiller.incrementCounter("clientTick");
                crashReport = this.collectPerTickGizmos();
                try {
                    this.tick();
                    continue;
                }
                finally {
                    if (crashReport != null) {
                        crashReport.close();
                    }
                }
            }
            if (n > 0 && (this.level == null || this.level.tickRateManager().runsNormally())) {
                this.drainedLatestTickGizmos = this.perTickGizmos.drainGizmos();
            }
            profilerFiller.pop();
        }
        this.window.setErrorSection("Render");
        try (Gizmos.TemporaryCollection temporaryCollection = this.levelExtractor.collectPerFrameMainThreadGizmos();){
            profilerFiller.push("sound");
            this.soundManager.updateSource(this.gameRenderer.mainCamera());
            profilerFiller.popPush("mouse");
            this.mouseHandler.handleAccumulatedMovement();
        }
        try {
            profilerFiller.popPush("frame");
            this.renderFrame(bl);
        }
        catch (Exception exception) {
            crashReport = CrashReport.forThrowable((Throwable)exception, (String)"Render Frame");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Render Frame Details");
            NativeModuleLister.addCrashSection((CrashReportCategory)crashReportCategory);
            throw new ReportedException(crashReport);
        }
        finally {
            profilerFiller.pop();
        }
        this.window.setErrorSection("Post render");
        boolean bl2 = this.pause;
        boolean bl3 = this.pause = this.hasSingleplayerServer() && this.gui.isPausing() && !this.singleplayerServer.isPublished();
        if (!bl2 && this.pause) {
            this.soundManager.pauseAllExcept(new SoundSource[]{SoundSource.MUSIC, SoundSource.UI});
        }
        this.deltaTracker.updatePauseState(this.pause);
        this.deltaTracker.updateFrozenState(!this.isLevelRunningNormally());
    }

    public void resizeGui() {
        int n = this.window.calculateScale((Integer)this.options.guiScale().get(), this.isEnforceUnicode());
        this.window.setGuiScale(n);
        if (this.gui.screen() != null) {
            this.gui.screen().resize(this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
        }
        this.mouseHandler.setIgnoreFirstMove();
    }

    public boolean hasAltDown() {
        Window window = this.getWindow();
        return InputConstants.isKeyDown((Window)window, (int)342) || InputConstants.isKeyDown((Window)window, (int)346);
    }

    public void delayCrash(CrashReport crashReport) {
        super.delayCrash(this.fillReport(crashReport));
    }

    public static void saveReport(File file, CrashReport crashReport) {
        Minecraft.saveReport(file, crashReport, -1);
    }

    public static int saveReport(File file, CrashReport crashReport, int n) {
        Path path = file.toPath().resolve("crash-reports");
        Path path2 = path.resolve("crash-" + Util.getFilenameFormattedDateTime() + "-client.txt");
        try {
            Bootstrap.realStdoutPrintln((String)crashReport.getFriendlyReport(ReportType.CRASH));
        }
        catch (Throwable throwable) {
            LOGGER.error("Failed to print exception", throwable);
        }
        LOGGER.debug("Disabling console - remaining logs will be available only in log file");
        try {
            if (crashReport.getSaveFile() != null) {
                Bootstrap.realStdoutPrintln((String)("#@!@# Game crashed! Crash report saved to: #@!@# " + String.valueOf(crashReport.getSaveFile().toAbsolutePath())));
                int n2 = n;
                return n2;
            }
            if (crashReport.saveToFile(path2, ReportType.CRASH)) {
                Bootstrap.realStdoutPrintln((String)("#@!@# Game crashed! Crash report saved to: #@!@# " + String.valueOf(path2.toAbsolutePath())));
                int n3 = n;
                return n3;
            }
            Bootstrap.realStdoutPrintln((String)"#@?@# Game crashed! Crash report could not be saved. #@?@#");
            int n4 = -2;
            return n4;
        }
        finally {
            Bootstrap.shutdownStdout();
        }
    }

    private void selfTest() {
        boolean bl = false;
        BlockStateModelSet blockStateModelSet = this.getModelManager().getBlockStateModelSet();
        BlockStateModel blockStateModel = blockStateModelSet.missingModel();
        for (Object object : BuiltInRegistries.BLOCK) {
            for (BlockState blockState : ((Block)object).getStateDefinition().getPossibleStates()) {
                BlockStateModel blockStateModel2;
                if (blockState.getRenderShape() != RenderShape.MODEL || (blockStateModel2 = blockStateModelSet.get(blockState)) != blockStateModel) continue;
                LOGGER.debug("Missing model for: {}", (Object)blockState);
                bl = true;
            }
        }
        Iterator iterator = blockStateModel.particleMaterial().sprite();
        for (Object object : BuiltInRegistries.BLOCK) {
            for (BlockStateModel blockStateModel2 : ((Block)object).getStateDefinition().getPossibleStates()) {
                TextureAtlasSprite textureAtlasSprite = blockStateModelSet.getParticleMaterial((BlockState)blockStateModel2).sprite();
                if (blockStateModel2.isAir() || textureAtlasSprite != iterator) continue;
                LOGGER.debug("Missing particle icon for: {}", (Object)blockStateModel2);
            }
        }
        bl |= TelemetryEventType.selfTest();
        bl |= MenuScreens.selfTest();
        if (bl |= EntityRenderers.validateRegistrations()) {
            throw new IllegalStateException("Your game data is foobar, fix the errors above!");
        }
    }

    public void pauseGame(boolean bl) {
        boolean bl2 = this.hasSingleplayerServer() && !this.singleplayerServer.isPublished();
        this.gui.setPauseScreen(bl, bl2);
    }

    private void fillUptime(CrashReportCategory crashReportCategory) {
        crashReportCategory.setDetail("JVM uptime", () -> Minecraft.formatSeconds((double)ManagementFactory.getRuntimeMXBean().getUptime() / 1000.0));
        crashReportCategory.setDetail("Wall uptime", () -> Minecraft.formatSeconds((double)(System.currentTimeMillis() - this.clientStartTimeMs) / 1000.0));
        crashReportCategory.setDetail("High-res time", () -> Minecraft.formatSeconds((double)Util.getMillis() / 1000.0));
        crashReportCategory.setDetail("Client ticks", () -> String.format(Locale.ROOT, "%d ticks / %.3fs", this.clientTickCount, (double)this.clientTickCount / 20.0));
    }

    public boolean isPaused() {
        return this.pause;
    }

    protected boolean shouldRun(Runnable runnable) {
        return true;
    }

    public int getFps() {
        return fps;
    }

    public Connection getPendingConnection() {
        return this.pendingConnection;
    }

    
    private void handler$bdc000$fabric-screen-api-v1$onScreenRemoveBecauseStopping(CallbackInfo callbackInfo) {
        ((ScreenEvents.Remove)ScreenEvents.remove((Screen)this.gui.screen()).invoker()).onRemove(this.gui.screen());
    }

    
    private void handler$zfp000$fabric-events-interaction-v0$injectUseEntityCallback(CallbackInfo callbackInfo, InteractionHand interactionHand, EntityHitResult entityHitResult, Entity entity) {
        InteractionResult interactionResult = ((UseEntityCallback)UseEntityCallback.EVENT.invoker()).interact((Player)this.player, this.player.level(), interactionHand, entity, entityHitResult);
        if (interactionResult != InteractionResult.PASS) {
            InteractionResult.Success success;
            if (interactionResult.consumesAction()) {
                success = entityHitResult.getLocation().subtract(entity.getX(), entity.getY(), entity.getZ());
                this.getConnection().send((Packet<?>)new ServerboundInteractPacket(entity.getId(), interactionHand, (Vec3)success, this.player.isShiftKeyDown()));
            }
            if (interactionResult instanceof InteractionResult.Success && (success = (InteractionResult.Success)interactionResult).swingSource() == InteractionResult.SwingSource.CLIENT) {
                this.player.swing(interactionHand);
            }
            callbackInfo.cancel();
        }
    }

    
    private void handler$zfp000$fabric-events-interaction-v0$injectDoAttackForCancelling(CallbackInfoReturnable callbackInfoReturnable) {
        if (this.attackCancelled) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    
    private void handler$bdc000$fabric-screen-api-v1$beforeLoadingScreenTick(CallbackInfo callbackInfo) {
        Screen screen = this.gui.screen();
        this.guiExtensions.setTickingScreen(screen);
        ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick((Screen)this.guiExtensions.getTickingScreen()).invoker()).beforeTick(this.guiExtensions.getTickingScreen());
    }

    
    private void handler$zil000$fabric-lifecycle-events-v1$afterClientLevelChange(ClientLevel clientLevel, boolean bl, CallbackInfo callbackInfo) {
        if (clientLevel != null) {
            Minecraft minecraft = this;
            ((ClientLevelEvents.AfterClientLevelChange)ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.invoker()).afterLevelChange(minecraft, clientLevel);
        }
    }
}
