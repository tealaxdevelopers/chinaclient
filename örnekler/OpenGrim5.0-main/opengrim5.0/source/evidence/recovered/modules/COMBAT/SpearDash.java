 










package recovered.modules.combat;

public class SpearDash extends xC {
    
    private final bE activationKey; 
    private final bZ dashDirection; 
    private final ri movement; 
    private final ri direction; 
    private final bN givenDirection; 
    private final AQ checkCooldown; 

    
    private R4 c;
    private AC A;
    private aZ E;
    private boolean S;
    private zD D;
    private double N;

    public SpearDash() {
        super(eu.B(149, false, zO.c));
        this.activationKey = new bE(this, "Activation Key");
        this.dashDirection = new bZ(this, "Dash Direction");
        this.movement = new ri(this, "Movement");
        this.direction = new ri(this, "Direction");
        this.givenDirection = new bN(this, "Given Direction");
        this.checkCooldown = new AQ(this, "Check Cooldown");
    }

    
    public native void W();

    @EventHandler
    
    public native void E(Yr var1);

    @EventHandler
    
    public native void V(Yh var1);

    @EventHandler
    
    public native void s(Y4 var1);

    @EventHandler
    
    public native void r(Y5 var1);

    
    private native float b(Object[] var1);

    
    private native boolean N(Object[] var1);

    
    private native boolean W(Object[] var1);

    
    private native void M(Object[] var1);

    
    private native void Q(Object[] var1);

    
    private native void X(Object[] var1);

    
    private native void t(Object[] var1);

    
    public bE x() {
    return this.activationKey;
    }

    
    public native bZ K();

    
    public native ri V();

    
    public native ri E();

    
    public bN R() {
    return this.givenDirection;
    }

    
    public R4 g() {
    return this.c;
    }

    
    public AQ o() {
    return this.checkCooldown;
    }

    
    public AC C() {
    return this.A;
    }

    
    public aZ F() {
    return this.E;
    }

    
    public boolean J() {
    return (this.S != 0);
    }

    
    public native zD K();

}

 














































