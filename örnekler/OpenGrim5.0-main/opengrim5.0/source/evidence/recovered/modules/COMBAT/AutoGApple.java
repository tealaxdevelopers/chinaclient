 










package recovered.modules.combat;

public class AutoGApple extends xC {
    
    private final bN eatBelow; 
    private final bZ eatUntil; 
    private final ri eatOne; 
    private final ri reachesThreshold; 
    private final bN eatThreshold; 
    private final ri fullHealth; 
    private final AQ eatEnchanted; 
    private final AQ whenPlayerAway; 
    private final bN distanceThreshold; 

    
    private boolean w;
    private boolean g;
    private int v;
    private CNH Z;
    private boolean I;
    private int X;

    public AutoGApple() {
        super(eu.B(144, false, zO.c));
        this.eatBelow = new bN(this, "Eat Below"); 
        this.eatUntil = new bZ(this, "Eat Until");
        this.eatOne = new ri(this.eatUntil, "Eat One");
        this.reachesThreshold = new ri(this.eatUntil, "Reaches Threshold");
        this.eatThreshold = new bN(this, "Eat Threshold"); 
        this.fullHealth = new ri(this.eatUntil, "Full Health");
        this.eatEnchanted = new AQ(this, "Eat Enchanted");
        this.whenPlayerAway = new AQ(this, "When Player Away");
        this.distanceThreshold = new bN(this, "Distance Threshold"); 
    }

    
    public native void W();

    @EventHandler
    
    public native void M(Y5 var1);

    
    private native void u(Object[] var1);

    
    private native void F(Object[] var1);

    
    private native void j(Object[] var1);

    
    private native boolean b(Object[] var1);

    
    private native boolean W(Object[] var1);

    
    private native C01 J(Object[] var1);

    
    private native boolean J(long var1, Pg var3);

    
    private native void J(Object[] var1);

    
    private native boolean j(long var1);

    
    private native void y(Object[] var1);

    
    private native void t(Object[] var1);

    
    private native Pg P(Object[] var1);

}

 







































