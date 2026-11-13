 





















package a;

public class TargetCard
extends UI<dP> {

     
    private final AQ e;

     
    private final AQ D;

     
    private final bZ Y;

     
    private final ri J;

     
    private final ri S;

     
    private final bZ E;

     
    private final ri M;

     
    private final ri T;

     
    private final ri r;

     
    private final ZE I;

     
    private final Le i;

     
    private N3<GY> Q;

     
    private boolean W;

    public TargetCard() {
        super(1008, De.NI, "TargetCard", dP::new);

        this.e = new AQ(this, "Look").A(true);
        this.D = new AQ(this, "Follow Target");

        this.Y = new bZ(this, "Health Format");
        this.J = new ri(this.Y, "Absolute");
        this.S = new ri(this.Y, "Percentage");

        this.E = new bZ(this, "Armor Display Mode");
        this.M = new ri(this.E, "None").a();
        this.T = new ri(this.E, "Value");
        this.r = new ri(this.E, "Icon");

        this.I = new ZE();
        this.i = this.I.X(0.0f);
    }

    @Override
    protected void X(dP dP2, z1 z12, boolean bl) {
        zr target = M(z12, bl);
        boolean visible = this.p() && this.D.f() && target != null;

        
        float opacity = visible ? 1.0f : 0.0f;
        this.i.s(opacity, O);

        if (!visible) {
            if (this.Q != null) {
                this.Q = null;
            }
            dP2.J(false);
            return;
        }

        N3<GY> preview = this.d(target);
        if (preview != null) {
            preview.Z(_P.x().u());
        }

        if (target != null) {
            dP2.c.X(this.z(target, z12));          
        }

        dP2.J(true);

        if (preview != null) {
            preview.o();
        }
    }

     





    private zr M(z1 z12, boolean preview) {
        hD combat = _P.w().m(hD.class);

        if (combat.L() && combat.z() != null) {
            return combat.z();
        }

        zr crosshair = _P.l().N();
        if (crosshair != null) {
            return this.e.f() ? crosshair : null;
        }

        return preview && this.e.f() ? z12 : null;
    }

     


    private N3 d(zr target) {
        if (this.Q == null) {
            HUD hud = _P.x();
            if (!this.W) {
                hud.T().K(Xy.s, GY::new);
                this.W = true;
            }
            this.Q = _P.U().z(hud.o(), "target_preview", GY.class, jR.e);
        }
        return this.Q;
    }

     
    private L3 z(zr target, z1 z12) {
        
        
        
        return null;
    }
}

 




