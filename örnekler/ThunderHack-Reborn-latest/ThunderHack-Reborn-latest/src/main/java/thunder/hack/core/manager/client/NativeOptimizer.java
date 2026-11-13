package thunder.hack.core.manager.client;

import org.jetbrains.annotations.Nullable;
import ravex.loader.NativeBridge;
import ravex.manager.NativeManager;

import java.io.*;

public class NativeOptimizer {
    private static boolean loaded = false;
    private static boolean thLoaded = false;
    private static String loadError = null;

    static {
        NativeManager.INSTANCE.check();
        NativeBridge.load();
        loaded = NativeManager.INSTANCE.isNativeAvailable() || NativeBridge.isLoaded();
        thLoaded = loadThunderhackNative();
        if (!loaded) {
            loadError = "RaveX native library loading failed";
        }
    }

    private static boolean loadThunderhackNative() {
        try {
            String name = System.getProperty("os.name").toLowerCase().contains("win")
                ? "thunderhack_optimizer.dll"
                : "libthunderhack_optimizer.so";
            String path = "/assets/thunderhack/natives/" + name;

            File cacheDir = new File("thunderhack_natives");
            if (!cacheDir.exists()) cacheDir.mkdirs();

            File cached = new File(cacheDir, name);
            if (!cached.exists() || cached.length() == 0) {
                try (InputStream in = NativeOptimizer.class.getResourceAsStream(path)) {
                    if (in == null) return false;
                    try (FileOutputStream out = new FileOutputStream(cached)) {
                        byte[] buf = new byte[8192];
                        int r;
                        while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
                    }
                    cached.setExecutable(true);
                }
            }

            System.load(cached.getAbsolutePath());
            return true;
        } catch (Throwable t) {
            System.err.println("[NativeOptimizer] Failed to load libthunderhack_optimizer: " + t.getMessage());
            return false;
        }
    }

    public static boolean isLoaded() { return loaded && thLoaded; }
    public static boolean isRavexLoaded() { return loaded; }
    public static boolean isThunderhackNativeLoaded() { return thLoaded; }
    public static @Nullable String getLoadError() { return loadError; }

    public static @Nullable String runChecks() {
        if (!NativeBridge.isLoaded()) return null;
        try { return NativeBridge.runChecks(); } catch (Throwable t) { return null; }
    }

    public static int getScore() {
        if (!NativeBridge.isLoaded()) return 0;
        try { return NativeBridge.getScore(); } catch (Throwable t) { return 0; }
    }

    public static @Nullable String getSystemInfo() {
        if (!NativeBridge.isLoaded()) return null;
        try { return NativeBridge.getSystemInfo(); } catch (Throwable t) { return null; }
    }

    public static int trimMemory() {
        if (!NativeBridge.isLoaded()) return 0;
        try { return NativeBridge.trimMemory(); } catch (Throwable t) { return 0; }
    }

    public static int setHighPriority() {
        if (!NativeBridge.isLoaded()) return 0;
        try { return NativeBridge.setHighPriority(); } catch (Throwable t) { return 0; }
    }

    public static int optimize() {
        if (!NativeBridge.isLoaded()) return 0;
        try {
            String result = NativeBridge.optimize();
            return result != null ? 1 : 0;
        } catch (Throwable t) { return 0; }
    }

    public static native int nativeTrimMemory();
    public static native int nativeSetHighPriority();
    public static native long nativeGetFreeMemory();
    public static native @Nullable String nativeGetSystemInfo();
    public static native int nativeOptimize();

    public static native int nativeSetThreadAffinity();
    public static native int nativeSetTimerResolution();
    public static native int nativePreventPowerThrottling();

    public static native int nativeSetMemoryPriority();
    public static native int nativeEnableLowFragmentationHeap();
    public static native int nativeTrimWorkingSet();
    public static native int nativeCompactHeap();

    public static native int nativeDisableNagle();

    public static native int nativeClearSystemCaches();

    public static native int nativeFullOptimize();
    public static native @Nullable String nativeGetDetailedSystemInfo();
}
