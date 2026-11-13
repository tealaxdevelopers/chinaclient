 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class UISceneRootRender
extends LowLevelUIRender {

     
    public static final int Cc = 4096;

     
    public static final float CP = 0.3f;

     
    private final Et CM;
    private final CFA C3;
    private KM CR;
    private long Cz;
    private boolean CU;
    private long Cr;
    private long[] CH;

    public UISceneRootRender() {
        this.CM = new Et();
        this.C3 = new CFA();
        this.CR = new KM();
        this.Cr = 0L;
        this.CH = new long[16];
    }

     
    public KM layoutEngine() {
        return this.CR;
    }

    public void w(KM kM) {
        this.CR = kM;
    }

     
    public boolean B() {
        return this.CU;
    }

    public void G(boolean bl) {
        if (bl != this.CU) {
            this.CU = bl;
            this.l(this);
        }
    }

     
    public void a(long l) {
        if (l < 0L) {
            throw new IllegalArgumentException("revision < 0");
        }
        this.Cr = l;
    }

     
    public void E(LowLevelUIRender oB, int n) {
        this.m(oB, n);
    }

     
    public void a(LowLevelUIRender oB, float f) {
        this.n(oB, f);
    }

    public void D(LowLevelUIRender oB, float f) {
        this.n(oB, f);
    }

     
    public void T(LowLevelUIRender oB, boolean bl) {
        oB.v(bl);
    }

    public void k(LowLevelUIRender oB, boolean bl) {
        oB.x(bl);
    }

     
    public void Y() {
        this.I(0.0f, 0.0f, this.e(), this.G());
    }

     
    public void L(LowLevelUIRender oB, double d, double d2, double d3) {
        this.m(oB, (int)d);
    }

    public void N(LowLevelUIRender oB, double d, double d2, double d3) {
        this.v(oB);
    }

    public void X(LowLevelUIRender oB, boolean bl) {
        oB.v(bl);
    }

    public void f(TK tK) {
    }

     
    public @Nullable LowLevelUIRender Q(float x, float y) {
        return this.v(x, y) ? this : null;
    }

     
    protected void I(float x, float y, float width, float height) {
        this.Y();
    }

    private void G(Object[] local1_1) {
    }

    private boolean v(Object[] objectArray) {
        return false;
    }

    private static void qStatic(Object[] var0) {
    }

    private static void n(Object[] var0) {
    }

    private static long t(Object[] objectArray) {
        return 0L;
    }

    private static boolean i(Object[] objectArray) {
        return false;
    }

     

    private ln qLayout(Object[] local1_1) {
        return null;
    }

    private @Nullable ln Q(Object[] objectArray) {
        return null;
    }
}

 




