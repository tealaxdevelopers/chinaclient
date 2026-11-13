 

















package grim.mixins;

import a.G6;
import a.Y3;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.GLFWErrorCapture;
import com.mojang.blaze3d.GLFWErrorScope;
import com.mojang.blaze3d.systems.BackendCreationException;
import com.mojang.blaze3d.systems.GpuBackend;
import com.mojang.blaze3d.systems.RenderSystem;
import grim.mixin.Mixin;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.amd.AmdWorkarounds;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.nvidia.NvidiaWorkarounds;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;

@Mixin(target = "com.mojang.blaze3d.platform.Window")
public abstract class WindowMixin {
    
    
    
    private long wrapGlfwCreateWindowForge(IntSupplier intSupplier, IntSupplier intSupplier2, Supplier supplier, LongSupplier longSupplier, Operation operation) {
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

    
    
    private static long redirectWrapGlfwCreateWindow(int n, int n2, CharSequence charSequence, long l, long l2) {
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

    
    
    public void close() {
        CancellableEvent event = new CancellableEvent(false);
        new Y3().R();
        RenderSystem.assertOnRenderThread();
        Callbacks.glfwFreeCallbacks((long)this.handle);
        GLFW.glfwSetErrorCallback(null);
        this.defaultErrorCallback.close();
        GLFW.glfwDestroyWindow((long)this.handle);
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
            l2 = Window.redirectWrapGlfwCreateWindow(n4, n3, string2, l4, l3);
            if (l2 == 0L) {
                gpuBackend.handleWindowCreationErrors(gLFWErrorCapture.firstError());
            }
        }
        for (GLFWErrorCapture.Error error : gLFWErrorCapture) {
            LOGGER.error("GLFW error collected during GL backend initialization: {}", (Object)error);
        }
        return l2;
    }

    
    private void onIconify(long l, boolean bl) {
        this.iconified = bl;
        CancellableEvent event = new CancellableEvent(false);
        GrimBridge.f().K(bl);
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void setGuiScale(int n) {
        this.guiScale = n;
        double d = n;
        int n2 = (int)((double)this.framebufferWidth / d);
        this.guiScaledWidth = (double)this.framebufferWidth / d > (double)n2 ? n2 + 1 : n2;
        int n3 = (int)((double)this.framebufferHeight / d);
        this.guiScaledHeight = (double)this.framebufferHeight / d > (double)n3 ? n3 + 1 : n3;
        CancellableEvent event = new CancellableEvent(false);
        G6.Q();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void setWidth(int n) {
        this.framebufferWidth = n;
        CancellableEvent event = new CancellableEvent(false);
        G6.Q();
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void setHeight(int n) {
        this.framebufferHeight = n;
        CancellableEvent event = new CancellableEvent(false);
        G6.Q();
        if (event.isCancelled()) {
            return;
        }
    }

}
