 


















package a;

import org.jspecify.annotations.Nullable;

public class LockedTargetPill
extends UI<dF> {

    public LockedTargetPill() {
        super(1018, De.S, "TargetPill", dF::new);
    }

     







    @Override
    public void X() {
        
    }

    @Override
    protected void q(dF dF2, @Nullable z1 z12, boolean bl) {
        hD combat = _P.w().m(hD.class);

        CEs target = combat.L() ? combat.z() : null;
        if (target == null && bl) {
            target = z12;
        }

        if (target == null) {
            dF2.J(false);
            return;
        }

        String name = target.K().u();

        
        
        dF2.V.M(name);
        dF2.z.M(target == z12 ? _P.w().m(xx.class).o(name) : name);

        dF2.J(true);
    }
}

 




