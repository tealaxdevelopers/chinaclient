 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

public class LeakESP extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(LeakESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(LeakESP.class, site, args); }

    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final rR groupOption5;
    private final AQ modeSetting;
    private final bJ S;
    private final bN sliderSetting;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final AK L;
    private final AQ modeSetting2;
    private final AQ modeSetting3;
    private final AT s;
    private final Hd N;
    private final OR p;
    private final CNp l;
    private final Consumer<Fe> E;
    private volatile int R;
    private final List<W5> g;
    private final List<W5> d;
    private final List<mz> w;
    private final List<bi> A;
    private final Pw<Ld> O;
    private final List<cD> c;
    private final List<List<W5>> z;
    @Nullable
    private n5 M;
    private int J;
    private int G;
    private static String a;

    public LeakESP() {
        
        super(eu.B("Leak ESP", false, zO.Z));
        this.groupSetting = new bu(this, N9.N( ));
        this.groupOption = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption2 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption3 = new rR(this.groupSetting, N9.N( ));
        this.groupOption4 = new rR(this.groupSetting, N9.N( ));
        this.groupOption5 = new rR(this.groupSetting, N9.N( )).O();
        this.modeSetting = new AQ(this, N9.N( )).A(true);
        this.sliderSetting = new bN(this, N9.N( )).N(8.0).j(16.0).B(512.0).F(160.0).P(false  );
        this.colorSetting = new AG(this, N9.N( )).w(od.g(255.0F, 64.0F, 64.0F)).F(false);
        this.colorSetting2 = new AG(this, N9.N( )).w(od.g(64.0F, 200.0F, 255.0F)).F(false);
        this.modeSetting2 = new AQ(this, N9.N( )).A(true);
        this.modeSetting3 = new AQ(this, N9.N( )).A(false);

        
        this.S = new bJ(this, N9.N( )).O(1.0).E(-64.0).S(320.0).h(-64.0, 320.0);
        this.L = (AK)new AK(this, this.colorSetting::C).P(true);
        this.s = (AT)new AT(this).P(this.groupOption5::P);
        this.N = new Hd();
        this.p = new OR(this.N, this::l);
        this.l = new CNp();
        this.E = this::d;
        this.g = new ArrayList<>();
        this.d = new ArrayList<>();
        this.w = new ArrayList<>();
        this.A = new ArrayList<>();
        this.O = Pw.L();
        this.c = new ArrayList<>();
        this.z = Stream.generate(ArrayList::new).limit(cb).toList();

    }

    public void R() {
        super.R();
        _P.F().S(this.p);
        this.J = 0  ;
        this.G = 0  ;
    }

    public void W() {
        super.W();
        _P.F().t(this.p);
        Object[] var10005 = new Object[]{null, null, var5};
        var10005[1] = var4;
        var10005[0] = var3;
        this.V(var10005);
    }

    private void V(Object[] var1) {
        int var4 = (Integer)var1[2];
        int var3 = (Integer)var1[0];
        int var2 = (Integer)var1[1];
        this.R++;
        this.l.a();
        this.M = null;
        this.J = 0  ;
        this.G = 0  ;
        this.c(new Object[]{var7});
    }

    @EventHandler
    public void E(Yr var1) {
        Object[] var10005 = new Object[]{null, null, var6};
        var10005[1] = var5;
        var10005[0] = var4;
        this.V(var10005);
    }

    @EventHandler
    public void J(Ya var1) {
        Object[] var10005 = new Object[]{null, null, var6};
        var10005[1] = var5;
        var10005[0] = var4;
        this.V(var10005);
    }

    @EventHandler
    public void D(Yo param1) {
        block10: {
            int n;
            Di di;
            long l;
            block8: {
                long l2 = f ^ 0x7A406CD52AC3L;
                l = l2 ^ 0x229A2CA036C7L;
                di = yo.i();
                CallSite callSite = LeakESP.c("s", (long)371832106047253738L, (long)l2);
                try {
                    block9: {
                        try {
                            try {
                                try {
                                    n = di instanceof CE;
                                    if (callSite != null) break block8;
                                    if (n != 0) break block9;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)372029737715207494L, (long)l2);
                                }
                                n = di instanceof Sy;
                                if (callSite != null) break block8;
                            }
                            catch (MatchException matchException) {
                                throw LeakESP.c("s", (Object)matchException, (long)372029737715207494L, (long)l2);
                            }
                            if (n == 0) break block10;
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)372029737715207494L, (long)l2);
                        }
                    }
                    n = this.R;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)372029737715207494L, (long)l2);
                }
            }
            int n2 = n;
            ia.N().M().execute(() -> this.lambda$onPacket$0(n2, (mZ)di, l));
        }
    }

    @EventHandler
    public void U(Y5 param1) {
        LeakESP uv;
        long l;
        block23: {
            int n;
            int n2;
            long l2;
            long l3;
            block21: {
                LeakESP uv2;
                CallSite callSite;
                block22: {
                    LeakESP uv3;
                    int n3;
                    int n4;
                    int n6;
                    block20: {
                        Object object;
                        block18: {
                            block19: {
                                long l4 = l3 = f ^ 0x44BB0E0F446CL;
                                long l5 = l4 ^ 0x1B4B2A880974L;
                                int n7 = (int)(l5 >>> 32);
                                int n8 = (int)(l5 << 32 >>> 48);
                                int n9 = (int)(l5 << 48 >>> 48);
                                l = l4 ^ 0x5E037F36A88DL;
                                l2 = l4 ^ 0x440A96979847L;
                                long l6 = l4 ^ 0x3B71842F23ADL;
                                n6 = (int)(l6 >>> 32);
                                n4 = (int)(l6 << 32 >>> 40);
                                n3 = (int)(l6 << 56 >>> 56);
                                callSite = LeakESP.c("s", (long)7747948034923840069L, (long)l3);
                                try {
                                    try {
                                        object = this;
                                        if (callSite != null) break block18;
                                        if (object.k()) break block19;
                                    }
                                    catch (MatchException matchException) {
                                        throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                                    }
                                    Object[] objectArray = new Object[3];
                                    objectArray[2] = n9;
                                    objectArray[1] = n8;
                                    objectArray[0] = n7;
                                    this.V(objectArray);
                                    return;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                                }
                            }
                            try {
                                uv3 = this;
                                if (callSite != null) break block20;
                                uv3.l.D(this.E);
                                object = this.modeSetting2.f();
                            }
                            catch (MatchException matchException) {
                                throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                            }
                        }
                        try {
                            if (!((Boolean)object).booleanValue()) {
                                this.O.A();
                            }
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                        }
                        uv3 = this;
                    }
                    try {
                        try {
                            int n10 = uv3.G;
                            n2 = n10;
                            uv2 = uv3;
                            n = n10;
                            if (callSite != null) break block21;
                            uv2.G = n2 - 1;
                            if (n > 0) break block22;
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                        }
                        this.G = (int)LeakESP.b("h", (int)20917, (long)(0x796E44A0BF361351L ^ l3));
                        Object[] objectArray = new Object[3];
                        objectArray[2] = (int)((byte)n3);
                        objectArray[1] = n4;
                        objectArray[0] = n6;
                        this.L(objectArray);
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                    }
                }
                try {
                    uv = this;
                    if (callSite != null) break block23;
                    int n11 = uv.J;
                    uv2 = uv;
                    n = n11;
                    n2 = n11 - 1;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
                }
            }
            try {
                uv2.J = n2;
                if (n > 0) {
                    return;
                }
            }
            catch (MatchException matchException) {
                throw LeakESP.c("s", (Object)matchException, (long)7748031839146599401L, (long)l3);
            }
            this.J = (int)LeakESP.b("h", (int)20917, (long)(0x796E44A0BF361351L ^ l3));
            Object[] objectArray = new Object[1];
            objectArray[0] = l2;
            this.M(objectArray);
            uv = this;
        }
        Object[] objectArray = new Object[1];
        objectArray[0] = l;
        uv.K(objectArray);
    }
    @Nullable
    public oD f(cC var1) {
        try {
            switch (gN.S[var1.ordinal()]) {
                case 1:
                    return oD.R;
            }
        } catch (MatchException var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block14: {
            LeakESP uv;
            block13: {
                CallSite callSite;
                long l;
                block12: {
                    LeakESP uv2;
                    block10: {
                        block11: {
                            l = f ^ 0x7128EE34960CL;
                            callSite = LeakESP.c("s", (long)-5051340877857189851L, (long)l);
                            try {
                                try {
                                    uv2 = this;
                                    if (callSite != null) break block10;
                                    if (uv2.k()) break block11;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-5051142692218326647L, (long)l);
                                }
                                return;
                            }
                            catch (MatchException matchException) {
                                throw LeakESP.c("s", (Object)matchException, (long)-5051142692218326647L, (long)l);
                            }
                        }
                        BW.Y(this.g, (pD)this.colorSetting.C(), (pD)this.colorSetting.C(), (boolean)true, (boolean)true);
                        uv2 = this;
                    }
                    BW.Y(uv2.d, (pD)this.colorSetting2.C(), (pD)this.colorSetting2.C(), (boolean)true, (boolean)true);
                    for (int i = 0; i < this.z.size(); ++i) {
                        uv = this;
                        if (callSite == null) {
                            pD pD2 = uv.s.R(i);
                            BW.Y(this.z.get(i), (pD)pD2, (pD)pD2, (boolean)this.s.i(), (boolean)true);
                            if (callSite == null) continue;
                        }
                        break block12;
                    }
                    uv = this;
                }
                try {
                    try {
                        if (callSite != null) break block13;
                        if (!uv.L.F()) break block14;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-5051142692218326647L, (long)l);
                    }
                    uv = this;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)-5051142692218326647L, (long)l);
                }
            }
            uv.L.h(dw.U(), j.q(), this.w);
        }
    }

    private void d(long param1, Fe param3) {
        block22: {
            block24: {
                LeakESP uv;
                block23: {
                    boolean bl;
                    CEi cEi;
                    long l2;
                    block25: {
                        CallSite callSite;
                        long l3;
                        block21: {
                            long l4 = l = f ^ l;
                            l2 = l4 ^ 0x148B87124B12L;
                            l3 = l4 ^ 0x5981F22701B4L;
                            callSite = LeakESP.c("s", (long)-6092990056965438798L, (long)l);
                            try {
                                try {
                                    if (this.L() && an.L.j() != null) break block21;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                }
                                return;
                            }
                            catch (MatchException matchException) {
                                throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                            }
                        }
                        CE cE = fe.pb();
                        cEi = kL.a((wX)cE.Y(), (CNZ)cE.I(), (sG)cE.I(), (i9)an.L.j().R(cE.Y()));
                        try {
                            try {
                                try {
                                    try {
                                        try {
                                            try {
                                                try {
                                                    if (callSite != null) break block22;
                                                    if (cEi == null) break block23;
                                                }
                                                catch (MatchException matchException) {
                                                    throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                                }
                                                uv = this;
                                                if (callSite != null) break block24;
                                            }
                                            catch (MatchException matchException) {
                                                throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                            }
                                            if (!uv.N.b(cEi, fe.Z8())) break block23;
                                        }
                                        catch (MatchException matchException) {
                                            throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                        }
                                        bl = cEi.eK();
                                        if (-4192730539376786721L > l || callSite != null) break block25;
                                    }
                                    catch (MatchException matchException) {
                                        throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                    }
                                    if (!bl) break block23;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                                }
                                uv = this;
                                if (callSite != null) break block24;
                            }
                            catch (MatchException matchException) {
                                throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                            }
                            Object[] objectArray = new Object[2];
                            objectArray[1] = cEi;
                            objectArray[0] = l3;
                            bl = uv.E(objectArray);
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                        }
                    }
                    try {
                        if (bl) {
                            Object[] objectArray = new Object[2];
                            objectArray[1] = l2;
                            objectArray[0] = List.of(cEi);
                            this.S(objectArray);
                        }
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-6092827598294146274L, (long)l);
                    }
                }
                uv = this;
            }
            uv.J = (int)LeakESP.b("h", (int)14085, (long)(0x39E3171698C33508L ^ l));
        }
    }

    private void l(short param1, int param2, char param3, M param4, DH param5) {
        block14: {
            v0 = local6_6 = ((long)local1_1 << 48 | (long)local2_2 << 32 >>> 16 | (long)local3_3 << 48 >>> 48) ^ LeakESP.f;
            local8_7 = v0 ^ 65186471538814L;
            local10_8 = v0 ^ 130030626650840L;
            local13_9 = new ArrayList<CEi>();
            local12_10 = LeakESP.c("s", (long)1161214097237096926L, (long)local6_6);
            for (CEi local15_12 : local5_5.Iu()) {
                block16: {
                    block15: {
                        if (local1_1 < 0) {}
                        try {
                            try {
                                try {
                                    if (local12_10 != null) break block14;

                                    

                                    v1 = local15_12.eK();
                                    if (local3_3 <= '\u0000' || local12_10 != null) break block15;
                                }
                                catch (MatchException v2) {
                                    throw LeakESP.c("s", (Object)v2, (long)1161297955476707442L, (long)local6_6);
                                }
                                if (!v1) break block16;
                            }
                            catch (MatchException v3) {
                                throw LeakESP.c("s", (Object)v3, (long)1161297955476707442L, (long)local6_6);
                            }
                            v4 = new Object[2];
                            v4[1] = local15_12;
                            v4[0] = local10_8;
                            v1 = this.E(v4);
                        }
                        catch (MatchException v5) {
                            throw LeakESP.c("s", (Object)v5, (long)1161297955476707442L, (long)local6_6);
                        }
                    }
                    try {
                        try {
                            if (local12_10 != null || !v1) break block16;
                        }
                        catch (MatchException v6) {
                            throw LeakESP.c("s", (Object)v6, (long)1161297955476707442L, (long)local6_6);
                        }
                        v1 = local13_9.add(local15_12);
                    }
                    catch (MatchException v7) {
                        throw LeakESP.c("s", (Object)v7, (long)1161297955476707442L, (long)local6_6);
                    }
                }
                if (local12_10 == null) continue;
            }
            try {
                if (local3_3 < '\u0000') break block14;
                if (!local13_9.isEmpty()) {
                    v8 = new Object[2];
                    v8[1] = local8_7;
                    v8[0] = local13_9;
                    this.S(v8);
                }
            }
            catch (MatchException v9) {
                throw LeakESP.c("s", (Object)v9, (long)1161297955476707442L, (long)local6_6);
            }
            this.J = (int)LeakESP.b("h", (int)14085, (long)(4171240165067165284L ^ local6_6));
        }
    }

    private void S(Object[] param1) {
        CallSite callSite;
        int n;
        long l;
        long l2;
        block20: {
            block21: {
                int n2;
                CallSite callSite2;
                List list;
                block19: {
                    int n3;
                    String string;
                    CEi cEi;
                    block18: {
                        List list2;
                        block16: {
                            block17: {
                                list = (List)objectArray[0];
                                l2 = (Long)objectArray[1];
                                l = (l2 = f ^ l2) ^ 0x8CEDED4FBECL;
                                cEi = (CEi)list.getFirst();
                                callSite2 = LeakESP.c("s", (long)-3491675525577841080L, (long)l2);
                                try {
                                    try {
                                        list2 = list;
                                        if (callSite2 != null) break block16;
                                        if (list2.size() != 1) break block17;
                                    }
                                    catch (MatchException matchException) {
                                        throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                                    }
                                    string = (String)((Object)LeakESP.a("b", (int)6113, (long)(0x79977F637CD94439L ^ l2))) + cEi.bG();
                                    break block18;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                                }
                            }
                            list2 = list;
                        }
                        string = list2.size() + (String)((Object)LeakESP.a("b", (int)28718, (long)(0x36072DB7C02BA3F2L ^ l2)));
                    }
                    String string2 = string;
                    try {
                        this.M = new n5(string2, mz.o((wq)cEi.gV()), aZ.P());
                        n3 = ((Boolean)this.modeSetting3.f()).booleanValue();
                        if (callSite2 != null) break block19;
                        if (n3 == 0) {
                            return;
                        }
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                    }
                    n3 = n2 = 0;
                }
                block12: while (n2 < Math.min(list.size(), 5)) {
                    CEi cEi = (CEi)list.get(n2);
                    try {
                        do {
                            CallSite callSite3 = callSite2;
                            if (1L <= l2) {
                                Object[] objectArray2 = new Object[2];
                                objectArray2[1] = (String)((Object)LeakESP.a("b", (int)6113, (long)(0x79977F637CD94439L ^ l2))) + cEi.bG() + (String)((Object)LeakESP.a("b", (int)32582, (long)(0x11E484054814AC9DL ^ l2))) + LeakESP.W(new Object[]{cEi.gV()});
                                objectArray2[0] = l;
                                LeakESP.b(objectArray2);
                                if (callSite3 != null) return;
                                ++n2;
                                callSite3 = callSite2;
                            }
                            if (callSite3 == null) continue block12;
                        } while (0L > l2);
                        break;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                    }
                }
                try {
                    try {
                        n = list.size();
                        callSite = callSite2;
                        if (l2 <= 1L) break block20;
                        if (callSite != null) break block21;
                        if (n <= 5) return;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                    }
                    n = list.size() - 5;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)-3491512522015750172L, (long)l2);
                }
            }
            callSite = LeakESP.a("b", (int)28989, (long)(0x4C24E9AD04E5A2E0L ^ l2));
        }
        Object[] objectArray3 = new Object[2];
        objectArray3[1] = (String)((Object)callSite) + n + (String)((Object)LeakESP.a("b", (int)26030, (long)(0x3FE2302DF331B671L ^ l2)));
        objectArray3[0] = l;
        LeakESP.b(objectArray3);
    }

    private void M(Object[] param1) {
        block5: {
            LeakESP uv;
            long l;
            block4: {
                l = (Long)objectArray[0];
                long l2 = (l = f ^ l) ^ 0x6A740116B86L;
                CallSite callSite = LeakESP.c("s", (long)-2582489590807857686L, (long)l);
                this.g.clear();
                CallSite callSite2 = callSite;
                this.d.clear();
                this.w.clear();
                this.A.clear();
                mz mz2 = an.L.B().f();
                double d = (Double)this.sliderSetting.f() * (Double)this.sliderSetting.f();
                try {
                    try {
                        uv = this;
                        if (callSite2 != null) break block4;
                        uv.N.m(cEi -> {
                            block17: {
                                List<W5> list;
                                int n;
                                CallSite callSite;
                                mz mz3;
                                block15: {
                                    block16: {
                                        block14: {
                                            block13: {
                                                long l2 = (l2 = f ^ l2) ^ 0x7F5091E53282L;
                                                mz3 = mz.o((wq)cEi.gV());
                                                callSite = LeakESP.c("s", (long)-7473865409472188028L, (long)l2);
                                                try {
                                                    try {
                                                        Object[] objectArray = new Object[2];
                                                        objectArray[1] = cEi;
                                                        objectArray[0] = l2;
                                                        n = this.E(objectArray);
                                                        if (callSite != null) break block13;
                                                        if (n == 0) break block14;
                                                    }
                                                    catch (MatchException matchException) {
                                                        throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                                    }
                                                    double d2 = mz3.Q(mz2) - d;
                                                    n = d2 == 0.0 ? 0 : (d2 > 0.0 ? 1 : -1);
                                                }
                                                catch (MatchException matchException) {
                                                    throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                                }
                                            }
                                            try {
                                                if (callSite != null) break block15;
                                                if (n <= 0) break block16;
                                            }
                                            catch (MatchException matchException) {
                                                throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                            }
                                        }
                                        return;
                                    }
                                    n = cEi.eK() ? 1 : 0;
                                }
                                try {
                                    list = n != 0 ? this.g : this.d;
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                }
                                try {
                                    try {
                                        boolean bl = list.add(new W5(cEi.gV()));
                                        if (0L < l2) {
                                            if (callSite != null) break block17;
                                            bl = cEi.eK();
                                        }
                                        if (!bl) break block17;
                                    }
                                    catch (MatchException matchException) {
                                        throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                    }
                                    this.w.add(mz3);
                                    this.A.add(new bi(mz3, cEi.bG(), mz3.F(mz2)));
                                }
                                catch (MatchException matchException) {
                                    throw LeakESP.c("s", (Object)matchException, (long)-7473781555119714264L, (long)l2);
                                }
                            }
                        });
                        this.A.sort(Comparator.comparingDouble(bi::MB));
                        if (this.A.size() <= LeakESP.b("h", (int)25253, (long)(0x10A2A720E9B397CFL ^ l))) break block5;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-2582371139084004282L, (long)l);
                    }
                    uv = this;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)-2582371139084004282L, (long)l);
                }
            }
            uv.A.subList((int)LeakESP.b("h", (int)25253, (long)(0x10A2A720E9B397CFL ^ l)), this.A.size()).clear();
        }
    }

    private void L(Object[] param1) {
        CallSite callSite;
        long l;
        block9: {
            block10: {
                int n = (Integer)objectArray[0];
                int n2 = (Integer)objectArray[1];
                int n3 = (Integer)objectArray[2];
                l = ((long)n << 32 | (long)n2 << 40 >>> 32 | (long)n3 << 56 >>> 56) ^ f;
                long l2 = l ^ 0x657AB6DB1548L;
                callSite = LeakESP.c("s", (long)7476916689107963392L, (long)l);
                try {
                    try {
                        Object[] objectArray2 = new Object[1];
                        objectArray2[0] = l2;
                        this.Q(objectArray2);
                        if (callSite != null) break block9;
                        if (this.groupOption5.P()) break block10;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)7477079680241495980L, (long)l);
                    }
                    return;
                }
                catch (MatchException matchException) {
                    throw LeakESP.c("s", (Object)matchException, (long)7477079680241495980L, (long)l);
                }
            }
            jY.t((L_)new _u((il)an.L.j()), (Ac)this.s.i(an.L.B().f()), (fM)this.s.h(), this.c);
        }
        for (cD cD2 : this.c) {
            int n;
            List<List<W5>> list;
            block11: {
                block12: {
                    try {
                        try {
                            list = this.z;
                            n = this.s.U();
                            if (callSite != null) break block11;
                            if (n == 0) break block12;
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)7477079680241495980L, (long)l);
                        }
                        n = cD2.WL();
                        break block11;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)7477079680241495980L, (long)l);
                    }
                }
                n = 0;
            }
            list.get(n).add(new W5(cD2.yo()));
            if (callSite == null) continue;
        }
    }

    private void Q(Object[] param1) {
        long l = (Long)objectArray[0];
        l = f ^ l;
        CallSite callSite = LeakESP.c("s", (long)6729331827555071136L, (long)l);
        this.c.clear();
        CallSite callSite2 = callSite;
        block0: for (int i = 0; i < this.z.size(); ++i) {
            this.z.get(i).clear();
            do {
                if (callSite2 == null) continue block0;
            } while (1L >= l);
        }
    }

    private void K(Object[] param1) {
        block9: {
            LeakESP uv;
            CallSite callSite;
            long l;
            block7: {
                block8: {
                    l = (Long)objectArray[0];
                    l = f ^ l;
                    callSite = LeakESP.c("s", (long)-1377189510900497120L, (long)l);
                    try {
                        try {
                            uv = this;
                            if (callSite != null) break block7;
                            if (((Boolean)uv.X.f()).booleanValue()) break block8;
                        }
                        catch (MatchException matchException) {
                            throw LeakESP.c("s", (Object)matchException, (long)-1377106254525340532L, (long)l);
                        }
                        return;
                    }
                    catch (MatchException matchException) {
                        throw LeakESP.c("s", (Object)matchException, (long)-1377106254525340532L, (long)l);
                    }
                }
                this.O.f();
                uv = this;
            }
            for (bi bi2 : uv.A) {
                mz mz2 = bi2.ip();
                if (callSite == null) {
                    long l2 = wX.m((int)((int)Math.floor(mz2.l)), (int)((int)Math.floor(mz2.W)), (int)((int)Math.floor(mz2.T)));
                    ((Ld)this.O.W(l2, mz2.x(0.0, 1.2, 0.0))).f(this.colorSetting.C()).w(bi2.hJ()).l(String.valueOf(Math.round(bi2.MB())), "M", this.colorSetting.C());
                    if (callSite == null) continue;
                }
                break block9;
            }
            if (l >= 1L) {
                this.O.L();
            }
        }
    }

    private boolean E(Object[] param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    private void c(Object[] var1) {
        long var2 = (Long)var1[0];
        this.g.clear();
        this.d.clear();
        this.w.clear();
        this.A.clear();
        this.Q(new Object[]{var4});
        this.O.A();
    }

    private static void b(Object[] var0) {
        String var1 = var0[1];
        long var2 = (Long)var0[0];
        ia.N().g().X(sa.w(0   + var1));
    }

    private static String W(Object[] var0) {
        wX var1 = (wX)var0[0];
        return var1.W() + " " + var1.O() + " " + var1.S();
    }

    @Nullable
    public n5 M() {
        return this.M;
    }

    public static void n(String var0) {
        a = var0;
    }

    public static String i() {
        return a;
    }

}

 




