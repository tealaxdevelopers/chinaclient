 
























package a;

import java.util.List;
import org.jspecify.annotations.Nullable;

public class IslandWidget
extends UI<cp> {

     
    public static final int e = 12;

     
    private static final long J = 500L;

     
    private final bu B;

     
    private final List<r3> q;

     
    private final aZ t;

     
    private volatile boolean H;

     
    private @Nullable qk w;

     
    private @Nullable r3 Y;

     
    private static String G;

    public IslandWidget() {
        super(1004, De.N5, "Island", (uj, n) -> new cp(uj, n, _P.K()));

        this.B = new bu(this, "Actives").K(true);

        r3[] elements = new r3[] {
                new rT(this.B),
                new rb(this.B),
                new rh(this.B),
                new rS(this.B),
                new rx(this.B),
                new rB(this.B),
                new r4(this.B),
                new rV(this.B),
                new rC(this.B),
                new rz(this.B),
                new rL(this.B),
                new ra(this.B)
        };

        this.q = List.of(elements);
        this.t = aZ.T();

        QO.f(this);
    }

     
    @Override
    protected void J(oN oN2) {
        this.w = oN2.J();
        _P.M().Z(() -> this.e());
    }

     
    public boolean M() {
        return this.p() && this.b() != null && this.Y instanceof rB && v();
    }

     
    public float P() {
        cp model = this.b();
        if (!this.p() || model == null || !v()) {
            return 0.0f;
        }
        return 14.0f + model.F.V().m() * this.z();
    }

     
    public void P(String string, boolean bl) {
        for (r3 element : this.q) {
            if (element instanceof rb row) {
                row.V(string, bl);
            }
        }
    }

    @Override
    protected void s(cp cp2, @Nullable z1 z12, boolean bl) {
        cp2.J(true);
    }

     





    private void e() {
        cp model = this.b();
        if (model == null) {
            return;
        }

        
        o();
        model.o.y(this.H ? od.Y : od.T);

        for (r3 element : this.q) {
            element.F(model);
        }

        
        
        
        
        
        r3 selected = null;
        r3 secondary = null;

        for (rR option : this.B.s()) {
            if (!(option instanceof r3)) {
                continue;
            }
            r3 element = (r3)option;
            if (!element.P()) {
                continue;
            }
            if (element.z()) {
                selected = element;
            } else if (element.A()) {
                secondary = element;
            }
        }

        this.Y = selected;

        for (r3 element : this.q) {
            if (selected != null) {
                element.n(model).L.B(element == selected);
            }
            if (secondary != null) {
                element.n(model).G.B(element == secondary);
            }
        }

        model.L.B(this.Y != null && this.Y.e() != 0);
        

        model.t.B(false);

        
        if (an.L.B() != null) {
            model.A.M(v_.s());
            model.D.B(ia.N().q().w(an.L.B().i()) == null);
        }

        if (an.L.B() != null) {
            model.f.r(E.p(an.L.B()));
        }
    }

     



    @EventHandler(priority=Priority.NORMAL)
    public void i(JR jR) {
        cp model = this.b();

        if (jR.w() || model == null) {
            return;
        }
        if (!model.t.H()) {
            return;
        }
        if (jR.H() != aW.k) {
            return;
        }

        model.t.B(false);
        jR.e(true);
    }

     
    private static boolean j() {
        eq connection = ia.N().g();

        if (connection.P() == CT.n) {
            return true;
        }
        if (connection.V() instanceof lK) {
            return true;
        }
        return an.L.B() == null;
    }

     






    private void o() {
        if (!this.t.C(J)) {
            return;
        }

        nQ hud = ia.N().J();
        hud.Y(hud.s() / 2, hud.T() - 30, color -> {
            float brightness = (color.W() + color.Z() + color.e()) / 3.0f - 70.0f;
            this.H = brightness > 0.0f;
        });

        this.t.W();
    }

    public static void y(String string) {
        G = string;
    }

    public static String E() {
        return G;
    }
}

 




