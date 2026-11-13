 










package recovered.modules.combat;

public class WTap extends xC {
    
    private final bZ mode; 
    private final ri wTap; 
    private final ri sTap; 
    private final ri sneakTap; 
    private final AQ onlyOnGround; 
    private final bJ tapStart; 
    private final bJ tapStop; 
    private final bN tapDelay; 

    
    private boolean S;
    private boolean b;
    private long N;

    public WTap() {
        super(eu.B(13, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.wTap = new ri(this.mode, "WTap"); 
        this.sTap = new ri(this.mode, "STap");
        this.sneakTap = new ri(this.mode, "SneakTap");
        this.onlyOnGround = new AQ(this, "Only On Ground");
        this.tapStart = new bJ(this, "Tap Start"); 
        this.tapStop = new bJ(this, "Tap Stop"); 
        this.tapDelay = new bN(this, "Tap Delay"); 
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void x(JL var1);

    
    private native void l(Object[] var1);

    @EventHandler
    
    public native void y(Yh var1);

}

 
































