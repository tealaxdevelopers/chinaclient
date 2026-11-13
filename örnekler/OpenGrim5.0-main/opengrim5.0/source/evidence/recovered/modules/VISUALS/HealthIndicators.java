 















package recovered.modules.visuals;

public class HealthIndicators extends xC {
    private final AB boolSetting;
    private final bN sliderSetting;
    private final AQ modeSetting;

    public HealthIndicators() {
        
        super(eu.B("Health Indicators", false, zO.Z));
        this.boolSetting = new AB(this).U(true).p(true);
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(30.0).F(10.0);
        this.modeSetting = new AQ(this, N9.N( )).A(false);

        
        this.boolSetting.H().O();
    }

    @EventHandler
    public void s(YQ param1) {
        block15: {
            SI sI;
            SI sI2;
            CallSite callSite;
            long l;
            block14: {
                l = b ^ 0x391C6EE72FA8L;
                callSite = HealthIndicators.b("H", (long)-3893739584284713474L, (long)l);
                try {
                    if (ia.N().z().B()) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
                }
                sI2 = yQ.A();
                try {
                    try {
                        sI = sI2;
                        if (callSite != null) break block14;
                        if (!(sI instanceof CEs)) return;
                    }
                    catch (Pl pl) {
                        throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
                    }
                    sI = sI2;
                }
                catch (Pl pl) {
                    throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
                }
            }
            CEs cEs = (CEs)sI;
            try {
                if (callSite != null) {
                    return;
                }
            }
            catch (Pl pl) {
                throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
            }
            sI2 = cB.M().j((SI)cEs);
            try {
                try {
                    if (sI2 != null && this.f((O3)sI2)) break block15;
                    return;
                }
                catch (Pl pl) {
                    throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
                }
            }
            catch (Pl pl) {
                throw HealthIndicators.b("H", (Object)((Object)pl), (long)-3893785568518354510L, (long)l);
            }
        }
        yQ.J(this.sliderSetting.c(), ((Boolean)this.modeSetting.f()).booleanValue());
    }

}

 




