 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;

public class TrapESP extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(TrapESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(TrapESP.class, site, args); }

    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final rR groupOption5;
    private final rR groupOption6;
    private final rR groupOption7;
    private final rR groupOption8;
    private final rR groupOption9;
    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final bN sliderSetting3;
    private final List<Iw> q;
    private final zJ k;
    private final Pw<FN> N;
    private long F;

    public TrapESP() {
        
        super(eu.B("Trap ESP", false, zO.Z));
        this.groupSetting = new bu(this, N9.N( ));
        this.groupOption = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption2 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption3 = new rR(this.groupSetting, N9.N( ));
        this.groupOption4 = new rR(this.groupSetting, N9.N( ));
        this.groupOption5 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption6 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption7 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption8 = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption9 = new rR(this.groupSetting, N9.N( ));
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(100.0).F(6.0);
        this.sliderSetting2 = new bN(this, N9.N( )).N(1.0).j(8.0).B(32.0).F(16.0);
        this.sliderSetting3 = new bN(this, N9.N( )).N(1.0).j(1.0).B(128.0).F(100.0).P(false  );

        
        this.q = new ArrayList<>();
        this.k = new zJ();
        this.N = Pw.c("<decoded:27978>", P_.L, FN::new);

    }

    public void W() {
        super.W();
        this.d(new Object[0]);
    }

    @EventHandler
    public void Q(Yr var1) {
        this.d(new Object[0]);
    }

    @EventHandler
    public void z(Y5 param1) {
        block24: {
            TrapESP ul;
            CallSite callSite;
            long l;
            long l2;
            long l3;
            long l4;
            int n;
            long l5;
            block22: {
                long l6;
                int n2;
                int n3;
                int n4;
                block23: {
                    long l7 = l5 = b ^ 0x70351CDC6660L;
                    long l8 = l7 ^ 0x329FA5F11DC2L;
                    n = (int)(l8 >>> 56);
                    l4 = l8 << 8 >>> 8;
                    long l9 = l7 ^ 0xD752CADA318L;
                    n4 = (int)(l9 >>> 32);
                    n3 = (int)(l9 << 32 >>> 56);
                    n2 = (int)(l9 << 40 >>> 40);
                    l3 = l7 ^ 0x1C1DF3C7C974L;
                    l2 = l7 ^ 0x49819FD5DA8EL;
                    l6 = l7 ^ 0x1D56EFE9A98AL;
                    l = l7 ^ 0x7D7F9B797A95L;
                    callSite = TrapESP.c("O", (long)4083353491404036521L, (long)l5);
                    try {
                        try {
                            ul = this;
                            if (callSite == null) break block22;
                            if (ul.k()) break block23;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                        }
                        this.d(new Object[0]);
                        return;
                    }
                    catch (Pl pl) {
                        throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                    }
                }
                this.k.p(r, this.sliderSetting3.c(), arg_0 -> this.p(l6, arg_0), arg_0 -> this.Q(n4, (byte)n3, n2, arg_0));
                ul = this;
            }
            int n5 = ul.c();
            float f = this.sliderSetting2.O();
            List list = this.k.I();
            Object[] objectArray = new Object[2];
            objectArray[1] = list;
            objectArray[0] = l3;
            List list2 = this.H(objectArray);
            HashSet<Object> hashSet = new HashSet<Object>();
            for (xc xc2 : list2) {
                block32: {
                    Iw iw2;
                    mz mz2;
                    block31: {
                        block27: {
                            xc xc3;
                            block25: {
                                block26: {
                                    try {
                                        try {
                                            try {
                                                if (callSite == null) break block24;
                                                xc3 = xc2;
                                                if (callSite == null) break block25;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                            }
                                            if (xc3.K >= n5) break block26;
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                        }
                                        if (callSite != null) continue;
                                    }
                                    catch (Pl pl) {
                                        throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                    }
                                }
                                xc3 = xc2;
                            }
                            Object[] objectArray2 = new Object[2];
                            objectArray2[1] = l4;
                            objectArray2[0] = (int)((byte)n);
                            mz2 = xc3.y(objectArray2);
                            Iw iw3 = null;
                            double d = f * f;
                            for (Iw iw4 : this.q) {
                                block30: {
                                    double d2;
                                    block29: {
                                        block28: {
                                            try {
                                                try {
                                                    if (callSite == null) break block27;
                                                    if (!hashSet.contains(iw4)) break block28;
                                                }
                                                catch (Pl pl) {
                                                    throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                                }
                                                if (callSite != null) continue;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                            }
                                        }
                                        d2 = iw4.Y.Q(mz2);
                                        try {
                                            if (callSite == null) break block29;
                                            if (!(d2 < d)) break block30;
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                        }
                                        iw3 = iw4;
                                    }
                                    d = d2;
                                }
                                if (callSite != null) continue;
                            }
                            try {
                                try {
                                    iw2 = iw3;
                                    if (callSite == null) break block31;
                                    if (iw2 == null) break block27;
                                }
                                catch (Pl pl) {
                                    throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                                }
                                Object[] objectArray3 = new Object[2];
                                objectArray3[1] = mz2;
                                objectArray3[0] = xc2.K;
                                iw3.z(objectArray3);
                                hashSet.add(iw3);
                                if (callSite != null) break block32;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)4083156512966552988L, (long)l5);
                            }
                        }
                        iw2 = new Iw(this.F++);
                    }
                    Iterator<Iw> iterator = iw2;
                    Object[] objectArray4 = new Object[2];
                    objectArray4[1] = mz2;
                    objectArray4[0] = xc2.K;
                    iterator.z(objectArray4);
                    this.q.add((Iw)iterator);
                    hashSet.add(iterator);
                }
                if (callSite != null) continue;
            }
            this.q.removeIf(iw -> {
                boolean bl;
                block2: {
                    block3: {
                        l = b ^ l;
                        CallSite callSite = TrapESP.c("O", (long)2087376441814892020L, (long)l);
                        try {
                            bl = hashSet.contains(iw);
                            if (callSite == null) break block2;
                            if (bl) break block3;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)2087256502055832001L, (long)l);
                        }
                        bl = true;
                        break block2;
                    }
                    bl = false;
                }
                return bl;
            });
            Object[] objectArray5 = new Object[1];
            objectArray5[0] = l2;
            this.j(objectArray5);
        }
    }

    private void j(Object[] var1) {
        long var2 = (Long)var1[0];
        AY[] var10000 = new AY[0];
        mz var5 = an.L.B().f();
        float var6 = this.sliderSetting.s();
        this.N.f();
        AY[] var4 = var10000;

        for (Iw var8 : this.q) {
            do {
                var10000 = var4;
                mz var9 = var8.Y;
                FN var10 = (FN)this.N.W(var8.l, var9);

                    LA var10001 = var10.f;
                    if (1L < var2) {
                        var10.f.M(Math.round(var5.F(var9)) + "m");
                        if (var10000 == null) {
                            return;
                        }

                        var10.y.M(String.valueOf(var8.Q));
                        var10000 = var4;
                        var10.a.T(Math.min(v_.e(var8.Q, 0.0F, var6), 1.0F));
                        var10001 = var10.X;
                    }

                    var10001.M(Math.round(var9.l) + " " + Math.round(var9.W) + " " + Math.round(var9.T));
                    if (var10000 != null) {
                        break;
                    }

            } while (0L > var2);
            break;
        }

        this.N.L();
    }

    private void d(Object[] var1) {
        this.q.clear();
        this.k.m();
        this.N.A();
    }

    private boolean p(long param1, i9 param3) {
        boolean bl;
        CallSite callSite;
        block53: {
            rR rR2;
            CNM cNM;
            block51: {
                TrapESP ul;
                block49: {
                    block50: {
                        rR rR3;
                        block47: {
                            block45: {
                                i9 i93;
                                block43: {
                                    block44: {
                                        block42: {
                                            l = b ^ l;
                                            callSite = TrapESP.c("O", (long)-3465315433988100373L, (long)l);
                                            try {
                                                i93 = i92;
                                                if (callSite == null) break block42;
                                                if (i93 == null) return false;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                            }
                                            i93 = i92;
                                        }
                                        try {
                                            try {
                                                if (callSite == null) break block43;
                                                if (!i93.m()) break block44;
                                                return false;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                            }
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                        }
                                    }
                                    i93 = i92;
                                }
                                cNM = i93.O();
                                try {
                                    block46: {
                                        try {
                                            try {
                                                try {
                                                    rR3 = this.groupOption2;
                                                    if (1L >= l || callSite == null) break block45;
                                                    if (!rR3.P()) break block46;
                                                }
                                                catch (Pl pl) {
                                                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                                }
                                                bl = ia.N().w().X(cNM, CPl.t);
                                                if (callSite == null) return bl;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                            }
                                            if (bl) return true;
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                        }
                                    }
                                    rR3 = this.groupOption3;
                                    if (7883446029645332916L <= l || callSite == null) break block47;
                                }
                                catch (Pl pl) {
                                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                }
                            }
                            try {
                                try {
                                    block48: {
                                        try {
                                            try {
                                                bl = rR3.P();
                                                if (0L < l) {
                                                    if (!bl) break block48;
                                                    bl = ia.N().w().X(cNM, CPl.lv);
                                                }
                                                if (callSite == null) return bl;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                            }
                                            if (bl) return true;
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                        }
                                    }
                                    ul = this;
                                    if (0L > l || callSite == null) break block49;
                                }
                                catch (Pl pl) {
                                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                }
                                rR3 = ul.n;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                            }
                        }
                        try {
                            try {
                                bl = rR3.P();
                                if (0L <= l) {
                                    if (!bl) break block50;
                                    bl = ia.N().w().X(cNM, CPl.j);
                                }
                                if (callSite == null) return bl;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                            }
                            if (bl) return true;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                        }
                    }
                    ul = this;
                }
                try {
                    block52: {
                        try {
                            try {
                                try {
                                    rR2 = ul.G;
                                    if (0L > l || callSite == null) break block51;
                                    if (!rR2.P()) break block52;
                                }
                                catch (Pl pl) {
                                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                                }
                                bl = ia.N().w().X(cNM, CPl.lJ);
                                if (callSite == null) return bl;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                            }
                            if (bl) return true;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                        }
                    }
                    rR2 = this.groupOption9;
                }
                catch (Pl pl) {
                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                }
            }
            try {
                try {
                    bl = rR2.P();
                    if (0L >= l || callSite == null) break block53;
                    if (!bl) return false;
                }
                catch (Pl pl) {
                    throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
                }
                bl = ia.N().w().X(cNM, CPl.lA);
            }
            catch (Pl pl) {
                throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
            }
        }
        try {
            if (callSite == null) return bl;
            if (!bl) return false;
            return true;
        }
        catch (Pl pl) {
            throw TrapESP.c("O", (Object)((Object)pl), (long)-3465506084864042274L, (long)l);
        }
    }

    private boolean Q(int param1, byte param2, int param3, SI param4) {
        rR rR2;
        long l;
        block34: {
            boolean bl;
            TrapESP ul;
            CallSite callSite;
            block32: {
                block30: {
                    block31: {
                        SI sI2;
                        block29: {
                            l = ((long)n << 32 | (long)by << 56 >>> 32 | (long)n2 << 40 >>> 40) ^ b;
                            callSite = TrapESP.c("O", (long)-4216871343935593351L, (long)l);
                            try {
                                sI2 = sI;
                                if (callSite == null) break block29;
                                if (sI2 == null) return false;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                            }
                            sI2 = sI;
                        }
                        try {
                            if (sI2 == an.L.B()) {
                                return false;
                            }
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                        }
                        try {
                            try {
                                try {
                                    ul = this;
                                    if (by < 0 || callSite == null) break block30;
                                    if (!ul.o.P()) break block31;
                                }
                                catch (Pl pl) {
                                    throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                                }
                                bl = sI.Q(Hn.v);
                                if (callSite == null) return bl;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                            }
                            if (bl) return true;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                        }
                    }
                    ul = this;
                }
                try {
                    block33: {
                        try {
                            try {
                                if (callSite == null) break block32;
                                if (!ul.L.P()) break block33;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                            }
                            if (sI.c() == li.b) return true;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                        }
                    }
                    ul = this;
                }
                catch (Pl pl) {
                    throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                }
            }
            try {
                block35: {
                    try {
                        try {
                            try {
                                rR2 = ul.f;
                                if (n2 <= 0 || callSite == null) break block34;
                                if (!rR2.P()) break block35;
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                            }
                            bl = sI.Q(Hn.n);
                            if (callSite == null) return bl;
                        }
                        catch (Pl pl) {
                            throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                        }
                        if (bl) return true;
                    }
                    catch (Pl pl) {
                        throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
                    }
                }
                rR2 = this.groupOption8;
            }
            catch (Pl pl) {
                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
            }
        }
        try {
            try {
                if (!rR2.P()) return false;
                if (sI.c() != li.g) return false;
                return true;
            }
            catch (Pl pl) {
                throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
            }
        }
        catch (Pl pl) {
            throw TrapESP.c("O", (Object)((Object)pl), (long)-4217026556960354228L, (long)l);
        }
    }

    private List H(Object[] param1) {
        ArrayList<xc> arrayList;
        block11: {
            long l = (Long)objectArray[0];
            long l2 = (l = b ^ l) ^ 0x767018D78A7EL;
            int n = (int)(l2 >>> 56);
            long l3 = l2 << 8 >>> 8;
            float f = this.sliderSetting2.O();
            ArrayList<xc> arrayList2 = new ArrayList<xc>();
            CallSite callSite = TrapESP.c("O", (long)-5830269592565740011L, (long)l);
            for (mz mz2 : (List)objectArray[1]) {
                CallSite callSite2;
                block17: {
                    block18: {
                        xc xc2;
                        xc xc3;
                        block15: {
                            xc xc4;
                            block12: {
                                xc4 = null;
                                double d = f * f;
                                arrayList = arrayList2;
                                if (callSite == null) break block11;
                                xc3 = arrayList.iterator();
                                while (xc3.hasNext()) {
                                    block14: {
                                        double d2;
                                        block13: {
                                            xc xc5;
                                            xc2 = xc5 = (xc)xc3.next();
                                            if (l < 1L || callSite == null) break block12;
                                            Object[] objectArray2 = new Object[2];
                                            objectArray2[1] = l3;
                                            objectArray2[0] = (int)((byte)n);
                                            d2 = xc2.y(objectArray2).Q(mz2);
                                            try {
                                                if (callSite == null) break block13;
                                                if (!(d2 < d)) break block14;
                                            }
                                            catch (Pl pl) {
                                                throw TrapESP.c("O", (Object)((Object)pl), (long)-5830457443257730528L, (long)l);
                                            }
                                            xc4 = xc5;
                                        }
                                        d = d2;
                                    }
                                    if (callSite != null) continue;
                                }
                                if (l < 1L) break block18;
                                xc2 = xc4;
                            }
                            try {
                                block16: {
                                    try {
                                        try {
                                            if (callSite == null) break block15;
                                            if (xc2 == null) break block16;
                                        }
                                        catch (Pl pl) {
                                            throw TrapESP.c("O", (Object)((Object)pl), (long)-5830457443257730528L, (long)l);
                                        }
                                        xc4.i(new Object[]{mz2});
                                        callSite2 = callSite;
                                        if (0L > l) break block17;
                                        if (callSite2 != null) break block18;
                                    }
                                    catch (Pl pl) {
                                        throw TrapESP.c("O", (Object)((Object)pl), (long)-5830457443257730528L, (long)l);
                                    }
                                }
                                xc2 = new xc();
                            }
                            catch (Pl pl) {
                                throw TrapESP.c("O", (Object)((Object)pl), (long)-5830457443257730528L, (long)l);
                            }
                        }
                        xc3 = xc2;
                        xc3.i(new Object[]{mz2});
                        arrayList2.add(xc3);
                    }
                    callSite2 = callSite;
                }
                if (callSite2 != null) continue;
            }
            arrayList = arrayList2;
        }
        return arrayList;
    }

}

 




