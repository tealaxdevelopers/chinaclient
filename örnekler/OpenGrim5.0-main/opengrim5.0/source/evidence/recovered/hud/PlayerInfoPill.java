 



















package a;

public class PlayerInfoPill
extends UV {

     
    private final rm s;

     
    private final rm q;

     
    private final ZE d;

     
    private final Le v;

     
    private final Le b;

    public PlayerInfoPill() {
        
        super(1002, De.NM, false);

        this.s = this.r("FPS", "FPS");
        this.q = this.r("BPS", "BPS");
        this.d = new ZE();
        this.v = this.d.X(0.0f);
        this.b = this.d.X(0.0f);
    }

     







    @Override
    protected void T(z1 z12) {
        this.v.s(an.L.R(), O);
        this.b.s(yt.R(), O);

        this.s.W(String.valueOf((int)this.v.D()));
        this.q.W(v_.c(this.b.D()));
    }
}

 




