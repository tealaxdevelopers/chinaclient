 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public class LogoutSpots extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(LogoutSpots.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(LogoutSpots.class, site, args); }

    private final bN sliderSetting;
    private final AQ modeSetting;
    private final bZ selectSetting;
    private final ri modeEntry;
    private final ri modeEntry2;
    private final AG colorSetting;
    private final bN sliderSetting2;
    private final AQ modeSetting2;
    private final bE o;
    private final List<CEs> D;
    private final List<dH> J;
    private final Map<UUID, jo> n;
    private final Pw<Ld> U;
    private final aZ r;

    public LogoutSpots() {
        
        super(eu.B("Logout Spots", false, zO.Z));
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(0.0).B(100.0).F(5.0).P(false  );
        this.modeSetting = new AQ(this, N9.N( )).A(false);
        this.selectSetting = new bZ(this, N9.N( ));
        this.modeEntry = new ri(this.selectSetting, N9.N( ));
        this.modeEntry2 = new ri(this.selectSetting, N9.N( ));
        this.colorSetting = new AG(this, N9.N( )).w(od.T).F(false).m(false);
        this.sliderSetting2 = new bN(this, N9.N( )).N(0.1).j(0.1).B(3.0).F(2.8).P(false  );
        this.modeSetting2 = new AQ(this, N9.N( )).A(true);

        
        this.o = new bE(this, N9.N( )).i(fS.NONE);
        this.D = new ArrayList<>();
        this.J = new ArrayList<>();
        this.n = new LinkedHashMap<>();
        this.U = Pw.L();
        this.r = aZ.I();
        this.sliderSetting2.P(this.modeSetting2::f);
    }

    public void R() {
        block4: {
            block5: {
                long l = a ^ 0x5827AA93169BL;
                long l2 = l ^ 0x689C9E695A26L;
                CallSite callSite = LogoutSpots.c("\u00dd", (long)3077638369436498071L, (long)l);
                super.R();
                Object[] objectArray = new Object[1];
                objectArray[0] = l2;
                this.E(objectArray);
                CallSite callSite2 = callSite;
                this.J.clear();
                aa aa2 = ia.N().q();
                try {
                    try {
                        if (callSite2 != null) break block4;
                        if (!aa2.P()) break block5;
                    }
                    catch (Pl pl) {
                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)3077427619466837699L, (long)l);
                    }
                    this.J.addAll(aa2.P());
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)3077427619466837699L, (long)l);
                }
            }
            this.n.clear();
        }
    }

    public void W() {
        super.W();
        this.U.A();
    }

    @EventHandler
    public void h(Yr var1) {
        this.n.clear();
        this.D.clear();
        this.J.clear();
    }

    @EventHandler
    public void q(JC param1) {
        block17: {
            Object object;
            CEs cEs;
            Object object2;
            long l;
            block20: {
                x_ x_2;
                block18: {
                    CallSite callSite;
                    block19: {
                        SI sI;
                        block16: {
                            l = a ^ 0x23ABDF84A81DL;
                            callSite = LogoutSpots.c("\u00dd", (long)-7767710699869420015L, (long)l);
                            try {
                                if (this.n.isEmpty()) {
                                    return;
                                }
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                            }
                            object2 = jC.x();
                            try {
                                try {
                                    sI = object2;
                                    if (callSite != null) break block16;
                                    if (!(sI instanceof CEs)) break block17;
                                }
                                catch (Pl pl) {
                                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                                }
                                sI = object2;
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                            }
                        }
                        cEs = (CEs)sI;
                        try {
                            try {
                                x_2 = _P.n();
                                if (callSite != null) break block18;
                                if (!x_2.c(cEs)) break block19;
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                            }
                            return;
                        }
                        catch (Pl pl) {
                            throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                        }
                    }
                    try {
                        object = this;
                        if (callSite != null) break block20;
                        x_2 = object.n.remove(cEs.i());
                    }
                    catch (Pl pl) {
                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                    }
                }
                try {
                    if (x_2 == null) break block17;
                    object = this.modeSetting.f();
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7767790642144722875L, (long)l);
                }
            }
            if (((Boolean)object).booleanValue()) {
                object2 = cEs.K().u();
                int[][] nArrayArray = new int[3][];
                int[] nArray = new int[LogoutSpots.b("i", (int)11652, (long)(0x343187D50CC4494FL ^ l))];
                nArray[0] = (int)LogoutSpots.b("i", (int)24348, (long)(0x6D2CEBB7E8073BD1L ^ l));
                nArray[1] = (int)LogoutSpots.b("i", (int)26016, (long)(0x35E626836AD88160L ^ l));
                nArray[2] = (int)LogoutSpots.b("i", (int)17744, (long)(0x1A5631069047A183L ^ l));
                nArray[3] = (int)LogoutSpots.b("i", (int)31777, (long)(0x1911AFCABD3498E5L ^ l));
                nArray[4] = (int)LogoutSpots.b("i", (int)20955, (long)(0x3497C16058B6B51AL ^ l));
                nArray[5] = (int)LogoutSpots.b("i", (int)30432, (long)(0x290709F4096E9227L ^ l));
                nArray[LogoutSpots.b("i", (int)31774, (long)(0x4DED30C6F5B918C6L ^ l))] = (int)LogoutSpots.b("i", (int)9809, (long)(0x385423577C814298L ^ l));
                nArrayArray[0] = nArray;
                nArrayArray[1] = cb.q((String)object2);
                int[] nArray2 = new int[LogoutSpots.b("i", (int)714, (long)(0x31C39EE453D2E631L ^ l))];
                nArray2[0] = (int)LogoutSpots.b("i", (int)9809, (long)(0x385423577C814298L ^ l));
                nArray2[1] = (int)LogoutSpots.b("i", (int)26016, (long)(0x35E626836AD88160L ^ l));
                nArray2[2] = (int)LogoutSpots.b("i", (int)1723, (long)(0x6AAF155761B8624EL ^ l));
                nArray2[3] = (int)LogoutSpots.b("i", (int)30171, (long)(0xDC3721AE1C0110EL ^ l));
                nArray2[4] = (int)LogoutSpots.b("i", (int)30171, (long)(0xDC3721AE1C0110EL ^ l));
                nArray2[5] = (int)LogoutSpots.b("i", (int)20955, (long)(0x3497C16058B6B51AL ^ l));
                nArray2[LogoutSpots.b("i", (int)31774, (long)(0x4DED30C6F5B918C6L ^ l))] = (int)LogoutSpots.b("i", (int)30984, (long)(0x1207E61B18451DD7L ^ l));
                nArray2[LogoutSpots.b("i", (int)11652, (long)(0x343187D50CC4494FL ^ l))] = (int)LogoutSpots.b("i", (int)9809, (long)(0x385423577C814298L ^ l));
                nArray2[LogoutSpots.b("i", (int)24768, (long)(0x5CC67148BC3D841BL ^ l))] = (int)LogoutSpots.b("i", (int)16757, (long)(0x547CCF3EDBA25ACL ^ l));
                nArray2[LogoutSpots.b("i", (int)27882, (long)(0x38B8AE70830A8812L ^ l))] = (int)LogoutSpots.b("i", (int)24589, (long)(0x6F06E41E456484F7L ^ l));
                nArray2[LogoutSpots.b("i", (int)9190, (long)(0x63786EE95CD4C701L ^ l))] = (int)LogoutSpots.b("i", (int)32199, (long)(0x3541F8174BDA191BL ^ l));
                nArrayArray[2] = nArray2;
                sm.V((N9)N9.N((int[])cb.S((int[][])nArrayArray)));
            }
        }
    }

    @EventHandler
    public void p(Y5 param1) {
        block16: {
            block17: {
                aa aa2;
                CallSite callSite;
                long l;
                long l2;
                int n;
                int n2;
                long l3;
                block18: {
                    block15: {
                        boolean bl;
                        block14: {
                            LogoutSpots uO2;
                            block12: {
                                long l4;
                                block13: {
                                    long l5 = l3 = a ^ 0x4BB022CA395DL;
                                    long l6 = l5 ^ 0xFDA17221FDL;
                                    n2 = (int)(l6 >>> 32);
                                    n = (int)(l6 << 32 >>> 32);
                                    l4 = l5 ^ 0x1309E4C87536L;
                                    l2 = l5 ^ 0x47898B1EA35AL;
                                    l = l5 ^ 0x7B0B163075E0L;
                                    callSite = LogoutSpots.c("\u00dd", (long)392908684705322833L, (long)l3);
                                    try {
                                        try {
                                            uO2 = this;
                                            if (callSite != null) break block12;
                                            if (uO2.k()) break block13;
                                        }
                                        catch (Pl pl) {
                                            throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)392705468378829061L, (long)l3);
                                        }
                                        this.U.A();
                                        return;
                                    }
                                    catch (Pl pl) {
                                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)392705468378829061L, (long)l3);
                                    }
                                }
                                Object[] objectArray = new Object[1];
                                objectArray[0] = l4;
                                this.c(objectArray);
                                uO2 = this;
                            }
                            int n3 = Math.round((float)uO2.A.c() * aD.T());
                            aa2 = ia.N().q();
                            try {
                                try {
                                    bl = aa2.P();
                                    if (callSite != null) break block14;
                                    if (!bl) break block15;
                                }
                                catch (Pl pl) {
                                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)392705468378829061L, (long)l3);
                                }
                                bl = aD.h((aZ)this.r, (long)n3);
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)392705468378829061L, (long)l3);
                            }
                        }
                        if (bl) break block18;
                    }
                    return;
                }
                Collection collection = aa2.P();
                try {
                    if (callSite != null) break block16;
                    if (collection.size() == this.J.size()) break block17;
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)392705468378829061L, (long)l3);
                }
                Set set = collection.stream().map(dH2 -> dH2.L().E()).collect(Collectors.toSet());
                this.D.stream().filter(cEs -> {
                    boolean bl;
                    block2: {
                        block3: {
                            long l = ((long)n2 << 32 | (long)n << 32 >>> 32) ^ a;
                            CallSite callSite = LogoutSpots.c("\u00dd", (long)1774966268127726211L, (long)l);
                            try {
                                bl = set.contains(cEs.i());
                                if (callSite != null) break block2;
                                if (bl) break block3;
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)1774767612821621975L, (long)l);
                            }
                            bl = true;
                            break block2;
                        }
                        bl = false;
                    }
                    return bl;
                }).filter(cEs -> {
                    boolean bl;
                    block2: {
                        block3: {
                            l2 = a ^ l2;
                            CallSite callSite = LogoutSpots.c("\u00dd", (long)-7347986599300216796L, (long)l2);
                            try {
                                bl = _P.n().c(cEs);
                                if (callSite != null) break block2;
                                if (bl) break block3;
                            }
                            catch (Pl pl) {
                                throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)-7348050735961649552L, (long)l2);
                            }
                            bl = true;
                            break block2;
                        }
                        bl = false;
                    }
                    return bl;
                }).forEach(cEs -> {
                    EY eY = ia.N().i().X(O9.d);
                    eY.R(cEs.f(), cEs);
                    this.n.put(cEs.i(), new jo(cEs, eY));
                });
                this.J.clear();
                this.J.addAll(collection);
                Object[] objectArray = new Object[1];
                objectArray[0] = l;
                this.E(objectArray);
            }
            this.r.W();
        }
    }
    @Nullable
    public oD f(cC var1) {
        try {
            switch (gc.Q[var1.ordinal()]) {
                case 1:
                    return oD.R;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }
    public void x(cC var1, J var2, Dw var3) {
        String[] var6 = new String[0];
        int var14;
        int var10000 = var14 = this.modeEntry();

{
            int var15;
{
{
{

                            if (var6 != null) {
                                 ;
                            }

                            if (var10000 != 0) {
                                 ;
                            }

                            if (var6 == null) {
                                 ;
                            }

                    }

                }

                var15 = var10000;

                    if (var6 != null) {
                         ;
                    }

            }

while (true) {
                switch (var15 ^ var14 ^ 0  ) {
                    case 0:
                        var10000 = this.n.isEmpty();
                        if (var6 == null) {
                            var14 = var10000;
                            if (var10000 != 0) {

                                    if (var6 == null) {
                                        break;
                                    }

                            }

                        }

                        var15 = var10000;
                        if (var6 != null) {
                            return;
                        }
                        break;
                    case 1:
                         ;
                    case 2:
                        float var7 = var2.q();

                        od var10001;
                        CNW var10002;
{

                                var26 = br.P();
                                var10001 = C0b.k(this.colorSetting.C());
                                if (this.modeEntry2.P()) {
                                    var10002 = CNW.C;
                                     ;
                                }

                            var10002 = CNW.o;
                        }

                        float var10003;
{

                                if (this.modeEntry2.P()) {
                                    var10003 = 0.5F;
                                     ;
                                }

                            var10003 = 0.0F;
                        }

                        br var8 = var26.z(var10001, var10002, var10003);

                        for (jo var10 : this.n.values()) {
                            CEs var11 = var10.zi();
                            W5 var12 = var11.r();

                                if (!ia.N().R().O().y(var12.Z, var12.p, var12.c, var12.U, var12.I, var12.D) && var6 == null) {
                                    continue;
                                }

                            EY var13 = var10.lc();
                            var3.J(() -> var13.A(var8).m(var7, var11));
                            if (var6 != null) {
                                break;
                            }
                        }

                        return;
                    case 3:
                        return;
                    default:
                        throw null;
                }
            }
        }

            ;

    }

    private void c(Object[] param1) {
         

















        throw new IllegalStateException("Decompilation failed");
    }

    @EventHandler
    public void Z(Yh param1) {
        Yh yh2;
        long l;
        block10: {
            block11: {
                l = a ^ 0xF61042C67DEL;
                CallSite callSite = LogoutSpots.c("\u00dd", (long)6624971578572573138L, (long)l);
                try {
                    if (!this.modeEntry()) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)6624917492235276166L, (long)l);
                }
                try {
                    try {
                        yh2 = yh;
                        if (callSite != null) break block10;
                        if (yh2.b() == LD.z) break block11;
                    }
                    catch (Pl pl) {
                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)6624917492235276166L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)6624917492235276166L, (long)l);
                }
            }
            yh2 = yh;
        }
        try {
            if (yh2.W() == this.o.n()) {
                this.n.clear();
            }
        }
        catch (Pl pl) {
            throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)6624917492235276166L, (long)l);
        }
    }

    private void E(Object[] param1) {
        LogoutSpots uO2;
        CallSite callSite;
        long l;
        block9: {
            block10: {
                l = (Long)objectArray[0];
                l = a ^ l;
                callSite = LogoutSpots.c("\u00dd", (long)5529445746070232734L, (long)l);
                try {
                    try {
                        uO2 = this;
                        if (callSite != null) break block9;
                        if (uO2.k()) break block10;
                    }
                    catch (Pl pl) {
                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)5529371730815719626L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)5529371730815719626L, (long)l);
                }
            }
            uO2 = this;
        }
        uO2.D.clear();
        for (O3 o3 : cB.u().X()) {
            block12: {
                SI sI;
                block11: {
                    SI sI2 = o3.S();
                    try {
                        try {
                            sI = sI2;
                            if (callSite != null) break block11;
                            if (!(sI instanceof CEs)) break block12;
                        }
                        catch (Pl pl) {
                            throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)5529371730815719626L, (long)l);
                        }
                        sI = sI2;
                    }
                    catch (Pl pl) {
                        throw LogoutSpots.c("\u00dd", (Object)((Object)pl), (long)5529371730815719626L, (long)l);
                    }
                }
                CEs cEs = (CEs)sI;
                this.D.add(cEs);
            }
            if (callSite == null) continue;
        }
    }

}

 




