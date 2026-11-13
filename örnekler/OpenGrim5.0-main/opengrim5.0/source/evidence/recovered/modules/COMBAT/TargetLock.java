 










package recovered.modules.combat;

public class TargetLock extends xC {
    
    private final bE lockKeybind; 
    private final bN selectRange; 
    private final AQ selectThroughWalls; 

    
    private CEs I;

    public TargetLock() {
        super(eu.B(136, false, zO.c));
        this.lockKeybind = new bE(this, "Lock Keybind");
        this.selectRange = new bN(this, "Select Range"); 
        this.selectThroughWalls = new AQ(this, "Select Through Walls");
    }

    @EventHandler
    
    public native void k(Yh var1);

    
    public native boolean i(SI var1);

    
    public CEs z() {
    return this.I;
    }

}

 


























