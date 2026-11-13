 
















package net.minecraft.client.gui;

import a.Li;
import a.Vt;
import a.YY;
import b.b;
import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.authlib.yggdrasil.ProfileActionType;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.impl.client.screen.GuiExtensions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GameLoadCookie;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.BanNoticeScreens;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.quickplay.QuickPlay;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class Gui
implements GuiExtensions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component SOCIAL_INTERACTIONS_NOT_AVAILABLE = Component.translatable((String)"multiplayer.socialInteractions.not_available");
    public static final Component SAVING_LEVEL = Component.translatable((String)"menu.savingLevel");
    private final Minecraft minecraft;
    public final Hud hud;
    private final GuiRenderState guiRenderState;
    private Screen screen;
    private Overlay overlay;
    private boolean clientLevelTeardownInProgress;
    private final SplashManager splashManager;
    private final ToastManager toastManager;
    private final ChatListener chatListener;
    private TutorialToast socialInteractionsToast;
    private static final Logger fd047630$fabric-screen-api-v1$LOGGER$0 = LoggerFactory.getLogger((String)"fabric-screen-api-v1");
    private static final boolean DEBUG_SCREEN = FabricLoader.getInstance().isDevelopmentEnvironment() || Boolean.getBoolean("fabric.debugScreen");
    private Screen tickingScreen;

    public Gui(Minecraft minecraft, Hud hud, GuiRenderState guiRenderState) {
        this.minecraft = minecraft;
        this.hud = hud;
        this.splashManager = new SplashManager(minecraft.getUser());
        this.toastManager = new ToastManager(minecraft, minecraft.options);
        this.chatListener = new ChatListener(minecraft);
        this.chatListener.setMessageDelay(((Double)minecraft.options.chatDelay().get()).doubleValue());
        this.guiRenderState = guiRenderState;
    }

    public void update() {
        this.toastManager.update();
        try {
            if (this.screen != null) {
                this.screen.handleDelayedNarration();
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Narrating screen");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Screen details");
            crashReportCategory.setDetail("Screen name", () -> this.screen.getClass().getCanonicalName());
            throw new ReportedException(crashReport);
        }
    }

    public void tick() {
        Screen screen;
        ProfilerFiller profilerFiller = Profiler.get();
        this.chatListener.tick();
        this.hud.tick(this.minecraft.isPaused());
        profilerFiller.push("screen");
        LocalPlayer localPlayer = this.minecraft.player;
        if (this.screen == null && localPlayer != null) {
            if (localPlayer.isDeadOrDying() && !(this.screen instanceof DeathScreen)) {
                this.setScreen(null);
            } else if (localPlayer.isSleeping() && this.minecraft.level != null) {
                this.hud.getChat().openScreen(ChatComponent.ChatMethod.MESSAGE, InBedChatScreen::new);
            }
        } else {
            screen = this.screen;
            if (screen instanceof InBedChatScreen) {
                InBedChatScreen inBedChatScreen = (InBedChatScreen)screen;
                if (!localPlayer.isSleeping()) {
                    inBedChatScreen.onPlayerWokeUp();
                }
            }
        }
        if (this.screen != null) {
            try {
                this.handler$bda000$fabric-screen-api-v1$beforeScreenTick(null);
                this.screen.tick();
                this.handler$bda000$fabric-screen-api-v1$afterScreenTick(null);
            }
            catch (Throwable throwable) {
                screen = CrashReport.forThrowable((Throwable)throwable, (String)"Ticking screen");
                this.screen.fillCrashDetails((CrashReport)screen);
                throw new ReportedException((CrashReport)screen);
            }
        }
        profilerFiller.pop();
        if (this.overlay != null) {
            this.overlay.tick();
        }
        if (!this.minecraft.getDebugOverlay().showDebugScreen()) {
            this.hud.clearCache();
        }
    }

    @Contract(pure=true)
    public Overlay overlay() {
        return this.overlay;
    }

    @Contract(pure=true)
    public Screen screen() {
        return this.screen;
    }

    public boolean canInterruptScreen() {
        return (this.screen == null || this.screen.canInterruptWithAnotherScreen()) && !this.clientLevelTeardownInProgress;
    }

    public void extractRenderState(DeltaTracker deltaTracker, boolean bl, boolean bl2) {
        ProfilerFiller profilerFiller = Profiler.get();
        int n = (int)this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
        int n2 = (int)this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
        profilerFiller.push("gui");
        this.guiRenderState.reset();
        GuiGraphicsExtractor guiGraphicsExtractor = new GuiGraphicsExtractor(this.minecraft, this.guiRenderState, n, n2);
        if (bl) {
            profilerFiller.push("hud");
            this.hud.extractRenderState(guiGraphicsExtractor, deltaTracker);
            profilerFiller.pop();
        }
        if (this.overlay != null) {
            profilerFiller.push("overlay");
            try {
                this.overlay.extractRenderState(guiGraphicsExtractor, n, n2, deltaTracker.getGameTimeDeltaTicks());
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Extracting overlay render state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Overlay details");
                crashReportCategory.setDetail("Overlay name", () -> this.overlay.getClass().getCanonicalName());
                throw new ReportedException(crashReport);
            }
            profilerFiller.pop();
        } else if (bl2 && this.screen != null) {
            profilerFiller.push("screen");
            try {
                float f = deltaTracker.getGameTimeDeltaTicks();
                int n3 = n2;
                int n4 = n;
                GuiGraphicsExtractor guiGraphicsExtractor2 = guiGraphicsExtractor;
                Screen screen = this.screen;
                this.wrapOperation$bda000$fabric-screen-api-v1$onExtractGui(screen, guiGraphicsExtractor2, n4, n3, f, objectArray -> {
                    WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)5, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.GuiGraphicsExtractor, int, int, float]");
                    float f = ((Float)objectArray[4]).floatValue();
                    int n = (Integer)objectArray[3];
                    int n2 = (Integer)objectArray[2];
                    GuiGraphicsExtractor guiGraphicsExtractor = (GuiGraphicsExtractor)objectArray[1];
                    Screen screen = (Screen)objectArray[0];
                    Li.T(screen, guiGraphicsExtractor, n2, n, f);
                    return null;
                });
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"Rendering screen");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Screen render details");
                crashReportCategory.setDetail("Screen name", () -> this.screen.getClass().getCanonicalName());
                this.minecraft.mouseHandler.fillMousePositionDetails(crashReportCategory, this.minecraft.getWindow());
                throw new ReportedException(crashReport);
            }
            if (SharedConstants.DEBUG_CURSOR_POS) {
                this.minecraft.mouseHandler.drawDebugMouseInfo(this.minecraft.font, guiGraphicsExtractor);
            }
            profilerFiller.pop();
        }
        if (bl) {
            this.hud.extractSavingIndicator(guiGraphicsExtractor, deltaTracker);
        }
        if (bl2) {
            try (Zone zone = profilerFiller.zone("toasts");){
                this.toastManager().extractRenderState(guiGraphicsExtractor);
            }
        }
        if (!(this.screen instanceof DebugOptionsScreen)) {
            this.hud.extractDebugOverlay(guiGraphicsExtractor);
        }
        this.hud.extractDeferredSubtitles();
        if (SharedConstants.DEBUG_ACTIVE_TEXT_AREAS) {
            this.renderActiveTextDebug();
        }
        profilerFiller.pop();
        guiGraphicsExtractor.applyCursor(this.minecraft.getWindow());
    }

    public void registerReloadListeners(ReloadableResourceManager reloadableResourceManager) {
        reloadableResourceManager.registerReloadListener((PreparableReloadListener)this.splashManager);
        this.hud.registerReloadListeners(reloadableResourceManager);
    }

    public Runnable buildInitialScreens(GameLoadCookie gameLoadCookie) {
        ArrayList<Function<Runnable, Screen>> arrayList = new ArrayList<Function<Runnable, Screen>>();
        boolean bl = this.addInitialScreens(arrayList);
        Runnable runnable = () -> {
            if (gameLoadCookie != null && gameLoadCookie.quickPlayData().isEnabled()) {
                QuickPlay.connect((Minecraft)this.minecraft, (GameConfig.QuickPlayVariant)gameLoadCookie.quickPlayData().variant(), (RealmsClient)gameLoadCookie.realmsClient());
            } else {
                this.setScreen((Screen)new TitleScreen(true, new LogoRenderer(bl)));
            }
        };
        for (Function function : Lists.reverse(arrayList)) {
            Screen screen = (Screen)function.apply(runnable);
            runnable = () -> this.setScreen(screen);
        }
        return runnable;
    }

    public ToastManager toastManager() {
        return this.toastManager;
    }

    public void handleKeybinds() {
        Options options = this.minecraft.options;
        while (options.keyToggleGui.consumeClick()) {
            this.hud.toggle();
        }
        while (options.keyAdvancements.consumeClick()) {
            this.setScreen((Screen)new AdvancementsScreen(this.minecraft.player.connection.getAdvancements()));
        }
        while (options.keySocialInteractions.consumeClick()) {
            if (!this.minecraft.isMultiplayerServer() && !SharedConstants.DEBUG_SOCIAL_INTERACTIONS) {
                this.chatListener.handleOverlay(SOCIAL_INTERACTIONS_NOT_AVAILABLE);
                this.minecraft.getNarrator().saySystemNow(SOCIAL_INTERACTIONS_NOT_AVAILABLE);
                continue;
            }
            if (this.socialInteractionsToast != null) {
                this.socialInteractionsToast.hide();
                this.socialInteractionsToast = null;
            }
            this.setScreen((Screen)new SocialInteractionsScreen());
        }
        while (options.keyChat.consumeClick()) {
            this.openChatScreen(ChatComponent.ChatMethod.MESSAGE);
        }
        if (this.screen == null && this.overlay == null && options.keyCommand.consumeClick()) {
            this.openChatScreen(ChatComponent.ChatMethod.COMMAND);
        }
    }

    public void addSocialInteractionsToast() {
        MutableComponent mutableComponent = Component.translatable((String)"tutorial.socialInteractions.title");
        MutableComponent mutableComponent2 = Component.translatable((String)"tutorial.socialInteractions.description", (Object[])new Object[]{Tutorial.key((String)"socialInteractions")});
        this.socialInteractionsToast = new TutorialToast(this.minecraft.font, TutorialToast.Icons.SOCIAL_INTERACTIONS, (Component)mutableComponent, (Component)mutableComponent2, true, 8000);
        this.toastManager.addToast((Toast)this.socialInteractionsToast);
    }

    public void setPauseScreen(boolean bl, boolean bl2) {
        if (this.screen != null) {
            return;
        }
        if (bl2) {
            this.setScreen((Screen)new PauseScreen(!bl));
        } else {
            this.setScreen((Screen)new PauseScreen(true));
        }
    }

    public void setScreen(Screen screen) {
        b b2 = new b(true);
        YY yY = new YY(Vt.H((Screen)screen));
        yY.R();
        if (yY.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.handler$bda000$fabric-screen-api-v1$checkThreadOnDev(screen, null);
        if (SharedConstants.IS_RUNNING_IN_IDE && Thread.currentThread() != this.minecraft.getRunningThread()) {
            LOGGER.error("setScreen called from non-game thread");
        }
        if (this.screen != null) {
            this.screen.removed();
            this.handler$bda000$fabric-screen-api-v1$onScreenRemove(screen, null);
        } else {
            this.minecraft.setLastInputType(InputType.NONE);
        }
        if (screen == null) {
            if (this.clientLevelTeardownInProgress) {
                throw new IllegalStateException("Trying to return to in-game GUI during disconnection");
            }
            if (this.minecraft.level == null) {
                screen = new TitleScreen();
            } else if (this.minecraft.player.isDeadOrDying()) {
                if (this.minecraft.player.shouldShowDeathScreen()) {
                    screen = new DeathScreen(null, this.minecraft.level.getLevelData().isHardcore(), this.minecraft.player);
                } else {
                    this.minecraft.player.respawn();
                }
            } else {
                screen = this.hud.getChat().restoreChatScreen();
            }
        }
        this.screen = screen;
        if (this.screen != null) {
            this.screen.added();
        }
        if (screen != null) {
            this.minecraft.mouseHandler.releaseMouse();
            KeyMapping.releaseAll();
            screen.init(this.minecraft.getWindow().getGuiScaledWidth(), this.minecraft.getWindow().getGuiScaledHeight());
        } else {
            this.minecraft.textInputManager().stopTextInput();
            if (this.minecraft.level != null) {
                KeyMapping.restoreToggleStatesOnScreenClosed();
            }
            this.minecraft.getSoundManager().resume();
            this.minecraft.mouseHandler.grabMouse();
        }
        this.minecraft.updateTitle();
    }

    public void setClientLevelTeardownInProgress(boolean bl) {
        this.clientLevelTeardownInProgress = bl;
    }

    
    private void handler$bda000$fabric-screen-api-v1$onScreenRemove(Screen screen, CallbackInfo callbackInfo) {
        ((ScreenEvents.Remove)ScreenEvents.remove((Screen)this.screen).invoker()).onRemove(this.screen);
    }

    
    private void handler$bda000$fabric-screen-api-v1$afterScreenTick(CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterTick)ScreenEvents.afterTick((Screen)this.tickingScreen).invoker()).afterTick(this.tickingScreen);
        this.tickingScreen = null;
    }

    
    private void wrapOperation$bda000$fabric-screen-api-v1$onExtractGui(Screen screen, GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, Operation operation) {
        ((ScreenEvents.BeforeExtract)ScreenEvents.beforeExtract((Screen)screen).invoker()).beforeExtract(screen, guiGraphicsExtractor, n, n2, f);
        operation.call(new Object[]{screen, guiGraphicsExtractor, n, n2, Float.valueOf(f)});
        ((ScreenEvents.AfterExtract)ScreenEvents.afterExtract((Screen)screen).invoker()).afterExtract(screen, guiGraphicsExtractor, n, n2, f);
    }

    
    private void handler$bda000$fabric-screen-api-v1$beforeScreenTick(CallbackInfo callbackInfo) {
        this.tickingScreen = this.screen;
        ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick((Screen)this.tickingScreen).invoker()).beforeTick(this.tickingScreen);
    }

    
    private void handler$bda000$fabric-screen-api-v1$checkThreadOnDev(Screen screen, CallbackInfo callbackInfo) {
        Thread thread = Thread.currentThread();
        if (DEBUG_SCREEN && thread != this.minecraft.getRunningThread()) {
            fd047630$fabric-screen-api-v1$LOGGER$0.error("Attempted to set screen to \"{}\" outside the render thread (\"{}\"). This will likely follow a crash! Make sure to call setScreen on the render thread.", (Object)screen, (Object)thread.getName());
        }
    }

    public void openChatAndAddText(ChatComponent.ChatMethod chatMethod, String string) {
        this.openChatScreen(ChatComponent.ChatMethod.COMMAND);
        Screen screen = this.screen;
        if (screen instanceof ChatScreen) {
            ChatScreen chatScreen = (ChatScreen)screen;
            chatScreen.insertText(string, false);
        }
    }

    public ChatListener chatListener() {
        return this.chatListener;
    }

    public void setOverlay(Overlay overlay) {
        this.overlay = overlay;
    }

    public boolean isPausing() {
        return this.screen != null && this.screen.isPauseScreen() || this.overlay != null && this.overlay.isPausing();
    }

    public void setTickingScreen(Screen screen) {
        this.tickingScreen = screen;
    }

    public Screen getTickingScreen() {
        return this.tickingScreen;
    }

    public void openChatScreen(ChatComponent.ChatMethod chatMethod) {
        if (this.minecraft.player != null) {
            this.hud.getChat().openScreen(chatMethod, ChatScreen::new);
        }
    }

    private boolean addInitialScreens(List<Function<Runnable, Screen>> list) {
        ProfileResult profileResult;
        BanDetails banDetails;
        boolean bl = false;
        if (this.minecraft.options.onboardAccessibility || SharedConstants.DEBUG_FORCE_ONBOARDING_SCREEN) {
            list.add(runnable -> new AccessibilityOnboardingScreen(this.minecraft.options, runnable));
            bl = true;
        }
        if ((banDetails = this.minecraft.multiplayerBan()) != null) {
            list.add(runnable -> BanNoticeScreens.create(bl -> {
                if (bl) {
                    Util.getPlatform().openUri(CommonLinks.SUSPENSION_HELP);
                }
                runnable.run();
            }, (BanDetails)banDetails));
        }
        if ((profileResult = this.minecraft.getProfileResult()) != null) {
            GameProfile gameProfile = profileResult.profile();
            Set set = profileResult.actions();
            if (set.contains(ProfileActionType.FORCED_NAME_CHANGE)) {
                list.add(runnable -> BanNoticeScreens.createNameBan((String)gameProfile.name(), (Runnable)runnable));
            }
            if (set.contains(ProfileActionType.USING_BANNED_SKIN)) {
                list.add(BanNoticeScreens::createSkinBan);
            }
        }
        return bl;
    }

    public SplashManager splashManager() {
        return this.splashManager;
    }

    private void renderActiveTextDebug() {
        this.guiRenderState.nextStratum();
        this.guiRenderState.forEachText(guiTextRenderState -> guiTextRenderState.ensurePrepared().visit((Font.GlyphVisitor)new  ));
    }
}
