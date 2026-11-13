 



















package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class BaseFinderPanel
extends UI<c_> {

     
    private static final int w = 8;

     
    private final aZ t;

     
    private final List<M0> O;

     
    private boolean T;

     
    private static boolean v;

     
    private static final long i = 100L;

    public BaseFinderPanel() {
        super(1019, De.X, "BaseFinderPanel", (uj, n) -> new c_(uj, n, row -> G(row)));

        this.t = aZ.T();
        this.O = new ArrayList<M0>();
    }

    @Override
    protected void w(c_ c_2, @Nullable z1 z12, boolean bl) {
        if (!this.t.C(i)) {
            return;
        }
        this.t.W();

        U2 finder = _P.w().m(U2.class);

        if (z12 == null || !finder.L()) {
            c_2.C(List.of(), 0);
            c_2.f(false, bl);
            c_2.J();
            this.T = bl;
            return;
        }

        List<CFj> bases = finder.p();
        CFj nearest = finder.D();
        int dimension = _P.O().s();

        this.O.clear();

        for (CFj base : bases) {
            boolean isNearest = nearest != null && nearest.F() == base.F();
            boolean sameChunk = x(base.F(), _P.O().s()) == null;

            this.O.add(M0.g(base, z12.f(), z12.a(), isNearest, sameChunk));
        }

        c_2.C(this.O, bases.size());
        c_2.f(!this.O.isEmpty(), bl);
        c_2.J();

        this.T = bl;
    }

     


    private static void G(M0 row) {
        wF waypoints = _P.O();
        Dp target = x(row.ot(), waypoints.s());

        if (target == null) {
            waypoints.K();
        } else {
            waypoints.p(target, t0.K().G());
        }

        announceWaypoint(target);
    }

     






    static @Nullable Dp x(long chunkSeed, Dp current) {
        Dp position = new Dp(
                (M.n(chunkSeed) << 4) + 15,
                (M.m(chunkSeed) << 4) + 15);

        return position.equals(current) ? null : position;
    }

     






    private static void announceWaypoint(@Nullable Dp position) {
        
    }

    public static void d(boolean bl) {
        v = bl;
    }

    public static boolean f() {
        return v;
    }

    public static boolean n() {
        return !f();
    }
}

 




