 











package a;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class Uj {

     
    private final yT J;

     
    private final @Nullable Uj t;

     
    private final List<Vw> U = new ArrayList<Vw>();

     
    private final List<Uj> s = new ArrayList<Uj>(0);

     
    private final List<Runnable> e = new ArrayList<Runnable>(0);

     
    private boolean o;

    private static boolean n;

    public Uj(yT scene, @Nullable Uj parent) {
        this.J = scene;
        this.t = parent;
    }

    public HO u(boolean bl) {
        HO window = new HO(this.J, bl);
        this.U.add(window);
        return window;
    }

    public Lu d(int n) {
        Lu icon = new Lu(this.J, n);
        this.U.add(icon);
        return icon;
    }

    public L0 Y(float f) {
        L0 slider = new L0(this.J, f);
        this.U.add(slider);
        return slider;
    }

    public LA O(int n) {
        LA label = new LA(this.J, "", n);
        this.U.add(label);
        return label;
    }

    public <T> L2<T> w(T t) {
        L2<T> button = new L2<T>(this.J, t);
        this.U.add(button);
        return button;
    }

    public <T> LM<T> c(int n) {
        LM<T> list = new LM<T>(this.J, n);
        this.U.add(list);
        return list;
    }

    public <T> Lv<T> f(VR vR, T t) {
        Lv<T> dropdown = new Lv<T>(this.J, vR, t);
        this.U.add(dropdown);
        return dropdown;
    }

    public LE i(BooleanSupplier booleanSupplier, HQ... hQArray) {
        LE toggle = new LE(this.J, booleanSupplier, hQArray);
        this.U.add(toggle);
        return toggle;
    }

    public LP i(IntSupplier intSupplier, HQ... hQArray) {
        LP slider = new LP(this.J, intSupplier, hQArray);
        this.U.add(slider);
        return slider;
    }

    public LJ s(EQ eQ, HQ... hQArray) {
        LJ field = new LJ(this.J, eQ, hQArray);
        this.U.add(field);
        return field;
    }

    public <T> Lt<T> K(Supplier<T> supplier, HQ... hQArray) {
        Lt<T> label = new Lt<T>(this.J, supplier, hQArray);
        this.U.add(label);
        return label;
    }

    public VR a(Runnable runnable, HQ... hQArray) {
        VR button = new VR(this.J, this, runnable, hQArray, 0L);
        this.U.add(button);
        return button;
    }

    public VR g(VR vR, Runnable runnable, HQ... hQArray) {
        return vR;
    }

     
    public Uj M() {
        Uj child = new Uj(this.J, this);
        this.s.add(child);
        return child;
    }

    public void U(Runnable runnable) {
        this.e.add(runnable);
    }

    public void B(Runnable runnable) {
        this.e.add(runnable);
    }

     
    public void y() {
        for (Runnable runnable : this.e) {
            runnable.run();
        }
        for (Uj child : this.s) {
            child.y();
        }
    }

    public boolean z() {
        return this.o;
    }

    public static void x(boolean bl) {
        n = bl;
    }

    public static boolean e() {
        return n;
    }

    public static boolean n() {
        return !n;
    }
}

 




