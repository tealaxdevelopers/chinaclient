 















package recovered.modules.visuals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class ChinaHat extends xC implements F5 {
    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final AG colorSetting;
    private final AR R;
    private final jO O;
    private final List<l9> v;

    public ChinaHat() {
        
        super(eu.B("China Hat", false, zO.Z));
        this.groupSetting = new bu(this, N9.N( ));
        this.groupOption = new rR(this.groupSetting, N9.N( )).O();
        this.groupOption2 = new rR(this.groupSetting, N9.N( ));
        this.colorSetting = new AG(this, N9.N( )).Y(_P.y().e().z());

        
        this.R = new AR(this, () -> false);
        this.O = new jO();
        this.v = new ArrayList<>();
        this.R.P(false);
    }

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == cC.A) {
                return oD.R;
            }
        } catch (Pl var2) {
            throw a(var2);
        }

        return null;
    }

    public void x(cC param1, J param2, Dw param3) {
        block15: {
            block13: {
                v0 = local4_4 = ChinaHat.b ^ 71527863406989L;
                local6_5 = v0 ^ 22437288091889L;
                local8_6 = v0 ^ 5826842438746L;
                local10_7 = ChinaHat.b("\u00c4", (long)-5051516779874476132L, (long)local4_4);
                v1 = this;
                if (local10_7 != null) {}
                try {
                    block16: {
                        if (!v1.v.isEmpty()) break block13;
                        break block16;
                        catch (Pl v2) {
                            throw ChinaHat.b("\u00c4", (Object)v2, (long)-5051449177715048308L, (long)local4_4);
                        }
                    }
                    return;
                }
                catch (Pl v3) {
                    throw ChinaHat.b("\u00c4", (Object)v3, (long)-5051449177715048308L, (long)local4_4);
                }
            }
            try {
                block14: {
                    block17: {
                        v1 = this;

                        

                        local11_8 = v1.C();
                        if (local10_7 != null) break block14;
                        if (this.R.F()) {}
                        break block17;
                        catch (Pl v4) {
                            throw ChinaHat.b("\u00c4", (Object)v4, (long)-5051449177715048308L, (long)local4_4);
                        }
                    }
                    try {
                        block18: {
                            v5 = new Object[4];
                            v5[3] = f_.o;
                            v5[2] = local6_5;
                            v5[1] = local11_8;
                            v5[0] = this.v;
                            this.b(v5);
                            if (local10_7 == null) break block15;
                            break block18;
                            catch (Pl v6) {
                                throw ChinaHat.b("\u00c4", (Object)v6, (long)-5051449177715048308L, (long)local4_4);
                            }
                        }
                        v7 = new Object[4];
                        v7[3] = f_.P;
                        v7[2] = local6_5;
                        v7[1] = local11_8;
                        v7[0] = this.v;
                        this.b(v7);
                    }
                    catch (Pl v8) {
                        throw ChinaHat.b("\u00c4", (Object)v8, (long)-5051449177715048308L, (long)local4_4);
                    }
                }
                local12_9 = this.R.G();
                this.O.r(local12_9.j().O()).I(this.R.j(local11_8)).x(local12_9.R().O()).w(local12_9.F().c());
                local13_10 = List.copyOf(this.v);
                ia.N().z().Y(this.O, (Runnable)null);
            }
            finally {
                this.v.clear();
            }
        }
    }

    private void b(Object[] var1) {
        long var4 = (Long)var1[2];
        String[] var10000 = new String[0];
        Iterator var8 = ((List)var1[0]).iterator();
        String[] var7 = var10000;

        while (var8.hasNext()) {
            l9 var9 = (l9)var8.next();
            T5.O(var9.Bj(), var9.BM(), var9.r1(), (pD)var1[1], (f_)var1[3]);
            if (var7 != null) {
                break;
            }
        }
    }

    public void M(LI var1, LI var2, float var3) {
        this.v.add(new l9(var1, var2, var3));
    }

    public bu M() {
        return this.groupSetting;
    }

    public rR C() {
        return this.groupOption;
    }

    public rR o() {
        return this.groupOption2;
    }

    public AG K() {
        return this.colorSetting;
    }

    public AR O() {
        return this.R;
    }

    public jO S() {
        return this.O;
    }

    public List<l9> E() {
        return this.v;
    }

}

 




