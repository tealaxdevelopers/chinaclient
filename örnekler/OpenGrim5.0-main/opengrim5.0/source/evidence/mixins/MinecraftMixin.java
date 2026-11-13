 

















package grim.mixins;

import a.C;
import a.C0l;
import a.D6;
import a.Jf;
import a.L1;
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
import a.aD;
import a.k3;
import a.mR;
import a.mf;
import a.oR;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.FriendsService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.TracyFrameCapture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.MessageBox;
import com.mojang.blaze3d.platform.MonitorManager;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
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
import com.mojang.jtracy.DiscontinuousFrame;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import grim.mixin.Mixin;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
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
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;
import net.fabricmc.fabric.impl.registry.sync.RemapException;
import net.fabricmc.fabric.impl.registry.sync.trackers.vanilla.BlockInitTracker;
import net.fabricmc.fabric.mixin.event.interaction.client.KeyMappingAccessor;
import net.fabricmc.loader.impl.game.minecraft.Hooks;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.OutOfMemoryScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.LocalPlayerResolver;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.DryFoliageColorReloadListener;
import net.minecraft.client.resources.FoliageColorReloadListener;
import net.minecraft.client.resources.GrassColorReloadListener;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.KeybindResolver;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.server.level.progress.LoggingLevelLoadListener;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.TimeSource;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.ContinuousProfiler;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.SingleTickProfiler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.Minecraft")
public abstract class MinecraftMixin {
    
    
    
    private void onInjectHandleInputEventsForPreAttackCallback(CallbackInfo callbackInfo) {
        int n = ((KeyMappingAccessor)this.options.keyAttack).fabric_getTimesPressed();
        this.attackCancelled = this.options.keyAttack.isDown() || n != 0 ? ((ClientPreAttackCallback)ClientPreAttackCallback.EVENT.invoker()).onClientPlayerPreAttack(this, this.player, n) : false;
    }

    
    
    private void onInjectHandleBlockBreakingForCancelling(boolean bl, CallbackInfo callbackInfo) {
        if (this.attackCancelled) {
            if (this.gameMode != null) {
                this.gameMode.stopDestroyBlock();
            }
            callbackInfo.cancel();
        }
    }

    
    
    private void onAfterModInit(CallbackInfo callbackInfo) {
        LOGGER.debug("Freezing registries");
        BuiltInRegistries.bootStrap();
        BlockInitTracker.postFreeze();
        CreativeModeTabs.validate();
    }

    
    
    private void onMain(CallbackInfo callbackInfo) {
        if (FabricDataGenHelper.ENABLED) {
            FabricDataGenHelper.run();
            System.exit(0);
        }
    }

    
    
    private void onStart(CallbackInfo callbackInfo) {
        ((ClientLifecycleEvents.ClientStarted)ClientLifecycleEvents.CLIENT_STARTED.invoker()).onClientStarted(this);
    }

    
    
    private void wrapRegisterSodiumIcon(TextureManager textureManager, Operation operation) {
        SodiumConfigBuilder.registerIcon((TextureManager)textureManager);
        operation.call(new Object[]{textureManager});
    }

    
    
