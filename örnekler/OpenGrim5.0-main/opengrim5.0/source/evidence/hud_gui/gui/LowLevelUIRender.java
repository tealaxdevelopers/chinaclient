 














package grim.gui;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public abstract class LowLevelUIRender {

     
    private @Nullable LowLevelUIRender t;

     
    private @Nullable UISceneWrapperAround X;

     
    private final List<LowLevelUIRender> e;

     
    private final List<IA> w;

     
    private final List<LowLevelUIRender> A;

     
    private boolean z;
    private boolean r;
    private float m;
    private float S;
    private boolean b;
    private int l;

     
    private @Nullable LowLevelUIRender G;

     
    private final Pk U;
    private final EJ d;
    private final CJ2 j;
    private final C0 I;

     
    public final fL q;
    public final fL g;
    public final fL i;
    public final fL Hw;
    public final fL V;
    public final fL H;
    public final fL p;
    public final fL Y;

     
    public final M8 O;

     
    private @Nullable y3 v;

     
    private CNC HX;
    private CNC h;
    private CJE s;
    private @Nullable Object L;

     
    private float HT;
    private float R;
    private float J;
    private float c;
    private float n;
    private float y;
    private float T;

     
    private boolean E;
    private boolean o;
    private float Hb;
    private float M;
    private float B;
    private float W;
    private float f;
    private float a;
    private float K;
    private float P;
    private boolean D;
    private boolean GUIWindowLayerContainer;
    private boolean k;
    private boolean Z;
    private boolean u;
    private float C;

     
    @Nullable LowLevelUIRender Q;
    @Nullable LowLevelUIRender F;

     
    boolean N;

    public LowLevelUIRender() {
        this.e = new ArrayList<LowLevelUIRender>(0);
        this.w = new ArrayList<IA>(0);
        this.A = new ArrayList<LowLevelUIRender>(0);
        this.m = 1.0f;
        this.S = 1.0f;
        this.U = new Pk(this);
        this.d = new EJ();
        this.j = new CJ2(this);
        this.I = new C0(this);
        this.q = new fL();
        this.g = new fL();
        this.i = new fL();
        this.Hw = new fL();
        this.V = new fL();
        this.H = new fL();
        this.p = new fL();
        this.Y = new fL();
        this.O = new M8(this, this, false, null);
        this.T = Float.NaN;
        this.Hb = Float.NaN;
        this.M = Float.NaN;
        this.B = Float.NaN;
        this.W = Float.NaN;
        this.f = Float.NaN;
        this.a = Float.NaN;
        this.K = Float.NaN;
        this.P = Float.NaN;
    }

     
    public @Nullable LowLevelUIRender Q() {
        return this.t;
    }

     
    public int x() {
        return this.e.size();
    }

     
    public LowLevelUIRender K(int n) {
        this.l = n;
        return this;
    }

     
    public void m(LowLevelUIRender oB) {
        this.m(oB, this.e.size());
    }

     
    public void v(int n, LowLevelUIRender oB) {
        this.A.remove(oB);
        this.e.add(n, oB);
        oB.t = this;
        oB.X = this.X;
    }

     
    public LowLevelUIRender l(int n) {
        return this.e.get(n);
    }

     
    public int O() {
        return this.e.size();
    }

     
    public LowLevelUIRender j(int n) {
        LowLevelUIRender child = this.e.remove(n);
        child.t = null;
        return child;
    }

     


    public boolean isEmpty() {
        return this.e.isEmpty();
    }

     
    public void m(LowLevelUIRender oB, int n) {
        if (!this.A.remove(oB)) {
            throw new IllegalArgumentException();
        }
        this.v(n, oB);
    }

     
    public void v(LowLevelUIRender oB) {
        if (!this.A.remove(oB)) {
            throw new IllegalArgumentException();
        }
        this.e.remove(oB);
        oB.t = null;
        oB.z = true;
    }

     
    public final float e() {
        float total = 0.0f;
        for (LowLevelUIRender node = this; node != null; node = node.t) {
            total += node.R + node.HT + node.n + node.y;
        }
        return total;
    }

     
    public final float G() {
        float total = 0.0f;
        for (LowLevelUIRender node = this; node != null; node = node.t) {
            total += node.m + node.c + node.J + node.T;
        }
        return total;
    }

     
    public final float m2() {
        return this.R;
    }

     
    public final void x(boolean bl) {
        this.N = bl;
    }

    final boolean x(Object[] objectArray) {
        return this.N;
    }

     
    public final boolean z() {
        return this.z;
    }

     
    public final void n(float f2) {
        this.m = f2;
    }

     
    public void n(LowLevelUIRender child, float offset) {
        int index = this.e.indexOf(child);
        if (index < 0) {
            return;
        }
        this.e.remove(index);
        int target = Math.max(0, Math.min(this.e.size(), (int)offset));
        this.e.add(target, child);
        child.t = this;
        child.X = this.X;
    }

     
    public final @Nullable LowLevelUIRender l() {
        return this.t;
    }

     
    void l(LowLevelUIRender node) {
        node.N = true;
    }

     
    protected boolean v(float x, float y) {
        return this.z;
    }

     
    public LowLevelUIRender V(int n) {
        return this.e.get(n);
    }

    public void l(int n, int n2) {
        this.l = n;
        this.b = n2 != 0;
    }

    final void l(Object[] local1_1) {
    }

    protected void v(boolean bl) {
        this.z = bl;
    }

     
    public boolean d() {
        return this.b;
    }

     
    public int S() {
        return this.l;
    }

    public IA z(int n) {
        return this.w.get(n);
    }

    public void F(IA iA) {
        this.w.add(iA);
    }

    public void h(IA iA) {
        this.w.remove(iA);
    }

    public void q(IA iA) {
        this.w.clear();
    }

    public void u(IA iA) {
        this.w.add(0, iA);
    }

    public CNC U() {
        return this.HX;
    }

    public void j(CNC cNC) {
        this.HX = cNC;
    }

    public CNC g() {
        return this.h;
    }

    public void S(CNC cNC) {
        this.h = cNC;
    }

    public CJE t() {
        return this.s;
    }

    public final void H(float f2) {
        this.m = f2;
    }

    public void O(CJE cJE) {
        this.s = cJE;
    }

     
    public float j() {
        return this.HT;
    }

     
    public float a() {
        return this.c;
    }

     
    public float P() {
        return this.R;
    }

     
    public float s() {
        return this.m;
    }

     
    public final float i() {
        return this.S;
    }

     
    public boolean N() {
        return this.E;
    }

    public final Pk k() {
        return this.U;
    }
}

 




