 















package recovered.modules.visuals;

import java.util.concurrent.CopyOnWriteArrayList;
import org.jspecify.annotations.Nullable;

public class PopChams extends xC implements F5 {
    private final AB boolSetting;
    private final bZ selectSetting;
    private final QU h;
    private final AG colorSetting;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final CopyOnWriteArrayList<Rm> V;
    private final a9 E;
    private static String[] O;

    public PopChams() {
        
        super(eu.B("Pop Chams", false, zO.Z));
        this.boolSetting = new AB(this).U(true).G(true).I(true).p(true);
        this.selectSetting = new bZ(this, N9.N( ));
        this.colorSetting = new AG(this, N9.N( )).w(C0b.S(_P.y().e().z())).F(false);
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(10.0).F(3.0).P(c);
        this.sliderSetting2 = new bN(this, N9.N( )).N(0.01).j(-2.0).B(2.0).F(0.4);

        
        this.h = new QU(this, this.selectSetting);
        this.V = new CopyOnWriteArrayList<>();
        this.E = ia.N().z().a();
        this.boolSetting.T().A(true);

    }

    @EventHandler
    public void b(Y5 param1) {
        PopChams uX;
        block4: {
            block5: {
                long l = a ^ 0x5A97BDBB88E4L;
                CallSite callSite = PopChams.b("\u00d9", (long)-5919540872956746904L, (long)l);
                try {
                    try {
                        uX = this;
                        if (callSite == null) break block4;
                        if (uX.k()) break block5;
                    }
                    catch (Pl pl) {
                        throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-5919454919995005013L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-5919454919995005013L, (long)l);
                }
            }
            uX = this;
        }
        uX.V.forEach(rm -> rm.n(this.V));
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.Q;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC var1, J var2, Dw var3) {
        try {
            if (!this.k()) {
                return;
            }
        } catch (Pl var5) {
            throw a(var5);
        }

        float var4 = var2.q();
        ia.N().z().w(this.E, () -> this.boolSetting(new Object[]{var4}));
        var3.J(() -> {
            this.h.Z(this.E, true);
            this.V.forEach(var1x -> var1x.G.Z((Double)this.sliderSetting2.f() / 50.0));
        });
    }

    private void z(Object[] var1) {
        float var2 = (Float)var1[0];
        od var3 = C0b.k(this.colorSetting.C());
        this.V.forEach(var2x -> var2x.G.G(var3.k(var2x.v()), var2));
    }

    @EventHandler
    public void R(Yo param1) {
        block16: {
            Di di;
            long l;
            block18: {
                vx vx2;
                Di di2;
                CallSite callSite;
                long l2;
                block17: {
                    Di di3;
                    block15: {
                        l2 = a ^ 0x699C7AA1B894L;
                        l = l2 ^ 0x4B5D507B3648L;
                        callSite = PopChams.b("\u00d9", (long)-7085952237354364136L, (long)l2);
                        try {
                            if (!this.k()) {
                                return;
                            }
                        }
                        catch (Pl pl) {
                            throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                        }
                        di2 = yo.i();
                        try {
                            try {
                                di3 = di2;
                                if (callSite == null) break block15;
                                if (!(di3 instanceof vx)) break block16;
                            }
                            catch (Pl pl) {
                                throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                            }
                            di3 = di2;
                        }
                        catch (Pl pl) {
                            throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                        }
                    }
                    vx vx3 = (vx)di3;
                    try {
                        try {
                            vx2 = vx3;
                            if (callSite == null) break block17;
                            if (vx2.u() != Do.U) break block16;
                        }
                        catch (Pl pl) {
                            throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                        }
                        vx2 = vx3;
                    }
                    catch (Pl pl) {
                        throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                    }
                }
                di2 = vx2.a((il)an.L.j());
                try {
                    try {
                        di = di2;
                        if (callSite == null) break block18;
                        if (!(di instanceof CEs)) break block16;
                    }
                    catch (Pl pl) {
                        throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                    }
                    di = di2;
                }
                catch (Pl pl) {
                    throw PopChams.b("\u00d9", (Object)((Object)pl), (long)-7085872954577758245L, (long)l2);
                }
            }
            CEs cEs = (CEs)di;
            ia.N().M().execute(() -> {
                long l2 = (l = a ^ l) ^ 0x29297DD5F6D3L;
                Object[] objectArray = new Object[2];
                objectArray[1] = cEs;
                objectArray[0] = l2;
                this.W(objectArray);
            });
        }
    }

    private void W(Object[] param1) {
        PopChams uX;
        CEs cEs;
        block9: {
            block10: {
                CallSite callSite;
                long l;
                block8: {
                    l = (Long)objectArray[0];
                    cEs = (CEs)objectArray[1];
                    l = a ^ l;
                    callSite = PopChams.b("\u00d9", (long)6715642816446665603L, (long)l);
                    try {
                        try {
                            uX = this;
                            if (callSite == null) break block8;
                            if (!uX.k()) return;
                        }
                        catch (Pl pl) {
                            throw PopChams.b("\u00d9", (Object)((Object)pl), (long)6715586550475167552L, (long)l);
                        }
                        uX = this;
                    }
                    catch (Pl pl) {
                        throw PopChams.b("\u00d9", (Object)((Object)pl), (long)6715586550475167552L, (long)l);
                    }
                }
                try {
                    try {
                        if (callSite == null) break block9;
                        if (uX.z.f(new O3((SI)cEs, (SI)_P.l().N()))) break block10;
                        return;
                    }
                    catch (Pl pl) {
                        throw PopChams.b("\u00d9", (Object)((Object)pl), (long)6715586550475167552L, (long)l);
                    }
                }
                catch (Pl pl) {
                    throw PopChams.b("\u00d9", (Object)((Object)pl), (long)6715586550475167552L, (long)l);
                }
            }
            uX = this;
        }
        uX.V.add(new Rm(this, ia.N().i().B(cEs)));
    }

    public static void I(String[] var0) {
        O = var0;
    }

    public static String[] N() {
        return O;
    }

}

 




