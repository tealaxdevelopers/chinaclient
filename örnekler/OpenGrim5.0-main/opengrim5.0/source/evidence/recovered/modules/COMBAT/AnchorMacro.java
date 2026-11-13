 










package recovered.modules.combat;

public class AnchorMacro extends xC {
    
    private final bZ mode; 
    private final ri press; 
    private final ri hold; 
    private final AQ chargeAnchors; 
    private final bJ chargeDelay; 
    private final AQ detonateAnchor; 
    private final bJ detonateDelay; 
    private final bJ anchorDelay; 
    private final bN detonateItem; 
    private final bJ switchDelay; 
    private final bM onlyFor; 
    private final AQ onHold; 
    private final bE holdKey; 
    private final bA safeAnchorBlock; 
    private final bZ when; 
    private final ri beforeCharge; 
    private final ri afterCharge; 
    private final AQ diagonal; 
    private final bZ activation; 
    private final ri always; 
    private final ri belowHealth; 
    private final bN health; 
    private final AQ rotateBack; 

    
    private Aw f;
    private AV M;
    private AU l;
    private ON a;
    private aZ c;
    private aZ F;
    private aZ v;
    private aZ V;
    private zD h;
    private long J;
    private long A;
    private wX L;
    private lz s;

    public AnchorMacro() {
        super(eu.B(27, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.press = new ri(this, "Press");
        this.hold = new ri(this, "Hold");
        this.chargeAnchors = new AQ(this, "Charge Anchors");
        this.chargeDelay = new bJ(this, "Charge Delay");
        this.detonateAnchor = new AQ(this, "Detonate Anchor");
        this.detonateDelay = new bJ(this, "Detonate Delay");
        this.anchorDelay = new bJ(this, "Anchor Delay");
        this.detonateItem = new bN(this, "Detonate Item");
        this.switchDelay = new bJ(this, "Switch Delay");
        this.onlyFor = new bM(this, "Only For");
        this.onHold = new AQ(this, "On Hold");
        this.holdKey = new bE(this, "Hold Key");
        this.safeAnchorBlock = new bA(this, "Safe Anchor Block");
        this.when = new bZ(this, "When");
        this.beforeCharge = new ri(this, "Before Charge");
        this.afterCharge = new ri(this, "After Charge");
        this.diagonal = new AQ(this, "Diagonal");
        this.activation = new bZ(this, "Activation");
        this.always = new ri(this, "Always");
        this.belowHealth = new ri(this, "Below Health");
        this.health = new bN(this, "Health");
        this.rotateBack = new AQ(this, "Rotate Back");
    }

    
    public native void W();

    @EventHandler
    
    public native void w(Y4 var1);

    @EventHandler
    
    public native void I(Y5 var1);

    
    private native void E(Object[] var1);

    
    private native void t(Object[] var1);

    @EventHandler
    
    public native void L(Yy var1);

    @EventHandler
    
    public native void t(YM var1);

    
    private native boolean V(Object[] var1);

    
    private native boolean K(Object[] var1);

    
    private native void O(Object[] var1);

    
    private native lz G(Object[] var1);

    
    private native M3 O(Object[] var1);

    
    private native boolean f(Object[] var1);

    
    public native bZ W();

    
    public ri T() {
    return this.press;
    }

    
    public native ri e();

    
    public AQ a() {
    return this.chargeAnchors;
    }

    
    public bJ s() {
    return this.chargeDelay;
    }

    
    public native AQ t();

    
    public bJ X() {
    return this.detonateDelay;
    }

    
    public native bJ e();

    
    public bN H() {
    return this.detonateItem;
    }

    
    public native bJ f();

    
    public native bM V();

    
    public Aw D() {
    return this.f;
    }

    
    public native AQ L();

    
    public bE p() {
    return this.holdKey;
    }

    
    public native bA O();

    
    public native bZ P();

    
    public native ri E();

    
    public native ri I();

    
    public native AQ B();

    
    public bZ Z() {
    return this.activation;
    }

    
    public ri S() {
    return this.always;
    }

    
    public native ri A();

    
    public native bN t();

    
    public native AQ G();

    
    public AV n() {
    return this.M;
    }

    
    public native AU A();

    
    public native ON E();

    
    public aZ z() {
    return this.c;
    }

    
    public aZ g() {
    return this.F;
    }

    
    public aZ k() {
    return this.v;
    }

    
    public native aZ P();

    
    public zD l() {
    return this.h;
    }

    
    public long j() {
    return this.J;
    }

    
    public long u() {
    return this.A;
    }

    
    public native wX E();

    
    public native lz B();

}

 














































































