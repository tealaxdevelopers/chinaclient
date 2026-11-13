 










package recovered.modules.combat;

import java.util.List;

public class AutoWeb extends hB {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(AutoWeb.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(AutoWeb.class, site, args); }

    
    private final bu setting1;
    private final rR setting2;
    private final rR setting3;
    private final rR setting4;
    private final rR setting5;
    private final AQ setting6;
    private final bN setting7;

    public AutoWeb() {
        super(eu.B(10, false, zO.c));
        this.setting1 = new bu(this, ""); 
        this.setting2 = new rR(this.setting1, "");
        this.setting3 = new rR(this.setting1, "");
        this.setting4 = new rR(this.setting1, "");
        this.setting5 = new rR(this.setting1, "");
        this.setting6 = new AQ(this, "");
        this.setting7 = new bN(this, ""); 
    }

    
    protected native boolean F(i9 var1);

    
    protected native boolean D();

    protected mK Z(F_ param1) {
        Object object;
        block7: {
            CallSite callSite;
            block8: {
                CallSite callSite2;
                long l;
                block6: {
                    l = db ^ 0x73725E61A2E9L;
                    callSite = AutoWeb.h("B", (Object)((Object)this), (long)3201486897325826810L, (long)l);
                    callSite2 = AutoWeb.h("\u00ca", (long)3203121119844001429L, (long)l);
                    try {
                        object = callSite;
                        if (callSite2 != false) break block6;
                        if (object == null) return null;
                    }
                    catch (Pl pl) {
                        throw AutoWeb.h("\u00ca", (Object)((Object)pl), (long)3201424113338897834L, (long)l);
                    }
                    object = callSite;
                }
                try {
                    try {
                        if (callSite2 != false) break block7;
                        if (!object.isEmpty()) break block8;
                        return null;
                    }
                    catch (Pl pl) {
                        throw AutoWeb.h("\u00ca", (Object)((Object)pl), (long)3201424113338897834L, (long)l);
                    }
                }
                catch (Pl pl) {
                    throw AutoWeb.h("\u00ca", (Object)((Object)pl), (long)3201424113338897834L, (long)l);
                }
            }
            object = callSite.stream().map(wX2 -> this.U((wX)wX2, f_)).filter(Objects::nonNull).toList();
        }
        CallSite callSite = object;
        return this.z((List)((Object)callSite));
    }

