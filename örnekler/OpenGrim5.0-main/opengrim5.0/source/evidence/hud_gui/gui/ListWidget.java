 














package grim.gui;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.ToIntFunction;
import org.jspecify.annotations.Nullable;

public final class ListWidget<T>
extends BaseGUILayoutWidget {

     
    private Object[] N;

     
    private long[] x;

     
    private long[] k;

     
    private int[] a;

     
    private int y;

     
    private long l;

     
    private int[] v;

     
    private final nV R;
    private final C0R L;

     
    private long A;

     
    private boolean f;

     
    private @Nullable IntConsumer q;

    ListWidget(GUIWidgetTreeRoot scene, int capacity) {
        super(scene);

        int size = Math.max(4, capacity);
        this.N = new Object[size];
        this.x = new long[size];
        this.k = new long[size];
        this.a = new int[size];
        this.R = new nV(size);
        this.L = new C0R(size);
    }

     
    public int K() {
        return this.y;
    }

     
    public boolean q() {
        if (this.y == 0) {
            return false;
        }
        return true;
    }

     
    @SuppressWarnings("unchecked")
    public T e(int n) {
        Objects.checkIndex(n, this.y);
        return (T)this.N[n];
    }

     
    public long o(int n) {
        Objects.checkIndex(n, this.y);
        return this.x[n];
    }

     
    public void a(T t) {
        l(this.y, t);
    }

     
    public void l(int n, T t) {
        Objects.requireNonNull(t);
        Objects.checkIndex(n, this.y + 1);

        if (this.y == this.N.length) {
            this.z(new Object[]{this.y * 2});
        }

        System.arraycopy(this.N, n, this.N, n + 1, this.y - n);
        this.N[n] = t;
        ++this.l;
        this.k[n] = 0L;
        ++this.y;
    }

     
    @SuppressWarnings("unchecked")
    public T A(int n) {
        Objects.checkIndex(n, this.y);

        T value = (T)this.N[n];
        System.arraycopy(this.N, n + 1, this.N, n, this.y - n - 1);
        this.N[--this.y] = null;
        ++this.l;
        return value;
    }

     
    public void H(int local1_1, int local2_2) {
        
    }

     
    public void o(int n, T t) {
        Objects.checkIndex(n, this.y);
        this.N[n] = Objects.requireNonNull(t);
        this.k[n] = 0L;
        ++this.l;
    }

     
    public void N(List<? extends T> list, ToIntFunction<? super T> key) {
        this.N(list, item -> key.applyAsInt(item));
    }

     
    public void c(List<? extends T> list, Function<? super T, ?> key) {
        this.y = 0;
        this.l = 0L;
        for (T item : list) {
            this.a(item);
        }
    }

    private void z(Object[] local1_1) {
        
    }

    private int q(Object[] objectArray) {
        return 0;
    }

    private static int V(Object[] objectArray) {
        return 0;
    }

    private static boolean d(Object[] objectArray) {
        return false;
    }

     
    public void v() {
        this.N = new Object[this.N.length];
        this.y = 0;
        this.l = 0L;
    }

    public void E(int n, long l) {
        this.x[n] = l;
    }

    public void f(IntConsumer intConsumer) {
        this.q = intConsumer;
    }

     
    public void f(int n) {
        this.A = n;
    }

     
    public boolean j() {
        return this.A >= (long)(this.y - this.w());
    }

     
    public int w() {
        return this.v.length;
    }

    public eU Z(int n) {
        return null;
    }

    public int l(int n) {
        return this.a[n];
    }

    public int C(int n) {
        return 0;
    }

    public long V(int n) {
        return this.x[n];
    }

    public @Nullable T k(int n) {
        return n >= 0 && n < this.y ? this.e(n) : null;
    }

    public long Y(int n) {
        return this.k[n];
    }

    public int W() {
        return this.y;
    }

    public long e2(int n) {
        return this.A;
    }

    public long A2(int n) {
        return this.k[n];
    }

    public T N(int n) {
        return this.e(n);
    }

    private void Y(Object[] objectArray) {
    }

    private void N(Object[] local1_1) {
    }

    private void o(Object[] objectArray) {
    }

    private void Q(Object[] objectArray) {
    }

    private void X(Object[] objectArray) {
    }

    private void J(Object[] objectArray) {
    }
}

 




