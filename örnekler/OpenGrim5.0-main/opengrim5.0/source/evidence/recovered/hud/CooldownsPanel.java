 


















package a;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class CooldownsPanel
extends UI<c6> {

     



    private final OD v;

    public CooldownsPanel() {
        super(1014, De.g, "TimerPanel", (uj, n) -> new c6(uj, n, "Cooldowns", "", false));

        this.v = new OD(this, true);
    }

    @Override
    protected void e(c6 c62, @Nullable z1 z12, boolean bl) {
        this.v.Q(c62);

        List<FG> entries = z12 == null
                ? List.of()
                : w(z12);

        c62.V(entries, bl);
    }

     







    private static List<FG> w(z1 z12) {
        List<w5> active = z12.F().b();
        ArrayList<FG> rows = new ArrayList<FG>(active.size());

        for (w5 effect : active) {
            CNH potion = CNH.k(effect.jN());

            if (!ia.N().J().N(potion)) {
                continue;
            }

            String name = CFi.Y(potion);
            if (name.isBlank()) {
                continue;
            }

            int seconds = (int)(CFi.v(potion) / aD.T());
            rows.add(FG.S(effect.jN().toString(), name, seconds));
        }

        return rows;
    }
}

 




