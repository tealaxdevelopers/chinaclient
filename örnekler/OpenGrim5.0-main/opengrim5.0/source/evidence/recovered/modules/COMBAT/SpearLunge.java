 










package recovered.modules.combat;

public class SpearLunge extends xC {
    
    private final bE activationKey; 
    private final AQ checkCooldown; 

    
    private R4 r;
    private AC X;
    private aZ s;
    private boolean g;
    private zD l;

    public SpearLunge() {
        super(eu.B(148, false, zO.c));
        this.activationKey = new bE(this, "Activation Key");
        this.checkCooldown = new AQ(this, "Check Cooldown");
        this.r = new R4(this);
        this.X = new AC(this, false, true);
    }

    
    public native void W();

    @EventHandler
    
    public native void U(Yr var1);

    @EventHandler
    
    public native void y(Yh var1);

    @EventHandler
    
    public native void G(Y5 var1);

    
    private native boolean c(Object[] var1);

    
    private native boolean j(Object[] var1);

    
    private native void Y(Object[] var1);

    
    private native void F(Object[] var1);

    
    private native void z(Object[] var1);

    
    private native void I(Object[] var1);

    
    public bE g() {
    return this.activationKey;
    }

    
    public R4 r() {
    return this.r;
    }

    
    public AQ J() {
    return this.checkCooldown;
    }

    
    public native AC c();

    
    public native aZ W();

    
    public boolean m() {
    return (this.g != 0);
    }

    
    public zD e() {
    return this.l;
    }

}

 







































