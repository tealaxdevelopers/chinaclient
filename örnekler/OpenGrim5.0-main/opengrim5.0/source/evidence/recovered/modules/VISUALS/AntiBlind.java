 















package recovered.modules.visuals;

public class AntiBlind extends xC {
    private final bu groupSetting;
    private final rR groupOption;
    private final rR groupOption2;
    private final rR groupOption3;
    private final rR groupOption4;
    private final rR groupOption5;
    private final rR groupOption6;
    private final rR groupOption7;
    private final rR groupOption8;
    private final rR groupOption9;
    private final bN sliderSetting;

    public AntiBlind() {
        
        super(eu.B("Anti Blind", false, zO.Z));
        this.groupSetting = new bu(this, N9.N( ));
        this.groupOption = new rR(this.groupSetting, N9.N( ));
        this.groupOption2 = new rR(this.groupSetting, N9.N( ));
        this.groupOption3 = new rR(this.groupSetting, N9.N( ));
        this.groupOption4 = new rR(this.groupSetting, N9.N( ));
        this.groupOption5 = new rR(this.groupSetting, N9.N( ));
        this.groupOption6 = new rR(this.groupSetting, N9.N( ));
        this.groupOption7 = new rR(this.groupSetting, N9.N( ));
        this.groupOption8 = new rR(this.groupSetting, N9.N( ));
        this.groupOption9 = new rR(this.groupSetting, N9.N( ));
        this.sliderSetting = new bN(this, N9.N( )).j(0.0).B(0.7).N(0.01).F(0.0).P(b);
    }

    @EventHandler(
        priority = Priority.LOW
    )
    public void z(Y7 param1) {
        block5: {
            Y7 y72;
            block4: {
                long l = a ^ 0x5BC602CBB5E5L;
                CallSite callSite = AntiBlind.b("t", (long)-8528521531292331442L, (long)l);
                try {
                    try {
                        y72 = y7;
                        if (callSite != null) break block4;
                        if (!y72.d().G(LC.Q)) break block5;
                    }
                    catch (Pl pl) {
                        throw AntiBlind.b("t", (Object)((Object)pl), (long)-8528604973406655571L, (long)l);
                    }
                    y72 = y7;
                }
                catch (Pl pl) {
                    throw AntiBlind.b("t", (Object)((Object)pl), (long)-8528604973406655571L, (long)l);
                }
            }
            y72.R().i(0.0f, -this.sliderSetting.O(), 0.0f);
        }
    }

    public bu N() {
        return this.groupSetting;
    }

    public rR J() {
        return this.groupOption;
    }

    public rR n() {
        return this.groupOption2;
    }

    public rR Q() {
        return this.groupOption3;
    }

    public rR A() {
        return this.groupOption4;
    }

    public rR z() {
        return this.groupOption5;
    }

    public rR N() {
        return this.groupOption6;
    }

    public rR E() {
        return this.groupOption7;
    }

    public rR T() {
        return this.groupOption8;
    }

    public rR P() {
        return this.groupOption9;
    }

    public bN F() {
        return this.sliderSetting;
    }

}

 




