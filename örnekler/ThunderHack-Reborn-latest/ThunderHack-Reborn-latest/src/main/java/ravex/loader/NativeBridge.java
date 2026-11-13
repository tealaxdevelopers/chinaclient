package ravex.loader;

import ravex.utility.nativelib.NativeLoader;

import java.io.*;

public class NativeBridge {
    private static boolean loaded = false;
    private static String loadError;

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    private static String getLibName() {
        return isWindows() ? "ravex_loader.dll" : "libravex_loader.so";
    }

    static {
        try {
            System.loadLibrary("ravex_loader");
            loaded = true;
        } catch (UnsatisfiedLinkError e) {
            loadError = e.getMessage();
        }
    }

    public static synchronized boolean load() {
        if (loaded) return true;
        try {
            NativeLoader.load();
            if (NativeLoader.loadLibrary("ravex_loader")) {
                loaded = true;
                loadError = null;
                return true;
            }
        } catch (Throwable e) {
            loadError = e.getMessage();
        }
        return loaded;
    }

    public static boolean isLoaded() { return loaded; }
    public static String getLoadError() { return loadError; }

    public static native String runChecks();
    public static native String optimize();
    public static native int trimMemory();
    public static native int setHighPriority();
    public static native String getSystemInfo();
    public static native int getScore();
}
