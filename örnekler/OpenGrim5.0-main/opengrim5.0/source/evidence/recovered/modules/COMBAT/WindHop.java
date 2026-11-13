 










package recovered.modules.combat;

public class WindHop extends xC {
    
    private final AQ autoJump; 
    private final AQ autoAim; 
    private final bE activationKey; 

    
    private AC I;
    private AV R;
    private aZ p;
    private boolean z;
    private int s;
    private boolean F;
    private zD J;
    private xF D;

    public WindHop() {
        super(eu.B(119, false, zO.c));
        this.autoJump = new AQ(this, "Auto Jump");
        this.autoAim = new AQ(this, "Auto Aim");
        this.activationKey = new bE(this, "Activation Key");
        this.I = new AC(this, false, true);
        this.R = new AV(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void Y(Yh var1);

    @EventHandler
    
    public native void G(Y4 var1);

    @EventHandler
    
    public native void H(YV var1);

    @EventHandler
    
    public native void a(Yr var1);

    @EventHandler
    
    public native void e(Ya var1);

    
    private native boolean B(Object[] var1);

    
    private native int a(Object[] var1);

    
    private static native TU l(Object[] var0);

    
    private native boolean U(Object[] var1);

    
    private native boolean y(Object[] var1);

    
    private native void L(Object[] var1);

    
    private native void a(Object[] var1);

}

 



































