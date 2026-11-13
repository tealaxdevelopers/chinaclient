 










package recovered.modules.combat;

public class KnockbackDisplacement extends xC {
    
    private final bZ mode; 
    private final ri rotation; 
    private final ri instant; 
    private final bZ displace; 
    private final ri always; 
    private final ri withKnockbackOnly; 
    private final bZ knockbackDirection; 
    private final ri dynamic; 
    private final bE changeAngleKey; 
    private final bN angleStep; 
    private final ri direction; 
    private final bN givenDirection; 
    private final AQ hideRotation; 

    
    private float E;
    private float V;
    private SI z;
    private int U;
    private boolean M;
    private boolean k;
    private double a;
    private boolean G;
    private nI O;

    public KnockbackDisplacement() {
        super(eu.B(151, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.rotation = new ri(this.mode, "Rotation");
        this.instant = new ri(this.mode, "Instant");
        this.displace = new bZ(this, "Displace");
        this.always = new ri(this.mode, "Always");
        this.withKnockbackOnly = new ri(this.mode, "With Knockback Only");
        this.knockbackDirection = new bZ(this, "Knockback Direction");
        this.dynamic = new ri(this.knockbackDirection, "Dynamic");
        this.changeAngleKey = new bE(this, "Change Angle Key");
        this.angleStep = new bN(this, "Angle Step"); 
        this.direction = new ri(this.knockbackDirection, "Direction");
        this.givenDirection = new bN(this, "Given Direction"); 
        this.hideRotation = new AQ(this, "Hide Rotation");
    }

    
    public native void W();

    @EventHandler
    
    public native void O(JL var1);

    @EventHandler
    
    public native void B(Yr var1);

    @EventHandler
    
    public native void G(YF var1);

    @EventHandler
    
    public native void w(Y4 var1);

    @EventHandler
    
    public native void M(Y5 var1);

    
    public native void X(YW var1);

    @EventHandler
    
    public native void R(Yh var1);

    
    private native float J(Object[] var1);

    
    private native void i(Object[] var1);

    
    private native void w(Object[] var1);

    
    private native boolean c(Object[] var1);

    
    private native boolean t(Object[] var1);

    
    private native void K(Object[] var1);

    
    private native void O(Object[] var1);

    
    private native void E(Object[] var1);

    
    private native void s(Object[] var1);

    
    private native void u(Object[] var1);

    
    private native void V(Object[] var1);

    
    public bZ T() {
    return this.mode;
    }

    
    public native ri i();

    
    public ri m() {
    return this.instant;
    }

    
    public native bZ w();

    
    public native ri J();

    
    public native ri O();

    
    public native bZ z();

    
    public native ri z();

    
    public bE H() {
    return this.changeAngleKey;
    }

    
    public native bN P();

    
    public ri q() {
    return this.direction;
    }

    
    public native bN V();

    
    public native AQ c();

    
    public native float Z();

    
    public float o() {
    return this.V;
    }

    
    public SI p() {
    return this.z;
    }

    
    public int I() {
    return this.U;
    }

    
    public native boolean M();

    
    public boolean f() {
    return (this.k != 0);
    }

    
    public double Q() {
    return this.a;
    }

    
    public native boolean Z();

    
    public native nI P();

}

 


































































