 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class AutoStunSlam extends xC {
    
    private final bZ trigger; 
    private final ri auto; 
    private final ri onAttack; 
    private final AQ changeArmor; 
    private final bN minFallDistance; 
    private final bJ maceDelay; 
    private final bN chance; 

    
    private AC l;
    private dp a;
    private boolean F;
    private int R;
    private int E;
    private int G;
    private long J;
    private boolean v;
    private boolean u;
    private int A;
    private zD w;

    public AutoStunSlam() {
        super(eu.B(117, false, zO.c));
        this.trigger = new bZ(this, "Trigger");
        this.auto = new ri(this.trigger, "Auto");
        this.onAttack = new ri(this.trigger, "On Attack");
        this.changeArmor = new AQ(this, "Change Armor");
        this.minFallDistance = new bN(this, "Min Fall Distance"); 
        this.maceDelay = new bJ(this, "Mace Delay"); 
        this.chance = new bN(this, "Chance"); 
        this.l = new AC(this, false, false);
        this.a = new dp();
    }

    
    public native void W();

    @EventHandler
    
    public native void E(Yr var1);

    @EventHandler
    
    public native void O(YF var1);

    @EventHandler
    
    public native void n(Y4 var1);

    @EventHandler
    
    public native void M(Y5 var1);

    
    private native CEs u(Object[] var1);

    @Nullable
    
    private native CEs C(Object[] var1);

    
    private native boolean Z(Object[] var1);

    @Nullable
    
    private native C01 w(Object[] var1);

    
    private native boolean s(Object[] var1);

    
    private native void B(Object[] var1);

    
    private native void a(Object[] var1);

    
    private native void u(Object[] var1);

    
    private native void w(Object[] var1);

    
    private native boolean W(Object[] var1);

    
    private native boolean B(Object[] var1);

    
    private native void M(Object[] var1);

    
    private native boolean P(Object[] var1);

    
    private native void c(Object[] var1);

    
    private native boolean d(Object[] var1);

    
    private native boolean n(Object[] var1);

    
    private native boolean X(Object[] var1);

    
    public native bZ B();

    
    public native ri q();

    
    public native ri h();

    
    public AQ j() {
    return this.changeArmor;
    }

    
    public bN S() {
    return this.minFallDistance;
    }

    
    public native bJ m();

    
    public native AC O();

    
    public bN I() {
    return this.chance;
    }

    
    public native dp c();

    
    public boolean p() {
    return (this.F != 0);
    }

    
    public int V() {
    return this.R;
    }

    
    public native int w();

    
    public native int m();

    
    public native long q();

    
    public boolean T() {
    return (this.v != 0);
    }

    
    public native boolean m();

    
    public native int h();

    
    public zD i() {
    return this.w;
    }

}

 




































































