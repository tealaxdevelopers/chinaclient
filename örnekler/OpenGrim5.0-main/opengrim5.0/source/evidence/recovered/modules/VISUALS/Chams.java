 















package recovered.modules.visuals;

import org.jspecify.annotations.Nullable;

public class Chams extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Chams.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Chams.class, site, args); }

    private final AB boolSetting;
    private final AQ modeSetting;
    private final bZ selectSetting;
    private final QU n;

    public Chams() {
        
        super(eu.B("Chams", false, zO.Z));
        this.boolSetting = new AB(this).G(true);
        this.modeSetting = new AQ(this, N9.N( )).A(true);
        this.selectSetting = new bZ(this, N9.N( ));

        
        this.n = new QU(this, this.selectSetting).O();
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.u;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block29: {
            block30: {
                block28: {
                    block26: {
                        local4_4 = Chams.a ^ 115871064209068L;
                        local6_5 = Chams.b("q", (long)-5051428813464537917L, (long)local4_4);
                        try {
                            if (!this.k()) {
                                return;
                            }
                        }
                        catch (Pl v0) {
                            throw Chams.b("q", (Object)v0, (long)-5051551582456473774L, (long)local4_4);
                        }
                        local7_6 = local2_2.q();
                        local8_7 = new ArrayList<SI>();
                        for (O3 local10_9 : local2_2.X()) {
                            block27: {
                                try {
                                    try {
                                        try {
                                            v1 = this.boolSetting.f(local10_9);
                                            if (local6_5 == null) break block26;
                                            if (local6_5 == null) break block27;
                                        }
                                        catch (Pl v2) {
                                            throw Chams.b("q", (Object)v2, (long)-5051551582456473774L, (long)local4_4);
                                        }
                                        if (v1 == 0) break block27;
                                    }
                                    catch (Pl v3) {
                                        throw Chams.b("q", (Object)v3, (long)-5051551582456473774L, (long)local4_4);
                                    }
                                    local8_7.add(local10_9.S());
                                }
                                catch (Pl v4) {
                                    throw Chams.b("q", (Object)v4, (long)-5051551582456473774L, (long)local4_4);
                                }
                            }
                            if (local6_5 != null) continue;
                        }
                        v1 = local8_7.isEmpty();
                    }
                    v5 = local11_10 = v1;
                    try {
                        if (local6_5 == null) break block28;
                        if (v5 == 0) {
                        }

                    }
                    catch (Pl v6) {
                        throw Chams.b("q", (Object)v6, (long)-5051551582456473774L, (long)local4_4);
                    }
                    local12_11 = local11_10 ^ Chams.a("g", (int)28896, (long)(6353299546085760910L ^ local4_4));
                    try {
                        if (local6_5 != null) break block29;

                        

                        v5 = local11_10 ^ Chams.a("g", (int)15942, (long)(2122801474425082159L ^ local4_4));
                    }
                    catch (Pl v7) {
                        throw Chams.b("q", (Object)v7, (long)-5051551582456473774L, (long)local4_4);
                    }
                }
                local12_11 = v5;
                try {
                    if (local6_5 != null) break block29;

                    

                    while (true) {
                        v8 = this.n.l();
                        v9    = v8;
                        v10 = v8;
                        if (local6_5 == null) break block30;
                        break;
                    }
                }
                catch (Pl v11) {
                    throw Chams.b("q", (Object)v11, (long)-5051551582456473774L, (long)local4_4);
                }
                local11_10 = v9   ;
                if (v10 != 0) {}
                local12_11 = local11_10 ^ Chams.a("g", (int)17578, (long)(4198962547727477703L ^ local4_4));
                try {
                    if (local6_5 != null) break block29;

                    

                    v10 = local11_10;
                    v9    = (int)Chams.a("g", (int)31605, (long)(7198169886741795853L ^ local4_4));
                }
                catch (Pl v12) {
                    throw Chams.b("q", (Object)v12, (long)-5051551582456473774L, (long)local4_4);
                }
            }
            local12_11 = v10 ^ v9   ;
            if (local6_5 == null) {
                return;
            }
        }
        switch (local12_11 ^ local11_10 ^ Chams.a("g", (int)28896, (long)(6353299546085760910L ^ local4_4))) {
            case 0: {
                continue;
            }
            case 1:
            case 3: {
                return;
            }
            case 2: {
                local9_8 = local3_3.p(local8_7, false, local7_6);
                local3_3.J((Runnable)null);
                return;
            }
        }
        throw null;
    }

    @EventHandler
    public void J(Yi param1) {
        boolean bl;
        long l;
        block8: {
            zr zr2;
            long l2;
            block7: {
                l = a ^ 0x255C007ECB4AL;
                l2 = l ^ 0x206E14ED077DL;
                zr2 = yi.l();
                CallSite callSite = Chams.b("q", (long)4901029648636578085L, (long)l);
                try {
                    try {
                        if (zr2 != an.L.B()) break block7;
                        bl = yi.E();
                        if (callSite == null) break block8;
                    }
                    catch (Pl pl) {
                        throw Chams.b("q", (Object)((Object)pl), (long)4900765938288126644L, (long)l);
                    }
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw Chams.b("q", (Object)((Object)pl), (long)4900765938288126644L, (long)l);
                }
                return;
            }
            Object[] objectArray = new Object[2];
            objectArray[1] = l2;
            objectArray[0] = zr2;
            bl = this.M(objectArray);
        }
        try {
            if (bl) {
                yi.e(true);
            }
        }
        catch (Pl pl) {
            throw Chams.b("q", (Object)((Object)pl), (long)4900765938288126644L, (long)l);
        }
    }

    @EventHandler
    public void Y(YQ var1) {
        try {
            if (ia.N().z().B()) {
                var1.e(true);
            }
        } catch (Pl var2) {
            throw a(var2);
        }
    }

    public static boolean b(SI param0) {
        boolean bl;
        block10: {
            block9: {
                Chams uD;
                CallSite callSite;
                Chams uD2;
                long l;
                long l2;
                block8: {
                    l2 = a ^ 0x2E656CA5B956L;
                    l = l2 ^ 0x2B5778367561L;
                    uD2 = (Chams)_P.w().m(Chams.class);
                    callSite = Chams.b("q", (long)3900116481735621433L, (long)l2);
                    try {
                        uD = uD2;
                        if (callSite == null) break block8;
                        if (uD == null) break block9;
                    }
                    catch (Pl pl) {
                        throw Chams.b("q", (Object)((Object)pl), (long)3899852976325662888L, (long)l2);
                    }
                    uD = uD2;
                }
                try {
                    try {
                        try {
                            if (!uD.L() || sI == an.L.B()) break block9;
                        }
                        catch (Pl pl) {
                            throw Chams.b("q", (Object)((Object)pl), (long)3899852976325662888L, (long)l2);
                        }
                        Object[] objectArray = new Object[2];
                        objectArray[1] = l;
                        objectArray[0] = sI;
                        bl = uD2.M(objectArray);
                        if (callSite == null) break block10;
                    }
                    catch (Pl pl) {
                        throw Chams.b("q", (Object)((Object)pl), (long)3899852976325662888L, (long)l2);
                    }
                    if (!bl) break block9;
                }
                catch (Pl pl) {
                    throw Chams.b("q", (Object)((Object)pl), (long)3899852976325662888L, (long)l2);
                }
                bl = true;
                break block10;
            }
            bl = false;
        }
        return bl;
    }

    private boolean M(Object[] param1) {
        boolean bl;
        block23: {
            block22: {
                CallSite callSite;
                long l;
                SI sI;
                block21: {
                    boolean bl2;
                    block20: {
                        block19: {
                            Object object;
                            block18: {
                                sI = (SI)objectArray[0];
                                l = (Long)objectArray[1];
                                l = a ^ l;
                                callSite = Chams.b("q", (long)-3731634058868326128L, (long)l);
                                try {
                                    try {
                                        object = sI;
                                        if (callSite == null) break block18;
                                        if (object == null) break block19;
                                    }
                                    catch (Pl pl) {
                                        throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                    }
                                    object = this.modeSetting.f();
                                }
                                catch (Pl pl) {
                                    throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                }
                            }
                            try {
                                try {
                                    try {
                                        try {
                                            try {
                                                bl2 = (Boolean)object;
                                                if (callSite == null) break block20;
                                                if (!bl2) break block19;
                                            }
                                            catch (Pl pl) {
                                                throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                            }
                                            bl2 = ia.N().z().B();
                                            if (callSite == null) break block20;
                                        }
                                        catch (Pl pl) {
                                            throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                        }
                                        if (bl2) break block19;
                                    }
                                    catch (Pl pl) {
                                        throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                    }
                                    bl2 = this.k();
                                    if (callSite == null) break block20;
                                }
                                catch (Pl pl) {
                                    throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                                }
                                if (bl2) break block21;
                            }
                            catch (Pl pl) {
                                throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                            }
                        }
                        bl2 = false;
                    }
                    return bl2;
                }
                O3 o3 = cB.M().j(sI);
                try {
                    try {
                        if (o3 == null) break block22;
                        bl = this.boolSetting.f(o3);
                        if (callSite == null) break block23;
                    }
                    catch (Pl pl) {
                        throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                    }
                    if (!bl) break block22;
                }
                catch (Pl pl) {
                    throw Chams.b("q", (Object)((Object)pl), (long)-3731687212748840319L, (long)l);
                }
                bl = true;
                break block23;
            }
            bl = false;
        }
        return bl;
    }

}

 




