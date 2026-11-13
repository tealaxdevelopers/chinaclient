 















package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public abstract class UV
extends UI<d0> {

     
    protected final bu D;

     
    private final List<sc> G;

     
    private int W;

    protected UV(int n2, De de, boolean bl) {
        super(n2, de, "", (uj, n) -> new d0(uj, n,
                bl ? "" : de.name().toLowerCase().replace('_', ' ')));

        this.D = new bu(this, "Pill").C(1).K(true);
        this.G = new ArrayList<sc>();
    }

     
    protected rm G(N9 n9) {
        return this.r(n9, "");
    }

     
    protected rm r(N9 n9, String string) {
        return new rm(this.D, n9, string, this.W++);
    }

     
    protected abstract void T(z1 var1);

    @Override
    protected void v(d0 d02, @Nullable z1 z12, boolean bl) {
        if (z12 != null) {
            this.T(z12);
        }

        this.G.clear();

        for (rR rR2 : this.D.s()) {
            if (!rR2.P() || !(rR2 instanceof rm)) {
                continue;
            }

            rm row = (rm)rR2;

            boolean visible = d02.F.H() || this.G.isEmpty();
            this.G.add(new sc(row.c(), row.s(), row.c(), visible));
        }

        d02.p.N(this.G, sc::db);
        d02.J(true);
    }

    public static void o(AY[] aYArray) {
        
    }

    public static AY[] k() {
        return null;
    }
}

 




