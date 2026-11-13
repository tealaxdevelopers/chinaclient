 















package recovered.modules.visuals;

import org.jspecify.annotations.Nullable;

public class EntityESP extends xC implements F5 {
    private final AB boolSetting;
    private final AQ modeSetting;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final AG colorSetting3;
    private final AG colorSetting4;
    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;

    public EntityESP() {
        
        super(eu.B("Entity ESP", false, zO.Z));
        this.boolSetting = new AB(this).G(true);
        this.modeSetting = new AQ(this, N9.N( )).A(false);
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());
        this.colorSetting2 = new AG(this, N9.N( )).Y(_P.y().e().z().c(0.5));
        this.colorSetting3 = new AG(this, N9.N( )).w(Kf.I);
        this.colorSetting4 = new AG(this, N9.N( )).w(Kf.I.k(0.5));
        this.selectSetting = new bZ(this, N9.N( ));
        this.modeEntry = new ri(this.selectSetting, N9.N( ));
        this.modeEntry2 = new ri(this.selectSetting, N9.N( )).a();
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.R;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        long l = a ^ 0x468766BD46FBL;
        CallSite callSite = EntityESP.b("\u00a5", (long)-5051422134331232787L, (long)l);
        try {
            if (!this.k()) {
                return;
            }
        }
        catch (Pl pl) {
            throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
        }
        C0D c0D = dw.U();
        bT bT2 = c0D.x(a2.s, a2.O((pD)this.colorSetting.C(), (boolean)true), i3.Z);
        bT bT3 = c0D.x(a2.s, a2.O((pD)this.colorSetting3.C(), (boolean)true), i3.Z);
        bT bT4 = c0D.x(a2.j, a2.O((pD)this.colorSetting2.C(), (boolean)true), i3.Z);
        bT bT5 = c0D.x(a2.j, a2.O((pD)this.colorSetting4.C(), (boolean)true), i3.Z);
        hq hq2 = (hq)_P.w().m(hq.class);
        for (O3 o3 : j.X()) {
            block28: {
                bT bT6;
                boolean bl;
                Cut cut;
                block27: {
                    bT bT7;
                    W5 w5;
                    block25: {
                        hq hq3;
                        block26: {
                            boolean bl2;
                            block24: {
                                try {
                                    if (!this.boolSetting.f(o3) && callSite != null) continue;
                                }
                                catch (Pl pl) {
                                    throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                                }
                                w5 = o3.f();
                                try {
                                    try {
                                        try {
                                            bl2 = this.modeEntry2.P();
                                            if (callSite == null) break block24;
                                            if (!bl2) break block25;
                                        }
                                        catch (Pl pl) {
                                            throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                                        }
                                        hq3 = hq2;
                                        if (callSite == null) break block26;
                                    }
                                    catch (Pl pl) {
                                        throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                                    }
                                    bl2 = hq3.L();
                                }
                                catch (Pl pl) {
                                    throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                                }
                            }
                            if (!bl2) break block25;
                            hq3 = hq2;
                        }
                        float f = hq3.d(o3.S());
                        w5 = w5.Y((double)f);
                    }
                    cut = a2.e((W5)w5);
                    try {
                        bT7 = o3.d() ? bT3 : bT2;
                    }
                    catch (Pl pl) {
                        throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                    }
                    try {
                        try {
                            bT7.r(cut, od.T);
                            bl = (Boolean)this.modeSetting.f();
                            if (callSite == null) break block27;
                            if (!bl) break block28;
                        }
                        catch (Pl pl) {
                            throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                        }
                        bl = o3.d();
                    }
                    catch (Pl pl) {
                        throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                    }
                }
                try {
                    bT6 = bl ? bT5 : bT4;
                }
                catch (Pl pl) {
                    throw EntityESP.b("\u00a5", (Object)((Object)pl), (long)-5051555384680818993L, (long)l);
                }
                bT6.r(cut, od.T.k(0.5));
            }
            if (callSite != null) continue;
        }
    }

}

 




