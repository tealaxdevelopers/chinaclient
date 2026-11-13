 










package recovered.modules.combat;

public class TotemHit extends xC {
    
    private final bA totemItem; 
    private final bN targetSlot; 

    
    NJ l;

    public TotemHit() {
        super(eu.B(171, false, zO.c));
        this.totemItem = new bA(this, "Totem Item");
        this.targetSlot = new bN(this, "Target Slot"); 
        this.l = new NJ(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void o(Y4 var1);

    @EventHandler
    
    public native void R(JT var1);

}

 


























