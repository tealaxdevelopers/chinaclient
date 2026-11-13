 










package recovered.modules.movement;

 










public class Sprint extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Sprint.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Sprint.class, site, args); }

     



     
    private final bu group1;

     
    private final rR groupOption1;

     
    private final rR groupOption2;

     
    private final rR groupOption3;

     
    private final bu group2;

     
    private final rR groupOption4;

     
    private final rR groupOption5;

     
    private final AQ toggle1;

     
    private final bJ range1;

     
    private final bJ range2;

     
    private final bJ range3;

     
    private final bN slider1;

     



     
    private boolean state1;

     
    private static int[] sharedArray;

    public Sprint() {
        super(eu.B(34, false, zO.P));
        this.group1 = new bu(this, null  );
        this.groupOption1 = new rR(this.group1, null  );
        this.groupOption2 = new rR(this.group1, null  );
        this.groupOption3 = new rR(this.group1, null  );
        this.group2 = new bu(this, null  );
        this.groupOption4 = new rR(this.group2, null  );
        this.groupOption5 = new rR(this.group2, null  );
        this.toggle1 = new AQ(this, null  )
                .A(false);
        
        this.range1 = new bJ(this, null  );
        
        this.range2 = new bJ(this, null  );
        
        this.range3 = new bJ(this, null  );
        this.slider1 = new bN(this, null  )
                .j(0.0)
                .B(100.0)
                .N(1.0)
                .F(100.0);

        
        
        
        
        
    }

    @EventHandler
    public void h(Yw event) {
        long l;
        block4: {
            Sprint uD2;
            block5: {
                l = a ^ 0x5DEF5C07A758L;
                CallSite callSite = Sprint.b("m", (long)5456706053863835144L, (long)l);
                try {
                    try {
                        uD2 = this;
                        if (callSite != null) break block4;
                        if (Sprint.b("n", (Object)((Object)uD2), (long)5458151767086949571L, (long)l) != false) break block5;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)5449977186775346419L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)5449977186775346419L, (long)l);
                }
            }
            uD2 = this;
        }
        uD2.R = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)5450629526756889492L, (long)l), (long)5456637156932441775L, (long)l), (long)5449430460984682520L, (long)l);
    }

    @EventHandler
    public void Q(Js event) {
        Sprint uD2;
        long l;
        long l2;
        block14: {
            block15: {
                CallSite callSite;
                long l3;
                block13: {
                    Object object;
                    block12: {
                        long l4 = l2 = a ^ 0x7A7FD998606AL;
                        l = l4 ^ 0x1C69428D0D68L;
                        l3 = l4 ^ 0x3F1A2CA45047L;
                        callSite = Sprint.b("m", (long)-8320335791396437702L, (long)l2);
                        try {
                            try {
                                try {
                                    object = this;
                                    if (callSite != null) break block12;
                                    if (Sprint.b("n", (Object)object, (long)-8318879078929357839L, (long)l2) == false) return;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                                }
                                uD2 = this;
                                if (callSite != null) break block13;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                            }
                            object = Sprint.b("n", (Object)uD2.r, (long)-8315956004225505823L, (long)l2);
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                        }
                    }
                    try {
                        if (!((Boolean)object).booleanValue()) return;
                        uD2 = this;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                    }
                }
                try {
                    try {
                        if (callSite != null) break block14;
                        Object[] objectArray = new Object[1];
                        objectArray[0] = l3;
                        if (Sprint.b("n", (Object)((Object)uD2), (Object)objectArray, (long)-8317028247980323165L, (long)l2) != false) break block15;
                        return;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                    }
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)-8318127686293263423L, (long)l2);
                }
            }
            uD2 = this;
        }
        Object[] objectArray = new Object[1];
        objectArray[0] = l;
        CallSite callSite = Sprint.b("n", (Object)((Object)uD2), (Object)objectArray, (long)-8320147430845976152L, (long)l2);
        Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-8316282376161962842L, (long)l2), (long)-8319282082828775011L, (long)l2), (double)(Sprint.b("Z", (Object)Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-8316282376161962842L, (long)l2), (long)-8319282082828775011L, (long)l2), (long)-8319440768127766545L, (long)l2), (long)-8316380124882326118L, (long)l2) / 0.6 * callSite), (double)Sprint.b("Z", (Object)Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-8316282376161962842L, (long)l2), (long)-8319282082828775011L, (long)l2), (long)-8319440768127766545L, (long)l2), (long)-8319816806576187763L, (long)l2), (double)(Sprint.b("Z", (Object)Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-8316282376161962842L, (long)l2), (long)-8319282082828775011L, (long)l2), (long)-8319440768127766545L, (long)l2), (long)-8319142086184218074L, (long)l2) / 0.6 * callSite), (long)-8317190283003416304L, (long)l2);
    }

    @EventHandler(priority = Priority.HIGH)
    public void F(YC event) {
        block8: {
            Sprint uD2;
            long l;
            long l2;
            block7: {
                long l3 = l2 = a ^ 0x69DD65A95434L;
                long l4 = l3 ^ 0x28432FD1E25L;
                l = l3 ^ 0x3792C503A19DL;
                CallSite callSite = Sprint.b("m", (long)-5127865990005525148L, (long)l2);
                try {
                    try {
                        uD2 = this;
                        if (callSite != null) break block7;
                        Object[] objectArray = new Object[2];
                        objectArray[1] = l4;
                        objectArray[0] = Sprint.b("n", (Object)yC, (long)-5130941653582579572L, (long)l2);
                        if (Sprint.b("n", (Object)((Object)uD2), (Object)objectArray, (long)-5130463553653530510L, (long)l2) == false) break block8;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)-5130161471915499617L, (long)l2);
                    }
                    uD2 = this;
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)-5130161471915499617L, (long)l2);
                }
            }
            try {
                Object[] objectArray = new Object[1];
                objectArray[0] = l;
                if (Sprint.b("n", (Object)((Object)uD2), (Object)objectArray, (long)-5129063566275115802L, (long)l2) != false) {
                    Sprint.b("n", (Object)yC, (boolean)true, (long)-5130887174656726257L, (long)l2);
                }
            }
            catch (Pl pl) {
                throw Sprint.b("m", (Object)((Object)pl), (long)-5130161471915499617L, (long)l2);
            }
        }
    }

    public void W() {
        long l;
        block12: {
            CallSite callSite;
            block11: {
                CallSite callSite2;
                block9: {
                    block10: {
                        l = a ^ 0xD59D1FD0E51L;
                        CallSite callSite3 = Sprint.b("m", (long)-2111258552491462911L, (long)l);
                        super.W();
                        callSite2 = callSite3;
                        try {
                            callSite = Sprint.b("n", (Object)((Object)this), (long)-2110481046157275702L, (long)l);
                            if (callSite2 != null) break block9;
                            if (callSite != false) break block10;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)-2113483626996791814L, (long)l);
                        }
                        return;
                    }
                    callSite = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-2112797236476560739L, (long)l), (long)-2112031940455596122L, (long)l), (long)-2114135910045597423L, (long)l);
                }
                try {
                    try {
                        if (callSite2 != null) break block11;
                        if (callSite == false) break block12;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)-2113483626996791814L, (long)l);
                    }
                    callSite = Sprint.b("m", (Object)Sprint.b("u", (long)-2110236009809947608L, (long)l), (long)-2111127433161639643L, (long)l);
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)-2113483626996791814L, (long)l);
                }
            }
            try {
                if (callSite == false) {
                    Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-2112797236476560739L, (long)l), (long)-2112031940455596122L, (long)l), (boolean)false, (long)-2112338793935047256L, (long)l);
                }
            }
            catch (Pl pl) {
                throw Sprint.b("m", (Object)((Object)pl), (long)-2113483626996791814L, (long)l);
            }
        }
        this.state1 = Sprint.a("w", (int)10180, (long)(0x28C123423B722679L ^ l));
    }

    public boolean e() {
        Object object;
        block8: {
            block7: {
                Sprint uD2;
                CallSite callSite;
                long l;
                block6: {
                    l = a ^ 0x2D066BDE823AL;
                    callSite = Sprint.b("m", (long)7987254713481306986L, (long)l);
                    try {
                        try {
                            uD2 = this;
                            if (callSite != null) break block6;
                            if (Sprint.b("n", (Object)((Object)uD2), (long)7989147825669259403L, (long)l) == false) break block7;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)7980454996500220305L, (long)l);
                        }
                        uD2 = this;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)7980454996500220305L, (long)l);
                    }
                }
                try {
                    object = Sprint.b("n", (Object)uD2.n, (long)7980734735797774827L, (long)l);
                    if (callSite != null) break block8;
                    if (!object) break block7;
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)7980454996500220305L, (long)l);
                }
                object = 1;
                break block8;
            }
            object = false;
        }
        return object;
    }

    public boolean m() {
        Object object;
        block8: {
            block7: {
                Sprint uD2;
                CallSite callSite;
                long l;
                block6: {
                    l = a ^ 0x3E36E2B4DF94L;
                    callSite = Sprint.b("m", (long)3708290875918679748L, (long)l);
                    try {
                        try {
                            uD2 = this;
                            if (callSite != null) break block6;
                            if (Sprint.b("n", (Object)((Object)uD2), (long)3706801894366354725L, (long)l) == false) break block7;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)3705994900052464703L, (long)l);
                        }
                        uD2 = this;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)3705994900052464703L, (long)l);
                    }
                }
                try {
                    object = Sprint.b("n", (Object)uD2.w, (long)3706269828956468293L, (long)l);
                    if (callSite != null) break block8;
                    if (!object) break block7;
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)3705994900052464703L, (long)l);
                }
                object = 1;
                break block8;
            }
            object = false;
        }
        return object;
    }

    public boolean p() {
        Object object;
        block24: {
            block23: {
                CallSite callSite;
                long l;
                block22: {
                    CallSite callSite2;
                    block20: {
                        block21: {
                            block18: {
                                block19: {
                                    Object object2;
                                    block16: {
                                        block17: {
                                            l = a ^ 0x4020992CAF03L;
                                            callSite = Sprint.b("m", (long)4891191705479155283L, (long)l);
                                            try {
                                                try {
                                                    try {
                                                        object2 = Sprint.b("n", (Object)((Object)this), (long)4892680201700109746L, (long)l);
                                                        if (callSite != null) break block16;
                                                        if (object2 == false) break block17;
                                                    }
                                                    catch (Pl pl) {
                                                        throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                                                    }
                                                    callSite2 = Sprint.b("n", (Object)((Object)this), (long)4892138255283678360L, (long)l);
                                                    if (callSite != null) break block18;
                                                }
                                                catch (Pl pl) {
                                                    throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                                                }
                                                if (callSite2 != false) break block19;
                                            }
                                            catch (Pl pl) {
                                                throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                                            }
                                        }
                                        object2 = false;
                                    }
                                    return (boolean)object2;
                                }
                                callSite2 = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)4899805768262523855L, (long)l), (long)4891686939445223156L, (long)l), (long)4898436157419117383L, (long)l);
                            }
                            try {
                                try {
                                    if (callSite != null) break block20;
                                    if (callSite2 == false) break block21;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                                }
                                callSite2 = Sprint.b("n", (Object)this.groupOption4, (long)4897716081477207250L, (long)l);
                                break block20;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                            }
                        }
                        callSite2 = Sprint.b("n", (Object)this.groupOption5, (long)4897716081477207250L, (long)l);
                    }
                    CallSite callSite3 = callSite2;
                    try {
                        try {
                            object = callSite3;
                            if (callSite != null) break block22;
                            if (object == false) break block23;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                        }
                        object = Sprint.b("m", (long)4891674408356917456L, (long)l).s();
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                    }
                }
                try {
                    if (callSite != null) break block24;
                    if (object == false) break block23;
                }
                catch (Pl pl) {
                    throw Sprint.b("m", (Object)((Object)pl), (long)4897990804218389672L, (long)l);
                }
                object = true;
                break block24;
            }
            object = false;
        }
        return (boolean)object;
    }

    private boolean E(Object[] args) {
        Object object;
        block33: {
            block35: {
                block34: {
                    CallSite callSite;
                    CallSite callSite2;
                    long l;
                    block31: {
                        block32: {
                            block30: {
                                rR rR2;
                                block28: {
                                    block29: {
                                        CallSite callSite3;
                                        block26: {
                                            block27: {
                                                l = (Long)objectArray[0];
                                                l = a ^ l;
                                                callSite2 = Sprint.b("m", (long)-745555973217798123L, (long)l);
                                                try {
                                                    try {
                                                        callSite3 = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-740319487740334711L, (long)l), (long)-746327184271054670L, (long)l), (long)-745565794813697772L, (long)l);
                                                        if (callSite2 != null) break block26;
                                                        if (callSite3 == false) break block27;
                                                    }
                                                    catch (Pl pl) {
                                                        throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                                    }
                                                    return false;
                                                }
                                                catch (Pl pl) {
                                                    throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                                }
                                            }
                                            try {
                                                rR2 = this.groupOption1;
                                                if (callSite2 != null) break block28;
                                                callSite3 = Sprint.b("n", (Object)rR2, (long)-739031344882355564L, (long)l);
                                            }
                                            catch (Pl pl) {
                                                throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                            }
                                        }
                                        try {
                                            try {
                                                try {
                                                    if (callSite3 != false) break block29;
                                                    callSite = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-740319487740334711L, (long)l), (long)-746327184271054670L, (long)l), (Object)Sprint.b("u", (long)-740628893666241264L, (long)l), (long)-746366773864692849L, (long)l);
                                                    if (0L >= l || callSite2 != null) break block30;
                                                }
                                                catch (Pl pl) {
                                                    throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                                }
                                                if (callSite == false) break block29;
                                            }
                                            catch (Pl pl) {
                                                throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                            }
                                            return false;
                                        }
                                        catch (Pl pl) {
                                            throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                        }
                                    }
                                    rR2 = this.groupOption2;
                                }
                                callSite = Sprint.b("n", (Object)rR2, (long)-739031344882355564L, (long)l);
                            }
                            try {
                                try {
                                    if (callSite2 != null) break block31;
                                    if (callSite == false) break block32;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                }
                                return true;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                            }
                        }
                        callSite = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-740319487740334711L, (long)l), (long)-746327184271054670L, (long)l), (long)-746837716760652941L, (long)l);
                    }
                    CallSite callSite4 = callSite;
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        object = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-740319487740334711L, (long)l), (long)-746327184271054670L, (long)l), (long)-739854719600004062L, (long)l);
                                        if (callSite2 != null) break block33;
                                        if (object != false) break block34;
                                    }
                                    catch (Pl pl) {
                                        throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                    }
                                    object = callSite4;
                                    if (callSite2 != null) break block33;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                                }
                                if (object > Sprint.a("w", (int)15170, (long)(0xE8B5084188BADF1L ^ l))) break block34;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                            }
                            object = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)-740319487740334711L, (long)l), (long)-746327184271054670L, (long)l), (long)-747356771664202218L, (long)l), (long)-746511543040481346L, (long)l);
                            if (callSite2 != null) break block33;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                        }
                        if (object == false) break block35;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)-738756827191995666L, (long)l);
                    }
                }
                object = true;
                break block33;
            }
            object = false;
        }
        return (boolean)object;
    }

    private boolean R(Object[] args) {
        Object object;
        block14: {
            block16: {
                block15: {
                    tS tS2 = (tS)objectArray[0];
                    long l = (Long)objectArray[1];
                    l = a ^ l;
                    CallSite callSite = Sprint.b("m", (long)5341117271237461933L, (long)l);
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        try {
                                            try {
                                                object = Sprint.b("n", (Object)tS2, (long)5333369753012031758L, (long)l);
                                                if (callSite != null) break block14;
                                                if (object != false) break block15;
                                            }
                                            catch (Pl pl) {
                                                throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                                            }
                                            object = Sprint.b("n", (Object)tS2, (long)5332327225621808965L, (long)l);
                                            if (callSite != null) break block14;
                                        }
                                        catch (Pl pl) {
                                            throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                                        }
                                        if (object != false) break block15;
                                    }
                                    catch (Pl pl) {
                                        throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                                    }
                                    object = Sprint.b("n", (Object)tS2, (long)5334501417967937818L, (long)l);
                                    if (callSite != null) break block14;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                                }
                                if (object != false) break block15;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                            }
                            object = Sprint.b("n", (Object)tS2, (long)5340751481279647310L, (long)l);
                            if (callSite != null) break block14;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                        }
                        if (object == false) break block16;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)5334335099190979926L, (long)l);
                    }
                }
                object = true;
                break block14;
            }
            object = false;
        }
        return (boolean)object;
    }

    private boolean Y(Object[] args) {
        Object object;
        block6: {
            block8: {
                block7: {
                    long l = (Long)objectArray[0];
                    l = a ^ l;
                    CallSite callSite = Sprint.b("m", (long)3468717158684982673L, (long)l);
                    try {
                        try {
                            try {
                                object = this.state1;
                                if (callSite != null) break block6;
                                if (object) break block7;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)3475498798372181866L, (long)l);
                            }
                            object = Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)3476146089657559053L, (long)l), (long)3467939161415658806L, (long)l), (long)3475385731805516598L, (long)l);
                            if (callSite != null) break block6;
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)3475498798372181866L, (long)l);
                        }
                        if (!object) break block8;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)3475498798372181866L, (long)l);
                    }
                }
                object = true;
                break block6;
            }
            object = 0;
        }
        return object;
    }

    private double z(Object[] args) {
        bJ bJ2;
        long l;
        block12: {
            Sprint uD2;
            block10: {
                block11: {
                    CallSite callSite;
                    block8: {
                        CallSite callSite2;
                        block9: {
                            l = (Long)objectArray[0];
                            l = a ^ l;
                            callSite2 = Sprint.b("m", (long)7857788026293919934L, (long)l);
                            try {
                                try {
                                    callSite = Sprint.b("n", (Object)this.slider1, (long)7856611033934806773L, (long)l);
                                    if (callSite2 != null) break block8;
                                    if (Sprint.b("m", (int)callSite, (long)7858414054471690945L, (long)l) != false) break block9;
                                }
                                catch (Pl pl) {
                                    throw Sprint.b("m", (Object)((Object)pl), (long)7859996092416133701L, (long)l);
                                }
                                return 0.6;
                            }
                            catch (Pl pl) {
                                throw Sprint.b("m", (Object)((Object)pl), (long)7859996092416133701L, (long)l);
                            }
                        }
                        try {
                            uD2 = this;
                            if (callSite2 != null) break block10;
                            callSite = Sprint.b("n", (Object)uD2.J, (double)((double)Sprint.b("n", (Object)Sprint.b("n", (Object)Sprint.b("u", (long)7859593889178432802L, (long)l), (long)7858705725939380249L, (long)l), (long)7860219194805110357L, (long)l)), (long)7858273152293309872L, (long)l);
                        }
                        catch (Pl pl) {
                            throw Sprint.b("m", (Object)((Object)pl), (long)7859996092416133701L, (long)l);
                        }
                    }
                    try {
                        if (callSite == false) break block11;
                        bJ2 = this.range2;
                        break block12;
                    }
                    catch (Pl pl) {
                        throw Sprint.b("m", (Object)((Object)pl), (long)7859996092416133701L, (long)l);
                    }
                }
                uD2 = this;
            }
            bJ2 = uD2.j;
        }
        return (double)(Sprint.b("n", (Object)bJ2, (long)7856728544448878693L, (long)l) / 100.0);
    }

    public static int[] M() {
        return sharedArray;
    }
}

 




