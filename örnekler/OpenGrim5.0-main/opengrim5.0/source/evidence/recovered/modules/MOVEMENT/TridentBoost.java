 










package recovered.modules.movement;

 










public class TridentBoost extends xC {

     



     
    private final bN speedSlider;

     
    private final AQ toggle1;

    public TridentBoost() {
        super(eu.B(40, false, zO.P));
        this.speedSlider = new bN(this, null  )
                .j(0.0)
                .B(20.0)
                .N(1.0)
                .F(10.0);
        this.toggle1 = new AQ(this, null  )
                .A(false);
    }

    @EventHandler
    
    public native void m(YK event);

    
    public native bN A();

    
    public native AQ c();
}

 






























