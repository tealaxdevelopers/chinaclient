 










package recovered.modules.movement;

 










public class HighJump extends xC {

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final bN heightSlider;

     
    private final bN boostSlider;

    public HighJump() {
        super(eu.B(167, false, zO.P).A(false));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.heightSlider = new bN(this, null  )
                .j(0.01)
                .B(3.0)
                .N(1.0)
                .F(1.6);
        this.boostSlider = new bN(this, null  )
                .j(0.01)
                .B(3.0)
                .N(0.1)
                .F(1.0);
    }

    @EventHandler
    
    public native void E(JS event);

    @EventHandler
    
    public native void t(Y5 event);

    
    private native boolean f(Object[] args);
}

 

























