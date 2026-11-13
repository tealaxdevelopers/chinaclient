package ravex.manager;

import ravex.utility.nativelib.NativeLoader;

public class NativeManager {
    public static final NativeManager INSTANCE = new NativeManager();

    private boolean checked = false;
    private boolean nativeAvailable = false;

    public static native void nativeCheckNatives();

    private NativeManager() {
    }

    public synchronized void check() {
        if (checked) return;
        checked = true;

        try {
            NativeLoader.load();
            if (NativeLoader.isNativeAvailable()) {
                nativeCheckNatives();
                nativeAvailable = true;
                System.out.println("[NativeManager] Native checks passed");
            } else {
                System.err.println("[NativeManager] Native library not available");
            }
        } catch (Throwable t) {
            System.err.println("[NativeManager] Check failed: " + t.getMessage());
        }
    }

    public boolean isNativeAvailable() {
        return nativeAvailable;
    }
}
