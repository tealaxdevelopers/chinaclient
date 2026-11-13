 















package recovered.modules.visuals;

import java.util.Iterator;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class TwoDESP extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(TwoDESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(TwoDESP.class, site, args); }

    private final AB boolSetting;
    private final Aj N;
    private final bX o;
    private final QI I;

    public TwoDESP() {
        
        super(eu.B("2D ESP", false, zO.Z));
        this.boolSetting = new AB(this).U(true).G(true).p(true);

        
        this.N = new Aj(this, N9.N( ));
        this.o = (bX)new bX(this, N9.N( )).P(() -> false);
        this.I = new QI();
        this.N.x(this.o);
    }

    @EventHandler
    public void q(Yo param1) {
        block6: {
            long l = a ^ 0x6E841F6BFD13L;
            CallSite callSite = TwoDESP.b("$", (long)3372275117000080097L, (long)l);
            if (this.k()) {
                Di di;
                block5: {
                    Di di2 = yo.i();
                    try {
                        try {
                            di = di2;
                            if (callSite == null) break block5;
                            if (!(di instanceof vx)) break block6;
                        }
                        catch (Pl pl) {
                            throw TwoDESP.b("$", (Object)((Object)pl), (long)3372144741036724347L, (long)l);
                        }
                        di = di2;
                    }
                    catch (Pl pl) {
                        throw TwoDESP.b("$", (Object)((Object)pl), (long)3372144741036724347L, (long)l);
                    }
                }
                vx vx2 = (vx)di;
                ia.N().M().execute(() -> {
                    xe.l((vx)vx2);
                    x9.j((vx)vx2);
                });
            }
        }
    }

    @EventHandler
    public void y(Yr var1) {
        xe.M();
        x9.Q();
    }

    @EventHandler
    public void h(Yl var1) {
        xe.M();
        x9.Q();
    }

    @EventHandler
    public void j(YQ param1) {
        SI sI;
        long l;
        long l2;
        block12: {
            l2 = a ^ 0x5EFC8D3ABE0AL;
            l = l2 ^ 0x21ADEC80C58BL;
            CallSite callSite = TwoDESP.b("$", (long)7914383801021430264L, (long)l2);
            try {
                if (!this.k()) {
                    return;
                }
            }
            catch (Pl pl) {
                throw TwoDESP.b("$", (Object)((Object)pl), (long)7914359180572709730L, (long)l2);
            }
            SI sI2 = yQ.A();
            try {
                try {
                    sI = sI2;
                    if (callSite == null) break block12;
                    if (!(sI instanceof CEs)) return;
                }
                catch (Pl pl) {
                    throw TwoDESP.b("$", (Object)((Object)pl), (long)7914359180572709730L, (long)l2);
                }
                sI = sI2;
            }
            catch (Pl pl) {
                throw TwoDESP.b("$", (Object)((Object)pl), (long)7914359180572709730L, (long)l2);
            }
        }
        CEs cEs = (CEs)sI;
        try {
            if (cEs == an.L.B()) {
                return;
            }
        }
        catch (Pl pl) {
            throw TwoDESP.b("$", (Object)((Object)pl), (long)7914359180572709730L, (long)l2);
        }
        try {
            Object[] objectArray = new Object[2];
            objectArray[1] = l;
            objectArray[0] = cEs;
            if (!this.r(objectArray)) return;
            yQ.n();
            return;
        }
        catch (Pl pl) {
            throw TwoDESP.b("$", (Object)((Object)pl), (long)7914359180572709730L, (long)l2);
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

    public void x(cC var1, J var2, Dw var3) {
        AY[] var10 = new AY[0];

        try {
            if (!this.k()) {
                return;
            }
        } catch (Throwable var27) {
            throw N9.N( );
        }

        xe.a();
        _F var11 = var3.k();
        float var12 = var11.i();
        ea var13 = ea.W(var11);

        try {
            Iterator var14 = var2.X().iterator();

while (true) {
                Iterator var10000 = var14;

                do {
                    if (!var10000.hasNext()) {
                         ;
                    }

                    var10000 = var14;
                } while (var10 == null);

                O3 var15 = (O3)var14.next();

                try {
                    if (var10 == null) {
                        return;
                    }

                    if (!this.boolSetting.f(var15)) {
                        continue;
                    }
                } catch (Throwable var22) {
                    throw N9.N( );
                }

                SI var17 = var15.S();

{
                    try {
                        var29 = var17;
                        if (var10 == null) {
                             ;
                        }

                        if (!(var17 instanceof CEs)) {
                            continue;
                        }
                    } catch (Throwable var25) {
                        throw N9.N( );
                    }

                    var29 = var17;
                }

                CEs var16 = (CEs)var29;

                try {
                    if (x9.K(var16) && var10 != null) {
                        continue;
                    }
                } catch (Throwable var24) {
                    throw N9.N( );
                }

                Object[] var10005 = new Object[]{null, var16, var12};
                var10005[0] = var8;
                Ra var28 = this.X(var10005);

                try {
                    if (var28 == null && var10 != null) {
                        continue;
                    }
                } catch (Throwable var23) {
                    throw N9.N( );
                }

                db var30 = _P.x();
                boolean var10001 = var15.d();
                Object[] var10004 = new Object[]{null, var6};
                var10004[0] = var10001;
                List var18 = var30.n(F(var10004));
                fC.u(var11, var28, var16, var18, false);
                if (var10 == null) {
                    break;
                }
            }
        } catch (Throwable var26) {
            try {
                if (var10 == null || var13 == null) {
                    throw var26;
                }
            } catch (Throwable var20) {
                throw N9.N( );
            }

            try {
                var13.close();
            } catch (Throwable var19) {
                var26.addSuppressed(var19);
            }

            throw var26;
        }

        ea var31;
{
            try {
                var31 = var13;
                if (var10 == null) {
                     ;
                }

                if (var13 == null) {
                    return;
                }
            } catch (Throwable var21) {
                throw N9.N( );
            }

            var31 = var13;
        }

        var31.close();
    }

    @Nullable
    private Ra X(Object[] var1) {
        CEs var2 = (CEs)var1[1];
        float var3 = (Float)var1[2];
        long var4 = (Long)var1[0];
        AY[] var10000 = new AY[0];
        Ra var9 = ia.N().i().K(var2, var3);
        AY[] var8 = var10000;

            if (var8 == null) {
                return var9;
            }

            if (var9 != null) {
                return var9;
            }

        Object[] var10005 = new Object[]{null, null, var3};
        var10005[1] = var6;
        var10005[0] = var2;
        return this.g(var10005);
    }

    @Nullable
    private Ra g(Object[] param1) {
        CEs entity = (CEs) args[0];
        long key = (Long) args[1];
        key = this.a ^ key;
        Object ignored = TwoDESP.c(-2778239629119042212L, key);
        W5 box = E.u(entity, entity.h(((Float) args[2]).floatValue()));
        nf renderer = ia.N().R();
        this.I.W();
        int count = TwoDESP.a(29835, key);
        for (int i = 0; i < count; i++) {
            mz point = new mz((i & 1) != 0 ? box.U : box.Z,
                              (i & 2) != 0 ? box.I : box.p,
                              (i & 4) != 0 ? box.D : box.c);
            eX projected = renderer.f(point);
            if (projected != null) this.I.Z(projected.R, projected.b);
        }
        return this.I.z();
    }

    private boolean r(Object[] param1) {
        block27: {
            block26: {
                block24: {
                    local2_2 = (Long)local1_1[1];
                    local5_3 = (local2_2 = TwoDESP.a ^ local2_2) ^ 43667922100546L;
                    local8_4 = _P.l().V((CEs)local1_1[0]);
                    v0 = new Object[2];
                    v0[1] = local5_3;
                    v0[0] = local8_4;
                    local9_5 = _P.x().n(TwoDESP.F(v0)).iterator();
                    local7_6 = TwoDESP.b("$", (long)8899359514471559085L, (long)local2_2);
                    do {
                        block25: {
                            block23: {
                                block22: {
                                    if (local9_5.hasNext() == false) return false;
                                    local10_7 = (x5)local9_5.next();
                                    try {
                                        try {
                                            v1 = local10_7;
                                            if (local7_6 == null) break block22;
                                            v2 = v1 instanceof xz;
                                            if (local7_6 == null) return v2;
                                        }
                                        catch (Pl v3) {
                                            throw TwoDESP.b("$", (Object)v3, (long)8899141241632867639L, (long)local2_2);
                                        }
                                        if (!v2) continue;
                                    }
                                    catch (Pl v4) {
                                        throw TwoDESP.b("$", (Object)v4, (long)8899141241632867639L, (long)local2_2);
                                    }
                                    v1 = local10_7;
                                }
                                local11_8 = (xz)v1;
                                v5 = local12_9 = local11_8.d();
                                try {
                                    if (local7_6 == null) break block23;
                                    if (v5 != 0) {
                                    }

                                }
                                catch (Pl v6) {
                                    throw TwoDESP.b("$", (Object)v6, (long)8899141241632867639L, (long)local2_2);
                                }
                                v7 = local12_9;
                                v8 = TwoDESP.a("f", (int)18775, (long)(2260081403817743009L ^ local2_2));
                                if (local2_2 <= 1L) {}
                                local13_10 = v7 ^ v8;
                                try {
                                    if (local7_6 != null) break block24;

                                    

                                    v7 = local12_9;
                                    v8 = TwoDESP.a("f", (int)29128, (long)(8393284014994090542L ^ local2_2));

                                    

                                    v5 = v7 ^ v8;
                                }
                                catch (Pl v9) {
                                    throw TwoDESP.b("$", (Object)v9, (long)8899141241632867639L, (long)local2_2);
                                }
                            }
                            local13_10 = v5;
                            try {
                                if (local7_6 != null) break block24;

                                

                                while (true) {
                                    v10 = local11_8.w();
                                    v11    = v10;
                                    v12 = v10;
                                    if (local7_6 == null) break block25;
                                    if (0L >= local2_2) break block26;
                                    break;
                                }
                            }
                            catch (Pl v13) {
                                throw TwoDESP.b("$", (Object)v13, (long)8899141241632867639L, (long)local2_2);
                            }
                            local12_9 = v11   ;
                            if (local2_2 < -6016198839063895533L) {}
                            if (v12 == 0) {}
                            v14 = local12_9;
                            if (local2_2 <= 0L) break block27;
                            local13_10 = v14 ^ TwoDESP.a("f", (int)25940, (long)(1030501041487249085L ^ local2_2));
                            try {
                                if (local7_6 != null) break block24;

                                

                                v12 = local12_9;

                                

                                v11    = (int)TwoDESP.a("f", (int)21179, (long)(5592848554692036958L ^ local2_2));
                            }
                            catch (Pl v15) {
                                throw TwoDESP.b("$", (Object)v15, (long)8899141241632867639L, (long)local2_2);
                            }
                        }
                        v14 = v12 ^ v11   ;
                        if (0L >= local2_2) break block27;
                        local13_10 = v14;
                        try {
                            if (local7_6 != null) break block24;
                            return true;
                        }
                        catch (Pl v16) {
                            throw TwoDESP.b("$", (Object)v16, (long)8899141241632867639L, (long)local2_2);
                        }
                    } while (local7_6 != null);
                    return false;
                }
                v17 = local13_10 ^ local12_9;
                v18 = TwoDESP.a("f", (int)25940, (long)(1030501041487249085L ^ local2_2));
            }
            v14 = v17 ^ v18;
        }
        switch (v14) {
            case 3: {
                continue;
            }
            case 0: {
                return true;
            }
            case 1:
            case 2: {
                return false;
            }
        }
        throw null;
    }

    private static nx F(Object[] var0) {
        long var1 = (Long)var0[1];
        boolean var3 = (Boolean)var0[0];

            if (var3) {
                return nx.W;
            }

        return nx.j;
    }

}

 




