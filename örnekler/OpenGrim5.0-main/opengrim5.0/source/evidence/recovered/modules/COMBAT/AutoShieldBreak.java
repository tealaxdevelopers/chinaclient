 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class AutoShieldBreak extends xC {
    
    private final bZ attackMode; 
    private final ri auto; 
    private final ri manual; 
    private final bJ range; 
    private final bZ disableMode; 
    private final ri single; 
    private final ri stun; 
    private final ri spam; 
    private final bN stunChance; 
    private final bJ spamCPS; 
    private final AQ ignoreWalls; 
    private final AQ simulateMouse; 
    private final AQ ignoreFriends; 

    
    private AC Z;
    private Aw g;
    private CEs V;
    private dp q;
    private Set<CEs> c;

    public AutoShieldBreak() {
        super(eu.B(3, false, zO.c));
        this.attackMode = new bZ(this, "Attack Mode");
        this.auto = new ri(this.attackMode, "Auto");
        this.manual = new ri(this.attackMode, "Manual");
        this.range = new bJ(this, "Range"); 
        this.disableMode = new bZ(this, "Disable Mode"); 
        this.single = new ri(this.disableMode, "Single");
        this.stun = new ri(this.disableMode, "Stun");
        this.spam = new ri(this.disableMode, "Spam");
        this.stunChance = new bN(this, "Stun Chance"); 
        this.spamCPS = new bJ(this, "Spam CPS"); 
        this.ignoreWalls = new AQ(this, "Ignore Walls");
        this.simulateMouse = new AQ(this, "Simulate Mouse");
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.Z = new AC(this, true, true);
        this.g = new Aw(this);
        this.q = new dp();
    }

    
    public native void W();

    @EventHandler
    
    public void C(Yr arg0) {
    if (this.c != 0) {
    this.c.clear();
    this.V = 0;
    }
    }

    @EventHandler
    
    public native void V(JT var1);

    @EventHandler
    
    public native void n(Jb var1);

    @EventHandler
    
    public native void f(Y5 var1);

    
    private native boolean P(Object[] var1);

    @Nullable
    
    private native CEs H(@Nullable Object[] var1);

    
    private native boolean X(Object[] var1);

    
    private native void B(Object[] var1);

    
    private native void G(Object[] var1);

    
    private native boolean F(Object[] var1);

}

 










































