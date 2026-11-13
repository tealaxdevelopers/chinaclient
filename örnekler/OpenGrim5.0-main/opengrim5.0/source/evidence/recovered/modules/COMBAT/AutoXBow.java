 










package recovered.modules.combat;

public class AutoXBow extends xC {
    
    private final bE activationKey; 
    private final bE doubleCartKey; 
    private final bu actions; 
    private final rR placeRail; 
    private final rR placeFire; 
    private final rR placeProtect; 

    
    private AV g;
    private C0Y q;

    public AutoXBow() {
        super(eu.B(164, false, zO.c));
        this.activationKey = new bE(this, "Activation Key");
        this.doubleCartKey = new bE(this, "Double Cart Key");
        this.actions = new bu(this, "Actions");
        this.placeRail = new rR(this.actions, "Place Rail");
        this.placeFire = new rR(this.actions, "Place Fire");
        this.placeProtect = new rR(this.actions, "Place Protect");
        this.g = new AV((xr)this);
        this.q = new C0Y((Object)this, AutoXBow::lambda$new$0);
    }

    
    public native void W();

    @EventHandler
    
    public native void j(Yr var1);

    @EventHandler
    
    public native void c(Ya var1);

    @EventHandler
    
    public native void f(Yh var1);

    @EventHandler
    
    public native void R(Y4 var1);

    @EventHandler
    
    public native void z(Y5 var1);

    
    private native void r(Object[] var1);

    
    private static native boolean lambda$new$0();

}

 






























