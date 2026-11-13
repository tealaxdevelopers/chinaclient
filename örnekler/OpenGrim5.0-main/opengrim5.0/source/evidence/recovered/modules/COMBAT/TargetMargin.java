 










package recovered.modules.combat;

public class TargetMargin extends xC {
    
    private final bJ size; 
    private final AQ ignoreFriends; 
    private final AQ disableIfHoldingCobweb; 
    private final AQ onlyForSlots; 
    private final b0 slots; 
    private final AQ disableIfInCobweb; 

    
    private float u;

    public TargetMargin() {
        super(eu.B(6, false, zO.c));
        this.size = new bJ(this, "Size"); 
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.disableIfHoldingCobweb = new AQ(this, "Disable If Holding Cobweb");
        this.onlyForSlots = new AQ(this, "Only For Slots");
        this.slots = new b0(this, "Slots");
        this.disableIfInCobweb = new AQ(this, "Disable If In Cobweb");
    }

    @EventHandler
    
    public native void p(JL var1);

    @EventHandler
    public void Y(JB var1) {
        try {
            if (!obfuscatedCall("Ý", this, 918543129176489939L, 0xa6c33a50cb6L)) {
                return;
            }
        } catch (Pl var5) {
            throw obfuscatedCall("n", var5, 918422374547891005L, 0xa6c33a50cb6L);
        }

        SI var4 = obfuscatedCall("Ý", var1, 917878594458492467L, 0xa6c33a50cb6L);
        obfuscatedCall("Ý", var1, obfuscatedCall("Ý", this, var4, 918340202684058506L, 0xa6c33a50cb6L), 917990730037727673L, 0xa6c33a50cb6L);
    }

    public float d(SI param1) {
        TargetMargin hq2;
        block50: {
            block49: {
                SI sI2;
                SI sI3;
                CallSite callSite;
                long l;
                block48: {
                    block46: {
                        block47: {
                            Object object;
                            block44: {
                                block45: {
                                    Object object2;
                                    block42: {
                                        block43: {
                                            Object object3;
                                            block40: {
                                                block41: {
                                                    l = a ^ 0x16E7BAF2088EL;
                                                    callSite = TargetMargin.b("n", (long)7350165219303758667L, (long)l);
                                                    try {
                                                        try {
                                                            object3 = sI;
                                                            if (callSite != false) break block40;
                                                            if (object3 != TargetMargin.b("\u00dd", (Object)TargetMargin.b("U", (long)7353468632083915917L, (long)l), (long)7350441763093086675L, (long)l)) break block41;
                                                        }
                                                        catch (Pl pl) {
                                                            throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                        }
                                                        return 0.0f;
                                                    }
                                                    catch (Pl pl) {
                                                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                    }
                                                }
                                                try {
                                                    object2 = this;
                                                    if (callSite != false) break block42;
                                                    object3 = TargetMargin.b("\u00dd", (Object)object2.R, (long)7350670747488187948L, (long)l);
                                                }
                                                catch (Pl pl) {
                                                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                }
                                            }
                                            try {
                                                try {
                                                    try {
                                                        if (!((Boolean)object3).booleanValue()) break block43;
                                                        object2 = TargetMargin.b("U", (long)7353468632083915917L, (long)l);
                                                        if (callSite != false) break block42;
                                                    }
                                                    catch (Pl pl) {
                                                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                    }
                                                    if (TargetMargin.b("\u00dd", (Object)TargetMargin.b("\u00dd", (Object)object2, (long)7350441763093086675L, (long)l), (Object)TargetMargin.b("U", (long)7353460802890437729L, (long)l), (long)7350059540490473538L, (long)l) == false) break block43;
                                                }
                                                catch (Pl pl) {
                                                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                }
                                                return 0.0f;
                                            }
                                            catch (Pl pl) {
                                                throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                            }
                                        }
                                        object2 = TargetMargin.b("\u00dd", (Object)this.onlyForSlots, (long)7350670747488187948L, (long)l);
                                    }
                                    try {
                                        try {
                                            try {
                                                try {
                                                    object = (Boolean)object2;
                                                    if (callSite != false) break block44;
                                                    if (!object) break block45;
                                                }
                                                catch (Pl pl) {
                                                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                                }
                                                object = TargetMargin.b("\u00dd", (Object)this.slots, (long)7351989355712214916L, (long)l);
                                                if (callSite != false) break block44;
                                            }
                                            catch (Pl pl) {
                                                throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                            }
                                            if (object) break block45;
                                        }
                                        catch (Pl pl) {
                                            throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                        }
                                        return 0.0f;
                                    }
                                    catch (Pl pl) {
                                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                    }
                                }
                                try {
                                    sI3 = sI;
                                    if (callSite != false) break block46;
                                    object = sI3 instanceof zr;
                                }
                                catch (Pl pl) {
                                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                }
                            }
                            try {
                                if (!object) break block47;
                                sI3 = (zr)sI;
                                if (callSite != false) break block46;
                            }
                            catch (Pl pl) {
                                throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                            }
                            sI2 = sI3;
                            try {
                                try {
                                    try {
                                        if (!((Boolean)((Object)TargetMargin.b("\u00dd", (Object)this.disableIfInCobweb, (long)7350670747488187948L, (long)l))).booleanValue()) break block47;
                                        sI3 = sI2;
                                        if (callSite != false) break block46;
                                    }
                                    catch (Pl pl) {
                                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                    }
                                    if (TargetMargin.b("n", (Object)sI3, (long)7350091708062592935L, (long)l) == false) break block47;
                                }
                                catch (Pl pl) {
                                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                                }
                                return 0.0f;
                            }
                            catch (Pl pl) {
                                throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                            }
                        }
                        sI3 = sI;
                    }
                    try {
                        try {
                            if (callSite != false) break block48;
                            if (!(sI3 instanceof CEs)) break block49;
                        }
                        catch (Pl pl) {
                            throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                        }
                        sI3 = sI;
                    }
                    catch (Pl pl) {
                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                    }
                }
                sI2 = (CEs)sI3;
                try {
                    try {
                        try {
                            hq2 = this;
                            if (callSite != false) break block50;
                            if (!((Boolean)((Object)TargetMargin.b("\u00dd", (Object)hq2.g, (long)7350670747488187948L, (long)l))).booleanValue()) break block49;
                        }
                        catch (Pl pl) {
                            throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                        }
                        if (TargetMargin.b("\u00dd", (Object)TargetMargin.b("n", (long)7351565352978997710L, (long)l), (Object)sI2, (long)7351970591878096803L, (long)l) == false) break block49;
                    }
                    catch (Pl pl) {
                        throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                    }
                    return 0.0f;
                }
                catch (Pl pl) {
                    throw TargetMargin.b("n", (Object)((Object)pl), (long)7350967463449446784L, (long)l);
                }
            }
            hq2 = this;
        }
        return hq2.u;
    }

}

 























