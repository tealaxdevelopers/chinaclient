 










package recovered.modules.combat;

public class AttributeSwap extends xC {
    
    private final bZ swapMode; 
    private final ri slot; 
    private final ri item; 
    private final bN targetSlot; 
    private final bJ returnDelay; 

    
    bD<RV> I;
    NJ c;

    public AttributeSwap() {
        super(eu.B(139, false, zO.c));
        this.swapMode = new bZ(this, "Swap Mode");
        this.slot = new ri(this.swapMode, "Slot");
        this.item = new ri(this.swapMode, "Item");
        this.targetSlot = new bN(this, "Target Slot"); 
        this.returnDelay = new bJ(this, "Return Delay"); 
        this.c = new NJ(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void O(Y4 var1);

    @EventHandler
    
    public native void q(JT var1);

    
    private native int a(Object[] var1);

}

 




























