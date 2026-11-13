 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class AimAssist extends xC implements F5 {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(AimAssist.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(AimAssist.class, site, args); }

    
    private final bZ activation; 
    private final ri assisted; 
    private final ri onAttack; 
    private final ri alwaysOn; 
    private final bN strength; 
    private final bv target; 
    private final bN range; 
    private final b2 range2; 
    private final AQ randomize; 
    private final bu targetOptions; 
    private final rR ignoreFriends; 
    private final rR ignoreNaked; 
    private final rR ignoreWalls; 

    
    private AV J;
    private bt p;
    private A5 R;
    private AL I;
    private Ae O;
    private d3 r;
    private Fc S;
    private zr N;
    private float v;

    public AimAssist() {
        super(eu.B(8, false, zO.c));
        this.activation = new bZ(this, "Activation");
        this.assisted = new ri(this.activation, "Assisted");
        this.onAttack = new ri(this.activation, "On Attack");
        this.alwaysOn = new ri(this.activation, "Always On");
        this.strength = new bN(this, "Strength"); 
        this.target = new bv(this, "Target");
        this.range = new bN(this, "Range"); 
        this.range2 = new b2(this, "Range");
        this.randomize = new AQ(this, "Randomize");
        this.targetOptions = new bu(this, "Target Options");
        this.ignoreFriends = new rR(this.targetOptions, "Ignore Friends");
        this.ignoreNaked = new rR(this.targetOptions, "Ignore Naked");
        this.ignoreWalls = new rR(this.targetOptions, "Ignore Walls");
        this.J = new AV(this);
        this.p = new bt(this);
        this.I = new AL(this);
        this.O = new Ae(this);
        this.r = new d3();
        this.S = new Fc();
    }

    
    public native void W();

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == obfuscatedCall("W", 8336585227533028486L, 0x1ed646f673bcL)) {
                return obfuscatedCall("W", 8334885979789938177L, 0x1ed646f673bcL);
            }
        } catch (Pl var4) {
            throw obfuscatedCall("Ú", var4, 8334419494535353694L, 0x1ed646f673bcL);
        }

        return null;
    }

    public void x(cC var1, J var2, Dw var3) {
        obfuscatedCall("P", this.R, obfuscatedCall("P", var3, -5045064272033309676L, 0x2febd8b1b9e4L), -5046316508298479698L, 0x2febd8b1b9e4L);
    }

    @EventHandler( priority = Priority.HIGH )
    public void x(YT param1) {
        block54: {
            block58: {
                block59: {
                    block56: {
                        block57: {
                            block53: {
                                v0 = local2_2 = AimAssist.d ^ 76935191848334L;
                                local4_3 = v0 ^ 17016278162781L;
                                local6_4 = v0 ^ 90676892501106L;
                                local8_5 = v0 ^ 108982216581842L;
                                local10_6 = AimAssist.c("\u00da", (long)-3285673294161602499L, (long)local2_2);
                                v1    = local14_7 = AimAssist.c("P", (Object)this, (long)-3286777170633197770L, (long)local2_2);
                                try {
                                    if (local10_6 != false) break block53;
                                    if (v1    != false) {
                                    }

                                }
                                catch (Pl v2) {
                                    throw AimAssist.c("\u00da", (Object)v2, (long)-3286624386185661292L, (long)local2_2);
                                }
                                local15_8    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)20142, (long)(3614370532432817177L ^ local2_2)));
                                try {
                                    if (local10_6 == false) break block54;

                                    

                                    v1    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)25048, (long)(5289167942491276135L ^ local2_2)));
                                }
                                catch (Pl v3) {
                                    throw AimAssist.c("\u00da", (Object)v3, (long)-3286624386185661292L, (long)local2_2);
                                }
                            }
                            local15_8    = v1   ;
                            try {
                                try {
                                    if (local10_6 == false) break block54;

                                    

                                    while (true) {
                                        if (AimAssist.c("P", (Object)AimAssist.c("P", (Object)AimAssist.c("\u00da", (long)-3280573350879842729L, (long)local2_2), (long)-3280134570190919374L, (long)local2_2), (long)-3287197751245392420L, (long)local2_2) == AimAssist.c("W", (long)-3285968179927169212L, (long)local2_2)) break;
                                        ;
                                        break;
                                    }
                                }
                                catch (Pl v4) {
                                    throw AimAssist.c("\u00da", (Object)v4, (long)-3286624386185661292L, (long)local2_2);
                                }
                            }
                            catch (Pl v5) {
                                throw AimAssist.c("\u00da", (Object)v5, (long)-3286624386185661292L, (long)local2_2);
                            }
                            try {
                                try {
                                    v6 = this;
                                    if (local10_6 != false) break block56;
                                    if (AimAssist.c("P", (Object)v6.I, (Object)AimAssist.c("P", (Object)AimAssist.c("P", (Object)AimAssist.c("W", (long)-3286203333881637809L, (long)local2_2), (long)-3280337082308908254L, (long)local2_2), (long)-3287249687213786170L, (long)local2_2), (long)-3283615607356622981L, (long)local2_2) != false) break block57;
                                }
                                catch (Pl v7) {
                                    throw AimAssist.c("\u00da", (Object)v7, (long)-3286624386185661292L, (long)local2_2);
                                }
                                v8 = new Object[1];
                                v8[0] = local8_5;
                                this.r(v8);
                                return;
                            }
                            catch (Pl v9) {
                                throw AimAssist.c("\u00da", (Object)v9, (long)-3286624386185661292L, (long)local2_2);
                            }
                        }
                        v6 = this;
                    }
                    v10    = AimAssist.c("P", (Object)v6.j, (long)-3285413825384971547L, (long)local2_2);
                    if (local10_6 != false) break block59;
                    local14_7 = v10   ;
                    if (v10    == false) {}
                    local15_8    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)17177, (long)(565379184256328074L ^ local2_2)));
                    try {
                        if (local10_6 == false) break block54;

                        

                        v10    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)19771, (long)(5997056675548245946L ^ local2_2)));
                    }
                    catch (Pl v11) {
                        throw AimAssist.c("\u00da", (Object)v11, (long)-3286624386185661292L, (long)local2_2);
                    }
                }
                local15_8    = v10   ;
                try {
                    if (local10_6 == false) break block54;

                    

                    while (true) {
                        v12    = AimAssist.c("\u00da", (Object)AimAssist.c("W", (long)-3286808611029931512L, (long)local2_2), (long)-3287613198274854406L, (long)local2_2);
                        if (local10_6 != false) break block58;
                        break;
                    }
                }
                catch (Pl v13) {
                    throw AimAssist.c("\u00da", (Object)v13, (long)-3286624386185661292L, (long)local2_2);
                }
                local14_7 = v12   ;
                if (v12    != false) {}
                local15_8    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)22695, (long)(5080745152891828778L ^ local2_2)));
                try {
                    if (local10_6 == false) break block54;

                    

                    v12    = (CallSite)(local14_7 ^ AimAssist.b("c", (int)3011, (long)(5554265031559604607L ^ local2_2)));
                }
                catch (Pl v14) {
                    throw AimAssist.c("\u00da", (Object)v14, (long)-3286624386185661292L, (long)local2_2);
                }
            }
            local15_8    = v12   ;
            try {
                if (local10_6 == false) {
                }
                ;
            }
            catch (Pl v15) {
                throw AimAssist.c("\u00da", (Object)v15, (long)-3286624386185661292L, (long)local2_2);
            }
        }
        switch (local15_8    ^ local14_7 ^ AimAssist.b("c", (int)17177, (long)(565379184256328074L ^ local2_2))) {
            case 1: {
                continue;
            }
            case 2: 

            {
                v16 = new Object[1];
                v16[0] = local8_5;
                this.r(v16);
                return;
            }
            case 0: {
                continue;
            }
            case 5: 

            {
                v17 = new Object[1];
                v17[0] = local8_5;
                this.r(v17);
                return;
            }
            case 3:
            case 4: {
                try {
                    try {
                        v18 = this;
                        if (local10_6 != false) {}
                        v19 = new Object[1];
                        v19[0] = local4_3;
                        v18.N = this.assisted(v19);
                        if (this.N == null) {
                        }

                    }
                    catch (Pl v20) {
                        throw AimAssist.c("\u00da", (Object)v20, (long)-3286624386185661292L, (long)local2_2);
                    }
                    v18 = this;
                }
                catch (Pl v21) {
                    throw AimAssist.c("\u00da", (Object)v21, (long)-3286624386185661292L, (long)local2_2);
                }

                

                v22 = new Object[1];
                v22[0] = local8_5;
                v18.r(v22);
                return;

                

                local11_9 = AimAssist.c("\u00da", (long)-3280517634253752500L, (long)local2_2);
                local12_10 = this.r.U(CEz.S((SI)this.N).a(local11_9.y()).e((CNO)AimAssist.c("P", (Object)this.p, (long)-3286275730939957265L, (long)local2_2)).z((float)AimAssist.c("P", (Object)this.range, (long)-3285865175546269076L, (long)local2_2)).c((boolean)AimAssist.c("P", (Object)this.ignoreWalls, (long)-3283449066941772523L, (long)local2_2)).g((float)AimAssist.c("P", (Object)this.O, (long)-3286437884797795799L, (long)local2_2), (float)AimAssist.c("P", (Object)this.O, (long)-3280717876015422170L, (long)local2_2)).z(((Boolean)AimAssist.c("P", (Object)this.randomize, (long)-3286951704230438121L, (long)local2_2)).booleanValue()).q());
                try {
                    try {
                        if (local10_6 != false) return;
                        if (local12_10 == null) {
                        }

                    }
                    catch (Pl v23) {
                        throw AimAssist.c("\u00da", (Object)v23, (long)-3286624386185661292L, (long)local2_2);
                    }
                    v24 = new Object[1];
                    v24[0] = local8_5;
                    this.r(v24);
                    return;
                }
                catch (Pl v25) {
                    throw AimAssist.c("\u00da", (Object)v25, (long)-3286624386185661292L, (long)local2_2);
                }

                

                try {
                    try {
                        v26 = this;
                        if (local10_6 != false) {}
                        if (AimAssist.c("P", (Object)v26.a, (long)-3285413825384971547L, (long)local2_2) != false) {
                        }

                    }
                    catch (Pl v27) {
                        throw AimAssist.c("\u00da", (Object)v27, (long)-3286624386185661292L, (long)local2_2);
                    }
                    v26 = this;
                }
                catch (Pl v28) {
                    throw AimAssist.c("\u00da", (Object)v28, (long)-3286624386185661292L, (long)local2_2);
                }

                

                v29 = new Object[5];
                v29[4] = local6_4;
                v29[3] = (double)AimAssist.c("P", (Object)local1_1, (long)-3287132166468363667L, (long)local2_2);
                v29[2] = (double)AimAssist.c("P", (Object)local1_1, (long)-3285888800204690454L, (long)local2_2);
                v29[1] = local12_10;
                v29[0] = local11_9.y();
                local13_11 = AimAssist.c("P", (Object)v26, (Object)v29, (long)-3287429558098992667L, (long)local2_2);
                try {
                    try {
                        if (local10_6 != false) {}
                        if (local13_11 == null) {
                        }

                    }
                    catch (Pl v30) {
                        throw AimAssist.c("\u00da", (Object)v30, (long)-3286624386185661292L, (long)local2_2);
                    }
                    v31 = new Object[1];
                    v31[0] = local8_5;
                    this.r(v31);
                    return;
                }
                catch (Pl v32) {
                    throw AimAssist.c("\u00da", (Object)v32, (long)-3286624386185661292L, (long)local2_2);
                }

                

                local11_9.b((Object)this, (TU)local13_11, this.N, (DC)AimAssist.c("P", (Object)this.J, (long)-3279894335120131233L, (long)local2_2), (Priority)AimAssist.c("W", (long)-3286344736715502091L, (long)local2_2));

                

                try {
                    if (local10_6 == false) return;

                    

                    local11_9.K((Object)this, local12_10, this.N, (DC)AimAssist.c("P", (Object)this.J, (long)-3279894335120131233L, (long)local2_2), (Priority)AimAssist.c("W", (long)-3286344736715502091L, (long)local2_2));
                    return;
                }
                catch (Pl v33) {
                    throw AimAssist.c("\u00da", (Object)v33, (long)-3286624386185661292L, (long)local2_2);
                }
            }
        }
        throw null;
    }

    @EventHandler
    
    public native void I(Yw var1);

    @EventHandler
    
    public native void k(Ya var1);

    private TU R(Object[] param1) {
        AimAssist x62;
        float f;
        TU tU;
        TU tU2;
        long l;
        block14: {
            Object object;
            block12: {
                CallSite callSite;
                block13: {
                    l = (Long)objectArray[4];
                    tU2 = (TU)objectArray[0];
                    l = d ^ l;
                    tU = F7.I((TU)tU2, (TU)TU.S((mz)((mz)objectArray[1])));
                    f = (float)Math.hypot((double)AimAssist.c("P", (Object)tU, (long)7055115583151564732L, (long)l), (double)AimAssist.c("P", (Object)tU, (long)7057908584689119912L, (long)l));
                    callSite = AimAssist.c("\u00da", (long)7056197291045956535L, (long)l);
                    try {
                        if (f == 0.0f) {
                            return null;
                        }
                    }
                    catch (Pl pl) {
                        throw AimAssist.c("\u00da", (Object)((Object)pl), (long)7055389135524644638L, (long)l);
                    }
                    TU tU3 = F7.x((double)((Double)objectArray[2]), (double)((Double)objectArray[3]));
                    reference local14_8 = (AimAssist.c("P", (Object)tU3, (long)7055115583151564732L, (long)l) * AimAssist.c("P", (Object)tU, (long)7055115583151564732L, (long)l) + AimAssist.c("P", (Object)tU3, (long)7057908584689119912L, (long)l) * AimAssist.c("P", (Object)tU, (long)7057908584689119912L, (long)l)) / f;
                    try {
                        try {
                            object = local14_8;
                            if (1L > l || callSite != false) break block12;
                            if (!(object > 0.0f)) break block13;
                        }
                        catch (Pl pl) {
                            throw AimAssist.c("\u00da", (Object)((Object)pl), (long)7055389135524644638L, (long)l);
                        }
                        this.v += local14_8 * AimAssist.c("P", (Object)this.strength, (long)7056037295494808038L, (long)l) / 100.0f;
                    }
                    catch (Pl pl) {
                        throw AimAssist.c("\u00da", (Object)((Object)pl), (long)7055389135524644638L, (long)l);
                    }
                }
                try {
                    x62 = this;
                    if (callSite != false) break block14;
                    object = x62.v;
                }
                catch (Pl pl) {
                    throw AimAssist.c("\u00da", (Object)((Object)pl), (long)7055389135524644638L, (long)l);
                }
            }
            try {
                if (object <= 0.0f) {
                    return null;
                }
            }
            catch (Pl pl) {
                throw AimAssist.c("\u00da", (Object)((Object)pl), (long)7055389135524644638L, (long)l);
            }
            x62 = this;
        }
        float f2 = Math.min(x62.v, f) / f;
        return AimAssist.c("\u00da", (float)(AimAssist.c("P", (Object)tU2, (long)7055115583151564732L, (long)l) + AimAssist.c("P", (Object)tU, (long)7055115583151564732L, (long)l) * f2), (float)(AimAssist.c("P", (Object)tU2, (long)7057908584689119912L, (long)l) + AimAssist.c("P", (Object)tU, (long)7057908584689119912L, (long)l) * f2), (long)7057697014368711027L, (long)l);
    }

    
    private native zr a(Object[] var1);

    
    private native void r(Object[] var1);

    
    public bZ D() {
    return this.activation;
    }

    
    public ri Y() {
    return this.assisted;
    }

    
    public native ri C();

    
    public ri A() {
    return this.alwaysOn;
    }

    
    public bN u() {
    return this.strength;
    }

    
    public bv Q() {
    return this.target;
    }

    
    public native bN k();

    
    public native AV w();

    public bt x() {
        return this.p;
    }

    
    public native b2 C();

    
    public AQ s() {
    return this.randomize;
    }

    
    public A5 g() {
    return this.R;
    }

    
    public native bu C();

    
    public native rR o();

    
    public rR G() {
    return this.ignoreNaked;
    }

    
    public rR b() {
    return this.ignoreWalls;
    }

    
    public native AL I();

    
    public native Ae w();

    
    public native d3 o();

    
    public Fc V() {
    return this.S;
    }

    
    public zr t() {
    return this.N;
    }

    
    public native float w();

}

 





















































