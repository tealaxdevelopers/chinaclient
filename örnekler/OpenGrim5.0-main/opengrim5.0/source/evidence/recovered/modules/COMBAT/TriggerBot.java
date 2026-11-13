 










package recovered.modules.combat;

public class TriggerBot extends xC implements zC {
    
    private final bv target; 
    private final bZ hitDelayMode; 
    private final ri itemCooldown; 
    private final ri timer; 
    private final bJ cooldown; 
    private final bJ timer2; 
    private final bu attackOptions; 
    private final rR unPressShield; 
    private final rR simulateMouse; 
    private final bu targetOptions; 
    private final rR ignoreWalls; 
    private final rR ignoreFriends; 
    private final rR ignoreNaked; 
    private final rR ignoreInDamageTick; 
    private final rR ignoreWhenShielding; 
    private final bZ criticalMode; 
    private final ri none; 
    private final ri prioritizeCrits; 
    private final ri onlyCrits; 
    private final AQ cancelInScreens; 
    private final AQ whenHolding; 
    private final bE holdKey; 
    private final AQ upperCut; 

    
    private AL O;
    private Aw E;
    private A3 N;
    private zr A;

    public TriggerBot() {
        super(eu.B(1, false, zO.c));
        this.target = new bv(this, "Target");
        this.hitDelayMode = new bZ(this, "Hit Delay Mode");
        this.itemCooldown = new ri(this.hitDelayMode, "Item Cooldown");
        this.timer = new ri(this.hitDelayMode, "Timer");
        this.cooldown = new bJ(this, "Cooldown"); 
        this.timer2 = new bJ(this, "Timer"); 
        this.attackOptions = new bu(this, "Attack Options");
        this.unPressShield = new rR(this.attackOptions, "Un Press Shield");
        this.simulateMouse = new rR(this.attackOptions, "Simulate Mouse");
        this.targetOptions = new bu(this, "Target Options");
        this.ignoreWalls = new rR(this.targetOptions, "Ignore Walls");
        this.ignoreFriends = new rR(this.targetOptions, "Ignore Friends");
        this.ignoreNaked = new rR(this.targetOptions, "Ignore Naked");
        this.ignoreInDamageTick = new rR(this.targetOptions, "Ignore In Damage Tick");
        this.ignoreWhenShielding = new rR(this.targetOptions, "Ignore When Shielding");
        this.criticalMode = new bZ(this, "Critical Mode");
        this.none = new ri(this.criticalMode, "None");
        this.prioritizeCrits = new ri(this.criticalMode, "Prioritize Crits");
        this.onlyCrits = new ri(this.criticalMode, "Only Crits");
        this.cancelInScreens = new AQ(this, "Cancel In Screens");
        this.whenHolding = new AQ(this, "When Holding");
        this.holdKey = new bE(this, "Hold Key");
        this.upperCut = new AQ(this, "Upper Cut");
        this.O = new AL((xr)this);
        this.E = new Aw((xr)this);
        this.N = new A3((xr)this);
    }

    
    public void W() {
    if (this != 0) {
    super.W();
    this.A = 0;
    }
    }

    @EventHandler(priority=Priority.HIGH)
    
    public native void E(Y5 var1);

    
    public native boolean n();

    
    public native zr N();

    
    public native dy l();

    
    public native boolean O();

    
    public native float J();

    
    private native float L(Object[] var1);

    
    private native boolean X(Object[] var1);

    
    private native zr Z(Object[] var1);

    
    private native CJA J(Object[] var1);

    
    private native CEp N(Object[] var1);

    
    private native lQ r(Object[] var1);

    
    private native float t(Object[] var1);

    
    private native int X(Object[] var1);

    
    private native Boolean lambda$new$1(long var1);

    
    private native Boolean lambda$new$0(long var1);

}

 








































