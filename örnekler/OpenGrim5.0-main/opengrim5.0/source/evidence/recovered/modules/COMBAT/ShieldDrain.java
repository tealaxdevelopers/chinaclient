 










package recovered.modules.combat;

public class ShieldDrain extends xC {
    
    private final bN minFallDistance; 
    private final bZ clickMode; 
    private final ri vanilla; 
    private final ri blatant; 
    private final bN hitPerTick; 

    
    private zD j;

    public ShieldDrain() {
        super(eu.B(156, false, zO.c));
        this.minFallDistance = new bN(this, "Min Fall Distance"); 
        this.clickMode = new bZ(this, "Click Mode");
        this.vanilla = new ri(this.clickMode, "Vanilla");
        this.blatant = new ri(this.clickMode, "Blatant");
        this.hitPerTick = new bN(this, "Hit Per Tick"); 
    }

    
    public native void W();

    @EventHandler
    
    public native void l(Y4 var1);

    @EventHandler
    
    public native void i(Y5 var1);

    
    private native CEs Y(Object[] var1);

    
    private native boolean y(Object[] var1);

    
    private native void s(Object[] var1);

}

 





























