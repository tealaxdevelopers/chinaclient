 


















package a;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class KeybindPanel
extends UI<cs> {

     
    private final OD C;

     
    private final AQ b;

     
    private final AQ G;

     
    private final AQ A;

     
    private final AG O;

     
    private final AG M;

     
    private final Kv W;

     
    private final Kv q;

     
    private final List<nY> c;

     
    private final Map<v4, ft> r;

     
    private List<nH> B;

     
    private long k;

     
    private static String I;

     
    private static final long p = -1L;

    public KeybindPanel() {
        super(1013, De.Nz, "KeybindPanel", cs::new);

        this.C = new OD(this, false);

        this.b = new AQ(this, "Only Active").A(true);
        this.G = new AQ(this, "Dynamic Color").A(true);
        this.A = new AQ(this, "Hide Mode Icon").A(false);

        this.O = new AG(this, "Enabled Color").w(Kf.I);
        this.M = new AG(this, "Disabled Color").w(Kf.G);

        this.W = new Kv();
        this.q = new Kv();

        this.c = new ArrayList<nY>();
        this.r = new IdentityHashMap<v4, ft>();

        this.B = List.of();
        this.k = p;

        
        
        this.G.P(() -> !this.b.f());
        this.O.P(() -> !(this.G.f() && this.b.f()));
        this.M.P(() -> !(this.G.f() && this.b.f()));
    }

    @Override
    protected void X(cs cs2, @Nullable z1 z12, boolean bl) {
        this.C.Q(cs2);

        cs2.M.B(this.A.f());

        b();   

        boolean onlyActive = this.b.f();
        boolean dynamic = this.G.f();

        this.c.clear();

        for (nH bind : this.B) {
            boolean visible = bind.U(onlyActive) || onlyActive;
            if (!visible) {
                continue;
            }

            Kv palette = bind.z() ? this.W : this.q;
            ft animation = this.r.computeIfAbsent(bind.uk(), key -> new ft());

            this.c.add(animation.I(
                    bind.uk(),
                    bind.BA(),
                    palette.C().k,
                    palette.C().O));
        }

        cs2.f.c(this.c, nY::D5);
        cs2.f(!this.c.isEmpty(), bl);
    }

     





    private void b() {
        long hash = v4.w();
        if (this.k == hash) {
            return;
        }

        wi font = Gp.A.M(14.0f);

        this.B = nH.P(_P.w().L().values())
                .stream()
                .sorted(Comparator.comparingDouble(bind ->
                        font.G(bind.uk().G().Y()) + font.w(bind.BA()) + 62.0f))
                .toList();

        this.r.clear();
        this.k = hash;
    }

    private static   ft lambda$update$0(v4 key) {
        return new ft();
    }

    public static void f(String string) {
        I = string;
    }

    public static String E() {
        return I;
    }
}

 




