 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class AutoMLG extends xC {
    
    private final bN threshold; 
    private final AQ anchorPlayer; 
    private final bZ mode; 
    private final ri bucket; 
    private final ri slime; 
    private final ri honey; 
    private final ri cobweb; 
    private final ri hayBale; 
    private final ri cherry; 
    private final AQ pickUp; 

    
    private lz q;
    private int I;
    private double c;

    public AutoMLG() {
        super(eu.B(21, false, zO.c));
        this.threshold = new bN(this, "Threshold"); 
        this.anchorPlayer = new AQ(this, "Anchor Player");
        this.mode = new bZ(this, "Mode");
        this.bucket = new ri(this.mode, "Bucket");
        this.slime = new ri(this.mode, "Slime");
        this.honey = new ri(this.mode, "Honey");
        this.cobweb = new ri(this.mode, "Cobweb");
        this.hayBale = new ri(this.mode, "HayBale");
        this.cherry = new ri(this.mode, "Cherry");
        this.pickUp = new AQ(this, "Pick Up");
    }

    
    public native void W();

    @EventHandler
    
    public native void t(Y4 var1);

    @EventHandler
    
    public native void e(Y5 var1);

    @EventHandler
    
    public native void O(Jb var1);

    
    private native double m(Object[] var1);

    
    private native boolean r(Object[] var1);

    
    private native int g(Object[] var1);

    
    private native boolean J(Object[] var1);

    
    private native boolean Q(Object[] var1);

    @Nullable
    
    private native wX K(Object[] var1);

    @Nullable
    
    private native lz c(Object[] var1);

    
    private native void k(Object[] var1);

}

 



































