 















package recovered.modules.visuals;

import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class Trails extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Trails.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Trails.class, site, args); }

    private final List<HW> f;
    private final bZ selectSetting;
    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final AG colorSetting;
    private final bN sliderSetting;
    private final HI w;
    private final HY N;
    private final AR g;
    private final AQ modeSetting;
    private final Map<CEs, List<HZ>> v;
    private final Ou U;
    private static AY[] L;

    public Trails() {
        block4: {
            boolean bl;
            long l;
            block6: {
                block5: {
                    l = c ^ 0x51CB74EE8D38L;
                    super(eu.B((int)Trails.a("l", (int)8876, (long)(0x579386F8FB852130L ^ l)), (boolean)false, (zO)zO.Z));
                    this.f = new ArrayList<HW>();
                    this.selectSetting = new bZ((xr)this, N9.N((int[])new int[]{(int)Trails.a("l", (int)28882, (long)(0x623214897B587369L ^ l)), (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l)), (int)Trails.a("l", (int)2552, (long)(0x6F39E0D4768E0A6CL ^ l)), (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l))}));
                    int[] nArray = new int[Trails.a("l", (int)4372, (long)(0x4E6F639152A4929DL ^ l))];
                    nArray[0] = (int)Trails.a("l", (int)30459, (long)(0x5707C01B74BE756EL ^ l));
                    nArray[1] = (int)Trails.a("l", (int)17623, (long)(0x205F56552E6DC749L ^ l));
                    nArray[2] = (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l));
                    nArray[3] = (int)Trails.a("l", (int)31364, (long)(0x6DD7FA8CAA877902L ^ l));
                    nArray[4] = (int)Trails.a("l", (int)27658, (long)(0x68C5390015576F8FL ^ l));
                    nArray[5] = (int)Trails.a("l", (int)31795, (long)(0x5AD316A27613FFA9L ^ l));
                    nArray[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))] = (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l));
                    nArray[Trails.a("l", (int)16616, (long)(0x57BFE97C6D5A4370L ^ l))] = (int)Trails.a("l", (int)4524, (long)(0x43DC60162A9E1222L ^ l));
                    this.groupSetting = new bu((xr)this, N9.N((int[])nArray));
                    int[] nArray2 = new int[Trails.a("l", (int)16616, (long)(0x57BFE97C6D5A4370L ^ l))];
                    nArray2[0] = (int)Trails.a("l", (int)16564, (long)(0x2A8A2B32FFCD433EL ^ l));
                    nArray2[1] = (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l));
                    nArray2[2] = (int)Trails.a("l", (int)2758, (long)(0x4AAF9C121D1F094BL ^ l));
                    nArray2[3] = (int)Trails.a("l", (int)20829, (long)(0x1512FB6C68D52E5L ^ l));
                    nArray2[4] = (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l));
                    nArray2[5] = (int)Trails.a("l", (int)4524, (long)(0x43DC60162A9E1222L ^ l));
                    nArray2[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))] = (int)Trails.a("l", (int)14765, (long)(0x62F5C61F85B93A2EL ^ l));
                    this.groupOption = new rR(this.groupSetting, N9.N((int[])nArray2));
                    int[] nArray3 = new int[Trails.a("l", (int)16616, (long)(0x57BFE97C6D5A4370L ^ l))];
                    nArray3[0] = (int)Trails.a("l", (int)31795, (long)(0x5AD316A27613FFA9L ^ l));
                    nArray3[1] = (int)Trails.a("l", (int)4524, (long)(0x43DC60162A9E1222L ^ l));
                    nArray3[2] = (int)Trails.a("l", (int)11017, (long)(0x353EA92CEE8D289BL ^ l));
                    nArray3[3] = (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l));
                    nArray3[4] = (int)Trails.a("l", (int)29977, (long)(0x67342AC9B3857692L ^ l));
                    nArray3[5] = (int)Trails.a("l", (int)2552, (long)(0x6F39E0D4768E0A6CL ^ l));
                    nArray3[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))] = (int)Trails.a("l", (int)14765, (long)(0x62F5C61F85B93A2EL ^ l));
                    this.groupOption2 = new rR(this.groupSetting, N9.N((int[])nArray3));
                    int[] nArray4 = new int[Trails.a("l", (int)14806, (long)(0x4E8374A4364F3A5AL ^ l))];
                    nArray4[0] = (int)Trails.a("l", (int)1138, (long)(0x674820AEBB0A87E5L ^ l));
                    nArray4[1] = (int)Trails.a("l", (int)29977, (long)(0x67342AC9B3857692L ^ l));
                    nArray4[2] = (int)Trails.a("l", (int)31499, (long)(0xE3BBE44EE1C7896L ^ l));
                    nArray4[3] = (int)Trails.a("l", (int)11017, (long)(0x353EA92CEE8D289BL ^ l));
                    nArray4[4] = (int)Trails.a("l", (int)14765, (long)(0x62F5C61F85B93A2EL ^ l));
                    nArray4[5] = (int)Trails.a("l", (int)11017, (long)(0x353EA92CEE8D289BL ^ l));
                    nArray4[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))] = (int)Trails.a("l", (int)4075, (long)(0x245FCA5AD1C50C6BL ^ l));
                    nArray4[Trails.a("l", (int)16616, (long)(0x57BFE97C6D5A4370L ^ l))] = (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l));
                    nArray4[Trails.a("l", (int)4372, (long)(0x4E6F639152A4929DL ^ l))] = (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l));
                    nArray4[Trails.a("l", (int)29085, (long)(0x6A67BE7276C47227L ^ l))] = (int)Trails.a("l", (int)14765, (long)(0x62F5C61F85B93A2EL ^ l));
                    this.groupOption3 = new rR(this.groupSetting, N9.N((int[])nArray4));
                    this.groupOption4 = new rR(this.groupSetting, N9.N((int[])new int[]{(int)Trails.a("l", (int)30459, (long)(0x5707C01B74BE756EL ^ l)), (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l)), (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l)), (int)Trails.a("l", (int)30795, (long)(0x508FE34F59247BD2L ^ l))})).O();
                    this.colorSetting = new AG((xr)this, N9.N((int[])new int[]{(int)Trails.a("l", (int)17353, (long)(0x10D9D342FB78C04BL ^ l)), (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l)), (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l)), (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l)), (int)Trails.a("l", (int)4524, (long)(0x43DC60162A9E1222L ^ l))})).w(C0b.S((pD)_P.y().e().z()));
                    CallSite callSite = Trails.b("r", (long)2865393325005512555L, (long)l);
                    try {
                        try {
                            int[] nArray5 = new int[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))];
                            nArray5[0] = (int)Trails.a("l", (int)6716, (long)(0x6268D469A50599A3L ^ l));
                            nArray5[1] = (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l));
                            nArray5[2] = (int)Trails.a("l", (int)29977, (long)(0x67342AC9B3857692L ^ l));
                            nArray5[3] = (int)Trails.a("l", (int)917, (long)(0x7399114CD7110003L ^ l));
                            nArray5[4] = (int)Trails.a("l", (int)26765, (long)(0x5A6F69E826676B1CL ^ l));
                            nArray5[5] = (int)Trails.a("l", (int)17623, (long)(0x205F56552E6DC749L ^ l));
                            this.sliderSetting = new bN((xr)this, N9.N((int[])nArray5)).N(0.01).j(2.0).B(5.0).F(3.0);
                            this.w = new HI(this);
                            this.N = new HY(this);
                            this.g = new AR((xr)this, () -> false);
                            int[] nArray6 = new int[Trails.a("l", (int)1097, (long)(0x4411A58ECACC07D2L ^ l))];
                            nArray6[0] = (int)Trails.a("l", (int)1138, (long)(0x674820AEBB0A87E5L ^ l));
                            nArray6[1] = (int)Trails.a("l", (int)917, (long)(0x7399114CD7110003L ^ l));
                            nArray6[2] = (int)Trails.a("l", (int)29977, (long)(0x67342AC9B3857692L ^ l));
                            nArray6[3] = (int)Trails.a("l", (int)26503, (long)(0x56BF5C07F0F76400L ^ l));
                            nArray6[4] = (int)Trails.a("l", (int)4524, (long)(0x43DC60162A9E1222L ^ l));
                            nArray6[5] = (int)Trails.a("l", (int)15567, (long)(0x22B1514C5A24BF5CL ^ l));
                            nArray6[Trails.a("l", (int)6569, (long)(0x6C51FB3E147C9A26L ^ l))] = (int)Trails.a("l", (int)27658, (long)(0x68C5390015576F8FL ^ l));
                            nArray6[Trails.a("l", (int)16616, (long)(0x57BFE97C6D5A4370L ^ l))] = (int)Trails.a("l", (int)5500, (long)(0x19DB73ED355696ECL ^ l));
                            nArray6[Trails.a("l", (int)4372, (long)(0x4E6F639152A4929DL ^ l))] = (int)Trails.a("l", (int)2758, (long)(0x4AAF9C121D1F094BL ^ l));
                            nArray6[Trails.a("l", (int)29085, (long)(0x6A67BE7276C47227L ^ l))] = (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l));
                            nArray6[Trails.a("l", (int)14806, (long)(0x4E8374A4364F3A5AL ^ l))] = (int)Trails.a("l", (int)16653, (long)(0x47371E948031C28CL ^ l));
                            nArray6[Trails.a("l", (int)28517, (long)(0x7E57C020DE126CE1L ^ l))] = (int)Trails.a("l", (int)14765, (long)(0x62F5C61F85B93A2EL ^ l));
                            this.modeSetting = new AQ((xr)this, N9.N((int[])nArray6));
                            this.v = new HashMap<CEs, List<HZ>>();
                            this.U = new Ou(this);
                            this.w.m();
                            this.sliderSetting.P(() -> this.m(new Object[0]).e());
                            this.selectSetting.Z(this::z);
                            if (callSite == null) break block4;
                            if (Trails.b("r", (long)2864895269705238697L, (long)l) == false) break block5;
                        }
                        catch (Pl pl) {
                            throw Trails.b("r", (Object)((Object)pl), (long)2865226203151596211L, (long)l);
                        }
                        bl = false;
                        break block6;
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)2865226203151596211L, (long)l);
                    }
                }
                bl = true;
            }
            Trails.b("r", (boolean)bl, (long)2865186166263833213L, (long)l);
        }
    }

    public void W() {
        super.W();
        this.o();
    }

    @EventHandler
    public void y(Yw param1) {
        Trails uW;
        block4: {
            block5: {
                long l = c ^ 0xBFCC6BF60BCL;
                CallSite callSite = Trails.b("r", (long)-3870924987549650193L, (long)l);
                try {
                    try {
                        uW = this;
                        if (callSite != null) break block4;
                        if (uW.k()) break block5;
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)-3871109709651241161L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw Trails.b("r", (Object)((Object)pl), (long)-3871109709651241161L, (long)l);
                }
            }
            uW = this;
        }
        uW.m(new Object[0]).g(this.U);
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

    public void x(cC param1, J param2, Dw param3) {
        block10: {
            HW hW;
            block11: {
                Trails uW;
                CallSite callSite;
                long l;
                long l2;
                block8: {
                    block9: {
                        l2 = c ^ 0x690A7288131DL;
                        l = l2 ^ 0x4D0B4642F0BFL;
                        callSite = Trails.b("r", (long)-5051115954430541490L, (long)l2);
                        try {
                            try {
                                uW = this;
                                if (callSite != null) break block8;
                                if (uW.k()) break block9;
                            }
                            catch (Pl pl) {
                                throw Trails.b("r", (Object)((Object)pl), (long)-5051230308324907882L, (long)l2);
                            }
                            this.o();
                            return;
                        }
                        catch (Pl pl) {
                            throw Trails.b("r", (Object)((Object)pl), (long)-5051230308324907882L, (long)l2);
                        }
                    }
                    uW = this;
                }
                hW = uW.m(new Object[0]);
                try {
                    try {
                        if (callSite != null) break block10;
                        this.U.c(j.q());
                        if (!hW.G()) break block11;
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)-5051230308324907882L, (long)l2);
                    }
                    Object[] objectArray = new Object[3];
                    objectArray[2] = l;
                    objectArray[1] = hW;
                    objectArray[0] = j;
                    this.j(objectArray);
                }
                catch (Pl pl) {
                    throw Trails.b("r", (Object)((Object)pl), (long)-5051230308324907882L, (long)l2);
                }
            }
            hW.N(this.U);
        }
    }

    public void o() {
        this.v.clear();
        this.z();
    }

    public long F() {
        return (125.0F * this.sliderSetting.O());
    }

    public boolean W(CEs param1, Gr param2) {
        boolean bl;
        CallSite callSite;
        long l;
        block30: {
            rR rR2;
            block28: {
                block29: {
                    block25: {
                        Trails uW;
                        block27: {
                            block26: {
                                block24: {
                                    l = c ^ 0x632EAB535AEFL;
                                    callSite = Trails.b("r", (long)-1147046908720101188L, (long)l);
                                    try {
                                        try {
                                            try {
                                                if (cEs != an.L.B()) break block24;
                                                rR2 = this.groupOption4;
                                                if (callSite != null) break block25;
                                            }
                                            catch (Pl pl) {
                                                throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                            }
                                            if (rR2.P()) break block26;
                                            return false;
                                        }
                                        catch (Pl pl) {
                                            throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                        }
                                    }
                                    catch (Pl pl) {
                                        throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                    }
                                }
                                try {
                                    try {
                                        uW = this;
                                        if (callSite != null) break block27;
                                        if (uW.s.P()) break block26;
                                        return false;
                                    }
                                    catch (Pl pl) {
                                        throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                    }
                                }
                                catch (Pl pl) {
                                    throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                }
                            }
                            uW = this;
                        }
                        rR2 = uW.d;
                    }
                    try {
                        try {
                            try {
                                try {
                                    if (callSite != null) break block28;
                                    if (rR2.P()) break block29;
                                }
                                catch (Pl pl) {
                                    throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                                }
                                bl = gr.V(cEs);
                                if (callSite != null) break block30;
                            }
                            catch (Pl pl) {
                                throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                            }
                            if (!bl) break block29;
                            return false;
                        }
                        catch (Pl pl) {
                            throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                        }
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                    }
                }
                rR2 = this.groupOption3;
            }
            bl = rR2.P();
        }
        try {
            try {
                try {
                    if (callSite != null) return bl;
                    if (bl) return true;
                }
                catch (Pl pl) {
                    throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
                }
                bl = cEs.p();
                if (callSite != null) return bl;
            }
            catch (Pl pl) {
                throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
            }
            if (bl) return false;
            return true;
        }
        catch (Pl pl) {
            throw Trails.b("r", (Object)((Object)pl), (long)-1147178855094538908L, (long)l);
        }
    }

    public boolean b(CEs param1) {
        boolean bl;
        block5: {
            block6: {
                block4: {
                    long l = c ^ 0x65432893D2E3L;
                    CallSite callSite = Trails.b("r", (long)8653904747365384368L, (long)l);
                    try {
                        try {
                            if (cEs != an.L.B()) break block4;
                            bl = ia.N().L().e().e();
                            if (callSite != null) break block5;
                        }
                        catch (Pl pl) {
                            throw Trails.b("r", (Object)((Object)pl), (long)8653772809606047080L, (long)l);
                        }
                        if (bl) break block6;
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)8653772809606047080L, (long)l);
                    }
                }
                bl = true;
                break block5;
            }
            bl = false;
        }
        return bl;
    }

    private void j(Object[] param1) {
        J j = (J)objectArray[0];
        long l = (Long)objectArray[2];
        long l2 = l = c ^ l;
        long l3 = l2 ^ 0x65A148A1ED50L;
        long l4 = l2 ^ 0x2B82FA377C5CL;
        long l5 = l2 ^ 0x7869BED027BFL;
        int n = (int)(l5 >>> 32);
        int n2 = (int)(l5 << 32 >>> 40);
        int n3 = (int)(l5 << 56 >>> 56);
        List list = an.L.j().d();
        CallSite callSite = Trails.b("r", (long)-2044388868930184440L, (long)l);
        this.v.keySet().removeIf(cEs -> {
            boolean bl;
            block2: {
                block3: {
                    l4 = c ^ l4;
                    CallSite callSite = Trails.b("r", (long)3820655866515393965L, (long)l4);
                    try {
                        bl = j.e(cEs);
                        if (callSite != null) break block2;
                        if (bl) break block3;
                    }
                    catch (Pl pl) {
                        throw Trails.b("r", (Object)((Object)pl), (long)3820471153280870517L, (long)l4);
                    }
                    bl = true;
                    break block2;
                }
                bl = false;
            }
            return bl;
        });
        long l6 = this.U.c();
        long l7 = this.F();
        Gr gr = _P.l();
        CallSite callSite2 = callSite;
        Iterator iterator = list.iterator();
        while (true) {
            if (iterator.hasNext()) {
                mz mz2;
                List list2;
                CEs cEs2;
                block26: {
                    double d;
                    mz mz3;
                    block31: {
                        mz mz4;
                        block30: {
                            mz mz5;
                            block29: {
                                List list3;
                                block27: {
                                    block28: {
                                        block24: {
                                            Object object;
                                            block22: {
                                                block23: {
                                                    cEs2 = (CEs)iterator.next();
                                                    try {
                                                        try {
                                                            object = this;
                                                            if (callSite2 != null) break block22;
                                                            if (object.W(cEs2, gr)) break block23;
                                                        }
                                                        catch (Pl pl) {
                                                            throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                                        }
                                                        if (callSite2 == null) continue;
                                                    }
                                                    catch (Pl pl) {
                                                        throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                                    }
                                                }
                                                object = this.v.computeIfAbsent(cEs2, arg_0 -> Trails.lambda$trackPositions$1(n, n2, (byte)n3, arg_0));
                                            }
                                            list2 = (List)object;
                                            mz3 = cEs2.h(this.U.l());
                                            mz2 = null;
                                            try {
                                                block25: {
                                                    try {
                                                        try {
                                                            try {
                                                                list3 = list2;
                                                                if (callSite2 != null) break block24;
                                                                if (list3.isEmpty()) break block25;
                                                            }
                                                            catch (Pl pl) {
                                                                throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                                            }
                                                            list3 = list2;
                                                            if (l < 1L || callSite2 != null) break block24;
                                                        }
                                                        catch (Pl pl) {
                                                            throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                                        }
                                                        if (((HZ)list3.getLast()).DG().equals((Object)mz3)) break block26;
                                                    }
                                                    catch (Pl pl) {
                                                        throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                                    }
                                                }
                                                list3 = list2;
                                            }
                                            catch (Pl pl) {
                                                throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                            }
                                        }
                                        try {
                                            try {
                                                if (callSite2 != null) break block27;
                                                if (!list3.isEmpty()) break block28;
                                            }
                                            catch (Pl pl) {
                                                throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                            }
                                            mz5 = null;
                                            break block29;
                                        }
                                        catch (Pl pl) {
                                            throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                                        }
                                    }
                                    list3 = list2.getLast();
                                }
                                mz5 = ((HZ)list3).DG();
                            }
                            mz2 = mz5;
                            try {
                                mz4 = mz2;
                                if (1L > l || callSite2 != null) break block30;
                                if (mz4 == null) break block31;
                            }
                            catch (Pl pl) {
                                throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                            }
                            mz4 = mz2;
                        }
                        try {
                            double d2 = mz4.Q(mz3) - 256.0;
                            d = d2 == 0.0 ? 0 : (d2 > 0.0 ? 1 : -1);
                            if (callSite2 != null) break block26;
                            if (d <= 0) break block31;
                        }
                        catch (Pl pl) {
                            throw Trails.b("r", (Object)((Object)pl), (long)-2044520813660455216L, (long)l);
                        }
                        list2.clear();
                        mz2 = null;
                    }
                    d = (double)list2.add(new HZ(mz3, l6));
                }
                list2.removeIf(hZ -> {
                    long l4;
                    block2: {
                        block3: {
                            l3 = c ^ l3;
                            CallSite callSite = Trails.b("r", (long)-6626487856745472863L, (long)l3);
                            try {
                                long l5 = l6 - hZ.U1() - l7;
                                l4 = l5 == 0L ? 0 : (l5 < 0L ? -1 : 1);
                                if (callSite != null) break block2;
                                if (l4 <= 0) break block3;
                            }
                            catch (Pl pl) {
                                throw Trails.b("r", (Object)((Object)pl), (long)-6626690171293632135L, (long)l3);
                            }
                            l4 = 1;
                            break block2;
                        }
                        l4 = 0;
                    }
                    return (boolean)l4;
                });
                ((HW)objectArray[1]).B(this.U, cEs2, list2, mz2);
                if (callSite2 == null) continue;
            }
            if (1L <= l) break;
        }
    }

    private void z() {
        this.f.forEach(HW::D);
    }

    private HW m(Object[] var1) {
        return this.f.get(this.selectSetting.X());
    }

    public List<HW> z() {
        return this.f;
    }

    public bZ S() {
        return this.selectSetting;
    }

    public bu o() {
        return this.groupSetting;
    }

    public rR o() {
        return this.groupOption;
    }

    public rR V() {
        return this.groupOption2;
    }

    public rR t() {
        return this.groupOption3;
    }

    public rR i() {
        return this.groupOption4;
    }

    public AG Y() {
        return this.colorSetting;
    }

    public bN U() {
        return this.sliderSetting;
    }

    public HI k() {
        return this.w;
    }

    public HY Y() {
        return this.N;
    }

    public AR O() {
        return this.g;
    }

    public AQ q() {
        return this.modeSetting;
    }

    public Map<CEs, List<HZ>> p() {
        return this.v;
    }

    public Ou o() {
        return this.U;
    }

    public static void v(AY[] var0) {
        L = var0;
    }

    public static AY[] n() {
        return L;
    }

}

 




