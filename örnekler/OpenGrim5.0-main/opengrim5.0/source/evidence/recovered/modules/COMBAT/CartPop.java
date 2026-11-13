 










package recovered.modules.combat;

public class CartPop extends xC {
    
    private final bN range; 
    private final bN cartDistance; 
    private final AQ placeProtect; 
    private final AQ ignoreFriends; 

    
    private AV w;
    private C0Y Z;
    private CEs F;
    private CEs b;

    public CartPop() {
        super(eu.B(173, false, zO.c));
        this.range = new bN(this, "Range"); 
        this.cartDistance = new bN(this, "Cart Distance"); 
        this.placeProtect = new AQ(this, "Place Protect");
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.w = new AV((xr)this);
        this.Z = new C0Y((Object)this, CartPop::lambda$new$0);
    }

    
    public native void W();

    @EventHandler
    
    public native void G(Yr var1);

    @EventHandler
    
    public native void I(Ya var1);

    @EventHandler
    
    public native void X(Yo var1);

    @EventHandler
    
    public native void N(Y4 var1);

    @EventHandler
    
    public native void j(Y5 var1);

    
    private native void T(Object[] var1);

    
    private native void w(Object[] var1);

    
    private native boolean D(Object[] var1);

    
    private native void u(Object[] var1);

    
    private native void lambda$onPacket$0(vx var1, long var2);

    
    private static native boolean lambda$new$0();

}

 



































