 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;

public class SoundESP extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(SoundESP.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(SoundESP.class, site, args); }

    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final bN sliderSetting3;
    private final List<j5> q;
    private final Pw<Ld> r;
    private long s;

    public SoundESP() {
        
        super(eu.B("Sound ESP", false, zO.Z));
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(15.0).F(8.0).P(false  );
        this.sliderSetting2 = new bN(this, N9.N( )).N(1.0).j(1.0).B(100.0).F(10.0);
        this.sliderSetting3 = new bN(this, N9.N( )).N(1.0).j(1.0).B(128.0).F(32.0).P(false  );

        
        this.q = new ArrayList<>();
        this.r = Pw.U("<decoded:31571>");
    }

    public void W() {
        super.W();
        this.q.clear();
        this.r.A();
    }

    @EventHandler
    public void Z(YI param1) {
        block7: {
            mz mz2;
            Iz iz;
            long l;
            block8: {
                long l2 = a ^ 0x6598416BA272L;
                l = l2 ^ 0x7CC896364E5AL;
                CallSite callSite = SoundESP.c("k", (long)3925118867202114429L, (long)l2);
                try {
                    if (!this.k()) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw SoundESP.c("k", (Object)((Object)pl), (long)3924897703270339297L, (long)l2);
                }
                iz = yI.i();
                mz2 = iz.hl();
                double d = an.L.B().f().F(mz2);
                try {
                    try {
                        if (callSite == null) break block7;
                        if (!(d > (double)this.sliderSetting3.O())) break block8;
                    }
                    catch (Pl pl) {
                        throw SoundESP.c("k", (Object)((Object)pl), (long)3924897703270339297L, (long)l2);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw SoundESP.c("k", (Object)((Object)pl), (long)3924897703270339297L, (long)l2);
                }
            }
            Object[] objectArray = new Object[2];
            objectArray[1] = iz;
            objectArray[0] = l;
            this.q.add(new j5(this.s++, SoundESP.f(objectArray), mz2, System.currentTimeMillis()));
        }
    }

    @EventHandler
    public void P(Y5 param1) {
        SoundESP u8;
        block16: {
            CallSite callSite;
            long l;
            block14: {
                block15: {
                    SoundESP u82;
                    int n;
                    int n2;
                    int n3;
                    block12: {
                        block13: {
                            l = a ^ 0x1531EABB4DD5L;
                            long l2 = l ^ 0x53317B9D64CCL;
                            n3 = (int)(l2 >>> 32);
                            n2 = (int)(l2 << 32 >>> 48);
                            n = (int)(l2 << 48 >>> 48);
                            callSite = SoundESP.c("k", (long)-2747298603086844710L, (long)l);
                            try {
                                try {
                                    u82 = this;
                                    if (callSite == null) break block12;
                                    if (u82.k()) break block13;
                                }
                                catch (Pl pl) {
                                    throw SoundESP.c("k", (Object)((Object)pl), (long)-2747344193126122170L, (long)l);
                                }
                                this.q.clear();
                                this.r.A();
                                return;
                            }
                            catch (Pl pl) {
                                throw SoundESP.c("k", (Object)((Object)pl), (long)-2747344193126122170L, (long)l);
                            }
                        }
                        u82 = this;
                    }
                    long l3 = (long)u82.j.c() * SoundESP.l;
                    long l4 = System.currentTimeMillis();
                    this.q.removeIf(j52 -> {
                        long l3;
                        block2: {
                            block3: {
                                long l4 = ((long)n3 << 32 | (long)n2 << 48 >>> 32 | (long)n << 48 >>> 48) ^ a;
                                CallSite callSite = SoundESP.c("k", (long)2961368749998742557L, (long)l4);
                                try {
                                    long l5 = l4 - j52.wy() - l3;
                                    l3 = l5 == 0L ? 0 : (l5 < 0L ? -1 : 1);
                                    if (callSite == null) break block2;
                                    if (l3 <= 0) break block3;
                                }
                                catch (Pl pl) {
                                    throw SoundESP.c("k", (Object)((Object)pl), (long)2961185246495034753L, (long)l4);
                                }
                                l3 = 1;
                                break block2;
                            }
                            l3 = 0;
                        }
                        return (boolean)l3;
                    });
                    int n4 = this.q.size() - this.sliderSetting2.c();
                    try {
                        try {
                            if (callSite == null) break block14;
                            if (n4 <= 0) break block15;
                        }
                        catch (Pl pl) {
                            throw SoundESP.c("k", (Object)((Object)pl), (long)-2747344193126122170L, (long)l);
                        }
                        this.q.subList(0, n4).clear();
                    }
                    catch (Pl pl) {
                        throw SoundESP.c("k", (Object)((Object)pl), (long)-2747344193126122170L, (long)l);
                    }
                }
                this.r.f();
            }
            for (j5 j53 : this.q) {
                try {
                    u8 = this;
                    if (callSite != null) {
                        ((Ld)u8.r.W(j53.wm(), j53.aW())).w(j53.U3());
                        if (callSite != null) continue;
                        break;
                    }
                    break block16;
                }
                catch (Pl pl) {
                    throw SoundESP.c("k", (Object)((Object)pl), (long)-2747344193126122170L, (long)l);
                }
            }
            u8 = this;
        }
        u8.r.L();
    }

    private static String f(Object[] var0) {
        long var2 = (Long)var0[0];
        return v_.F(
            ((Iz)var0[1])
                .kF()
                .E()
                .replace(0  , 0  )
                .replace(0  , 0  )
        );
    }

}

 




