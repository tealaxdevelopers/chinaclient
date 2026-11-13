 










package recovered.modules.player;

import org.jspecify.annotations.Nullable;

 










public class FullBright extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(FullBright.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(FullBright.class, site, args); }

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final bN gammaSlider;

     
    private final bN brightnessSlider;

     
    private final AQ toggle1;

     



     
    private double state1;

     
    private boolean state2;

     
    private boolean state3;

     
    private mz state4;

     
    private float state5;

     
    private float state6;

     
    private boolean state7;

     
    private volatile boolean state8;

     
    private volatile double state9;

     
    private volatile double state10;

     
    private volatile double state11;

     
    private volatile float state12;

     
    private volatile float state13;

    public FullBright() {
        super(eu.B(71, false, zO.z));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  ).a();
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.gammaSlider = new bN(this, null  )
                .j(4.0)
                .B(12.0)
                .N(0.5)
                .F(7.5);
        this.brightnessSlider = new bN(this, null  )
                .j(8.0)
                .B(15.0)
                .N(1.0)
                .F(15.0);
        this.toggle1 = new AQ(this, null  )
                .A(false);

        
        
        
    }

    public void R() {
        super.R();
        
    }

    public void W() {
        super.W();
        
    }

    @EventHandler
    public void a(Y5 event) {
        block20: {
            FullBright uK2;
            long l;
            block19: {
                CallSite callSite;
                long l2;
                block18: {
                    FullBright uK3;
                    long l3;
                    block16: {
                        long l4;
                        block14: {
                            block15: {
                                long l5 = l2 = f ^ 0x5797C59A7CFCL;
                                l = l5 ^ 0x72681E04D417L;
                                long l6 = l5 ^ 0x1B9AF3C8BB6DL;
                                l3 = l5 ^ 0x492080EC2DFBL;
                                l4 = l5 ^ 0x3DA694A880D5L;
                                callSite = FullBright.b("j", (long)-1728992109636465079L, (long)l2);
                                try {
                                    try {
                                        uK3 = this;
                                        if (callSite != false) break block14;
                                        Object[] objectArray = new Object[1];
                                        objectArray[0] = l6;
                                        uK3.e(objectArray);
                                        if (this.k()) break block15;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                                    }
                                    Object[] objectArray = new Object[1];
                                    objectArray[0] = l3;
                                    this.f(objectArray);
                                    Object[] objectArray2 = new Object[1];
                                    objectArray2[0] = l;
                                    this.S(objectArray2);
                                    return;
                                }
                                catch (Pl pl) {
                                    throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                                }
                            }
                            uK3 = this;
                        }
                        try {
                            block17: {
                                try {
                                    try {
                                        if (callSite != false) break block16;
                                        if (!uK3.d.P()) break block17;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                                    }
                                    Object[] objectArray = new Object[1];
                                    objectArray[0] = l4;
                                    this.option1(objectArray);
                                    if (callSite == false) break block18;
                                }
                                catch (Pl pl) {
                                    throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                                }
                            }
                            uK3 = this;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                        }
                    }
                    Object[] objectArray = new Object[1];
                    objectArray[0] = l3;
                    uK3.f(objectArray);
                }
                try {
                    try {
                        uK2 = this;
                        if (callSite != false) break block19;
                        if (uK2.c.P()) break block20;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                    }
                    uK2 = this;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-1728924826059709535L, (long)l2);
                }
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l;
            uK2.S(objectArray);
        }
    }

    @Nullable
    public oD f(cC value) {
        try {
            if (value == cC.A) {
                return oD.Q;
            }
        } catch (Pl error) {
            throw a(error);
        }
        return null;
    }

    public void x(cC x, J b, Dw c) {
        FullBright uK2;
        long l;
        int n;
        block20: {
            block21: {
                Object object;
                CallSite callSite;
                long l2;
                long l3;
                long l4;
                block18: {
                    block19: {
                        FullBright uK3;
                        block16: {
                            long l5 = l4 = f ^ 0x4DC7A74C2D18L;
                            l3 = l5 ^ 0x68387CD285F3L;
                            long l6 = l5 ^ 0x6B25915CE684L;
                            n = (int)(l6 >>> 48);
                            l = l6 << 16 >>> 16;
                            l2 = l5 ^ 0x103A6BE7EE2FL;
                            callSite = FullBright.b("j", (long)-5051361659916010802L, (long)l4);
                            try {
                                block17: {
                                    try {
                                        try {
                                            try {
                                                uK3 = this;
                                                if (callSite == false) break block16;
                                                if (!uK3.c.P()) break block17;
                                            }
                                            catch (Pl pl) {
                                                throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                                            }
                                            object = this;
                                            if (callSite == false) break block18;
                                        }
                                        catch (Pl pl) {
                                            throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                                        }
                                        if (object.k()) break block19;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                                    }
                                }
                                uK3 = this;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                            }
                        }
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l3;
                        uK3.S(objectArray);
                        return;
                    }
                    try {
                        uK2 = this;
                        if (callSite == false) break block20;
                        object = uK2.V.f();
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                    }
                }
                try {
                    try {
                        try {
                            if (!((Boolean)object).booleanValue()) break block21;
                            uK2 = this;
                            if (callSite == false) break block20;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                        }
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l2;
                        if (uK2.f(objectArray)) break block21;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                    }
                    Object[] objectArray = new Object[1];
                    objectArray[0] = l3;
                    this.S(objectArray);
                    return;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-5051426521893490107L, (long)l4);
                }
            }
            uK2 = this;
        }
        Object[] objectArray = new Object[2];
        objectArray[1] = l;
        objectArray[0] = (int)((char)n);
        uK2.H(objectArray);
    }

    public boolean I() {
        return this.option1.P();
    }

    public int s(int x, int y, int z, int w) {
        int n5;
        block4: {
            long l;
            block5: {
                long l2 = f ^ 0x2DF9E6A1B584L;
                l = l2 ^ 0x355BB4D0C6C9L;
                CallSite callSite = FullBright.b("j", (long)2412123362852610642L, (long)l2);
                try {
                    try {
                        n5 = this.state8;
                        if (callSite == false) break block4;
                        if (n5 != 0) break block5;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)2412199223301810905L, (long)l2);
                    }
                    return n4;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)2412199223301810905L, (long)l2);
                }
            }
            Object[] objectArray = new Object[9];
            objectArray[8] = n3;
            objectArray[7] = n2;
            objectArray[6] = n;
            objectArray[5] = Float.valueOf(this.state13);
            objectArray[4] = l;
            objectArray[3] = Float.valueOf(this.state12);
            objectArray[2] = this.state11;
            objectArray[1] = this.state10;
            objectArray[0] = this.state9;
            n5 = Math.max(n4, FullBright.C(objectArray));
        }
        return n5;
    }

    static int C(Object[] args) {
        double d;
        float f;
        long l;
        block14: {
            double d2;
            double d3;
            block15: {
                double d4;
                float f2;
                block16: {
                    float f3;
                    CallSite callSite;
                    int n;
                    double d5;
                    double d6;
                    double d7;
                    int n2;
                    block12: {
                        int n3;
                        block13: {
                            float f4;
                            block10: {
                                block11: {
                                    f2 = ((Float)objectArray[3]).floatValue();
                                    l = (Long)objectArray[4];
                                    n2 = (Integer)objectArray[8];
                                    d7 = (Double)objectArray[1];
                                    n3 = (Integer)objectArray[6];
                                    f = ((Float)objectArray[5]).floatValue();
                                    d6 = (Double)objectArray[0];
                                    d5 = (Double)objectArray[2];
                                    n = (Integer)objectArray[7];
                                    l = FullBright.f ^ l;
                                    callSite = FullBright.b("j", (long)8308228842106744935L, (long)l);
                                    try {
                                        try {
                                            try {
                                                float f5 = f2 - 0.0f;
                                                f4 = f5 == 0.0f ? 0 : (f5 < 0.0f ? -1 : 1);
                                                if (callSite == false) break block10;
                                                if (f4 <= 0) break block11;
                                            }
                                            catch (Pl pl) {
                                                throw FullBright.b("j", (Object)((Object)pl), (long)8308170572635699436L, (long)l);
                                            }
                                            float f6 = f - 0.0f;
                                            f3 = f6 == 0.0f ? 0 : (f6 < 0.0f ? -1 : 1);
                                            if (callSite == false) break block12;
                                        }
                                        catch (Pl pl) {
                                            throw FullBright.b("j", (Object)((Object)pl), (long)8308170572635699436L, (long)l);
                                        }
                                        if (f3 > 0) break block13;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)8308170572635699436L, (long)l);
                                    }
                                }
                                f4 = 0.0f;
                            }
                            return (int)f4;
                        }
                        f3 = n3;
                    }
                    double d8 = (double)f3 + 0.5 - d6;
                    double d9 = (double)n + 0.5 - d7;
                    double d10 = (double)n2 + 0.5 - d5;
                    d4 = d8 * d8 + d9 * d9 + d10 * d10;
                    try {
                        try {
                            d = d4;
                            if (callSite == false) break block14;
                            d3 = f2 * f2;
                            if (l >= 6121072534083982099L) break block15;
                            if (!(d > d3)) break block16;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)8308170572635699436L, (long)l);
                        }
                        return 0;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)8308170572635699436L, (long)l);
                    }
                }
                d2 = 1.0;
                d3 = Math.sqrt(d4) / (double)f2;
            }
            d = d2 - d3;
        }
        double d11 = d;
        return wK.A((int)((int)Math.round(d11 * (double)f)), (int)0, (int)FullBright.a("z", (int)24939, (long)(0x13DEEE306FD75E16L ^ l)));
    }

    private void e(Object[] args) {
        block8: {
            FullBright uK2;
            long l;
            block6: {
                long l2 = (Long)objectArray[0];
                long l3 = l2 = f ^ l2;
                l = l3 ^ 0xCAD00559059L;
                long l4 = l3 ^ 0x73F851178B68L;
                CallSite callSite = FullBright.b("j", (long)-4066720361404735016L, (long)l2);
                try {
                    block7: {
                        try {
                            try {
                                uK2 = this;
                                if (callSite != false) break block6;
                                if (!uK2.M.P()) break block7;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)-4066511107547837392L, (long)l2);
                            }
                            Object[] objectArray2 = new Object[1];
                            objectArray2[0] = l4;
                            this.z(objectArray2);
                            if (callSite == false) break block8;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-4066511107547837392L, (long)l2);
                        }
                    }
                    uK2 = this;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-4066511107547837392L, (long)l2);
                }
            }
            Object[] objectArray3 = new Object[1];
            objectArray3[0] = l;
            uK2.B(objectArray3);
        }
    }

    private void z(Object[] args) {
        long l;
        block4: {
            FullBright uK2;
            block5: {
                l = (Long)objectArray[0];
                l = f ^ l;
                CallSite callSite = FullBright.b("j", (long)-2881028982396626129L, (long)l);
                try {
                    try {
                        uK2 = this;
                        if (callSite == false) break block4;
                        if (!uK2.a) break block5;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-2880957524259613788L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-2880957524259613788L, (long)l);
                }
            }
            this.state1 = ia.N().L().t();
            ia.N().L().Y(1000.0);
            uK2 = this;
        }
        uK2.a = FullBright.a("z", (int)31376, (long)(0x1987EB28A1446EA1L ^ l));
    }

    private void B(Object[] args) {
        long l;
        block4: {
            FullBright uK2;
            block5: {
                l = (Long)objectArray[0];
                l = f ^ l;
                CallSite callSite = FullBright.b("j", (long)-4380322164790345698L, (long)l);
                try {
                    try {
                        uK2 = this;
                        if (callSite == false) break block4;
                        if (uK2.a) break block5;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-4380393645345978219L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-4380393645345978219L, (long)l);
                }
            }
            ia.N().L().Y(this.state1);
            uK2 = this;
        }
        uK2.a = FullBright.a("z", (int)17841, (long)(0x6E3D97C75D134AA8L ^ l));
    }

    private void M(Object[] args) {
        block23: {
            CallSite callSite;
            block24: {
                long l;
                block25: {
                    int n;
                    FullBright uK2;
                    block22: {
                        rE rE2;
                        CallSite callSite2;
                        long l2;
                        block20: {
                            long l3;
                            block19: {
                                block18: {
                                    l = (Long)objectArray[0];
                                    long l4 = l = f ^ l;
                                    l3 = l4 ^ 0x7B4D11C81EFL;
                                    l2 = l4 ^ 0x5FA4E38A459EL;
                                    callSite2 = FullBright.b("j", (long)-276903908129940896L, (long)l);
                                    rE2 = an.L.B().Q(c9.w);
                                    try {
                                        try {
                                            if (callSite2 != false) break block18;
                                            if (rE2 != null) break block19;
                                        }
                                        catch (Pl pl) {
                                            throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                        }
                                        Object[] objectArray2 = new Object[1];
                                        objectArray2[0] = l3;
                                        this.state3 = an.L.B().Q(this.t(objectArray2));
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                    }
                                }
                                return;
                            }
                            try {
                                block21: {
                                    try {
                                        try {
                                            try {
                                                try {
                                                    uK2 = this;
                                                    if (l < 1L || callSite2 != false) break block20;
                                                    Object[] objectArray3 = new Object[2];
                                                    objectArray3[1] = rE2;
                                                    objectArray3[0] = l2;
                                                    if (!uK2.D(objectArray3)) break block21;
                                                }
                                                catch (Pl pl) {
                                                    throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                                }
                                                n = rE2.C();
                                                if (callSite2 != false) break block22;
                                            }
                                            catch (Pl pl) {
                                                throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                            }
                                            if (n > FullBright.a("z", (int)1882, (long)(0x20DDD938916DB769L ^ l))) break block21;
                                        }
                                        catch (Pl pl) {
                                            throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                        }
                                        Object[] objectArray4 = new Object[1];
                                        objectArray4[0] = l3;
                                        an.L.B().Q(this.t(objectArray4));
                                        if (callSite2 == false) break block23;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                                    }
                                }
                                uK2 = this;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                            }
                        }
                        try {
                            callSite = callSite2;
                            if (1L > l) break block24;
                            if (callSite != false) break block25;
                            Object[] objectArray5 = new Object[2];
                            objectArray5[1] = rE2;
                            objectArray5[0] = l2;
                            n = uK2.D(objectArray5) ? 1 : 0;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-276690396026865784L, (long)l);
                        }
                    }
                    if (n != 0) break block23;
                    uK2 = this;
                }
                callSite = FullBright.a("z", (int)17841, (long)(0x6E3DDF7A45DB75B5L ^ l));
            }
            uK2.u = callSite;
        }
    }

    private void f(Object[] args) {
        block10: {
            block11: {
                block12: {
                    block8: {
                        block9: {
                            local2_2 = (Long)local1_1[0];
                            local4_3 = (local2_2 = FullBright.f ^ local2_2) ^ 47429186414768L;
                            local6_4 = FullBright.b("j", (long)5838569514050671149L, (long)local2_2);
                            try {
                                try {
                                    v0 = an.L;
                                    if (local6_4 == false) break block8;
                                    if (v0.B() != null) break block9;
                                }
                                catch (Pl v1) {
                                    throw FullBright.b("j", (Object)v1, (long)5838506846633777830L, (long)local2_2);
                                }
                                this.state3 = FullBright.a("z", (int)17841, (long)(7943694417940961435L ^ local2_2));
                                return;
                            }
                            catch (Pl v2) {
                                throw FullBright.b("j", (Object)v2, (long)5838506846633777830L, (long)local2_2);
                            }
                        }
                        v0 = an.L;
                    }
                    local7_5 = v0.B().Q(c9.w);
                    if (local2_2 < 1L) {}
                    try {
                        try {
                            if (local6_4 == false) break block10;

                            

                            v3 = this;
                            if (local2_2 <= 1L) break block11;
                            v4 = new Object[2];
                            v4[1] = local7_5;
                            v4[0] = local4_3;
                            if (!v3.D(v4)) break block12;
                        }
                        catch (Pl v5) {
                            throw FullBright.b("j", (Object)v5, (long)5838506846633777830L, (long)local2_2);
                        }
                        an.L.B().V(c9.w);
                    }
                    catch (Pl v6) {
                        throw FullBright.b("j", (Object)v6, (long)5838506846633777830L, (long)local2_2);
                    }
                }
                v3 = this;
            }
            v3.u = FullBright.a("z", (int)17841, (long)(7943694417940961435L ^ local2_2));
        }
    }

    private rE t(Object[] args) {
        return new rE(c9.w,   "", 0, false, false, false);
    }

    private boolean D(Object[] args) {
        boolean bl;
        block22: {
            block16: {
                rE rE2;
                CallSite callSite;
                long l;
                block21: {
                    rE rE3;
                    block20: {
                        block19: {
                            block18: {
                                block17: {
                                    rE3 = (rE)objectArray[1];
                                    l = (Long)objectArray[0];
                                    l = f ^ l;
                                    callSite = FullBright.b("j", (long)3263575943089303137L, (long)l);
                                    try {
                                        try {
                                            try {
                                                if (!this.state3) break block16;
                                                rE2 = rE3;
                                                if (l < 0L || callSite == false) break block17;
                                            }
                                            catch (Pl pl) {
                                                throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                                            }
                                            if (rE2 == null) break block16;
                                        }
                                        catch (Pl pl) {
                                            throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                                        }
                                        rE2 = rE3;
                                        if (1L >= l || callSite == false) break block18;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                                    }
                                }
                                try {
                                    if (rE2.f() != c9.w) break block16;
                                    rE2 = rE3;
                                    if (l <= -6939491994935656184L || callSite == false) break block19;
                                }
                                catch (Pl pl) {
                                    throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                                }
                            }
                            try {
                                if (rE2.G() != 0) break block16;
                                rE2 = rE3;
                                if (0L >= l || callSite == false) break block20;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                            }
                        }
                        try {
                            if (rE2.i()) break block16;
                            rE2 = rE3;
                            if (1L >= l || callSite == false) break block21;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                        }
                    }
                    try {
                        if (rE2.Y()) break block16;
                        rE2 = rE3;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                    }
                }
                try {
                    bl = rE2.X();
                    if (callSite == false) break block22;
                    if (bl) break block16;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)3263634209339188970L, (long)l);
                }
                bl = true;
                break block22;
            }
            bl = false;
        }
        return bl;
    }

    private boolean f(Object[] args) {
        int n;
        block11: {
            block10: {
                mx mx2;
                CallSite callSite;
                wX wX2;
                long l;
                block9: {
                    l = (Long)objectArray[0];
                    l = f ^ l;
                    wX2 = wX.h((CR)an.L.B().f());
                    callSite = FullBright.b("j", (long)-4380301972714658434L, (long)l);
                    try {
                        try {
                            mx2 = an.L;
                            if (callSite != false) break block9;
                            if (mx2.j().d(wX2)) break block10;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-4380093403428861802L, (long)l);
                        }
                        mx2 = an.L;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-4380093403428861802L, (long)l);
                    }
                }
                try {
                    try {
                        n = mx2.j().D(m0.t, wX2);
                        Object object = callSite;
                        if (l >= 0L) {
                            if (object != false) break block11;
                            object = 4;
                        }
                        if (n >= object) break block10;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-4380093403428861802L, (long)l);
                    }
                    n = 1;
                    break block11;
                }
                catch (Pl pl) {
                    throw FullBright.b("j", (Object)((Object)pl), (long)-4380093403428861802L, (long)l);
                }
            }
            n = 0;
        }
        return n != 0;
    }

    private void H(Object[] args) {
        long l;
        block4: {
            FullBright uK2;
            float f;
            block5: {
                FullBright uK3;
                float f2;
                mz mz2;
                long l2;
                block6: {
                    int n = (Integer)objectArray[0];
                    long l3 = (Long)objectArray[1];
                    long l4 = l = ((long)n << 48 | l3 << 16 >>> 16) ^ FullBright.f;
                    l2 = l4 ^ 0x47171DE52E80L;
                    long l5 = l4 ^ 0x24DA02AA2888L;
                    mz2 = ia.N().R().E();
                    f2 = this.gammaSlider.O();
                    CallSite callSite = FullBright.b("j", (long)-3774583438283323210L, (long)l);
                    f = this.brightnessSlider.O();
                    try {
                        try {
                            this.state9 = mz2.l;
                            uK2 = this;
                            if (callSite == false) break block4;
                            uK2.g = mz2.W;
                            uK3 = this;
                            if (1L > l3) break block5;
                            uK3.E = mz2.T;
                            this.state12 = f2;
                            this.state13 = f;
                            this.state8 = FullBright.a("z", (int)31376, (long)(0x198790138FEC7D38L ^ l));
                            Object[] objectArray2 = new Object[4];
                            objectArray2[3] = Float.valueOf(f);
                            objectArray2[2] = Float.valueOf(f2);
                            objectArray2[1] = mz2;
                            objectArray2[0] = l5;
                            if (this.state5(objectArray2)) break block6;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-3774663694627356611L, (long)l);
                        }
                        return;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-3774663694627356611L, (long)l);
                    }
                }
                Object[] objectArray3 = new Object[4];
                objectArray3[3] = Float.valueOf(this.state6);
                objectArray3[2] = l2;
                objectArray3[1] = Float.valueOf(this.state5);
                objectArray3[0] = this.state4;
                this.L(objectArray3);
                Object[] objectArray4 = new Object[4];
                objectArray4[3] = Float.valueOf(f);
                objectArray4[2] = l2;
                objectArray4[1] = Float.valueOf(f2);
                objectArray4[0] = mz2;
                this.L(objectArray4);
                this.state4 = mz2;
                this.state5 = f2;
                uK3 = this;
            }
            uK3.J = f;
            uK2 = this;
        }
        uK2.I = FullBright.a("z", (int)31376, (long)(0x198790138FEC7D38L ^ l));
    }

    private boolean r(Object[] args) {
        int n;
        block18: {
            block21: {
                block19: {
                    FullBright uK2;
                    CallSite callSite;
                    mz mz2;
                    long l;
                    block20: {
                        l = (Long)objectArray[0];
                        mz2 = (mz)objectArray[1];
                        l = f ^ l;
                        callSite = FullBright.b("j", (long)8640642603544179906L, (long)l);
                        try {
                            try {
                                try {
                                    try {
                                        n = this.state7;
                                        if (callSite == false) break block18;
                                        if (n == 0) break block19;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                                    }
                                    uK2 = this;
                                    if (l < 0L || callSite == false) break block20;
                                }
                                catch (Pl pl) {
                                    throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                                }
                                if (uK2.l == null) break block19;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                            }
                            uK2 = this;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                        }
                    }
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        n = Float.compare(uK2.r, ((Float)objectArray[2]).floatValue());
                                        if (callSite == false) break block18;
                                        if (n != 0) break block19;
                                    }
                                    catch (Pl pl) {
                                        throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                                    }
                                    n = Float.compare(this.state6, ((Float)objectArray[3]).floatValue());
                                    if (callSite == false) break block18;
                                }
                                catch (Pl pl) {
                                    throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                                }
                                if (n != 0) break block19;
                            }
                            catch (Pl pl) {
                                throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                            }
                            double d = mz2.Q(this.state4) - 0.0225;
                            n = d == 0.0 ? 0 : (d > 0.0 ? 1 : -1);
                            if (callSite == false) break block18;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                        }
                        if (n < 0) break block21;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)8640707462434651209L, (long)l);
                    }
                }
                n = 1;
                break block18;
            }
            n = 0;
        }
        return n != 0;
    }

    private void S(Object[] args) {
        block4: {
            block5: {
                FullBright uK2;
                long l;
                long l2;
                block6: {
                    l2 = (Long)objectArray[0];
                    l = (l2 = f ^ l2) ^ 0x440AF06B4DF7L;
                    CallSite callSite = FullBright.b("j", (long)-6274922474412790847L, (long)l2);
                    try {
                        try {
                            this.state8 = FullBright.a("z", (int)17841, (long)(0x6E3D90B4CF772177L ^ l2));
                            if (callSite == false) break block4;
                            uK2 = this;
                            if (l2 < -518913303748535171L) break block5;
                            if (uK2.I) break block6;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)-6275009326652185782L, (long)l2);
                        }
                        return;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)-6275009326652185782L, (long)l2);
                    }
                }
                Object[] objectArray2 = new Object[4];
                objectArray2[3] = Float.valueOf(this.state6);
                objectArray2[2] = l;
                objectArray2[1] = Float.valueOf(this.state5);
                objectArray2[0] = this.state4;
                this.L(objectArray2);
                this.state7 = FullBright.a("z", (int)17841, (long)(0x6E3D90B4CF772177L ^ l2));
                this.state4 = null;
                this.state5 = -1.0f;
                uK2 = this;
            }
            uK2.J = -1.0f;
        }
    }

    private void L(Object[] args) {
        float f;
        mz mz2;
        block7: {
            long l = (Long)objectArray[2];
            mz2 = (mz)objectArray[0];
            f = ((Float)objectArray[1]).floatValue();
            l = FullBright.f ^ l;
            try {
                block6: {
                    try {
                        try {
                            if (mz2 == null || f <= 0.0f) break block6;
                        }
                        catch (Pl pl) {
                            throw FullBright.b("j", (Object)((Object)pl), (long)8206005356668975681L, (long)l);
                        }
                        if (an.L.j() != null) break block7;
                    }
                    catch (Pl pl) {
                        throw FullBright.b("j", (Object)((Object)pl), (long)8206005356668975681L, (long)l);
                    }
                }
                return;
            }
            catch (Pl pl) {
                throw FullBright.b("j", (Object)((Object)pl), (long)8206005356668975681L, (long)l);
            }
        }
        int n = (int)Math.ceil(f);
        int n2 = Math.max(1, (int)Math.ceil((float)n / Math.max(((Float)objectArray[3]).floatValue(), 1.0f)));
        int n3 = wc.b((int)((int)Math.floor(mz2.l) - n - n2));
        int n4 = wc.b((int)((int)Math.floor(mz2.W) - n - n2));
        int n5 = wc.b((int)((int)Math.floor(mz2.T) - n - n2));
        int n6 = wc.b((int)((int)Math.floor(mz2.l) + n + n2));
        int n7 = wc.b((int)((int)Math.floor(mz2.W) + n + n2));
        int n8 = wc.b((int)((int)Math.floor(mz2.T) + n + n2));
        an.L.j().b(n3, n4, n5, n6, n7, n8);
    }
}

 




