 










package recovered.modules.combat;

public class AutoDrain extends xC {
    
    private final bu useForDrain; 
    private final rR bucket; 
    private final rR blocks; 
    private final bA drainBlocks; 
    private final bZ mode; 
    private final ri blatant; 
    private final ri legit; 
    private final bu stealMode; 
    private final rR waterCobweb; 
    private final rR lavaCobweb; 
    private final rR water; 
    private final rR lava; 
    private final bM cancelFor; 
    private final AQ cancelInScreens; 

    
    private AC U;
    private DJ o;

    public AutoDrain() {
        super(eu.B(14, false, zO.c));
        this.useForDrain = new bu(this, "Use For Drain"); 
        this.bucket = new rR(this.useForDrain, "Bucket");
        this.blocks = new rR(this.useForDrain, "Blocks");
        this.drainBlocks = new bA(this, "Drain Blocks");
        this.mode = new bZ(this, "Mode");
        this.blatant = new ri(this.mode, "Blatant");
        this.legit = new ri(this.mode, "Legit");
        this.stealMode = new bu(this, "Steal Mode"); 
        this.waterCobweb = new rR(this.stealMode, "Water Cobweb");
        this.lavaCobweb = new rR(this.stealMode, "Lava Cobweb");
        this.water = new rR(this.stealMode, "Water");
        this.lava = new rR(this.stealMode, "Lava");
        this.cancelFor = new bM(this, "Cancel For");
        this.cancelInScreens = new AQ(this, "Cancel In Screens");
        this.U = new AC(this, true, true);
        this.o = new DJ();
    }

