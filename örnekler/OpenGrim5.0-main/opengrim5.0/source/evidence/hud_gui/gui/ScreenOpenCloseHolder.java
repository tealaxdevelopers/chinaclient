 














package grim.gui;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class ScreenOpenCloseHolder<T extends InternalClientGUIScreen> {

     
    private final Supplier<T> k;

     
    private @Nullable T V;

     
    private static boolean q;

    public ScreenOpenCloseHolder(Supplier<T> supplier) {
        this.k = supplier;
    }

     
    public T V() {
        if (this.V == null) {
            this.V = this.k.get();
        }
        return this.V;
    }

     
    public @Nullable T E() {
        T screen = this.V();
        return ia.N().g().i(screen) ? screen : null;
    }

     
    public void B() {
        this.V().P();
    }

    public static void O(boolean bl) {
        q = bl;
    }

    public static boolean N() {
        return q;
    }

    public static boolean w() {
        return !q;
    }
}

 




