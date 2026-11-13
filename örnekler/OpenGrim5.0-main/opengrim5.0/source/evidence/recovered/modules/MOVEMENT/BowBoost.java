 










package recovered.modules.movement;

 










public class BowBoost extends xC {

     



     
    private final bN powerSlider;

     



     
    private final AV component1;

     
    private boolean state1;

     
    private boolean state2;

    public BowBoost() {
        super(eu.B(46, false, zO.P));
        this.component1 = new AV(this);
        this.powerSlider = new bN(this, null  )
                .j(0.0)
                .B(90.0)
                .N(1.0)
                .F(75.0);
    }

    
    public native void R();

    
    public native void W();

    
    public native void L(YV event);

    @EventHandler
    
    public native void b(Y4 event);

    @EventHandler
    
    public native void U(Y5 event);

    @EventHandler
    
    public native void y(Yr event);

    @EventHandler
    
    public native void E(Yo event);

    
    static native boolean j(Object[] args);

    
    private native M3 y(Object[] args);

    
    private native void I(Object[] args);
}

 

































