package ravex.utility.nativelib;

public class NativeLibrary {
    private final String name;
    private boolean loaded = false;

    private NativeLibrary(String name) {
        this.name = name;
    }

    public static NativeLibrary of(String name) {
        return new NativeLibrary(name);
    }

    public void load() {
        if (loaded) return;
        NativeLoader.load();
        loaded = NativeLoader.loadLibrary(name);
    }

    public boolean isLoaded() {
        return loaded;
    }

    public String getName() {
        return name;
    }
}
