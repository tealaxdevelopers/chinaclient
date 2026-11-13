 










package recovered.modules.combat;

import java.util.List;

public class PearlChaser extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(PearlChaser.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(PearlChaser.class, site, args); }

    
    private final bN minimalHealthToThrow; 
    private final AQ ignoreFriends; 

    
    private aZ h;
    private aZ b;
    private wX D;
    private int V;
    private int q;
    private TU l;
    private int s;
    private boolean n;
    private int U;

    public PearlChaser() {
        super(eu.B(145, false, zO.c));
        this.minimalHealthToThrow = new bN(this, "Minimal Health To Throw"); 
        this.ignoreFriends = new AQ(this, "Ignore Friends");
    }

    @EventHandler
    
    public native void G(Y4 var1);

    @EventHandler
    
    public native void B(Y5 var1);

    
    private native void n(Object[] var1);

    
    private native boolean J(Object[] var1);

    
    private native void j(Object[] var1);

    
    private native void T(Object[] var1);

    private void X(Object[] objectArray) {
        block8: {
            C01 c01;
            CallSite callSite;
            long l;
            block6: {
                C01 c012;
                block7: {
                    l = (Long)objectArray[0];
                    l = a ^ l;
                    CallSite callSite2 = PearlChaser.c("$", (long)5689326464475458957L, (long)l);
                    c012 = (C01)PearlChaser.c("\u00f1", (Object)callSite2, (Object)PearlChaser.c("\u00f2", (long)5690272525726782915L, (long)l), (long)5692210609973449306L, (long)l);
                    callSite = PearlChaser.c("$", (long)5688238947740902971L, (long)l);
                    try {
                        c01 = c012;
                        if (callSite != false) break block6;
                        if (c01 != null) break block7;
                    }
                    catch (Pl pl) {
                        throw PearlChaser.c("$", (Object)((Object)pl), (long)5691080101006366434L, (long)l);
                    }
                    return;
                }
                c01 = c012;
            }
            CallSite callSite3 = PearlChaser.c("\u00f1", (Object)c01, (long)5688680731123924575L, (long)l);
            try {
                boolean bl;
                try {
                    bl = PearlChaser.c("$", (long)5692461529586895094L, (long)l).W(CFG.Q((Object)((Object)this), (int)callSite3).w(true).d());
                    if (callSite != false || !bl) break block8;
                }
                catch (Pl pl) {
                    throw PearlChaser.c("$", (Object)((Object)pl), (long)5691080101006366434L, (long)l);
                }
                bl = PearlChaser.c("$", (long)5688803939061735267L, (long)l).W(Lf.A);
            }
            catch (Pl pl) {
                throw PearlChaser.c("$", (Object)((Object)pl), (long)5691080101006366434L, (long)l);
            }
        }
    }

    private wX m(Object[] objectArray) {
        CallSite callSite;
        CallSite callSite2;
        long l;
        block9: {
            l = (Long)objectArray[1];
            ff ff2 = (ff)objectArray[0];
            long l2 = (l = a ^ l) ^ 0x34C3344C7DA3L;
            CallSite callSite3 = PearlChaser.c("$", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("$", (Object)ff2, (long)4233919108392382615L, (long)l), (Object)PearlChaser.c("\u00f2", (long)4246714288820036087L, (long)l), (long)4239323659245013099L, (long)l), (Object)PearlChaser.c("\u00f1", (Object)ff2, (long)4238013484101706071L, (long)l), (long)4246781336222697196L, (long)l), (Object)PearlChaser.c("\u00f2", (long)4242306195788097764L, (long)l), (long)4241577762244644018L, (long)l), (double)-65.0, (long)4239689603509910363L, (long)l), (long)4238197940022538247L, (long)l);
            callSite2 = PearlChaser.c("$", (long)4241262198275314192L, (long)l);
            try {
                Object[] objectArray2 = new Object[3];
                objectArray2[2] = l2;
                objectArray2[1] = false;
                objectArray2[0] = PearlChaser.c("\u00f1", (Object)callSite3, (long)4233478427739435699L, (long)l);
                if (PearlChaser.c("\u00f1", (Object)((Object)this), (Object)objectArray2, (long)4233801569167311978L, (long)l) != false) {
                    return null;
                }
            }
            catch (Pl pl) {
                throw PearlChaser.c("$", (Object)((Object)pl), (long)4238332980828447433L, (long)l);
            }
            CallSite callSite4 = PearlChaser.c("\u00f1", (Object)callSite3, (long)4240140980974795006L, (long)l);
            try {
                try {
                    callSite = callSite4;
                    if (callSite2 != false) break block9;
                    if (!(callSite instanceof lz)) return null;
                }
                catch (Pl pl) {
                    throw PearlChaser.c("$", (Object)((Object)pl), (long)4238332980828447433L, (long)l);
                }
                callSite = callSite4;
            }
            catch (Pl pl) {
                throw PearlChaser.c("$", (Object)((Object)pl), (long)4238332980828447433L, (long)l);
            }
        }
        lz lz2 = (lz)callSite;
        try {
            if (callSite2 == false) return PearlChaser.c("\u00f1", (Object)lz2, (long)4239002615420158031L, (long)l);
            return null;
        }
        catch (Pl pl) {
            throw PearlChaser.c("$", (Object)((Object)pl), (long)4238332980828447433L, (long)l);
        }
    }

    
    private native double U(Object[] var1);

    
    private native float R(Object[] var1);

    private wX q(Object[] objectArray) {
        CallSite callSite;
        CallSite callSite2;
        long l;
        block19: {
            CallSite callSite3;
            CallSite callSite4;
            mz mz2;
            long l2;
            block17: {
                block18: {
                    PearlChaser ht2;
                    block15: {
                        block16: {
                            l = (Long)objectArray[0];
                            l2 = (l = a ^ l) ^ 0x65DC07D4023AL;
                            callSite2 = PearlChaser.c("$", (long)4990629972106549356L, (long)l);
                            try {
                                try {
                                    ht2 = this;
                                    if (callSite2 == false) break block15;
                                    if (!Float.isNaN((float)PearlChaser.c("\u00f1", (Object)ht2.l, (long)4991529939420522502L, (long)l))) break block16;
                                    return null;
                                }
                                catch (Pl pl) {
                                    throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
                                }
                            }
                            catch (Pl pl) {
                                throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
                            }
                        }
                        ht2 = this;
                    }
                    float f = (float)Math.toRadians((double)PearlChaser.c("\u00f1", (Object)ht2.l, (long)4993694388704591624L, (long)l));
                    float f2 = (float)Math.toRadians((double)PearlChaser.c("\u00f1", (Object)this.l, (long)4991529939420522502L, (long)l));
                    mz2 = new mz((double)(PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (long)4990927280290963450L, (long)l) - Math.cos(f) * (double)0.16f), (double)(PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (long)4992680441866494501L, (long)l) + (double)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (long)4993102024226171812L, (long)l), (long)4990878233354147066L, (long)l) - 0.1000000014901161), (double)(PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (long)4993268168660476488L, (long)l) - Math.sin(f) * (double)0.16f));
                    callSite4 = PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)new mz(-Math.sin(f) * Math.cos(f2) * (double)0.4f, -Math.sin(f2) * (double)0.4f, Math.cos(f) * Math.cos(f2) * (double)0.4f), (long)4996978548771245277L, (long)l), (double)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)5005202580577050222L, (long)l), (long)4992283803758976577L, (long)l), (long)4992827797181915663L, (long)l);
                    try {
                        callSite3 = PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l);
                        if (callSite2 == false) break block17;
                        if (PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)callSite3, (long)4990578586235413627L, (long)l), (long)5005325452563257653L, (long)l) != false) break block18;
                    }
                    catch (Pl pl) {
                        throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
                    }
                    callSite4 = PearlChaser.c("\u00f1", (Object)callSite4, (double)0.0, (double)PearlChaser.c("i", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (long)4991441211020420531L, (long)l), (long)4991158017201336258L, (long)l), (double)0.0, (long)4993179565635672536L, (long)l);
                }
                callSite3 = PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l);
            }
            CallSite callSite5 = PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("$", (Object)PearlChaser.c("\u00f1", (Object)callSite3, (long)4994392755368666711L, (long)l), (Object)PearlChaser.c("\u00f1", (Object)PearlChaser.c("\u00f2", (long)4994071690527328679L, (long)l), (long)4990578586235413627L, (long)l), (Object)mz2, (Object)callSite4, (long)4992440684326532358L, (long)l), (Object)PearlChaser.c("\u00f2", (long)5005202580577050222L, (long)l), (long)4993449061566461938L, (long)l), (Object)PearlChaser.c("\u00f2", (long)4991925851571033981L, (long)l), (long)4991199633642468139L, (long)l), (double)-65.0, (long)4994270041978930370L, (long)l);
            CallSite callSite6 = PearlChaser.c("$", (Object)callSite5, (long)4992323258004901790L, (long)l);
            try {
                Object[] objectArray2 = new Object[3];
                objectArray2[2] = l2;
                objectArray2[1] = true;
                objectArray2[0] = PearlChaser.c("\u00f1", (Object)callSite6, (long)4997033147274644778L, (long)l);
                if (PearlChaser.c("\u00f1", (Object)((Object)this), (Object)objectArray2, (long)4996793295732341747L, (long)l) != false) {
                    return null;
                }
            }
            catch (Pl pl) {
                throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
            }
            CallSite callSite7 = PearlChaser.c("\u00f1", (Object)callSite6, (long)4990358780728067943L, (long)l);
            try {
                try {
                    callSite = callSite7;
                    if (callSite2 == false) break block19;
                    if (!(callSite instanceof lz)) return null;
                }
                catch (Pl pl) {
                    throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
                }
                callSite = callSite7;
            }
            catch (Pl pl) {
                throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
            }
        }
        lz lz2 = (lz)callSite;
        try {
            if (callSite2 != false) return PearlChaser.c("\u00f1", (Object)lz2, (long)4992987254986801110L, (long)l);
            return null;
        }
        catch (Pl pl) {
            throw PearlChaser.c("$", (Object)((Object)pl), (long)4992456227041729872L, (long)l);
        }
    }

    private boolean X(Object[] objectArray) {
        boolean bl = (Boolean)objectArray[1];
        long l = (Long)objectArray[2];
        List list = (List)objectArray[0];
        long l2 = (l = a ^ l) ^ 0x574CB7ABDE93L;
        int n = 1;
        float f = 0.3f;
        CallSite callSite = PearlChaser.c("$", (long)2855815706094800746L, (long)l);
        for (int i = n; i < list.size(); ++i) {
            boolean bl2;
            block7: {
                boolean bl3;
                eC eC2;
                W5 w5;
                block5: {
                    block6: {
                        mz mz2 = (mz)list.get(i);
                        w5 = new W5((double)(PearlChaser.c("i", (Object)mz2, (long)2859060978068469745L, (long)l) - (double)f), (double)(PearlChaser.c("i", (Object)mz2, (long)2857374414323158305L, (long)l) - (double)f), (double)(PearlChaser.c("i", (Object)mz2, (long)2856694535825171467L, (long)l) - (double)f), (double)(PearlChaser.c("i", (Object)mz2, (long)2859060978068469745L, (long)l) + (double)f), (double)(PearlChaser.c("i", (Object)mz2, (long)2857374414323158305L, (long)l) + (double)f), (double)(PearlChaser.c("i", (Object)mz2, (long)2856694535825171467L, (long)l) + 0.2));
                        try {
                            eC2 = eC.b(SI.class);
                            bl3 = bl;
                            if (callSite != false) break block5;
                            if (bl3) break block6;
                        }
                        catch (Pl pl) {
                            throw PearlChaser.c("$", (Object)((Object)pl), (long)2858533821025304499L, (long)l);
                        }
                        bl3 = true;
                        break block5;
                    }
                    bl3 = false;
                }
                try {
                    bl2 = eC2.c(bl3).T(w5).O(sI -> {
                        boolean bl;
                        block8: {
                            block7: {
                                CallSite callSite;
                                block6: {
                                    l2 = a ^ l2;
                                    CallSite callSite2 = PearlChaser.c("$", (long)-7355656837272976187L, (long)l2);
                                    try {
                                        try {
                                            callSite = PearlChaser.c("\u00f1", (Object)sI, (long)-7356341102363623414L, (long)l2);
                                            if (callSite2 == false) break block6;
                                            if (callSite == PearlChaser.c("\u00f2", (long)-7354149888661126512L, (long)l2)) break block7;
                                        }
                                        catch (Pl pl) {
                                            throw PearlChaser.c("$", (Object)((Object)pl), (long)-7358328820761525767L, (long)l2);
                                        }
                                        callSite = PearlChaser.c("\u00f1", (Object)sI, (long)-7356341102363623414L, (long)l2);
                                    }
                                    catch (Pl pl) {
                                        throw PearlChaser.c("$", (Object)((Object)pl), (long)-7358328820761525767L, (long)l2);
                                    }
                                }
                                try {
                                    if (callSite == PearlChaser.c("\u00f2", (long)-7355876786112593224L, (long)l2)) break block7;
                                    bl = true;
                                    break block8;
                                }
                                catch (Pl pl) {
                                    throw PearlChaser.c("$", (Object)((Object)pl), (long)-7358328820761525767L, (long)l2);
                                }
                            }
                            bl = false;
                        }
                        return bl;
                    }).x();
                    if (callSite != false) break block7;
                    if (!bl2) continue;
                }
                catch (Pl pl) {
                    throw PearlChaser.c("$", (Object)((Object)pl), (long)2858533821025304499L, (long)l);
                }
                bl2 = true;
            }
            return bl2;
        }
        return false;
    }

}

 


