    protected List<wX> V() {
        block47: {
            block50: {
                block49: {
                    block48: {
                        block46: {
                            v0 = local1_1 = AutoWeb.db ^ 130561371304087L;
                            local3_2 = v0 ^ 21006258899844L;
                            local5_3 = v0 ^ 45999617312731L;
                            local7_4 = AutoWeb.h("\u00ca", (long)-140244370701699861L, (long)local1_1);
                            try {
                                try {
                                    try {
                                        v1    = this;
                                        if (local7_4 != false) break block46;
                                        if (v1   .p == null) break block47;
                                    }
                                    catch (Pl v2) {
                                        throw AutoWeb.h("\u00ca", (Object)v2, (long)-138560970650384428L, (long)local1_1);
                                    }
                                    v3 = this;
                                    if (local7_4 != false) break block48;
                                }
                                catch (Pl v4) {
                                    throw AutoWeb.h("\u00ca", (Object)v4, (long)-138560970650384428L, (long)local1_1);
                                }
                                v1    = AutoWeb.h("B", (Object)v3.AF, (long)-141467318654420782L, (long)local1_1);
                            }
                            catch (Pl v5) {
                                throw AutoWeb.h("\u00ca", (Object)v5, (long)-138560970650384428L, (long)local1_1);
                            }
                        }
                        if (!((Boolean)v1   ).booleanValue()) {}
                        local8_5 = AutoWeb.h("\u00ca", (Object)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)AutoWeb.h("\u00ca", (long)-139666463931965605L, (long)local1_1), (long)-139546754600923609L, (long)local1_1), (int)AutoWeb.h("B", (Object)this.setting7, (long)-141639824900938426L, (long)local1_1), (Object)this.p, null, (Predicate<z1>)null, (boolean)false, (long)-140356696108427037L, (long)local1_1), (long)-138988325722125412L, (long)local1_1), (long)-139786363204264681L, (long)local1_1);
                        try {
                            if (local7_4 == false) break block49;

                            

                            v3 = this;
                        }
                        catch (Pl v6) {
                            throw AutoWeb.h("\u00ca", (Object)v6, (long)-138560970650384428L, (long)local1_1);
                        }
                    }
                    local8_5 = AutoWeb.h("\u00ca", (Object)AutoWeb.h("B", (Object)v3.p, (long)-140551192156681277L, (long)local1_1), (long)-139786363204264681L, (long)local1_1);
                }
                local9_6 = new ArrayList<wX>();
                v7    = local10_7 = AutoWeb.h("B", (Object)this.setting2, (long)-139164724978514850L, (long)local1_1);
                try {
                    if (local7_4 != false) break block50;
                    if (v7    != false) {
                    }

                }
                catch (Pl v8) {
                    throw AutoWeb.h("\u00ca", (Object)v8, (long)-138560970650384428L, (long)local1_1);
                }
                local11_8    = (CallSite)(local10_7 ^ AutoWeb.c("a", (int)20742, (long)(1381095727965852940L ^ local1_1)));
                try {
                    if (local7_4 == false) {}

                    

                    v7    = (CallSite)(local10_7 ^ AutoWeb.c("a", (int)18965, (long)(6185329407015800325L ^ local1_1)));
                }
                catch (Pl v9) {
                    throw AutoWeb.h("\u00ca", (Object)v9, (long)-138560970650384428L, (long)local1_1);
                }
            }
            local11_8    = v7   ;
            try {
                if (local7_4 != false) 

                {
                    while (true) {
                        local9_6.add((wX)local8_5);
                        break;
                    }
                }

            }
            catch (Pl v10) {
                throw AutoWeb.h("\u00ca", (Object)v10, (long)-138560970650384428L, (long)local1_1);
            }
        }
        return null;
        block35: while (true) {
            block54: {
                block51: {
                    block52: {
                        try {
                            try {
                                v11 = this.setting3;
                                if (local7_4 != false) break block51;
                                if (AutoWeb.h("B", (Object)v11, (long)-139164724978514850L, (long)local1_1) == false) break block52;
                            }
                            catch (Pl v12) {
                                throw AutoWeb.h("\u00ca", (Object)v12, (long)-138560970650384428L, (long)local1_1);
                            }
                            local9_6.add((wX)AutoWeb.h("B", (Object)local8_5, (long)-139365858121216432L, (long)local1_1));
                        }
                        catch (Pl v13) {
                            throw AutoWeb.h("\u00ca", (Object)v13, (long)-138560970650384428L, (long)local1_1);
                        }
                    }
                    v11 = this.setting4;
                }
                v14 = AutoWeb.h("B", (Object)v11, (long)-139164724978514850L, (long)local1_1);
                v15 = v14;
                v16 = v14;
                if (local7_4 != false) break block54;
                local10_7 = v15;
                if (v16 == false) {}
                local11_8    = (CallSite)(local10_7 ^ AutoWeb.c("a", (int)20748, (long)(3131096882624353547L ^ local1_1)));
                try {
                    if (local7_4 == false) {}

                    

                    v16 = local10_7;
                    v15 = AutoWeb.c("a", (int)4616, (long)(2614832829229274655L ^ local1_1));
                }
                catch (Pl v17) {
                    throw AutoWeb.h("\u00ca", (Object)v17, (long)-138560970650384428L, (long)local1_1);
                }
            }
            local11_8    = (CallSite)(v16 ^ v15);
            try {
                if (local7_4 != false) 

                {
                    while (true) {
                        local9_6.add((wX)AutoWeb.h("B", (Object)local8_5, (long)-139478777778835455L, (long)local1_1));
                        local9_6.add((wX)AutoWeb.h("B", (Object)local8_5, (long)-138911296011386134L, (long)local1_1));
                        local9_6.add((wX)AutoWeb.h("B", (Object)local8_5, (long)-141412082875495163L, (long)local1_1));
                        local9_6.add((wX)AutoWeb.h("B", (Object)local8_5, (long)-141544159967026151L, (long)local1_1));
                        break;
                    }
                }

            }
            catch (Pl v18) {
                throw AutoWeb.h("\u00ca", (Object)v18, (long)-138560970650384428L, (long)local1_1);
            }
            block37: while (true) {
                block53: {
                    block55: {
                        v19 = AutoWeb.h("B", (Object)this.setting5, (long)-139164724978514850L, (long)local1_1);
                        v20 = v19;
                        v21 = v19;
                        if (local7_4 != false) break block55;
                        local10_7 = v20;
                        if (v21 == false) {}
                        local11_8    = (CallSite)(local10_7 ^ AutoWeb.c("a", (int)28140, (long)(6879141820199135688L ^ local1_1)));
                        try {
                            if (local7_4 == false) break block53;

                            

                            v21 = local10_7;
                            v20 = AutoWeb.c("a", (int)7679, (long)(5983979028263148029L ^ local1_1));
                        }
                        catch (Pl v22) {
                            throw AutoWeb.h("\u00ca", (Object)v22, (long)-138560970650384428L, (long)local1_1);
                        }
                    }
                    local11_8    = (CallSite)(v21 ^ v20);
                    try {
                        if (local7_4 == false) break block53;

                        

                        while (true) {
                            local9_6.add((wX)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)local8_5, (long)-139478777778835455L, (long)local1_1), (long)-139365858121216432L, (long)local1_1));
                            local9_6.add((wX)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)local8_5, (long)-138911296011386134L, (long)local1_1), (long)-139365858121216432L, (long)local1_1));
                            local9_6.add((wX)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)local8_5, (long)-141412082875495163L, (long)local1_1), (long)-139365858121216432L, (long)local1_1));
                            local9_6.add((wX)AutoWeb.h("B", (Object)AutoWeb.h("B", (Object)local8_5, (long)-141544159967026151L, (long)local1_1), (long)-139365858121216432L, (long)local1_1));
                            ;
                            break;
                        }
                    }
                    catch (Pl v23) {
                        throw AutoWeb.h("\u00ca", (Object)v23, (long)-138560970650384428L, (long)local1_1);
                    }
                }
                switch (local11_8    ^ local10_7 ^ AutoWeb.c("a", (int)28140, (long)(6879141820199135688L ^ local1_1))) {
                    case 3: {
                        continue;
                    }
                    case 1: {
                        continue block35;
                    }
                    case 2: {
                        continue;
                    }
                    case 5: {
                        continue block37;
                    }
                    case 0: {
                        continue;
                    }
                    case 4: 

                    {
                        local9_6.removeIf((Predicate<wX>)null);
                        return local9_6;
                    }
                }
                break;
            }
            break;
        }
        throw null;
    }

    public bu Z() {
        return this.setting1;
    }

    
    public rR k() {
    return this.setting2;
    }

    
    public rR o() {
    return this.setting3;
    }

    
    public rR H() {
    return this.setting4;
    }

    
    public rR y() {
    return this.setting5;
    }

    
    public AQ T() {
    return this.setting6;
    }

    
    public bN a() {
    return this.setting7;
    }

}

 































