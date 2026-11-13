 


















package a;

import org.jspecify.annotations.Nullable;

public class MusicPlayer
extends UI<cO> {

     
    private final bZ O;

     
    private final ri c;

     
    private final ri R;

    public MusicPlayer() {
        super(1010, De.NK, "MusicPlayer", (uj, n) -> new cO(uj, n, _P.K()));

        this.O = new bZ(this, "Bars Color Mode");
        this.c = new ri(this.O, "Synced");
        this.R = new ri(this.O, "Static").a();
    }

    @Override
    protected void O(cO cO2, @Nullable z1 z12, boolean bl) {
        Kb kb = cO2.V.V();

        
        cO2.a.B(this.c.P());
        cO2.c.B(kb.B() != null);

        
        cO2.W.B(kb.h());
        cO2.X.r(kb.C());

        
        
        cO2.J(kb.c() || bl);
    }
}

 




