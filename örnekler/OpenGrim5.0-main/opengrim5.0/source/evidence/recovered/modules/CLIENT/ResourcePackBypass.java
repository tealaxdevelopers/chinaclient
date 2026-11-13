 















package recovered.modules.client;

public class ResourcePackBypass extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(ResourcePackBypass.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(ResourcePackBypass.class, site, args); }

    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;
    private final bF keybindSetting;

    public ResourcePackBypass() {
        
        super(eu.B("Resource Pack Bypass", true, zO.r));
        this.selectSetting = new bZ(this, N9.N( ));
        this.modeEntry = new ri(this.selectSetting, N9.N( ));
        this.modeEntry2 = new ri(this.selectSetting, N9.N( ));
        this.keybindSetting = new bF(this, N9.N( ));

    }

    
    public native void W();   

    @EventHandler
    public void m(Yo param1) {
        ResourcePackBypass xm2;
        yA yA2;
        CallSite callSite;
        int n;
        int n2;
        int n3;
        long l;
        int n4;
        int n5;
        int n6;
        long l2;
        block12: {
            block13: {
                CallSite callSite2;
                CallSite callSite3;
                long l3;
                block11: {
                    long l4 = l2 = a ^ 0x6D119954009DL;
                    l3 = l4 ^ 0x1DD7477D96DEL;
                    long l5 = l4 ^ 0x6C7BA59B954DL;
                    n6 = (int)(l5 >>> 48);
                    n5 = (int)(l5 << 16 >>> 32);
                    n4 = (int)(l5 << 48 >>> 48);
                    l = l4 ^ 0xFC5DDB5CF15L;
                    long l6 = l4 ^ 0x41513D165E27L;
                    n3 = (int)(l6 >>> 48);
                    n2 = (int)(l6 << 16 >>> 32);
                    n = (int)(l6 << 48 >>> 48);
                    callSite = ResourcePackBypass.c("G", (Object)yo, (long)-7197339553959925361L, (long)l2);
                    callSite3 = ResourcePackBypass.c("\u00e7", (long)-7197967441554850640L, (long)l2);
                    try {
                        try {
                            callSite2 = callSite;
                            if (callSite3 == null) break block11;
                            if (!(callSite2 instanceof yA)) return;
                        }
                        catch (Pl pl) {
                            throw ResourcePackBypass.c("\u00e7", (Object)((Object)pl), (long)-7197478260066692672L, (long)l2);
                        }
                        callSite2 = callSite;
                    }
                    catch (Pl pl) {
                        throw ResourcePackBypass.c("\u00e7", (Object)((Object)pl), (long)-7197478260066692672L, (long)l2);
                    }
                }
                yA2 = (yA)callSite2;
                try {
                    if (callSite3 == null) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw ResourcePackBypass.c("\u00e7", (Object)((Object)pl), (long)-7197478260066692672L, (long)l2);
                }
                try {
                    try {
                        xm2 = this;
                        if (callSite3 == null) break block12;
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l3;
                        if (xm2.l(objectArray)) break block13;
                        return;
                    }
                    catch (Pl pl) {
                        throw ResourcePackBypass.c("\u00e7", (Object)((Object)pl), (long)-7197478260066692672L, (long)l2);
                    }
                }
                catch (Pl pl) {
                    throw ResourcePackBypass.c("\u00e7", (Object)((Object)pl), (long)-7197478260066692672L, (long)l2);
                }
            }
            ResourcePackBypass.c("G", (Object)yo, (boolean)true, (long)-7198186992743068578L, (long)l2);
            xm2 = this;
        }
        callSite = ResourcePackBypass.c("\u00e7", (Object)((Object)xm2), (long)-7198250839579239789L, (long)l2).q(ResourcePackBypass.c("G", (Object)yA2, (long)-7198463409817343423L, (long)l2)).c(() -> this.lambda$onPacket$0((short)n3, n2, (char)n, yA2)).v(j).c(() -> this.lambda$onPacket$1(yA2, (short)n6, n5, (char)n4)).n();
        ResourcePackBypass.c("G", (Object)ResourcePackBypass.c("\u00e7", (long)-7197923840363494955L, (long)l2), (long)-7198634764254820368L, (long)l2).execute(() -> ResourcePackBypass.lambda$onPacket$2(l, (Wc)callSite));
    }

    
    private native void F(Object[] var1);   

    
    private native boolean l(Object[] var1);   

    
    private native boolean P(Object[] var1);   

    
    private native boolean x(Object[] var1);   

    
    private native String k(Object[] var1);   

    
    private native String s(Object[] var1);   

    
    private native boolean H(Object[] var1);   

    
    private native boolean Q(Object[] var1);   

    
    public native bZ D();   

    
    public native ri u();   

    
    public native ri b();   

    
    public native bF p();   
}

 








































