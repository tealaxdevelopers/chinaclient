 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class FireworkSpots extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(FireworkSpots.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(FireworkSpots.class, site, args); }

    private final bN sliderSetting;
    private final bN sliderSetting2;
    private final List<KE> L;
    private final Pw<Ld> r;
    private long k;
    @Nullable
    private mt D;

    public FireworkSpots() {
        
        super(eu.B("Firework Spots", false, zO.Z));
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(15.0).F(8.0).P(false  );
        this.sliderSetting2 = new bN(this, N9.N( )).N(1.0).j(1.0).B(100.0).F(10.0);

        
        this.L = new ArrayList<>();
        this.r = Pw.U("<decoded:32423>");
    }

    public void W() {
        super.W();
        this.L.clear();
        this.r.A();
    }

    @EventHandler
    public void z(Y5 param1) {
        FireworkSpots up2;
        block13: {
            FireworkSpots up3;
            CallSite callSite;
            long l;
            int n;
            int n2;
            int n3;
            long l2;
            block11: {
                block12: {
                    long l3 = l2 = a ^ 0x655481C2005AL;
                    long l4 = l3 ^ 0x396A66F57CDDL;
                    n3 = (int)(l4 >>> 32);
                    n2 = (int)(l4 << 32 >>> 48);
                    n = (int)(l4 << 48 >>> 48);
                    l = l3 ^ 0x46304AFA6D7EL;
                    callSite = FireworkSpots.c("E", (long)5750785946457714624L, (long)l2);
                    try {
                        try {
                            up3 = this;
                            if (callSite != null) break block11;
                            if (up3.k()) break block12;
                        }
                        catch (Pl pl) {
                            throw FireworkSpots.c("E", (Object)((Object)pl), (long)5750586373909021631L, (long)l2);
                        }
                        this.L.clear();
                        this.r.A();
                        return;
                    }
                    catch (Pl pl) {
                        throw FireworkSpots.c("E", (Object)((Object)pl), (long)5750586373909021631L, (long)l2);
                    }
                }
                up3 = this;
            }
            long l5 = (long)up3.c.c() * FireworkSpots.n;
            long l6 = System.currentTimeMillis();
            this.L.removeIf(arg_0 -> FireworkSpots.lambda$onTick$0(n3, l6, (char)n2, l5, (char)n, arg_0));
            int n4 = this.L.size() - this.sliderSetting2.c();
            try {
                if (n4 > 0) {
                    this.L.subList(0, n4).clear();
                }
            }
            catch (Pl pl) {
                throw FireworkSpots.c("E", (Object)((Object)pl), (long)5750586373909021631L, (long)l2);
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l;
            mt mt2 = this.o(objectArray);
            this.r.f();
            for (KE kE : this.L) {
                try {
                    up2 = this;
                    if (callSite == null) {
                        ((Ld)up2.r.W(kE.IH(), kE.os())).m(mt2);
                        if (callSite == null) continue;
                        break;
                    }
                    break block13;
                }
                catch (Pl pl) {
                    throw FireworkSpots.c("E", (Object)((Object)pl), (long)5750586373909021631L, (long)l2);
                }
            }
            up2 = this;
        }
        up2.r.L();
    }

    @EventHandler
    public void O(JC param1) {
        block8: {
            SI sI;
            long l;
            block7: {
                l = a ^ 0x74E3B9253619L;
                SI sI2 = jC.x();
                CallSite callSite = FireworkSpots.c("E", (long)8758926154771765635L, (long)l);
                try {
                    try {
                        sI = sI2;
                        if (callSite != null) break block7;
                        if (!(sI instanceof ff)) break block8;
                    }
                    catch (Pl pl) {
                        throw FireworkSpots.c("E", (Object)((Object)pl), (long)8758725440596325884L, (long)l);
                    }
                    sI = sI2;
                }
                catch (Pl pl) {
                    throw FireworkSpots.c("E", (Object)((Object)pl), (long)8758725440596325884L, (long)l);
                }
            }
            ff ff2 = (ff)sI;
            try {
                if (ff2.c() == li.v) {
                    this.L.add(new KE(this.k++, ff2.f(), System.currentTimeMillis()));
                }
            }
            catch (Pl pl) {
                throw FireworkSpots.c("E", (Object)((Object)pl), (long)8758725440596325884L, (long)l);
            }
        }
    }

    private mt o(Object[] var1) {
        long var2 = (Long)var1[0];
        String[] var10000 = new String[0];
        mt var5 = this.D;
        String[] var4 = var10000;

            if (var4 != null) {
                return var5;
            }

            if (var5 != null) {
                return var5;
            }

        var5 = new mt(ia.N().J().F(LC.M9));
        this.D = var5;
        return var5;
    }

}

 




