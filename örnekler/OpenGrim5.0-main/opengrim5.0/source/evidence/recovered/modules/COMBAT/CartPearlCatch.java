 










package recovered.modules.combat;

public class CartPearlCatch extends xC {
    
    private final bZ mode; 
    private final ri autoXBow; 
    private final ri cartAssist; 
    private final bN cartDistance; 
    private final AQ placeProtect; 
    private final AQ ignoreFriends; 

    
    private AV v;
    private C0Y V;
    private ff q;
    private CEs d;
    private mz D;
    private int n;

    public CartPearlCatch() {
        super(eu.B(174, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.autoXBow = new ri(this.mode, "Auto X-Bow");
        this.cartAssist = new ri(this.mode, "Cart Assist");
        this.cartDistance = new bN(this, "Cart Distance"); 
        this.placeProtect = new AQ(this, "Place Protect");
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.v = new AV((xr)this);
        this.V = new C0Y((Object)this, () -> this.N(l2));
    }

    
    public native void W();

    @EventHandler
    
    public native void j(Yr var1);

    @EventHandler
    
    public native void A(Ya var1);

    @EventHandler
    
    public native void m(Y4 var1);

    @EventHandler
    
    public native void O(Y5 var1);

    
    private native void e(Object[] var1);

    
    private native boolean R(Object[] var1);

    private K4 x(Object[] objectArray) {
        long l = (Long)objectArray[0];
        CEs cEs = (CEs)objectArray[2];
        long l2 = (l = a ^ l) ^ 0x7AE33699570FL;
        return CartPearlCatch.b("c", (Object)CartPearlCatch.b("\u00d5", (Object)CartPearlCatch.b("\u00d5", (Object)CartPearlCatch.b("\u00d5", (Object)CartPearlCatch.b("c", (Object)((ff)objectArray[1]), (long)-1671709718812067846L, (long)l), (Object)CartPearlCatch.b("D", (long)-1667471163543386548L, (long)l), (long)-1669561966817389155L, (long)l), sI -> {
            Object object;
            block8: {
                block7: {
                    SI sI2;
                    CallSite callSite;
                    block6: {
                        l2 = a ^ l2;
                        callSite = CartPearlCatch.b("c", (long)-2371562781704417025L, (long)l2);
                        try {
                            try {
                                sI2 = sI;
                                if (callSite == null) break block6;
                                if (sI2 == cEs) break block7;
                            }
                            catch (Pl pl) {
                                throw CartPearlCatch.b("c", (Object)((Object)pl), (long)-2373755387331349571L, (long)l2);
                            }
                            sI2 = sI;
                        }
                        catch (Pl pl) {
                            throw CartPearlCatch.b("c", (Object)((Object)pl), (long)-2373755387331349571L, (long)l2);
                        }
                    }
                    try {
                        object = CartPearlCatch.b("\u00d5", (Object)sI2, (long)-2372535971625040177L, (long)l2);
                        if (callSite == null) break block8;
                        if (!object) break block7;
                    }
                    catch (Pl pl) {
                        throw CartPearlCatch.b("c", (Object)((Object)pl), (long)-2373755387331349571L, (long)l2);
                    }
                    object = 1;
                    break block8;
                }
                object = false;
            }
            return object;
        }, (long)-1668819480198831948L, (long)l), (double)((double)CartPearlCatch.b("\u00d5", (Object)CartPearlCatch.b("\u00d5", (Object)CartPearlCatch.b("D", (long)-1669800157968947958L, (long)l), (long)-1669634060920972680L, (long)l), (long)-1670274683292806150L, (long)l)), (long)-1669701610475525740L, (long)l), (long)-1668130563049860219L, (long)l);
    }

    
    private native mz y(Object[] var1);

    
    private native boolean N(long var1);

    
    private native void U(Object[] var1);

}

 

































