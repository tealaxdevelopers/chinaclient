 










package recovered.modules.player;

 










public class HitSounds extends xC {

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final ri option4;

     
    private final ri option5;

     
    private final ri option6;

     
    private final ri option7;

     
    private final bZ mode2;

     
    private final ri option8;

     
    private final ri option9;

     
    private final bN slider1;

     
    private final AQ toggle1;

     
    private final bF text1;

    public HitSounds() {
        super(eu.B(63, false, zO.z));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.option4 = new ri(this.mode1, null  );
        this.option5 = new ri(this.mode1, null  );
        this.option6 = new ri(this.mode1, null  );
        this.option7 = new ri(this.mode1, null  );
        this.mode2 = new bZ(this, null  ).A(1);
        this.option8 = new ri(this.mode2, null  );
        this.option9 = new ri(this.mode2, null  );
        this.slider1 = new bN(this, null  )
                .j(0.0)
                .B(100.0)
                .N(1.0)
                .F(50.0);
        this.toggle1 = new AQ(this, null  )
                .A(true);
        this.text1 = new bF(this, null  );
    }

    @EventHandler(priority = Priority.LOWEST)
    
    public native void u(YI event);
}

 





























