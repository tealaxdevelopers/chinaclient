 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class Trajectories extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Trajectories.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Trajectories.class, site, args); }

    private final AG colorSetting;
    private final AG colorSetting2;
    private final AG colorSetting3;
    private final AQ modeSetting;
    private final Wo[] q;
    private final List<mz> s;
    private final List<W5> O;

    public Trajectories() {
        
        super(eu.B("Trajectories", false, zO.Z));
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());
        this.colorSetting2 = new AG(this, N9.N( )).Y(_P.y().e().z());
        this.colorSetting3 = new AG(this, N9.N( )).Y(_P.y().e().z().c(0.5));
        this.modeSetting = new AQ(this, N9.N( )).A(true);

        
        this.q = new Wo[]{new Wo(0L  , this), new Wo(0L  , this), new Wo(0L  , this)};
        this.s = new ArrayList<>();
        this.O = new ArrayList<>(2);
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
        boolean bl;
        block16: {
            Trajectories uM;
            TU tU;
            float f;
            Pg pg;
            long l;
            block14: {
                boolean bl2;
                CallSite callSite;
                long l2;
                long l3;
                long l4;
                block12: {
                    block13: {
                        long l5 = l4 = a ^ 0x47C6CE5EE6B5L;
                        l3 = l5 ^ 0x62BFA219BC3BL;
                        l = l5 ^ 0x349713CE6171L;
                        l2 = l5 ^ 0x6EBF435F5F87L;
                        callSite = Trajectories.b("\u00aa", (long)-5051531200920466035L, (long)l4);
                        try {
                            bl2 = this.k();
                            if (callSite != null) break block12;
                            if (bl2) break block13;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5051456657169201029L, (long)l4);
                        }
                        return;
                    }
                    bl2 = ia.N().L().e().e();
                }
                if (!bl2) {
                    return;
                }
                Object[] objectArray = new Object[1];
                objectArray[0] = l2;
                pg = this.c(objectArray);
                try {
                    if (pg == null) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5051456657169201029L, (long)l4);
                }
                f = j.q();
                bl = ia.N().L().C();
                ia.N().L().u(false);
                tU = _P.n().y();
                try {
                    block15: {
                        try {
                            try {
                                uM = this;
                                if (callSite != null) break block14;
                                Object[] objectArray2 = new Object[2];
                                objectArray2[1] = l3;
                                objectArray2[0] = pg;
                                if (!uM.Z(objectArray2)) break block15;
                            }
                            catch (Pl pl) {
                                throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5051456657169201029L, (long)l4);
                            }
                            Object[] objectArray3 = new Object[5];
                            objectArray3[4] = l;
                            objectArray3[3] = Float.valueOf(f);
                            objectArray3[2] = TU.L((float)(tU.b() - 10.0f), (float)tU.i());
                            objectArray3[1] = pg;
                            objectArray3[0] = this.q[0];
                            this.T(objectArray3);
                            Object[] objectArray4 = new Object[5];
                            objectArray4[4] = l;
                            objectArray4[3] = Float.valueOf(f);
                            objectArray4[2] = tU;
                            objectArray4[1] = pg;
                            objectArray4[0] = this.q[1];
                            this.T(objectArray4);
                            Object[] objectArray5 = new Object[5];
                            objectArray5[4] = l;
                            objectArray5[3] = Float.valueOf(f);
                            objectArray5[2] = TU.L((float)(tU.b() + 10.0f), (float)tU.i());
                            objectArray5[1] = pg;
                            objectArray5[0] = this.q[2];
                            this.T(objectArray5);
                            if (callSite == null) break block16;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5051456657169201029L, (long)l4);
                        }
                    }
                    uM = this;
                }
                catch (Pl pl) {
                    throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5051456657169201029L, (long)l4);
                }
            }
            Object[] objectArray = new Object[5];
            objectArray[4] = l;
            objectArray[3] = Float.valueOf(f);
            objectArray[2] = tU;
            objectArray[1] = pg;
            objectArray[0] = this.q[1];
            uM.T(objectArray);
        }
        ia.N().L().u(bl);
    }

    private Pg c(Object[] param1) {
        Pg pg;
        block10: {
            block11: {
                Pg pg2;
                CallSite callSite;
                long l;
                block8: {
                    block9: {
                        l = (Long)objectArray[0];
                        l = a ^ l;
                        Pg pg3 = an.L.B().s();
                        callSite = Trajectories.b("\u00aa", (long)-5101630936598622885L, (long)l);
                        try {
                            try {
                                pg2 = pg3;
                                if (callSite != null) break block8;
                                if (!pN.C((CNH)pg2.Q())) break block9;
                            }
                            catch (Pl pl) {
                                throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5101566288990975827L, (long)l);
                            }
                            return pg3;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5101566288990975827L, (long)l);
                        }
                    }
                    pg2 = an.L.B().E();
                }
                Pg pg4 = pg2;
                try {
                    try {
                        pg = pg4;
                        if (callSite != null) break block10;
                        if (!pN.C((CNH)pg.Q())) break block11;
                    }
                    catch (Pl pl) {
                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5101566288990975827L, (long)l);
                    }
                    pg = pg4;
                    break block10;
                }
                catch (Pl pl) {
                    throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-5101566288990975827L, (long)l);
                }
            }
            pg = null;
        }
        return pg;
    }

    private boolean Z(Object[] param1) {
        boolean bl;
        block8: {
            block7: {
                Pg pg;
                CallSite callSite;
                long l;
                block6: {
                    Pg pg2 = (Pg)objectArray[0];
                    l = (Long)objectArray[1];
                    l = a ^ l;
                    callSite = Trajectories.b("\u00aa", (long)6525524208848711399L, (long)l);
                    try {
                        try {
                            pg = pg2;
                            if (callSite != null) break block6;
                            if (!pg.k(E5.J)) break block7;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)6525597652557703953L, (long)l);
                        }
                        pg = pg2;
                    }
                    catch (Pl pl) {
                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)6525597652557703953L, (long)l);
                    }
                }
                try {
                    bl = pg.o(VA.N);
                    if (callSite != null) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)6525597652557703953L, (long)l);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    private void T(Object[] param1) {
        block36: {
            block37: {
                block35: {
                    block38: {
                        block33: {
                            local5_2 = (Wo)local1_1[0];
                            local6_3 = (TU)local1_1[2];
                            local3_4 = (Long)local1_1[4];
                            local2_5 = ((Float)local1_1[3]).floatValue();
                            local7_6 = (Pg)local1_1[1];
                            v0 = local3_4 = Trajectories.a ^ local3_4;
                            local8_7 = v0 ^ 30132443740480L;
                            local10_8 = v0 ^ 7842253776755L;
                            local12_9 = Trajectories.b("\u00aa", (long)-8663509954324040787L, (long)local3_4);
                            v1 = new Object[3];
                            v1[2] = local6_3;
                            v1[1] = local8_7;
                            v1[0] = local7_6;
                            v2 = local15_10 = local5_2.B(v1);
                            try {
                                if (local12_9 != null) break block33;
                                if (v2 == 0) {
                                }

                            }
                            catch (Pl v3) {
                                throw Trajectories.b("\u00aa", (Object)v3, (long)-8663304637412739493L, (long)local3_4);
                            }
                            v4 = local15_10;
                            v5 = Trajectories.a("h", (int)10072, (long)(8752141756225772836L ^ local3_4));
                            if (0L >= local3_4) {}
                            local16_11 = v4 ^ v5;
                            try {
                                if (local12_9 == null) {}

                                

                                v4 = local15_10;
                                v5 = Trajectories.a("h", (int)5988, (long)(6500132298032377106L ^ local3_4));

                                

                                v2 = v4 ^ v5;
                            }
                            catch (Pl v6) {
                                throw Trajectories.b("\u00aa", (Object)v6, (long)-8663304637412739493L, (long)local3_4);
                            }
                        }
                        local16_11 = v2;
                        if (1L > local3_4) break block38;
                        try {
                            if (local12_9 != null) 

                            {
                                while (true) {
                                    v7 = new Object[3];
                                    v7[2] = local6_3;
                                    v7[1] = local7_6;
                                    v7[0] = local10_8;
                                    local5_2.z(v7);
                                    break;
                                }
                            }

                        }
                        catch (Pl v8) {
                            throw Trajectories.b("\u00aa", (Object)v8, (long)-8663304637412739493L, (long)local3_4);
                        }
                    }
                    block23: while (true) {
                        block42: {
                            block41: {
                                block34: {
                                    block40: {
                                        block39: {
                                            v9 = local5_2.isEmpty();
                                            v10    = v9;
                                            v11 = v9;
                                            if (local12_9 != null) break block39;
                                            local15_10 = v10   ;
                                            if (local3_4 <= 0L) break block40;
                                            if (3068282934595126362L < local3_4) {}
                                            if (v11 == 0) {}
                                            v12 = local15_10;
                                            v13 = 10126;
                                            v14 = 3662347582281145824L;
                                            v15 = local3_4;
                                            if (1L > local3_4) break block41;
                                            local16_11 = v12 ^ Trajectories.a("h", (int)v13, (long)(v14 ^ v15));
                                            try {
                                                if (local12_9 == null) break block34;

                                                

                                                v11 = local15_10;

                                                

                                                v10    = (int)Trajectories.a("h", (int)5249, (long)(2212567747124260590L ^ local3_4));
                                            }
                                            catch (Pl v16) {
                                                throw Trajectories.b("\u00aa", (Object)v16, (long)-8663304637412739493L, (long)local3_4);
                                            }
                                        }
                                        v17 = v11 ^ v10   ;
                                    }
                                    if (1L < local3_4) {
                                        local16_11 = v17;
                                        try {
                                            if (local12_9 != null) {
                                                return;
                                            }
                                        }
                                        catch (Pl v18) {
                                            throw Trajectories.b("\u00aa", (Object)v18, (long)-8663304637412739493L, (long)local3_4);
                                        }
                                    }
                                    break block42;
                                }
                                v12 = local16_11 ^ local15_10;
                                v13 = 10072;
                                v14 = 8752141756225772836L;
                                v15 = local3_4;
                            }
                            v17 = v12 ^ Trajectories.a("h", (int)v13, (long)(v14 ^ v15));
                        }
                        switch (v17) {
                            case 0: {
                                continue;
                            }
                            case 2: {
                                continue block23;
                            }
                            case 1: {
                                return;
                            }
                            case 3: {
                                local13_12 = an.L.B().h(local2_5).b(an.L.B().f());
                                this.s.clear();
                                break block23;
                            }
                            default: {
                                throw null;
                            }
                        }
                        break;
                    }
                    block24: for (local14_13 = 0; local14_13 < local5_2.size(); ++local14_13) {
                        try {
                            this.s.add(((mz)local5_2.get(local14_13)).u(local13_12));
                            while (local3_4 > 1L && local12_9 == null) {
                                if (local12_9 == null) continue block24;
                                if (0L > local3_4) continue;
                                break block24;
                            }
                            break block35;
                        }
                        catch (Pl v19) {
                            throw Trajectories.b("\u00aa", (Object)v19, (long)-8663304637412739493L, (long)local3_4);
                        }
                    }
                    try {
                        v20 = this;
                        if (0L >= local3_4) break block36;
                        v21 = v20.O;
                        if (local12_9 != null) break block37;
                        v21.clear();
                    }
                    catch (Pl v22) {
                        throw Trajectories.b("\u00aa", (Object)v22, (long)-8663304637412739493L, (long)local3_4);
                    }
                }
                try {
                    if (local5_2.F != null) {
                        v23 = new Object[2];
                        v23[1] = Float.valueOf(local2_5);
                        v23[0] = local5_2.F;
                        this.O.add(this.colorSetting(v23));
                    }
                }
                catch (Pl v24) {
                    throw Trajectories.b("\u00aa", (Object)v24, (long)-8663304637412739493L, (long)local3_4);
                }
                v21 = this.O;
            }
            v21.add(this.h(new Object[]{this.s.getLast()}));
            v20 = this;
        }
        v25 = new Object[2];
        v25[1] = this.O;
        v25[0] = this.s;
        v20.w(v25);
    }

    private List E(Object[] param1) {
        ArrayList<mz> arrayList;
        block10: {
            ArrayList<mz> arrayList2;
            CallSite callSite;
            List list;
            long l;
            block9: {
                List list2;
                block8: {
                    l = (Long)objectArray[1];
                    list = (List)objectArray[0];
                    l = a ^ l;
                    callSite = Trajectories.b("\u00aa", (long)6763613934696573365L, (long)l);
                    try {
                        try {
                            list2 = list;
                            if (callSite != null) break block8;
                            if (list2.size() >= 3) break block9;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)6763820350515457091L, (long)l);
                        }
                        list2 = list;
                    }
                    catch (Pl pl) {
                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)6763820350515457091L, (long)l);
                    }
                }
                return list2;
            }
            arrayList = new ArrayList<mz>(list.size() * 2);
            arrayList.add((mz)list.getFirst());
            block4: for (int i = 1; i < list.size(); ++i) {
                arrayList2 = list.get(i - 1);
                do {
                    mz mz2 = (mz)arrayList2;
                    CallSite callSite2 = callSite;
                    if (l > 0L) {
                        if (callSite2 != null) break block10;
                        callSite2 = list.get(i);
                    }
                    mz mz3 = ((mz)callSite2).b(mz2);
                    arrayList.add(mz2.u(mz3.W(0.25)));
                    arrayList.add(mz2.u(mz3.W(0.75)));
                    if (callSite == null) continue block4;
                    arrayList2 = arrayList;
                } while (l < 1L);
            }
            arrayList2.add((mz)list.getLast());
        }
        return arrayList;
    }

    private boolean M(Object[] param1) {
        boolean bl;
        block18: {
            block20: {
                block19: {
                    CallSite callSite;
                    SI sI;
                    long l;
                    block16: {
                        boolean bl2;
                        block17: {
                            boolean bl3;
                            block14: {
                                block15: {
                                    bl2 = (Boolean)objectArray[2];
                                    l = (Long)objectArray[1];
                                    sI = (SI)objectArray[0];
                                    l = a ^ l;
                                    callSite = Trajectories.b("\u00aa", (long)-3425527664798915554L, (long)l);
                                    try {
                                        try {
                                            try {
                                                bl3 = sI.m();
                                                if (callSite != null) break block14;
                                                if (!bl3) break block15;
                                            }
                                            catch (Pl pl) {
                                                throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                                            }
                                            bl = an.L.B().T(sI);
                                            if (0L >= l || callSite != null) break block16;
                                        }
                                        catch (Pl pl) {
                                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                                        }
                                        if (!bl) break block17;
                                    }
                                    catch (Pl pl) {
                                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                                    }
                                }
                                bl3 = false;
                            }
                            return bl3;
                        }
                        bl = bl2;
                    }
                    try {
                        try {
                            try {
                                if (callSite != null) break block18;
                                if (!bl) break block19;
                            }
                            catch (Pl pl) {
                                throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                            }
                            bl = sI instanceof CEs;
                            if (callSite != null) break block18;
                        }
                        catch (Pl pl) {
                            throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                        }
                        if (!bl) break block19;
                    }
                    catch (Pl pl) {
                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                    }
                    CEs cEs = (CEs)sI;
                    try {
                        bl = an.L.B().O(cEs);
                        if (callSite != null) break block18;
                        if (!bl) break block20;
                    }
                    catch (Pl pl) {
                        throw Trajectories.b("\u00aa", (Object)((Object)pl), (long)-3425320183825980952L, (long)l);
                    }
                }
                bl = true;
                break block18;
            }
            bl = false;
        }
        return bl;
    }

    private W5 r(Object[] var1) {
        SI var3 = (SI)var1[0];
        return var3.r().o(var3.h((Float)var1[1]).b(var3.f()));
    }

    private W5 h(Object[] var1) {
        return W5.u((mz)var1[0], 0.6, 0.6, 0.6);
    }

    private void w(Object[] var1) {
        BW.v((List)var1[0], this.colorSetting.C());
        BW.T((List)var1[1], this.colorSetting2.C(), this.colorSetting3.C(), (Boolean)this.modeSetting.f());
    }

    public AG e() {
        return this.colorSetting;
    }

    public AG r() {
        return this.colorSetting2;
    }

    public AG w() {
        return this.colorSetting3;
    }

    public AQ s() {
        return this.modeSetting;
    }

}

 




