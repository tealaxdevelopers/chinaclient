 


















package a;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public class StaffPanel
extends UI<cf> {

     
    private static final Comparator<jK> p = Comparator.comparing(jK::nS);

     
    private final OD P;

     
    private final aZ s;

     
    private final List<jK> X;

     
    private final Set<String> N;

     
    private static final long e = 300L;

    public StaffPanel() {
        super(1015, De.d, "StaffPanel", cf::new);

        this.P = new OD(this, true);
        this.s = aZ.T();
        this.X = new ArrayList<jK>();
        this.N = new HashSet<String>();
    }

    @Override
    protected void f(cf cf2, @Nullable z1 z12, boolean bl) {
        this.P.Q(cf2);

        if (this.s.C(e)) {
            List<jK> players = z12 == null
                    ? List.of()
                    : nD.O(z12);

            C(cf2, players);
            this.s.W();
        }

        cf2.f(!this.X.isEmpty(), bl);
    }

     






    void C(cf cf2, List<jK> players) {
        this.X.clear();
        this.N.clear();

        for (jK player : players) {
            if (this.N.add(player.nS())) {
                this.X.add(player);
            }
        }

        this.X.sort(p);
        cf2.R.c(this.X, jK::nS);
    }
}

 




