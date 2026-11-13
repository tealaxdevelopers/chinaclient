 










package recovered.modules.movement;

 










public class Speed extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Speed.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Speed.class, site, args); }

     



     
    private final bZ mode1;

     
    private final ri option1;

     
    private final ri option2;

     
    private final ri option3;

     
    private final AQ toggle1;

     
    private final bZ mode2;

     
    private final ri option4;

     
    private final ri option5;

     
    private final ri option6;

     
    private final bN speedSlider;

     
    private final bN slider1;

     
    private final bN slider2;

     
    private final bN slider3;

     
    private final bN slider4;

     
    private final bN slider5;

     
    private final bN slider6;

     



     
    private float state1;

    public Speed() {
        super(eu.B(133, false, zO.P));
        this.mode1 = new bZ(this, null  );
        this.option1 = new ri(this.mode1, null  );
        this.option2 = new ri(this.mode1, null  );
        this.option3 = new ri(this.mode1, null  );
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.mode2 = new bZ(this, null  ).A(1);
        this.option4 = new ri(this.mode2, null  );
        this.option5 = new ri(this.mode2, null  );
        this.option6 = new ri(this.mode2, null  );
        this.speedSlider = new bN(this, null  )
                .j(0.05)
                .B(2.0)
                .N(0.05)
                .F(0.3);
        this.slider1 = new bN(this, null  )
                .j(0.05)
                .B(3.0)
                .N(0.5)
                .F(1.1);
        this.slider2 = new bN(this, null  )
                .j(0.05)
                .B(3.0)
                .N(0.5)
                .F(1.1);
        this.slider3 = new bN(this, null  )
                .j(0.05)
                .B(3.0)
                .N(0.5)
                .F(1.1);
        this.slider4 = new bN(this, null  )
                .j(0.01)
                .B(0.1)
                .N(0.01)
                .F(0.06);
        this.slider5 = new bN(this, null  )
                .j(0.0)
                .B(2.0)
                .N(0.1)
                .F(1.0);
        this.slider6 = new bN(this, null  )
                .j(0.0)
                .B(10.0)
                .N(1.0)
                .F(5.0);

        
        
        
        
        
        
        
        
        
    }

    @EventHandler
    public void V(Y4 event) {
        long l;
        block31: {
            block34: {
                Speed uA2;
                CallSite callSite;
                long l2;
                block32: {
                    long l3;
                    block29: {
                        long l4;
                        block28: {
                            Object object;
                            block27: {
                                long l5 = l = a ^ 0x626040010FC4L;
                                l2 = l5 ^ 0x7E72BE65C39AL;
                                l3 = l5 ^ 0x5C51C8409C2EL;
                                l4 = l5 ^ 0x1BA37D086764L;
                                callSite = Speed.c("\u00fb", (long)4540319224992093082L, (long)l);
                                try {
                                    try {
                                        try {
                                            object = this;
                                            if (callSite != null) break block27;
                                            if (Speed.c("\u00d1", (Object)object, (long)4541695217959933526L, (long)l) == false) return;
                                        }
                                        catch (Pl pl) {
                                            throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                        }
                                        uA2 = this;
                                        if (callSite != null) break block28;
                                    }
                                    catch (Pl pl) {
                                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                    }
                                    object = Speed.c("\u00d1", (Object)uA2.O, (long)4543612674682092421L, (long)l);
                                }
                                catch (Pl pl) {
                                    throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                }
                            }
                            try {
                                if (!((Boolean)object).booleanValue()) {
                                    return;
                                }
                            }
                            catch (Pl pl) {
                                throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                            }
                            uA2 = this;
                        }
                        try {
                            block30: {
                                try {
                                    try {
                                        if (callSite != null) break block29;
                                        if (Speed.c("\u00d1", (Object)uA2.v, (long)4540734944503466531L, (long)l) == false) break block30;
                                    }
                                    catch (Pl pl) {
                                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                    }
                                    Object[] objectArray = new Object[1];
                                    objectArray[0] = l4;
                                    Speed.c("\u00d1", (Object)((Object)this), (Object)objectArray, (long)4542998263748476143L, (long)l);
                                    if (callSite == null) break block31;
                                }
                                catch (Pl pl) {
                                    throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                }
                            }
                            uA2 = this;
                        }
                        catch (Pl pl) {
                            throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                        }
                    }
                    try {
                        block33: {
                            try {
                                try {
                                    if (callSite != null) break block32;
                                    if (Speed.c("\u00d1", (Object)uA2.o, (long)4540734944503466531L, (long)l) == false) break block33;
                                }
                                catch (Pl pl) {
                                    throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                                }
                                Object[] objectArray = new Object[1];
                                objectArray[0] = l3;
                                Speed.c("\u00d1", (Object)((Object)this), (Object)objectArray, (long)4546466559287095184L, (long)l);
                                if (callSite == null) break block31;
                            }
                            catch (Pl pl) {
                                throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                            }
                        }
                        uA2 = this;
                    }
                    catch (Pl pl) {
                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                    }
                }
                try {
                    block35: {
                        try {
                            try {
                                if (callSite != null) break block34;
                                if (Speed.c("\u00d1", (Object)uA2.A, (long)4540734944503466531L, (long)l) == false) break block35;
                            }
                            catch (Pl pl) {
                                throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                            }
                            Object[] objectArray = new Object[1];
                            objectArray[0] = l2;
                            Speed.c("\u00d1", (Object)((Object)this), (Object)objectArray, (long)4542918433103161261L, (long)l);
                            if (callSite == null) break block31;
                        }
                        catch (Pl pl) {
                            throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                        }
                    }
                    uA2 = this;
                }
                catch (Pl pl) {
                    throw Speed.c("\u00fb", (Object)((Object)pl), (long)4544010685366010326L, (long)l);
                }
            }
            uA2.h = 0.0f;
        }
        CallSite callSite = Speed.c("\u00fb", (float)(Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)4540132525392594592L, (long)l), (long)4541269433106804274L, (long)l), (long)4543274866178668459L, (long)l) - this.state1), (float)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)4540132525392594592L, (long)l), (long)4541269433106804274L, (long)l), (long)4546818119855528685L, (long)l), (long)4546729642940057320L, (long)l);
        Speed.c("\u00fb", (long)4540917742395946204L, (long)l).s((Object)this, (TU)callSite, DC.d, (Priority)Speed.c("k", (long)4543317957702613727L, (long)l));
    }

    @EventHandler
    public void X(Y5 event) {
        block98: {
            block97: {
                block95: {
                    v0 = local2_2 = Speed.a ^ 32278171307597L;
                    local4_3 = v0 ^ 29769771304506L;
                    local6_4 = v0 ^ 136940346550421L;
                    local8_5 = Speed.c("\u00fb", (long)9118394500235498003L, (long)local2_2);
                    try {
                        try {
                            v1 = this;
                            if (local8_5 != null) break block95;
                            if (Speed.c("\u00d1", (Object)v1, (long)9119270859926263775L, (long)local2_2) == false) {
                                return;
                            }
                        }
                        catch (Pl v2) {
                            throw Speed.c("\u00fb", (Object)v2, (long)9117236865483423839L, (long)local2_2);
                        }
                    }
                    catch (Pl v3) {
                        throw Speed.c("\u00fb", (Object)v3, (long)9117236865483423839L, (long)local2_2);
                    }
                    v1 = this;
                }
                v4    = local24_6    = Speed.c("\u00d1", (Object)v1.k, (long)9118260257783237546L, (long)local2_2);
                try {
                    if (local8_5 != null) break block97;
                    if (v4    != false) {
                    }

                }
                catch (Pl v5) {
                    throw Speed.c("\u00fb", (Object)v5, (long)9117236865483423839L, (long)local2_2);
                }
                local25_7    = (CallSite)(local24_6    ^ Speed.b("n", (int)28693, (long)(4570874077813168525L ^ local2_2)));
                try {
                    if (local8_5 == null) {}

                    

                    v4    = (CallSite)(local24_6    ^ Speed.b("n", (int)5293, (long)(8305287202498624803L ^ local2_2)));
                }
                catch (Pl v6) {
                    throw Speed.c("\u00fb", (Object)v6, (long)9117236865483423839L, (long)local2_2);
                }
            }
            local25_7    = v4   ;
            try {
                if (local8_5 != null) 

                {
                    while (true) {
                        v7 = eC.b(zr.class).O((Predicate<zr>)null).O((Predicate<zr>)null).x();
                        v8    = v7;
                        v9    = v7;
                        if (local8_5 != null) break block98;
                        break;
                    }
                }

            }
            catch (Pl v10) {
                throw Speed.c("\u00fb", (Object)v10, (long)9117236865483423839L, (long)local2_2);
            }
            local24_6    = (CallSite)v8   ;
            if (!v9   ) {}
            local25_7    = (CallSite)(local24_6    ^ Speed.b("n", (int)13209, (long)(8273339575296334339L ^ local2_2)));
            try {
                if (local8_5 == null) {}

                

                v9    = local24_6   ;
                v8    = Speed.b("n", (int)32163, (long)(9166178031679198236L ^ local2_2));
            }
            catch (Pl v11) {
                throw Speed.c("\u00fb", (Object)v11, (long)9117236865483423839L, (long)local2_2);
            }
        }
        local25_7    = (CallSite)(v9    ^ v8   );
        if (local8_5 == null) {}
        block76: while (true) {
            block104: {
                block101: {
                    block102: {
                        block103: {
                            block99: {
                                block100: {
                                    local9_8    = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9119397259031447377L, (long)local2_2);
                                    try {
                                        try {
                                            v12 = Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2);
                                            if (local8_5 != null) break block99;
                                            if (Speed.c("\u00d1", (Object)v12, (long)9116379870311495016L, (long)local2_2) == false) break block100;
                                        }
                                        catch (Pl v13) {
                                            throw Speed.c("\u00fb", (Object)v13, (long)9117236865483423839L, (long)local2_2);
                                        }
                                        v14 = (Double)Speed.c("\u00d1", (Object)this.slider1, (long)9116295199553238759L, (long)local2_2);
                                        break block101;
                                    }
                                    catch (Pl v15) {
                                        throw Speed.c("\u00fb", (Object)v15, (long)9117236865483423839L, (long)local2_2);
                                    }
                                }
                                try {
                                    v16 = Speed.c("k", (long)9117736737225262889L, (long)local2_2);
                                    if (local8_5 != null) break block102;
                                    v12 = Speed.c("\u00d1", (Object)v16, (long)9118851662742941627L, (long)local2_2);
                                }
                                catch (Pl v17) {
                                    throw Speed.c("\u00fb", (Object)v17, (long)9117236865483423839L, (long)local2_2);
                                }
                            }
                            try {
                                if (!(Speed.c("\u00d1", (Object)v12, (long)9118179051260158586L, (long)local2_2) > 0.0)) break block103;
                                v14 = (Double)Speed.c("\u00d1", (Object)this.slider3, (long)9116295199553238759L, (long)local2_2);
                                break block101;
                            }
                            catch (Pl v18) {
                                throw Speed.c("\u00fb", (Object)v18, (long)9117236865483423839L, (long)local2_2);
                            }
                        }
                        v16 = Speed.c("\u00d1", (Object)this.slider2, (long)9116295199553238759L, (long)local2_2);
                    }
                    v14 = (Double)v16;
                }
                local10_9 = v14;
                try {
                    Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (double)(Speed.c("\u00fc", (Object)local9_8   , (long)9117580483066261791L, (long)local2_2) * local10_9), (double)Speed.c("\u00fc", (Object)local9_8   , (long)9119593699308953525L, (long)local2_2), (double)(Speed.c("\u00fc", (Object)local9_8   , (long)9120162684433674492L, (long)local2_2) * local10_9), (long)9116243161726876896L, (long)local2_2);
                    if (local8_5 == null) return;

                    

                    while (true) {
                        v19 = Speed.c("\u00d1", (Object)this.option2, (long)9118260257783237546L, (long)local2_2);
                        v20 = v19;
                        v21 = v19;
                        if (local8_5 != null) break block104;
                        break;
                    }
                }
                catch (Pl v22) {
                    throw Speed.c("\u00fb", (Object)v22, (long)9117236865483423839L, (long)local2_2);
                }
                local24_6    = v20;
                if (v21 == false) {}
                local25_7    = (CallSite)(local24_6    ^ Speed.b("n", (int)4409, (long)(2230022946823125148L ^ local2_2)));
                try {
                    if (local8_5 == null) {}

                    

                    v21 = local24_6   ;
                    v20 = Speed.b("n", (int)19430, (long)(3471534228630790737L ^ local2_2));
                }
                catch (Pl v23) {
                    throw Speed.c("\u00fb", (Object)v23, (long)9117236865483423839L, (long)local2_2);
                }
            }
            local25_7    = (CallSite)(v21 ^ v20);
            if (local8_5 == null) {}
            block78: while (true) {
                block110: {
                    block111: {
                        block109: {
                            block108: {
                                block107: {
                                    block106: {
                                        block105: {
                                            local9_8    = Speed.c("\u00fb", (long)9118888750132784766L, (long)local2_2).N();
                                            try {
                                                try {
                                                    v24 = local9_8   ;
                                                    if (local8_5 != null) break block105;
                                                    if (v24 instanceof zr == false) return;
                                                }
                                                catch (Pl v25) {
                                                    throw Speed.c("\u00fb", (Object)v25, (long)9117236865483423839L, (long)local2_2);
                                                }
                                                v24 = local9_8   ;
                                            }
                                            catch (Pl v26) {
                                                throw Speed.c("\u00fb", (Object)v26, (long)9117236865483423839L, (long)local2_2);
                                            }
                                        }
                                        local10_10 = v24;
                                        try {
                                            if (local8_5 != null) {
                                                return;
                                            }
                                        }
                                        catch (Pl v27) {
                                            throw Speed.c("\u00fb", (Object)v27, (long)9117236865483423839L, (long)local2_2);
                                        }
                                        local11_11 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)local9_8   , (long)9118459087868992809L, (long)local2_2), (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)local9_8   , (long)9118459087868992809L, (long)local2_2), (Object)Speed.c("\u00d1", (Object)local10_10, (long)9119715390375072264L, (long)local2_2), (long)9120282282720819571L, (long)local2_2), (double)((Double)Speed.c("\u00d1", (Object)this.slider6, (long)9116295199553238759L, (long)local2_2)), (long)9116760777961593786L, (long)local2_2), (long)9119977883503917612L, (long)local2_2);
                                        local12_12 = Speed.c("\u00fb", (Object)local10_10, (double)((Double)Speed.c("\u00d1", (Object)this.slider5, (long)9116295199553238759L, (long)local2_2)), (long)9119110247996158870L, (long)local2_2);
                                        try {
                                            try {
                                                v28 = local12_12;
                                                if (local8_5 != null) break block106;
                                                if (v28 == false) return;
                                            }
                                            catch (Pl v29) {
                                                throw Speed.c("\u00fb", (Object)v29, (long)9117236865483423839L, (long)local2_2);
                                            }
                                            v28 = Speed.c("\u00fb", (Object)Speed.c("k", (long)9118618731282445481L, (long)local2_2), (long)9118580456745612482L, (long)local2_2);
                                        }
                                        catch (Pl v30) {
                                            throw Speed.c("\u00fb", (Object)v30, (long)9117236865483423839L, (long)local2_2);
                                        }
                                    }
                                    try {
                                        try {
                                            try {
                                                if (local8_5 != null) break block107;
                                                if (v28 == false) return;
                                            }
                                            catch (Pl v31) {
                                                throw Speed.c("\u00fb", (Object)v31, (long)9117236865483423839L, (long)local2_2);
                                            }
                                            v32 = Speed.c("k", (long)9117736737225262889L, (long)local2_2);
                                            if (local8_5 != null) break block108;
                                        }
                                        catch (Pl v33) {
                                            throw Speed.c("\u00fb", (Object)v33, (long)9117236865483423839L, (long)local2_2);
                                        }
                                        v28 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)v32, (long)9118851662742941627L, (long)local2_2), (long)9115604689273823449L, (long)local2_2);
                                    }
                                    catch (Pl v34) {
                                        throw Speed.c("\u00fb", (Object)v34, (long)9117236865483423839L, (long)local2_2);
                                    }
                                }
                                if (v28 > 0) {
                                    return;
                                }
                                v32 = Speed.c("k", (long)9117736737225262889L, (long)local2_2);
                            }
                            local13_13 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)v32, (long)9117315806619856097L, (long)local2_2), (Object)Speed.c("\u00fb", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116154667915974719L, (long)local2_2), (Object)local11_11, (Object)Speed.c("k", (long)9116810707808818784L, (long)local2_2), (Object)Speed.c("k", (long)9115940954038805423L, (long)local2_2), (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9119461477596192892L, (long)local2_2), (long)9120261037808240054L, (long)local2_2);
                            try {
                                if (Speed.c("\u00d1", (Object)local13_13, (long)9116914180621467673L, (long)local2_2) != Speed.c("k", (long)9117657366939688515L, (long)local2_2)) {
                                    return;
                                }
                            }
                            catch (Pl v35) {
                                throw Speed.c("\u00fb", (Object)v35, (long)9117236865483423839L, (long)local2_2);
                            }
                            local14_14 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)local11_11, (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116154667915974719L, (long)local2_2), (long)9120282282720819571L, (long)local2_2), (long)9120489871571341515L, (long)local2_2);
                            local15_15 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9119397259031447377L, (long)local2_2);
                            local16_16 = Speed.c("\u00fb", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116154667915974719L, (long)local2_2), (Object)local15_15, (long)9119977883503917612L, (long)local2_2), (long)9119047581702958964L, (long)local2_2);
                            local17_17 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00fb", (long)9118718935471282148L, (long)local2_2), (long)9117033981404693067L, (long)local2_2), (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9117315806619856097L, (long)local2_2), (Object)local16_16, (long)9118745120544145048L, (long)local2_2), (long)9120521562439325653L, (long)local2_2), (long)9118976707262535038L, (long)local2_2);
                            try {
                                v36    = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116379870311495016L, (long)local2_2) != false ? local17_17 : (CallSite)0.79f;
                            }
                            catch (Pl v37) {
                                throw Speed.c("\u00fb", (Object)v37, (long)9117236865483423839L, (long)local2_2);
                            }
                            local18_18    = v36   ;
                            try {
                                v38    = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116379870311495016L, (long)local2_2) != false ? local17_17 : (CallSite)0.99f;
                            }
                            catch (Pl v39) {
                                throw Speed.c("\u00fb", (Object)v39, (long)9117236865483423839L, (long)local2_2);
                            }
                            local19_19    = v38   ;
                            local20_20 = Speed.c("\u00fc", (Object)local14_14, (long)9117580483066261791L, (long)local2_2) * (Double)Speed.c("\u00d1", (Object)this.slider4, (long)9116295199553238759L, (long)local2_2) * (double)local19_19    / (double)local18_18   ;
                            local22_21 = Speed.c("\u00fc", (Object)local14_14, (long)9120162684433674492L, (long)local2_2) * (Double)Speed.c("\u00d1", (Object)this.slider4, (long)9116295199553238759L, (long)local2_2) * (double)local19_19    / (double)local18_18   ;
                            try {
                                Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (double)(Speed.c("\u00fc", (Object)local15_15, (long)9117580483066261791L, (long)local2_2) + local20_20), (double)Speed.c("\u00fc", (Object)local15_15, (long)9119593699308953525L, (long)local2_2), (double)(Speed.c("\u00fc", (Object)local15_15, (long)9120162684433674492L, (long)local2_2) + local22_21), (long)9116243161726876896L, (long)local2_2);
                                if (local8_5 == null) return;

                                

                                while (true) {
                                    v40 = Speed.c("\u00d1", (Object)this.option3, (long)9118260257783237546L, (long)local2_2);
                                    v41 = v40;
                                    v42 = v40;
                                    if (local8_5 != null) break block109;
                                    break;
                                }
                            }
                            catch (Pl v43) {
                                throw Speed.c("\u00fb", (Object)v43, (long)9117236865483423839L, (long)local2_2);
                            }
                            local24_6    = v41;
                            if (v42 == false) {}
                            local25_7    = (CallSite)(local24_6    ^ Speed.b("n", (int)1123, (long)(5770597349104496096L ^ local2_2)));
                            try {
                                if (local8_5 == null) break block110;

                                

                                v42 = local24_6   ;
                                v41 = Speed.b("n", (int)9380, (long)(6241250045350153533L ^ local2_2));
                            }
                            catch (Pl v44) {
                                throw Speed.c("\u00fb", (Object)v44, (long)9117236865483423839L, (long)local2_2);
                            }
                        }
                        local25_7    = (CallSite)(v42 ^ v41);
                        try {
                            if (local8_5 == null) break block110;

                            

                            while (true) {
                                v45 = yt.F((tS)Speed.c("\u00fb", (long)9116598028642040436L, (long)local2_2));
                                if (local8_5 != null) break block111;
                                break;
                            }
                        }
                        catch (Pl v46) {
                            throw Speed.c("\u00fb", (Object)v46, (long)9117236865483423839L, (long)local2_2);
                        }
                        local24_6    = (CallSite)v45;
                        if (v45 != 0) {}
                        local25_7    = (CallSite)(local24_6    ^ Speed.b("n", (int)9457, (long)(6222072176145599865L ^ local2_2)));
                        try {
                            if (local8_5 == null) break block110;

                            

                            v45 = local24_6    ^ Speed.b("n", (int)7019, (long)(5610925484189528778L ^ local2_2));
                        }
                        catch (Pl v47) {
                            throw Speed.c("\u00fb", (Object)v47, (long)9117236865483423839L, (long)local2_2);
                        }
                    }
                    local25_7    = (CallSite)v45;
                    try {
                        if (local8_5 != null) {
                            return;
                        }
                    }
                    catch (Pl v48) {
                        throw Speed.c("\u00fb", (Object)v48, (long)9117236865483423839L, (long)local2_2);
                    }
                }
                switch (local25_7    ^ local24_6    ^ Speed.b("n", (int)19430, (long)(3471534228630790737L ^ local2_2))) {
                    case 2: {
                        continue;
                    }
                    case 1: {
                        continue block76;
                    }
                    case 5: {
                        continue;
                    }
                    case 6: {
                        continue block78;
                    }
                    case 0: {
                        continue;
                    }
                    case 8: {
                        continue;
                    }
                    case 9: {
                        return;
                    }
                    case 7: {
                        local9_8    = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9119397259031447377L, (long)local2_2);
                        try {
                            try {
                                try {
                                    v49 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9116379870311495016L, (long)local2_2);
                                    if (local8_5 != null) {}
                                    if (v49 != false) {
                                    }

                                }
                                catch (Pl v50) {
                                    throw Speed.c("\u00fb", (Object)v50, (long)9117236865483423839L, (long)local2_2);
                                }
                                Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (double)Speed.c("\u00fc", (Object)local9_8   , (long)9117580483066261791L, (long)local2_2), (double)0.419652, (double)Speed.c("\u00fc", (Object)local9_8   , (long)9120162684433674492L, (long)local2_2), (long)9116243161726876896L, (long)local2_2);
                                Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (Object)yt.u((mz)Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (long)9119397259031447377L, (long)local2_2)), (long)9115908873008266171L, (long)local2_2);
                                if (local8_5 == null) return;
                            }
                            catch (Pl v51) {
                                throw Speed.c("\u00fb", (Object)v51, (long)9117236865483423839L, (long)local2_2);
                            }

                            

                            v49 = (cfr_temp_0 = Speed.c("\u00fc", (Object)local9_8   , (long)9117580483066261791L, (long)local2_2) * Speed.c("\u00fc", (Object)local9_8   , (long)9117580483066261791L, (long)local2_2) + Speed.c("\u00fc", (Object)local9_8   , (long)9120162684433674492L, (long)local2_2) * Speed.c("\u00fc", (Object)local9_8   , (long)9120162684433674492L, (long)local2_2) - 0.04) == 0 ? 0 : (cfr_temp_0 < 0 ? -1 : 1);
                        }
                        catch (Pl v52) {
                            throw Speed.c("\u00fb", (Object)v52, (long)9117236865483423839L, (long)local2_2);
                        }

                        

                        try {
                            if (v49 >= 0) return;
                            Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)9117736737225262889L, (long)local2_2), (long)9118851662742941627L, (long)local2_2), (Object)yt.u((mz)local9_8   ), (long)9115908873008266171L, (long)local2_2);
                            return;
                        }
                        catch (Pl v53) {
                            throw Speed.c("\u00fb", (Object)v53, (long)9117236865483423839L, (long)local2_2);
                        }
                    }
                    case 3:
                    case 4: {
                        return;
                    }
                }
                break;
            }
            break;
        }
        throw null;
    }

    @EventHandler
    public void w(YV event) {
        block19: {
            YV yV2;
            long l;
            block20: {
                Object object;
                block18: {
                    CallSite callSite;
                    block16: {
                        block17: {
                            block15: {
                                Speed uA2;
                                block14: {
                                    l = a ^ 0x7D85FCEA5C1BL;
                                    callSite = Speed.c("\u00fb", (long)7844544470290563141L, (long)l);
                                    try {
                                        try {
                                            uA2 = this;
                                            if (callSite != null) break block14;
                                            if (Speed.c("\u00d1", (Object)((Object)uA2), (long)7843098299706688905L, (long)l) == false) break block15;
                                        }
                                        catch (Pl pl) {
                                            throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                                        }
                                        uA2 = this;
                                    }
                                    catch (Pl pl) {
                                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                                    }
                                }
                                try {
                                    object = Speed.c("\u00d1", (Object)uA2.u, (long)7844410434130958844L, (long)l);
                                    if (callSite != null) break block16;
                                    if (object != false) break block17;
                                }
                                catch (Pl pl) {
                                    throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                                }
                            }
                            return;
                        }
                        object = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)7844942482316088703L, (long)l), (long)7843805557419998701L, (long)l), (long)7842319385895446334L, (long)l);
                    }
                    try {
                        try {
                            try {
                                if (callSite != null) break block18;
                                if (object == false) break block19;
                            }
                            catch (Pl pl) {
                                throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                            }
                            yV2 = yV;
                            if (callSite != null) break block20;
                        }
                        catch (Pl pl) {
                            throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                        }
                        object = yt.F((tS)Speed.c("\u00d1", (Object)yV2, (long)7845075229200810501L, (long)l));
                    }
                    catch (Pl pl) {
                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)7840923361482461705L, (long)l);
                    }
                }
                if (object == false) break block19;
                yV2 = yV;
            }
            Speed.c("\u00d1", (Object)yV2, (boolean)true, (long)7841272773627003643L, (long)l);
        }
    }

    private void q(Object[] args) {
        block5: {
            long l = (Long)objectArray[0];
            long l2 = (l = a ^ l) ^ 0x713CFB98942CL;
            CallSite callSite = Speed.c("\u00fb", (long)7544790557717595180L, (long)l);
            try {
                block4: {
                    try {
                        if (Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)7545716529636331798L, (long)l), (long)7544614814347622788L, (long)l), (long)7547069002852541271L, (long)l) == false) break block4;
                        Object[] objectArray2 = new Object[1];
                        objectArray2[0] = l2;
                        Speed.c("\u00d1", (Object)((Object)this), (Object)objectArray2, (long)7547399040939159579L, (long)l);
                        if (callSite == null) break block5;
                    }
                    catch (Pl pl) {
                        throw Speed.c("\u00fb", (Object)((Object)pl), (long)7546237382273488480L, (long)l);
                    }
                }
                this.state1 = 0.0f;
            }
            catch (Pl pl) {
                throw Speed.c("\u00fb", (Object)((Object)pl), (long)7546237382273488480L, (long)l);
            }
        }
    }

    private void Q(Object[] args) {
        block54: {
            block55: {
                block52: {
                    block53: {
                        block50: {
                            block51: {
                                block48: {
                                    block49: {
                                        block46: {
                                            block47: {
                                                block44: {
                                                    block45: {
                                                        local2_2 = (Long)local1_1[0];
                                                        local2_2 = Speed.a ^ local2_2;
                                                        local4_3 = Speed.c("\u00fb", (long)-3726131828464607022L, (long)local2_2);
                                                        try {
                                                            try {
                                                                try {
                                                                    try {
                                                                        v0 = Speed.c("k", (long)-3725951573450389912L, (long)local2_2);
                                                                        if (local4_3 != null) break block44;
                                                                        if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block45;
                                                                    }
                                                                    catch (Pl v1) {
                                                                        throw Speed.c("\u00fb", (Object)v1, (long)-3726733935229341026L, (long)local2_2);
                                                                    }
                                                                    v0 = Speed.c("k", (long)-3725024736910372590L, (long)local2_2);
                                                                    if (0L > local2_2 || local4_3 != null) break block44;
                                                                }
                                                                catch (Pl v2) {
                                                                    throw Speed.c("\u00fb", (Object)v2, (long)-3726733935229341026L, (long)local2_2);
                                                                }
                                                                if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block45;
                                                            }
                                                            catch (Pl v3) {
                                                                throw Speed.c("\u00fb", (Object)v3, (long)-3726733935229341026L, (long)local2_2);
                                                            }
                                                            this.state1 = 45.0f;
                                                            return;
                                                        }
                                                        catch (Pl v4) {
                                                            throw Speed.c("\u00fb", (Object)v4, (long)-3726733935229341026L, (long)local2_2);
                                                        }
                                                    }
                                                    v0 = Speed.c("k", (long)-3725951573450389912L, (long)local2_2);
                                                }
                                                try {
                                                    try {
                                                        try {
                                                            try {
                                                                if (local4_3 != null) break block46;
                                                                if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block47;
                                                            }
                                                            catch (Pl v5) {
                                                                throw Speed.c("\u00fb", (Object)v5, (long)-3726733935229341026L, (long)local2_2);
                                                            }
                                                            v0 = Speed.c("k", (long)-3724630753153090890L, (long)local2_2);
                                                            if (local2_2 <= 0L || local4_3 != null) break block46;
                                                        }
                                                        catch (Pl v6) {
                                                            throw Speed.c("\u00fb", (Object)v6, (long)-3726733935229341026L, (long)local2_2);
                                                        }
                                                        if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block47;
                                                    }
                                                    catch (Pl v7) {
                                                        throw Speed.c("\u00fb", (Object)v7, (long)-3726733935229341026L, (long)local2_2);
                                                    }
                                                    this.state1 = -45.0f;
                                                    return;
                                                }
                                                catch (Pl v8) {
                                                    throw Speed.c("\u00fb", (Object)v8, (long)-3726733935229341026L, (long)local2_2);
                                                }
                                            }
                                            v0 = Speed.c("k", (long)-3726618953046243554L, (long)local2_2);
                                        }
                                        try {
                                            try {
                                                try {
                                                    try {
                                                        if (local4_3 != null) break block48;
                                                        if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block49;
                                                    }
                                                    catch (Pl v9) {
                                                        throw Speed.c("\u00fb", (Object)v9, (long)-3726733935229341026L, (long)local2_2);
                                                    }
                                                    v0 = Speed.c("k", (long)-3725024736910372590L, (long)local2_2);
                                                    if (0L >= local2_2 || local4_3 != null) break block48;
                                                }
                                                catch (Pl v10) {
                                                    throw Speed.c("\u00fb", (Object)v10, (long)-3726733935229341026L, (long)local2_2);
                                                }
                                                if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block49;
                                            }
                                            catch (Pl v11) {
                                                throw Speed.c("\u00fb", (Object)v11, (long)-3726733935229341026L, (long)local2_2);
                                            }
                                            this.state1 = 135.0f;
                                            return;
                                        }
                                        catch (Pl v12) {
                                            throw Speed.c("\u00fb", (Object)v12, (long)-3726733935229341026L, (long)local2_2);
                                        }
                                    }
                                    v0 = Speed.c("k", (long)-3726618953046243554L, (long)local2_2);
                                }
                                try {
                                    try {
                                        try {
                                            try {
                                                if (local4_3 != null) break block50;
                                                if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block51;
                                            }
                                            catch (Pl v13) {
                                                throw Speed.c("\u00fb", (Object)v13, (long)-3726733935229341026L, (long)local2_2);
                                            }
                                            v0 = Speed.c("k", (long)-3724630753153090890L, (long)local2_2);
                                            if (local2_2 <= 1L || local4_3 != null) break block50;
                                        }
                                        catch (Pl v14) {
                                            throw Speed.c("\u00fb", (Object)v14, (long)-3726733935229341026L, (long)local2_2);
                                        }
                                        if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block51;
                                    }
                                    catch (Pl v15) {
                                        throw Speed.c("\u00fb", (Object)v15, (long)-3726733935229341026L, (long)local2_2);
                                    }
                                    this.state1 = -135.0f;
                                    return;
                                }
                                catch (Pl v16) {
                                    throw Speed.c("\u00fb", (Object)v16, (long)-3726733935229341026L, (long)local2_2);
                                }
                            }
                            v0 = Speed.c("k", (long)-3726618953046243554L, (long)local2_2);
                        }
                        try {
                            try {
                                v17 = local4_3;
                                if (1L <= local2_2) {
                                    if (v17 != null) break block52;
                                    if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block53;
                                }

                            }
                            catch (Pl v18) {
                                throw Speed.c("\u00fb", (Object)v18, (long)-3726733935229341026L, (long)local2_2);
                            }
                            this.state1 = 180.0f;
                            return;
                        }
                        catch (Pl v19) {
                            throw Speed.c("\u00fb", (Object)v19, (long)-3726733935229341026L, (long)local2_2);
                        }
                    }
                    v0 = Speed.c("k", (long)-3725024736910372590L, (long)local2_2);
                }
                try {
                    try {
                        v17 = local4_3;

                        

                        if (v17 != null) break block54;
                        if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) == false) break block55;
                    }
                    catch (Pl v20) {
                        throw Speed.c("\u00fb", (Object)v20, (long)-3726733935229341026L, (long)local2_2);
                    }
                    this.state1 = 90.0f;
                    return;
                }
                catch (Pl v21) {
                    throw Speed.c("\u00fb", (Object)v21, (long)-3726733935229341026L, (long)local2_2);
                }
            }
            v0 = Speed.c("k", (long)-3724630753153090890L, (long)local2_2);
        }
        try {
            if (Speed.c("\u00fb", (Object)v0, (long)-3725988478021106173L, (long)local2_2) != false) {
                this.state1 = -90.0f;
                return;
            }
        }
        catch (Pl v22) {
            throw Speed.c("\u00fb", (Object)v22, (long)-3726733935229341026L, (long)local2_2);
        }
        this.state1 = 0.0f;
    }

    private void F(Object[] args) {
        block21: {
            block19: {
                block18: {
                    block17: {
                        local2_2 = (Long)local1_1[0];
                        local2_2 = Speed.a ^ local2_2;
                        local4_3 = Speed.c("\u00fb", (long)-7782716055231496346L, (long)local2_2);
                        try {
                            try {
                                try {
                                    v0 = Speed.c("\u00d1", (Object)Speed.c("\u00d1", (Object)Speed.c("k", (long)-7782920790461339044L, (long)local2_2), (long)-7784018124212403506L, (long)local2_2), (long)-7784801023030470627L, (long)local2_2);
                                    if (local4_3 != null) break block17;
                                    if (v0 == false) {
                                    }

                                }
                                catch (Pl v1) {
                                    throw Speed.c("\u00fb", (Object)v1, (long)-7785640632274932438L, (long)local2_2);
                                }
                                v2 = Speed.c("k", (long)-7782535803576788516L, (long)local2_2);
                                if (1L >= local2_2 || local4_3 != null) break block18;
                            }
                            catch (Pl v3) {
                                throw Speed.c("\u00fb", (Object)v3, (long)-7785640632274932438L, (long)local2_2);
                            }
                            v0 = Speed.c("\u00fb", (Object)v2, (long)-7782638953584141897L, (long)local2_2);
                        }
                        catch (Pl v4) {
                            throw Speed.c("\u00fb", (Object)v4, (long)-7785640632274932438L, (long)local2_2);
                        }
                    }
                    try {
                        if (v0 != false) {
                            v2 = Speed.c("k", (long)-7783856643480007002L, (long)local2_2);
                            if (1L > local2_2 || local4_3 != null) break block19;
                        }

                    }
                    catch (Pl v5) {
                        throw Speed.c("\u00fb", (Object)v5, (long)-7785640632274932438L, (long)local2_2);
                    }
                }
                try {
                    if (Speed.c("\u00fb", (Object)v2, (long)-7782638953584141897L, (long)local2_2) == false) {
                        v2 = Speed.c("k", (long)-7783532753249295102L, (long)local2_2);
                    }

                }
                catch (Pl v6) {
                    throw Speed.c("\u00fb", (Object)v6, (long)-7785640632274932438L, (long)local2_2);
                }
            }
            try {
                block20: {
                    try {
                        if (Speed.c("\u00fb", (Object)v2, (long)-7782638953584141897L, (long)local2_2) != false) break block20;
                        this.state1 = -45.0f;
                        if (local4_3 == null) break block21;
                    }
                    catch (Pl v7) {
                        throw Speed.c("\u00fb", (Object)v7, (long)-7785640632274932438L, (long)local2_2);
                    }
                }
                this.state1 = 0.0f;
            }
            catch (Pl v8) {
                throw Speed.c("\u00fb", (Object)v8, (long)-7785640632274932438L, (long)local2_2);
            }
        }
    }
}

 




