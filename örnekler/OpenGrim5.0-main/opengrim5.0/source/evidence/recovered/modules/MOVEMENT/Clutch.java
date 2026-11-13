 










package recovered.modules.movement;

import java.util.List;

 










public class Clutch extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Clutch.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Clutch.class, site, args); }

     



     
    private final bN slider1;

     
    private final bJ range1;

     
    private final bN slider2;

     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final bu group1;

     
    private final rR groupOption1;

     
    private final rR groupOption2;

     
    private final rR groupOption3;

     



     
    private final AV component1;

     
    private final A4 component2;

     
    private final Lc state1;

     
    private final Sz state2;

     
    private Ff state3;

     
    private TU state4;

     
    private na state5;

     
    private Float state6;

     
    private int state7;

     
    private int state8;

     
    static int attempts;

     
    static int failures;

     
    static List<wX> positions;

    public Clutch() {
        super(eu.B(169, false, zO.P).A(false));
        this.component1 = new AV(this);
        this.component2 = new A4(this);
        this.slider1 = new bN(this, null  )
                .F(5.0)
                .j(2.0)
                .B(10.0)
                .N(0.1);
        this.range1 = new bJ(this, null  )
                .h(20.0, 20.0)
                .E(1.0)
                .S(20.0)
                .O(1.0);
        this.slider2 = new bN(this, null  )
                .F(8.0)
                .j(4.0)
                .B(20.0)
                .N(0.1);
        this.toggle1 = new AQ(this, null  );
        this.toggle2 = new AQ(this, null  );
        this.group1 = new bu(this, null  );
        this.groupOption1 = new rR(this.group1, null  );
        this.groupOption2 = new rR(this.group1, null  );
        this.groupOption3 = new rR(this.group1, null  );
        this.state1 = new Lc();
        this.state2 = new Sz(this, HK.G, this.range1.L(0), this.range1.L(1), false);

        
        
        
    }

    public void R() {
        try {
            if (an.L.B() != null) {
                this.state4 = TU.L(an.L.B().a() - 180.0F, 90.0F);
            }
        } catch (Pl error) {
            throw a(error);
        }
        this.state3 = null;
        super.R();
    }

    public void W() {
        super.W();
        this.state2.close();
        this.w(new Object[0]);
        this.component2.r();
    }

    @EventHandler
    public void b(Yo event) {
        long l = c ^ 0x68585AA7DA4CL;
        try {
            if (yo.i() instanceof bz) {
                this.state8 = (int)Clutch.b("s", (int)1953, (long)(0x6B8B6980A33B1757L ^ l));
            }
        }
        catch (Pl pl) {
            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-945055227807600267L, (long)l);
        }
    }

    @EventHandler
    public void N(Ji event) {
        long l = c ^ 0x65C8B7501B22L;
        try {
            if (!this.k()) {
                return;
            }
        }
        catch (Pl pl) {
            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)3714467865295925275L, (long)l);
        }
        try {
            if (ji.T() != an.L.B()) {
                return;
            }
        }
        catch (Pl pl) {
            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)3714467865295925275L, (long)l);
        }
        this.state7 = (int)Clutch.b("s", (int)1953, (long)(0x6B8B64104ECCD639L ^ l));
    }

    @EventHandler(priority = Priority.LOW)
    public void m(YV event) {
        block21: {
            int n;
            long l;
            block23: {
                CallSite callSite;
                block22: {
                    na na2;
                    block19: {
                        Clutch hG2;
                        block20: {
                            l = c ^ 0x51C98819798AL;
                            callSite = Clutch.c("\u00d9", (long)5846966655279892350L, (long)l);
                            try {
                                try {
                                    hG2 = this;
                                    if (callSite != null) break block19;
                                    if (hG2.k()) break block20;
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                                }
                                this.state5 = null;
                                return;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                            }
                        }
                        hG2 = this;
                    }
                    try {
                        na2 = yt.F((tS)yV.y()) ? this.state1.M(yV.y()) : null;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                    }
                    try {
                        try {
                            try {
                                hG2.S = na2;
                                if (this.state6 == null) break block21;
                                n = yV.L();
                                if (callSite != null) break block22;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                            }
                            if (n == 0) break block21;
                        }
                        catch (Pl pl) {
                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                        }
                        n = an.L.B().S();
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                    }
                }
                try {
                    try {
                        if (callSite != null) break block23;
                        if (n == 0) break block21;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                    }
                    float f = Math.abs(F7.V((float)_P.n().y().b(), (float)this.state6.floatValue())) - this.component1.n().O();
                    n = f == 0.0f ? 0 : (f > 0.0f ? 1 : -1);
                }
                catch (Pl pl) {
                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
                }
            }
            try {
                if (n > 0) {
                    yV.N(false);
                }
            }
            catch (Pl pl) {
                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)5846873905768714931L, (long)l);
            }
        }
    }

    @EventHandler
    public void i(Y4 event) {
        block62: {
            block65: {
                block64: {
                    block63: {
                        block61: {
                            block59: {
                                block60: {
                                    block57: {
                                        block58: {
                                            block55: {
                                                block56: {
                                                    block53: {
                                                        block54: {
                                                            block51: {
                                                                block52: {
                                                                    v0 = local2_2 = Clutch.c ^ 91378918763842L;
                                                                    local4_3 = v0 ^ 122153718104371L;
                                                                    local6_4 = v0 ^ 72423790847450L;
                                                                    local8_5 = v0 ^ 67601189379743L;
                                                                    v1 = v0 ^ 59885539037076L;
                                                                    local10_6 = (int)(v1 >>> 48);
                                                                    local11_7 = v1 << 16 >>> 16;
                                                                    local13_8 = Clutch.c("\u00d9", (long)426887466140849078L, (long)local2_2);
                                                                    try {
                                                                        try {
                                                                            v2 = this;
                                                                            if (local13_8 != null) break block51;
                                                                            if (v2.k()) break block52;
                                                                        }
                                                                        catch (Pl v3) {
                                                                            throw Clutch.c("\u00d9", (Object)v3, (long)426793050107217531L, (long)local2_2);
                                                                        }
                                                                        this.w(new Object[0]);
                                                                        return;
                                                                    }
                                                                    catch (Pl v4) {
                                                                        throw Clutch.c("\u00d9", (Object)v4, (long)426793050107217531L, (long)local2_2);
                                                                    }
                                                                }
                                                                this.state6 = null;
                                                                v2 = this;
                                                            }
                                                            try {
                                                                try {
                                                                    v5 = new Object[1];
                                                                    v5[0] = local6_4;
                                                                    v6 = v2.S(v5);
                                                                    if (local13_8 != null) break block53;
                                                                    if (v6) break block54;
                                                                }
                                                                catch (Pl v7) {
                                                                    throw Clutch.c("\u00d9", (Object)v7, (long)426793050107217531L, (long)local2_2);
                                                                }
                                                                this.C(new Object[0]);
                                                                return;
                                                            }
                                                            catch (Pl v8) {
                                                                throw Clutch.c("\u00d9", (Object)v8, (long)426793050107217531L, (long)local2_2);
                                                            }
                                                        }
                                                        v6 = an.L.j().X((SI)an.L.B(), an.L.B().r().N(0.0, (double)(-this.slider2.O()), 0.0));
                                                    }
                                                    local14_9 = v6;
                                                    try {
                                                        if (!local14_9) {
                                                            return;
                                                        }
                                                    }
                                                    catch (Pl v9) {
                                                        throw Clutch.c("\u00d9", (Object)v9, (long)426793050107217531L, (long)local2_2);
                                                    }
                                                    v10 = new Object[1];
                                                    v10[0] = local8_5;
                                                    local15_10 = this.H(v10);
                                                    try {
                                                        try {
                                                            v11 = local15_10;
                                                            if (local13_8 != null) break block55;
                                                            if (v11 != null) break block56;
                                                        }
                                                        catch (Pl v12) {
                                                            throw Clutch.c("\u00d9", (Object)v12, (long)426793050107217531L, (long)local2_2);
                                                        }
                                                        this.C(new Object[0]);
                                                        return;
                                                    }
                                                    catch (Pl v13) {
                                                        throw Clutch.c("\u00d9", (Object)v13, (long)426793050107217531L, (long)local2_2);
                                                    }
                                                }
                                                v11 = local15_10;
                                            }
                                            local16_11 = wX.h((CR)v11);
                                            local17_12 = jF.i((wX)local16_11).J((Predicate<iq>)null).k();
                                            try {
                                                try {
                                                    v14 = local17_12;
                                                    if (local13_8 != null) break block57;
                                                    if (v14 != null) break block58;
                                                }
                                                catch (Pl v15) {
                                                    throw Clutch.c("\u00d9", (Object)v15, (long)426793050107217531L, (long)local2_2);
                                                }
                                                this.C(new Object[0]);
                                                return;
                                            }
                                            catch (Pl v16) {
                                                throw Clutch.c("\u00d9", (Object)v16, (long)426793050107217531L, (long)local2_2);
                                            }
                                        }
                                        v14 = local17_12;
                                    }
                                    local18_13 = v14.mc();
                                    local19_14 = S8.k((wX)local18_13.b(), (iq)local18_13.w(), (mz)an.L.B().M(), (na)this.state5);
                                    try {
                                        try {
                                            if (local13_8 != null) break block59;
                                            if (local19_14 != null) break block60;
                                        }
                                        catch (Pl v17) {
                                            throw Clutch.c("\u00d9", (Object)v17, (long)426793050107217531L, (long)local2_2);
                                        }
                                        this.C(new Object[0]);
                                        return;
                                    }
                                    catch (Pl v18) {
                                        throw Clutch.c("\u00d9", (Object)v18, (long)426793050107217531L, (long)local2_2);
                                    }
                                }
                                this.state4 = TU.S((mz)local19_14);
                                this.state3 = new Ff(local18_13.b(), local16_11, local18_13.w(), (double)local18_13.b().O(), this.state4);
                            }
                            local20_15 = this.state4;
                            v19 = local21_16 = ((Boolean)this.toggle1.f()).booleanValue();
                            try {
                                if (local13_8 != null) break block61;
                                if (v19 != 0) {
                                }

                            }
                            catch (Pl v20) {
                                throw Clutch.c("\u00d9", (Object)v20, (long)426793050107217531L, (long)local2_2);
                            }
                            local22_17 = local21_16 ^ Clutch.b("s", (int)4861, (long)(505924346273592618L ^ local2_2));
                            try {
                                if (local13_8 == null) break block62;

                                

                                v19 = local21_16 ^ Clutch.b("s", (int)11404, (long)(4683758526218423165L ^ local2_2));
                            }
                            catch (Pl v21) {
                                throw Clutch.c("\u00d9", (Object)v21, (long)426793050107217531L, (long)local2_2);
                            }
                        }
                        local22_17 = v19;
                        try {
                            if (local13_8 == null) break block62;

                            

                            while (true) {
                                v22 = an.L.B().S();
                                v23    = v22;
                                v24 = v22;
                                if (local13_8 != null) break block63;
                                break;
                            }
                        }
                        catch (Pl v25) {
                            throw Clutch.c("\u00d9", (Object)v25, (long)426793050107217531L, (long)local2_2);
                        }
                        local21_16 = v23   ;
                        if (v24 == 0) {}
                        local22_17 = local21_16 ^ Clutch.b("s", (int)4834, (long)(4367403161372259594L ^ local2_2));
                        try {
                            if (local13_8 == null) break block62;

                            

                            v24 = local21_16;
                            v23    = (int)Clutch.b("s", (int)8058, (long)(2758754871036737695L ^ local2_2));
                        }
                        catch (Pl v26) {
                            throw Clutch.c("\u00d9", (Object)v26, (long)426793050107217531L, (long)local2_2);
                        }
                    }
                    local22_17 = v24 ^ v23   ;
                    try {
                        try {
                            try {
                                if (local13_8 == null) break block62;

                                

                                while (true) {
                                    v27 = ei.C((CP)CP.JUMP);
                                    if (local13_8 != null) break block64;
                                    break;
                                }
                            }
                            catch (Pl v28) {
                                throw Clutch.c("\u00d9", (Object)v28, (long)426793050107217531L, (long)local2_2);
                            }
                            if (v27 != 0) {
                            }
                            ;
                        }
                        catch (Pl v29) {
                            throw Clutch.c("\u00d9", (Object)v29, (long)426793050107217531L, (long)local2_2);
                        }
                        v30 = yt.G();
                        if (local13_8 != null) break block65;
                    }
                    catch (Pl v31) {
                        throw Clutch.c("\u00d9", (Object)v31, (long)426793050107217531L, (long)local2_2);
                    }
                    v27 = local21_16 = v30;
                }
                if (v27 == 0) {}
                local22_17 = local21_16 ^ Clutch.b("s", (int)20364, (long)(4572196462293067894L ^ local2_2));
                try {
                    if (local13_8 == null) break block62;

                    

                    v30 = local21_16 ^ Clutch.b("s", (int)20450, (long)(2364248644385581061L ^ local2_2));
                }
                catch (Pl v32) {
                    throw Clutch.c("\u00d9", (Object)v32, (long)426793050107217531L, (long)local2_2);
                }
            }
            local22_17 = v30;
            if (local13_8 != null) {}
        }
        switch (local22_17 ^ local21_16 ^ Clutch.b("s", (int)11404, (long)(4683758526218423165L ^ local2_2))) {
            case 1: {
                continue;
            }
            case 3: {
                continue;
            }
            case 4: {

                

                v33 = new Object[3];
                v33[2] = Float.valueOf(yt.s());
                v33[1] = an.L.B().O();
                v33[0] = local4_3;
                this.state6 = Float.valueOf(Clutch.z(v33));
                local20_15 = TU.L((float)this.state6.floatValue(), (float)_P.n().y().i());
                ;
            }
            case 0:
            case 2:
            case 5: 

            {
                try {
                    if (local20_15 == null) return;
                    _P.n().s((Object)this, local20_15, this.component1.Q(), Priority.CRUCIAL);
                    return;
                }
                catch (Pl v34) {
                    throw Clutch.c("\u00d9", (Object)v34, (long)426793050107217531L, (long)local2_2);
                }
            }
        }
        throw null;
    }

    @EventHandler
    public void p(Y5 event) {
        Clutch hG2;
        lz lz2;
        long l;
        block33: {
            Clutch hG3;
            CallSite callSite;
            long l2;
            block32: {
                long l3;
                block30: {
                    block31: {
                        block28: {
                            block29: {
                                block26: {
                                    block27: {
                                        long l4 = l2 = c ^ 0x57E12C9DA1E8L;
                                        l = l4 ^ 0x66C67578E356L;
                                        l3 = l4 ^ 0x452499302970L;
                                        callSite = Clutch.c("\u00d9", (long)-8554975510792773860L, (long)l2);
                                        try {
                                            try {
                                                hG3 = this;
                                                if (callSite != null) break block26;
                                                if (hG3.D > E) break block27;
                                            }
                                            catch (Pl pl) {
                                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                                            }
                                            ++this.state8;
                                        }
                                        catch (Pl pl) {
                                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                                        }
                                    }
                                    hG3 = this;
                                }
                                try {
                                    try {
                                        if (callSite != null) break block28;
                                        if (hG3.a > n) break block29;
                                    }
                                    catch (Pl pl) {
                                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                                    }
                                    ++this.state7;
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                                }
                            }
                            hG3 = this;
                        }
                        try {
                            try {
                                if (callSite != null) break block30;
                                if (!hG3.k()) break block31;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                            }
                            this.state2.K();
                        }
                        catch (Pl pl) {
                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                        }
                    }
                    hG3 = this;
                }
                try {
                    try {
                        if (callSite != null) break block32;
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l3;
                        if (!hG3.S(objectArray)) return;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                    }
                    hG3 = this;
                }
                catch (Pl pl) {
                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                }
            }
            try {
                if (hG3.G == null) {
                    return;
                }
            }
            catch (Pl pl) {
                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
            }
            lz2 = F2.o((SI)an.L.B()).F(_P.n().y()).n(an.L.B().O()).W().X();
            try {
                if (lz2 == null) {
                    return;
                }
            }
            catch (Pl pl) {
                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
            }
            try {
                try {
                    hG2 = this;
                    if (callSite != null) break block33;
                    if (!hG2.G.c(lz2)) return;
                }
                catch (Pl pl) {
                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
                }
                hG2 = this;
            }
            catch (Pl pl) {
                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8555076781519107375L, (long)l2);
            }
        }
        hG2.z.t(() -> this.lambda$onTick$0(lz2, l));
    }

    private boolean N(Object[] args) {
        int n;
        block24: {
            int n2;
            block25: {
                rR rR2;
                CallSite callSite;
                long l;
                block21: {
                    Clutch hG2;
                    block23: {
                        block22: {
                            boolean bl;
                            block20: {
                                Clutch hG3;
                                block18: {
                                    block19: {
                                        l = (Long)objectArray[0];
                                        l = c ^ l;
                                        n2 = 1;
                                        callSite = Clutch.c("\u00d9", (long)-6916161165300664738L, (long)l);
                                        try {
                                            try {
                                                try {
                                                    hG3 = this;
                                                    if (callSite != null) break block18;
                                                    if (!hG3.Z.P()) break block19;
                                                }
                                                catch (Pl pl) {
                                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                                                }
                                                bl = an.L.B().S();
                                                if (1L > l || callSite != null) break block20;
                                            }
                                            catch (Pl pl) {
                                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                                            }
                                            if (!bl) break block19;
                                        }
                                        catch (Pl pl) {
                                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                                        }
                                        n2 = 0;
                                    }
                                    hG3 = this;
                                }
                                try {
                                    rR2 = hG3.q;
                                    if (1L >= l || callSite != null) break block21;
                                    bl = rR2.P();
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                                }
                            }
                            try {
                                try {
                                    if (!bl) break block22;
                                    hG2 = this;
                                    if (callSite != null) break block23;
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                                }
                                if (hG2.a <= Clutch.n) break block22;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                            }
                            n2 = 0;
                        }
                        hG2 = this;
                    }
                    rR2 = hG2.p;
                }
                try {
                    try {
                        try {
                            n = rR2.P();
                            if (callSite != null) break block24;
                            if (n == 0) break block25;
                        }
                        catch (Pl pl) {
                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                        }
                        double d = mz.D((float)0.0f, (float)an.L.B().a()).J(an.L.B().O()) - -1.0E-5;
                        n = d == 0.0 ? 0 : (d > 0.0 ? 1 : -1);
                        if (callSite != null) break block24;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                    }
                    if (n < 0) break block25;
                }
                catch (Pl pl) {
                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-6916400965910420589L, (long)l);
                }
                n2 = 0;
            }
            n = n2;
        }
        return n != 0;
    }

    private mz F(Object[] args) {
        mz mz2;
        block8: {
            long l = (Long)objectArray[3];
            mz mz3 = (mz)objectArray[0];
            l = c ^ l;
            mz mz4 = mz3.x(0.0, -1.0, 0.0);
            mz mz5 = null;
            CallSite callSite = Clutch.c("\u00d9", (long)-8704707480332021400L, (long)l);
            double d = Double.POSITIVE_INFINITY;
            double d2 = (Double)this.slider1.f() * (Double)this.slider1.f();
            Iterator iterator = ((Iterable)objectArray[1]).iterator();
            while (true) {
                if (iterator.hasNext()) {
                    block11: {
                        double d3;
                        block10: {
                            double d4;
                            mz mz6;
                            block9: {
                                mz2 = (mz)iterator.next();
                                if (callSite != null) break block8;
                                mz6 = mz2;
                                try {
                                    double d5 = mz3.Q(mz6) - d2;
                                    d4 = d5 == 0.0 ? 0 : (d5 > 0.0 ? 1 : -1);
                                    if (l <= -1487528346268263024L || callSite != null) break block9;
                                    if (d4 > 0) continue;
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8704763954552601435L, (long)l);
                                }
                                d4 = (double)((Predicate)objectArray[2]).test(mz6);
                            }
                            try {
                                if (d4 == false && callSite == null) continue;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8704763954552601435L, (long)l);
                            }
                            d3 = mz6.Q(mz4);
                            try {
                                if (callSite != null) break block10;
                                if (!(d3 < d)) break block11;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-8704763954552601435L, (long)l);
                            }
                            mz5 = mz6;
                        }
                        d = d3;
                    }
                    if (callSite == null) continue;
                }
                if (l > 1L) break;
            }
            mz2 = mz5;
        }
        return mz2;
    }

    private boolean S(Object[] args) {
        block34: {
            block32: {
                block31: {
                    block30: {
                        block29: {
                            block27: {
                                local2_2 = (Long)local1_1[0];
                                v0 = local2_2 = Clutch.c ^ local2_2;
                                local4_3 = v0 ^ 137741880418213L;
                                local6_4 = v0 ^ 6793511108658L;
                                local9_5 = _P.l();
                                local8_6 = Clutch.c("\u00d9", (long)-8603639403115061565L, (long)local2_2);
                                try {
                                    try {
                                        v1 = this.k();
                                        if (local8_6 != null) break block27;
                                        if (v1 == 0) break block28;
                                    }
                                    catch (Pl v2) {
                                        throw Clutch.c("\u00d9", (Object)v2, (long)-8603733003037930738L, (long)local2_2);
                                    }
                                    v1 = _P.u().b((Object)this);
                                }
                                catch (Pl v3) {
                                    throw Clutch.c("\u00d9", (Object)v3, (long)-8603733003037930738L, (long)local2_2);
                                }
                            }
                            try {
                                try {
                                    v4 = local8_6;
                                    if (local2_2 >= 0L) {
                                        if (v4 != null) break block29;
                                        if (v1 != 0) break block28;
                                    }

                                }
                                catch (Pl v5) {
                                    throw Clutch.c("\u00d9", (Object)v5, (long)-8603733003037930738L, (long)local2_2);
                                }
                                v1 = this.state8;
                            }
                            catch (Pl v6) {
                                throw Clutch.c("\u00d9", (Object)v6, (long)-8603733003037930738L, (long)local2_2);
                            }
                        }
                        try {
                            try {
                                try {
                                    v4 = local8_6;

                                    

                                    if (v4 != null) break block30;
                                    if (v1 <= Clutch.E) break block28;
                                }
                                catch (Pl v7) {
                                    throw Clutch.c("\u00d9", (Object)v7, (long)-8603733003037930738L, (long)local2_2);
                                }
                                v8 = local9_5;
                                v9 = this;
                                if (0L >= local2_2 || local8_6 != null) break block31;
                            }
                            catch (Pl v10) {
                                throw Clutch.c("\u00d9", (Object)v10, (long)-8603733003037930738L, (long)local2_2);
                            }
                            v1 = (int)v8.w((Object)v9, CEb.x);
                        }
                        catch (Pl v11) {
                            throw Clutch.c("\u00d9", (Object)v11, (long)-8603733003037930738L, (long)local2_2);
                        }
                    }
                    try {
                        if (v1 == 0) break block28;
                        v8 = local9_5;
                        v9 = this;
                    }
                    catch (Pl v12) {
                        throw Clutch.c("\u00d9", (Object)v12, (long)-8603733003037930738L, (long)local2_2);
                    }
                }
                try {
                    try {
                        try {
                            v13 = v8.w((Object)v9, CEb.W);
                            if (local8_6 != null) break block32;
                            if (!v13) break block28;
                        }
                        catch (Pl v14) {
                            throw Clutch.c("\u00d9", (Object)v14, (long)-8603733003037930738L, (long)local2_2);
                        }
                        v15 = this;
                        if (3179644549817797354L < local2_2 || local8_6 != null) break block33;
                    }
                    catch (Pl v16) {
                        throw Clutch.c("\u00d9", (Object)v16, (long)-8603733003037930738L, (long)local2_2);
                    }
                    v17 = new Object[1];
                    v17[0] = local6_4;
                    v13 = v15.N(v17);
                }
                catch (Pl v18) {
                    throw Clutch.c("\u00d9", (Object)v18, (long)-8603733003037930738L, (long)local2_2);
                }
            }
            if (v13) {
                block33: {
                    v15 = this;
                }
                try {
                    v19 = v15.s.G((Predicate<Pg>)null);
                    if (local8_6 != null) break block34;
                    if (!v19) break block28;
                }
                catch (Pl v20) {
                    throw Clutch.c("\u00d9", (Object)v20, (long)-8603733003037930738L, (long)local2_2);
                }
                v19 = true;
            } else {
                v19 = false;
            }
        }
        return v19;
    }

    private mz H(Object[] args) {
        long key = (Long) args[0];
        key = c ^ key;
        long key2 = key ^ 13411766934593L;
        mz base = an.L.B().f();
        int radius = (int) Math.ceil((Double) this.slider1.f());
        java.util.LinkedHashMap<wX, mz> out = new java.util.LinkedHashMap<>();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    mz pos = base.x((double) x, (double) y, (double) z);
                    wX block = wX.h(pos);
                    if (block == null) continue;
                    i9 state = an.L.j().R(block);
                    if (so.N(state.O())) continue;
                    if (state.h()) continue;
                    if ((Boolean) this.toggle2.f()) continue;
                    for (wX other : positions) {
                        if (other.O() != block.O()) continue;
                        mz box = pos.x((double) other.W(), (double) other.O(), (double) other.S());
                        out.putIfAbsent(box, box);
                    }
                }
            }
        }
        return F(new Object[]{base, out.values(), null, Long.valueOf(key2)});
    }

    private boolean q(long x, Pg b) {
        boolean bl;
        block13: {
            block14: {
                block12: {
                    CNM cNM;
                    CNM cNM2;
                    CallSite callSite;
                    block10: {
                        block11: {
                            CNM cNM3;
                            l = c ^ l;
                            callSite = Clutch.c("\u00d9", (long)-30496623592363575L, (long)l);
                            try {
                                cNM3 = pg == null ? null : ia.N().A().u(pg.Q());
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-30545960187266044L, (long)l);
                            }
                            cNM2 = cNM3;
                            try {
                                try {
                                    cNM = cNM2;
                                    if (1L > l || callSite != null) break block10;
                                    if (cNM != null) break block11;
                                }
                                catch (Pl pl) {
                                    throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-30545960187266044L, (long)l);
                                }
                                return false;
                            }
                            catch (Pl pl) {
                                throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-30545960187266044L, (long)l);
                            }
                        }
                        cNM = cNM2;
                    }
                    try {
                        try {
                            if (cNM == iY.rB) break block12;
                            bl = ia.N().w().V(cNM2).R((bf)an.L.j(), wX.e);
                            if (callSite != null) break block13;
                        }
                        catch (Pl pl) {
                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-30545960187266044L, (long)l);
                        }
                        if (!bl) break block14;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-30545960187266044L, (long)l);
                    }
                }
                bl = true;
                break block13;
            }
            bl = false;
        }
        return bl;
    }

    static float z(Object[] args) {
        float f;
        block6: {
            float f2;
            block5: {
                mz mz2;
                block4: {
                    mz mz3 = (mz)objectArray[1];
                    long l = (Long)objectArray[0];
                    f2 = ((Float)objectArray[2]).floatValue();
                    l = c ^ l;
                    CallSite callSite = Clutch.c("\u00d9", (long)-1409462532477830614L, (long)l);
                    try {
                        try {
                            mz2 = mz3;
                            if (callSite != null) break block4;
                            if (!(mz2.M() > 1.0E-7)) break block5;
                        }
                        catch (Pl pl) {
                            throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-1409546778567184409L, (long)l);
                        }
                        mz2 = mz3;
                    }
                    catch (Pl pl) {
                        throw Clutch.c("\u00d9", (Object)((Object)pl), (long)-1409546778567184409L, (long)l);
                    }
                }
                f = (float)F7.T((mz)mz2);
                break block6;
            }
            f = f2;
        }
        return f;
    }

    private void C(Object[] args) {
        this.state3 = null;
    }

    private void w(Object[] args) {
        this.C(new Object[0]);
        this.state1.y();
        this.state4 = null;
        this.state5 = null;
        this.state6 = null;
        this.state7 = attempts + 1;
        this.state8 = failures + 1;
    }
}

 




