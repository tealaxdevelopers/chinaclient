 
















package com.mojang.blaze3d.platform;

import a.G6;
import a.Y3;
import a._P;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.GLFWErrorCapture;
import com.mojang.blaze3d.GLFWErrorScope;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.systems.BackendCreationException;
import com.mojang.blaze3d.systems.GpuBackend;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.amd.AmdWorkarounds;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.nvidia.NvidiaWorkarounds;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.Util;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWWindowCloseCallback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

public final class Window
implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int BASE_WIDTH = 320;
    public static final int BASE_HEIGHT = 240;
    private final GLFWErrorCallback defaultErrorCallback = GLFWErrorCallback.create(this::defaultErrorCallback);
    private final WindowEventHandler eventHandler;
    private final MonitorManager monitorManager;
    public long handle;
    private int windowedX;
    private int windowedY;
    private int windowedWidth;
    private int windowedHeight;
    private Optional<VideoMode> preferredFullscreenVideoMode;
    private boolean fullscreen;
    private boolean actuallyFullscreen;
    private int x;
    private int y;
    private int width;
    private int height;
    private int framebufferWidth;
    private int framebufferHeight;
    private int guiScaledWidth;
    private int guiScaledHeight;
    private int guiScale;
    private String errorSection = "";
    private boolean dirty;
    private boolean vsync;
    private boolean iconified;
    private boolean focused = true;
    private boolean minimized;
    private boolean allowCursorChanges;
    private CursorType currentCursor = CursorType.DEFAULT;
    private final boolean exclusiveFullscreen;
    private final GpuBackend backend;

    public Window(WindowEventHandler windowEventHandler, DisplayData displayData, String string, boolean bl, String string2, MonitorManager monitorManager, GpuBackend gpuBackend) throws BackendCreationException {
        this.monitorManager = monitorManager;
        this.exclusiveFullscreen = bl;
        this.setBootErrorCallback();
        this.setErrorSection("Pre startup");
        this.eventHandler = windowEventHandler;
        Optional<Object> optional = VideoMode.read((String)string);
        this.preferredFullscreenVideoMode = optional.isPresent() ? optional : (displayData.fullscreenWidth().isPresent() && displayData.fullscreenHeight().isPresent() ? Optional.of(new VideoMode(displayData.fullscreenWidth().getAsInt(), displayData.fullscreenHeight().getAsInt(), 8, 8, 8, 60)) : Optional.empty());
        this.actuallyFullscreen = this.fullscreen = displayData.isFullscreen();
        Monitor monitor = monitorManager.getMonitor(GLFW.glfwGetPrimaryMonitor());
        this.windowedWidth = this.width = Window.allowedWindowMinSize(displayData.width());
        this.windowedHeight = this.height = Window.allowedWindowMinSize(displayData.height());
        this.handle = this.createWindow(gpuBackend, this.width, this.height, string2, this.fullscreen && monitor != null ? monitor.monitor() : 0L);
        this.backend = gpuBackend;
        if (monitor != null) {
            VideoMode videoMode = monitor.getPreferredVidMode(this.fullscreen ? this.preferredFullscreenVideoMode : Optional.empty());
            this.windowedX = this.x = monitor.x() + videoMode.getWidth() / 2 - this.width / 2;
            this.windowedY = this.y = monitor.y() + videoMode.getHeight() / 2 - this.height / 2;
        } else {
            int[] nArray = new int[1];
            int[] nArray2 = new int[1];
            GLFW.glfwGetWindowPos((long)this.handle, (int[])nArray, (int[])nArray2);
            this.windowedX = this.x = nArray[0];
            this.windowedY = this.y = nArray2[0];
        }
        this.setMode();
        this.refreshFramebufferSize();
        GLFW.glfwSetFramebufferSizeCallback((long)this.handle, this::onFramebufferResize);
        GLFW.glfwSetWindowPosCallback((long)this.handle, this::onMove);
        GLFW.glfwSetWindowSizeCallback((long)this.handle, this::onResize);
        GLFW.glfwSetWindowFocusCallback((long)this.handle, this::onFocus);
        GLFW.glfwSetCursorEnterCallback((long)this.handle, this::onEnter);
        GLFW.glfwSetWindowIconifyCallback((long)this.handle, this::onIconify);
    }

    @Override
    public void close() {
        b b2 = new b(false);
        new Y3().R();
        RenderSystem.assertOnRenderThread();
        Callbacks.glfwFreeCallbacks((long)this.handle);
        GLFW.glfwSetErrorCallback(null);
        this.defaultErrorCallback.close();
        GLFW.glfwDestroyWindow((long)this.handle);
    }

    public long handle() {
        return this.handle;
    }

    private void setMode() {
        boolean bl;
        boolean bl2 = bl = GLFW.glfwGetWindowMonitor((long)this.handle) != 0L;
        if (this.fullscreen) {
            Monitor monitor = this.monitorManager.findBestMonitor(this);
            if (monitor == null) {
                LOGGER.warn("Failed to find suitable monitor for fullscreen mode");
                this.fullscreen = false;
            } else {
                if (MacosUtil.IS_MACOS) {
                    MacosUtil.exitNativeFullscreen((Window)this);
                }
                VideoMode videoMode = monitor.getPreferredVidMode(this.preferredFullscreenVideoMode);
                if (!bl) {
                    this.windowedX = this.x;
                    this.windowedY = this.y;
                    this.windowedWidth = Window.allowedWindowMinSize(this.width);
                    this.windowedHeight = Window.allowedWindowMinSize(this.height);
                }
                this.x = 0;
                this.y = 0;
                this.width = Window.allowedWindowMinSize(videoMode.getWidth());
                this.height = Window.allowedWindowMinSize(videoMode.getHeight());
                GLFW.glfwSetWindowMonitor((long)this.handle, (long)monitor.monitor(), (int)this.x, (int)this.y, (int)this.width, (int)this.height, (int)videoMode.getRefreshRate());
                if (MacosUtil.IS_MACOS) {
                    MacosUtil.clearResizableBit((Window)this);
                }
            }
        } else {
            this.x = this.windowedX;
            this.y = this.windowedY;
            this.width = Window.allowedWindowMinSize(this.windowedWidth);
            this.height = Window.allowedWindowMinSize(this.windowedHeight);
            GLFW.glfwSetWindowMonitor((long)this.handle, (long)0L, (int)this.x, (int)this.y, (int)this.width, (int)this.height, (int)-1);
        }
    }

    public static String getPlatform() {
        int n = GLX.getGlfwPlatform();
        return switch (n) {
            case 0 -> "<error>";
            case 393217 -> "win32";
            case 393218 -> "cocoa";
            case 393219 -> "wayland";
            case 393220 -> "x11";
            case 393221 -> "null";
            default -> String.format(Locale.ROOT, "unknown (%08X)", n);
        };
    }

    public GpuBackend backend() {
        return this.backend;
    }

    public int getY() {
        return this.y;
    }

    public void setTitle(String string) {
        GLFW.glfwSetWindowTitle((long)this.handle, (CharSequence)string);
    }

    public boolean isFullscreen() {
        return this.fullscreen;
    }

    public int getX() {
        return this.x;
    }

    public Monitor findBestMonitor() {
        return this.monitorManager.findBestMonitor(this);
    }

    public void changeFullscreenVideoMode() {
        if (this.fullscreen && this.dirty) {
            this.dirty = false;
            this.setMode();
            this.eventHandler.framebufferSizeChanged();
        }
    }

    public void defaultErrorCallback(int n, long l) {
        if (!RenderSystem.isOnRenderThread()) {
            LOGGER.error("Error callback from invalid thread ({})", (Object)Thread.currentThread().getName());
        }
        String string = MemoryUtil.memUTF8((long)l);
        LOGGER.error("########## GL ERROR ##########");
        LOGGER.error("@ {}", (Object)this.errorSection);
        LOGGER.error("{}: {}", (Object)n, (Object)string);
    }

    private void setBootErrorCallback() {
        GLFW.glfwSetErrorCallback(Window::bootCrash);
    }

    public static void checkGlfwError(BiConsumer<Integer, String> biConsumer) {
        try (MemoryStack memoryStack = MemoryStack.stackPush();){
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
            int n = GLFW.glfwGetError((PointerBuffer)pointerBuffer);
            if (n != 0) {
                long l = pointerBuffer.get();
                String string = l == 0L ? "" : MemoryUtil.memUTF8((long)l);
                biConsumer.accept(n, string);
            }
        }
    }

    public float getAppropriateLineWidth() {
        return Math.max(2.5f, (float)this.getWidth() / 1920.0f * 2.5f);
    }

    public int getRefreshRate() {
        RenderSystem.assertOnRenderThread();
        return GLX._getRefreshRate((Window)this);
    }

    private long createWindow(GpuBackend gpuBackend, int n, int n2, String string, long l) throws BackendCreationException {
        return Window.createGlfwWindow(n, n2, string, l, gpuBackend);
    }

    private boolean isSoftScreen() {
        return Util.getPlatform() == Util.OS.WINDOWS && this.fullscreen && !this.exclusiveFullscreen;
    }

    public int getScreenWidth() {
        return this.width;
    }

    public static long createGlfwWindow(int n, int n2, String string, long l, GpuBackend gpuBackend) throws BackendCreationException {
        long l2;
        GLFWErrorCapture gLFWErrorCapture = new GLFWErrorCapture();
        try (GLFWErrorScope gLFWErrorScope = new GLFWErrorScope((GLFWErrorCallbackI)gLFWErrorCapture);){
            gpuBackend.setWindowHints();
            GLFW.glfwWindowHint((int)131076, (int)0);
            long l3 = 0L;
            long l4 = l;
            String string2 = string;
            int n3 = n2;
            int n4 = n;
            l2 = Window.redirect$bhk000$sodium$wrapGlfwCreateWindow(n4, n3, string2, l4, l3);
            if (l2 == 0L) {
                gpuBackend.handleWindowCreationErrors(gLFWErrorCapture.firstError());
            }
        }
        for (GLFWErrorCapture.Error error : gLFWErrorCapture) {
            LOGGER.error("GLFW error collected during GL backend initialization: {}", (Object)error);
        }
        return l2;
    }

    public int getScreenHeight() {
        return this.height;
    }

    private static int allowedWindowMinSize(int n) {
        return Math.max(n, 1);
    }

    public int getGuiScale() {
        return this.guiScale;
    }

    public boolean isIconified() {
        return this.iconified;
    }

    public void selectCursor(CursorType cursorType) {
        CursorType cursorType2;
        CursorType cursorType3 = cursorType2 = this.allowCursorChanges ? cursorType : CursorType.DEFAULT;
        if (this.currentCursor != cursorType2) {
            this.currentCursor = cursorType2;
            cursorType2.select(this);
        }
    }

    private void refreshFramebufferSize() {
        int[] nArray = new int[1];
        int[] nArray2 = new int[1];
        GLFW.glfwGetFramebufferSize((long)this.handle, (int[])nArray, (int[])nArray2);
        nArray2[0] = this.isSoftScreen() ? nArray2[0] - 1 : nArray2[0];
        this.framebufferWidth = nArray[0] > 0 ? nArray[0] : 1;
        this.framebufferHeight = nArray2[0] > 0 ? nArray2[0] : 1;
    }

    private void onFramebufferResize(long l, int n, int n2) {
        int n3;
        if (l != this.handle) {
            return;
        }
        int n4 = this.getWidth();
        int n5 = this.getHeight();
        if (n == 0 || n2 == 0) {
            this.minimized = true;
            return;
        }
        int n6 = n3 = this.isSoftScreen() ? n2 - 1 : n2;
        if (n == n4 && n3 == n5 && !this.minimized) {
            return;
        }
        this.minimized = false;
        this.framebufferWidth = n;
        this.framebufferHeight = n3;
        try {
            this.eventHandler.framebufferSizeChanged();
        }
        catch (Exception exception) {
            CrashReport crashReport = CrashReport.forThrowable((Throwable)exception, (String)"Window resize");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Window Dimensions");
            crashReportCategory.setDetail("Old", (Object)(n4 + "x" + n5));
            crashReportCategory.setDetail("New", (Object)(n + "x" + n2));
            throw new ReportedException(crashReport);
        }
    }

    private static void bootCrash(int n, long l) {
        String string = "GLFW error " + n + ": " + MemoryUtil.memUTF8((long)l);
        MessageBox.error((String)(string + ".\n\nPlease make sure you have up-to-date drivers (see aka.ms/mcdriver for instructions)."));
        throw new WindowInitFailed(string);
    }

    private void onResize(long l, int n, int n2) {
        this.width = n;
        this.height = n2;
    }

    private void onFocus(long l, boolean bl) {
        if (l == this.handle) {
            this.focused = bl;
        }
    }

    private void onIconify(long l, boolean bl) {
        this.iconified = bl;
        b b2 = new b(false);
        _P.f().K(bl);
        if (b2.a()) {
            return;
        }
    }

    
    private long wrapOperation$bhk000$sodium$wrapGlfwCreateWindowForge(IntSupplier intSupplier, IntSupplier intSupplier2, Supplier supplier, LongSupplier longSupplier, Operation operation) {
        boolean bl;
        boolean bl2 = bl = !PlatformRuntimeInformation.getInstance().platformHasEarlyLoadingScreen();
        if (bl) {
            NvidiaWorkarounds.applyEnvironmentChanges();
            AmdWorkarounds.applyEnvironmentChanges();
        }
        try {
            long l = (Long)operation.call(new Object[]{intSupplier, intSupplier2, supplier, longSupplier});
            return l;
        }
        finally {
            if (bl) {
                NvidiaWorkarounds.undoEnvironmentChanges();
                AmdWorkarounds.undoEnvironmentChanges();
            }
        }
    }

    
    private static long redirect$bhk000$sodium$wrapGlfwCreateWindow(int n, int n2, CharSequence charSequence, long l, long l2) {
        long l3;
        NvidiaWorkarounds.applyEnvironmentChanges();
        AmdWorkarounds.applyEnvironmentChanges();
        try {
            l3 = GLFW.glfwCreateWindow((int)n, (int)n2, (CharSequence)charSequence, (long)l, (long)l2);
        }
        finally {
            NvidiaWorkarounds.undoEnvironmentChanges();
            AmdWorkarounds.undoEnvironmentChanges();
        }
        return l3;
    }

    public void setWindowCloseCallback(Runnable runnable) {
        GLFWWindowCloseCallback gLFWWindowCloseCallback = GLFW.glfwSetWindowCloseCallback((long)this.handle, l -> runnable.run());
        if (gLFWWindowCloseCallback != null) {
            gLFWWindowCloseCallback.free();
        }
    }

    public void toggleFullScreen() {
        this.fullscreen = !this.fullscreen;
    }

    public void setDefaultErrorCallback() {
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback((GLFWErrorCallbackI)this.defaultErrorCallback);
        if (gLFWErrorCallback != null) {
            gLFWErrorCallback.free();
        }
    }

    public void setWindowed(int n, int n2) {
        this.windowedWidth = Window.allowedWindowMinSize(n);
        this.windowedHeight = Window.allowedWindowMinSize(n2);
        this.fullscreen = false;
        this.setMode();
    }

    public void updateRawMouseInput(boolean bl) {
        InputConstants.updateRawMouseInput((Window)this, (boolean)bl);
    }

    public void setErrorSection(String string) {
        this.errorSection = string;
    }

    public void setAllowCursorChanges(boolean bl) {
        this.allowCursorChanges = bl;
    }

    public int getGuiScaledWidth() {
        return this.guiScaledWidth;
    }

    public boolean shouldClose() {
        return GLX._shouldClose((Window)this);
    }

    public boolean isMinimized() {
        return this.minimized;
    }

    public void updateFullscreenIfChanged() {
        if (this.fullscreen != this.actuallyFullscreen) {
            this.actuallyFullscreen = this.fullscreen;
            try {
                this.setMode();
                this.eventHandler.framebufferSizeChanged();
            }
            catch (Exception exception) {
                LOGGER.error("Couldn't toggle fullscreen", (Throwable)exception);
            }
        }
    }

    public int calculateScale(int n, boolean bl) {
        int n2;
        for (n2 = 1; n2 != n && n2 < this.framebufferWidth && n2 < this.framebufferHeight && this.framebufferWidth / (n2 + 1) >= 320 && this.framebufferHeight / (n2 + 1) >= 240; ++n2) {
        }
        if (bl && n2 % 2 != 0) {
            ++n2;
        }
        return n2;
    }

    public void setGuiScale(int n) {
        this.guiScale = n;
        double d = n;
        int n2 = (int)((double)this.framebufferWidth / d);
        this.guiScaledWidth = (double)this.framebufferWidth / d > (double)n2 ? n2 + 1 : n2;
        int n3 = (int)((double)this.framebufferHeight / d);
        this.guiScaledHeight = (double)this.framebufferHeight / d > (double)n3 ? n3 + 1 : n3;
        b b2 = new b(false);
        G6.Q();
        if (b2.a()) {
            return;
        }
    }

    public int getGuiScaledHeight() {
        return this.guiScaledHeight;
    }

    public boolean isFocused() {
        return this.focused;
    }

    private void onMove(long l, int n, int n2) {
        this.x = n;
        this.y = n2;
    }

    public int getWidth() {
        return this.framebufferWidth;
    }

    public int getHeight() {
        return this.framebufferHeight;
    }

    private void onEnter(long l, boolean bl) {
        if (bl) {
            this.eventHandler.cursorEntered();
        }
    }

    public void setWidth(int n) {
        this.framebufferWidth = n;
        b b2 = new b(false);
        G6.Q();
        if (b2.a()) {
            return;
        }
    }

    public void setHeight(int n) {
        this.framebufferHeight = n;
        b b2 = new b(false);
        G6.Q();
        if (b2.a()) {
            return;
        }
    }

    public void setIcon(PackResources packResources, IconSet iconSet) throws IOException {
        int n = GLX.getGlfwPlatform();
        switch (n) {
            case 393217:
            case 393220: {
                List list = iconSet.getStandardIcons(packResources);
                ArrayList<ByteBuffer> arrayList = new ArrayList<ByteBuffer>(list.size());
                try (MemoryStack memoryStack = MemoryStack.stackPush();){
                    GLFWImage.Buffer buffer = GLFWImage.malloc((int)list.size(), (MemoryStack)memoryStack);
                    for (int i = 0; i < list.size(); ++i) {
                        try (NativeImage nativeImage = NativeImage.read((InputStream)((InputStream)((IoSupplier)list.get(i)).get()));){
                            ByteBuffer byteBuffer = MemoryUtil.memAlloc((int)(nativeImage.getWidth() * nativeImage.getHeight() * 4));
                            arrayList.add(byteBuffer);
                            byteBuffer.asIntBuffer().put(nativeImage.getPixelsABGR());
                            buffer.position(i);
                            buffer.width(nativeImage.getWidth());
                            buffer.height(nativeImage.getHeight());
                            buffer.pixels(byteBuffer);
                            continue;
                        }
                    }
                    GLFW.glfwSetWindowIcon((long)this.handle, (GLFWImage.Buffer)((GLFWImage.Buffer)buffer.position(0)));
                    break;
                }
                finally {
                    arrayList.forEach(MemoryUtil::memFree);
                }
            }
            case 393218: {
                MacosUtil.loadIcon((IoSupplier)iconSet.getMacIcon(packResources));
                break;
            }
            case 393219:
            case 393221: {
                break;
            }
            default: {
                LOGGER.warn("Not setting icon for unrecognized platform: {}", (Object)n);
            }
        }
    }

    public void setPreferredFullscreenVideoMode(Optional<VideoMode> optional) {
        boolean bl = !optional.equals(this.preferredFullscreenVideoMode);
        this.preferredFullscreenVideoMode = optional;
        if (bl) {
            this.dirty = true;
        }
    }

    public Optional<VideoMode> getPreferredFullscreenVideoMode() {
        return this.preferredFullscreenVideoMode;
    }
}
