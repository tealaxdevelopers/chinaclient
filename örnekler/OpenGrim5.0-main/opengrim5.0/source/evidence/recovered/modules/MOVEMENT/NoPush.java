 










package recovered.modules.movement;

 










public class NoPush extends xC {

     



     
    private final bu group1;

     
    private final rR groupOption1;

     
    private final rR groupOption2;

     
    private final bN slider1;

    public NoPush() {
        super(eu.B(37, false, zO.P));
        this.group1 = new bu(this, null  );
        this.groupOption1 = new rR(this.group1, null  );
        this.groupOption2 = new rR(this.group1, null  );
        this.slider1 = new bN(this, null  )
                .j(0.0)
                .B(100.0)
                .N(1.0)
                .F(100.0);
    }

    @EventHandler
    
    public native void O(Jp event);

    @EventHandler
    
    public native void L(J7 event);

    
    private native void H(Object[] args);
}

 


























