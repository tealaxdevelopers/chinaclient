 














package grim.gui;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class HUDUIElementGroup {

     
    static final int z = 64;

     
    private final List<lN> R = new ArrayList<lN>();

     
    private @Nullable LowLevelUIRender Q;

     
    private boolean P;

     
    private int d;

    static @Nullable f U(Object[] objectArray) {
        return null;
    }

    static boolean L(Object[] objectArray) {
        return false;
    }

    static boolean N(Object[] objectArray) {
        return false;
    }

     
    void c(lN element) {
        if (this.R.size() < z) {
            this.R.add(element);
        }
    }

     
    void o(lN element) {
        this.R.remove(element);
    }

     
    List<lN> s() {
        return this.R;
    }

     
    @Nullable LowLevelUIRender q() {
        return this.Q;
    }

     
    void z(LowLevelUIRender node) {
        this.Q = node;
    }

     
    boolean P() {
        return this.P;
    }

    void B(boolean bl) {
        this.P = bl;
    }

     
    void v() {
        this.R.clear();
    }
}

 




