 


















package a;

public class UidInfoPill
extends UV {

     
    private static final float w = 20.0f;

     
    private final AQ B;

     
    private final rm E;

     
    private final rm s;

     
    private final rm N;

    public UidInfoPill() {
        super(1001, De.Nn, true);

        this.B = new AQ(this, "Protect Name").A(true);

        this.E = this.G("Client Name");
        this.s = this.r("UID", "UID");
        this.N = this.G("Player");

        this.N(true);              
        this.s.u();                
        this.E.O("Grim Client");
        this.s.W(String.valueOf(Bm.C().mW()));
    }

     
    @Override
    protected void J(oN oN2) {
        oN2.J().Z(this.J(), 20.0f, 20.0f);
    }

    @Override
    protected void T(z1 z12) {
        xx xx2 = _P.w().m(xx.class);

        String name;
        if (this.B.f() && xx2.L() && xx2.Q().f() != null) {
            name = xx2.Q().f();
        } else {
            name = z12.K().u();
        }

        this.N.W(name);
    }
}

 




