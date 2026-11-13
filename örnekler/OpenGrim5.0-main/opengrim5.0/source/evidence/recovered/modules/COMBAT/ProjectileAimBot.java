 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;
import java.util.function.Predicate;

public class ProjectileAimBot extends xC implements F5 {
    
    private final AQ ignoreWalls; 
    private final AQ ignoreFriends; 
    private final AQ renderPrediction; 
    private final AQ filled; 

    
    private A5 D;
    private AG k;
    private AG w;
    private X z;
    private CEs E;

    public ProjectileAimBot() {
        super(eu.B(111, false, zO.c));
        this.ignoreWalls = new AQ(this, "Ignore Walls");
        this.ignoreFriends = new AQ(this, "Ignore Friends");
        this.renderPrediction = new AQ(this, "Render Prediction");
        this.filled = new AQ(this, "Filled");
        this.z = new X(0);
    }

    @EventHandler
    
    public native void O(Y5 var1);

    @Nullable
    
    public native oD f(cC var1);

    public void x(cC param1, J param2, Dw param3) {
        CallSite callSite;
        long l;
        block32: {
            TU tU;
            block33: {
                ProjectileAimBot h22;
                CallSite callSite2;
                CallSite callSite3;
                long l2;
                block30: {
                    block31: {
                        long l3 = l = a ^ 0x7BEB46E0F648L;
                        long l4 = l3 ^ 0x168DB7495621L;
                        l2 = l3 ^ 0x1F7D115A615FL;
                        callSite3 = ProjectileAimBot.b("\u00ed", (long)-5046298295584152600L, (long)l);
                        try {
                            if (cC2 == ProjectileAimBot.b("w", (long)-5050073725242671222L, (long)l)) {
                                ProjectileAimBot.b("C", (Object)this.D, (Object)ProjectileAimBot.b("C", (Object)dw, (long)-5045938257518664865L, (long)l), (long)-5047615041889888045L, (long)l);
                                return;
                            }
                        }
                        catch (Pl pl) {
                            throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                        }
                        try {
                            if (ProjectileAimBot.b("C", (Object)((Object)this), (long)-5044243156826493748L, (long)l) == false) {
                                return;
                            }
                        }
                        catch (Pl pl) {
                            throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                        }
                        callSite2 = ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (long)-5050187681521327354L, (long)l), (long)-5047468748751486541L, (long)l);
                        try {
                            try {
                                h22 = this;
                                if (callSite3 != false) break block30;
                                Object[] objectArray = new Object[2];
                                objectArray[1] = l4;
                                objectArray[0] = callSite2;
                                if (h22.o(objectArray)) break block31;
                            }
                            catch (Pl pl) {
                                throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                            }
                            return;
                        }
                        catch (Pl pl) {
                            throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                        }
                    }
                    h22 = this;
                }
                try {
                    if (h22.E == null) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                }
                CallSite callSite4 = ProjectileAimBot.b("\u00ed", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (Object)callSite2, (long)-5046969828180942483L, (long)l);
                CallSite callSite5 = ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (long)-5050241468438777226L, (long)l), (double)0.0, (double)(-ProjectileAimBot.b("C", (Object)callSite4, (long)-5047935328594659788L, (long)l)), (double)0.0, (long)-5044822414977070123L, (long)l);
                CallSite callSite6 = ProjectileAimBot.b("\u00ed", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (Object)callSite4, (long)-5046365283682543384L, (long)l);
                CallSite callSite7 = ProjectileAimBot.b("\u00ed", (Object)callSite4, (Object)callSite5, (Object)callSite6, (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)this.E, (long)-5050140381328973406L, (long)l), (long)-5048343573103731607L, (long)l), (long)-5047688589493687646L, (long)l);
                try {
                    if (callSite7 == null) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                }
                Object[] objectArray = new Object[3];
                objectArray[2] = (int)ProjectileAimBot.b("C", (Object)callSite7, (long)-5049846790212312483L, (long)l);
                objectArray[1] = l2;
                objectArray[0] = this.E;
                callSite = ProjectileAimBot.b("C", (Object)((Object)this), (Object)objectArray, (long)-5046193858263336824L, (long)l);
                CallSite callSite8 = ProjectileAimBot.b("\u00ed", (Object)callSite4, (Object)callSite5, (Object)callSite6, (Object)ProjectileAimBot.b("C", (Object)callSite, (long)-5048343573103731607L, (long)l), (long)-5047688589493687646L, (long)l);
                if (callSite3 == false) {
                    callSite7 = callSite8;
                    try {
                        if (callSite7 == null) {
                            return;
                        }
                    }
                    catch (Pl pl) {
                        throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                    }
                    callSite8 = callSite7;
                }
                CallSite callSite9 = ProjectileAimBot.b("C", (Object)callSite8, (long)-5049943803998808109L, (long)l);
                try {
                    if (ProjectileAimBot.b("C", (Object)this.D, (Object)callSite9, (long)-5048223771391266503L, (long)l) == false) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                }
                float f = 0.04f;
                CallSite callSite10 = ProjectileAimBot.b("\u00ed", (float)f, (float)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (long)-5044709496756710844L, (long)l), (float)ProjectileAimBot.b("C", (Object)callSite9, (long)-5044946800353656417L, (long)l), (long)-5049701402786860516L, (long)l);
                CallSite callSite11 = ProjectileAimBot.b("\u00ed", (float)f, (float)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (long)-5047358392366556553L, (long)l), (float)ProjectileAimBot.b("C", (Object)callSite9, (long)-5046780995806805251L, (long)l), (long)-5049701402786860516L, (long)l);
                tU = this.z.h((TU)ProjectileAimBot.b("\u00ed", (Object)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l), (long)-5048260569171189372L, (long)l), (TU)ProjectileAimBot.b("\u00ed", (float)callSite10, (float)callSite11, (long)-5049893469470376750L, (long)l));
                try {
                    try {
                        if (callSite3 != false) break block32;
                        if (tU != null) break block33;
                    }
                    catch (Pl pl) {
                        throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
                }
            }
            tU.O((SI)ProjectileAimBot.b("C", (Object)ProjectileAimBot.b("w", (long)-5048036165675479015L, (long)l), (long)-5046524109600058260L, (long)l));
        }
        try {
            if (((Boolean)((Object)ProjectileAimBot.b("C", (Object)this.renderPrediction, (long)-5047508111413201987L, (long)l))).booleanValue()) {
                ProjectileAimBot.b("\u00ed", (Object)callSite, (Object)ProjectileAimBot.b("C", (Object)this.k, (long)-5046021782492858969L, (long)l), (Object)ProjectileAimBot.b("C", (Object)this.w, (long)-5046021782492858969L, (long)l), (boolean)((Boolean)((Object)ProjectileAimBot.b("C", (Object)this.filled, (long)-5047508111413201987L, (long)l))), (long)-5046088701894162006L, (long)l);
            }
        }
        catch (Pl pl) {
            throw ProjectileAimBot.b("\u00ed", (Object)((Object)pl), (long)-5046663869107027258L, (long)l);
        }
    }

    
    private native boolean o(Object[] var1);

    private W5 m(Object[] var1) {
         



































        throw new IllegalStateException("Decompilation failed");
    }

}

 



























