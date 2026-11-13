 

















package grim.mixins;

import a.Ar;
import a.CNx;
import a.Cq;
import a.LD;
import a.Yh;
import a.fS;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import grim.mixin.Mixin;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.debug.DebugOptionsScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Util;

@Mixin(target = "net.minecraft.client.KeyboardHandler")
public abstract class KeyboardHandlerMixin {
    
    
    
    private boolean wrapInvokeKeyReleasedEvents(Screen screen, KeyEvent keyEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowKeyRelease)ScreenKeyboardEvents.allowKeyRelease((Screen)screen).invoker()).allowKeyRelease(screen, keyEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeKeyRelease)ScreenKeyboardEvents.beforeKeyRelease((Screen)screen).invoker()).beforeKeyRelease(screen, keyEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, keyEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterKeyRelease)ScreenKeyboardEvents.afterKeyRelease((Screen)screen).invoker()).afterKeyRelease(screen, keyEvent);
        }
        return bl;
    }

    
    
    private boolean wrapInvokeCharTypedEvents(Screen screen, CharacterEvent characterEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowCharType)ScreenKeyboardEvents.allowCharType((Screen)screen).invoker()).allowCharType(screen, characterEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeCharType)ScreenKeyboardEvents.beforeCharType((Screen)screen).invoker()).beforeCharType(screen, characterEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, characterEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterCharType)ScreenKeyboardEvents.afterCharType((Screen)screen).invoker()).afterCharType(screen, characterEvent);
        }
        return bl;
    }

    
    
    private boolean wrapInvokeKeyPressedEvents(Screen screen, KeyEvent keyEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenKeyboardEvents.AllowKeyPress)ScreenKeyboardEvents.allowKeyPress((Screen)screen).invoker()).allowKeyPress(screen, keyEvent)) {
                return true;
            }
            ((ScreenKeyboardEvents.BeforeKeyPress)ScreenKeyboardEvents.beforeKeyPress((Screen)screen).invoker()).beforeKeyPress(screen, keyEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, keyEvent});
        if (screen != null) {
            ((ScreenKeyboardEvents.AfterKeyPress)ScreenKeyboardEvents.afterKeyPress((Screen)screen).invoker()).afterKeyPress(screen, keyEvent);
        }
        return bl;
    }

    
    
    private void charTyped(long l, CharacterEvent characterEvent) {
        if (l != this.minecraft.getWindow().handle()) {
            return;
        }
        Screen screen = this.minecraft.gui.screen();
        if (screen == null || this.minecraft.gui.overlay() != null) {
            return;
        }
        try {
            CharacterEvent characterEvent2 = characterEvent;
            Screen screen2 = screen;
            this.wrapInvokeCharTypedEvents(screen2, characterEvent2, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.CharacterEvent]");
                return ((Screen)objectArray[0]).charTyped((CharacterEvent)objectArray[1]);
            });
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"charTyped event handler");
            screen.fillCrashDetails(crashReport);
            CrashReportCategory crashReportCategory = crashReport.addCategory("Key");
            crashReportCategory.setDetail("Codepoint", (Object)characterEvent.codepoint());
            throw new ReportedException(crashReport);
        }
    }

    
    private void keyPress(long l, int n, KeyEvent keyEvent) {
        int n2;
        DebugOptionsScreen.OptionList optionList;
        PauseScreen pauseScreen;
        Screen screen;
        boolean bl;
        Object object;
        KeyBindsScreen keyBindsScreen;
        Screen screen2;
        boolean bl2;
        boolean bl3;
        Options options;
        block51: {
            block52: {
                boolean bl4;
                CancellableEvent event = new CancellableEvent(true);
                if (Cq.W()) {
                    event.setCancelled(true);
                } else {
                    fS fS2 = fS.O((int)keyEvent.key());
                    Yh yh = new Yh(fS2, LD.k((int)n), keyEvent.scancode(), keyEvent.modifiers());
                    CNx cNx = GrimBridge.N();
                    if (cNx != null && cNx.m(yh)) {
                        event.setCancelled(true);
                    } else if (!Ar.K((fS)fS2)) {
                        yh.R();
                        if (yh.w()) {
                            event.setCancelled(true);
                        }
                    }
                }
                if (event.isCancelled()) {
                    return;
                }
                Window window = this.minecraft.getWindow();
                if (l != window.handle()) {
                    return;
                }
                this.minecraft.getFramerateLimitTracker().onInputReceived();
                options = this.minecraft.options;
                bl3 = options.keyDebugModifier.key.getValue() == options.keyDebugOverlay.key.getValue();
                bl2 = options.keyDebugModifier.isDown();
                boolean bl5 = bl4 = !options.keyDebugCrash.isUnbound() && InputConstants.isKeyDown((Window)this.minecraft.getWindow(), (int)options.keyDebugCrash.key.getValue());
                if (this.debugCrashKeyTime > 0L) {
                    if (!bl4 || !bl2) {
                        this.debugCrashKeyTime = -1L;
                    }
                } else if (bl4 && bl2) {
                    this.usedDebugKeyAsModifier = bl3;
                    this.debugCrashKeyTime = Util.getMillis();
                    this.debugCrashKeyReportedTime = Util.getMillis();
                    this.debugCrashKeyReportedCount = 0L;
                }
                if ((screen2 = this.minecraft.gui.screen()) != null) {
                    switch (keyEvent.key()) {
                        case 262:
                        case 263:
                        case 264:
                        case 265: {
                            this.minecraft.setLastInputType(InputType.KEYBOARD_ARROW);
                            break;
                        }
                        case 258: {
                            this.minecraft.setLastInputType(InputType.KEYBOARD_TAB);
                        }
                    }
                }
                if (n != 1) break block51;
                if (!(screen2 instanceof KeyBindsScreen)) break block52;
                keyBindsScreen = (KeyBindsScreen)screen2;
                if (keyBindsScreen.lastKeySelection > Util.getMillis() - 20L) break block51;
            }
            if (this.minecraft.handleGlobalKeyPress(InputConstants.getKey((KeyEvent)keyEvent), keyEvent.hasControlDownWithQuirk())) {
                return;
            }
        }
        if (n != 0) {
            boolean bl6;
            boolean bl7 = bl6 = screen2 == null || !(screen2.getFocused() instanceof EditBox) || !((EditBox)screen2.getFocused()).canConsumeInput();
            if (bl6) {
                if (keyEvent.hasControlDownWithQuirk() && keyEvent.key() == 66 && this.minecraft.getNarrator().isActive() && ((Boolean)options.narratorHotkey().get()).booleanValue()) {
                    boolean bl8 = options.narrator().get() == NarratorStatus.OFF;
                    options.narrator().set(NarratorStatus.byId((int)(((NarratorStatus)options.narrator().get()).getId() + 1)));
                    options.save();
                    if (screen2 != null) {
                        screen2.updateNarratorStatus(bl8);
                    }
                }
                object = this.minecraft.player;
            }
        }
        if (screen2 != null) {
            try {
                KeyEvent keyEvent2;
                Screen screen3;
                if (n == 1 || n == 2) {
                    screen2.afterKeyboardAction();
                    KeyEvent keyEvent3 = keyEvent;
                    Screen screen4 = screen2;
                    if (this.wrapInvokeKeyPressedEvents(screen4, keyEvent3, objectArray -> {
                        WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.KeyEvent]");
                        return ((Screen)objectArray[0]).keyPressed((KeyEvent)objectArray[1]);
                    })) {
                        if (this.minecraft.gui.screen() == null) {
                            keyBindsScreen = InputConstants.getKey((KeyEvent)keyEvent);
                            KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
                        }
                        return;
                    }
                } else if (n == 0 && this.wrapInvokeKeyReleasedEvents(screen3 = screen2, keyEvent2 = keyEvent, objectArray -> {
                    WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.KeyEvent]");
                    return ((Screen)objectArray[0]).keyReleased((KeyEvent)objectArray[1]);
                })) {
                    if (options.keyDebugModifier.matches(keyEvent)) {
                        this.usedDebugKeyAsModifier = false;
                    }
                    return;
                }
            }
            catch (Throwable throwable) {
                object = CrashReport.forThrowable((Throwable)throwable, (String)"keyPressed event handler");
                screen2.fillCrashDetails(object);
                CrashReportCategory crashReportCategory = object.addCategory("Key");
                crashReportCategory.setDetail("Key", (Object)keyEvent.key());
                crashReportCategory.setDetail("Scancode", (Object)keyEvent.scancode());
                crashReportCategory.setDetail("Mods", (Object)keyEvent.modifiers());
                throw new ReportedException(object);
            }
        }
        keyBindsScreen = InputConstants.getKey((KeyEvent)keyEvent);
        boolean bl9 = this.minecraft.gui.screen() == null;
        boolean bl10 = bl = bl9 || (screen = this.minecraft.gui.screen()) instanceof PauseScreen && !(pauseScreen = (PauseScreen)screen).showsPauseMenu() || this.minecraft.gui.screen() instanceof GameModeSwitcherScreen;
        if (bl3 && options.keyDebugModifier.matches(keyEvent) && n == 0) {
            if (this.usedDebugKeyAsModifier) {
                this.usedDebugKeyAsModifier = false;
            } else {
                this.minecraft.debugEntries.toggleDebugOverlay();
            }
        } else if (!bl3 && options.keyDebugOverlay.matches(keyEvent) && n == 1) {
            this.minecraft.debugEntries.toggleDebugOverlay();
        }
        if (n == 0) {
            KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
            return;
        }
        boolean bl11 = false;
        if (bl && keyEvent.isEscape()) {
            this.minecraft.pauseGame(bl2);
            bl11 = bl2;
        } else if (bl2 && (bl11 = this.handleDebugKeys(keyEvent)) && screen2 instanceof DebugOptionsScreen && (optionList = (screen = (DebugOptionsScreen)screen2).getOptionList()) != null) {
            optionList.children().forEach(DebugOptionsScreen.AbstractOptionEntry::refreshEntry);
        }
        if (bl3) {
            this.usedDebugKeyAsModifier |= bl11;
        }
        if (this.minecraft.getDebugOverlay().showProfilerChart() && !bl2 && (n2 = keyEvent.getDigit()) != -1) {
            this.minecraft.getDebugOverlay().getProfilerPieChart().profilerPieChartKeyPress(n2);
        }
        if (bl9) {
            if (bl11) {
                KeyMapping.set((InputConstants.Key)keyBindsScreen, false);
            } else {
                KeyMapping.set((InputConstants.Key)keyBindsScreen, true);
                KeyMapping.click((InputConstants.Key)keyBindsScreen);
            }
        } else if (keyBindsScreen == options.keyDebugModifier.key) {
            options.keyDebugModifier.setDown(!bl11);
        }
    }

}
