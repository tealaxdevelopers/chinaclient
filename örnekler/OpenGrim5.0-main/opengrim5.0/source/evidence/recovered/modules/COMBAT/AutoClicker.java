 










package recovered.modules.combat;

public class AutoClicker extends xC {
    
    private final bu mouseButtons; 
    private final rR leftClick; 
    private final rR rightClick; 
    private final bZ clickPattern; 
    private final bN leftCPS; 
    private final bN rightCPS; 
    private final AQ randomize; 
    private final AQ simulateExhaust; 
    private final AQ allowBreakingBlocks; 
    private final AQ inventory; 
    private final AQ randomizeSpeed; 
    private final bu conditions; 
    private final rR holdingWeapon; 
    private final rR notUsingItem; 

    
    private Sz V;
    private Sz h;
    private Random s;
    private int J;
    private double notUsingItem2;

    public AutoClicker() {
        super(eu.B(161, false, zO.c));
        this.mouseButtons = new bu(this, "Mouse Buttons"); 
        this.conditions = new bu(this, "Conditions");
        this.leftClick = new rR(this.conditions, "Left Click");
        this.rightClick = new rR(this.conditions, "Right Click");
        this.clickPattern = new bZ(this, "Click Pattern");
        this.leftCPS = new bN(this, "Left CPS"); 
        this.rightCPS = new bN(this, "Right CPS"); 
        this.randomize = new AQ(this, "Randomize");
        this.simulateExhaust = new AQ(this, "Simulate Exhaust");
        this.allowBreakingBlocks = new AQ(this, "Allow Breaking Blocks");
        this.inventory = new AQ(this, "Inventory");
        this.randomizeSpeed = new AQ(this, "Randomize Speed");
        this.holdingWeapon = new rR(this.conditions, "Holding Weapon");
        this.notUsingItem = new rR(this.conditions, "Not Using Item");
        this.V = new Sz(this, HK.Q, 12.0, 12.0, false);
        this.h = new Sz(this, HK.Q, 12.0, 12.0, false);
        this.s = new Random();
    }

    
    public native void W();

    @EventHandler
    
    public native void i(Y5 var1);

    
    private native void Z(Object[] var1);

    
    private native void G(Object[] var1);

    
    private native void r(Object[] var1);

    
    private native void g(Object[] var1);

    
    private native void L(Object[] var1);

    
    private native int J(Object[] var1);

    
    private native HK m(Object[] var1);

    
    private native boolean o(Object[] var1);

    
    private native boolean Q(Object[] var1);

    
    private native void W(Object[] var1);

    
    private native boolean T(Object[] var1);

}

 








































