 















package recovered.modules.visuals;

public class Glow extends xC {
    private final AB boolSetting;

    public Glow() {
        
        super(eu.B("Glow", false, zO.Z).Y(true));
        this.boolSetting = new AB(this).U(true).G(true);
    }

    public boolean P(SI param1) {
        O3 entity = cB.M().j(param1);
        return entity != null && this.boolSetting.f(entity);
    }

}

 




