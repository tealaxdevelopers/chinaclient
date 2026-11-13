 










package recovered.modules.movement;

 










public class BridgeAssist extends xC {

     



     
    private final bJ range1;

     
    private final bJ range2;

     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final bu group1;

     
    private final rR groupOption1;

     
    private final rR groupOption2;

     
    private final rR groupOption3;

     
    private final rR groupOption4;

     



     
    private final A4 component1;

     
    private final aZ timer1;

     
    private boolean state1;

     
    private boolean state2;

    public BridgeAssist() {
        super(eu.B(50, false, zO.P));
        
        this.range1 = new bJ(this, null  );
        
        this.range2 = new bJ(this, null  );
        this.component1 = new A4(this);
        this.toggle1 = new AQ(this, null  );
        this.toggle2 = new AQ(this, null  );
        this.group1 = new bu(this, null  );
        this.groupOption1 = new rR(this.group1, null  );
        this.groupOption2 = new rR(this.group1, null  );
        this.groupOption3 = new rR(this.group1, null  );
        this.groupOption4 = new rR(this.group1, null  );
        this.timer1 = aZ.T(); 
    }

    
    public native void W();

    @EventHandler
    
    public native void r(Y5 event);

    @EventHandler
    
    public native void k(YZ event);

    @EventHandler
    
    public native void t(YM event);

    
    public native void Z(YW event);

    
    public native void O(YV event);

    
    private native boolean K(Object[] args);

    
    private native boolean S(Object[] args);

    
    private native boolean H(Object[] args);

    
    private native double u(Object[] args);

    
    private native boolean l(Object[] args);

    
    private native void M(Object[] args);
}

 







