    private void onStartTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.StartTick)ClientTickEvents.START_CLIENT_TICK.invoker()).onStartTick(this);
    }

    
    
    private void onUpdatePercentileCache(boolean bl, CallbackInfo callbackInfo) {
        FrameTimeStatistics.INSTANCE.invalidate();
    }

    
    
    private void onAfterLoadingScreenTick(CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterTick)ScreenEvents.afterTick((Screen)this.guiExtensions.getTickingScreen()).invoker()).afterTick(this.guiExtensions.getTickingScreen());
        this.guiExtensions.setTickingScreen(null);
    }

    
    
    private void onEndTick(CallbackInfo callbackInfo) {
        ((ClientTickEvents.EndTick)ClientTickEvents.END_CLIENT_TICK.invoker()).onEndTick(this);
    }

    
    
    private void onStopping(CallbackInfo callbackInfo) {
        ((ClientLifecycleEvents.ClientStopping)ClientLifecycleEvents.CLIENT_STOPPING.invoker()).onClientStopping(this);
    }

    
    
    public void onDisconnectAfter(Screen screen, boolean bl, boolean bl2, CallbackInfo callbackInfo) {
        try {
            Minecraft.unmap();
        }
        catch (RemapException remapException) {
            LOGGER.warn("Failed to unmap Fabric registries!", (Throwable)remapException);
        }
    }

    
    
    private void onSetFullscreen(GameConfig gameConfig, CallbackInfo callbackInfo) {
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

    
    
    private void onPostResourceReload(CallbackInfoReturnable callbackInfoReturnable) {
        ResourcePackScanner.checkIfCoreShaderLoaded((ResourceManager)this.resourceManager);
    }

    
    
    private void onPostInit(GameLoadCookie gameLoadCookie, CallbackInfo callbackInfo) {
        ResourcePackScanner.checkIfCoreShaderLoaded((ResourceManager)this.resourceManager);
        ConfigManager.registerConfigsLate();
    }

    
    
    private void onInit(CallbackInfo callbackInfo) {
        this.guiExtensions = this.gui;
    }

    
    
    private void onScreenRemoveBecauseStopping(CallbackInfo callbackInfo) {
        ((ScreenEvents.Remove)ScreenEvents.remove((Screen)this.gui.screen()).invoker()).onRemove(this.gui.screen());
    }

    
    
    private void onInjectUseEntityCallback(CallbackInfo callbackInfo, InteractionHand interactionHand, EntityHitResult entityHitResult, Entity entity) {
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

    
    
    private void onInjectDoAttackForCancelling(CallbackInfoReturnable callbackInfoReturnable) {
        if (this.attackCancelled) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    
    
    private void onBeforeLoadingScreenTick(CallbackInfo callbackInfo) {
        Screen screen = this.gui.screen();
        this.guiExtensions.setTickingScreen(screen);
        ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick((Screen)this.guiExtensions.getTickingScreen()).invoker()).beforeTick(this.guiExtensions.getTickingScreen());
    }

    
    
    private void onAfterClientLevelChange(ClientLevel clientLevel, boolean bl, CallbackInfo callbackInfo) {
        if (clientLevel != null) {
            Minecraft minecraft = this;
            ((ClientLevelEvents.AfterClientLevelChange)ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.invoker()).afterLevelChange(minecraft, clientLevel);
        }
    }

    
    
    private void recovered$init(GameConfig gameConfig) {
        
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
        this.onAfterModInit(null);
        this.gameThread = Thread.currentThread();
        this.options = new Options(this, this.gameDirectory);
        this.onSetFullscreen(gameConfig, null);
        this.debugEntries = new DebugScreenEntryList(this.gameDirectory, this.fixerUpper);
        boolean bl = this.options.startedCleanly;
        this.options.startedCleanly = false;
        this.options.save();
        this.running = true;
        this.tutorial = new Tutorial(this, this.options);
        this.hotbarManager = new HotbarManager(path, this.fixerUpper);
        this.onMain(null);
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
        for (GpuBackend gpuBackend2 : HookBridge.F(preferredGraphicsApi4)) {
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
        this.window.setWindowCloseCallback((Runnable)null  );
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
        CancellableEvent event = new CancellableEvent(false);
        mR.l();
        this.telemetryManager = new ClientTelemetryManager(this, this.userApiService, this.user);
        this.profileKeyPairManager = this.offlineDeveloperMode ? ProfileKeyPairManager.EMPTY_KEY_MANAGER : ProfileKeyPairManager.create((UserApiService)this.userApiService, (User)this.user, (Path)path);
        this.narrator = new GameNarrator(this);
        this.narrator.checkStatus(this.options.narrator().get() != NarratorStatus.OFF);
        this.reportingContext = ReportingContext.create((ReportEnvironment)ReportEnvironment.local(), (UserApiService)this.userApiService);
        TitleScreen.registerTextures((TextureManager)this.textureManager);
        TextureManager textureManager = this.textureManager;
        this.wrapRegisterSodiumIcon(textureManager, objectArray -> {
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
        this.onInit(null);
    }

    
    public void run() {
        this.gameThread = Thread.currentThread();
        this.onStart(null);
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
            CancellableEvent event = new CancellableEvent(false);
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
        CancellableEvent event = new CancellableEvent(true);
        Jf jf = new Jf(f);
        jf.R();
        if (jf.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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

    
    public void tick() {
        CancellableEvent event = new CancellableEvent(false);
        aD.V();
        D6.d();
        new Y5().R();
        this.onStartTick(null);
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
        CancellableEvent event2 = new CancellableEvent(false);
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
        this.onEndTick(null);
        CancellableEvent event3 = new CancellableEvent(false);
        new Yw().R();
        if (event3.isCancelled()) {
            return;
        }
    }

    
    public void exitWorldAndClose() {
        try {
            LOGGER.info("Stopping!");
            this.onStopping(null);
            if (this.level != null) {
                this.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
            }
            this.disconnectWithProgressScreen();
            if (this.gui.screen() != null) {
                this.gui.screen().removed();
                this.onScreenRemoveBecauseStopping(null);
            }
        }
        finally {
            this.close();
        }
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
        this.onDisconnectAfter(screen, bl, bl2, null);
    }

    
    public boolean shouldEntityAppearGlowing(Entity entity) {
        CancellableEvent event = new CancellableEvent(true);
        if (NW.K()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return entity.isCurrentlyGlowing() || this.player != null && this.player.isSpectator() && this.options.keySpectatorOutlines.isDown() && entity.is(EntityTypes.PLAYER);
    }

    
    private void onGameLoadFinished(GameLoadCookie gameLoadCookie) {
        this.onPostInit(gameLoadCookie, null);
        Runnable runnable = this.gui.buildInitialScreens(gameLoadCookie);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_LOADING_OVERLAY_MS);
        GameLoadTimesEvent.INSTANCE.endStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS);
        GameLoadTimesEvent.INSTANCE.send(this.telemetryManager.getOutsideSessionSender());
        runnable.run();
        this.options.startedCleanly = true;
        this.options.save();
    }

    
    public CompletableFuture<Void> reloadResourcePacks() {
        CompletableFuture<Void> completableFuture = this.reloadResourcePacks(false, null);
        this.onPostResourceReload(null);
        return completableFuture;
    }

    
    public void renderFrame(boolean bl) {
        long l;
        boolean bl2;
        FrameProbe.frame();
        CancellableEvent event = new CancellableEvent(false);
        oR.P();
        k3.s.c();
        k3.M.c();
        C0l.Y();
        GrimBridge.M().L(System.nanoTime());
        GrimBridge.y().C();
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
        CancellableEvent event2 = new CancellableEvent(false);
        C0l.y((GpuSurface)this.windowSurface);
        oR.Y();
        commandEncoder.submit();
        if (this.windowSurface.isAcquired()) {
            GpuSurface gpuSurface = this.windowSurface;
            HookBridge.C(gpuSurface);
        }
        if (this.tracyFrameCapture != null) {
            this.tracyFrameCapture.endFrame();
        }
        DynamicUniforms dynamicUniforms = RenderSystem.getDynamicUniforms();
        CancellableEvent event3 = new CancellableEvent(false);
        C.U();
        NativeModuleState.G();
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
            this.onUpdatePercentileCache(bl, null);
            this.lastTime += 1000L;
            this.frames = 0;
        }
        profilerFiller.pop();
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
        this.onInjectHandleInputEventsForPreAttackCallback(null);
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

    
    private void continueAttack(boolean bl) {
        CancellableEvent event = new CancellableEvent(true);
        L1 l1 = GrimBridge.j();
        if (l1 != null && l1.T().c()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        CallbackInfo callbackInfo = new CallbackInfo("continueAttack", true);
        this.onInjectHandleBlockBreakingForCancelling(bl, callbackInfo);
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

    
    private boolean startAttack() {
        CancellableEvent event = new CancellableEvent(true);
        _M.F();
        YF yF = new YF();
        yF.R();
        if (yF.w()) {
            event.setReturnValue((Object)false);
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("startAttack", true);
        this.onInjectDoAttackForCancelling(callbackInfoReturnable);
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
            HookBridge.U(multiPlayerGameMode, piercingWeapon2);
            InteractionHand interactionHand = InteractionHand.MAIN_HAND;
            LocalPlayer localPlayer = this.player;
            HookBridge.f(localPlayer, interactionHand);
            return true;
        }
        switch ($SwitchMap$net$minecraft$world$phys$HitResult$Type[this.hitResult.getType().ordinal()]) {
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
        HookBridge.f(localPlayer, interactionHand);
        return bl;
    }

    
    private void startUseItem() {
        CancellableEvent event = new CancellableEvent(true);
        Yy yy = new Yy();
        yy.R();
        if (yy.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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
                switch ($SwitchMap$net$minecraft$world$phys$HitResult$Type[this.hitResult.getType().ordinal()]) {
                    case 1: {
                        entityHitResult = (EntityHitResult)this.hitResult;
                        entity = entityHitResult.getEntity();
                        if (!this.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
                            return;
                        }
                        if (!this.player.isWithinEntityInteractionRange(entity, 0.0)) break;
                        CallbackInfo callbackInfo = new CallbackInfo("startUseItem", true);
                        this.onInjectUseEntityCallback(callbackInfo, interactionHand, entityHitResult, entity);
                        if (callbackInfo.isCancelled()) {
                            return;
                        }
                        MultiPlayerGameMode multiPlayerGameMode2 = this.gameMode;
                        LocalPlayer localPlayer2 = this.player;
                        Entity entity2 = entity;
                        EntityHitResult entityHitResult2 = entityHitResult;
                        InteractionHand interactionHand3 = interactionHand;
                        InteractionResult interactionResult = HookBridge.J(multiPlayerGameMode2, localPlayer2, entity2, entityHitResult2, interactionHand3);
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
                        InteractionResult interactionResult = HookBridge.C(multiPlayerGameMode3, localPlayer3, interactionHand4, (BlockHitResult)entityHitResult3);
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
            if (itemStack.isEmpty() || !((entityHitResult = HookBridge.m(multiPlayerGameMode = this.gameMode, localPlayer = this.player, interactionHand2 = interactionHand)) instanceof InteractionResult.Success)) continue;
            entity = (InteractionResult.Success)entityHitResult;
            if (entity.swingSource() == InteractionResult.SwingSource.CLIENT) {
                this.player.swing(interactionHand);
            }
            this.gameRenderer.itemInHandRenderer.itemUsed(interactionHand);
            return;
        }
        CancellableEvent event2 = new CancellableEvent(true);
        Y1 y1 = new Y1();
        y1.R();
        if (y1.w()) {
            event2.setCancelled(true);
        }
        if (event2.isCancelled()) {
            return;
        }
    }

    
    public void clearClientLevel(Screen screen) {
        CancellableEvent event = new CancellableEvent(false);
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
            this.onBeforeLoadingScreenTick(null);
            levelLoadingScreen.tick();
            if (this.gui.overlay() != null) {
                this.gui.overlay().tick();
            }
            this.onAfterLoadingScreenTick(null);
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

    
    private void updateLevelInEngines(ClientLevel clientLevel, boolean bl) {
        CancellableEvent event = new CancellableEvent(false);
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
        this.onAfterClientLevelChange(clientLevel, bl, null);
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
                CancellableEvent event = new CancellableEvent(false);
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

}
