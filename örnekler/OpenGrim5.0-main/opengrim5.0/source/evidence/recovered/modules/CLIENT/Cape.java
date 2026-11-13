 















package recovered.modules.client;

import java.util.List;

public class Cape extends xC {
    private static List<i0> S;
    private final bF keybindSetting;
    private final AQ modeSetting;
    private final bZ selectSetting;
    private final AQ modeSetting2;

    public Cape() {
        
        super(eu.B("Cape", false, zO.r));
        this.keybindSetting = new bF(this, N9.N( ));
        this.modeSetting = new AQ(this, N9.N( )).A(true);
        this.selectSetting = new bZ(this, N9.N( ));
        this.modeSetting2 = new AQ(this, N9.N( )).A(true);

        
        for (i0 entry : S) {
            new ri(this.selectSetting, N9.N(entry.Sf()));
        }
    }

    
    public native D7 Z();   

    
    public native void W();   

    
    private native String W(Object[] var1);   

    
    public native bF t();   

    
    public native AQ M();   

    
    public native bZ K();   

    
    public native AQ h();   

    
    private native  Boolean lambda$new$0(long var1);   
}

 































