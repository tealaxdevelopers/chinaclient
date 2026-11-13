 















package recovered.modules.visuals;

import java.util.List;
import org.jspecify.annotations.Nullable;

public class CircleESP extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(CircleESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(CircleESP.class, site, args); }

    private final AB boolSetting;
    private final AQ modeSetting;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final AG colorSetting;
    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;
    private final bF keybindSetting;
    private final bZ selectSetting2;
    private final ri modeEntry3;
    private final ri modeEntry4;
    private final aZ c;
    private yR o;
    private String N;

    public CircleESP() {
        
        super(eu.B("Circle ESP", false, zO.Z));
        this.boolSetting = new AB(this).G(true);
        this.modeSetting = new AQ(this, N9.N( )).A(true);
        this.sliderSetting = new bN(this, N9.N( )).N(0.1).j(0.5).B(5.0).F(1.0);
        this.sliderSetting2 = new bN(this, N9.N( )).N(1.0).j(10.0).B(40.0).F(20.0);
        this.colorSetting = new AG(this, N9.N( )).w(C0b.S(_P.y().e().z())).F(false);
        this.selectSetting = new bZ(this, N9.N( ));
        this.modeEntry = new ri(this.selectSetting2, N9.N( ));
        this.modeEntry2 = new ri(this.selectSetting2, N9.N( ));
        this.keybindSetting = new bF(this, N9.N( )).M(0  ).A("");
        this.selectSetting2 = new bZ(this, N9.N( )).u(1);
        this.modeEntry3 = new ri(this.selectSetting2, N9.N( ));
        this.modeEntry4 = new ri(this.selectSetting2, N9.N( ));

        
        this.c = aZ.T();
        this.N = "";
    }

    @EventHandler
    public void k(Y5 param1) {
        block42: {
            block45: {
                block44: {
                    block43: {
                        block40: {
                            block41: {
                                block38: {
                                    block39: {
                                        block36: {
                                            block37: {
                                                local2_2 = CircleESP.a ^ 74041227047625L;
                                                local4_3 = CircleESP.b("\u00d0", (long)5212570140641577588L, (long)local2_2);
                                                try {
                                                    try {
                                                        v0    = this;
                                                        if (local4_3 == null) break block36;
                                                        if (v0   .k()) break block37;
                                                    }
                                                    catch (Pl v1) {
                                                        throw CircleESP.b("\u00d0", (Object)v1, (long)5212364892655916896L, (long)local2_2);
                                                    }
                                                    return;
                                                }
                                                catch (Pl v2) {
                                                    throw CircleESP.b("\u00d0", (Object)v2, (long)5212364892655916896L, (long)local2_2);
                                                }
                                            }
                                            v0    = this;
                                        }
                                        try {
                                            try {
                                                if (local4_3 == null) break block38;
                                                if (!v0   .j.P()) break block39;
                                            }
                                            catch (Pl v3) {
                                                throw CircleESP.b("\u00d0", (Object)v3, (long)5212364892655916896L, (long)local2_2);
                                            }
                                            Gf.o((float)(this.sliderSetting2.O() / 100.0f));
                                            return;
                                        }
                                        catch (Pl v4) {
                                            throw CircleESP.b("\u00d0", (Object)v4, (long)5212364892655916896L, (long)local2_2);
                                        }
                                    }
                                    v0    = this;
                                }
                                try {
                                    try {
                                        try {
                                            try {
                                                if (local4_3 == null) break block40;
                                                if (v0   .M.L(0)) {
                                                }

                                            }
                                            catch (Pl v5) {
                                                throw CircleESP.b("\u00d0", (Object)v5, (long)5212364892655916896L, (long)local2_2);
                                            }
                                            v6 = this;
                                            if (local4_3 == null) break block41;
                                        }
                                        catch (Pl v7) {
                                            throw CircleESP.b("\u00d0", (Object)v7, (long)5212364892655916896L, (long)local2_2);
                                        }
                                        if (!v6.c.C(CircleESP.q)) break block42;
                                    }
                                    catch (Pl v8) {
                                        throw CircleESP.b("\u00d0", (Object)v8, (long)5212364892655916896L, (long)local2_2);
                                    }
                                    this.o = Fh.h((String)CircleESP.b);
                                    v6 = this;
                                }
                                catch (Pl v9) {
                                    throw CircleESP.b("\u00d0", (Object)v9, (long)5212364892655916896L, (long)local2_2);
                                }
                            }
                            try {
                                v6.c.W();
                                if (local4_3 != null) break block42;

                                

                                v0    = this;
                            }
                            catch (Pl v10) {
                                throw CircleESP.b("\u00d0", (Object)v10, (long)5212364892655916896L, (long)local2_2);
                            }
                        }
                        try {
                            try {
                                if (local4_3 == null) break block43;
                                if (!v0   .c.C(CircleESP.q)) break block42;
                            }
                            catch (Pl v11) {
                                throw CircleESP.b("\u00d0", (Object)v11, (long)5212364892655916896L, (long)local2_2);
                            }
                            v0    = this.keybindSetting.f();
                        }
                        catch (Pl v12) {
                            throw CircleESP.b("\u00d0", (Object)v12, (long)5212364892655916896L, (long)local2_2);
                        }
                    }
                    local5_4 = (String)v0   ;
                    try {
                        try {
                            v13 = local5_4;
                            if (local4_3 == null) break block44;
                            if (Qo.p((String)v13)) {
                            }

                        }
                        catch (Pl v14) {
                            throw CircleESP.b("\u00d0", (Object)v14, (long)5212364892655916896L, (long)local2_2);
                        }
                        v13 = local5_4;
                    }
                    catch (Pl v15) {
                        throw CircleESP.b("\u00d0", (Object)v15, (long)5212364892655916896L, (long)local2_2);
                    }
                }
                try {
                    try {
                        if (local4_3 == null) break block45;
                        if (!v13.equals(this.N)) {
                        }

                    }
                    catch (Pl v16) {
                        throw CircleESP.b("\u00d0", (Object)v16, (long)5212364892655916896L, (long)local2_2);
                    }
                    v13 = local5_4;
                }
                catch (Pl v17) {
                    throw CircleESP.b("\u00d0", (Object)v17, (long)5212364892655916896L, (long)local2_2);
                }
            }
            try {
                CPj.S((String)v13).thenAccept((Consumer<yR>)null);
                if (local4_3 != null) break block42;

                

                this.c.W();
            }
            catch (Pl v18) {
                throw CircleESP.b("\u00d0", (Object)v18, (long)5212364892655916896L, (long)local2_2);
            }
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
        block27: {
            block28: {
                block25: {
                    block26: {
                        block23: {
                            block24: {
                                v0 = local4_4 = CircleESP.a ^ 13875073614714L;
                                local6_5 = v0 ^ 121014749270549L;
                                local8_6 = v0 ^ 92724622077104L;
                                local10_7 = CircleESP.b("\u00d0", (long)-5051478414043431993L, (long)local4_4);
                                try {
                                    try {
                                        v1 = this;
                                        if (local10_7 == null) break block23;
                                        if (v1.k()) break block24;
                                    }
                                    catch (Pl v2) {
                                        throw CircleESP.b("\u00d0", (Object)v2, (long)-5051554950406609197L, (long)local4_4);
                                    }
                                    return;
                                }
                                catch (Pl v3) {
                                    throw CircleESP.b("\u00d0", (Object)v3, (long)-5051554950406609197L, (long)local4_4);
                                }
                            }
                            v1 = this;
                        }
                        local11_8 = v1.z.P();
                        try {
                            try {
                                try {
                                    if (!local11_8) break block25;
                                    v4 = this;
                                    if (local10_7 == null) break block26;
                                }
                                catch (Pl v5) {
                                    throw CircleESP.b("\u00d0", (Object)v5, (long)-5051554950406609197L, (long)local4_4);
                                }
                                if (v4.o != null) break block25;
                            }
                            catch (Pl v6) {
                                throw CircleESP.b("\u00d0", (Object)v6, (long)-5051554950406609197L, (long)local4_4);
                            }
                            v4 = this;
                        }
                        catch (Pl v7) {
                            throw CircleESP.b("\u00d0", (Object)v7, (long)-5051554950406609197L, (long)local4_4);
                        }
                    }
                    v4.o = Fh.h((String)CircleESP.b);
                    return;
                }
                local12_9 = local2_2.q();
                local13_10 = this.sliderSetting.O();
                local14_11 = this.sliderSetting2.c() * CircleESP.a("y", (int)30557, (long)(153949926316361713L ^ local4_4));
                v8 = new Object[2];
                v8[1] = local2_2;
                v8[0] = local8_6;
                local15_12 = this.O(v8);
                try {
                    try {
                        v9 = local15_12;
                        if (local10_7 == null) break block27;
                        if (!v9.isEmpty()) break block28;
                    }
                    catch (Pl v10) {
                        throw CircleESP.b("\u00d0", (Object)v10, (long)-5051554950406609197L, (long)local4_4);
                    }
                    return;
                }
                catch (Pl v11) {
                    throw CircleESP.b("\u00d0", (Object)v11, (long)-5051554950406609197L, (long)local4_4);
                }
            }
            v9 = local15_12;
        }
        for (SI local17_14 : v9) {
            block30: {
                block29: {
                    try {
                        try {
                            if (local10_7 == null) break block29;
                            if (local11_8) {
                            }

                        }
                        catch (Pl v12) {
                            throw CircleESP.b("\u00d0", (Object)v12, (long)-5051554950406609197L, (long)local4_4);
                        }
                        v13 = new Object[5];
                        v13[4] = local14_11;
                        v13[3] = Float.valueOf(local13_10);
                        v13[2] = Float.valueOf(local12_9);
                        v13[1] = local6_5;
                        v13[0] = local17_14;
                        this.N(v13);
                    }
                    catch (Pl v14) {
                        throw CircleESP.b("\u00d0", (Object)v14, (long)-5051554950406609197L, (long)local4_4);
                    }
                }
                try {
                    if (local10_7 != null) break block30;

                    

                    v15 = new Object[3];
                    v15[2] = Float.valueOf(local13_10);
                    v15[1] = Float.valueOf(local12_9);
                    v15[0] = local17_14;
                    this.q(v15);
                }
                catch (Pl v16) {
                    throw CircleESP.b("\u00d0", (Object)v16, (long)-5051554950406609197L, (long)local4_4);
                }
            }
            if (local10_7 != null) continue;
        }
    }

    private List O(Object[] param1) {
        long l = (Long)objectArray[0];
        l = a ^ l;
        ArrayList<SI> arrayList = new ArrayList<SI>();
        Iterator iterator = ((J)objectArray[1]).X().iterator();
        CallSite callSite = CircleESP.b("\u00d0", (long)-5779248598324728343L, (long)l);
        while (true) {
            if (iterator.hasNext()) {
                CallSite callSite2;
                block6: {
                    block7: {
                        boolean bl;
                        O3 o3;
                        block8: {
                            o3 = (O3)iterator.next();
                            try {
                                try {
                                    callSite2 = callSite;
                                    if (0L > l) break block6;
                                    if (callSite2 == null) break block7;
                                    bl = this.boolSetting.f(o3);
                                    if (0L > l) break block7;
                                    if (bl) break block8;
                                }
                                catch (Pl pl) {
                                    throw CircleESP.b("\u00d0", (Object)((Object)pl), (long)-5779469995336994563L, (long)l);
                                }
                                if (callSite != null) continue;
                            }
                            catch (Pl pl) {
                                throw CircleESP.b("\u00d0", (Object)((Object)pl), (long)-5779469995336994563L, (long)l);
                            }
                        }
                        bl = arrayList.add(o3.S());
                    }
                    callSite2 = callSite;
                }
                if (callSite2 != null) continue;
            }
            if (0L < l) break;
        }
        return arrayList;
    }

    private void q(Object[] var1) {
        ia.N().n().K((SI)var1[0], C0b.k(this.colorSetting.C()).m(), (Float)var1[2], (Float)var1[1]);
    }

    private void N(Object[] var1) {
        SI var5 = (SI)var1[0];
        int var6 = (Integer)var1[4];
        long var2 = (Long)var1[1];
        AY[] var10000 = new AY[0];
        mz var9 = var5.h((Float)var1[2]);
        double var10 = System.currentTimeMillis() % var6;
        AY[] var8 = var10000;
        double var12 = Math.sin(var10 / var6 * Math.PI) * var5.T();

{

                if (var8 == null) {
                    return;
                }

                if (!(Boolean)this.modeSetting.f()) {
                     ;
                }

            var9 = var9.x(0.0, var12, 0.0);
        }

        ia.N().n().C(var9, (Float)var1[3], C0b.k(this.colorSetting.C()).m(), this.o);
    }

}

 




