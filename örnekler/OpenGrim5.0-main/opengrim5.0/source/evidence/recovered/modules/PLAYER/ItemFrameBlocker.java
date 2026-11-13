 










package recovered.modules.player;

 










public class ItemFrameBlocker extends xC {

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final b0 keySet1;

    public ItemFrameBlocker() {
        super(eu.B(70, false, zO.z));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.keySet1 = new b0(this, null  );
    }

    @EventHandler
    
    public native void E(Yy event);
}

 























