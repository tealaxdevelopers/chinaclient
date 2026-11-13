 










package recovered.modules.movement;

 










public class Strafe extends xC {

     



     
    private final bN speedSlider;

    public Strafe() {
        super(eu.B(35, false, zO.P));
        this.speedSlider = new bN(this, null  )
                .j(0.05)
                .B(2.0)
                .N(0.25)
                .F(0.25);
    }

    @EventHandler
    
    public native void p(Y5 event);
}

 























