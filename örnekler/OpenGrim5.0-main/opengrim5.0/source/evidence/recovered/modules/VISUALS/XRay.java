 















package recovered.modules.visuals;

public class XRay extends xC {
    private final bA u;
    private final AQ modeSetting;
    private final AQ modeSetting2;
    private final bN sliderSetting;

    public XRay() {
        
        super(eu.B("XRay", false, zO.Z).Y(true).A(false));
        this.modeSetting = new AQ(this, N9.N( )).A(false);
        this.modeSetting2 = new AQ(this, N9.N( )).A(false);
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(0.0).B(100.0).F(5.0).P("%");

        
        this.u = new bA(this, N9.N( )).d(CFi.X);
        this.y.forEach(var0 -> var0.Z(TV::F));
    }

    public void R() {
        super.R();
        ia.N().R().p(false);
        TV.F();
    }

    public void W() {
        super.W();
        ia.N().R().p(true);
        TV.F();
    }

    @EventHandler
    public void m(YB var1) {
        try {
            if (!this.p(var1.p())) {
                var1.e(true);
            }
        } catch (Pl var2) {
            throw a(var2);
        }
    }

    @EventHandler
    public void i(Yx var1) {
        try {
            if (!this.p(var1.R())) {
                var1.e(true);
            }
        } catch (Pl var2) {
            throw a(var2);
        }
    }

    @EventHandler
    public void X(Yf param1) {
        block29: {
            block30: {
                block28: {
                    block26: {
                        local2_2 = XRay.a ^ 139610277638801L;
                        local5_3 = local1_1.s();
                        local4_4 = XRay.b("\u00a5", (long)-7978643019500490610L, (long)local2_2);
                        try {
                            block27: {
                                try {
                                    try {
                                        try {
                                            v0    = local5_3;
                                            if (local4_4 != null) break block26;
                                            if (v0   .N(gn.r)) break block27;
                                        }
                                        catch (Pl v1) {
                                            throw XRay.b("\u00a5", (Object)v1, (long)-7978439765113190395L, (long)local2_2);
                                        }
                                        v2    = local5_3;
                                        if (local4_4 != null) break block28;
                                    }
                                    catch (Pl v3) {
                                        throw XRay.b("\u00a5", (Object)v3, (long)-7978439765113190395L, (long)local2_2);
                                    }
                                    if (v2   .N(gn.y)) {
                                    }

                                }
                                catch (Pl v4) {
                                    throw XRay.b("\u00a5", (Object)v4, (long)-7978439765113190395L, (long)local2_2);
                                }
                            }
                            v0    = this.modeSetting.f();
                        }
                        catch (Pl v5) {
                            throw XRay.b("\u00a5", (Object)v5, (long)-7978439765113190395L, (long)local2_2);
                        }
                    }
                    try {
                        try {
                            if (((Boolean)v0   ).booleanValue()) break block29;
                            local1_1.e(true);
                            if (local4_4 == null) break block29;
                        }
                        catch (Pl v6) {
                            throw XRay.b("\u00a5", (Object)v6, (long)-7978439765113190395L, (long)local2_2);
                        }

                        

                        v2    = local5_3;
                    }
                    catch (Pl v7) {
                        throw XRay.b("\u00a5", (Object)v7, (long)-7978439765113190395L, (long)local2_2);
                    }
                }
                try {
                    block31: {
                        try {
                            try {
                                try {
                                    if (local4_4 != null) break block30;
                                    if (v2   .N(gn.w)) break block31;
                                }
                                catch (Pl v8) {
                                    throw XRay.b("\u00a5", (Object)v8, (long)-7978439765113190395L, (long)local2_2);
                                }
                                v2    = local5_3;
                                if (local4_4 != null) break block30;
                            }
                            catch (Pl v9) {
                                throw XRay.b("\u00a5", (Object)v9, (long)-7978439765113190395L, (long)local2_2);
                            }
                            if (v2   .N(gn.D)) {
                            }

                        }
                        catch (Pl v10) {
                            throw XRay.b("\u00a5", (Object)v10, (long)-7978439765113190395L, (long)local2_2);
                        }
                    }
                    v2    = this.modeSetting2.f();
                }
                catch (Pl v11) {
                    throw XRay.b("\u00a5", (Object)v11, (long)-7978439765113190395L, (long)local2_2);
                }
            }
            try {
                try {
                    if (((Boolean)v2   ).booleanValue()) break block29;
                    local1_1.e(true);
                    if (local4_4 == null) break block29;
                }
                catch (Pl v12) {
                    throw XRay.b("\u00a5", (Object)v12, (long)-7978439765113190395L, (long)local2_2);
                }

                

                local1_1.e(true);
            }
            catch (Pl v13) {
                throw XRay.b("\u00a5", (Object)v13, (long)-7978439765113190395L, (long)local2_2);
            }
        }
    }

    @EventHandler
    public void P(YA var1) {
        var1.e(true);
    }

    @EventHandler
    public void T(YJ var1) {
        var1.e(true);
        var1.V(1.0F);
    }

    public boolean p(i9 param1) {
        if (this.u.m(param1)) {
            return true;
        }
        return ((Double) this.sliderSetting.f()).doubleValue() > 0.0D;
    }

    public boolean p(i9 param1, boolean param2) {
        return this.u.m(param1)
                || (((Double) this.sliderSetting.f()).doubleValue() > 0.0D && param2);
    }

    public float V(i9 param1) {
        if (this.u.m(param1)) {
            return 1.0F;
        }
        return this.sliderSetting.O() / 100.0F;
    }

    public bA V() {
        return this.u;
    }

    public AQ w() {
        return this.modeSetting;
    }

    public AQ J() {
        return this.modeSetting2;
    }

    public bN m() {
        return this.sliderSetting;
    }

}

 




