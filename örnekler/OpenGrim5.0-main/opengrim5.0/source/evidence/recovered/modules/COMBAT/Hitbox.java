 










package recovered.modules.combat;

public class Hitbox extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Hitbox.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Hitbox.class, site, args); }

    
    private final bZ mode; 
    private final ri vanilla; 
    private final ri silent; 
    private final bN width; 
    private final bN height; 
    private final AQ ignoreFriends; 
    private final AQ disableIfHoldingCobweb; 
    private final AQ onlyForSlots; 
    private final b0 slots; 
    private final AQ invisible; 
    private final AQ visible; 
    private final bN retryTimeout; 
    private final AQ staticHeight; 

    
    private float p;
    private float l;
    private SI J;
    private aZ G;

    public Hitbox() {
        super(eu.B(4, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.vanilla = new ri(this.mode, "Vanilla");
        this.silent = new ri(this.mode, "Silent");
        this.width = new bN(this, "Width"); 
        this.height = new bN(this, "Height"); 
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.disableIfHoldingCobweb = new AQ(this, "Disable If Holding Cobweb");
        this.onlyForSlots = new AQ(this, "Only For Slots");
        this.slots = new b0(this, "Slots");
        this.invisible = new AQ(this, "Invisible");
        this.visible = new AQ(this, "Visible");
        this.retryTimeout = new bN(this, "Retry Timeout"); 
        this.staticHeight = new AQ(this, "Static Height");
    }

    
    public void W() {
    if (this != 0) {
    super.W();
    this.v(new Object[0]);
    }
    }

    @EventHandler
    
    public native void n(YF var1);

    @EventHandler
    
    public native void d(Y4 var1);

    @EventHandler
    
    public native void C(Y5 var1);

    
    public native boolean F(SI var1);

    
    public native W5 r(SI var1, W5 var2);

    
    private native lh U(Object[] var1);

    
    private native lh C(Object[] var1);

    
    private native mz n(Object[] var1);

    
    private native boolean Q(Object[] var1);

    private boolean y(long l, SI sI) {
        Object object;
        block13: {
            block11: {
                CallSite callSite;
                block12: {
                    SI sI2;
                    block10: {
                        l = b ^ l;
                        callSite = Hitbox.c("\u00c4", (long)-8825250871537794351L, (long)l);
                        try {
                            try {
                                sI2 = sI;
                                if (callSite == false) break block10;
                                if (Hitbox.c("S", (Object)sI2, (long)-8822652047066776940L, (long)l) == false) break block11;
                            }
                            catch (Pl pl) {
                                throw Hitbox.c("\u00c4", (Object)((Object)pl), (long)-8824225944687959162L, (long)l);
                            }
                            sI2 = sI;
                        }
                        catch (Pl pl) {
                            throw Hitbox.c("\u00c4", (Object)((Object)pl), (long)-8824225944687959162L, (long)l);
                        }
                    }
                    try {
                        try {
                            object = Hitbox.c("S", (Object)sI2, (long)-8824018529493330999L, (long)l);
                            if (0L >= l || callSite == false) break block12;
                            if (object) break block11;
                        }
                        catch (Pl pl) {
                            throw Hitbox.c("\u00c4", (Object)((Object)pl), (long)-8824225944687959162L, (long)l);
                        }
                        object = this.F(sI);
                    }
                    catch (Pl pl) {
                        throw Hitbox.c("\u00c4", (Object)((Object)pl), (long)-8824225944687959162L, (long)l);
                    }
                }
                try {
                    if (callSite == false) break block13;
                    if (!object) break block11;
                }
                catch (Pl pl) {
                    throw Hitbox.c("\u00c4", (Object)((Object)pl), (long)-8824225944687959162L, (long)l);
                }
                object = 1;
                break block13;
            }
            object = false;
        }
        return object;
    }

    
    private native void v(Object[] var1);

    
    private native mz f(Object[] var1);

    
    public native bZ o();

    
    public ri S() {
    return this.vanilla;
    }

    
    public ri V() {
    return this.silent;
    }

    
    public native bN J();

    
    public native bN R();

    
    public AQ z() {
    return this.ignoreFriends;
    }

    
    public native AQ R();

    
    public AQ M() {
    return this.onlyForSlots;
    }

    
    public native b0 r();

    
    public AQ E() {
    return this.invisible;
    }

    
    public native AQ v();

    
    public native bN n();

    
    public native AQ J();

    
    public native float o();

    
    public float H() {
    return this.l;
    }

    
    public SI L() {
    return this.J;
    }

    
    public aZ I() {
    return this.G;
    }

    
    private static boolean lambda$raycastRealHit$0(int arg0, SI arg1, int arg2, short arg3, SI arg4) {
    return arg4 == arg1;
    }

    
    private native void lambda$new$1(int var1, short var2, int var3);

    
    private native void lambda$new$0(int var1, int var2, byte var3);

}

 



























































