 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class JumpCircle extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(JumpCircle.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(JumpCircle.class, site, args); }

    private final AB boolSetting;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final bN sliderSetting3;
    private final Aa d;
    private final bN sliderSetting4;
    private final bN sliderSetting5;
    private final AR R;
    private final AG colorSetting;
    private final jO E;
    private final CNw S;
    private final List<iL> n;
    private final Map<CEs, mz> w;

    public JumpCircle() {
        
        super(eu.B("Jump Circle", false, zO.Z));
        this.boolSetting = new AB(this).U(true).G(true).I(true).p(true);
        this.sliderSetting = new bN(this, N9.N( )).N(0.1).j(0.5).B(5.0).F(1.5).P(false  );
        this.sliderSetting2 = new bN(this, N9.N( )).N(0.05).j(0.05).B(2.0).F(0.35).P(false  );
        this.sliderSetting3 = new bN(this, N9.N( )).N(0.01).j(0.01).B(0.5).F(0.12);
        this.sliderSetting4 = new bN(this, N9.N( )).N(25.0).j(100.0).B(1500.0).F(600.0).P(false  );
        this.sliderSetting5 = new bN(this, N9.N( )).N(25.0).j(100.0).B(2000.0).F(700.0).P(false  );
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());

        
        this.d = new Aa(this);
        this.R = new AR(this, () -> false);
        this.E = new jO();
        this.S = new CNw(od.L);
        this.n = new ArrayList<>();
        this.w = new HashMap<>();
        this.boolSetting.T().A(true);
    }

    public void W() {
        super.W();
        this.w(new Object[0]);
    }

    @EventHandler
    public void T(Yr var1) {
        this.w(new Object[0]);
    }

    @EventHandler
    public void j(Y5 param1) {
        block18: {
            long l = b ^ 0x7EFB6D860983L;
            long l2 = l ^ 0x449EA22C8CA0L;
            CallSite callSite = JumpCircle.c("\u00dd", (long)-3930525941137279545L, (long)l);
            try {
                if (!this.k()) {
                    return;
                }
            }
            catch (Pl pl) {
                throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
            }
            J j = cB.u();
            this.w.keySet().removeIf(cEs -> {
                boolean bl;
                block8: {
                    block10: {
                        block9: {
                            l2 = b ^ l2;
                            CallSite callSite = JumpCircle.c("\u00dd", (long)-8853321511362053738L, (long)l2);
                            try {
                                try {
                                    try {
                                        try {
                                            bl = cEs.z();
                                            if (callSite != null) break block8;
                                            if (bl) break block9;
                                        }
                                        catch (Pl pl) {
                                            throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-8853418105043261446L, (long)l2);
                                        }
                                        if (cEs.s() != an.L.j()) break block9;
                                    }
                                    catch (Pl pl) {
                                        throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-8853418105043261446L, (long)l2);
                                    }
                                    bl = j.e(cEs);
                                    if (callSite != null) break block8;
                                }
                                catch (Pl pl) {
                                    throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-8853418105043261446L, (long)l2);
                                }
                                if (bl) break block10;
                            }
                            catch (Pl pl) {
                                throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-8853418105043261446L, (long)l2);
                            }
                        }
                        bl = true;
                        break block8;
                    }
                    bl = false;
                }
                return bl;
            });
            for (CEs cEs2 : an.L.j().d()) {
                block21: {
                    JumpCircle uG2;
                    mz mz2;
                    block22: {
                        CEs cEs3;
                        block19: {
                            block20: {
                                try {
                                    try {
                                        try {
                                            if (callSite != null) break block18;
                                            cEs3 = cEs2;
                                            if (callSite != null) break block19;
                                        }
                                        catch (Pl pl) {
                                            throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                                        }
                                        if (!cEs3.S()) break block20;
                                    }
                                    catch (Pl pl) {
                                        throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                                    }
                                    this.w.put(cEs2, cEs2.f());
                                    if (callSite == null) continue;
                                }
                                catch (Pl pl) {
                                    throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                                }
                            }
                            cEs3 = this.w.remove(cEs2);
                        }
                        if ((mz2 = (mz)cEs3) == null) continue;
                        try {
                            if (cEs2.a() - mz2.W <= (double)0.1f && callSite == null) continue;
                        }
                        catch (Pl pl) {
                            throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                        }
                        O3 o3 = j.j((SI)cEs2);
                        try {
                            try {
                                try {
                                    if (o3 == null) break block21;
                                    uG2 = this;
                                    if (callSite != null) break block22;
                                }
                                catch (Pl pl) {
                                    throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                                }
                                if (!uG2.f(o3)) break block21;
                            }
                            catch (Pl pl) {
                                throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                            }
                            uG2 = this;
                        }
                        catch (Pl pl) {
                            throw JumpCircle.c("\u00dd", (Object)((Object)pl), (long)-3930781964539319381L, (long)l);
                        }
                    }
                    uG2.n.add(new iL(mz2.x(0.0, 0.01, 0.0)));
                }
                if (callSite == null) continue;
            }
            this.n.removeIf(iL2 -> iL2.v.C(this.l(new Object[0])));
        }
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
        block33: {
            block32: {
                block30: {
                    block31: {
                        block29: {
                            local4_4 = JumpCircle.b ^ 56007587821845L;
                            local6_5 = local4_4 ^ 76787622499577L;
                            local8_6 = JumpCircle.c("\u00dd", (long)-5051425316779883183L, (long)local4_4);
                            v0 = local14_7 = this.k();
                            try {
                                if (local8_6 != null) break block29;
                                if (v0 != 0) {
                                }

                            }
                            catch (Pl v1) {
                                throw JumpCircle.c("\u00dd", (Object)v1, (long)-5051558108980487363L, (long)local4_4);
                            }
                            local15_8 = local14_7 ^ JumpCircle.b("p", (int)12034, (long)(8376444471292213491L ^ local4_4));
                            try {
                                if (local8_6 == null) break block30;

                                

                                v0 = local14_7 ^ JumpCircle.b("p", (int)7666, (long)(7239494221103106623L ^ local4_4));
                            }
                            catch (Pl v2) {
                                throw JumpCircle.c("\u00dd", (Object)v2, (long)-5051558108980487363L, (long)local4_4);
                            }
                        }
                        local15_8 = v0;
                        try {
                            if (local8_6 == null) break block30;

                            

                            while (true) {
                                v3 = this.n.isEmpty();
                                v4    = v3;
                                v5 = v3;
                                if (local8_6 != null) break block31;
                                break;
                            }
                        }
                        catch (Pl v6) {
                            throw JumpCircle.c("\u00dd", (Object)v6, (long)-5051558108980487363L, (long)local4_4);
                        }
                        local14_7 = v4   ;
                        if (v5 == 0) {}
                        local15_8 = local14_7 ^ JumpCircle.b("p", (int)13862, (long)(7755610291429122556L ^ local4_4));
                        try {
                            if (local8_6 == null) break block30;

                            

                            v5 = local14_7;
                            v4    = (int)JumpCircle.b("p", (int)31425, (long)(5652542839245991184L ^ local4_4));
                        }
                        catch (Pl v7) {
                            throw JumpCircle.c("\u00dd", (Object)v7, (long)-5051558108980487363L, (long)local4_4);
                        }
                    }
                    local15_8 = v5 ^ v4   ;
                    if (local8_6 != null) {
                        return;
                    }
                }
                switch (local15_8 ^ local14_7 ^ JumpCircle.b("p", (int)31425, (long)(5652542839245991184L ^ local4_4))) {
                    case 2: {
                        continue;
                    }
                    case 1:
                    case 3: {
                        return;
                    }
                    case 0: {
                        local9_9 = C0b.k((pD)this.colorSetting.C()).m();
                        local10_10 = new ArrayList<BT>(this.n.size());
                        local11_11 = this.n.iterator();
                        break;
                    }
                    default: {
                        throw null;
                    }
                }
                while (local11_11.hasNext()) {
                    local12_12 = local11_11.next();
                    if (local8_6 != null) break block32;
                    v8 = new Object[3];
                    v8[2] = local9_9;
                    v8[1] = local6_5;
                    v8[0] = local12_12;
                    local13_13 = this.sliderSetting2(v8);
                    try {
                        if (local13_13 != null) {
                            local10_10.add(local13_13);
                        }
                    }
                    catch (Pl v9) {
                        throw JumpCircle.c("\u00dd", (Object)v9, (long)-5051558108980487363L, (long)local4_4);
                    }
                    if (local8_6 == null) continue;
                }
                try {
                    if (local10_10.isEmpty()) {
                        return;
                    }
                }
                catch (Pl v10) {
                    throw JumpCircle.c("\u00dd", (Object)v10, (long)-5051558108980487363L, (long)local4_4);
                }
            }
            local11_11 = this.d.H();
            local12_12 = this.colorSetting.C();
            try {
                block34: {
                    try {
                        try {
                            this.S.D((pD)local12_12);
                            if (local8_6 != null) break block33;
                            if (this.R.F()) break block34;
                        }
                        catch (Pl v11) {
                            throw JumpCircle.c("\u00dd", (Object)v11, (long)-5051558108980487363L, (long)local4_4);
                        }
                        CFu.m(local10_10, (F6)local11_11, (CNw)this.S, (f_)f_.o);
                        if (local8_6 == null) return;
                    }
                    catch (Pl v12) {
                        throw JumpCircle.c("\u00dd", (Object)v12, (long)-5051558108980487363L, (long)local4_4);
                    }
                }
                CFu.m(local10_10, (F6)local11_11, (CNw)this.S, (f_)f_.P);
            }
            catch (Pl v13) {
                throw JumpCircle.c("\u00dd", (Object)v13, (long)-5051558108980487363L, (long)local4_4);
            }
        }
        local13_13 = this.R.G();
        this.E.r(local13_13.j().O()).I(this.R.j((pD)local12_12)).x(local13_13.R().O()).w(local13_13.F().c());
        ia.N().z().Y(this.E, (Runnable)null);
    }

    private vK J(Object[] param1) {
        block17: {
            block18: {
                block19: {
                    block16: {
                        block15: {
                            block14: {
                                local3_2 = (iL)local1_1[0];
                                local4_3 = (Long)local1_1[1];
                                local4_3 = JumpCircle.b ^ local4_3;
                                local7_4 = local3_2.v.J();
                                local9_5 = this.sliderSetting4.c();
                                local11_6 = this.sliderSetting5.c();
                                local6_7 = JumpCircle.c("\u00dd", (long)3309551702306984281L, (long)local4_3);
                                try {
                                    v0 = local7_4;
                                    if (local6_7 != null) break block14;
                                    v1 = local9_5;
                                    if (-853071702616202544L >= local4_3) {}
                                    if (v0 < v1) {
                                    }

                                }
                                catch (Pl v2) {
                                    throw JumpCircle.c("\u00dd", (Object)v2, (long)3309330331238059829L, (long)local4_3);
                                }
                                v0 = local7_4;
                                if (0L > local4_3) break block14;
                                local15_8 = (float)v0 / (float)local9_5;
                                local13_10 = local16_9 = 1.0f - wK.B((float)(1.0f - local15_8));
                                local14_11 = local16_9;
                                try {
                                    if (local6_7 == null) break block15;

                                    

                                    v3 = local7_4;
                                    v1 = local9_5;

                                    

                                    v0 = v3 - v1;
                                }
                                catch (Pl v4) {
                                    throw JumpCircle.c("\u00dd", (Object)v4, (long)3309330331238059829L, (long)local4_3);
                                }
                            }
                            local15_8 = wK.v((float)((float)v0 / (float)local11_6), (float)0.0f, (float)1.0f);
                            local13_10 = 1.0f + local15_8 * 0.18f;
                            local14_11 = (1.0f - local15_8) * (1.0f - local15_8);
                        }
                        try {
                            try {
                                v5 = local13_10;
                                if (0L > local4_3 || local6_7 != null) break block16;
                                if (!(v5 <= 0.001f)) {
                                }

                            }
                            catch (Pl v6) {
                                throw JumpCircle.c("\u00dd", (Object)v6, (long)3309330331238059829L, (long)local4_3);
                            }
                            v5 = local14_11;
                        }
                        catch (Pl v7) {
                            throw JumpCircle.c("\u00dd", (Object)v7, (long)3309330331238059829L, (long)local4_3);
                        }
                    }
                    try {
                        try {
                            if (local6_7 != null) break block17;
                            v8 = 0.003f;
                            if (local4_3 <= 1L) break block18;
                            if (!(v5 <= v8)) break block19;
                        }
                        catch (Pl v9) {
                            throw JumpCircle.c("\u00dd", (Object)v9, (long)3309330331238059829L, (long)local4_3);
                        }

                        

                        return null;
                    }
                    catch (Pl v10) {
                        throw JumpCircle.c("\u00dd", (Object)v10, (long)3309330331238059829L, (long)local4_3);
                    }
                }
                local15_8 = wK.v((float)((float)local7_4 / (float)this.l(new Object[0])), (float)0.0f, (float)1.0f);
                v11 = this.sliderSetting3.O();
                v8 = 1.0f - 0.5f * local15_8;
            }
            v5 = v11 * v8;
        }
        local16_9 = v5;
        return new vK(local3_2.H, this.sliderSetting.O() * local13_10, this.sliderSetting2.O() * local13_10, 1.0f - local16_9, local16_9, ((Integer)local1_1[2]).intValue(), local14_11);
    }

    private long l(Object[] var1) {
        return this.sliderSetting4.c() + this.sliderSetting5.c();
    }

    private void w(Object[] var1) {
        this.n.clear();
        this.w.clear();
    }

}

 




