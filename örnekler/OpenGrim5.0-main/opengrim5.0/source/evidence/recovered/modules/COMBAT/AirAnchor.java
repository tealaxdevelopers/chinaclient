 










package recovered.modules.combat;

public class AirAnchor extends xC {
    
    private final AQ doubleAnchor; 
    private final bN chance; 

    
    private wX j;
    private boolean b;
    private dp n;

    public AirAnchor() {
        super(eu.B(114, false, zO.c));
        this.doubleAnchor = new AQ(this, "Double Anchor");
        this.chance = new bN(this, "Chance"); 
        this.n = new dp();
    }

    
    public native void W();

    @EventHandler
    
    public native void P(Y5 var1);

    
    public AQ X() {
    return this.doubleAnchor;
    }

    
    public bN d() {
    return this.chance;
    }

    
    public wX F() {
    return this.j;
    }

    
    public boolean C() {
    return (this.b != 0);
    }

    
    public dp i() {
    return this.n;
    }

}

 































