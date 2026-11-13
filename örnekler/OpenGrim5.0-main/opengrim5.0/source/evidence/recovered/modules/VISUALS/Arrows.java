 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class Arrows extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Arrows.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Arrows.class, site, args); }

    private static final vQ p;
    private static final vQ s;
    private final AB boolSetting;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final List<b3> O;
    private float J;
    private final ZE c;
    private final Le F;

    public Arrows() {
        
        super(eu.B("Arrows", false, zO.Z));
        this.boolSetting = new AB(this).U(true);
        this.sliderSetting = new bN(this, N9.N( )).N(0.1).j(1.0).B(10.0).F(3.0);
        this.sliderSetting2 = new bN(this, N9.N( )).N(1.0).j(40.0).B(200.0).F(100.0);
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());
        this.colorSetting2 = new AG(this, N9.N( )).w(Kf.I);

        
        this.O = new ArrayList<>();
        this.c = new ZE();
        this.F = this.c.e(0.0F);
        this.boolSetting.J().O();
    }

    public void W() {
        super.W();
        this.O.clear();
    }

    @EventHandler
    public void b(Y5 param1) {
        block23: {
            local2_2 = Arrows.a ^ 2186105310053L;
            v0 = local2_2 ^ 101132157687522L;
            local4_3 = (int)(v0 >>> 48);
            local5_4 = (int)(v0 << 16 >>> 48);
            local6_5 = (int)(v0 << 32 >>> 32);
            local7_6 = Arrows.b("\u00e8", (long)1996201950143802549L, (long)local2_2);
            try {
                if (!this.k()) {
                    return;
                }
            }
            catch (Pl v1) {
                throw Arrows.b("\u00e8", (Object)v1, (long)1995956515086859775L, (long)local2_2);
            }
            local8_7 = new HashSet<SI>();
            local9_8 = cB.u().X().iterator();
            while (local9_8.hasNext()) {
                v2    = local9_8.next();
                if (local7_6 == null) {
                    block21: {
                        block22: {
                            local10_9 = (O3)v2   ;
                            try {
                                try {
                                    if (local7_6 != null) break block21;
                                    if (this.boolSetting.f(local10_9)) break block22;
                                }
                                catch (Pl v3) {
                                    throw Arrows.b("\u00e8", (Object)v3, (long)1995956515086859775L, (long)local2_2);
                                }
                                if (local7_6 == null) continue;
                            }
                            catch (Pl v4) {
                                throw Arrows.b("\u00e8", (Object)v4, (long)1995956515086859775L, (long)local2_2);
                            }
                        }
                        local8_7.add(local10_9.S());
                    }
                    if (local7_6 == null) continue;
                }

            }
            local9_8 = local8_7.iterator();
            while (local9_8.hasNext()) {
                block25: {
                    block24: {
                        local10_9 = (SI)local9_8.next();
                        try {
                            try {
                                try {
                                    if (local7_6 != null) break block23;
                                    v5 = this;
                                    if (local7_6 != null) break block24;
                                }
                                catch (Pl v6) {
                                    throw Arrows.b("\u00e8", (Object)v6, (long)1995956515086859775L, (long)local2_2);
                                }
                                if (!v5.O.stream().noneMatch((Predicate<b3>)null)) break block25;
                            }
                            catch (Pl v7) {
                                throw Arrows.b("\u00e8", (Object)v7, (long)1995956515086859775L, (long)local2_2);
                            }
                            v5 = this;
                        }
                        catch (Pl v8) {
                            throw Arrows.b("\u00e8", (Object)v8, (long)1995956515086859775L, (long)local2_2);
                        }
                    }
                    v5.O.add(new b3((SI)local10_9));
                }
                if (local7_6 == null) continue;
            }
            local9_8 = this.O.iterator();
        }
        do {
            try {
                if (!local9_8.hasNext()) break;
                v2    = local9_8.next();
            }
            catch (Pl v9) {
                throw Arrows.b("\u00e8", (Object)v9, (long)1995956515086859775L, (long)local2_2);
            }

            

            local10_9 = (b3)v2   ;
            try {
                if (local8_7.contains(local10_9.F)) continue;
                local10_9.O = Arrows.a("b", (int)27790, (long)(1892412039863742372L ^ local2_2));
            }
            catch (Pl v10) {
                throw Arrows.b("\u00e8", (Object)v10, (long)1995956515086859775L, (long)local2_2);
            }
        } while (local7_6 == null);
    }

    @EventHandler
    public void H(YY param1) {
        block9: {
            block8: {
                local2_2 = Arrows.a ^ 98539017928199L;
                local4_3 = Arrows.b("\u00e8", (long)3373679334575069655L, (long)local2_2);
                local5_4 = local1_1.A().m();
                try {
                    try {
                        if (local4_3 != null) break block8;
                        if (local5_4) {
                        }

                    }
                    catch (Pl v0) {
                        throw Arrows.b("\u00e8", (Object)v0, (long)3373573811832080541L, (long)local2_2);
                    }
                    this.J = 120.0f + (float)(ia.N().L().H() * Arrows.a("b", (int)4526, (long)(1563511675262560253L ^ local2_2)));
                }
                catch (Pl v1) {
                    throw Arrows.b("\u00e8", (Object)v1, (long)3373573811832080541L, (long)local2_2);
                }
            }
            try {
                if (local4_3 == null) break block9;

                

                this.J = 0.0f;
            }
            catch (Pl v2) {
                throw Arrows.b("\u00e8", (Object)v2, (long)3373573811832080541L, (long)local2_2);
            }
        }
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.W) {
                return oD.r;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        vQ vQ2;
        float f;
        Le le;
        long l = a ^ 0x5DBD7D9A6933L;
        CallSite callSite = Arrows.b("\u00e8", (long)-5051434210416472349L, (long)l);
        try {
            if (!this.k()) {
                return;
            }
        }
        catch (Pl pl) {
            throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
        }
        _F _F2 = dw.k();
        nW nW2 = G6.y();
        float f2 = nW2.sY() / 2.0f;
        float f3 = nW2.s8() / 2.0f;
        float f4 = _F2.i();
        float f5 = this.sliderSetting.O();
        float f6 = this.sliderSetting2.O();
        try {
            le = this.F;
            f = this.J;
            vQ2 = this.J > 0.0f ? p : s;
        }
        catch (Pl pl) {
            throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
        }
        le.s(f, (t)vQ2);
        float f7 = this.F.D();
        Iterator<b3> iterator = this.O.iterator();
        while (iterator.hasNext()) {
            block17: {
                b3 b32;
                block16: {
                    pD pD2;
                    block14: {
                        block15: {
                            b32 = iterator.next();
                            pD2 = this.colorSetting.C();
                            SI sI = b32.F;
                            try {
                                if (callSite != null) break block14;
                                if (!(sI instanceof CEs)) break block15;
                            }
                            catch (Pl pl) {
                                throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
                            }
                            CEs cEs = (CEs)sI;
                            try {
                                if (callSite != null) break block14;
                                if (!_P.l().V(cEs)) break block15;
                            }
                            catch (Pl pl) {
                                throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
                            }
                            pD2 = this.colorSetting2.C();
                        }
                        _F2.l();
                    }
                    Object[] objectArray = new Object[2];
                    objectArray[1] = Float.valueOf(f4);
                    objectArray[0] = b32.F;
                    float f8 = this.f(objectArray) - an.L.B().a();
                    _F2.w(f2, f3, f8);
                    float f9 = f5 * 10.0f;
                    float f10 = f3 - f6 - f7;
                    try {
                        try {
                            if (callSite != null) break block16;
                            b32.O(_F2, f2, f10, f9, pD2);
                            _F2.k();
                            if (!b32.l()) break block17;
                        }
                        catch (Pl pl) {
                            throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
                        }
                        iterator.remove();
                    }
                    catch (Pl pl) {
                        throw Arrows.b("\u00e8", (Object)((Object)pl), (long)-5051539453395509335L, (long)l);
                    }
                }
                b32.f.n();
            }
            if (callSite == null) continue;
        }
    }

    private float f(Object[] var1) {
        float var3 = (Float)var1[1];
        mz var4 = an.L.B().h(var3);
        mz var5 = ((SI)var1[0]).h(var3);
        double var6 = var5.l - var4.l;
        double var8 = var5.T - var4.T;
        return (-(Math.atan2(var6, var8) * (180.0 / Math.PI)));
    }

}

 




