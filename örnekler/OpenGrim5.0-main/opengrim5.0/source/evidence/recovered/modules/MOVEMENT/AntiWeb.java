 










package recovered.modules.movement;

 










public class AntiWeb extends xC {

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final bN speedSlider;

     
    private final bN rangeSlider;

    public AntiWeb() {
        super(eu.B(42, false, zO.P));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.speedSlider = new bN(this, null  )
                .j(0.01)
                .B(2.0)
                .N(0.1)
                .F(0.64);
        this.rangeSlider = new bN(this, null  )
                .j(0.01)
                .B(2.0)
                .N(0.1)
                .F(0.64);
    }

    @EventHandler
    
    public native void t(Y5 event);

    @EventHandler
    public void S(Yq event) {
        block11: {
            CallSite callSite;
            long l;
            block10: {
                l = a ^ 0x4CFB99F012D1L;
                CallSite callSite2 = AntiWeb.b("\u00fb", (long)2518928316944202571L, (long)l);
                try {
                    if (AntiWeb.b("\u00e1", (Object)((Object)this), (long)2517890566627873273L, (long)l) == false) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw AntiWeb.b("\u00fb", (Object)((Object)pl), (long)2518207680950500651L, (long)l);
                }
                CallSite callSite3 = AntiWeb.b("\u00e1", (Object)yq, (long)2519277868956945159L, (long)l);
                try {
                    try {
                        callSite = AntiWeb.b("\u00e1", (Object)callSite3, (Object)AntiWeb.b("z", (long)2518550176058890417L, (long)l), (long)2518293683871902846L, (long)l);
                        if (callSite2 != null) break block10;
                        if (callSite == false) break block11;
                    }
                    catch (Pl pl) {
                        throw AntiWeb.b("\u00fb", (Object)((Object)pl), (long)2518207680950500651L, (long)l);
                    }
                    callSite = AntiWeb.b("\u00e1", (Object)this.mode1, (int)2, (long)2517941144487690745L, (long)l);
                }
                catch (Pl pl) {
                    throw AntiWeb.b("\u00fb", (Object)((Object)pl), (long)2518207680950500651L, (long)l);
                }
            }
            try {
                if (callSite != false) {
                    AntiWeb.b("\u00e1", (Object)yq, (Object)AntiWeb.b("\u00e1", (Object)AntiWeb.b("\u00e1", (Object)AntiWeb.b("\u00fb", (long)2518771494454228395L, (long)l), (long)2518052018060694813L, (long)l), (Object)AntiWeb.b("z", (long)2515353302667896062L, (long)l), (long)2519538703576142003L, (long)l), (long)2519032920823174643L, (long)l);
                }
            }
            catch (Pl pl) {
                throw AntiWeb.b("\u00fb", (Object)((Object)pl), (long)2518207680950500651L, (long)l);
            }
        }
    }

    
    public native bZ O();

    
    public native ri f();

    
    public native ri Z();

    
    public native ri A();

    
    public native bN e();

    
    public native bN p();
}

 































