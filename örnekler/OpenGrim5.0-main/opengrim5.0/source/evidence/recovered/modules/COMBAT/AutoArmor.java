 










package recovered.modules.combat;

import java.util.function.Predicate;

public class AutoArmor extends h5 {
    
    private final bN minimumDurability; 
    private final AQ ignoreElytra; 

    public AutoArmor() {
        super(eu.B(16, false, zO.c), false);
        this.minimumDurability = new bN(this, "Minimum Durability"); 
        this.ignoreElytra = new AQ(this, "Ignore Elytra");
    }

    @EventHandler
    
    public native void F(Y5 var1);

    
    private native void N(long var1, IR var3);

    
    private void f(Object[] arg0) {
    if (this != 0) {
    this.i();
    this.B();
    }
    }

    private yW l(long l) {
        long l2 = l = db ^ l;
        long l3 = l2 ^ 0x3ECF6FD9F887L;
        long l4 = l2 ^ 0x558F5CE58269L;
        int n = (int)(l4 >>> 32);
        int n2 = (int)(l4 << 32 >>> 48);
        int n3 = (int)(l4 << 48 >>> 48);
        long l5 = l2 ^ 0x6CDFF4392F02L;
        long l6 = l2 ^ 0x6A9B904F9BE3L;
        int n4 = (int)(l6 >>> 32);
        int n5 = (int)(l6 << 32 >>> 48);
        int n6 = (int)(l6 << 48 >>> 48);
        long l7 = l2 ^ 0x2864DA706F53L;
        int n7 = 0;
        CallSite callSite = AutoArmor.i("\u00e2", (long)-735389373449578550L, (long)l);
        while (n7 < 4) {
            CallSite callSite2;
            block11: {
                block12: {
                    CallSite callSite3;
                    CallSite callSite4;
                    Zu zu;
                    block13: {
                        AutoArmor hn2;
                        block9: {
                            Object[] objectArray = new Object[2];
                            objectArray[1] = n7;
                            objectArray[0] = l7;
                            zu = this.x(objectArray);
                            callSite4 = AutoArmor.i("\u00a5", (Object)AutoArmor.i("\u00a5", (Object)AutoArmor.i("b", (long)-735553260287350060L, (long)l), (long)-734181512541117991L, (long)l), (Object)zu, (long)-734463367581938548L, (long)l);
                            try {
                                block10: {
                                    try {
                                        try {
                                            hn2 = this;
                                            if (callSite == false) break block9;
                                            Object[] objectArray2 = new Object[2];
                                            objectArray2[1] = callSite4;
                                            objectArray2[0] = l3;
                                            if (AutoArmor.i("\u00a5", (Object)((Object)hn2), (Object)objectArray2, (long)-735986656607980387L, (long)l) != false) break block10;
                                        }
                                        catch (Pl pl) {
                                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-734551412305600963L, (long)l);
                                        }
                                        callSite2 = callSite;
                                        if (0L >= l) break block11;
                                        if (callSite2 != false) break block12;
                                    }
                                    catch (Pl pl) {
                                        throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-734551412305600963L, (long)l);
                                    }
                                }
                                hn2 = this;
                            }
                            catch (Pl pl) {
                                throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-734551412305600963L, (long)l);
                            }
                        }
                        Object[] objectArray = new Object[3];
                        objectArray[2] = (boolean)AutoArmor.i("\u00a5", (Object)callSite4, (long)-734860298638768987L, (long)l);
                        objectArray[1] = zu;
                        objectArray[0] = l5;
                        callSite3 = AutoArmor.i("\u00a5", (Object)((Object)hn2), (Object)objectArray, (long)-733507564741042188L, (long)l);
                        try {
                            if (callSite3 != null) break block13;
                            callSite2 = callSite;
                            if (l <= 0L) break block11;
                            if (callSite2 != false) break block12;
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-734551412305600963L, (long)l);
                        }
                    }
                    Object[] objectArray = new Object[5];
                    objectArray[4] = (boolean)AutoArmor.i("\u00a5", (Object)callSite4, (long)-734860298638768987L, (long)l);
                    objectArray[3] = n3;
                    objectArray[2] = zu;
                    objectArray[1] = (int)((short)n2);
                    objectArray[0] = n;
                    CallSite callSite5 = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray, (long)-735999785947223563L, (long)l);
                    return yW.x((C0c)callSite3, (int)H5.R((int)n7).Q(), arg_0 -> this.lambda$findArmorCandidate$0((C0c)callSite3, (Predicate)((Object)callSite5), n4, (char)n5, (char)n6, arg_0));
                }
                ++n7;
                callSite2 = callSite;
            }
            if (callSite2 != false) continue;
        }
        return null;
    }

    private boolean T(Object[] objectArray) {
        Object object;
        block25: {
            block24: {
                CallSite callSite;
                long l;
                block23: {
                    Pg pg;
                    long l2;
                    Pg pg2;
                    block22: {
                        Object object2;
                        block21: {
                            block19: {
                                block20: {
                                    l = (Long)objectArray[0];
                                    pg2 = (Pg)objectArray[1];
                                    l2 = (l = db ^ l) ^ 0x7BE4471D154EL;
                                    callSite = AutoArmor.i("\u00e2", (long)5803457319072788204L, (long)l);
                                    try {
                                        try {
                                            try {
                                                try {
                                                    pg = pg2;
                                                    if (callSite != false) break block19;
                                                    if (AutoArmor.i("\u00a5", (Object)pg, (Object)AutoArmor.i("b", (long)5803255221242548650L, (long)l), (long)5803718589149278508L, (long)l) == false) break block20;
                                                }
                                                catch (Pl pl) {
                                                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                                                }
                                                object2 = (Boolean)((Object)AutoArmor.i("\u00a5", (Object)this.ignoreElytra, (long)5804817511774186477L, (long)l));
                                                if (0L >= l || callSite != false) break block21;
                                            }
                                            catch (Pl pl) {
                                                throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                                            }
                                            if (object2 == false) break block20;
                                        }
                                        catch (Pl pl) {
                                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                                        }
                                        return false;
                                    }
                                    catch (Pl pl) {
                                        throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                                    }
                                }
                                pg = pg2;
                            }
                            try {
                                if (callSite != false) break block22;
                                object2 = AutoArmor.i("\u00a5", (Object)pg, (long)5803789207728153059L, (long)l);
                            }
                            catch (Pl pl) {
                                throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                            }
                        }
                        try {
                            if (object2 != false) {
                                return true;
                            }
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                        }
                        pg = pg2;
                    }
                    try {
                        try {
                            object = AutoArmor.i("\u00a5", (Object)pg, (Object)AutoArmor.i("b", (long)5804759216892233565L, (long)l), (long)5803599476088792541L, (long)l);
                            if (8931878587296069175L <= l || callSite != false) break block23;
                            if (object == false) break block24;
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                        }
                        Object[] objectArray2 = new Object[2];
                        objectArray2[1] = pg2;
                        objectArray2[0] = l2;
                        object = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray2, (long)5804267738035275785L, (long)l);
                    }
                    catch (Pl pl) {
                        throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                    }
                }
                try {
                    if (callSite != false) break block25;
                    if (object != false) break block24;
                }
                catch (Pl pl) {
                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)5802934963225230203L, (long)l);
                }
                object = true;
                break block25;
            }
            object = false;
        }
        return (boolean)object;
    }

    private C0c c(Object[] objectArray) {
        CallSite callSite;
        long l;
        boolean bl;
        Zu zu;
        long l2;
        block6: {
            CallSite callSite2;
            block5: {
                l2 = (Long)objectArray[0];
                zu = (Zu)objectArray[1];
                bl = (Boolean)objectArray[2];
                long l3 = l2 = db ^ l2;
                long l4 = l3 ^ 0x77C31FC02C0CL;
                long l5 = l3 ^ 0x144887CB74DL;
                long l6 = l3 ^ 0x32F3F31950D1L;
                l = l3 ^ 0x7A1EED177E9DL;
                Object[] objectArray2 = new Object[2];
                objectArray2[1] = zu;
                objectArray2[0] = l4;
                callSite = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray2, (long)-8716707961977916218L, (long)l2);
                Predicate<Pg> predicate = arg_0 -> this.lambda$findReplacement$0((Predicate)((Object)callSite), l6, arg_0);
                CallSite callSite3 = AutoArmor.i("\u00a5", (Object)((Object)this), c0c -> {
                    l5 = db ^ l5;
                    return predicate.test((Pg)AutoArmor.i("\u00a5", (Object)c0c, (long)7898201317959135299L, (long)l5));
                }, (long)-8713988649516164728L, (long)l2);
                CallSite callSite4 = AutoArmor.i("\u00e2", (long)-8714650273410598551L, (long)l2);
                CallSite callSite5 = AutoArmor.i("\u00e2", (Object)callSite3, (Object)zu, (long)-8715372184784503784L, (long)l2);
                try {
                    callSite2 = callSite5;
                    if (callSite4 != false) break block5;
                    if (callSite2 == null) break block6;
                }
                catch (Pl pl) {
                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-8715177169617474306L, (long)l2);
                }
                callSite2 = callSite5;
            }
            return callSite2;
        }
        try {
            if (!bl) {
                return null;
            }
        }
        catch (Pl pl) {
            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-8715177169617474306L, (long)l2);
        }
        return AutoArmor.i("\u00e2", (Object)AutoArmor.i("\u00a5", (Object)((Object)this), arg_0 -> AutoArmor.lambda$findReplacement$2(l, (Predicate)((Object)callSite), arg_0), (long)-8713988649516164728L, (long)l2), (Object)zu, (long)-8715372184784503784L, (long)l2);
    }

    private Predicate M(Object[] objectArray) {
        boolean bl;
        CallSite callSite;
        long l;
        boolean bl2;
        block2: {
            block3: {
                long l2;
                bl2 = (Boolean)objectArray[4];
                int n = (Integer)objectArray[3];
                Zu zu = (Zu)objectArray[2];
                int n2 = (Integer)objectArray[0];
                int n3 = (Integer)objectArray[1];
                long l3 = l2 = ((long)n2 << 32 | (long)n3 << 48 >>> 32 | (long)n << 48 >>> 48) ^ db;
                long l4 = l3 ^ 0x4E93B71C8167L;
                long l5 = l3 ^ 0x67DA9CFB1C61L;
                l = l3 ^ 0x13FCE4E61EA9L;
                Object[] objectArray2 = new Object[2];
                objectArray2[1] = zu;
                objectArray2[0] = l4;
                callSite = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray2, (long)3054338960087062957L, (long)l2);
                CallSite callSite2 = AutoArmor.i("\u00e2", (long)3054688420967552002L, (long)l2);
                try {
                    bl = AutoArmor.i("\u00a5", (Object)((Object)this), arg_0 -> this.lambda$eligibleReplacementPredicate$0((Predicate)((Object)callSite), l5, arg_0), (long)3060908625084101859L, (long)l2).isEmpty();
                    if (callSite2 != false) break block2;
                    if (bl) break block3;
                }
                catch (Pl pl) {
                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)3055201804502925717L, (long)l2);
                }
                bl = true;
                break block2;
            }
            bl = false;
        }
        boolean bl3 = bl;
        return arg_0 -> this.lambda$eligibleReplacementPredicate$1((Predicate)((Object)callSite), bl2, bl3, l, arg_0);
    }

    private Predicate i(Object[] objectArray) {
        Zu zu = (Zu)objectArray[1];
        long l = (Long)objectArray[0];
        long l2 = (l = db ^ l) ^ 0x7E454E05EA50L;
        return pg -> {
            Object object;
            block12: {
                block11: {
                    block13: {
                        Object object2;
                        CallSite callSite;
                        block10: {
                            l2 = db ^ l2;
                            callSite = AutoArmor.i("\u00e2", (long)4707209637900615477L, (long)l2);
                            try {
                                try {
                                    object2 = pg;
                                    if (callSite != false) break block10;
                                    if (!CFi.C((Pg)object2, (Zu)zu)) break block11;
                                }
                                catch (Pl pl) {
                                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)4706667383469566626L, (long)l2);
                                }
                                object2 = AutoArmor.i("\u00a5", (Object)this.ignoreElytra, (long)4708374130085427764L, (long)l2);
                            }
                            catch (Pl pl) {
                                throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)4706667383469566626L, (long)l2);
                            }
                        }
                        try {
                            try {
                                try {
                                    object = (Boolean)object2;
                                    if (callSite != false) break block12;
                                    if (!object) break block13;
                                }
                                catch (Pl pl) {
                                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)4706667383469566626L, (long)l2);
                                }
                                object = AutoArmor.i("\u00a5", (Object)pg, (Object)AutoArmor.i("b", (long)4706286309771231347L, (long)l2), (long)4707291683224019189L, (long)l2);
                                if (callSite != false) break block12;
                            }
                            catch (Pl pl) {
                                throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)4706667383469566626L, (long)l2);
                            }
                            if (object) break block11;
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)4706667383469566626L, (long)l2);
                        }
                    }
                    object = true;
                    break block12;
                }
                object = false;
            }
            return object;
        };
    }

    private boolean U(Object[] objectArray) {
        Pg entity = (Pg) objectArray[1];
        return CFi.A(entity) > this.minimumDurability.f();
    }

    
    private native Zu x(Object[] var1);

    private boolean lambda$eligibleReplacementPredicate$1(Predicate local1_1, boolean local2_2, boolean local3_3, long local4_4, Pg local6_5) {
        block17: {
            block14: {
                block18: {
                    block15: {
                        block13: {
                            local7_6 = (local4_4 = AutoArmor.db ^ local4_4) ^ 86228160883912L;
                            local9_7 = AutoArmor.i("\u00e2", (long)7569478021212690282L, (long)local4_4);
                            try {
                                v0    = local1_1.test(local6_5);
                                if (local9_7 != false) break block13;
                                if (!v0   ) break block14;
                            }
                            catch (Pl v1) {
                                throw AutoArmor.i("\u00e2", (Object)v1, (long)7570022187306894077L, (long)local4_4);
                            }
                            v0    = local2_2;
                        }
                        try {
                            block16: {
                                try {
                                    try {
                                        try {
                                            v2 = local9_7;
                                            if (local4_4 > 0L) {
                                                if (v2 != false) break block15;
                                                if (!v0   ) break block16;
                                            }
                                            {}
                                        }
                                        catch (Pl v3) {
                                            throw AutoArmor.i("\u00e2", (Object)v3, (long)7570022187306894077L, (long)local4_4);
                                        }
                                        v0    = local3_3;
                                        if (local9_7 != false) break block17;
                                    }
                                    catch (Pl v4) {
                                        throw AutoArmor.i("\u00e2", (Object)v4, (long)7570022187306894077L, (long)local4_4);
                                    }
                                    if (!v0   ) break block18;
                                }
                                catch (Pl v5) {
                                    throw AutoArmor.i("\u00e2", (Object)v5, (long)7570022187306894077L, (long)local4_4);
                                }
                            }
                            v6 = new Object[2];
                            v6[1] = local6_5;
                            v6[0] = local7_6;
                            v0    = AutoArmor.i("\u00a5", (Object)this, (Object)v6, (long)7569094437106708879L, (long)local4_4);
                        }
                        catch (Pl v7) {
                            throw AutoArmor.i("\u00e2", (Object)v7, (long)7570022187306894077L, (long)local4_4);
                        }
                    }
                    try {
                        v2 = local9_7;

                        

                        if (v2 != false) break block17;
                        if (!v0   ) break block14;
                    }
                    catch (Pl v8) {
                        throw AutoArmor.i("\u00e2", (Object)v8, (long)7570022187306894077L, (long)local4_4);
                    }
                }
                v0    = true;
                break block17;
            }
            v0    = false;
        }
        return v0   ;
    }

    private boolean lambda$eligibleReplacementPredicate$0(Predicate predicate, long l, C0c c0c) {
        Object object;
        block9: {
            block8: {
                CallSite callSite;
                block7: {
                    long l2 = (l = db ^ l) ^ 0x3A4AF6FB2E00L;
                    callSite = AutoArmor.i("\u00e2", (long)7765170128470034882L, (long)l);
                    try {
                        try {
                            object = predicate.test(AutoArmor.i("\u00a5", (Object)c0c, (long)7771897452065650180L, (long)l));
                            if (callSite == false) break block7;
                            if (object) {
                            }
                            break block8;
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)7766012479072485429L, (long)l);
                        }
                        Object[] objectArray = new Object[2];
                        objectArray[1] = AutoArmor.i("\u00a5", (Object)c0c, (long)7771897452065650180L, (long)l);
                        objectArray[0] = l2;
                        object = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray, (long)7764952806267319111L, (long)l);
                    }
                    catch (Pl pl) {
                        throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)7766012479072485429L, (long)l);
                    }
                }
                try {
                    if (callSite == false) break block9;
                    if (!object) break block8;
                }
                catch (Pl pl) {
                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)7766012479072485429L, (long)l);
                }
                object = true;
                break block9;
            }
            object = false;
        }
        return object;
    }

    private static boolean lambda$findReplacement$2(long l, Predicate predicate, C0c c0c) {
        l = db ^ l;
        return predicate.test(AutoArmor.i("\u00a5", (Object)c0c, (long)-6607775595611670125L, (long)l));
    }

    private boolean lambda$findReplacement$0(Predicate predicate, long l, Pg pg) {
        Object object;
        block8: {
            block7: {
                CallSite callSite;
                block6: {
                    long l2 = (l = db ^ l) ^ 0x563331C5CFDBL;
                    callSite = AutoArmor.i("\u00e2", (long)-8494025874413079431L, (long)l);
                    try {
                        try {
                            object = predicate.test(pg);
                            if (callSite != false) break block6;
                            if (!object) break block7;
                        }
                        catch (Pl pl) {
                            throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-8494625290974977554L, (long)l);
                        }
                        Object[] objectArray = new Object[2];
                        objectArray[1] = pg;
                        objectArray[0] = l2;
                        object = AutoArmor.i("\u00a5", (Object)((Object)this), (Object)objectArray, (long)-8495535926372298084L, (long)l);
                    }
                    catch (Pl pl) {
                        throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-8494625290974977554L, (long)l);
                    }
                }
                try {
                    if (callSite != false) break block8;
                    if (!object) break block7;
                }
                catch (Pl pl) {
                    throw AutoArmor.i("\u00e2", (Object)((Object)pl), (long)-8494625290974977554L, (long)l);
                }
                object = true;
                break block8;
            }
            object = false;
        }
        return object;
    }

    private boolean lambda$findArmorCandidate$0(C0c c0c, Predicate predicate, int n, char c, char c2, int n2) {
        long l = ((long)n << 32 | (long)c << 48 >>> 32 | (long)c2 << 48 >>> 48) ^ db;
        return (boolean)AutoArmor.i("\u00a5", (Object)((Object)this), (Object)c0c, (int)n2, (Object)predicate, (long)3740927271365741561L, (long)l);
    }

    
    private native boolean lambda$completeArmorSwap$0(long var1);

}

 






















