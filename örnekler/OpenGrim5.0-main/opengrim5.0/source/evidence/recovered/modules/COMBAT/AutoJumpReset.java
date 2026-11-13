 










package recovered.modules.combat;

public class AutoJumpReset extends xC {
    
    private final bN chance; 
    private final AQ cancelInFire; 
    private final AQ onlyFromPlayers; 
    private final AQ onlyWhileLookingAtTarget; 

    
    private boolean q;
    private dp g;

    public AutoJumpReset() {
        super(eu.B(23, false, zO.c));
        this.chance = new bN(this, "Chance"); 
        this.cancelInFire = new AQ(this, "Cancel In Fire");
        this.onlyFromPlayers = new AQ(this, "Only From Players");
        this.onlyWhileLookingAtTarget = new AQ(this, "Only While Looking At Target");
        this.g = new dp();
    }

    
    public native void W();

    @EventHandler
    
    public native void t(Jx var1);

    @EventHandler
    
    public native void j(YE var1);

    
    private static native boolean i(Object[] var0);

    
    private static native boolean o(Object[] var0);

    
    private static native boolean S(Object[] var0);

}

 





























