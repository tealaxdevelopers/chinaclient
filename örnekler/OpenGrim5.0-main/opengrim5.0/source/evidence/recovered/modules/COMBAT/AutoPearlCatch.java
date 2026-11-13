 










package recovered.modules.combat;

public class AutoPearlCatch extends xC {
    
    private final AQ autoAir; 
    private final AQ autoJump; 
    private final bJ catchDelay; 
    private final bN predictionRange; 
    private final bE delayedCatch; 
    private final bE quickCatch; 
    private final bE simultaneousCatch; 
    private final bN upwardCatchDelay; 
    private final bE upwardCatch; 
    private final bE simultaneousUpward; 
    private final AQ restoreOffhand; 

    
    private AC l;
    private AV w;
    private BX p;
    private Bg z;
    private BA h;
    private Bv L;
    private BD v;
    private B2 R;

    public AutoPearlCatch() {
        super(eu.B(118, false, zO.c));
        this.autoAir = new AQ(this, "Auto Air");
        this.autoJump = new AQ(this, "Auto Jump");
        this.catchDelay = new bJ(this, "Catch Delay");
        this.predictionRange = new bN(this, "Prediction Range");
        this.delayedCatch = new bE(this, "Delayed Catch");
        this.quickCatch = new bE(this, "Quick Catch");
        this.simultaneousCatch = new bE(this, "Simultaneous Catch");
        this.upwardCatchDelay = new bN(this, "Upward Catch Delay");
        this.upwardCatch = new bE(this, "Upward Catch");
        this.simultaneousUpward = new bE(this, "Simultaneous Upward");
        this.restoreOffhand = new AQ(this, "Restore Offhand");
    }

    
    public native void W();

    @EventHandler
    
    public native void S(Yr var1);

    @EventHandler
    
    public native void r(Ya var1);

    @EventHandler
    
    public native void G(Yh var1);

    @EventHandler
    
    public native void x(Y4 var1);

    @EventHandler
    
    public native void W(Y5 var1);

    
    private native void d(Object[] var1);

    
    private native boolean U(Object[] var1);

    
    private native void c(Object[] var1);

    
    private native void y(Object[] var1);

    public static void j(int var0) {
        Z = var0;
    }

    public static int B() {
        return Z;
    }

    public static int z() {
        int var0 = B();
        return var0 == 0 ? 19 : 0;
    }

}

 





































