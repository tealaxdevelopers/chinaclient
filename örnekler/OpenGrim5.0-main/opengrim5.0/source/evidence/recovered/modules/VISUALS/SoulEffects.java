 






 





package recovered.modules.visuals;

import a.AB;
import a.AG;
import a.AQ;
import a.AR;
import a.EventHandler;
import a.F5;
import a.J;
import a.N9;
import a.NP;
import a.O3;
import a.SI;
import a._P;
import a.an_2;
import a.bn_1;
import a.c0b_0;
import a.cc_1;
import a.cnw_0;
import a.di_0;
import a.do_0;
import a.dw_0;
import a.eu_2;
import a.ia_2;
import a.jm_0;
import a.jo_1;
import a.lj_0;
import a.od_1;
import a.od_2;
import a.odd;
import a.oo_2;
import a.pl_0;
import a.rv_0;
import a.ty_0;
import a.vx_2;
import a.xc_1;
import a.xj_1;
import a.xr_2;
import a.yo_0;
import a.yw_0;
import a.zo_1;
import a.zr_2;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.Key;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import org.jspecify.annotations.Nullable;

public class SoulEffects
extends xc_1
implements F5 {
    private final AB I;
    private final AG c;
    private final AR D;
    private final AQ V;
    private final bn_1 o;
    private final bn_1 q;
    private final bn_1 N;
    private final bn_1 F;
    private final List<ty_0> Z;
    private final Set<UUID> l;
    private final jo_1 g;
    private final cnw_0 a;
    private static final long b;
    private static final String d;
    private static final long[] f;
    private static final ConcurrentMap h;
    private static final Map j;
    private static final Object[] k;
    private static final String[] n;

    public SoulEffects() {
        long l = b ^ 0x2CB092A31015L;
        super(eu_2.B((int)SoulEffects.a("z", (int)26563, (long)(0x1F84AAFE200A4AA7L ^ l)), false, zo_1.Z));
        this.I = new AB(this).U(true).G(true).I(true);
        this.c = new AG(this, N9.N(new int[]{(int)SoulEffects.a("z", (int)17165, (long)(0x86A4064E16CEE78L ^ l)), (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l)), (int)SoulEffects.a("z", (int)21888, (long)(0x39396E99EF7878F1L ^ l)), (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l)), (int)SoulEffects.a("z", (int)4748, (long)(0x26CDB3C103B3BFECL ^ l))})).Y(_P.y().e().z());
        this.D = new AR((xr_2)this, () -> false);
        int[] nArray = new int[SoulEffects.a("z", (int)12913, (long)(0x20754F9397D9F1DL ^ l))];
        nArray[0] = (int)SoulEffects.a("z", (int)21749, (long)(0x7F65CAE9B52C798CL ^ l));
        nArray[1] = (int)SoulEffects.a("z", (int)20516, (long)(0x24B8ADC6CE057D4DL ^ l));
        nArray[2] = (int)SoulEffects.a("z", (int)7816, (long)(0x27CEFE4310D633F8L ^ l));
        nArray[3] = (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l));
        nArray[4] = (int)SoulEffects.a("z", (int)4748, (long)(0x26CDB3C103B3BFECL ^ l));
        nArray[5] = (int)SoulEffects.a("z", (int)4225, (long)(0x2BE1748EC7603DEBL ^ l));
        nArray[SoulEffects.a("z", (int)14776, (long)(0xB94A12C8F2894DDL ^ l))] = (int)SoulEffects.a("z", (int)11911, (long)(0x4D7334CF365103E1L ^ l));
        nArray[SoulEffects.a("z", (int)15317, (long)(0x63EE032DE87316BAL ^ l))] = (int)SoulEffects.a("z", (int)2522, (long)(0x79838F3D68F324B4L ^ l));
        nArray[SoulEffects.a("z", (int)14135, (long)(0x456BBD092BB69A4AL ^ l))] = (int)SoulEffects.a("z", (int)17128, (long)(0x44D7C265F7766F97L ^ l));
        nArray[SoulEffects.a("z", (int)2535, (long)(0x3241CDCBCD792484L ^ l))] = (int)SoulEffects.a("z", (int)21888, (long)(0x39396E99EF7878F1L ^ l));
        nArray[SoulEffects.a("z", (int)7111, (long)(0x40BF9C54F16836B0L ^ l))] = (int)SoulEffects.a("z", (int)21888, (long)(0x39396E99EF7878F1L ^ l));
        nArray[SoulEffects.a("z", (int)24339, (long)(0x3369F2779AF3F26DL ^ l))] = (int)SoulEffects.a("z", (int)12283, (long)(0x4DB6705FDB2E82B7L ^ l));
        this.V = new AQ(this, N9.N(nArray));
        int[] nArray2 = new int[SoulEffects.a("z", (int)10698, (long)(0x277CAD1492768487L ^ l))];
        nArray2[0] = (int)SoulEffects.a("z", (int)31887, (long)(0x597C9A1C9C84D1F7L ^ l));
        nArray2[1] = (int)SoulEffects.a("z", (int)17128, (long)(0x44D7C265F7766F97L ^ l));
        nArray2[2] = (int)SoulEffects.a("z", (int)4748, (long)(0x26CDB3C103B3BFECL ^ l));
        nArray2[3] = (int)SoulEffects.a("z", (int)9348, (long)(0x5FFD493DA19809E5L ^ l));
        nArray2[4] = (int)SoulEffects.a("z", (int)4014, (long)(0x1A4798A4A8CCA2D8L ^ l));
        nArray2[5] = (int)SoulEffects.a("z", (int)29477, (long)(0x918CCAA107D5E59L ^ l));
        nArray2[SoulEffects.a("z", (int)14776, (long)(0xB94A12C8F2894DDL ^ l))] = (int)SoulEffects.a("z", (int)21888, (long)(0x39396E99EF7878F1L ^ l));
        nArray2[SoulEffects.a("z", (int)15317, (long)(0x63EE032DE87316BAL ^ l))] = (int)SoulEffects.a("z", (int)4225, (long)(0x2BE1748EC7603DEBL ^ l));
        nArray2[SoulEffects.a("z", (int)14135, (long)(0x456BBD092BB69A4AL ^ l))] = (int)SoulEffects.a("z", (int)11911, (long)(0x4D7334CF365103E1L ^ l));
        nArray2[SoulEffects.a("z", (int)2535, (long)(0x3241CDCBCD792484L ^ l))] = (int)SoulEffects.a("z", (int)17165, (long)(0x86A4064E16CEE78L ^ l));
        nArray2[SoulEffects.a("z", (int)7111, (long)(0x40BF9C54F16836B0L ^ l))] = (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l));
        nArray2[SoulEffects.a("z", (int)24339, (long)(0x3369F2779AF3F26DL ^ l))] = (int)SoulEffects.a("z", (int)31388, (long)(0x2DD1A4DFDC53D7EEL ^ l));
        nArray2[SoulEffects.a("z", (int)12913, (long)(0x20754F9397D9F1DL ^ l))] = (int)SoulEffects.a("z", (int)7816, (long)(0x27CEFE4310D633F8L ^ l));
        nArray2[SoulEffects.a("z", (int)12056, (long)(0x60154F2224398263L ^ l))] = (int)SoulEffects.a("z", (int)9348, (long)(0x5FFD493DA19809E5L ^ l));
        this.o = new bn_1(this, N9.N(nArray2)).N(1.0).j(100.0).B(3000.0).F(1500.0);
        int[] nArray3 = new int[SoulEffects.a("z", (int)14135, (long)(0x456BBD092BB69A4AL ^ l))];
        nArray3[0] = (int)SoulEffects.a("z", (int)27155, (long)(0x5660EAB7FA67C774L ^ l));
        nArray3[1] = (int)SoulEffects.a("z", (int)31388, (long)(0x2DD1A4DFDC53D7EEL ^ l));
        nArray3[2] = (int)SoulEffects.a("z", (int)4748, (long)(0x26CDB3C103B3BFECL ^ l));
        nArray3[3] = (int)SoulEffects.a("z", (int)17128, (long)(0x44D7C265F7766F97L ^ l));
        nArray3[4] = (int)SoulEffects.a("z", (int)9348, (long)(0x5FFD493DA19809E5L ^ l));
        nArray3[5] = (int)SoulEffects.a("z", (int)4014, (long)(0x1A4798A4A8CCA2D8L ^ l));
        nArray3[SoulEffects.a("z", (int)14776, (long)(0xB94A12C8F2894DDL ^ l))] = (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l));
        nArray3[SoulEffects.a("z", (int)15317, (long)(0x63EE032DE87316BAL ^ l))] = (int)SoulEffects.a("z", (int)7816, (long)(0x27CEFE4310D633F8L ^ l));
        this.q = new bn_1(this, N9.N(nArray3)).N(0.1).j(0.5).B(5.0).F(2.5).P(d);
        int[] nArray4 = new int[SoulEffects.a("z", (int)7111, (long)(0x40BF9C54F16836B0L ^ l))];
        nArray4[0] = (int)SoulEffects.a("z", (int)27155, (long)(0x5660EAB7FA67C774L ^ l));
        nArray4[1] = (int)SoulEffects.a("z", (int)4014, (long)(0x1A4798A4A8CCA2D8L ^ l));
        nArray4[2] = (int)SoulEffects.a("z", (int)12283, (long)(0x4DB6705FDB2E82B7L ^ l));
        nArray4[3] = (int)SoulEffects.a("z", (int)20405, (long)(0x76CDF4D94A90E2C1L ^ l));
        nArray4[4] = (int)SoulEffects.a("z", (int)4225, (long)(0x2BE1748EC7603DEBL ^ l));
        nArray4[5] = (int)SoulEffects.a("z", (int)4748, (long)(0x26CDB3C103B3BFECL ^ l));
        nArray4[SoulEffects.a("z", (int)14776, (long)(0xB94A12C8F2894DDL ^ l))] = (int)SoulEffects.a("z", (int)12283, (long)(0x4DB6705FDB2E82B7L ^ l));
        nArray4[SoulEffects.a("z", (int)15317, (long)(0x63EE032DE87316BAL ^ l))] = (int)SoulEffects.a("z", (int)4014, (long)(0x1A4798A4A8CCA2D8L ^ l));
        nArray4[SoulEffects.a("z", (int)14135, (long)(0x456BBD092BB69A4AL ^ l))] = (int)SoulEffects.a("z", (int)20844, (long)(0x4C069F7B5E327C1FL ^ l));
        nArray4[SoulEffects.a("z", (int)2535, (long)(0x3241CDCBCD792484L ^ l))] = (int)SoulEffects.a("z", (int)7816, (long)(0x27CEFE4310D633F8L ^ l));
        this.N = new bn_1(this, N9.N(nArray4)).N(0.01).j(0.0).B(1.0).F(1.0);
        this.F = new bn_1(this, N9.N(new int[]{(int)SoulEffects.a("z", (int)19553, (long)(0x65CF7F4E99E5612EL ^ l)), (int)SoulEffects.a("z", (int)4014, (long)(0x1A4798A4A8CCA2D8L ^ l)), (int)SoulEffects.a("z", (int)5835, (long)(0x38783B37AB9ABBA3L ^ l)), (int)SoulEffects.a("z", (int)4225, (long)(0x2BE1748EC7603DEBL ^ l))})).N(0.01).j(0.02).B(0.5).F(0.08);
        this.Z = new CopyOnWriteArrayList<ty_0>();
        this.l = ConcurrentHashMap.newKeySet();
        this.g = new jo_1();
        this.a = new cnw_0(od_2.L);
        this.I.b().O();
        this.I.f().O();
        this.I.T().A(true);
        ((AG)this.D.C().w(c0b_0.S(_P.y().e()))).J(false);
    }

    @EventHandler
    public void S(yw_0 yw_02) {
        block7: {
            long l;
            long l2 = l = b ^ 0xDA956373DAL;
            long l3 = l2 ^ 0x44FDAB78930BL;
            long l4 = l2 ^ 0x1229AE2522F6L;
            CallSite callSite = SoulEffects.b("i", (long)8445606762787697957L, (long)l);
            try {
                if (this.Z.isEmpty()) {
                    return;
                }
            }
            catch (pl_0 pl_02) {
                throw SoulEffects.b("i", (Object)pl_02, (long)8445416479720261513L, (long)l);
            }
            long l5 = System.currentTimeMillis();
            for (ty_0 ty_02 : this.Z) {
                try {
                    if (callSite == null) {
                        Object[] objectArray = new Object[2];
                        objectArray[1] = l3;
                        objectArray[0] = l5;
                        ty_02.F(objectArray);
                        if (callSite == null) continue;
                        break;
                    }
                    break block7;
                }
                catch (pl_0 pl_03) {
                    throw SoulEffects.b("i", (Object)pl_03, (long)8445416479720261513L, (long)l);
                }
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l4;
            this.h(objectArray);
        }
    }

    @Override
    public @Nullable od_1 f(cc_1 cc_12) {
        od_1 od_12;
        try {
            od_12 = cc_12 == cc_1.A ? od_1.Q : null;
        }
        catch (pl_0 pl_02) {
            throw SoulEffects.a(pl_02);
        }
        return od_12;
    }

     





    @Override
    public void x(cc_1 local1_1, J local2_2, dw_0 local3_3) {
        block28: {
            block29: {
                block27: {
                    block25: {
                        block26: {
                            block24: {
                                local4_4 = SoulEffects.b ^ 83532537708299L;
                                local6_5 = SoulEffects.b("i", (long)-5051462387802621452L, (long)local4_4);
                                v0 = local10_6 = this.k();
                                try {
                                    if (local6_5 != null) break block24;
                                    if (v0 != 0) {
                                    }
                                    
                                }
                                catch (pl_0 v1) {
                                    throw SoulEffects.b("i", (Object)v1, (long)-5051509736513795240L, (long)local4_4);
                                }
                                local11_7 = local10_6 ^ SoulEffects.a("z", (int)13536, (long)(1886849575960458884L ^ local4_4));
                                try {
                                    if (local6_5 == null) break block25;

                                    

                                    v0 = local10_6 ^ SoulEffects.a("z", (int)23971, (long)(3029022502345531344L ^ local4_4));
                                }
                                catch (pl_0 v2) {
                                    throw SoulEffects.b("i", (Object)v2, (long)-5051509736513795240L, (long)local4_4);
                                }
                            }
                            local11_7 = v0;
                            try {
                                if (local6_5 == null) break block25;

                                

                                while (true) {
                                    v3 = this.Z.isEmpty();
                                    v4    = v3;
                                    v5 = v3;
                                    if (local6_5 != null) break block26;
                                    break;
                                }
                            }
                            catch (pl_0 v6) {
                                throw SoulEffects.b("i", (Object)v6, (long)-5051509736513795240L, (long)local4_4);
                            }
                            local10_6 = v4   ;
                            if (v5 == 0)  
                            local11_7 = local10_6 ^ SoulEffects.a("z", (int)21722, (long)(4951029580901177007L ^ local4_4));
                            try {
                                if (local6_5 == null) break block25;

                                

                                v5 = local10_6;
                                v4    = (int)SoulEffects.a("z", (int)14097, (long)(7077204630259283309L ^ local4_4));
                            }
                            catch (pl_0 v7) {
                                throw SoulEffects.b("i", (Object)v7, (long)-5051509736513795240L, (long)local4_4);
                            }
                        }
                        local11_7 = v5 ^ v4   ;
                        if (local6_5 != null) {
                            return;
                        }
                    }
                    switch (local11_7 ^ local10_6 ^ SoulEffects.a("z", (int)13536, (long)(1886849575960458884L ^ local4_4))) {
                        case 0: {
                            
                        }
                        case 2:
                        case 3: {
                            return;
                        }
                        case 1: {
                            local7_8 = new ArrayList<List<rv_0>>(this.Z.size());
                            local8_9 = this.Z.iterator();
                            break;
                        }
                        default: {
                            throw null;
                        }
                    }
                    while (local8_9.hasNext()) {
                        local9_10 = local8_9.next();
                        try {
                            local7_8.add(local9_10.e);
                            if (local6_5 == null) {
                                if (local6_5 == null) continue;
                                break;
                            }
                            break block27;
                        }
                        catch (pl_0 v8) {
                            throw SoulEffects.b("i", (Object)v8, (long)-5051509736513795240L, (long)local4_4);
                        }
                    }
                    this.a.D(this.c.C());
                }
                local8_9 =   (Runnable) () -> this.lambda$submit$0(local2_2, local7_8);
                try {
                    try {
                        v9 = this;
                        if (local6_5 != null) break block28;
                        if (v9.D.H()) break block29;
                    }
                    catch (pl_0 v10) {
                        throw SoulEffects.b("i", (Object)v10, (long)-5051509736513795240L, (long)local4_4);
                    }
                    local8_9.run();
                    return;
                }
                catch (pl_0 v11) {
                    throw SoulEffects.b("i", (Object)v11, (long)-5051509736513795240L, (long)local4_4);
                }
            }
            v9 = this;
        }
        local9_11 = v9.D.G();
        this.g.r(local9_11.j().O()).I(this.D.j(this.c.C())).i(xj_1.P).x(local9_11.R().O()).w(local9_11.F().c());
        ia_2.N().z().Y(this.g, (Runnable)local8_9);
    }

    @Override
    public void W() {
        super.W();
        this.Z.clear();
        this.l.clear();
    }

    @EventHandler
    public void P(yo_0 yo_02) {
        block19: {
            di_0 di_02;
            long l;
            long l2;
            long l3;
            block20: {
                di_0 di_03;
                di_0 di_04;
                block15: {
                    CallSite callSite;
                    block16: {
                        block17: {
                            vx_2 vx_22;
                            long l4;
                            block18: {
                                long l5 = l3 = b ^ 0x1A56D25113E2L;
                                l2 = l5 ^ 0x59DE484FAB9FL;
                                l4 = l5 ^ 0x75CF43F8B6F2L;
                                l = l5 ^ 0x10A1FD950975L;
                                callSite = SoulEffects.b("i", (long)1516807175218566429L, (long)l3);
                                try {
                                    if (!this.k()) {
                                        return;
                                    }
                                }
                                catch (pl_0 pl_02) {
                                    throw SoulEffects.b("i", (Object)pl_02, (long)1516656472250296241L, (long)l3);
                                }
                                di_04 = yo_02.i();
                                try {
                                    di_03 = di_04;
                                    if (callSite != null) break block15;
                                    if (!(di_03 instanceof vx_2)) break block16;
                                }
                                catch (pl_0 pl_03) {
                                    throw SoulEffects.b("i", (Object)pl_03, (long)1516656472250296241L, (long)l3);
                                }
                                vx_22 = (vx_2)di_04;
                                try {
                                    try {
                                        if (callSite != null) break block17;
                                        if (vx_22.u() == do_0.q) break block18;
                                    }
                                    catch (pl_0 pl_04) {
                                        throw SoulEffects.b("i", (Object)pl_04, (long)1516656472250296241L, (long)l3);
                                    }
                                    return;
                                }
                                catch (pl_0 pl_05) {
                                    throw SoulEffects.b("i", (Object)pl_05, (long)1516656472250296241L, (long)l3);
                                }
                            }
                            Object[] objectArray = new Object[2];
                            objectArray[1] = vx_22;
                            objectArray[0] = l4;
                            this.K(objectArray);
                        }
                        return;
                    }
                    di_02 = yo_02.i();
                    if (callSite != null) break block20;
                    di_03 = di_04 = di_02;
                }
                try {
                    if (!(di_03 instanceof NP)) break block19;
                    di_02 = di_04;
                }
                catch (pl_0 pl_06) {
                    throw SoulEffects.b("i", (Object)pl_06, (long)1516656472250296241L, (long)l3);
                }
            }
            NP nP = (NP)di_02;
            try {
                Object[] objectArray = new Object[2];
                objectArray[1] = l2;
                objectArray[0] = nP;
                if (SoulEffects.I(objectArray)) {
                    Object[] objectArray2 = new Object[2];
                    objectArray2[1] = nP;
                    objectArray2[0] = l;
                    this.s(objectArray2);
                }
            }
            catch (pl_0 pl_07) {
                throw SoulEffects.b("i", (Object)pl_07, (long)1516656472250296241L, (long)l3);
            }
        }
    }

    private void K(Object[] objectArray) {
        block15: {
            SI sI;
            SI sI2;
            long l;
            long l2;
            block14: {
                vx_2 vx_22;
                CallSite callSite;
                block12: {
                    vx_2 vx_23;
                    block13: {
                        l2 = (Long)objectArray[0];
                        vx_23 = (vx_2)objectArray[1];
                        l = (l2 = b ^ l2) ^ 0x7CF305BDD562L;
                        callSite = SoulEffects.b("i", (long)-6552216518759865088L, (long)l2);
                        try {
                            try {
                                vx_22 = vx_23;
                                if (callSite != null) break block12;
                                if (vx_22.u() == do_0.q) break block13;
                            }
                            catch (pl_0 pl_02) {
                                throw SoulEffects.b("i", (Object)pl_02, (long)-6552404465407551572L, (long)l2);
                            }
                            return;
                        }
                        catch (pl_0 pl_03) {
                            throw SoulEffects.b("i", (Object)pl_03, (long)-6552404465407551572L, (long)l2);
                        }
                    }
                    vx_22 = vx_23;
                }
                sI2 = vx_22.a(an_2.L.j());
                try {
                    try {
                        sI = sI2;
                        if (callSite != null) break block14;
                        if (!(sI instanceof zr_2)) break block15;
                    }
                    catch (pl_0 pl_04) {
                        throw SoulEffects.b("i", (Object)pl_04, (long)-6552404465407551572L, (long)l2);
                    }
                    sI = sI2;
                }
                catch (pl_0 pl_05) {
                    throw SoulEffects.b("i", (Object)pl_05, (long)-6552404465407551572L, (long)l2);
                }
            }
            zr_2 zr_22 = (zr_2)sI;
            if (l2 > 1L) {
                try {
                    if (!sI2.z()) {
                        Object[] objectArray2 = new Object[2];
                        objectArray2[1] = l;
                        objectArray2[0] = zr_22;
                        this.y(objectArray2);
                    }
                }
                catch (pl_0 pl_06) {
                    throw SoulEffects.b("i", (Object)pl_06, (long)-6552404465407551572L, (long)l2);
                }
            }
        }
    }

    private void s(Object[] objectArray) {
        block9: {
            SI sI;
            SI sI2;
            long l;
            long l2;
            block8: {
                l2 = (Long)objectArray[0];
                l = (l2 = b ^ l2) ^ 0x199DBBD06AE5L;
                sI2 = an_2.L.j().C(((NP)objectArray[1]).b());
                CallSite callSite = SoulEffects.b("i", (long)1915926104820062855L, (long)l2);
                try {
                    try {
                        sI = sI2;
                        if (callSite != null) break block8;
                        if (!(sI instanceof zr_2)) break block9;
                    }
                    catch (pl_0 pl_02) {
                        throw SoulEffects.b("i", (Object)pl_02, (long)1915801929718343723L, (long)l2);
                    }
                    sI = sI2;
                }
                catch (pl_0 pl_03) {
                    throw SoulEffects.b("i", (Object)pl_03, (long)1915801929718343723L, (long)l2);
                }
            }
            zr_2 zr_22 = (zr_2)sI;
            if (0L < l2) {
                try {
                    if (!sI2.z()) {
                        Object[] objectArray2 = new Object[2];
                        objectArray2[1] = l;
                        objectArray2[0] = zr_22;
                        this.y(objectArray2);
                    }
                }
                catch (pl_0 pl_04) {
                    throw SoulEffects.b("i", (Object)pl_04, (long)1915801929718343723L, (long)l2);
                }
            }
        }
    }

    private static boolean I(Object[] objectArray) {
        float f;
        block2: {
            block3: {
                long l = (Long)objectArray[1];
                l = b ^ l;
                CallSite callSite = SoulEffects.b("i", (long)-5152973550115080083L, (long)l);
                try {
                    float f2 = ((NP)objectArray[0]).Y(1.0f) - 0.0f;
                    f = f2 == 0.0f ? 0 : (f2 < 0.0f ? -1 : 1);
                    if (callSite != null) break block2;
                    if (f > 0) break block3;
                }
                catch (pl_0 pl_02) {
                    throw SoulEffects.b("i", (Object)pl_02, (long)-5153240799009043775L, (long)l);
                }
                f = 1.0f;
                break block2;
            }
            f = 0.0f;
        }
        return (boolean)f;
    }

     



    @EventHandler
    public void H(jm_0 jm_02) {
        zr_2 zr_22;
        long l;
        block15: {
            SI sI;
            CallSite callSite;
            long l2;
            block14: {
                l2 = b ^ 0x8AC48F073DDL;
                l = l2 ^ 0x7FD5EB690540L;
                callSite = SoulEffects.b("i", (long)8445334435494884642L, (long)l2);
                try {
                    if (!this.k()) {
                        return;
                    }
                }
                catch (pl_0 pl_02) {
                    throw SoulEffects.b("i", (Object)pl_02, (long)8445144287551145870L, (long)l2);
                }
                SI sI2 = jm_02.X();
                try {
                    try {
                        sI = sI2;
                        if (callSite != null) break block14;
                        if (!(sI instanceof zr_2)) return;
                    }
                    catch (pl_0 pl_03) {
                        throw SoulEffects.b("i", (Object)pl_03, (long)8445144287551145870L, (long)l2);
                    }
                    sI = sI2;
                }
                catch (pl_0 pl_04) {
                    throw SoulEffects.b("i", (Object)pl_04, (long)8445144287551145870L, (long)l2);
                }
            }
            zr_22 = (zr_2)sI;
            try {
                if (callSite != null) {
                    return;
                }
            }
            catch (pl_0 pl_05) {
                throw SoulEffects.b("i", (Object)pl_05, (long)8445144287551145870L, (long)l2);
            }
            try {
                try {
                    if (jm_02.P() == lj_0.v || zr_22.E()) break block15;
                    return;
                }
                catch (pl_0 pl_06) {
                    throw SoulEffects.b("i", (Object)pl_06, (long)8445144287551145870L, (long)l2);
                }
            }
            catch (pl_0 pl_07) {
                throw SoulEffects.b("i", (Object)pl_07, (long)8445144287551145870L, (long)l2);
            }
        }
        Object[] objectArray = new Object[2];
        objectArray[1] = l;
        objectArray[0] = zr_22;
        this.y(objectArray);
    }

    private void y(Object[] objectArray) {
        SoulEffects uF;
        UUID uUID;
        long l;
        zr_2 zr_22;
        block4: {
            block5: {
                zr_22 = (zr_2)objectArray[0];
                long l2 = (Long)objectArray[1];
                l = (l2 = b ^ l2) ^ 0x7F2FE08BE0C6L;
                uUID = zr_22.i();
                CallSite callSite = SoulEffects.b("i", (long)8546918581692003981L, (long)l2);
                try {
                    try {
                        uF = this;
                        if (callSite != null) break block4;
                        if (uF.l.add(uUID)) break block5;
                    }
                    catch (pl_0 pl_02) {
                        throw SoulEffects.b("i", (Object)pl_02, (long)8546765819412202529L, (long)l2);
                    }
                    return;
                }
                catch (pl_0 pl_03) {
                    throw SoulEffects.b("i", (Object)pl_03, (long)8546765819412202529L, (long)l2);
                }
            }
            uF = this;
        }
        long l3 = Math.round(uF.q.O() * 1000.0f);
        ia_2.N().M().execute(() -> {
            SoulEffects uF;
            long l3;
            block4: {
                block5: {
                    l3 = (l = b ^ l) ^ 0x4589661D05B9L;
                    CallSite callSite = SoulEffects.b("i", (long)-8019263771444178780L, (long)l);
                    try {
                        try {
                            uF = this;
                            if (callSite != null) break block4;
                            if (uF.I.f(new O3(zr_22, _P.l().N()))) break block5;
                        }
                        catch (pl_0 pl_02) {
                            throw SoulEffects.b("i", (Object)pl_02, (long)-8019454056805883384L, (long)l);
                        }
                        this.l.remove(uUID);
                        return;
                    }
                    catch (pl_0 pl_03) {
                        throw SoulEffects.b("i", (Object)pl_03, (long)-8019454056805883384L, (long)l);
                    }
                }
                uF = this;
            }
            uF.Z.add(new ty_0(zr_22, this.o.c(), this.F.O(), l3, c0b_0.x(this.c.C()), this.N.O(), l3));
        });
    }

    private void h(Object[] objectArray) {
        long l = (Long)objectArray[0];
        long l2 = (l = b ^ l) ^ 0x28C489091A7DL;
        this.Z.removeIf(ty_02 -> {
            boolean bl;
            block4: {
                block5: {
                    l2 = b ^ l2;
                    CallSite callSite = SoulEffects.b("i", (long)5602452061547711918L, (long)l2);
                    try {
                        try {
                            bl = ty_02.O;
                            if (callSite != null) break block4;
                            if (bl) break block5;
                        }
                        catch (pl_0 pl_02) {
                            throw SoulEffects.b("i", (Object)pl_02, (long)5602230991983279874L, (long)l2);
                        }
                        this.l.remove(ty_02.D);
                        return true;
                    }
                    catch (pl_0 pl_03) {
                        throw SoulEffects.b("i", (Object)pl_03, (long)5602230991983279874L, (long)l2);
                    }
                }
                bl = false;
            }
            return bl;
        });
    }

    private   void lambda$submit$0(J j, List list) {
        oo_2.h(j.q(), (Boolean)this.V.f(), this.a, list);
    }

     


    static {
        block11: {
            block10: {
                block12: {
                    SoulEffects.b = odd.YB(MethodHandles.lookup().lookupClass());
                    SoulEffects.k = new Object[7];
                    SoulEffects.n = new String[7];
                    SoulEffects.a();
                    var11 = SoulEffects.b ^ 19804911490015L;
                    local13_1 = Cipher.getInstance("DES/CBC/PKCS5Padding");
                    v0 = SecretKeyFactory.getInstance("DES");
                    v1 = new byte[8];
                    v2 = v1;
                    v1[0] = (byte)(var11 >>> 56);
                    for (local14_2 = 1; local14_2 < 8; ++local14_2) {
                        v2 = v2;
                        v2[local14_2] = (byte)(var11 << local14_2 * 8 >>> 56);
                    }
                    break block12;

                    

                    while (true) {
                        continue;
                        break;
                    }
                }
                local13_1.init(2, (Key)v0.generateSecret(new DESKeySpec(v2)), new IvParameterSpec(new byte[8]));
                local15_3 = local13_1.doFinal(" \u00bd\t\u0019\u008d\u00e6q ".getBytes("ISO-8859-1"));
                
                SoulEffects.d = SoulEffects.a(local15_3).intern();
                SoulEffects.j = new HashMap<K, V>(13);
                local0_4 = Cipher.getInstance("DES/CBC/NoPadding");
                v3 = SecretKeyFactory.getInstance("DES");
                v4 = new byte[8];
                v5 = v4;
                v4[0] = (byte)(var11 >>> 56);
                for (local1_5 = 1; local1_5 < 8; ++local1_5) {
                    v5 = v5;
                    v5[local1_5] = (byte)(var11 << local1_5 * 8 >>> 56);
                }
                local0_4.init(2, (Key)v3.generateSecret(new DESKeySpec(v5)), new IvParameterSpec(new byte[8]));
                local6_6 = new long[35];
                local3_7 = 0;
                local4_8 = "\u00ebI7/\u000b\u00e4\u00c9\u00a2\u00ae\u0087\u00e8\u009f\u00c9\u0014DJ\u00be}p\u00b7)\u00ac\u0005\u0097<\u000f\u00f9\u00eau\u00d6\u00e8U\u00ecJ\u001f\u00ad\u00e21\u00fbuv\u00bf\u00ae\u0092|\u00e2v\u00b6\u007f\u00f2\u000e?'\u00c9a\u00c0%\u00de,)\u0000\u00f2\u0000\u00c9\u0011\u00bd\u00df\u00f5\u00d1\u0098\u001cr\u0090\u0004\u00f0\u00170<\u009c\\\u00e6Wt.8\u000e>t\u00fc\u00ee\u008f!\u0091\u00a9\u00ab\u001bk]\u00e9{\u001a\u00d1\u00cd\u00f0o\t\u00b7\n\u0006y\u00be\u00faR\u00c4\u0018\u0010W\u0091\u00c3\u0017\u0015\u0016\u000f\u00fe\u00ad1\u00fd\u001atk\\\u00c0\u00f3&\u00f1\u00a2z\u0095\u00dd\u00f5\u00a9\u009d\u00fb9\u000f2$\u00cb<C\u00eb\u00e52\u00f3_\u001aF\u00ce\u007f\u008aQ\u00df\u00ef\u00ebxH\u00b9\u0019a\u00a4U\t\u008c\u00c5\u00dakbiAl\u00f0b\u00a0\u00ee\u00fd\u00af\u00b8\r>\u00fc03E\u007ft\u00aa\u00f6\u0000\u009bK\u0004c\u0000\u0086u\u0003\u0088&2\u008d\u00f1\u008b\u0001\u009fg\r\u00cd\u0018\u0018\u001a\u00fc\u00f1\u008c\u0099.\u008bmLO<\u0084.\tH\u00e8,\u0006\u00fc^\u00acj\u00a2>\u0016\u0081\u0016\u008a_&{\u008b\f.hh\u00bf\u00c5W\u00a2\r]\u008c \u009e";
                local5_9 = "\u00ebI7/\u000b\u00e4\u00c9\u00a2\u00ae\u0087\u00e8\u009f\u00c9\u0014DJ\u00be}p\u00b7)\u00ac\u0005\u0097<\u000f\u00f9\u00eau\u00d6\u00e8U\u00ecJ\u001f\u00ad\u00e21\u00fbuv\u00bf\u00ae\u0092|\u00e2v\u00b6\u007f\u00f2\u000e?'\u00c9a\u00c0%\u00de,)\u0000\u00f2\u0000\u00c9\u0011\u00bd\u00df\u00f5\u00d1\u0098\u001cr\u0090\u0004\u00f0\u00170<\u009c\\\u00e6Wt.8\u000e>t\u00fc\u00ee\u008f!\u0091\u00a9\u00ab\u001bk]\u00e9{\u001a\u00d1\u00cd\u00f0o\t\u00b7\n\u0006y\u00be\u00faR\u00c4\u0018\u0010W\u0091\u00c3\u0017\u0015\u0016\u000f\u00fe\u00ad1\u00fd\u001atk\\\u00c0\u00f3&\u00f1\u00a2z\u0095\u00dd\u00f5\u00a9\u009d\u00fb9\u000f2$\u00cb<C\u00eb\u00e52\u00f3_\u001aF\u00ce\u007f\u008aQ\u00df\u00ef\u00ebxH\u00b9\u0019a\u00a4U\t\u008c\u00c5\u00dakbiAl\u00f0b\u00a0\u00ee\u00fd\u00af\u00b8\r>\u00fc03E\u007ft\u00aa\u00f6\u0000\u009bK\u0004c\u0000\u0086u\u0003\u0088&2\u008d\u00f1\u008b\u0001\u009fg\r\u00cd\u0018\u0018\u001a\u00fc\u00f1\u008c\u0099.\u008bmLO<\u0084.\tH\u00e8,\u0006\u00fc^\u00acj\u00a2>\u0016\u0081\u0016\u008a_&{\u008b\f.hh\u00bf\u00c5W\u00a2\r]\u008c \u009e".length();
                local2_10 = 0;
                while (true) {
                    local7_11 = local4_8.substring(local2_10, local2_10 += 8).getBytes("ISO-8859-1");
                    v6 = local6_6;
                    v7 = local3_7++;
                    v8 = ((long)local7_11[0] & 255L) << 56 | ((long)local7_11[1] & 255L) << 48 | ((long)local7_11[2] & 255L) << 40 | ((long)local7_11[3] & 255L) << 32 | ((long)local7_11[4] & 255L) << 24 | ((long)local7_11[5] & 255L) << 16 | ((long)local7_11[6] & 255L) << 8 | (long)local7_11[7] & 255L;
                    v9 = -1;
                    break block10;
                    break;
                }

                

                while (true) {
                    v6[v7] = v10;
                    if (local2_10 < local5_9)  
                    local4_8 = ",\u00be\u00b3P\u00b9\u00cf_z\u00af9\u00eeX$\u0082\u00fe\n";
                    local5_9 = ",\u00be\u00b3P\u00b9\u00cf_z\u00af9\u00eeX$\u0082\u00fe\n".length();
                    local2_10 = 0;
                    while (true) {
                        local7_11 = local4_8.substring(local2_10, local2_10 += 8).getBytes("ISO-8859-1");
                        v6 = local6_6;
                        v7 = local3_7++;
                        v8 = ((long)local7_11[0] & 255L) << 56 | ((long)local7_11[1] & 255L) << 48 | ((long)local7_11[2] & 255L) << 40 | ((long)local7_11[3] & 255L) << 32 | ((long)local7_11[4] & 255L) << 24 | ((long)local7_11[5] & 255L) << 16 | ((long)local7_11[6] & 255L) << 8 | (long)local7_11[7] & 255L;
                        v9 = 0;
                        break block10;
                        break;
                    }
                    break;
                }

                

                while (true) {
                    v6[v7] = v10;
                    if (local2_10 < local5_9)  
                    break block11;
                    break;
                }
            }
            local8_12 = v8;
            local10_13 = local0_4.doFinal(new byte[]{(byte)(local8_12 >>> 56), (byte)(local8_12 >>> 48), (byte)(local8_12 >>> 40), (byte)(local8_12 >>> 32), (byte)(local8_12 >>> 24), (byte)(local8_12 >>> 16), (byte)(local8_12 >>> 8), (byte)local8_12});
            v10 = ((long)local10_13[0] & 255L) << 56 | ((long)local10_13[1] & 255L) << 48 | ((long)local10_13[2] & 255L) << 40 | ((long)local10_13[3] & 255L) << 32 | ((long)local10_13[4] & 255L) << 24 | ((long)local10_13[5] & 255L) << 16 | ((long)local10_13[6] & 255L) << 8 | (long)local10_13[7] & 255L;
            switch (v9) {
                default: {
                    
                }
                

                

                
            }
        }
        SoulEffects.f = local6_6;
        SoulEffects.h = new ConcurrentHashMap<K, V>();
    }

    private static pl_0 a(pl_0 pl_02) {
        return pl_02;
    }

    private static String a(byte[] byArray) {
        int n = 0;
        int n2 = byArray.length;
        char[] cArray = new char[n2];
        for (int i = 0; i < n2; ++i) {
            char c;
            int n3 = 0xFF & byArray[i];
            if (n3 < 192) {
                cArray[n++] = (char)n3;
                continue;
            }
            if (n3 < 224) {
                c = (char)((char)(n3 & 0x1F) << 6);
                n3 = byArray[++i];
                c = (char)(c | (char)(n3 & 0x3F));
                cArray[n++] = c;
                continue;
            }
            if (i >= n2 - 2) continue;
            c = (char)((char)(n3 & 0xF) << 12);
            n3 = byArray[++i];
            c = (char)(c | (char)(n3 & 0x3F) << 6);
            n3 = byArray[++i];
            c = (char)(c | (char)(n3 & 0x3F));
            cArray[n++] = c;
        }
        return new String(cArray, 0, n);
    }

    private static int a(int n, long l) {
        byte[] byArray;
        int n2 = n ^ (int)(l & 0x7FFFL) ^ 0x3B97;
        UUID uUID = new UUID(n2, l);
        Object v = h.get(uUID);
        if (v != null) {
            return (Integer)v;
        }
        byte[] byArray2 = new byte[]{(byte)(l >>> 56), (byte)(l >>> 48), (byte)(l >>> 40), (byte)(l >>> 32), (byte)(l >>> 24), (byte)(l >>> 16), (byte)(l >>> 8), (byte)l};
        long l2 = f[n2];
        byte[] byArray3 = new byte[]{(byte)(l2 >>> 56), (byte)(l2 >>> 48), (byte)(l2 >>> 40), (byte)(l2 >>> 32), (byte)(l2 >>> 24), (byte)(l2 >>> 16), (byte)(l2 >>> 8), (byte)l2};
        Long l3 = Thread.currentThread().threadId();
        Object[] objectArray = (Object[])j.get(l3);
        try {
            if (objectArray == null) {
                objectArray = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                j.put(l3, objectArray);
            }
            DESKeySpec dESKeySpec = new DESKeySpec(byArray2);
            SecretKey secretKey = ((SecretKeyFactory)objectArray[1]).generateSecret(dESKeySpec);
            Cipher cipher = (Cipher)objectArray[0];
            cipher.init(2, (Key)secretKey, (IvParameterSpec)objectArray[2]);
            byArray = cipher.doFinal(byArray3);
        }
        catch (Exception exception) {
            throw new RuntimeException("a/SoulEffects", exception);
        }
        int n3 = (byArray[4] & 0xFF) << 24 | (byArray[5] & 0xFF) << 16 | (byArray[6] & 0xFF) << 8 | byArray[7] & 0xFF;
        Integer n4 = n3;
        Integer n5 = h.putIfAbsent(uUID, n4);
        if (n5 == null) {
            n5 = n4;
        }
        return n5;
    }

    private static int a(int n, long l, int n2, int n3, long l2) {
        if (n == n3 && l == l2) {
            return n2;
        }
        throw new IllegalArgumentException();
    }

    private static int a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, Object[] objectArray) {
        int n = (Integer)objectArray[0];
        long l = (Long)objectArray[1];
        int n2 = SoulEffects.a(n, l);
        mutableCallSite.setTarget(MethodHandles.insertArguments(cfr_ldc_0(), 0, n, l, n2));
        return n2;
    }

    private static CallSite a(MethodHandles.Lookup lookup, String string, MethodType methodType) {
        MutableCallSite mutableCallSite = new MutableCallSite(methodType);
        try {
            mutableCallSite.setTarget(MethodHandles.explicitCastArguments(MethodHandles.insertArguments(cfr_ldc_1().asCollector(Object[].class, methodType.parameterCount()), 0, lookup, mutableCallSite, string), methodType));
        }
        catch (Exception exception) {
            throw new RuntimeException("a/SoulEffects" + " : " + string + " : " + methodType.toString(), exception);
        }
        return mutableCallSite;
    }

    private static int a(long l, long l2) {
        int n;
        int n2;
        int n3 = (int)((l ^= l2 << 48 | l2) >>> 46);
        if (SoulEffects.n[n3] != null) {
            return n3;
        }
        Object object = k[n3];
        if (!(object instanceof String)) {
            return n3;
        }
        int n4 = 0;
        n4 = switch ((int)(l >>> 42 & 0x3FL)) {
            case 0 -> 51;
            case 1 -> 0;
            case 2 -> 39;
            case 3 -> 32;
            case 4 -> 19;
            case 5 -> 4;
            case 6 -> 18;
            case 7 -> 40;
            case 8 -> 42;
            case 9 -> 3;
            case 10 -> 53;
            case 11 -> 34;
            case 12 -> 12;
            case 13 -> 33;
            case 14 -> 35;
            case 15 -> 15;
            case 16 -> 58;
            case 17 -> 10;
            case 18 -> 43;
            case 19 -> 6;
            case 20 -> 17;
            case 21 -> 1;
            case 22 -> 31;
            case 23 -> 2;
            case 24 -> 59;
            case 25 -> 20;
            case 26 -> 13;
            case 27 -> 22;
            case 28 -> 21;
            case 29 -> 30;
            case 30 -> 50;
            case 31 -> 28;
            case 32 -> 47;
            case 33 -> 26;
            case 34 -> 14;
            case 35 -> 41;
            case 36 -> 56;
            case 37 -> 55;
            case 38 -> 27;
            case 39 -> 36;
            case 40 -> 37;
            case 41 -> 61;
            case 42 -> 48;
            case 43 -> 25;
            case 44 -> 52;
            case 45 -> 11;
            case 46 -> 7;
            case 47 -> 16;
            case 48 -> 44;
            case 49 -> 8;
            case 50 -> 5;
            case 51 -> 54;
            case 52 -> 46;
            case 53 -> 29;
            case 54 -> 24;
            case 55 -> 45;
            case 56 -> 57;
            case 57 -> 49;
            case 58 -> 60;
            case 59 -> 62;
            case 60 -> 63;
            case 61 -> 9;
            case 62 -> 23;
            default -> 38;
        };
        int[] nArray = new int[6];
        int n5 = 0;
        while (n5 < 6) {
            n2 = 7 * (5 - n5);
            n = (int)(l >>> n2 & 0x7FL);
            if ((n -= n4) < 0) {
                n += 128;
            }
            nArray[n5] = n;
            ++n5;
        }
        char[] cArray = ((String)object).toCharArray();
        n2 = 0;
        while (n2 < cArray.length) {
            n = nArray[n2 % nArray.length];
            if (n == 0) break;
            cArray[n2] = (char)(cArray[n2] ^ n);
            ++n2;
        }
        SoulEffects.n[n3] = new String(cArray);
        return n3;
    }

    private static void a() {
        Object[] objectArray = k;
        k[0] = "jlC\"";
        objectArray[1] = "x\\l\b";
        objectArray[2] = ":x)w";
        objectArray[3] = "b\u001aIIGr\u0017:BFV=j\"QA_t\u0002";
        objectArray[4] = "\ny\u001eC\u0005b\u0001v\u000f\fdl\n}\u000bV";
        objectArray[5] = "W\n\u000fBN1\u0018\r\u00158J\n_H\u0018I\u001b:\u0005\rL[#3\\\u001c\u0007\u0000\u0013i\u0019H\u00158";
        Object[] objectArray2 = objectArray;
        objectArray[6] = "\u000eR{~@hUB1!}n7\u0017z+\u0000d[B{5\u0011\r";
    }

    private static Class b(long l, long l2) {
        Object object;
        Class<?> clazz;
        block2: {
            clazz = null;
            int n = SoulEffects.a(l, l2);
            object = k[n];
            try {
                if (!(object instanceof String)) break block2;
                SoulEffects.k[n] = clazz = Class.forName(SoulEffects.n[n], false, SoulEffects.class.getClassLoader());
            }
            catch (Exception exception) {
                throw new RuntimeException(exception.toString());
            }
        }
        clazz = (Class<?>)object;
        return clazz;
    }

    private static Field a(Class clazz, String string, Class clazz2) {
        for (Field field : clazz.getDeclaredFields()) {
            if (!field.getName().equals(string) || field.getType() != clazz2) continue;
            return field;
        }
        return null;
    }

    private static Field b(Class clazz, String string, Class clazz2) {
        Field field = SoulEffects.a(clazz, string, clazz2);
        if (field != null) {
            return field;
        }
        Class<?>[] classArray = clazz.getInterfaces();
        if (classArray != null) {
            for (int i = 0; i < classArray.length; ++i) {
                field = SoulEffects.b(classArray[i], string, clazz2);
                if (field == null) continue;
                return field;
            }
        }
        return null;
    }

    private static Field c(long l, long l2) {
        int n = SoulEffects.a(l, l2);
        Object object = k[n];
        if (object instanceof String) {
            String string = SoulEffects.n[n];
            int n2 = string.indexOf(8);
            Class clazz = SoulEffects.b(Long.parseLong(string.substring(0, n2), 36), 0L);
            int n3 = string.indexOf(8, ++n2);
            String string2 = string.substring(n2, n3);
            Class clazz2 = SoulEffects.b(Long.parseLong(string.substring(++n3), 36), 0L);
            Class clazz3 = clazz;
            while (true) {
                Field field;
                if ((field = SoulEffects.a(clazz3, string2, clazz2)) != null) {
                    SoulEffects.k[n] = new AbstractMap.SimpleImmutableEntry<Field, Class>(field, clazz);
                    return field;
                }
                Class<?>[] classArray = clazz3.getInterfaces();
                if (classArray != null) {
                    for (int i = 0; i < classArray.length; ++i) {
                        field = SoulEffects.b(classArray[i], string2, clazz2);
                        if (field == null) continue;
                        SoulEffects.k[n] = new AbstractMap.SimpleImmutableEntry<Field, Class>(field, clazz);
                        return field;
                    }
                }
                if (clazz3.getName().equals("java.lang.Object")) break;
                if ((clazz3 = clazz3.getSuperclass()) != null) continue;
                clazz3 = SoulEffects.b(290528531999029L, 0L);
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchFieldException in ").append(clazz.getName()).append(' ').append(clazz2.getName()).append(' ').append(string2);
            throw new RuntimeException(stringBuffer.toString());
        }
        return (Field)((AbstractMap.SimpleImmutableEntry)object).getKey();
    }

    private static Method a(Class clazz, String string, Class clazz2, int n, Class[] classArray) {
        block0: for (Method method : clazz.getDeclaredMethods()) {
            Class<?>[] classArray2;
            if (!method.getName().equals(string) || method.getReturnType() != clazz2 || (classArray2 = method.getParameterTypes()).length != n) continue;
            for (int i = 0; i < n; ++i) {
                if (classArray2[i] != classArray[i]) continue block0;
            }
            return method;
        }
        return null;
    }

    private static Method b(Class clazz, String string, Class clazz2, int n, Class[] classArray) {
        Method method = SoulEffects.a(clazz, string, clazz2, n, classArray);
        if (method != null) {
            return method;
        }
        Class<?>[] classArray2 = clazz.getInterfaces();
        if (classArray2 != null) {
            for (int i = 0; i < classArray2.length; ++i) {
                method = SoulEffects.b(classArray2[i], string, clazz2, n, classArray);
                if (method == null) continue;
                return method;
            }
        }
        return null;
    }

    private static Method d(long l, long l2) {
        int n = SoulEffects.a(l, l2);
        Object object = k[n];
        if (object instanceof String) {
            Class<?>[] classArray;
            Class clazz;
            Class clazz2;
            Class[] classArray2;
            int n2;
            String string;
            Class clazz3;
            block10: {
                String string2 = SoulEffects.n[n];
                int n3 = string2.indexOf(8);
                clazz3 = SoulEffects.b(Long.parseLong(string2.substring(0, n3), 36), 0L);
                int n4 = string2.indexOf(8, ++n3);
                string = string2.substring(n3, n4);
                int n5 = -1;
                int n6 = n4;
                do {
                    ++n5;
                    ++n6;
                } while ((n6 = string2.indexOf(8, n6)) > -1);
                n2 = n5 - 1;
                classArray2 = new Class[n2];
                clazz2 = null;
                n6 = n4 + 1;
                for (int i = 0; i < n5; ++i) {
                    int n7 = string2.indexOf(8, n6);
                    clazz2 = SoulEffects.b(Long.parseLong(string2.substring(n6, n7), 36), 0L);
                    if (i < n2) {
                        classArray2[i] = clazz2;
                    }
                    n6 = n7 + 1;
                }
                clazz = clazz3;
                do {
                    if ((classArray = SoulEffects.a(clazz, string, clazz2, n2, classArray2)) != null) {
                        SoulEffects.k[n] = new AbstractMap.SimpleImmutableEntry<Method, Class>((Method)classArray, clazz3);
                        return classArray;
                    }
                    if (clazz.getName().equals("java.lang.Object")) break block10;
                } while ((clazz = clazz.getSuperclass()) != null);
                clazz = SoulEffects.b(290528531999029L, 0L);
            }
            clazz = clazz3;
            while (true) {
                if ((classArray = clazz.getInterfaces()) != null) {
                    for (int i = 0; i < classArray.length; ++i) {
                        Method method = SoulEffects.b(classArray[i], string, clazz2, n2, classArray2);
                        if (method == null) continue;
                        SoulEffects.k[n] = new AbstractMap.SimpleImmutableEntry<Method, Class>(method, clazz3);
                        return method;
                    }
                }
                if (clazz.getName().equals("java.lang.Object")) break;
                if ((clazz = clazz.getSuperclass()) != null) continue;
                clazz = SoulEffects.b(290528531999029L, 0L);
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchMethodException in ").append(clazz3.getName()).append(' ').append(clazz2.getName()).append(' ').append(string).append('(');
            int n8 = 0;
            while (n8 < n2) {
                stringBuffer.append(classArray2[n8].getName());
                if (++n8 >= n2) continue;
                stringBuffer.append(", ");
            }
            stringBuffer.append(')');
            throw new RuntimeException(stringBuffer.toString());
        }
        return (Method)((AbstractMap.SimpleImmutableEntry)object).getKey();
    }

    private static MethodHandle a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, MethodType methodType, long l, long l2) {
        char c = string.charAt(0);
        MethodHandle methodHandle = null;
        Field field = null;
        Method method = null;
        try {
            if (c == '\u00d4' || c == '\u00d5' || c == 'H' || c == 'W') {
                field = SoulEffects.c(l, l2);
                Class clazz = (Class)((AbstractMap.SimpleImmutableEntry)k[SoulEffects.a(l, l2)]).getValue();
                String string2 = field.getName();
                Class<?> clazz2 = field.getType();
                methodHandle = c == '\u00d4' ? lookup.findGetter(clazz, string2, clazz2) : (c == '\u00d5' ? lookup.findSetter(clazz, string2, clazz2) : (c == 'H' ? lookup.findStaticGetter(clazz, string2, clazz2) : lookup.findStaticSetter(clazz, string2, clazz2)));
            } else {
                method = SoulEffects.d(l, l2);
                Class clazz = (Class)((AbstractMap.SimpleImmutableEntry)k[SoulEffects.a(l, l2)]).getValue();
                String string3 = method.getName();
                MethodType methodType2 = MethodType.methodType(method.getReturnType(), method.getParameterTypes());
                methodHandle = c == 'g' ? lookup.findVirtual(clazz, string3, methodType2) : (c == 'i' ? lookup.findStatic(clazz, string3, methodType2) : lookup.findSpecial(clazz, string3, methodType2, clazz));
            }
            return MethodHandles.dropArguments(methodHandle, methodType.parameterCount() - 2, new Class[]{Long.TYPE, Long.TYPE});
        }
        catch (Exception exception) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(exception.getClass().getName()).append(" : ").append(field != null ? field.toString() : (method != null ? method.toString() : " null ")).append(" : ").append(exception.toString());
            throw new RuntimeException(stringBuilder.toString());
        }
    }

    private static Object a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, MethodType methodType, Object[] objectArray) {
        int n = objectArray.length - 2;
        long l = (Long)objectArray[n];
        long l2 = (Long)objectArray[++n];
        MethodHandle methodHandle = SoulEffects.a(lookup, mutableCallSite, string, methodType, l, l2);
        mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
        return methodHandle.asSpreader(Object[].class, objectArray.length).invoke(objectArray);
    }

    private static CallSite b(MethodHandles.Lookup lookup, String string, MethodType methodType) {
        MutableCallSite mutableCallSite = new MutableCallSite(methodType);
        try {
            mutableCallSite.setTarget(MethodHandles.explicitCastArguments(MethodHandles.insertArguments(cfr_ldc_2().asCollector(Object[].class, methodType.parameterCount()), 0, lookup, mutableCallSite, string, methodType), methodType));
        }
        catch (Exception exception) {
            throw new RuntimeException("a/SoulEffects" + " : " + string + " : " + methodType.toString(), exception);
        }
        return mutableCallSite;
    }

     


    static MethodHandle cfr_ldc_0() {
        try {
            return MethodHandles.lookup().findStatic(SoulEffects.class, "a", MethodType.fromMethodDescriptorString("(IJIIJ)I", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }

     


    static MethodHandle cfr_ldc_1() {
        try {
            return MethodHandles.lookup().findStatic(SoulEffects.class, "a", MethodType.fromMethodDescriptorString("(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/invoke/MutableCallSite;Ljava/lang/String;[Ljava/lang/Object;)I", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }

     


    static MethodHandle cfr_ldc_2() {
        try {
            return MethodHandles.lookup().findStatic(SoulEffects.class, "a", MethodType.fromMethodDescriptorString("(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/invoke/MutableCallSite;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/Object;", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }
}

 




