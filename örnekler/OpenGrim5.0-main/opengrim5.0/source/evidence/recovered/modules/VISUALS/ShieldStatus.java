 















package recovered.modules.visuals;

import org.jspecify.annotations.Nullable;

public class ShieldStatus extends xC implements F5 {
    private final AQ modeSetting;
    private final AQ modeSetting2;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final AG colorSetting3;

    public ShieldStatus() {
        
        super(eu.B("Shield Status", false, zO.Z));
        this.modeSetting = new AQ(this, N9.N( )).A(false);
        this.modeSetting2 = new AQ(this, N9.N( ));
        this.colorSetting = new AG(this, N9.N( )).w(od.D).F(false);
        this.colorSetting2 = new AG(this, N9.N( )).w(od.D).F(false);
        this.colorSetting3 = new AG(this, N9.N( )).w(od.j).F(false);
    }

    public od u(CEs param1) {
        float f;
        boolean bl;
        CFE cFE;
        long l;
        block24: {
            boolean bl2;
            block25: {
                od od2;
                block26: {
                    Object object;
                    CallSite callSite;
                    block22: {
                        block23: {
                            block21: {
                                Object object2;
                                block20: {
                                    l = a ^ 0x2D180912E23EL;
                                    callSite = ShieldStatus.b("\u00d3", (long)-6740011553509975361L, (long)l);
                                    try {
                                        try {
                                            object2 = cEs;
                                            if (callSite != null) break block20;
                                            if (object2 == null) return od.L;
                                        }
                                        catch (Pl pl) {
                                            throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                                        }
                                        object2 = this.modeSetting.f();
                                    }
                                    catch (Pl pl) {
                                        throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                                    }
                                }
                                try {
                                    try {
                                        if (!((Boolean)object2).booleanValue() || cEs == an.L.B()) break block21;
                                        return od.L;
                                    }
                                    catch (Pl pl) {
                                        throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                                    }
                                }
                                catch (Pl pl) {
                                    throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                                }
                            }
                            cFE = _P.A();
                            bl2 = cFE.N(cEs);
                            try {
                                try {
                                    object = cFE;
                                    if (callSite != null) break block22;
                                    if (!object.v(cEs)) break block23;
                                    return C0b.k((pD)this.colorSetting2.C());
                                }
                                catch (Pl pl) {
                                    throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                                }
                            }
                            catch (Pl pl) {
                                throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                            }
                        }
                        object = this.modeSetting2.f();
                    }
                    try {
                        try {
                            try {
                                bl = (Boolean)object;
                                if (callSite != null) break block24;
                                if (bl) break block25;
                            }
                            catch (Pl pl) {
                                throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                            }
                            if (!bl2) break block26;
                        }
                        catch (Pl pl) {
                            throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                        }
                        od2 = C0b.k((pD)this.colorSetting3.C());
                        return od2;
                    }
                    catch (Pl pl) {
                        throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
                    }
                }
                od2 = C0b.k((pD)this.colorSetting.C());
                return od2;
            }
            bl = bl2;
        }
        try {
            f = bl ? cFE.a(cEs) : 0.0f;
        }
        catch (Pl pl) {
            throw ShieldStatus.b("\u00d3", (Object)((Object)pl), (long)-6740084761963636309L, (long)l);
        }
        float f2 = f;
        return Kf.I((od)C0b.k((pD)this.colorSetting.C()), (od)C0b.k((pD)this.colorSetting3.C()), (double)f2);
    }

    @Nullable
    public oD f(cC param1) {
        if (param1 == cC.A || param1 == cC.o) {
            return oD.o;
        }
        return null;
    }

    public void x(cC var1, J var2, Dw var3) {
        var3.J(() -> ia.N().i().a());
    }

    public void W() {
        super.W();
        ia.N().i().V();
    }

}

 




