 















package recovered.modules.visuals;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class ActivityRadar extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(ActivityRadar.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(ActivityRadar.class, site, args); }

    private final AQ modeSetting;
    private final AQ modeSetting2;
    private final AQ modeSetting3;
    private final AQ modeSetting4;
    private final AG colorSetting;
    private final AG colorSetting2;
    private final bN sliderSetting;
    private final kx g;
    private final CFP j;
    private final S9 b;
    private final Ql E;
    private final ZE r;
    private final sq k;
    private final List<cY> X;
    private final List<cY> s;
    private final List<W5> D;
    @Nullable
    private n5 N;
    private double L;
    private boolean w;
    private WeakReference<il> f;

    public ActivityRadar() {
        
        super(eu.B("Activity Radar", false, zO.Z));
        this.modeSetting = new AQ(this, N9.N( )).A(false);
        this.modeSetting2 = new AQ(this, N9.N( )).A(false);
        this.modeSetting3 = new AQ(this, N9.N( )).A(true);
        this.modeSetting4 = new AQ(this, N9.N( )).A(true);
        this.colorSetting = new AG(this, N9.N( )).w(od.g(255.0F, 40.0F, 40.0F)).F(false);
        this.colorSetting2 = new AG(this, N9.N( )).w(od.g(0.0F, 255.0F, 255.0F)).F(false).P(this.modeSetting4::f);
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(-64.0).B(320.0).F(63.0);

        
        this.g = new kx();
        this.j = ActivityRadar::y;
        this.b = new S9(this::g);
        this.E = new Ql();
        this.r = new ZE();
        this.k = new sq();
        this.X = new ArrayList<>();
        this.s = new ArrayList<>();
        this.D = new ArrayList<>();
        this.L = Double.NaN;
        this.f = new WeakReference<>(null);
    }

    public void R() {
        super.R();
        this.U(new Object[]{var3});
        _P.F().S(this.b);
    }

    public void W() {
        super.W();
        _P.F().t(this.b);
        this.U(new Object[]{var3});
    }

    @EventHandler
    public void H(Yr var1) {
        this.C(new Object[0]);
    }

    @EventHandler
    public void m(Ya var1) {
        this.C(new Object[0]);
    }

    @EventHandler
    public void e(Yw param1) {
        block18: {
            ActivityRadar ut;
            long l;
            block16: {
                CallSite callSite;
                long l2;
                block19: {
                    block15: {
                        boolean bl;
                        block14: {
                            long l3 = l2 = a ^ 0x46D13564B830L;
                            l = l3 ^ 0x7E82798E49F6L;
                            long l4 = l3 ^ 0x71BBC6451F3DL;
                            callSite = ActivityRadar.c("\u00f4", (long)-606135882484276449L, (long)l2);
                            try {
                                try {
                                    bl = this.k();
                                    if (callSite != null) break block14;
                                    if (!bl) break block15;
                                }
                                catch (Pl pl) {
                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                                }
                                Object[] objectArray = new Object[1];
                                objectArray[0] = l4;
                                bl = ActivityRadar.R(objectArray);
                            }
                            catch (Pl pl) {
                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                            }
                        }
                        if (bl) break block19;
                    }
                    return;
                }
                M m = an.L.B().M();
                try {
                    block17: {
                        try {
                            try {
                                try {
                                    ut = this;
                                    if (callSite != null) break block16;
                                    ut.g.Z(m.X7(), m.XA(), this.j);
                                    if ((Double)this.sliderSetting.f() != this.L) break block17;
                                }
                                catch (Pl pl) {
                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                                }
                                ut = this;
                                if (callSite != null) break block16;
                            }
                            catch (Pl pl) {
                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                            }
                            if ((Boolean)ut.S.f() == this.w) break block18;
                        }
                        catch (Pl pl) {
                            throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                        }
                    }
                    ut = this;
                }
                catch (Pl pl) {
                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-606205785358027880L, (long)l2);
                }
            }
            Object[] objectArray = new Object[1];
            objectArray[0] = l;
            ut.s(objectArray);
        }
    }
    @Nullable
    public oD f(cC var1) {
        try {
            switch (SQ.N[var1.ordinal()]) {
                case 1:
                    return oD.R;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block13: {
            ActivityRadar ut;
            block12: {
                CallSite callSite;
                long l;
                block14: {
                    block11: {
                        boolean bl;
                        block10: {
                            l = a ^ 0x578D7F3EF643L;
                            long l2 = l ^ 0x60E78C1F514EL;
                            callSite = ActivityRadar.c("\u00f4", (long)-5051486288189690516L, (long)l);
                            try {
                                try {
                                    bl = this.k();
                                    if (callSite != null) break block10;
                                    if (!bl) break block11;
                                }
                                catch (Pl pl) {
                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5051558493435658773L, (long)l);
                                }
                                Object[] objectArray = new Object[1];
                                objectArray[0] = l2;
                                bl = ActivityRadar.R(objectArray);
                            }
                            catch (Pl pl) {
                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5051558493435658773L, (long)l);
                            }
                        }
                        if (bl) break block14;
                    }
                    return;
                }
                long l3 = this.r.h();
                try {
                    try {
                        BW.O((C0D)dw.U(), this.X, (long)l3, (pD)this.colorSetting.C(), (boolean)true);
                        BW.O((C0D)dw.U(), this.s, (long)l3, (pD)this.colorSetting2.C(), (boolean)true);
                        ut = this;
                        if (callSite != null) break block12;
                        if (!((Boolean)ut.n.f()).booleanValue()) break block13;
                    }
                    catch (Pl pl) {
                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5051558493435658773L, (long)l);
                    }
                    ut = this;
                }
                catch (Pl pl) {
                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5051558493435658773L, (long)l);
                }
            }
            BW.Y(ut.D, (pD)this.colorSetting.C(), (pD)this.colorSetting.C(), (boolean)true, (boolean)true);
        }
    }

    private void U(Object[] param1) {
        block10: {
            ActivityRadar ut;
            block8: {
                long l = (Long)objectArray[0];
                l = a ^ l;
                CallSite callSite = ActivityRadar.c("\u00f4", (long)8362549980417597572L, (long)l);
                this.g.n();
                CallSite callSite2 = callSite;
                try {
                    block9: {
                        try {
                            try {
                                try {
                                    ut = this;
                                    if (callSite2 != null) break block8;
                                    ut.D.clear();
                                    ut = this;
                                    if (0L > l) break block8;
                                    if (((Boolean)ut.G.f()).booleanValue()) break block9;
                                }
                                catch (Pl pl) {
                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)8362480039423848451L, (long)l);
                                }
                                ut = this;
                                if (callSite2 != null) break block8;
                            }
                            catch (Pl pl) {
                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)8362480039423848451L, (long)l);
                            }
                            if (ut.f.get() == an.L.j()) break block10;
                        }
                        catch (Pl pl) {
                            throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)8362480039423848451L, (long)l);
                        }
                    }
                    ut = this;
                }
                catch (Pl pl) {
                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)8362480039423848451L, (long)l);
                }
            }
            ut.C(new Object[0]);
        }
    }

    private void C(Object[] var1) {
        this.f = new WeakReference<>(an.L.j());
        this.g.n();
        this.E.g();
        this.D.clear();
        this.X.clear();
        this.s.clear();
        this.k.P();
        this.N = null;
        this.L = Double.NaN;
    }

    private void g(long param1, yV param3) {
        ActivityRadar ut;
        long l2;
        block30: {
            block28: {
                M m;
                wX wX2;
                block31: {
                    boolean bl;
                    block29: {
                        Object object;
                        long l3;
                        block26: {
                            Vl vl;
                            Vl vl2;
                            CallSite callSite;
                            block24: {
                                block25: {
                                    block32: {
                                        block23: {
                                            boolean bl2;
                                            block22: {
                                                long l4 = l = a ^ l;
                                                l3 = l4 ^ 0x27C9F36E680DL;
                                                l2 = l4 ^ 0x72AC6DC36E52L;
                                                long l5 = l4 ^ 0x7D95D2083899L;
                                                callSite = ActivityRadar.c("\u00f4", (long)-3444516431144352581L, (long)l);
                                                try {
                                                    try {
                                                        bl2 = this.k();
                                                        if (callSite != null) break block22;
                                                        if (!bl2) break block23;
                                                    }
                                                    catch (Pl pl) {
                                                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                                    }
                                                    Object[] objectArray = new Object[1];
                                                    objectArray[0] = l5;
                                                    bl2 = ActivityRadar.R(objectArray);
                                                }
                                                catch (Pl pl) {
                                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                                }
                                            }
                                            if (bl2) break block32;
                                        }
                                        return;
                                    }
                                    vl2 = this.g.w(yV2);
                                    try {
                                        vl = vl2;
                                        if (callSite != null) break block24;
                                        if (vl != null) break block25;
                                    }
                                    catch (Pl pl) {
                                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                    }
                                    return;
                                }
                                vl = vl2;
                            }
                            wX2 = vl.GT();
                            m = yV2.W();
                            try {
                                try {
                                    block27: {
                                        try {
                                            try {
                                                object = this;
                                                if (-1858431798897032770L >= l || callSite != null) break block26;
                                                if (((Boolean)object.n.f()).booleanValue()) {
                                                }
                                                break block27;
                                            }
                                            catch (Pl pl) {
                                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                            }
                                            Object[] objectArray = new Object[2];
                                            objectArray[1] = l3;
                                            objectArray[0] = (String)((Object)ActivityRadar.a("l", (int)9563, (long)(0x11DF12E70447F7EEL ^ l))) + String.valueOf(vl2.HX()) + (String)((Object)ActivityRadar.a("l", (int)31086, (long)(0x72CAC232C146ABD8L ^ l))) + String.valueOf(vl2.HR());
                                            ActivityRadar.V(objectArray);
                                            if (l <= 1L) break block28;
                                            if (callSite == null) break block29;
                                        }
                                        catch (Pl pl) {
                                            throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                        }
                                    }
                                    ut = this;
                                    if (callSite != null) break block30;
                                }
                                catch (Pl pl) {
                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                                }
                                object = ut.M.f();
                            }
                            catch (Pl pl) {
                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                            }
                        }
                        try {
                            bl = (Boolean)object;
                            if (l <= 0L) break block31;
                            if (bl) {
                                Object[] objectArray = new Object[2];
                                objectArray[1] = l3;
                                objectArray[0] = (String)((Object)ActivityRadar.a("l", (int)17292, (long)(0x5E60EEA19F0913BL ^ l))) + m.X7() + " " + m.XA();
                                ActivityRadar.V(objectArray);
                            }
                        }
                        catch (Pl pl) {
                            throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-3444586161681492932L, (long)l);
                        }
                    }
                    this.E.F(m.X7(), m.XA());
                    bl = this.D.add(new W5(wX2));
                }
                this.N = new n5((String)((Object)ActivityRadar.a("l", (int)25045, (long)(0x49AAB15479D9B367L ^ l))), new mz((double)(m.X7() << 4) + 8.0, (double)wX2.O(), (double)(m.XA() << 4) + 8.0), aZ.P());
            }
            ut = this;
        }
        Object[] objectArray = new Object[1];
        objectArray[0] = l2;
        ut.s(objectArray);
    }

    private void s(Object[] param1) {
        block4: {
            block5: {
                long l = (Long)objectArray[0];
                long l4 = (l = a ^ l) ^ 0x1F7D7C820884L;
                double d = (Double)this.sliderSetting.f();
                boolean bl = (Boolean)this.modeSetting4.f();
                this.L = d;
                CallSite callSite = ActivityRadar.c("\u00f4", (long)-1024687368127830706L, (long)l);
                this.w = bl;
                long l5 = this.r.h();
                this.X.clear();
                CallSite callSite2 = callSite;
                try {
                    try {
                        this.s.clear();
                        if (callSite2 != null) break block4;
                        this.k.F();
                        if (l <= 1L) break block4;
                        this.E.M(l3 -> {
                            block8: {
                                ActivityRadar ut;
                                boolean bl2;
                                block10: {
                                    l4 = a ^ l4;
                                    CallSite callSite = ActivityRadar.c("\u00f4", (long)-5267818073361718675L, (long)l4);
                                    try {
                                        block9: {
                                            try {
                                                try {
                                                    try {
                                                        bl2 = bl;
                                                        if (callSite != null) break block8;
                                                        if (!bl2) break block9;
                                                    }
                                                    catch (Pl pl) {
                                                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5268029641435712790L, (long)l4);
                                                    }
                                                    ut = this;
                                                    if (callSite != null) break block10;
                                                }
                                                catch (Pl pl) {
                                                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5268029641435712790L, (long)l4);
                                                }
                                                if (ut.E.q(l3)) break block8;
                                            }
                                            catch (Pl pl) {
                                                throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5268029641435712790L, (long)l4);
                                            }
                                        }
                                        ut = this;
                                    }
                                    catch (Pl pl) {
                                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-5268029641435712790L, (long)l4);
                                    }
                                }
                                Object[] objectArray = new Object[3];
                                objectArray[2] = l5;
                                objectArray[1] = d;
                                objectArray[0] = l3;
                                bl2 = ut.X.add(this.r(objectArray));
                            }
                        });
                        if (!bl) break block5;
                    }
                    catch (Pl pl) {
                        throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-1024755934998317623L, (long)l);
                    }
                    this.E.j(l2 -> {
                        Object[] objectArray = new Object[3];
                        objectArray[2] = l5;
                        objectArray[1] = d;
                        objectArray[0] = l2;
                        this.s.add(this.r(objectArray));
                    });
                }
                catch (Pl pl) {
                    throw ActivityRadar.c("\u00f4", (Object)((Object)pl), (long)-1024755934998317623L, (long)l);
                }
            }
            this.k.c();
        }
    }

    private cY r(Object[] var1) {
        long var2 = (Long)var1[0];
        return new cY(a.M.n(var2), a.M.m(var2), (Double)var1[1], 1.0F, this.k.P(var2, (Long)var1[2]));
    }

    private static boolean R(Object[] var0) {
        long var1 = (Long)var0[0];
        return TV.M(0  );
    }

    @Nullable

    private static void V(Object[] var0) {
        String var1 = var0[0];
        long var2 = (Long)var0[1];
        ia.N().g().X(sa.w(0   + var1));
    }

    @Nullable
    public n5 i() {
        return this.N;
    }

}

 




