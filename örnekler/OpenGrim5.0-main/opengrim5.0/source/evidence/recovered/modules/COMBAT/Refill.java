 










package recovered.modules.combat;

import java.util.List;
import java.util.function.Predicate;

public class Refill extends h5 {
    
    private final bZ setting1;
    private final ri setting2;
    private final ri setting3;

    
    private bD<RC> sV;

    public Refill() {
        super(eu.B(168, false, zO.c), true);
        this.setting1 = new bZ(this, "");
        this.setting2 = new ri(this.setting1, "");
        this.setting3 = new ri(this.setting1, "");
    }

    @EventHandler
    
    public native void N(Y5 var1);

    
    private native void W(long var1, IR var3);

    private id C(Object[] param1) {
        int n = (Integer)objectArray[0];
        long l = (Long)objectArray[1];
        long l2 = ((long)n << 48 | l << 16 >>> 16) ^ db;
        long l3 = l2 ^ 0x465D1B7694BEL;
        CallSite callSite = Refill.i("K", this.sV, (long)5327654720230793622L, (long)l2);
        int n2 = 0;
        CallSite callSite2 = Refill.i("g", (long)5326486112301194382L, (long)l2);
        while (n2 < Refill.d("t", (int)10638, (long)(0x7C6FA7B8EFE54DA0L ^ l2))) {
            CallSite callSite3;
            block5: {
                block6: {
                    block7: {
                        Object[] objectArray2 = new Object[3];
                        objectArray2[2] = n2;
                        objectArray2[1] = callSite;
                        objectArray2[0] = l3;
                        CallSite callSite4 = Refill.i("K", (Object)((Object)this), (Object)objectArray2, (long)5326292903126549433L, (long)l2);
                        try {
                            try {
                                callSite3 = callSite2;
                                if (0L >= l) break block5;
                                if (callSite3 == false) break block6;
                                if (callSite4 == null) break block7;
                            }
                            catch (Pl pl) {
                                throw Refill.i("g", (Object)((Object)pl), (long)5327138188629574118L, (long)l2);
                            }
                            return callSite4;
                        }
                        catch (Pl pl) {
                            throw Refill.i("g", (Object)((Object)pl), (long)5327138188629574118L, (long)l2);
                        }
                    }
                    ++n2;
                }
                callSite3 = callSite2;
            }
            if (callSite3 != false) continue;
        }
        return null;
    }

    private id s(Object[] param1) {
        long l = (Long)objectArray[0];
        int n = (Integer)objectArray[2];
        long l2 = (l = db ^ l) ^ 0x2BC6B1DAA9BAL;
        CallSite callSite = Refill.i("K", (Object)Refill.i("K", (Object)Refill.i("K", (Object)Refill.i("C", (long)7584510296600940517L, (long)l), (long)7585768803423427845L, (long)l), (long)7584817195777502470L, (long)l), (int)n, (long)7590952360173820572L, (long)l);
        Iterator iterator = ((List)objectArray[1]).iterator();
        CallSite callSite2 = Refill.i("g", (long)7586084758341224084L, (long)l);
        block18: while (true) {
            Object object = iterator.hasNext();
            while (object) {
                Object object2;
                RC rC;
                block25: {
                    block26: {
                        block23: {
                            block24: {
                                RC rC2;
                                block21: {
                                    block22: {
                                        rC = (RC)iterator.next();
                                        try {
                                            try {
                                                rC2 = rC;
                                                if (0L >= l || callSite2 != false) break block21;
                                                if (Refill.i("K", (Object)rC2.s(), (long)7585959143299442933L, (long)l).contains(n)) break block22;
                                            }
                                            catch (Pl pl) {
                                                throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                            }
                                            object = callSite2;
                                            if (5427850331263757989L <= l) continue;
                                            if (!object) continue block18;
                                        }
                                        catch (Pl pl) {
                                            throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                        }
                                    }
                                    rC2 = rC;
                                }
                                try {
                                    try {
                                        object2 = Refill.i("K", (Object)rC2, (Object)callSite, (long)7585207467433333695L, (long)l);
                                        if (0L > l || callSite2 != false) break block23;
                                        if (object2 == false) break block24;
                                    }
                                    catch (Pl pl) {
                                        throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                    }
                                    return null;
                                }
                                catch (Pl pl) {
                                    throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                }
                            }
                            object2 = Refill.i("K", (Object)callSite, (long)7586203789560626608L, (long)l);
                        }
                        try {
                            try {
                                try {
                                    try {
                                        if (callSite2 != false) break block25;
                                        if (object2 != false) break block26;
                                    }
                                    catch (Pl pl) {
                                        throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                    }
                                    object2 = (Boolean)((Object)Refill.i("K", (Object)rC.Q(), (long)7584919382157506410L, (long)l));
                                    if (l <= 1L || callSite2 != false) break block25;
                                }
                                catch (Pl pl) {
                                    throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                                }
                                if (object2 != false) break block26;
                            }
                            catch (Pl pl) {
                                throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                            }
                            object = callSite2;
                            if (0L >= l) continue;
                            if (!object) continue block18;
                        }
                        catch (Pl pl) {
                            throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                        }
                    }
                    Object[] objectArray2 = new Object[2];
                    objectArray2[1] = rC;
                    objectArray2[0] = l2;
                    object2 = Refill.i("K", (Object)((Object)this), (Object)objectArray2, (long)7585012962467007413L, (long)l).isEmpty();
                }
                try {
                    if (object2 == false) {
                        return new id(rC, n);
                    }
                }
                catch (Pl pl) {
                    throw Refill.i("g", (Object)((Object)pl), (long)7585390330199286095L, (long)l);
                }
                if (callSite2 == false) continue block18;
            }
            if (l > 0L) break;
        }
        return null;
    }

    
    private native yW S(Object[] var1);

    private List C(Object[] var1) {
        RC rC = (RC)objectArray[1];
        long l = (Long)objectArray[0];
        long l2 = (l = db ^ l) ^ 0x6ECD7ADC3FFBL;
        return Refill.i("K", (Object)((Object)this), c0c -> {
            l2 = db ^ l2;
            return (boolean)Refill.i("K", (Object)rC, (Object)Refill.i("K", (Object)c0c, (long)-64757244831665505L, (long)l2), (long)-70554513609095682L, (long)l2);
        }, (long)8424050876061316676L, (long)l);
    }

    
    private native C0c j(Object[] var1);

    
    private native boolean f(Object[] var1);

    
    private void Y(Object[] arg0) {
    if (this != 0) {
    this.i();
    this.B();
    }
    }

}

 































