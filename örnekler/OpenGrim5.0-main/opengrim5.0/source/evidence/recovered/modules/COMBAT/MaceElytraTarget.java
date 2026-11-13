 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class MaceElytraTarget extends xC {
    
    private final bZ hitMode; 
    private final ri armorSwap; 
    private final ri forceSmash; 
    private final bN flyUpFor; 
    private final bN followDistance; 
    private final bZ fireworkUseMode; 
    private final ri none; 
    private final ri onBind; 
    private final ri auto; 
    private final bN fireworkCooldown; 
    private final bE fireworkKey; 

    
    private aZ M;
    private HV k;
    private boolean L;
    private boolean X;

    public MaceElytraTarget() {
        super(eu.B(152, false, zO.c));
        this.hitMode = new bZ(this, "Hit Mode");
        this.armorSwap = new ri(this, "Armor Swap");
        this.forceSmash = new ri(this, "Force Smash");
        this.flyUpFor = new bN(this, "Fly Up For");
        this.followDistance = new bN(this, "Follow Distance");
        this.fireworkUseMode = new bZ(this, "Firework Use Mode");
        this.none = new ri(this, "None");
        this.onBind = new ri(this, "On Bind");
        this.auto = new ri(this, "Auto");
        this.fireworkCooldown = new bN(this, "Firework Cooldown");
        this.fireworkKey = new bE(this, "Firework Key");
    }

    
    public native void W();

    @EventHandler
    
    public native void m(Yr var1);

    @EventHandler
    
    public native void m(Y5 var1);

    @EventHandler
    
    public native void u(JL var1);

    @EventHandler
    
    public native void F(Jb var1);

    @EventHandler
    
    public native void k(Yh var1);

    
    native void w(@Nullable Object[] var1);

    
    native float c(Object[] var1);

    
    private native void O(Object[] var1);

    
    private native boolean V(Object[] var1);

    
    private native boolean Z(Object[] var1);

    
    public bZ X() {
    return this.hitMode;
    }

    
    public native ri O();

    
    public ri j() {
    return this.forceSmash;
    }

    
    public bN U() {
    return this.flyUpFor;
    }

    
    public native bN J();

    
    public native bZ V();

    
    public native ri J();

    
    public ri S() {
    return this.onBind;
    }

    
    public ri n() {
    return this.auto;
    }

    
    public native bN p();

    
    public native bE O();

    
    public aZ y() {
    return this.M;
    }

    
    public native boolean p();

    
    public native boolean J();

    
    HV o(Object[] arg0) {
    return this.k;
    }

}

 





















































