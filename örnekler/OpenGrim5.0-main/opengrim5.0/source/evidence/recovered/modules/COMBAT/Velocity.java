 










package recovered.modules.combat;

public class Velocity extends xC {
    
    private final bZ mode; 
    private final ri normal; 
    private final ri pearl; 
    private final bJ horizontal; 
    private final bJ vertical; 
    private final AQ disableInFluid; 

    
    private AC D;
    private AV Z;
    private long U;
    private int u;

    public Velocity() {
        super(eu.B(24, false, zO.c));
        this.mode = new bZ(this, "Mode"); 
        this.normal = new ri(this.mode, "Normal");
        this.pearl = new ri(this.mode, "Pearl");
        this.horizontal = new bJ(this, "Horizontal"); 
        this.vertical = new bJ(this, "Vertical"); 
        this.disableInFluid = new AQ(this, "Disable In Fluid");
        this.D = new AC(this, false, false);
        this.Z = new AV(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void i(Yo var1);

    @EventHandler
    
    public native void T(Y4 var1);

    @EventHandler
    
    public native void G(Y5 var1);

    
    private native void p(long var1);

    
    private native boolean X(Object[] var1);

    
    private native double a(Object[] var1);

    
    private native void q(Object[] var1);

}

 































