 










package recovered.modules.player;

 










public class LeverReplace extends xC {

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final bA blockSet1;

     
    private final bZ mode2;

     
    private final ri option3;

     
    private final ri option4;

     
    private final ri option5;

     



     
    private int state1;

    public LeverReplace() {
        super(eu.B(112, false, zO.z));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.blockSet1 = new bA(this, null  );
        this.mode2 = new bZ(this, null  );
        this.option3 = new ri(this.mode2, null  );
        this.option4 = new ri(this.mode2, null  );
        this.option5 = new ri(this.mode2, null  );

        
        
    }

    
    public native void W();

    @EventHandler
    
    public native void E(Yy event);

    @EventHandler
    
    public native void Z(Y5 event);

    
    private native int d(Object[] args);
}

 
































