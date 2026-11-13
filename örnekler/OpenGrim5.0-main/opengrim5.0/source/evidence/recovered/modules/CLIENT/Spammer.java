 















package recovered.modules.client;

import java.util.List;

public class Spammer extends xC {
    private bN sliderSetting;
    private bF keybindSetting;
    private bF keybindSetting2;
    private bF keybindSetting3;
    private bF keybindSetting4;
    private bF keybindSetting5;
    private bN sliderSetting2;
    private AQ modeSetting;
    private AQ modeSetting2;
    private AQ modeSetting3;
    private AQ modeSetting4;
    private bN sliderSetting3;
    private bN sliderSetting4;
    private AQ modeSetting5;
    private AQ modeSetting6;
    private bN sliderSetting5;
    private int j;
    private int N;
    private int A;
    private String q;

    public Spammer() {
        
        super(eu.B("Spammer", false, zO.r));
        this.sliderSetting = new bN(this, N9.N( )).N(1.0).j(1.0).B(5.0).F(1.0);
        this.keybindSetting = new bF(this, N9.N( ));
        this.keybindSetting2 = new bF(this, N9.N( ));
        this.keybindSetting3 = new bF(this, N9.N( ));
        this.keybindSetting4 = new bF(this, N9.N( ));
        this.keybindSetting5 = new bF(this, N9.N( ));
        this.sliderSetting2 = new bN(this, N9.N( )).N(0.1).j(0.1).B(60.0).F(1.0);
        this.modeSetting = new AQ(this, N9.N( )).A(true);
        this.modeSetting2 = new AQ(this, N9.N( )).A(true);
        this.modeSetting3 = new AQ(this, N9.N( )).A(false);
        this.modeSetting4 = new AQ(this, N9.N( )).A(false);
        this.sliderSetting3 = new bN(this, N9.N( )).N(1.0).j(1.0).B(256.0).F(256.0);
        this.sliderSetting4 = new bN(this, N9.N( )).N(0.1).j(0.0).B(10.0).F(1.0);
        this.modeSetting5 = new AQ(this, N9.N( )).A(false);
        this.modeSetting6 = new AQ(this, N9.N( )).A(true);
        this.sliderSetting5 = new bN(this, N9.N( )).N(1.0).j(1.0).B(256.0).F(16.0);

        
        this.keybindSetting2.visibleWhen(() -> this.lambda$new$0(0L));
        this.keybindSetting3.visibleWhen(() -> this.lambda$new$1(0L));
        this.keybindSetting4.visibleWhen(() -> this.lambda$new$2(0L));
        this.keybindSetting5.visibleWhen(() -> this.lambda$new$3(0L));
        this.sliderSetting3.visibleWhen(() -> ((AQ)this.modeSetting4).f());
        this.sliderSetting4.visibleWhen(() -> ((AQ)this.modeSetting4).f());
        this.modeSetting6.visibleWhen(() -> ((AQ)this.modeSetting5).f());
        this.sliderSetting5.visibleWhen(() -> ((AQ)this.modeSetting5).f());
    }

    
    public native void R();   

    
    public native void W();   

    
    @EventHandler
    public native void C(YY var1);   

    
    @EventHandler
    public native void e(Yr var1);   

    
    @EventHandler
    public native void Y(Yw var1);   

    
    private native void Q(Object[] var1);   

    
    private native int R(Object[] var1);   

    
    private native int T(Object[] var1);   

    
    private native List y(Object[] var1);   

    
    private native void G(Object[] var1);   

    
    private native String L(Object[] var1);   

    
    private native String q(Object[] var1);   

    
    private native void U(Object[] var1);   

    
    private native  Boolean lambda$new$3(long var1);   

    
    private native  Boolean lambda$new$2(long var1);   

    
    private native  Boolean lambda$new$1(long var1);   

    
    private native  Boolean lambda$new$0(long var1);   
}

 












































