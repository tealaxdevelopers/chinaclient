 










package recovered.modules.player;

 










public class ElytraTarget extends xC {

     



     
    private final bN slider1;

     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final bN slider2;

     
    private final bE keybind1;

     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final bN slider3;

     



     
    private final aZ timer1;

     
    private boolean state1;

    public ElytraTarget() {
        super(eu.B(59, false, zO.z));
        this.slider1 = new bN(this, null  )
                .j(0.0)
                .B(100.0)
                .N(1.0)
                .F(10.0);
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.slider2 = new bN(this, null  )
                .j(0.0)
                .B(60.0)
                .N(1.0)
                .F(2.0);
        this.keybind1 = new bE(this, null  );
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.slider3 = new bN(this, null  )
                .j(0.0)
                .B(5.0)
                .N(0.01)
                .F(3.0);
        this.timer1 = aZ.T(); 

        
        
        
    }

    
    public native void W();

    @EventHandler
    
    public native void j(Y5 event);

    @EventHandler
    
    public native void b(Yh event);

    
    public native boolean A(zr value);

    
    public native bN t();

    
    public native bZ U();

    
    public native ri X();

    
    public native ri M();

    
    public native ri b();

    
    public native bN Z();

    
    public native bE w();

    
    public native AQ F();

    
    public native AQ E();

    
    public native bN B();

    
    public native aZ S();

    
    public native boolean V();
}

 











































