 



























package a;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class FeatureList
extends UI<cj> {

     
    private static final float i = 14.0f;

     
    private static final Comparator<M6> v = Comparator.comparingDouble(FeatureList::lambda$static$0);

     
    private final bZ H;

     
    private final ri Z;

     
    private final ri k;

     
    private final bZ c;

     
    private final ri C;

     
    private final ri d;

     
    private final ri J;

     
    private final AQ L;

     
    private final AQ u;

     
    private final AG N;

     
    private final bN A;

     
    private final ZE z;

     
    private final CEA D;

     
    private final Map<pV, M6> w;

     
    private final List<M6> G;

     
    private final List<C0d> f;

     
    private int P;

     
    private @Nullable wi Q;

     
    private @Nullable CJl S;

     
    private @Nullable CJl b;

     
    private @Nullable pD M;

     
    private long r;

     
    private @Nullable oN q;

    public FeatureList() {
        super(1017, De.b, "FeatureList", cj::new);

        this.H = new bZ(this, "Style");
        this.Z = new ri(this.H, "Modern").a();
        this.k = new ri(this.H, "Classic");

        this.c = new bZ(this, "Font");
        this.C = new ri(this.c, "Regular");
        this.d = new ri(this.c, "Medium");
        this.J = new ri(this.c, "Bold");

        this.L = new AQ(this, "Show Keybind").A(false);
        this.u = new AQ(this, "Hide Icons").A(true);
        this.N = new AG(this, "Color").Y(_P.y().e().z());

        this.A = new bN(this, "Gradient Speed").N(0.01).j(0.4).B(5.0).F(3.0);
        this.z = new ZE();
        this.D = new CEA(this.z);

        this.w = new IdentityHashMap<pV, M6>();
        this.G = new ArrayList<M6>();
        this.f = new ArrayList<C0d>();

        
        this.c.P(this.Z::P);
        this.L.P(this.Z::P);
        this.u.P(this.Z::P);
        this.A.P(this.N::P);
    }

    @Override
    protected void J(oN oN2) {
        this.q = oN2;
    }

    @Override
    protected void i(cj cj2, @Nullable z1 z12, boolean bl) {
        if (this.q == null || !this.p()) {
            return;
        }
        O(cj2, _P.w().L().values(), this.c(this.q.J()), bl);
    }

     






    public void O(cj cj2, Collection<? extends pV> collection, boolean bl, boolean bl2) {
        pD accent = this.N.C();

        cj2.S.y(this.D);

        if (this.k.P()) {
            
            this.D.p(collection, Gp.m.M(18.0f));
            this.D.o(accent, this.A.f(), bl);
            cj2.l.B(true);
            cj2.J(l(collection) || this.D.U() || bl2);
            return;
        }

        if (cj2.l.H()) {
            
            cj2.l.B(false);
            cj2.J(l(collection) || bl2);
            return;
        }

        cj2.N.B(bl);
        cj2.V.B(!this.u.f());
        cj2.X.r(this.c.X());
        cj2.K.N(Q(collection, accent), C0d::FH);
        cj2.J(!this.f.isEmpty() || bl2);
    }

     


    private List<C0d> Q(Collection<? extends pV> collection, pD accent) {
        wi metrics = z();
        boolean showKeys = this.L.f();
        float rowHeight = this.u.f() ? 14.0f : 36.0f;

        this.G.clear();

        for (pV module : collection) {
            if (!module.L() || !module.r()) {
                continue;   
            }

            M6 row = this.w.get(module);
            if (row == null) {
                row = new M6(++this.P);
                this.w.put(module, row);
            }

            String keybind = showKeys && module.w() != null
                    ? module.w().G().Y()
                    : "";
            row.p = keybind;

            row.O = module.U() != null && module.U().E() == vL.n;

            if (!Arrays.equals(row.T, module.U())) {
                row.T = module.U();
                row.Z = N9.N(row.T);
            }

            float suffixWidth = row.p.isEmpty()
                    ? 0.0f
                    : 14.0f + metrics.G(row.p);

            row.P = rowHeight + suffixWidth + metrics.G(row.p);
            this.G.add(row);
        }

        this.G.sort(v);

        
        
        double speed = this.A.f();
        long frame = Vc.T(speed);

        if (this.S == null || this.M != accent || this.r != frame) {
            At gradient = new At(accent, frame);
            this.S = new CJl(gradient);
            this.b = new CJl(gradient.R());
            this.M = accent;
            this.r = frame;
        }

        this.f.clear();

        for (M6 row : this.G) {
            C0d render = row.z;

            if (render == null
                    || !render.Ai().equals(row.Z)
                    || !render.Pm().equals(row.p)
                    || render.Bq() != row.O
                    || render.C3() != this.S) {
                render = new C0d(row.g, row.Z, row.p, row.O, this.S, this.b);
            }

            row.z = render;
            this.f.add(render);
        }

        return this.f;
    }

     


    private wi z() {
        if (this.Q == null) {
            this.Q = Gp.m.M(14.0f);
        }
        return this.Q;
    }

     



    public boolean c(qk qk2) {
        for (int i = 0; i < qk2.j(); ++i) {
            if (qk2.g(i) == this.J() && qk2.k(i) > 0.5f) {
                return true;
            }
        }
        return false;
    }

     
    private static boolean l(Collection<? extends pV> collection) {
        for (pV module : collection) {
            if (module.L() && !module.r() && module.U() != null) {
                return true;
            }
        }
        return false;
    }

    private static   double lambda$static$0(M6 m6) {
        return -m6.P;
    }
}

 




