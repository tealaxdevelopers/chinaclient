 










package recovered.modules.combat;

public class AutoDoubleHand extends xC {
    
    private final bA totemItem; 
    private final bN threatDistance; 
    private final bu reactOn; 
    private final rR afterPop; 
    private final rR crystals; 
    private final rR anchors; 
    private final rR swordPop; 
    private final rR pearls; 
    private final AQ checkPlayersLook; 
    private final AQ totemOnInventory; 
    private final bN totemSlot; 

    
    private boolean G;

    public AutoDoubleHand() {
        super(eu.B(30, false, zO.c));
        this.totemItem = new bA(this, "Totem Item");
        this.threatDistance = new bN(this, "Threat Distance"); 
        this.reactOn = new bu(this, "React On");
        this.afterPop = new rR(this.reactOn, "After Pop");
        this.crystals = new rR(this.reactOn, "Crystals");
        this.anchors = new rR(this.reactOn, "Anchors");
        this.swordPop = new rR(this.reactOn, "Sword Pop");
        this.pearls = new rR(this.reactOn, "Pearls");
        this.checkPlayersLook = new AQ(this, "Check Players Look");
        this.totemOnInventory = new AQ(this, "Totem On Inventory");
        this.totemSlot = new bN(this, "Totem Slot"); 
    }

    @EventHandler
    
    public native void Z(Y5 var1);

    
    private native CNH t(Object[] var1);

    @EventHandler
    
    public native void Q(Yo var1);

    
    private native void u(Object[] var1);

    
    private native void r(Object[] var1);

    
    private native void y(Object[] var1);

    
    private native void Q(Object[] var1);

    
    private native boolean I(Object[] var1);

}

 








































