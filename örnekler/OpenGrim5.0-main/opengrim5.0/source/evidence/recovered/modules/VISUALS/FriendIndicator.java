 















package recovered.modules.visuals;

import org.jspecify.annotations.Nullable;

public class FriendIndicator extends xC implements F5 {
    private final bN sliderSetting;

    public FriendIndicator() {
        
        super(eu.B("Friend Indicator", false, zO.Z));
        this.sliderSetting = new bN(this, N9.N( )).N(0.1F).j(0.4F).B(1.6F).F(1.2F).P(b);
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
        long l = a ^ 0x4E798FA596BEL;
        CallSite callSite = FriendIndicator.b("\u00c3", (long)-5051421016704156153L, (long)l);
        try {
            if (!this.k()) {
                return;
            }
        }
        catch (Pl pl) {
            throw FriendIndicator.b("\u00c3", (Object)((Object)pl), (long)-5051509225605675849L, (long)l);
        }
        C0D c0D = dw.U();
        bT bT2 = c0D.x(a2.I, a2.g, i3.o);
        for (O3 o3 : j.X()) {
            block9: {
                O3 o32;
                block8: {
                    try {
                        try {
                            o32 = o3;
                            if (callSite != null) break block8;
                            if (!o32.d()) break block9;
                        }
                        catch (Pl pl) {
                            throw FriendIndicator.b("\u00c3", (Object)((Object)pl), (long)-5051509225605675849L, (long)l);
                        }
                        o32 = o3;
                    }
                    catch (Pl pl) {
                        throw FriendIndicator.b("\u00c3", (Object)((Object)pl), (long)-5051509225605675849L, (long)l);
                    }
                }
                SI sI = o32.S();
                mz mz2 = sI.h(j.q()).x(0.0, (double)(sI.T() + this.sliderSetting.O()), 0.0);
                bT2.r(Cut.g((cI)new cI(mz2.l, mz2.W, mz2.T), (s1)s1.B, (cI)new cI(0.1, 0.15, 0.1)), Kf.I);
            }
            if (callSite == null) continue;
        }
    }

}

 




