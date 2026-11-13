 










package recovered.modules.combat;

public class MaceSwap extends xC {
    
    private final bA allowedItems; 

    
    private bc J;
    private AC I;
    private NJ p;

    public MaceSwap() {
        super(eu.B(115, false, zO.c));
        this.allowedItems = new bA(this, "Allowed Items");
        this.J = new bc(this);
        this.I = new AC(this, false, false);
        this.p = new NJ(this);
    }

    
    public native void W();

    @EventHandler
    
    public native void j(Y4 var1);

    @EventHandler
    
    public native void F(JT var1);

    
    public native boolean v(Pg var1);

    
    public bc B() {
    return this.J;
    }

    
    public bA z() {
    return this.allowedItems;
    }

    
    public AC H() {
    return this.I;
    }

    
    public NJ O() {
    return this.p;
    }

    public static void o(boolean var0) {
        A = var0;
    }

    public static boolean N() {
        return A;
    }

    public static boolean M() {
        boolean var0 = N();
        return !var0;
    }

}

 






























