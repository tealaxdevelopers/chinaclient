 























package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class HotbarPanel
extends UU<cd> {

     
    public static final int q = 9;

     
    private static final vQ J = null;

     
    private final bZ H;

     
    private final ri M;

     
    private final ri N;

     
    private final List<CEh> f;

     
    private final List<CEh> D;

     
    private final ZE L;

     
    private final Le[] R;

     
    private final C09[] A;

     
    private boolean b;

    public HotbarPanel() {
        super(1005, De.k, "Hotbar", cd::new);

        this.H = new bZ(this, "Hotbar");
        this.M = new ri(this.H, "Colors");
        this.N = new ri(this.H, "Show Item");

        this.f = new ArrayList<CEh>(q);
        this.D = new ArrayList<CEh>(1);

        this.L = new ZE();
        this.R = new Le[q];
        this.A = new C09[q];

        for (int i = 0; i < q; ++i) {
            this.R[i] = this.L.s(0.0f);
            this.A[i] = new C09(i);
        }
    }

    @Override
    protected void P(cd cd2, @Nullable z1 z12, boolean bl) {
        this.tick();

        this.b = this.O() && z12 != null && !ia.N().g().b();
        cd2.c(this.q() ? 0.5f : -1.0f, this.q() ? 1.0f : -1.0f);
        cd2.J(this.b);
        cd2.p.B(this.N.P());

        if (z12 == null) {
            return;
        }

        
        float guiScale = ia.N().M().x(false);
        float bob = 0.8f + 0.2f * (float)Math.sin(((float)z12.I() + guiScale) * 0.3f);
        int selected = _P.P().d();

        boolean inWater = z12.w() && z12.Z() == M3.i;
        uB highlightModule = _P.w().m(uB.class);
        boolean highlightEnabled = highlightModule.L();

        this.f.clear();

        for (int slot = 0; slot < q; ++slot) {
            boolean slotSelected = z12.j().d() == slot;
            Pg stack = z12.j().s(slot);
            boolean active = slot == selected;
            boolean highlighted = highlightEnabled && highlightModule.E(slot);

            float flash = this.o(slot, slotSelected, bob);
            this.f.add(this.Y(slot, z12, stack, active, highlighted, flash, guiScale));
        }

        
        boolean offhand = z12.w() && z12.Z() == M3.x;
        CEh offhandRow = this.Y(q, z12, z12.E(), false, false,
                this.o(q, offhand, bob), guiScale);

        this.D.clear();
        if (offhandRow.uy()) {
            this.D.add(offhandRow);
        }

        cd2.M.N(this.f, CEh::dZ);
        cd2.G.N(this.D, CEh::dZ);
        cd2.D.B(z12.U().d() == pl.R);
    }

     


    private CEh Y(int slot, z1 z12, Pg stack, boolean selected, boolean highlighted,
                  float flash, float guiScale) {
        float durability = stack.W() ? 0.0f : z12.F().Z(stack, ia.N().M().x(true));

        return this.A[slot].X(
                stack,
                durability,
                selected,
                highlighted,
                flash,
                Math.max(0.0f, (float)stack.A() - guiScale));
    }

     


    private float o(int slot, boolean selected, float bob) {
        Le animation = this.R[slot];
        animation.s(selected ? 1.0f : 0.0f, J);
        return 1.0f - (1.0f - bob) * Math.clamp(animation.D(), 0.0f, 1.0f);
    }

     
    public boolean N() {
        return this.b;
    }
}

 




