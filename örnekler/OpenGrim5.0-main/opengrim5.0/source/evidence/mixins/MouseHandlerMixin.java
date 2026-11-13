 

















package grim.mixins;

import a.Ar;
import a.CNx;
import a.Cq;
import a.ER;
import a.LD;
import a.YL;
import a.YT;
import a.Yh;
import a.aW;
import a.fS;
import a.ia;
import a.wN;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalDoubleRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import grim.mixin.Mixin;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.client.player.ClientHotbarScrollEvents;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Vector2i;

@Mixin(target = "net.minecraft.client.MouseHandler")
public abstract class MouseHandlerMixin {
    
    
    
    private boolean wrapInvokeMouseDragEvents(Screen screen, MouseButtonEvent mouseButtonEvent, double d, double d2, Operation operation) {
        if (screen != null) {
            if (!((ScreenMouseEvents.AllowMouseDrag)ScreenMouseEvents.allowMouseDrag((Screen)screen).invoker()).allowMouseDrag(screen, mouseButtonEvent, d, d2)) {
                return true;
            }
            ((ScreenMouseEvents.BeforeMouseDrag)ScreenMouseEvents.beforeMouseDrag((Screen)screen).invoker()).beforeMouseDrag(screen, mouseButtonEvent, d, d2);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, mouseButtonEvent, d, d2});
        if (screen != null) {
            bl |= ((ScreenMouseEvents.AfterMouseDrag)ScreenMouseEvents.afterMouseDrag((Screen)screen).invoker()).afterMouseDrag(screen, mouseButtonEvent, d, d2, bl);
        }
        return bl;
    }

    
    
    private void wrapSelectedSlot(Inventory inventory, int n, Operation operation, double d, double d2) {
        int n2 = inventory.getSelectedSlot();
        boolean bl = ((ClientHotbarScrollEvents.Allow)ClientHotbarScrollEvents.ALLOW.invoker()).allowScroll(inventory, n2, n, d, d2);
        if (bl) {
            ((ClientHotbarScrollEvents.Before)ClientHotbarScrollEvents.BEFORE.invoker()).beforeScroll(inventory, n2, n, d, d2);
            operation.call(new Object[]{inventory, n});
            ((ClientHotbarScrollEvents.After)ClientHotbarScrollEvents.AFTER.invoker()).afterScroll(inventory, n2, n, d, d2);
        }
    }

    
    
    private boolean wrapInvokeMousePressedEvents(Screen screen, MouseButtonEvent mouseButtonEvent, Operation operation) {
        if (screen != null) {
            if (!((ScreenMouseEvents.AllowMouseRelease)ScreenMouseEvents.allowMouseRelease((Screen)screen).invoker()).allowMouseRelease(screen, mouseButtonEvent)) {
                return true;
            }
            ((ScreenMouseEvents.BeforeMouseRelease)ScreenMouseEvents.beforeMouseRelease((Screen)screen).invoker()).beforeMouseRelease(screen, mouseButtonEvent);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, mouseButtonEvent});
        if (screen != null) {
            bl |= ((ScreenMouseEvents.AfterMouseRelease)ScreenMouseEvents.afterMouseRelease((Screen)screen).invoker()).afterMouseRelease(screen, mouseButtonEvent, bl);
        }
        return bl;
    }

    
    
    private boolean wrapInvokeMouseClickedEvents(Screen screen, MouseButtonEvent mouseButtonEvent, boolean bl, Operation operation) {
        if (screen != null) {
            if (!((ScreenMouseEvents.AllowMouseClick)ScreenMouseEvents.allowMouseClick((Screen)screen).invoker()).allowMouseClick(screen, mouseButtonEvent)) {
                return true;
            }
            ((ScreenMouseEvents.BeforeMouseClick)ScreenMouseEvents.beforeMouseClick((Screen)screen).invoker()).beforeMouseClick(screen, mouseButtonEvent);
        }
        boolean bl2 = (Boolean)operation.call(new Object[]{screen, mouseButtonEvent, bl});
        if (screen != null) {
            bl2 |= ((ScreenMouseEvents.AfterMouseClick)ScreenMouseEvents.afterMouseClick((Screen)screen).invoker()).afterMouseClick(screen, mouseButtonEvent, bl2);
        }
        return bl2;
    }

    
    
    private boolean wrapInvokeMouseScrollEvents(Screen screen, double d, double d2, double d3, double d4, Operation operation) {
        if (screen != null) {
            if (!((ScreenMouseEvents.AllowMouseScroll)ScreenMouseEvents.allowMouseScroll((Screen)screen).invoker()).allowMouseScroll(screen, d, d2, d3, d4)) {
                return true;
            }
            ((ScreenMouseEvents.BeforeMouseScroll)ScreenMouseEvents.beforeMouseScroll((Screen)screen).invoker()).beforeMouseScroll(screen, d, d2, d3, d4);
        }
        boolean bl = (Boolean)operation.call(new Object[]{screen, d, d2, d3, d4});
        if (screen != null) {
            bl |= ((ScreenMouseEvents.AfterMouseScroll)ScreenMouseEvents.afterMouseScroll((Screen)screen).invoker()).afterMouseScroll(screen, d, d2, d3, d4, bl);
        }
        return bl;
    }

    
    
    private void bridge41(Inventory inventory, int n, Operation operation, LocalDoubleRef localDoubleRef, LocalDoubleRef localDoubleRef2) {
        this.wrapSelectedSlot(inventory, n, operation, localDoubleRef.get(), localDoubleRef2.get());
    }

    
    
    public void handleAccumulatedMovement() {
        double d = Blaze3D.getTime();
        double d2 = d - this.lastHandleMovementTime;
        this.lastHandleMovementTime = d;
        if (this.minecraft.isWindowActive()) {
            boolean bl;
            Screen screen = this.minecraft.gui.screen();
            boolean bl2 = bl = this.accumulatedDX != 0.0 || this.accumulatedDY != 0.0;
            if (bl) {
                this.minecraft.getFramerateLimitTracker().onInputReceived();
            }
            if (screen != null && this.minecraft.gui.overlay() == null && bl) {
                Window window = this.minecraft.getWindow();
                double d3 = this.getScaledXPos(window);
                double d4 = this.getScaledYPos(window);
                try {
                    screen.mouseMoved(d3, d4);
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"mouseMoved event handler");
                    screen.fillCrashDetails(crashReport);
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Mouse");
                    this.fillMousePositionDetails(crashReportCategory, window);
                    throw new ReportedException(crashReport);
                }
                if (this.activeButton != null && this.mousePressedTime > 0.0) {
                    double d5 = MouseHandler.getScaledXPos(window, this.accumulatedDX);
                    double d6 = MouseHandler.getScaledYPos(window, this.accumulatedDY);
                    try {
                        double d7 = d6;
                        double d8 = d5;
                        MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(d3, d4, this.activeButton);
                        Screen screen2 = screen;
                        this.wrapInvokeMouseDragEvents(screen2, mouseButtonEvent, d8, d7, objectArray -> {
                            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.MouseButtonEvent, double, double]");
                            return ((Screen)objectArray[0]).mouseDragged((MouseButtonEvent)objectArray[1], ((Double)objectArray[2]).doubleValue(), ((Double)objectArray[3]).doubleValue());
                        });
                    }
                    catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"mouseDragged event handler");
                        screen.fillCrashDetails(crashReport);
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Mouse");
                        this.fillMousePositionDetails(crashReportCategory, window);
                        throw new ReportedException(crashReport);
                    }
                }
                screen.afterMouseMove();
            }
            if (this.isMouseGrabbed() && this.minecraft.player != null) {
                this.turnPlayer(d2);
            }
        }
        this.accumulatedDX = 0.0;
        this.accumulatedDY = 0.0;
    }

    
    public final void onMove(long l, double d, double d2) {
        CancellableEvent event = new CancellableEvent(true);
        if (Cq.W()) {
            event.setCancelled(true);
        } else {
            wN wN2 = GrimBridge.A();
            if (wN2 != null && wN2.d()) {
                if (Math.abs(d - this.xpos) >= 1.0 || Math.abs(d2 - this.ypos) >= 1.0) {
                    ia.N().J().n(this.xpos, this.ypos);
                }
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return;
        }
        if (l != this.minecraft.getWindow().handle()) {
            return;
        }
        if (this.ignoreFirstMove) {
            this.xpos = d;
            this.ypos = d2;
            this.ignoreFirstMove = false;
            return;
        }
        if (this.minecraft.isWindowActive()) {
            this.accumulatedDX += d - this.xpos;
            this.accumulatedDY += d2 - this.ypos;
        }
        this.xpos = d;
        this.ypos = d2;
    }

    
    public final void onButton(long l, MouseButtonInfo mouseButtonInfo, int n) {
        MouseButtonInfo mouseButtonInfo2;
        boolean bl;
        block32: {
            CancellableEvent event = new CancellableEvent(true);
            if (Cq.W()) {
                event.setCancelled(true);
            } else {
                int n2 = mouseButtonInfo.button();
                int n3 = mouseButtonInfo.modifiers();
                double d = this.xpos * (double)this.minecraft.getWindow().getGuiScaledWidth() / (double)this.minecraft.getWindow().getScreenWidth();
                double d2 = this.ypos * (double)this.minecraft.getWindow().getGuiScaledHeight() / (double)this.minecraft.getWindow().getScreenHeight();
                YL yL = new YL(aW.s((int)n2), LD.k((int)n), n3, this.xpos, this.ypos, d, d2);
                yL.R();
                if (yL.w()) {
                    event.setCancelled(true);
                }
                Yh yh = new Yh(fS.O((int)n2), LD.k((int)n), 0, n3);
                CNx cNx = GrimBridge.N();
                if (cNx != null && cNx.m(yh)) {
                    event.setCancelled(true);
                } else if (!Ar.w()) {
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
            if (this.minecraft.gui.screen() != null) {
                this.minecraft.setLastInputType(InputType.MOUSE);
            }
            bl = n == 1;
            mouseButtonInfo2 = this.simulateRightClick(mouseButtonInfo, bl);
            if (bl) {
                this.activeButton = mouseButtonInfo2;
                this.mousePressedTime = Blaze3D.getTime();
            } else if (this.activeButton != null) {
                this.activeButton = null;
            }
            if (this.minecraft.gui.overlay() == null) {
                if (bl && this.minecraft.handleGlobalKeyPress(InputConstants.Type.MOUSE.getOrCreate(mouseButtonInfo2.button()), mouseButtonInfo2.hasControlDownWithQuirk())) {
                    return;
                }
                if (this.minecraft.gui.screen() == null) {
                    if (!this.mouseGrabbed && bl) {
                        this.grabMouse();
                    }
                } else {
                    double d = this.getScaledXPos(window);
                    double d3 = this.getScaledYPos(window);
                    Screen screen = this.minecraft.gui.screen();
                    MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(d, d3, mouseButtonInfo2);
                    if (bl) {
                        screen.afterMouseAction();
                        try {
                            boolean bl2;
                            long l2 = Util.getMillis();
                            boolean bl3 = bl2 = this.lastClick != null && l2 - this.lastClick.time() < 250L && this.lastClick.screen() == screen && this.lastClickButton == mouseButtonEvent.button();
                            MouseButtonEvent mouseButtonEvent2 = mouseButtonEvent;
                            Screen screen2 = screen;
                            if (this.wrapInvokeMouseClickedEvents(screen2, mouseButtonEvent2, bl3, objectArray -> {
                                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)3, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.MouseButtonEvent, boolean]");
                                Object[] objectArray2 = objectArray;
                                return ((Screen)objectArray[0]).mouseClicked((MouseButtonEvent)objectArray2[1], ((Boolean)objectArray2[2]).booleanValue());
                            })) {
                                this.lastClick = new LastClick(l2, screen);
                                this.lastClickButton = mouseButtonInfo2.button();
                                return;
                            }
                            break block32;
                        }
                        catch (Throwable throwable) {
                            CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"mouseClicked event handler");
                            screen.fillCrashDetails(crashReport);
                            CrashReportCategory crashReportCategory = crashReport.addCategory("Mouse");
                            this.fillMousePositionDetails(crashReportCategory, window);
                            crashReportCategory.setDetail("Button", (Object)mouseButtonEvent.button());
                            throw new ReportedException(crashReport);
                        }
                    }
                    try {
                        MouseButtonEvent mouseButtonEvent3 = mouseButtonEvent;
                        Screen screen3 = screen;
                        if (this.wrapInvokeMousePressedEvents(screen3, mouseButtonEvent3, objectArray -> {
                            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.gui.screens.Screen, net.minecraft.client.input.MouseButtonEvent]");
                            return ((Screen)objectArray[0]).mouseReleased((MouseButtonEvent)objectArray[1]);
                        })) {
                            return;
                        }
                    }
                    catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.forThrowable((Throwable)throwable, (String)"mouseReleased event handler");
                        screen.fillCrashDetails(crashReport);
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Mouse");
                        this.fillMousePositionDetails(crashReportCategory, window);
                        crashReportCategory.setDetail("Button", (Object)mouseButtonEvent.button());
                        throw new ReportedException(crashReport);
                    }
                }
            }
        }
        if (this.minecraft.gui.screen() == null && this.minecraft.gui.overlay() == null) {
            if (mouseButtonInfo2.button() == 0) {
                this.isLeftPressed = bl;
            } else if (mouseButtonInfo2.button() == 2) {
                this.isMiddlePressed = bl;
            } else if (mouseButtonInfo2.button() == 1) {
                this.isRightPressed = bl;
            }
            InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(mouseButtonInfo2.button());
            KeyMapping.set(key, bl);
            if (bl) {
                KeyMapping.click(key);
            }
        }
    }

    
    private void turnPlayer(double d) {
        double d2;
        double d3;
        CancellableEvent event = new CancellableEvent(false);
        YT yT = new YT(this.accumulatedDX, this.accumulatedDY);
        yT.R();
        double d4 = (Double)this.minecraft.options.sensitivity().get() * (double)0.6f + (double)0.2f;
        double d5 = d4 * d4 * d4;
        double d6 = d5 * 8.0;
        if (this.minecraft.options.smoothCamera) {
            double d7 = this.smoothTurnX.getNewDeltaValue(this.accumulatedDX * d6, d * d6);
            double d8 = this.smoothTurnY.getNewDeltaValue(this.accumulatedDY * d6, d * d6);
            d3 = d7;
            d2 = d8;
        } else if (this.minecraft.options.getCameraType().isFirstPerson() && this.minecraft.player.isScoping()) {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            d3 = this.accumulatedDX * d5;
            d2 = this.accumulatedDY * d5;
        } else {
            this.smoothTurnX.reset();
            this.smoothTurnY.reset();
            d3 = this.accumulatedDX * d6;
            d2 = this.accumulatedDY * d6;
        }
        this.minecraft.getTutorial().onMouse(d3, d2);
        if (this.minecraft.player != null) {
            Object local22_11 = null;
            double d9 = (Boolean)this.minecraft.options.invertMouseY().get() != false ? -d2 : d2;
            double d10 = (Boolean)this.minecraft.options.invertMouseX().get() != false ? -d3 : d3;
            LocalPlayer localPlayer = this.minecraft.player;
            ER eR = GrimBridge.n();
            if (eR != null) {
                eR.z(d10, d9);
            }
            Object[] objectArray = new Object[]{localPlayer, d10, d9};
            ((LocalPlayer)((Object)objectArray[0])).turn((Double)objectArray[1], (Double)objectArray[2]);
        }
    }

    
    private void onScroll(long l, double d, double d2) {
        if (l == this.minecraft.getWindow().handle()) {
            this.minecraft.getFramerateLimitTracker().onInputReceived();
            boolean bl = (Boolean)this.minecraft.options.discreteMouseScroll().get();
            double d3 = (Double)this.minecraft.options.mouseWheelSensitivity().get();
            double d4 = (bl ? Math.signum(d) : d) * d3;
            double d5 = (bl ? Math.signum(d2) : d2) * d3;
            if (this.minecraft.gui.overlay() == null) {
                if (this.minecraft.gui.screen() != null) {
                    double d6 = this.getScaledXPos(this.minecraft.getWindow());
                    double d7 = this.getScaledYPos(this.minecraft.getWindow());
                    double d8 = d5;
                    double d9 = d4;
                    double d10 = d7;
                    double d11 = d6;
                    Screen screen = this.minecraft.gui.screen();
                    this.wrapInvokeMouseScrollEvents(screen, d11, d10, d9, d8, objectArray -> {
                        WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)5, (String)"[net.minecraft.client.gui.screens.Screen, double, double, double, double]");
                        return ((Screen)objectArray[0]).mouseScrolled(((Double)objectArray[1]).doubleValue(), ((Double)objectArray[2]).doubleValue(), ((Double)objectArray[3]).doubleValue(), ((Double)objectArray[4]).doubleValue());
                    });
                    this.minecraft.gui.screen().afterMouseAction();
                } else if (this.minecraft.player != null) {
                    int n;
                    Vector2i vector2i = this.scrollWheelHandler.onMouseScroll(d4, d5);
                    if (vector2i.x == 0 && vector2i.y == 0) {
                        return;
                    }
                    int n2 = n = vector2i.y == 0 ? -vector2i.x : vector2i.y;
                    if (this.minecraft.player.isSpectator()) {
                        if (this.minecraft.gui.hud.getSpectatorGui().isMenuActive()) {
                            this.minecraft.gui.hud.getSpectatorGui().onMouseScrolled(-n);
                        } else {
                            float f = Mth.clamp((float)(this.minecraft.player.getAbilities().getFlyingSpeed() + (float)vector2i.y * 0.005f), (float)0.0f, (float)0.2f);
                            this.minecraft.player.getAbilities().setFlyingSpeed(f);
                        }
                    } else {
                        Inventory inventory = this.minecraft.player.getInventory();
                        int n3 = ScrollWheelHandler.getNextScrollWheelSelection((double)n, (int)inventory.getSelectedSlot(), (int)Inventory.getSelectionSize());
                        Inventory inventory2 = inventory;
                        Operation operation = objectArray -> {
                            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.entity.player.Inventory, int]");
                            ((Inventory)objectArray[0]).setSelectedSlot((Integer)objectArray[1]);
                            return null;
                        };
                        LocalDoubleRefImpl localDoubleRefImpl = new LocalDoubleRefImpl();
                        LocalDoubleRefImpl localDoubleRefImpl2 = new LocalDoubleRefImpl();
                        localDoubleRefImpl.init(d4);
                        localDoubleRefImpl2.init(d5);
                        this.bridge41(inventory2, n3, operation, (LocalDoubleRef)localDoubleRefImpl, (LocalDoubleRef)localDoubleRefImpl2);
                        d5 = localDoubleRefImpl2.dispose();
                        d4 = localDoubleRefImpl.dispose();
                    }
                }
            }
        }
    }

}
