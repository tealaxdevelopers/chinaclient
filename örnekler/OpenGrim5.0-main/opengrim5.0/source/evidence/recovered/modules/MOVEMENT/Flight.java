 










package recovered.modules.movement;

 










public class Flight extends xC {

     



     
    private final AQ toggle1;

     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final AQ toggle2;

     
    private final bN slider1;

     
    private final bN slider2;

     
    private final bN slider3;

     
    private final bZ mode2;

     
    private final ri option4;

     
    private final ri option5;

     



     
    private boolean state1;

     
    private int state2;

     
    private int state3;

     
    private float state4;

     
    private double state5;

    public Flight() {
        super(eu.B(44, false, zO.P).A(false));
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.slider1 = new bN(this, null  )
                .j(1.0)
                .B(20.0)
                .N(1.0)
                .F(1.0);
        this.slider2 = new bN(this, null  )
                .j(1.0)
                .B(200.0)
                .N(1.0)
                .F(20.0);
        this.slider3 = new bN(this, null  )
                .j(0.01)
                .B(3.0)
                .N(0.01)
                .F(0.05);
        this.mode2 = new bZ(this, null  );
        this.option4 = new ri(this.mode2, null  );
        this.option5 = new ri(this.mode2, null  );

        
        

        
        
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void j(Y5 event);

    @EventHandler
    
    public native void v(Yw event);

    
    private native void g(Object[] args);

    @EventHandler
    
    public native void f(YW event);

    
    private native boolean p(Object[] args);

    
    private native void C(Object[] args);

    
    private native void i(Object[] args);

    
    private native boolean e(Object[] args);

    
    public native float A();

    
    public native AQ r();

    
    public native bZ t();

    
    public native ri o();

    
    public native ri x();

    
    public native ri X();

    
    public native AQ h();

    
    public native bN Q();

    
    public native bN I();

    
    public native bN W();

    
    public native bZ K();

    
    public native ri B();

    
    public native ri w();

    
    public native boolean X();

    
    public native int k();

    
    public native int i();

    
    public native float Z();

    
    public native double p();
}

 



















































