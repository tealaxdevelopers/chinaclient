 










package recovered.modules.combat;

public class SpearReach extends xC {
    
    private final bA allowedItems; 

    
    private AC l;
    private NJ z;

    public SpearReach() {
        super(eu.B(128, false, zO.c));
        this.allowedItems = new bA(this, "Allowed Items");
        this.l = new AC(this, false, false);
        this.z = new NJ(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void G(Y4 var1);

    @EventHandler
    
    public native void v(YF var1);

    @EventHandler
    
    public native void L(JT var1);

    
    private native C01 B(Object[] var1);

    
    private native C01 f(Object[] var1);

    
    private native float n(Object[] var1);

    
    public bA z() {
    return this.allowedItems;
    }

    
    public AC C() {
    return this.l;
    }

    
    public NJ x() {
    return this.z;
    }

}

 

































