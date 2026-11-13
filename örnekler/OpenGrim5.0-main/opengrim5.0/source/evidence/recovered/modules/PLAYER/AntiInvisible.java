 










package recovered.modules.player;

import java.util.Set;

 










public class AntiInvisible extends xC {

     



     
    private final bN visibilityPercent;

     



     
    private final AB component1;

     
    private Set<SI> state1;

     
    private Set<SI> state2;

    public AntiInvisible() {
        super(eu.B(54, false, zO.z));
        this.component1 = new AB(this);
        this.visibilityPercent = new bN(this, null  )
                .N(1.0)
                .j(0.0)
                .B(100.0)
                .F(50.0)
                .P("%");

        
        
        
    }

    public void W() {
        super.W();
        this.state1.clear();
        this.state2.clear();
    }

    @EventHandler
    public void v(Y5 event) {
        AntiInvisible uH2;
        block9: {
            block10: {
                long l = a ^ 0x29E9EBE6FE8DL;
                CallSite callSite = AntiInvisible.b("\u00d8", (long)4912585784524343089L, (long)l);
                try {
                    uH2 = this;
                    if (callSite != false) break block9;
                    uH2.q.clear();
                    if (!this.k()) break block10;
                }
                catch (Pl pl) {
                    throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)4912857750885089433L, (long)l);
                }
                for (O3 o3 : cB.u().X()) {
                    block12: {
                        AntiInvisible uH3;
                        block11: {
                            try {
                                try {
                                    try {
                                        uH2 = this;
                                        if (callSite != false) break block9;
                                        if (callSite != false) break block11;
                                    }
                                    catch (Pl pl) {
                                        throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)4912857750885089433L, (long)l);
                                    }
                                    if (!uH2.G.f(o3)) break block12;
                                }
                                catch (Pl pl) {
                                    throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)4912857750885089433L, (long)l);
                                }
                                uH3 = this;
                            }
                            catch (Pl pl) {
                                throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)4912857750885089433L, (long)l);
                            }
                        }
                        uH3.q.add(o3.S());
                    }
                    if (callSite == false) continue;
                }
            }
            uH2 = this;
        }
        Set<SI> set = uH2.E;
        this.state1 = this.state2;
        this.state2 = set;
    }

    public boolean l(SI event) {
        boolean bl;
        block13: {
            block10: {
                CallSite callSite;
                long l;
                block12: {
                    SI sI2;
                    block11: {
                        l = a ^ 0x7101C1DE7B75L;
                        callSite = AntiInvisible.b("\u00d8", (long)-4479428785884353254L, (long)l);
                        try {
                            try {
                                if (!this.L()) break block10;
                                sI2 = sI;
                                if (callSite == false) break block11;
                            }
                            catch (Pl pl) {
                                throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)-4479495100598106783L, (long)l);
                            }
                            if (sI2 == null) break block10;
                        }
                        catch (Pl pl) {
                            throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)-4479495100598106783L, (long)l);
                        }
                        sI2 = sI;
                    }
                    try {
                        try {
                            bl = sI2.c();
                            if (callSite == false) break block12;
                            if (!bl) break block10;
                        }
                        catch (Pl pl) {
                            throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)-4479495100598106783L, (long)l);
                        }
                        bl = this.state1.contains(sI);
                    }
                    catch (Pl pl) {
                        throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)-4479495100598106783L, (long)l);
                    }
                }
                try {
                    if (callSite == false) break block13;
                    if (!bl) break block10;
                }
                catch (Pl pl) {
                    throw AntiInvisible.b("\u00d8", (Object)((Object)pl), (long)-4479495100598106783L, (long)l);
                }
                bl = true;
                break block13;
            }
            bl = false;
        }
        return bl;
    }

    public float x() {
        return this.visibilityPercent.O() / 100.0F;
    }

    public AB U() {
        return this.component1;
    }

    public bN X() {
        return this.visibilityPercent;
    }
}

 




