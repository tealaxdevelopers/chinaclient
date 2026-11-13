 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class InternalClientGUIScreen
implements lK {

     
    public static final float O = 40.0f;

     
    private static final vQ q = null;

     
    private final GUIHostRenderContext V;

     
    private final BV R;

     
    private final ZZ D;

     
    private final nQ E;

     
    private final vG i;

     
    private final LayoutRectangleAnchorModel B;

     
    private final @Nullable GUIDrawRenderEvent s;

     
    private @Nullable GUIDrawRenderEvent G;

     
    private @Nullable GUIWindowLayerContainer d;

     
    private @Nullable O x;

     
    private int g;

     
    private final ZE o;

     
    private final vb C;

     
    private static final String c = "gui";

    public InternalClientGUIScreen(GUIHostRenderContext gF2, UISceneWrapperAround cJ2, float f, float f2) {
        this(gF2, null, cJ2, f, f2);
    }

    public InternalClientGUIScreen(GUIHostRenderContext gF2, @Nullable GUIDrawRenderEvent pe, UISceneWrapperAround cJ2, float f, float f2) {
        this.D = new ZZ();
        this.E = ia.N().J();
        this.i = new vG(this.E);
        this.g = -1;
        this.o = new ZE();
        this.C = new vb(this.o.s(0.0f));

        this.V = gF2;
        this.s = pe;

        this.R = pe == null ? new BV(gF2.a()) : new BV(gF2.a(), pe);
        this.R.o(Q.R, cJ2);
        this.R.B().L(new R());

        this.B = new LayoutRectangleAnchorModel(f, f2);
    }

    public ZZ A() {
        return this.D;
    }

     
    public InternalClientGUIScreen K(GUIWindowLayerContainer hO, O o) {
        this.d = hO;
        this.x = o;
        return this;
    }

     
    public boolean t() {
        return this.g >= 0;
    }

     
    public void T() {
        this.C.p(this.a());
        this.g = -1;
        if (this.d != null) {
            this.d.B(true);
        }
    }

     
    public void P1() {
        _P.N().h();
        this.A1();
    }

     
    public void A1() {
        if (this.d != null) {
            this.I(new Object[0]);
        }
        if (this.g < 0) {
            this.g = 40;
            if (this.d != null) {
                this.d.B(false);
            }
        }
    }

    public BV K() {
        return this.R;
    }

     
    public void R() {
        if (this.s == null && this.G == null) {
            this.G = this.V.h().e(ka.k);
        }
        if (this.s == null && this.G != null && this.G.r()) {
            this.R.Y(this.G);
        }

        this.i.s(true);
        this.V.S(new NS(c, this.R, this::L));
    }

     
    public void Q() {
        long now = System.nanoTime();

        this.g = -1;

        if (this.d != null) {
            this.d.B(false);
        }

        this.i.s(false);
        this.R.B().T(null, now);
        this.R.B().f(now);

        if (this.G != null) {
            this.G.G();
        }

        this.V.f(this.R);
    }

     
    public void k(_F _F2) {
        this.D.h(this.E.z(), this.E.o(), this.E.s(), this.E.T(), this.L());
        this.R.J(this.D.U(), this.D.Q());
        this.i.b(this.R, this.D);
        this.V.S().T(_F2, this.R, this.q());

        if (this.g >= 0) {
            ++this.g;

            if (this.x != null && !this.x.L()) {
                this.g = 40;
                this.I(new Object[0]);
            }
        }
    }

     
    public boolean c(TT tT) {
        fS key = tT.oc();

        if (this.t()) {
            return true;
        }
        if (key == fS.NONE || key.i()) {
            return false;
        }
        return this.R.B().Z(key, tT.Po(), false, System.nanoTime());
    }

     
    public boolean m(TT tT) {
        fS key = tT.oc();

        if (key == fS.NONE || key.i()) {
            return false;
        }
        if (this.t()) {
            return true;
        }
        return this.R.B().f(key, tT.Po(), System.nanoTime());
    }

     
    public boolean v(QM qM) {
        fS button = T(qM);

        if (this.t()) {
            return true;
        }
        if (!button.i()) {
            return false;
        }
        return this.R.B().P(button, (float)qM.ET(), (float)qM.EF(), System.nanoTime());
    }

     
    public boolean A(QM qM) {
        fS button = T(qM);

        if (!button.i()) {
            return false;
        }
        if (this.t()) {
            return true;
        }
        return this.R.B().F(button, (float)qM.ET(), (float)qM.EF(), System.nanoTime());
    }

     
    public boolean X(QM qM) {
        return this.R.B().a((float)qM.ET(), (float)qM.EF(), System.nanoTime());
    }

     
    public boolean J(QM qM) {
        if (this.t()) {
            return true;
        }
        return this.R.B().I(0.0f, (float)(-qM.Es()) * O,
                (float)qM.ET(), (float)qM.EF(), System.nanoTime());
    }

     
    public boolean o(int n) {
        if (!Character.isValidCodePoint(n)) {
            return false;
        }
        if (this.t()) {
            return true;
        }
        return this.R.B().w(n, System.nanoTime());
    }

     
    public boolean G(@Nullable Wj wj) {
        if (this.t()) {
            return true;
        }
        return this.R.B().T(wj, System.nanoTime());
    }

     
    public boolean F() {
        CJ2 node = this.R.m().g();

        return node != null
                && node == node.Q().a()
                && node.Q() instanceof I_;
    }

     
    private static fS T(Object[] objectArray) {
        return T((QM)objectArray[1]);
    }

    private static fS T(QM qM) {
        aW button = qM.dU();
        return button == null ? fS.NONE : fS.O(button.w());
    }

    protected LayoutRectangleAnchorModel r() {
        return this.B;
    }

     
    public void U() {
    }

     
    public boolean Q(QM qM) {
        return false;
    }

     




    public double L() {
        double base = this.C.D(this.a(), (t)q);

        LayoutRectangleAnchorModel rect = this.r();
        if (rect == null || rect.R <= 0.0f || rect.b <= 0.0f) {
            return base;
        }

        nW window = G6.L();
        double fit = Math.min(window.sY() / rect.R, window.s8() / rect.b);

        if (!Double.isFinite(fit)) {
            return base;
        }
        return wK.o(fit, 0.25, base);
    }

    protected LB q() {
        return LB.g;
    }

    public C0B y() {
        return G6.f(this.L());
    }

    public nW P() {
        return G6.z(this.E.s(), this.E.T(), this.L());
    }

     
    protected int E() {
        MO renderer = _P.L();
        return renderer == null ? 70 : renderer.J();
    }

     



    protected void m() {
        if (this.F()) {
            for (fS key : yt.j) {
                ia.N().z().l(key, Wh.U(ia.N().z().s(key)));
            }
        }
    }

    private float a(Object[] objectArray) {
        return this.a();
    }

     
    private float a() {
        return (float)this.E() / 100.0f;
    }

     
    private void I(Object[] objectArray) {
        ia.N().g().V(this);
    }
}

 




