 










package recovered.modules.player;

 










public class FastPlace extends xC {

     



     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final AQ toggle3;

     
    private final bA blockSet1;

     
    private final bJ range1;

     
    private final AQ toggle4;

     
    private final AQ toggle5;

     
    private final b0 keySet1;

     



     
    private boolean state1;

    public FastPlace() {
        super(eu.B(62, false, zO.z));
        this.toggle1 = new AQ(this, null  )
                .A(true);
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.toggle3 = new AQ(this, null  )
                .A(false);
        this.blockSet1 = new bA(this, null  );
        
        this.range1 = new bJ(this, null  );
        this.toggle4 = new AQ(this, null  )
                .A(false);
        this.toggle5 = new AQ(this, null  )
                .A(false);
        this.keySet1 = new b0(this, null  );

        
        
        
    }

    
    public native void W();

    @EventHandler
    
    public native void i(Yy event);

    @EventHandler
    
    public native void B(Y8 event);

    
    private native boolean a(Object[] args);

    @EventHandler
    
    public native void u(Y5 event);
}

 




























