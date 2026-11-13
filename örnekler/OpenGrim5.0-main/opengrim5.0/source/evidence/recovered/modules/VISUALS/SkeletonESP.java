 















package recovered.modules.visuals;

import org.jspecify.annotations.Nullable;

public class SkeletonESP extends xC implements F5 {
    private final AB boolSetting;
    private final AG colorSetting;
    private final bN sliderSetting;

    public SkeletonESP() {
        
        super(eu.B("Skeleton ESP", false, zO.Z));
        this.boolSetting = new AB(this).G(true).p(true);
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());
        this.sliderSetting = new bN(this, N9.N( )).N(0.1).j(1.0).B(3.0).F(1.0);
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
        long l = a ^ 0x17B89D4F8858L;
        CallSite callSite = SkeletonESP.b("\u00cf", (long)-5051439649588571382L, (long)l);
        try {
            if (!this.k()) {
                return;
            }
        }
        catch (Pl pl) {
            throw SkeletonESP.b("\u00cf", (Object)((Object)pl), (long)-5051493414372321228L, (long)l);
        }
        float f = j.q();
        float f2 = this.sliderSetting.O();
        C0D c0D = dw.U();
        bT bT2 = c0D.x(a2.L, a2.r((pD)this.colorSetting.C()), i3.Z);
        for (O3 o3 : j.X()) {
            block8: {
                block9: {
                    try {
                        try {
                            if (callSite == null) break block8;
                            if (this.boolSetting.f(o3)) break block9;
                        }
                        catch (Pl pl) {
                            throw SkeletonESP.b("\u00cf", (Object)((Object)pl), (long)-5051493414372321228L, (long)l);
                        }
                        if (callSite != null) continue;
                    }
                    catch (Pl pl) {
                        throw SkeletonESP.b("\u00cf", (Object)((Object)pl), (long)-5051493414372321228L, (long)l);
                    }
                }
                ia.N().i().P((CEs)o3.S(), f, bT2, od.T, f2);
            }
            if (callSite != null) continue;
        }
    }

}

 




