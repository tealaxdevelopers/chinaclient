 

















package grim.mixins;

import a.Vt;
import a.YY;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import grim.mixin.Mixin;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.gui.Gui")
public abstract class GuiMixin {
    
    private static final Logger fd047630$fabric_screen_api_v1$LOGGER$0 = LoggerFactory.getLogger((String)"fabric-screen-api-v1");

    
    
    
    private void onScreenRemove(Screen screen, CallbackInfo callbackInfo) {
        ((ScreenEvents.Remove)ScreenEvents.remove((Screen)this.screen).invoker()).onRemove(this.screen);
    }

    
    
    private void onAfterScreenTick(CallbackInfo callbackInfo) {
        ((ScreenEvents.AfterTick)ScreenEvents.afterTick((Screen)this.tickingScreen).invoker()).afterTick(this.tickingScreen);
        this.tickingScreen = null;
    }

    
    
    private void wrapOnExtractGui(Screen screen, GuiGraphicsExtractor guiGraphicsExtractor, int n, int n2, float f, Operation operation) {
        ((ScreenEvents.BeforeExtract)ScreenEvents.beforeExtract((Screen)screen).invoker()).beforeExtract(screen, guiGraphicsExtractor, n, n2, f);
        operation.call(new Object[]{screen, guiGraphicsExtractor, n, n2, Float.valueOf(f)});
        ((ScreenEvents.AfterExtract)ScreenEvents.afterExtract((Screen)screen).invoker()).afterExtract(screen, guiGraphicsExtractor, n, n2, f);
    }

    
    
    private void onBeforeScreenTick(CallbackInfo callbackInfo) {
        this.tickingScreen = this.screen;
        ((ScreenEvents.BeforeTick)ScreenEvents.beforeTick((Screen)this.tickingScreen).invoker()).beforeTick(this.tickingScreen);
    }

    
    
    private void onCheckThreadOnDev(Screen screen, CallbackInfo callbackInfo) {
        Thread thread = Thread.currentThread();
        if (DEBUG_SCREEN && thread != this.minecraft.getRunningThread()) {
            fd047630$fabric_screen_api_v1$LOGGER$0.error("Attempted to set screen to \"{}\" outside the render thread (\"{}\"). This will likely follow a crash! Make sure to call setScreen on the render thread.", (Object)screen, (Object)thread.getName());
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
                this.onBeforeScreenTick(null);
                this.screen.tick();
                this.onAfterScreenTick(null);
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
                this.wrapOnExtractGui(screen, guiGraphicsExtractor2, n4, n3, f, objectArray -> {
                    WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)5, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.GuiGraphicsExtractor, int, int, float]");
                    float f = ((Float)objectArray[4]).floatValue();
                    int n = (Integer)objectArray[3];
                    int n2 = (Integer)objectArray[2];
                    GuiGraphicsExtractor guiGraphicsExtractor = (GuiGraphicsExtractor)objectArray[1];
                    Screen screen = (Screen)objectArray[0];
                    HookBridge.T(screen, guiGraphicsExtractor, n2, n, f);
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

    
    public void setScreen(Screen screen) {
        CancellableEvent event = new CancellableEvent(true);
        YY yY = new YY(Vt.H((Screen)screen));
        yY.R();
        if (yY.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.onCheckThreadOnDev(screen, null);
        if (SharedConstants.IS_RUNNING_IN_IDE && Thread.currentThread() != this.minecraft.getRunningThread()) {
            LOGGER.error("setScreen called from non-game thread");
        }
        if (this.screen != null) {
            this.screen.removed();
            this.onScreenRemove(screen, null);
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

}
