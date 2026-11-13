 










package recovered.modules.player;

 










public class CustomCameraDistance extends xC {

     



     
    private final bN distanceSlider;

     
    private final AQ smoothToggle;

    public CustomCameraDistance() {
        super(eu.B(74, false, zO.z));
        this.distanceSlider = new bN(this, null  )
                .N(1.0)
                .j(4.0)
                .B(100.0)
                .F(4.0);
        this.smoothToggle = new AQ(this, null  )
                .A(false);
    }

    public bN F() {
        return this.distanceSlider;
    }

    public AQ u() {
        return this.smoothToggle;
    }
}

 




