 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class TunnelESP extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(TunnelESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(TunnelESP.class, site, args); }

    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final bN sliderSetting;
    private final bJ Z;
    private final bN sliderSetting2;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final AQ modeSetting;
    private final CQ<List<vh>> I;
    private final CN_ V;
    private final List<W5> k;
    private final List<W5> a;
    private int o;

    public TunnelESP() {
        
        super(eu.B("Tunnel ESP", false, zO.Z));
        this.groupSetting = new bu(this, N9.N( ));
        this.groupOption = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption2 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption3 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption4 = new rR(this.groupSetting, N9.N( )).O();
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(3.0).B(32.0).F(6.0).P(c);
        this.sliderSetting2 = new bN(this, N9.N( )).N(8.0).j(16.0).B(512.0).F(128.0).P(c);
        this.colorSetting = new AG(this, N9.N( )).w(od.g(255.0F, 72.0F, 72.0F)).F(false);
        this.colorSetting2 = new AG(this, N9.N( )).w(od.g(255.0F, 170.0F, 40.0F)).F(false);
        this.modeSetting = new AQ(this, N9.N( )).A(true);

        
        this.Z = new bJ(this, N9.N( )).O(1.0).E(-64.0).S(320.0).h(-64.0, 320.0);
        this.I = new CQ(0  );
        this.V = new CN_(new CJS(new wH()), this.I);
        this.k = new ArrayList<>();
        this.a = new ArrayList<>();
    }

    public void R() {
        super.R();
        _P.F().S(this.V);
        this.o = 0  ;
    }

    public void W() {
        super.W();
        _P.F().t(this.V);
        this.l(new Object[]{var3});
    }

    private void l(Object[] var1) {
        long var2 = (Long)var1[0];
        this.k.clear();
        this.a.clear();
        this.o = 0  ;
    }

    @EventHandler
    public void y(Yr var1) {
        this.l(new Object[]{var4});
    }

    @EventHandler
    public void H(Ya var1) {
        this.l(new Object[]{var4});
    }

    @EventHandler
    public void c(Y5 param1) {
        TunnelESP uA;
        long l;
        block10: {
            long l2;
            block11: {
                CallSite callSite;
                block8: {
                    block9: {
                        long l3 = l2 = b ^ 0x1B658600791FL;
                        long l4 = l3 ^ 0x6FEB453AA513L;
                        l = l3 ^ 0x65ED330360C9L;
                        callSite = TunnelESP.b("\u00a5", (long)-9102976357949147434L, (long)l2);
                        try {
                            try {
                                uA = this;
                                if (callSite != null) break block8;
                                if (uA.k()) break block9;
                            }
                            catch (MatchException matchException) {
                                throw TunnelESP.b("\u00a5", (Object)matchException, (long)-9103092598438714450L, (long)l2);
                            }
                            Object[] objectArray = new Object[1];
                            objectArray[0] = l4;
                            this.l(objectArray);
                            return;
                        }
                        catch (MatchException matchException) {
                            throw TunnelESP.b("\u00a5", (Object)matchException, (long)-9103092598438714450L, (long)l2);
                        }
                    }
                    uA = this;
                }
                try {
                    try {
                        if (callSite != null) break block10;
                        if (uA.o-- <= 0) break block11;
                    }
                    catch (MatchException matchException) {
                        throw TunnelESP.b("\u00a5", (Object)matchException, (long)-9103092598438714450L, (long)l2);
                    }
                    return;
                }
                catch (MatchException matchException) {
                    throw TunnelESP.b("\u00a5", (Object)matchException, (long)-9103092598438714450L, (long)l2);
                }
            }
            this.o = (int)TunnelESP.a("l", (int)15401, (long)(0x71F69414271FFC01L ^ l2));
            uA = this;
        }
        Object[] objectArray = new Object[1];
        objectArray[0] = l;
        uA.Z(objectArray);
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.R;
            }
        } catch (MatchException var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        TunnelESP uA;
        block4: {
            block5: {
                long l = b ^ 0x59673C4151L;
                CallSite callSite = TunnelESP.b("\u00a5", (long)-5051455452809441640L, (long)l);
                try {
                    try {
                        uA = this;
                        if (callSite != null) break block4;
                        if (uA.k()) break block5;
                    }
                    catch (MatchException matchException) {
                        throw TunnelESP.b("\u00a5", (Object)matchException, (long)-5051549218772182048L, (long)l);
                    }
                    return;
                }
                catch (MatchException matchException) {
                    throw TunnelESP.b("\u00a5", (Object)matchException, (long)-5051549218772182048L, (long)l);
                }
            }
            BW.Y(this.k, (pD)this.colorSetting.C(), (pD)this.colorSetting.C(), (boolean)((Boolean)this.modeSetting.f()), (boolean)true);
            uA = this;
        }
        BW.Y(uA.a, (pD)this.colorSetting2.C(), (pD)this.colorSetting2.C(), (boolean)((Boolean)this.modeSetting.f()), (boolean)true);
    }

    private void Z(Object[] param1) {
        long l = (Long)objectArray[0];
        long l2 = l = b ^ l;
        long l3 = l2 ^ 0xBB506606150L;
        long l4 = l2 ^ 0x1FE36063726BL;
        this.k.clear();
        CallSite callSite = TunnelESP.b("\u00a5", (long)1862222386584612522L, (long)l);
        this.clear();
        mz mz2 = an.L.B().f();
        CallSite callSite2 = callSite;
        double d = (Double)this.sliderSetting2.f() * (Double)this.sliderSetting2.f();
        int n = this.sliderSetting.c();
        Iterator iterator = this.I.M().iterator();
        block14: while (true) {
            Iterator iterator2 = iterator;
            block15: while (iterator2.hasNext()) {
                List list = (List)iterator.next();
                block16: while (true) {
                    Iterator iterator3 = list.iterator();
                    while (iterator3.hasNext()) {
                        List<W5> list2;
                        double d2;
                        W5 w5;
                        block22: {
                            vh vh2;
                            block23: {
                                vh vh3;
                                block20: {
                                    block21: {
                                        block19: {
                                            boolean bl;
                                            block18: {
                                                iterator2 = iterator3;
                                                if (callSite2 != null) continue block15;
                                                vh2 = (vh)iterator2.next();
                                                try {
                                                    if (l <= 1L) continue block16;
                                                    Object[] objectArray2 = new Object[2];
                                                    objectArray2[1] = l3;
                                                    objectArray2[0] = vh2;
                                                    bl = this.K(objectArray2);
                                                    if (callSite2 != null) break block18;
                                                    if (!bl) continue;
                                                }
                                                catch (MatchException matchException) {
                                                    throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                                }
                                                try {
                                                    vh3 = vh2;
                                                    if (l <= 0L || callSite2 != null) break block19;
                                                    bl = vh3.Q(n);
                                                }
                                                catch (MatchException matchException) {
                                                    throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                                }
                                            }
                                            if (!bl) continue;
                                            vh3 = vh2;
                                        }
                                        try {
                                            try {
                                                if (callSite2 != null) break block20;
                                                if (vh3.b(this.Z.n(), this.Z.O())) break block21;
                                            }
                                            catch (MatchException matchException) {
                                                throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                            }
                                            if (callSite2 == null) continue;
                                        }
                                        catch (MatchException matchException) {
                                            throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                        }
                                    }
                                    vh3 = vh2;
                                }
                                w5 = vh3.I();
                                try {
                                    try {
                                        double d3 = w5.h(mz2) - d;
                                        d2 = d3 == 0.0 ? 0 : (d3 > 0.0 ? 1 : -1);
                                        if (l <= 0L || callSite2 != null) break block22;
                                        if (d2 <= 0) break block23;
                                    }
                                    catch (MatchException matchException) {
                                        throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                    }
                                    if (callSite2 == null) continue;
                                }
                                catch (MatchException matchException) {
                                    throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                                }
                            }
                            Object[] objectArray3 = new Object[2];
                            objectArray3[1] = vh2;
                            objectArray3[0] = l4;
                            d2 = (double)TunnelESP.N(objectArray3);
                        }
                        try {
                            list2 = d2 != false ? this.k : this.a;
                        }
                        catch (MatchException matchException) {
                            throw TunnelESP.b("\u00a5", (Object)matchException, (long)1861987605266840530L, (long)l);
                        }
                        list2.add(w5);
                        if (callSite2 == null) continue;
                    }
                    break;
                }
                if (l >= 1L && callSite2 == null) continue block14;
            }
            break;
        }
    }
    private boolean K(Object[] var1) {
        long var3 = (Long)var1[1];

        try {
            switch (aL.c[((vh)var1[0]).Td().ordinal()]) {
                case 1:
                    return this.groupOption.P();
                case 2:
                    return this.groupOption2.P();
                case 3:
                    return this.groupOption3.P();
                case 4:
                    return this.groupOption4.P();
                default:
                    throw new MatchException(null, null);
            }
        } catch (MatchException var5) {
            throw N9.N( );
        }
    }
    private static boolean N(Object[] var0) {
        long var2 = (Long)var0[0];

        try {
            switch (aL.c[((vh)var0[1]).Td().ordinal()]) {
                case 1:
                case 2:
                    return true;
                case 3:
                case 4:
                    return false;
                default:
                    throw new MatchException(null, null);
            }
        } catch (MatchException var4) {
            throw N9.N( );
        }
    }

}

 




