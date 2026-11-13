 










package recovered.modules.movement;

 










public class FastAccel extends xC {

     



     
    private final bN accelSlider;

     
    private final AQ toggle1;

     
    private final AQ toggle2;

    public FastAccel() {
        super(eu.B(181, false, zO.P));
        this.accelSlider = new bN(this, null  )
                .j(0.0)
                .B(100.0)
                .N(1.0)
                .F(100.0);
        this.toggle1 = new AQ(this, null  );
        this.toggle2 = new AQ(this, null  );
    }

    @EventHandler(priority = Priority.LOWEST)
    public void i(YN event) {
        Object object;
        CallSite callSite;
        long l;
        long l2;
        long l3;
        block46: {
            block44: {
                CallSite callSite2;
                CallSite callSite3;
                block45: {
                    block43: {
                        CallSite callSite4;
                        block41: {
                            block42: {
                                block40: {
                                    Object object2;
                                    block39: {
                                        Object object3;
                                        block37: {
                                            block38: {
                                                CallSite callSite5;
                                                block36: {
                                                    CallSite callSite6;
                                                    block34: {
                                                        block35: {
                                                            long l4 = l3 = a ^ 0x31F72FF67E77L;
                                                            l2 = l4 ^ 0x70FDB5ECCE50L;
                                                            l = l4 ^ 0x78410FA5E983L;
                                                            callSite3 = FastAccel.b("\u00ff", (long)-7792337346309670362L, (long)l3);
                                                            try {
                                                                callSite6 = FastAccel.b("Q", (Object)((Object)this), (long)-7795238232731627569L, (long)l3);
                                                                if (callSite3 != null) break block34;
                                                                if (callSite6 != false) break block35;
                                                            }
                                                            catch (Pl pl) {
                                                                throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                            }
                                                            return;
                                                        }
                                                        try {
                                                            callSite5 = FastAccel.b("D", (long)-7795606586603499961L, (long)l3);
                                                            if (callSite3 != null) break block36;
                                                            callSite6 = FastAccel.b("Q", (Object)FastAccel.b("Q", (Object)callSite5, (long)-7791358867149501821L, (long)l3), (long)-7791864909382904568L, (long)l3);
                                                        }
                                                        catch (Pl pl) {
                                                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                        }
                                                    }
                                                    if (callSite6 == false) {
                                                        return;
                                                    }
                                                    try {
                                                        object3 = this.toggle2;
                                                        if (callSite3 != null) break block37;
                                                        callSite5 = FastAccel.b("Q", (Object)object3, (long)-7795588669603006680L, (long)l3);
                                                    }
                                                    catch (Pl pl) {
                                                        throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                    }
                                                }
                                                try {
                                                    try {
                                                        try {
                                                            if (!((Boolean)((Object)callSite5)).booleanValue()) break block38;
                                                            object3 = FastAccel.b("Q", (Object)FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3), (long)-7791943788266356930L, (long)l3);
                                                            if (callSite3 != null) break block37;
                                                        }
                                                        catch (Pl pl) {
                                                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                        }
                                                        if (CFi.x((Pg)object3)) break block38;
                                                    }
                                                    catch (Pl pl) {
                                                        throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                    }
                                                    return;
                                                }
                                                catch (Pl pl) {
                                                    throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                                }
                                            }
                                            object3 = FastAccel.b("Q", (Object)this.toggle1, (long)-7795588669603006680L, (long)l3);
                                        }
                                        try {
                                            try {
                                                object2 = ((Boolean)object3).booleanValue();
                                                if (callSite3 != null) break block39;
                                                if (object2 == 0) break block40;
                                            }
                                            catch (Pl pl) {
                                                throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                            }
                                            object2 = FastAccel.b("Q", (Object)FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3), (long)-7792617325847005571L, (long)l3);
                                        }
                                        catch (Pl pl) {
                                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                        }
                                    }
                                    if (object2 > 0) {
                                        return;
                                    }
                                }
                                callSite = FastAccel.b("Q", (Object)yN, (long)-7792730681270364158L, (long)l3);
                                try {
                                    try {
                                        try {
                                            reference cfr_temp_0 = FastAccel.b("\u00fb", (Object)callSite, (long)-7792513464857069312L, (long)l3) - 0.0;
                                            callSite4 = cfr_temp_0 == 0 ? 0 : (cfr_temp_0 > 0 ? 1 : -1);
                                            if (callSite3 != null) break block41;
                                            if (callSite4 != false) break block42;
                                        }
                                        catch (Pl pl) {
                                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                        }
                                        reference cfr_temp_1 = FastAccel.b("\u00fb", (Object)callSite, (long)-7795513943046754131L, (long)l3) - 0.0;
                                        callSite4 = cfr_temp_1 == 0 ? 0 : (cfr_temp_1 > 0 ? 1 : -1);
                                        if (callSite3 != null) break block41;
                                    }
                                    catch (Pl pl) {
                                        throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                    }
                                    if (callSite4 != false) break block42;
                                }
                                catch (Pl pl) {
                                    throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                                }
                                return;
                            }
                            try {
                                callSite2 = FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3);
                                if (callSite3 != null) break block43;
                                callSite4 = FastAccel.b("Q", (Object)callSite2, (long)-7792811650104888002L, (long)l3);
                            }
                            catch (Pl pl) {
                                throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                            }
                        }
                        try {
                            if (callSite4 <= 0) break block44;
                            callSite2 = FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3);
                        }
                        catch (Pl pl) {
                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                        }
                    }
                    try {
                        try {
                            if (callSite3 != null) break block45;
                            if (FastAccel.b("Q", (Object)FastAccel.b("Q", (Object)callSite2, (long)-7795443762638631243L, (long)l3), (long)-7795709534588974315L, (long)l3) == false) break block44;
                        }
                        catch (Pl pl) {
                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                        }
                        callSite2 = FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3);
                    }
                    catch (Pl pl) {
                        throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                    }
                }
                try {
                    object = FastAccel.b("Q", (Object)callSite2, (long)-7791447464873482835L, (long)l3);
                    if (callSite3 != null) break block46;
                    if (!object) break block44;
                }
                catch (Pl pl) {
                    throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7791708801412289450L, (long)l3);
                }
                object = 1;
                break block46;
            }
            object = false;
        }
        boolean bl = object;
        Object[] objectArray = new Object[5];
        objectArray[4] = bl;
        objectArray[3] = Float.valueOf((float)FastAccel.b("Q", (Object)yN, (long)-7792422061600417524L, (long)l3));
        objectArray[2] = Float.valueOf((float)FastAccel.b("\u00fb", (Object)callSite, (long)-7795513943046754131L, (long)l3));
        objectArray[1] = l2;
        objectArray[0] = Float.valueOf((float)FastAccel.b("\u00fb", (Object)callSite, (long)-7792513464857069312L, (long)l3));
        CallSite callSite7 = FastAccel.b("\u00ff", (Object)objectArray, (long)-7792158081881890916L, (long)l3);
        Object[] objectArray2 = new Object[5];
        objectArray2[4] = l;
        objectArray2[3] = Float.valueOf((float)(FastAccel.b("Q", (Object)this.accelSlider, (long)-7792114243861642799L, (long)l3) / 100.0f));
        objectArray2[2] = (double)callSite7;
        objectArray2[1] = yN;
        objectArray2[0] = FastAccel.b("Q", (Object)FastAccel.b("Q", (Object)FastAccel.b("D", (long)-7795606586603499961L, (long)l3), (long)-7791358867149501821L, (long)l3), (long)-7791590217503483855L, (long)l3);
        CallSite callSite8 = FastAccel.b("\u00ff", (Object)objectArray2, (long)-7791382259907192841L, (long)l3);
        FastAccel.b("Q", (Object)yN, (Object)callSite8, (long)-7792043037905996637L, (long)l3);
    }

    static double r(Object[] args) {
        float x = (Float) args[0];
        float speed = (Float) args[2];
        float factor = (Float) args[3];
        boolean boost = (Boolean) args[4];

        float length = (float) Math.sqrt(x * x + speed * speed);
        float scale = factor / Math.max(1.0F, length);
        float scaledX = x * scale;
        float scaledZ = speed * scale;

        double base = Math.sqrt(scaledX * scaledX + scaledZ * scaledZ);
        double result = base;
        
        
        int iterations =   1;
        for (int i = 0; i < iterations; i++) {
            result = result * 0.546 + base;
        }
        return boost ? result + 0.2 : result;
    }

    static mz z(Object[] args) {
        double d;
        double d2;
        reference local12_8;
        reference local10_7;
        CallSite callSite;
        mz mz2;
        double d3;
        long l;
        float f;
        block15: {
            double d4;
            CallSite callSite2;
            block14: {
                Object object;
                block13: {
                    YN yN = (YN)objectArray[1];
                    f = ((Float)objectArray[3]).floatValue();
                    l = (Long)objectArray[4];
                    d3 = (Double)objectArray[2];
                    mz2 = (mz)objectArray[0];
                    l = a ^ l;
                    callSite = FastAccel.b("Q", (Object)yN, (long)-7494459683945153624L, (long)l);
                    local10_7 = FastAccel.b("\u00fb", (Object)mz2, (long)-7495845553230709470L, (long)l) + FastAccel.b("\u00fb", (Object)callSite, (long)-7495845553230709470L, (long)l);
                    local12_8 = FastAccel.b("\u00fb", (Object)mz2, (long)-7497715774386801521L, (long)l) + FastAccel.b("\u00fb", (Object)callSite, (long)-7497715774386801521L, (long)l);
                    callSite2 = FastAccel.b("\u00ff", (long)-7494543808161333756L, (long)l);
                    d2 = Math.hypot((double)local10_7, (double)local12_8);
                    try {
                        try {
                            try {
                                object = FastAccel.b("Q", (Object)yN, (long)-7497569808418926395L, (long)l);
                                if (callSite2 != null) break block13;
                                if (object != false) return callSite;
                            }
                            catch (Pl pl) {
                                throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
                            }
                            d4 = d2;
                            if (1L > l || callSite2 != null) break block14;
                        }
                        catch (Pl pl) {
                            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
                        }
                        double d5 = d4 - 0.0;
                        object = d5 == 0.0 ? 0 : (d5 > 0.0 ? 1 : -1);
                    }
                    catch (Pl pl) {
                        throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
                    }
                }
                if (object == false) return callSite;
                d4 = d2;
            }
            try {
                try {
                    double d = d4 - d3;
                    d = d == 0.0 ? 0 : (d > 0.0 ? 1 : -1);
                    if (l >= 8975968057677879572L || callSite2 != null) break block15;
                    if (d > 0) return callSite;
                }
                catch (Pl pl) {
                    throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
                }
                float f2 = f - 0.0f;
                d = f2 == 0.0f ? 0 : (f2 > 0.0f ? 1 : -1);
            }
            catch (Pl pl) {
                throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
            }
        }
        try {
            if (d == false) {
                return callSite;
            }
        }
        catch (Pl pl) {
            throw FastAccel.b("\u00ff", (Object)((Object)pl), (long)-7495031817170704268L, (long)l);
        }
        double d7 = d2 + (d3 - d2) * (double)f;
        return new mz((double)(local10_7 / d2 * d7 - FastAccel.b("\u00fb", (Object)mz2, (long)-7495845553230709470L, (long)l)), (double)FastAccel.b("\u00fb", (Object)callSite, (long)-7495072915840341719L, (long)l), (double)(local12_8 / d2 * d7 - FastAccel.b("\u00fb", (Object)mz2, (long)-7497715774386801521L, (long)l)));
    }
}

 




