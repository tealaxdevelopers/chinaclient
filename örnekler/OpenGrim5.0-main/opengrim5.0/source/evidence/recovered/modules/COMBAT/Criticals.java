 










package recovered.modules.combat;

public class Criticals extends xC implements CEW {
    
    private final bZ mode; 
    private final ri vanilla; 
    private final ri custom; 
    private final ri packet; 
    private final ri webLag; 
    private final ri legit; 
    private final bJ lagDelay; 
    private final AQ sendPacket1; 
    private final AQ ground1; 
    private final AQ full1; 
    private final bN offset1; 
    private final AQ sendPacket2; 
    private final AQ ground2; 
    private final AQ full2; 
    private final bN offset2; 
    private final AQ sendPacket3; 
    private final AQ ground3; 
    private final AQ full3; 
    private final bN offset3; 
    private final AQ sendPacket4; 
    private final AQ ground4; 
    private final AQ full4; 
    private final bN offset4; 
    private final AQ sendPacket5; 
    private final AQ ground5; 
    private final AQ full5; 
    private final bN offset5; 

    
    private AI G;
    private AI f;
    private AI L;
    private AI I;
    private AI v;
    private vY[] a;
    private aZ p;
    private X s;
    private nI w;
    private int g;

    public Criticals() {
        super(eu.B(135, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.vanilla = new ri(this.mode, "Vanilla");
        this.custom = new ri(this.mode, "Custom");
        this.packet = new ri(this.mode, "Packet");
        this.webLag = new ri(this.mode, "Web Lag");
        this.legit = new ri(this.mode, "Legit"); 
        this.lagDelay = new bJ(this, "Lag Delay"); 
        this.sendPacket1 = new AQ(this, "Send Packet 1");
        this.ground1 = new AQ(this, "Ground 1");
        this.full1 = new AQ(this, "Full 1");
        this.offset1 = new bN(this, "Offset 1"); 
        this.sendPacket2 = new AQ(this, "Send Packet 2");
        this.ground2 = new AQ(this, "Ground 2");
        this.full2 = new AQ(this, "Full 2");
        this.offset2 = new bN(this, "Offset 2"); 
        this.sendPacket3 = new AQ(this, "Send Packet 3");
        this.ground3 = new AQ(this, "Ground 3");
        this.full3 = new AQ(this, "Full 3");
        this.offset3 = new bN(this, "Offset 3"); 
        this.sendPacket4 = new AQ(this, "Send Packet 4");
        this.ground4 = new AQ(this, "Ground 4");
        this.full4 = new AQ(this, "Full 4");
        this.offset4 = new bN(this, "Offset 4"); 
        this.sendPacket5 = new AQ(this, "Send Packet 5");
        this.ground5 = new AQ(this, "Ground 5");
        this.full5 = new AQ(this, "Full 5");
        this.offset5 = new bN(this, "Offset 5"); 
        this.s = new X(0);
    }

    
    public native void W();

    @EventHandler
    
    public native void B(Yr var1);

    @EventHandler
    
    public native void o(JL var1);

    
    public native boolean t();

    
    public native void j(JO var1);

    @EventHandler
    
    public native void I(Y5 var1);

    @EventHandler
    
    public native void Q(YW var1);

    
    private native boolean z(byte var1, int var2, int var3, YW var4);

    
    private native boolean A(Object[] var1);

    
    private native boolean M(Object[] var1);

    
    private native boolean b(Object[] var1);

    
    private native void D(Object[] var1);

    
    private native void Y(Object[] var1);

    
    private native void C(Object[] var1);

}

 









































