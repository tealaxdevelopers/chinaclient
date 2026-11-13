 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class FakeLag extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(FakeLag.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(FakeLag.class, site, args); }

    
    private final bZ mode; 
    private final ri normal; 
    private final ri lagRange; 
    private final bJ packetInterval; 
    private final bJ lagRangeDistance; 
    private final AQ resetOnKnockback; 
    private final bN resetTime; 
    private final AQ resetOnExplosion; 
    private final AQ resetOnHealthUpdate; 

    
    private PW v;
    private aZ o;
    private nI d;
    private mz M;
    private int f;
    private W5 Z;
    private boolean X;

    public FakeLag() {
        super(eu.B(18, false, zO.c).A(false));
        this.mode = new bZ(this, "Mode");
        this.normal = new ri(this.mode, "Normal");
        this.lagRange = new ri(this.mode, "Lag Range");
        this.packetInterval = new bJ(this, "Packet Interval"); 
        this.lagRangeDistance = new bJ(this, "Lag Range Distance"); 
        this.resetOnKnockback = new AQ(this, "Reset On Knockback");
        this.resetTime = new bN(this, "Reset Time"); 
        this.resetOnExplosion = new AQ(this, "Reset On Explosion");
        this.resetOnHealthUpdate = new AQ(this, "Reset On Health Update");
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void n(Yr var1);

    @EventHandler
    
    public native void Z(Jb var1);

    @EventHandler
    
    public native void U(Yo var1);

    
    private native void l(Object[] var1);

    
    private native boolean y(long var1, YW var3);

    @EventHandler
    
    public native void K(Y5 var1);

    @Nullable
    
    public native oD f(cC var1);

    public void x(cC param1, J param2, Dw param3) {
        float f;
        long l;
        long l2;
        block18: {
            FakeLag hF2;
            block16: {
                block17: {
                    CallSite callSite;
                    block14: {
                        block15: {
                            block12: {
                                block13: {
                                    l2 = a ^ 0x39006C7B9A43L;
                                    l = l2 ^ 0x62C8341F195EL;
                                    callSite = FakeLag.c("A", (long)-5047041356945556935L, (long)l2);
                                    try {
                                        try {
                                            hF2 = this;
                                            if (callSite != false) break block12;
                                            if (FakeLag.c("\u00ef", (Object)((Object)hF2), (long)-5047088077275237904L, (long)l2) != false) break block13;
                                        }
                                        catch (Pl pl) {
                                            throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                                        }
                                        return;
                                    }
                                    catch (Pl pl) {
                                        throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                                    }
                                }
                                hF2 = this;
                            }
                            try {
                                try {
                                    if (callSite != false) break block14;
                                    if (FakeLag.c("\u00ef", (Object)hF2.v, (long)-5044278037595694881L, (long)l2) != false) break block15;
                                }
                                catch (Pl pl) {
                                    throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                                }
                                return;
                            }
                            catch (Pl pl) {
                                throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                            }
                        }
                        hF2 = this;
                    }
                    try {
                        try {
                            if (callSite != false) break block16;
                            if (hF2.f > 0) break block17;
                        }
                        catch (Pl pl) {
                            throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                        }
                        f = 1.0f;
                        break block18;
                    }
                    catch (Pl pl) {
                        throw FakeLag.c("A", (Object)((Object)pl), (long)-5044413840515961487L, (long)l2);
                    }
                }
                hF2 = this;
            }
            f = (float)Math.min((long)FakeLag.c("\u00ef", (Object)hF2.o, (long)-5049812190152567184L, (long)l2), (long)this.f) / (float)this.f;
        }
        float f2 = f;
        CallSite callSite = FakeLag.c("\u00ef", (Object)FakeLag.c("A", (long)-5046440707118808408L, (long)l2), (float)f2, (float)1.0f, (float)0.5f, (float)0.0f, (long)-5049758112249286562L, (long)l2);
        FakeLag.c("\u00ef", (Object)dw, () -> this.lambda$submit$0((br)callSite, j, l), (long)-5047636813133501441L, (long)l2);
    }

    
    private native void k(Object[] var1);

    
    private native boolean f(Object[] var1);

    private zr x(Object[] var1) {
        long l = (Long)objectArray[0];
        l = a ^ l;
        return (zr)FakeLag.c("\u00ef", (Object)eC.y(zr.class), (Object)this.lagRangeDistance, (long)2853901470308674241L, (long)l).L((Wg)FakeLag.c("\u00ea", (long)2853512740765703634L, (long)l)).N();
    }

    
    private native void U(Object[] var1);

    
    public native bZ O();

    
    public ri D() {
    return this.normal;
    }

    
    public native ri O();

    
    public bJ o() {
    return this.packetInterval;
    }

    
    public bJ P() {
    return this.lagRangeDistance;
    }

    
    public native AQ v();

    
    public bN b() {
    return this.resetTime;
    }

    
    public AQ E() {
    return this.resetOnExplosion;
    }

    
    public AQ e() {
    return this.resetOnHealthUpdate;
    }

    
    public PW G() {
    return this.v;
    }

    
    public native aZ v();

    
    public native nI N();

    
    public mz M() {
    return this.M;
    }

    
    public native int f();

    
    public native W5 N();

    
    public boolean d() {
    return (this.X != 0);
    }

}

 
























































