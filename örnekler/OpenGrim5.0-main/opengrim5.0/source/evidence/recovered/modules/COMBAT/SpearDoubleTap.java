 










package recovered.modules.combat;

public class SpearDoubleTap extends xC {
    
    private final AQ changeArmor; 
    private final bZ armorChangeTiming; 
    private final ri afterSpearHit; 
    private final ri beforeMaceHit; 

    
    private bc V;
    private AC S;
    private boolean o;
    private CEs z;
    private zD N;

    public SpearDoubleTap() {
        super(eu.B(150, false, zO.c));
        this.changeArmor = new AQ(this, "Change Armor");
        this.armorChangeTiming = new bZ(this, "Armor Change Timing");
        this.afterSpearHit = new ri(this.armorChangeTiming, "After Spear Hit");
        this.beforeMaceHit = new ri(this.armorChangeTiming, "Before Mace Hit");
        this.V = new bc(this);
        this.S = new AC(this, false, true);
    }

    
    public native void W();

    @EventHandler
    
    public native void c(Yr var1);

    @EventHandler
    
    public native void F(Yo var1);

    @EventHandler
    
    public native void Y(Y5 var1);

    
    private native void d(Object[] var1);

    
    private native boolean B(Object[] var1);

    
    private native void l(Object[] var1);

    
    private native void S(Object[] var1);

    
    private native void I(Object[] var1);

    
    public native AQ S();

    
    public native bZ n();

    
    public ri O() {
    return this.afterSpearHit;
    }

    
    public native ri S();

    
    public bc j() {
    return this.V;
    }

    
    public native AC n();

    
    public boolean m() {
    return (this.o != 0);
    }

    
    public native CEs S();

    
    public zD z() {
    return this.N;
    }

}

 








































