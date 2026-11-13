 










package recovered.modules.player;

 










public class AutoFish extends xC {

     



     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final bN slider1;

     
    private final bN slider2;

     
    private final bN slider3;

     
    private final AQ toggle3;

     
    private final bN slider4;

     
    private final AQ toggle4;

     



     
    private final aZ timer1;

     
    private final aZ timer2;

     
    private final aZ timer3;

     
    private boolean state1;

     
    private boolean state2;

     
    private int state3;

    public AutoFish() {
        super(eu.B(66, false, zO.z));
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.slider1 = new bN(this, null  )
                .j(0.0)
                .B(5000.0)
                .N(50.0)
                .F(750.0);
        this.slider2 = new bN(this, null  )
                .j(0.0)
                .B(3000.0)
                .N(50.0)
                .F(250.0);
        this.slider3 = new bN(this, null  )
                .j(0.0)
                .B(3000.0)
                .N(50.0)
                .F(250.0);
        this.toggle3 = new AQ(this, null  )
                .A(false);
        this.slider4 = new bN(this, null  )
                .j(0.0)
                .B(10.0)
                .N(0.1)
                .F(5.0);
        this.toggle4 = new AQ(this, null  )
                .A(true);
        this.timer1 = aZ.T(); 
        this.timer2 = aZ.T(); 
        this.timer3 = aZ.T(); 

        
        
        
        
    }

    
    public native void R();

    @EventHandler
    
    public native void y(YI event);

    @EventHandler
    
    public native void B(Y5 event);

    @EventHandler
    
    public native void C(Yb event);
}

 
































