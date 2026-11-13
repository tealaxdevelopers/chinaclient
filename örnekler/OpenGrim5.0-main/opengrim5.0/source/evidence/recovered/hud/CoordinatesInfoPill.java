 

















package a;

public class CoordinatesInfoPill
extends UV {

     
    private final rm Q;

     
    private final rm p;

    public CoordinatesInfoPill() {
        super(1003, De.O, false);

        this.Q = this.r("XYZ", "XYZ");
        this.p = this.r("Facing", "Facing");
    }

    @Override
    protected void T(z1 z12) {
        this.Q.W(Math.round(z12.v()) + " " + Math.round(z12.a()) + " " + Math.round(z12.I()));
        this.p.W(E.n(z12.a()));
    }
}

 




