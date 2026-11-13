 

















package a;

import org.jspecify.annotations.Nullable;

public abstract class UI<P extends cm>
extends xr
implements Zt {

     
    protected final bN V;

     
    private final int U;

     
    private int @Nullable [] g;

     
    private final De o;

     
    private final String K;

     
    private final ym<P> x;

     
    private boolean n;

     
    private boolean l;

     
    private @Nullable P h;

    protected UI(int n, De de, String string, ym<P> ym2) {
        this.V = new bN(this, "Size")
                .N(1.0)
                .j(50.0)
                .B(200.0)
                .F(100.0)
                .P("%");

        this.U = n;
        this.o = de;
        this.K = string;
        this.x = ym2;
    }

     
    public int J() {
        return this.U;
    }

     
    public int[] I() {
        if (this.g == null) {
            this.g = mf.E(this.U);
        }
        return this.g;
    }

     
    public De u() {
        return this.o;
    }

     
    public boolean p() {
        return this.n;
    }

    public void N(boolean bl) {
        this.n = bl;
    }

     
    public float z() {
        return this.V.O() / 100.0f;
    }

     
    protected static boolean v() {
        return !ia.N().J().G();
    }

     
    protected final @Nullable P b() {
        return this.h;
    }

     
    public void X() {
    }

     
    public String O() {
        return this.K;
    }

     
    public P c(Uj uj) {
        return (P)this.x.t(uj, this.U);
    }

     
    protected void J(oN oN2) {
    }

     
    protected abstract void g(P var1, @Nullable z1 var2, boolean var3);

     
    protected boolean A() {
        return false;
    }

     
    final void t(Object[] objectArray) {
        oN node = (oN)objectArray[0];
        P model = this.c(node.q().e().M());

        _P.U().t(node.q(), this.K, node.J(), model);
        this.h = model;

        this.J(node);
    }

     
    final void p(Object @Nullable [] objectArray) {
        P model = this.h;
        if (model == null) {
            return;
        }

        model.d(this.n, this.z());

        if (!this.n && !this.l && !this.A()) {
            return;
        }

        this.g(model, (z1)objectArray[0], (Boolean)objectArray[1]);
        this.l = this.n;
    }

    public static void q(String[] stringArray) {
        
    }

    public static String[] a() {
        return null;
    }
}

 




