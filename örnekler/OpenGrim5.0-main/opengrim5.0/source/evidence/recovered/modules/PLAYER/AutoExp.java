 










package recovered.modules.player;

 










public class AutoExp extends xC {

     



     
    private final bJ delayRange;

     



     
    private final aZ throwTimer;

    public AutoExp() {
        super(eu.B(25, false, zO.z));
        
        this.delayRange = new bJ(this, null  );
        this.throwTimer = aZ.T(); 
    }

    @EventHandler
    
    public native void H(Y5 event);
}

 
























