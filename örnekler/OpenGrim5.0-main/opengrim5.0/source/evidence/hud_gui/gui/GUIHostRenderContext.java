 














package grim.gui;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

public class GUIHostRenderContext {

     
    private final Tz p;

     
    private final TO Z;

     
    private final E6 f;

     
    private @Nullable U_ j;

     
    private @Nullable cg a;

     
    private @Nullable Po q;

     
    private final List<Runnable> J = new ArrayList<Runnable>();

     
    private final List<NS> x = new ArrayList<NS>();

    public GUIHostRenderContext(Tz tz, TO tO, E6 e6) {
        this.p = Objects.requireNonNull(tz);
        this.Z = Objects.requireNonNull(tO);
        this.f = Objects.requireNonNull(e6);
    }

    public GUIHostRenderContext(tl tl2, TO tO, E6 e6) {
        this(new Tz(tl2), tO, e6);
    }

     
    public void L(long l) {
        this.T();
    }

     
    public void S(NS nS) {
        this.x.add(nS);
    }

     
    public void f(BV bV) {
        this.x.removeIf(listener -> listener.k() == bV);
    }

     
    public List<NS> U() {
        return this.x;
    }

     
    public void Z(Runnable runnable) {
        this.J.add(runnable);
    }

     
    public void k(boolean bl) {
        for (Runnable runnable : this.J) {
            runnable.run();
        }
        this.J.clear();
    }

     
    public A1 K() {
        return this.p.k();
    }

     
    public cg S() {
        return (cg)this.a;
    }

     
    public Po a() {
        return this.q;
    }

     
    public void T() {
        for (NS listener : this.x) {
            listener.T();
        }
    }

     
    public U_ h() {
        return this.j;
    }

    private static   boolean lambda$unhosted$0(int n, BV bV, byte by, int n2, NS nS) {
        return false;
    }

    public static void w(String[] stringArray) {
        
    }

    public static String[] M() {
        return null;
    }
}

 




