 
























package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class InventoryPanel
extends UI<cQ> {

     
    public static final int q = 27;

     
    private static final int FIRST_SLOT = 9;

     
    private final List<CJY> W;

    public InventoryPanel() {
        super(1016, De.NB, "InventoryPanel", cQ::new);

        this.W = new ArrayList<CJY>(27);
    }

    @Override
    protected void C(cQ cQ2, @Nullable z1 z12, boolean bl) {
        List<Pg> slots = z12 == null ? List.of() : z12.j().t();
        float scale = ia.N().M().x(true);

        this.W.clear();

        for (int i = 0; i < q; ++i) {
            Pg stack = FIRST_SLOT + i < slots.size()
                    ? slots.get(FIRST_SLOT + i)
                    : Pg.q;

            float durability = stack.W() || z12 == null
                    ? 0.0f
                    : z12.F().Z(stack, scale);

            CJY cached = i < cQ2.u.K() ? cQ2.u.e(i) : null;
            CJY row = cached == null
                    ? CJY.W(i, stack, durability)
                    : cached.H(stack, durability);

            this.W.add(row);
        }

        cQ2.u.N(this.W, CJY::AR);
        cQ2.J(true);
    }

    public static void d(String[] stringArray) {
        
    }

    public static String[] i() {
        return null;
    }
}

 