    @EventHandler
    public void n(Y4 param1) {
        AutoDrain xj2;
        long l;
        long l2;
        block21: {
            block22: {
                CallSite callSite;
                block19: {
                    block20: {
                        Object object;
                        block17: {
                            block18: {
                                l2 = b ^ 0x6EAD1B2AADBFL;
                                l = l2 ^ 0xDB4423B99F0L;
                                callSite = AutoDrain.b("z", (long)-3171759277070909310L, (long)l2);
                                try {
                                    try {
                                        object = this;
                                        if (callSite != false) break block17;
                                        if (object.k()) break block18;
                                    }
                                    catch (Pl pl) {
                                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                                    }
                                    return;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                                }
                            }
                            try {
                                xj2 = this;
                                if (callSite != false) break block19;
                                object = xj2.f();
                            }
                            catch (Pl pl) {
                                throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                            }
                        }
                        try {
                            try {
                                if (!((Boolean)object).booleanValue() || ia.N().g().P() == CT.W) break block20;
                            }
                            catch (Pl pl) {
                                throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                            }
                            return;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                        }
                    }
                    this.o.P();
                    xj2 = this;
                }
                try {
                    try {
                        if (callSite != false) break block21;
                        if (xj2.o.h()) break block22;
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
                }
            }
            xj2 = this;
        }
        try {
            Object[] objectArray = new Object[2];
            objectArray[1] = l;
            objectArray[0] = this.o.A();
            if (!xj2.Z(objectArray)) {
                return;
            }
        }
        catch (Pl pl) {
            throw AutoDrain.b("z", (Object)((Object)pl), (long)-3171707714856942093L, (long)l2);
        }
        ER eR = _P.n();
        eR.S((Object)this, this.o.j(), DC.d, Priority.NORMAL);
    }

    @EventHandler
    public void J(Y5 param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    @EventHandler
    public void k(YM param1) {
        block16: {
            HN hN;
            long l;
            block15: {
                CNH cNH;
                Pg pg;
                block14: {
                    l = b ^ 0x6DC51288A451L;
                    CallSite callSite = AutoDrain.b("z", (long)-2732274597995029265L, (long)l);
                    try {
                        if (!this.k()) {
                            return;
                        }
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-2732040330756748259L, (long)l);
                    }
                    hN = yM.C();
                    try {
                        if (hN == null) {
                            return;
                        }
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-2732040330756748259L, (long)l);
                    }
                    FP fP = yM.R();
                    if (fP != FP.O) break block16;
                    Pg pg2 = hN.N();
                    try {
                        try {
                            pg = pg2;
                            cNH = LC.J;
                            if (callSite == false) break block14;
                            if (pg.G(cNH)) break block15;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)-2732040330756748259L, (long)l);
                        }
                        pg = pg2;
                        cNH = LC.B;
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-2732040330756748259L, (long)l);
                    }
                }
                if (!pg.G(cNH)) break block16;
            }
            CEs cEs = hN.lJ();
            try {
                if (cEs == null) {
                    return;
                }
            }
            catch (Pl pl) {
                throw AutoDrain.b("z", (Object)((Object)pl), (long)-2732040330756748259L, (long)l);
            }
            wX wX2 = hN.T().b().I(hN.T().w());
            this.cancelFor.R(cEs, wX2);
        }
    }

    private void x(Object[] param1) {
        block29: {
            block28: {
                block26: {
                    block27: {
                        block25: {
                            block24: {
                                block23: {
                                    block21: {
                                        block22: {
                                            local3_2 = (mK)local1_1[1];
                                            local2_3 = (Integer)local1_1[3];
                                            local5_4 = (Integer)local1_1[2];
                                            local4_5 = (Integer)local1_1[0];
                                            v0 = local6_6 = ((long)local4_5 << 32 | (long)local5_4 << 48 >>> 32 | (long)local2_3 << 48 >>> 48) ^ AutoDrain.b;
                                            local8_7 = v0 ^ 128214466335026L;
                                            local10_8 = v0 ^ 136390133044677L;
                                            local12_9 = AutoDrain.b("z", (long)-1319086833551098168L, (long)local6_6);
                                            try {
                                                if (local3_2 == null) {
                                                    return;
                                                }
                                            }
                                            catch (Pl v1) {
                                                throw AutoDrain.b("z", (Object)v1, (long)-1319035039371019335L, (long)local6_6);
                                            }
                                            local13_10 = this.j(new Object[]{local3_2});
                                            try {
                                                v2 = new Object[3];
                                                v2[2] = local3_2.nQ();
                                                v2[1] = local10_8;
                                                v2[0] = local13_10;
                                                v3 = this.f(v2);
                                                if (local5_4 < 0 || local12_9 != false) break block21;
                                                if (v3) break block22;
                                            }
                                            catch (Pl v4) {
                                                throw AutoDrain.b("z", (Object)v4, (long)-1319035039371019335L, (long)local6_6);
                                            }
                                            return;
                                        }
                                        v3 = local13_10;
                                    }
                                    try {
                                        try {
                                            v5 = local12_9;
                                            if (local2_3 >= 0) {
                                                if (v5 != false) break block23;
                                                if (!v3) break block24;
                                            }

                                        }
                                        catch (Pl v6) {
                                            throw AutoDrain.b("z", (Object)v6, (long)-1319035039371019335L, (long)local6_6);
                                        }
                                        v3 = an.L.B().s().G(LC.J);
                                    }
                                    catch (Pl v7) {
                                        throw AutoDrain.b("z", (Object)v7, (long)-1319035039371019335L, (long)local6_6);
                                    }
                                }
                                try {
                                    v5 = local12_9;

                                    

                                    if (v5 != false) break block25;
                                    if (!v3) break block24;
                                }
                                catch (Pl v8) {
                                    throw AutoDrain.b("z", (Object)v8, (long)-1319035039371019335L, (long)local6_6);
                                }
                                v3 = true;
                                break block25;
                            }
                            v3 = false;
                        }
                        local14_11 = v3;
                        try {
                            v9 = local13_10 != false ? Lf.A : Lf.S().w(local3_2).f();
                        }
                        catch (Pl v10) {
                            throw AutoDrain.b("z", (Object)v10, (long)-1319035039371019335L, (long)local6_6);
                        }
                        local15_12 = v9;
                        try {
                            v11 = _P.j().W(local15_12);
                            if (local2_3 < 0 || local12_9 != false) break block26;
                            if (v11) break block27;
                        }
                        catch (Pl v12) {
                            throw AutoDrain.b("z", (Object)v12, (long)-1319035039371019335L, (long)local6_6);
                        }
                        return;
                    }
                    v11 = local14_11;
                }
                try {
                    try {
                        if (local12_9 != false) break block28;
                        if (!v11) break block29;
                    }
                    catch (Pl v13) {
                        throw AutoDrain.b("z", (Object)v13, (long)-1319035039371019335L, (long)local6_6);
                    }
                    v11 = _P.j().W(Lf.S().w(true).f());
                }
                catch (Pl v14) {
                    throw AutoDrain.b("z", (Object)v14, (long)-1319035039371019335L, (long)local6_6);
                }
            }
            if (!v11) {
                return;
            }
        }
        v15 = new Object[1];
        v15[0] = local8_7;
        this.o.w(this.A(v15));
    }

    private boolean f(Object[] param1) {
        block46: {
            block45: {
                block43: {
                    block44: {
                        block41: {
                            block42: {
                                block39: {
                                    block40: {
                                        block38: {
                                            block36: {
                                                block37: {
                                                    local5_2 = (Boolean)local1_1[0];
                                                    local4_3 = (wX)local1_1[2];
                                                    local2_4 = (Long)local1_1[1];
                                                    v0 = local2_4 = AutoDrain.b ^ local2_4;
                                                    local6_5 = v0 ^ 26886820180380L;
                                                    local8_6 = v0 ^ 129117188169064L;
                                                    local10_7 = v0 ^ 26540607853648L;
                                                    local12_8 = AutoDrain.b("z", (long)-4165427187906264885L, (long)local2_4);
                                                    try {
                                                        try {
                                                            try {
                                                                try {
                                                                    v1 = local5_2;
                                                                    if (local12_8 == false) break block36;
                                                                    if (!v1) break block37;
                                                                }
                                                                catch (Pl v2) {
                                                                    throw AutoDrain.b("z", (Object)v2, (long)-4165342042185199559L, (long)local2_4);
                                                                }
                                                                v1 = this.bucket.P();
                                                                if (0L > local2_4 || local12_8 == false) break block36;
                                                            }
                                                            catch (Pl v3) {
                                                                throw AutoDrain.b("z", (Object)v3, (long)-4165342042185199559L, (long)local2_4);
                                                            }
                                                            if (v1) break block37;
                                                        }
                                                        catch (Pl v4) {
                                                            throw AutoDrain.b("z", (Object)v4, (long)-4165342042185199559L, (long)local2_4);
                                                        }
                                                        return false;
                                                    }
                                                    catch (Pl v5) {
                                                        throw AutoDrain.b("z", (Object)v5, (long)-4165342042185199559L, (long)local2_4);
                                                    }
                                                }
                                                v1 = local5_2;
                                            }
                                            try {
                                                try {
                                                    v6 = local12_8;
                                                    if (-5157100615393262428L < local2_4) {
                                                        if (v6 == false) break block38;
                                                        if (v1) break block39;
                                                    }

                                                }
                                                catch (Pl v7) {
                                                    throw AutoDrain.b("z", (Object)v7, (long)-4165342042185199559L, (long)local2_4);
                                                }
                                                v1 = this.blocks.P();
                                            }
                                            catch (Pl v8) {
                                                throw AutoDrain.b("z", (Object)v8, (long)-4165342042185199559L, (long)local2_4);
                                            }
                                        }
                                        try {
                                            v6 = local12_8;

                                            

                                            if (v6 == false) break block40;
                                            if (v1) break block39;
                                        }
                                        catch (Pl v9) {
                                            throw AutoDrain.b("z", (Object)v9, (long)-4165342042185199559L, (long)local2_4);
                                        }
                                        v1 = false;
                                    }
                                    return v1;
                                }
                                local13_9 = an.L.B().s();
                                try {
                                    try {
                                        try {
                                            try {
                                                v10 = local5_2;
                                                if (local12_8 == false) break block41;
                                                if (!v10) break block42;
                                            }
                                            catch (Pl v11) {
                                                throw AutoDrain.b("z", (Object)v11, (long)-4165342042185199559L, (long)local2_4);
                                            }
                                            v12 = new Object[3];
                                            v12[2] = local4_3;
                                            v12[1] = local13_9;
                                            v12[0] = local8_6;
                                            v10 = this.blocks(v12);
                                            if (local2_4 < 0L || local12_8 == false) break block41;
                                        }
                                        catch (Pl v13) {
                                            throw AutoDrain.b("z", (Object)v13, (long)-4165342042185199559L, (long)local2_4);
                                        }
                                        if (!v10) break block42;
                                    }
                                    catch (Pl v14) {
                                        throw AutoDrain.b("z", (Object)v14, (long)-4165342042185199559L, (long)local2_4);
                                    }
                                    return true;
                                }
                                catch (Pl v15) {
                                    throw AutoDrain.b("z", (Object)v15, (long)-4165342042185199559L, (long)local2_4);
                                }
                            }
                            v10 = local5_2;
                        }
                        try {
                            try {
                                try {
                                    try {
                                        if (local12_8 == false) break block43;
                                        if (v10) break block44;
                                    }
                                    catch (Pl v16) {
                                        throw AutoDrain.b("z", (Object)v16, (long)-4165342042185199559L, (long)local2_4);
                                    }
                                    v10 = this.stealMode(local6_5, local13_9);
                                    if (local2_4 <= 0L || local12_8 == false) break block43;
                                }
                                catch (Pl v17) {
                                    throw AutoDrain.b("z", (Object)v17, (long)-4165342042185199559L, (long)local2_4);
                                }
                                if (!v10) break block44;
                            }
                            catch (Pl v18) {
                                throw AutoDrain.b("z", (Object)v18, (long)-4165342042185199559L, (long)local2_4);
                            }
                            return true;
                        }
                        catch (Pl v19) {
                            throw AutoDrain.b("z", (Object)v19, (long)-4165342042185199559L, (long)local2_4);
                        }
                    }
                    v10 = local5_2;
                }
                try {
                    if (!v10) break block45;
                    v20 = new Object[2];
                    v20[1] = local4_3;
                    v20[0] = local10_7;
                    v21 = this.R(v20);
                    break block46;
                }
                catch (Pl v22) {
                    throw AutoDrain.b("z", (Object)v22, (long)-4165342042185199559L, (long)local2_4);
                }
            }
            v21 = (C01)zP.o().F((Predicate<Pg>)null);
        }
        local14_10 = v21;
        try {
            if (local14_10 == null) {
                return false;
            }
        }
        catch (Pl v23) {
            throw AutoDrain.b("z", (Object)v23, (long)-4165342042185199559L, (long)local2_4);
        }
        return this.U.X(local14_10);
    }

    private mK A(Object[] param1) {
        long l = (Long)objectArray[0];
        long l2 = l = b ^ l;
        long l3 = l2 ^ 0x448916BFE8BBL;
        int n = (int)(l3 >>> 48);
        int n2 = (int)(l3 << 16 >>> 32);
        int n3 = (int)(l3 << 48 >>> 48);
        long l4 = l2 ^ 0x30C458EBAED7L;
        double d = an.L.B().O();
        CallSite callSite = AutoDrain.b("z", (long)200061576205455807L, (long)l);
        double d2 = d * 2.0;
        W5 w5 = W5.u((mz)an.L.B().M(), (double)d2, (double)d2, (double)d2);
        Iterator<wX> iterator = wX.U((W5)w5).map(wX::D).toList().iterator();
        block16: while (true) {
            Object object = iterator.hasNext();
            while (object) {
                block28: {
                    mK mK2;
                    block27: {
                        AutoDrain xj2;
                        wX wX2;
                        block25: {
                            block26: {
                                boolean bl;
                                boolean bl2;
                                boolean bl3;
                                block24: {
                                    block23: {
                                        wX2 = iterator.next();
                                        try {
                                            object = this.B(new Object[]{wX2});
                                            if (-2987249841327948277L <= l) {
                                                if (!object) break block23;
                                                object = callSite;
                                            }
                                            if (0L >= l) continue;
                                            if (!object) continue block16;
                                        }
                                        catch (Pl pl) {
                                            throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                        }
                                    }
                                    n4 n42 = an.L.j().O(wX2);
                                    try {
                                        object = n42.i();
                                        if (-2190857577449258715L < l) {
                                            if (object) break block24;
                                            object = callSite;
                                        }
                                        if (l <= 0L) continue;
                                        if (!object) continue block16;
                                    }
                                    catch (Pl pl) {
                                        throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                    }
                                }
                                CNM cNM = an.L.j().R(wX2).O();
                                CNM cNM2 = an.L.j().R(wX2.W()).O();
                                try {
                                    bl3 = cNM == iY.Ln;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                }
                                boolean bl4 = bl3;
                                try {
                                    bl2 = cNM == iY.rn;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                }
                                boolean bl5 = bl2;
                                try {
                                    bl = cNM2 == iY.O0;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                }
                                boolean bl6 = bl;
                                try {
                                    try {
                                        xj2 = this;
                                        Object object2 = callSite;
                                        if (0L < l) {
                                            if (object2 != false) break block25;
                                            object2 = bl4;
                                        }
                                        Object[] objectArray2 = new Object[6];
                                        objectArray2[5] = bl6;
                                        objectArray2[4] = (int)((char)n3);
                                        objectArray2[3] = n2;
                                        objectArray2[2] = bl5;
                                        objectArray2[1] = (int)((char)n);
                                        objectArray2[0] = (boolean)object2;
                                        if (xj2.G(objectArray2)) break block26;
                                    }
                                    catch (Pl pl) {
                                        throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                    }
                                    object = callSite;
                                    if (0L >= l) continue;
                                    if (!object) continue block16;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                                }
                            }
                            xj2 = this;
                        }
                        Object[] objectArray3 = new Object[3];
                        objectArray3[2] = null;
                        objectArray3[1] = wX2;
                        objectArray3[0] = l4;
                        mK mK3 = xj2.v(objectArray3);
                        try {
                            mK2 = mK3;
                            if (callSite != false) break block27;
                            if (mK2 == null) break block28;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)200045063070012622L, (long)l);
                        }
                        mK2 = mK3;
                    }
                    return mK2;
                }
                if (callSite == false) continue block16;
            }
            if (1L <= l) break;
        }
        return null;
    }

    private mK v(Object[] param1) {
        block59: {
            block60: {
                block61: {
                    block62: {
                        block55: {
                            block56: {
                                block57: {
                                    block58: {
                                        block54: {
                                            block53: {
                                                block52: {
                                                    block51: {
                                                        block50: {
                                                            block49: {
                                                                local2_2 = (lz)local1_1[2];
                                                                local5_3 = (wX)local1_1[1];
                                                                local3_4 = (Long)local1_1[0];
                                                                v0 = local3_4 = AutoDrain.b ^ local3_4;
                                                                local6_5 = v0 ^ 70134844401145L;
                                                                local8_6 = v0 ^ 91070100900109L;
                                                                local10_7 = v0 ^ 69951840960565L;
                                                                local12_8 = v0 ^ 72047100484963L;
                                                                local15_9 = an.L.B().s();
                                                                local14_10 = AutoDrain.b("z", (long)-3290924376732019538L, (long)local3_4);
                                                                try {
                                                                    try {
                                                                        v1 = this;
                                                                        if (local14_10 == false) break block49;
                                                                        if (!v1.h.P()) break block50;
                                                                    }
                                                                    catch (Pl v2) {
                                                                        throw AutoDrain.b("z", (Object)v2, (long)-3290833049747717028L, (long)local3_4);
                                                                    }
                                                                    v1 = this;
                                                                }
                                                                catch (Pl v3) {
                                                                    throw AutoDrain.b("z", (Object)v3, (long)-3290833049747717028L, (long)local3_4);
                                                                }
                                                            }
                                                            try {
                                                                v4 = new Object[3];
                                                                v4[2] = local5_3;
                                                                v4[1] = local15_9;
                                                                v4[0] = local8_6;
                                                                v5 = v1.s(v4);
                                                                if (local14_10 == false) break block51;
                                                                if (!v5) break block50;
                                                            }
                                                            catch (Pl v6) {
                                                                throw AutoDrain.b("z", (Object)v6, (long)-3290833049747717028L, (long)local3_4);
                                                            }
                                                            v5 = true;
                                                            break block51;
                                                        }
                                                        v5 = false;
                                                    }
                                                    local16_11 = v5;
                                                    try {
                                                        try {
                                                            v7 = this;
                                                            if (0L >= local3_4 || local14_10 == false) break block52;
                                                            if (!v7.s.P()) break block53;
                                                        }
                                                        catch (Pl v8) {
                                                            throw AutoDrain.b("z", (Object)v8, (long)-3290833049747717028L, (long)local3_4);
                                                        }
                                                        v7 = this;
                                                    }
                                                    catch (Pl v9) {
                                                        throw AutoDrain.b("z", (Object)v9, (long)-3290833049747717028L, (long)local3_4);
                                                    }
                                                }
                                                try {
                                                    v10 = v7.X(local6_5, local15_9);
                                                    if (local14_10 == false) break block54;
                                                    if (!v10) break block53;
                                                }
                                                catch (Pl v11) {
                                                    throw AutoDrain.b("z", (Object)v11, (long)-3290833049747717028L, (long)local3_4);
                                                }
                                                v10 = true;
                                                break block54;
                                            }
                                            v10 = false;
                                        }
                                        local17_12 = v10;
                                        try {
                                            try {
                                                try {
                                                    try {
                                                        try {
                                                            try {
                                                                try {
                                                                    try {
                                                                        try {
                                                                            v12 = local16_11;
                                                                            if (local14_10 == false) break block55;
                                                                            if (v12) break block56;
                                                                        }
                                                                        catch (Pl v13) {
                                                                            throw AutoDrain.b("z", (Object)v13, (long)-3290833049747717028L, (long)local3_4);
                                                                        }
                                                                        v12 = local17_12;
                                                                        if (local14_10 == false) break block55;
                                                                    }
                                                                    catch (Pl v14) {
                                                                        throw AutoDrain.b("z", (Object)v14, (long)-3290833049747717028L, (long)local3_4);
                                                                    }
                                                                    if (v12) break block56;
                                                                }
                                                                catch (Pl v15) {
                                                                    throw AutoDrain.b("z", (Object)v15, (long)-3290833049747717028L, (long)local3_4);
                                                                }
                                                                v12 = this.U.B().P();
                                                                if (local14_10 == false) break block55;
                                                            }
                                                            catch (Pl v16) {
                                                                throw AutoDrain.b("z", (Object)v16, (long)-3290833049747717028L, (long)local3_4);
                                                            }
                                                            if (!v12) break block56;
                                                        }
                                                        catch (Pl v17) {
                                                            throw AutoDrain.b("z", (Object)v17, (long)-3290833049747717028L, (long)local3_4);
                                                        }
                                                        v18 = this.bucket;
                                                        if (local3_4 < 0L || local14_10 == false) break block57;
                                                    }
                                                    catch (Pl v19) {
                                                        throw AutoDrain.b("z", (Object)v19, (long)-3290833049747717028L, (long)local3_4);
                                                    }
                                                    if (v18.P()) {
                                                    }

                                                }
                                                catch (Pl v20) {
                                                    throw AutoDrain.b("z", (Object)v20, (long)-3290833049747717028L, (long)local3_4);
                                                }
                                                v21 = this;
                                                if (local14_10 == false) break block58;
                                            }
                                            catch (Pl v22) {
                                                throw AutoDrain.b("z", (Object)v22, (long)-3290833049747717028L, (long)local3_4);
                                            }
                                            v23 = new Object[2];
                                            v23[1] = local5_3;
                                            v23[0] = local10_7;
                                            if (v21.R(v23) != null) {
                                            }

                                        }
                                        catch (Pl v24) {
                                            throw AutoDrain.b("z", (Object)v24, (long)-3290833049747717028L, (long)local3_4);
                                        }
                                        local16_11 = true;
                                        try {
                                            if (local14_10 != false) break block56;

                                            

                                            v21 = this;
                                        }
                                        catch (Pl v25) {
                                            throw AutoDrain.b("z", (Object)v25, (long)-3290833049747717028L, (long)local3_4);
                                        }
                                    }
                                    v18 = v21.s;
                                }
                                try {
                                    try {
                                        v12 = v18.P();
                                        if (0L > local3_4 || local14_10 == false) break block55;
                                        if (!v12) break block56;
                                    }
                                    catch (Pl v26) {
                                        throw AutoDrain.b("z", (Object)v26, (long)-3290833049747717028L, (long)local3_4);
                                    }
                                    if (zP.o().F((Predicate<Pg>)null) == null) break block56;
                                }
                                catch (Pl v27) {
                                    throw AutoDrain.b("z", (Object)v27, (long)-3290833049747717028L, (long)local3_4);
                                }
                                local17_12 = true;
                            }
                            v12 = local16_11;
                        }
                        try {
                            try {
                                try {
                                    if (local14_10 == false) break block59;
                                    if (!v12) break block60;
                                }
                                catch (Pl v28) {
                                    throw AutoDrain.b("z", (Object)v28, (long)-3290833049747717028L, (long)local3_4);
                                }
                                v29 = local2_2;
                                if (local14_10 == false) break block61;
                            }
                            catch (Pl v30) {
                                throw AutoDrain.b("z", (Object)v30, (long)-3290833049747717028L, (long)local3_4);
                            }
                            if (v29 == null) break block62;
                        }
                        catch (Pl v31) {
                            throw AutoDrain.b("z", (Object)v31, (long)-3290833049747717028L, (long)local3_4);
                        }
                        v29 = local2_2;
                        break block61;
                    }
                    v29 = H4.s((wX)local5_3).Z(an.L.B().O()).s();
                }
                local18_13 = v29;
                try {
                    v32 = local18_13 == null ? null : new mK(local5_3, local18_13);
                }
                catch (Pl v33) {
                    throw AutoDrain.b("z", (Object)v33, (long)-3290833049747717028L, (long)local3_4);
                }
                return v32;
            }
            v12 = local17_12;
        }
        try {
            if (v12) {
                return jF.i((wX)local5_3).p(F_.H).t((Predicate<i9>)null).k();
            }
        }
        catch (Pl v34) {
            throw AutoDrain.b("z", (Object)v34, (long)-3290833049747717028L, (long)local3_4);
        }
        return null;
    }

    private boolean Z(Object[] param1) {
        block43: {
            block42: {
                block40: {
                    block41: {
                        block38: {
                            block39: {
                                block36: {
                                    block37: {
                                        block33: {
                                            block35: {
                                                block34: {
                                                    local2_2 = (wX)local1_1[0];
                                                    local3_3 = (Long)local1_1[1];
                                                    v0 = local3_3 = AutoDrain.b ^ local3_3;
                                                    local5_4 = v0 ^ 112107762828259L;
                                                    local7_5 = v0 ^ 9811787673367L;
                                                    local9_6 = v0 ^ 111744240068143L;
                                                    local12_7 = an.L.B().s();
                                                    local11_8 = AutoDrain.b("z", (long)3768971415998116532L, (long)local3_3);
                                                    try {
                                                        try {
                                                            try {
                                                                try {
                                                                    v1 = this.bucket;
                                                                    if (local11_8 == false) break block33;
                                                                    if (!v1.P()) break block34;
                                                                }
                                                                catch (Pl v2) {
                                                                    throw AutoDrain.b("z", (Object)v2, (long)3769168712174789190L, (long)local3_3);
                                                                }
                                                                v3 = this;
                                                                if (0L >= local3_3 || local11_8 == false) break block35;
                                                            }
                                                            catch (Pl v4) {
                                                                throw AutoDrain.b("z", (Object)v4, (long)3769168712174789190L, (long)local3_3);
                                                            }
                                                            v5 = new Object[3];
                                                            v5[2] = local2_2;
                                                            v5[1] = local12_7;
                                                            v5[0] = local7_5;
                                                            if (!v3.s(v5)) break block34;
                                                        }
                                                        catch (Pl v6) {
                                                            throw AutoDrain.b("z", (Object)v6, (long)3769168712174789190L, (long)local3_3);
                                                        }
                                                        return true;
                                                    }
                                                    catch (Pl v7) {
                                                        throw AutoDrain.b("z", (Object)v7, (long)3769168712174789190L, (long)local3_3);
                                                    }
                                                }
                                                v3 = this;
                                            }
                                            try {
                                                if (local11_8 == false) break block36;
                                                v1 = v3.s;
                                            }
                                            catch (Pl v8) {
                                                throw AutoDrain.b("z", (Object)v8, (long)3769168712174789190L, (long)local3_3);
                                            }
                                        }
                                        try {
                                            try {
                                                try {
                                                    if (!v1.P()) break block37;
                                                    v3 = this;
                                                    if (local3_3 <= -3250175340212445921L || local11_8 == false) break block36;
                                                }
                                                catch (Pl v9) {
                                                    throw AutoDrain.b("z", (Object)v9, (long)3769168712174789190L, (long)local3_3);
                                                }
                                                if (!v3.X(local5_4, local12_7)) break block37;
                                            }
                                            catch (Pl v10) {
                                                throw AutoDrain.b("z", (Object)v10, (long)3769168712174789190L, (long)local3_3);
                                            }
                                            return true;
                                        }
                                        catch (Pl v11) {
                                            throw AutoDrain.b("z", (Object)v11, (long)3769168712174789190L, (long)local3_3);
                                        }
                                    }
                                    v3 = this;
                                }
                                try {
                                    try {
                                        v12 = local11_8;
                                        if (local3_3 > 1L) {
                                            if (v12 == false) break block38;
                                            if (v3.U.B().P()) break block39;
                                        }

                                    }
                                    catch (Pl v13) {
                                        throw AutoDrain.b("z", (Object)v13, (long)3769168712174789190L, (long)local3_3);
                                    }
                                    return false;
                                }
                                catch (Pl v14) {
                                    throw AutoDrain.b("z", (Object)v14, (long)3769168712174789190L, (long)local3_3);
                                }
                            }
                            v3 = this;
                        }
                        try {
                            try {
                                try {
                                    try {
                                        v12 = local11_8;

                                        

                                        if (v12 == false) break block40;
                                        if (!v3.h.P()) break block41;
                                    }
                                    catch (Pl v15) {
                                        throw AutoDrain.b("z", (Object)v15, (long)3769168712174789190L, (long)local3_3);
                                    }
                                    v3 = this;
                                    if (local3_3 <= 1L || local11_8 == false) break block40;
                                }
                                catch (Pl v16) {
                                    throw AutoDrain.b("z", (Object)v16, (long)3769168712174789190L, (long)local3_3);
                                }
                                v17 = new Object[2];
                                v17[1] = local2_2;
                                v17[0] = local9_6;
                                if (v3.R(v17) == null) break block41;
                            }
                            catch (Pl v18) {
                                throw AutoDrain.b("z", (Object)v18, (long)3769168712174789190L, (long)local3_3);
                            }
                            return true;
                        }
                        catch (Pl v19) {
                            throw AutoDrain.b("z", (Object)v19, (long)3769168712174789190L, (long)local3_3);
                        }
                    }
                    v3 = this;
                }
                try {
                    try {
                        if (!v3.s.P() || zP.o().F((Predicate<Pg>)null) == null) break block42;
                    }
                    catch (Pl v20) {
                        throw AutoDrain.b("z", (Object)v20, (long)3769168712174789190L, (long)local3_3);
                    }
                    v21 = true;
                    break block43;
                }
                catch (Pl v22) {
                    throw AutoDrain.b("z", (Object)v22, (long)3769168712174789190L, (long)local3_3);
                }
            }
            v21 = false;
        }
        return v21;
    }

    private boolean j(Object[] var1) {
        mK var2 = (mK)var1[0];
        return var2.nQ().equals(var2.mc().b());
    }

    private boolean X(long param1, Pg param3) {
        boolean bl;
        block8: {
            block7: {
                CallSite callSite;
                block6: {
                    l = b ^ l;
                    callSite = AutoDrain.b("z", (long)713936611914944274L, (long)l);
                    try {
                        try {
                            bl = pg.W();
                            if (callSite == false) break block6;
                            if (bl) break block7;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)714028215924744160L, (long)l);
                        }
                        bl = this.drainBlocks.N(pg);
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)714028215924744160L, (long)l);
                    }
                }
                try {
                    if (callSite == false) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw AutoDrain.b("z", (Object)((Object)pl), (long)714028215924744160L, (long)l);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    private boolean s(Object[] param1) {
        boolean bl;
        block16: {
            block14: {
                AutoDrain xj2;
                CallSite callSite;
                long l;
                long l2;
                wX wX2;
                block15: {
                    Pg pg;
                    block12: {
                        Pg pg2;
                        block13: {
                            pg2 = (Pg)objectArray[1];
                            wX2 = (wX)objectArray[2];
                            l2 = (Long)objectArray[0];
                            l = (l2 = b ^ l2) ^ 0xDEAFD79DE47L;
                            callSite = AutoDrain.b("z", (long)2674017271686964198L, (long)l2);
                            try {
                                try {
                                    pg = pg2;
                                    if (callSite == false) break block12;
                                    if (!pg.G(LC.m)) break block13;
                                }
                                catch (Pl pl) {
                                    throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                                }
                                return true;
                            }
                            catch (Pl pl) {
                                throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                            }
                        }
                        pg = pg2;
                    }
                    try {
                        try {
                            try {
                                if (!pg.G(LC.J)) break block14;
                                xj2 = this;
                                if (1911928821608816704L <= l2 || callSite == false) break block15;
                            }
                            catch (Pl pl) {
                                throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                            }
                            if (xj2.e(new Object[0]) != null) break block14;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                        }
                        xj2 = this;
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                    }
                }
                try {
                    Object[] objectArray2 = new Object[2];
                    objectArray2[1] = wX2;
                    objectArray2[0] = l;
                    bl = xj2.z(objectArray2);
                    if (callSite == false) break block16;
                    if (!bl) break block14;
                }
                catch (Pl pl) {
                    throw AutoDrain.b("z", (Object)((Object)pl), (long)2674243156776842004L, (long)l2);
                }
                bl = true;
                break block16;
            }
            bl = false;
        }
        return bl;
    }

    private C01 R(Object[] var1) {
        C01 c01;
        long l;
        long l2;
        wX wX2;
        block5: {
            C01 c012;
            block4: {
                wX2 = (wX)objectArray[1];
                l2 = (Long)objectArray[0];
                l = (l2 = b ^ l2) ^ 0x60A7FADB977FL;
                C01 c013 = this.e(new Object[0]);
                CallSite callSite = AutoDrain.b("z", (long)7792579390531190621L, (long)l2);
                try {
                    c012 = c013;
                    if (callSite != false) break block4;
                    if (c012 == null) break block5;
                }
                catch (Pl pl) {
                    throw AutoDrain.b("z", (Object)((Object)pl), (long)7792560747226184236L, (long)l2);
                }
                c012 = c013;
            }
            return c012;
        }
        try {
            Object[] objectArray2 = new Object[2];
            objectArray2[1] = wX2;
            objectArray2[0] = l;
            c01 = this.z(objectArray2) ? (C01)zP.o().y(LC.J) : null;
        }
        catch (Pl pl) {
            throw AutoDrain.b("z", (Object)((Object)pl), (long)7792560747226184236L, (long)l2);
        }
        return c01;
    }

    private C01 e(Object[] var1) {
        return (C01)zP.o().y(LC.m);
    }

    private boolean z(Object[] param1) {
        boolean bl;
        block8: {
            block7: {
                n4 n42;
                CallSite callSite;
                long l;
                block6: {
                    l = (Long)objectArray[0];
                    l = b ^ l;
                    n4 n43 = an.L.j().O((wX)objectArray[1]);
                    callSite = AutoDrain.b("z", (long)-8854443131225778585L, (long)l);
                    try {
                        try {
                            n42 = n43;
                            if (callSite != false) break block6;
                            if (!n42.i()) break block7;
                        }
                        catch (Pl pl) {
                            throw AutoDrain.b("z", (Object)((Object)pl), (long)-8854424313976696042L, (long)l);
                        }
                        n42 = n43;
                    }
                    catch (Pl pl) {
                        throw AutoDrain.b("z", (Object)((Object)pl), (long)-8854424313976696042L, (long)l);
                    }
                }
                try {
                    bl = n42.N(gn.r);
                    if (callSite != false) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw AutoDrain.b("z", (Object)((Object)pl), (long)-8854424313976696042L, (long)l);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    private boolean B(Object[] var1) {
        return this.cancelFor.i((wX)var1[0]);
    }

    private boolean G(Object[] param1) {
        block37: {
            block40: {
                block38: {
                    block39: {
                        block35: {
                            block36: {
                                block27: {
                                    block28: {
                                        block31: {
                                            block34: {
                                                block32: {
                                                    block33: {
                                                        block29: {
                                                            block30: {
                                                                local3_2 = (Boolean)local1_1[0];
                                                                local5_3 = (Integer)local1_1[3];
                                                                local7_4 = (Integer)local1_1[4];
                                                                local4_5 = (Boolean)local1_1[2];
                                                                local2_6 = (Boolean)local1_1[5];
                                                                local6_7 = (Integer)local1_1[1];
                                                                local8_8 = ((long)local6_7 << 48 | (long)local5_3 << 32 >>> 16 | (long)local7_4 << 48 >>> 48) ^ AutoDrain.b;
                                                                local11_9 = this.waterCobweb.P();
                                                                local10_10 = AutoDrain.b("z", (long)-7766389411698011454L, (long)local8_8);
                                                                local12_11 = this.lavaCobweb.P();
                                                                local13_12 = this.water.P();
                                                                local14_13 = this.lava.P();
                                                                try {
                                                                    try {
                                                                        try {
                                                                            try {
                                                                                try {
                                                                                    v0 = local2_6;
                                                                                    if (local10_10 == false) break block27;
                                                                                    if (!v0) break block28;
                                                                                }
                                                                                catch (Pl v1) {
                                                                                    throw AutoDrain.b("z", (Object)v1, (long)-7766201871270133200L, (long)local8_8);
                                                                                }
                                                                                v2 = local11_9;
                                                                                if (local5_3 < 0 || local10_10 == false) break block29;
                                                                            }
                                                                            catch (Pl v3) {
                                                                                throw AutoDrain.b("z", (Object)v3, (long)-7766201871270133200L, (long)local8_8);
                                                                            }
                                                                            if (!v2) break block30;
                                                                        }
                                                                        catch (Pl v4) {
                                                                            throw AutoDrain.b("z", (Object)v4, (long)-7766201871270133200L, (long)local8_8);
                                                                        }
                                                                        v2 = local3_2;
                                                                        if (local10_10 == false) break block31;
                                                                    }
                                                                    catch (Pl v5) {
                                                                        throw AutoDrain.b("z", (Object)v5, (long)-7766201871270133200L, (long)local8_8);
                                                                    }
                                                                    if (v2) break block32;
                                                                }
                                                                catch (Pl v6) {
                                                                    throw AutoDrain.b("z", (Object)v6, (long)-7766201871270133200L, (long)local8_8);
                                                                }
                                                            }
                                                            v2 = local12_11;
                                                        }
                                                        try {
                                                            v7 = local10_10;
                                                            if (local6_7 >= 0) {
                                                                if (v7 == false) break block33;
                                                                if (!v2) break block34;
                                                            }

                                                        }
                                                        catch (Pl v8) {
                                                            throw AutoDrain.b("z", (Object)v8, (long)-7766201871270133200L, (long)local8_8);
                                                        }
                                                        v2 = local4_5;
                                                    }
                                                    try {
                                                        v7 = local10_10;

                                                        

                                                        if (v7 == false) break block31;
                                                        if (!v2) break block34;
                                                    }
                                                    catch (Pl v9) {
                                                        throw AutoDrain.b("z", (Object)v9, (long)-7766201871270133200L, (long)local8_8);
                                                    }
                                                }
                                                v2 = true;
                                                break block31;
                                            }
                                            v2 = false;
                                        }
                                        return v2;
                                    }
                                    v0 = local3_2;
                                }
                                try {
                                    try {
                                        try {
                                            v10 = local10_10;
                                            if (local5_3 > 0) {
                                                if (v10 == false) break block35;
                                                if (!v0) break block36;
                                            }

                                        }
                                        catch (Pl v11) {
                                            throw AutoDrain.b("z", (Object)v11, (long)-7766201871270133200L, (long)local8_8);
                                        }
                                        v0 = local13_12;
                                        if (local10_10 == false) break block37;
                                    }
                                    catch (Pl v12) {
                                        throw AutoDrain.b("z", (Object)v12, (long)-7766201871270133200L, (long)local8_8);
                                    }
                                    if (v0) break block38;
                                }
                                catch (Pl v13) {
                                    throw AutoDrain.b("z", (Object)v13, (long)-7766201871270133200L, (long)local8_8);
                                }
                            }
                            v0 = local4_5;
                        }
                        try {
                            v10 = local10_10;

                            

                            if (local6_7 >= 0) {
                                if (v10 == false) break block39;
                                if (!v0) break block40;
                            }

                        }
                        catch (Pl v14) {
                            throw AutoDrain.b("z", (Object)v14, (long)-7766201871270133200L, (long)local8_8);
                        }
                        v0 = local14_13;
                    }
                    try {
                        v10 = local10_10;

                        

                        if (v10 == false) break block37;
                        if (!v0) break block40;
                    }
                    catch (Pl v15) {
                        throw AutoDrain.b("z", (Object)v15, (long)-7766201871270133200L, (long)local8_8);
                    }
                }
                v0 = true;
                break block37;
            }
            v0 = false;
        }
        return v0;
    }

}

 




