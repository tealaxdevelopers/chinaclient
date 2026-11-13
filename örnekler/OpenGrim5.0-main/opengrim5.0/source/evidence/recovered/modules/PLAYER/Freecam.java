 










package recovered.modules.player;

import org.jspecify.annotations.Nullable;

 










public class Freecam extends xC implements F5 {

     



     
    private bN slider1;

     
    private AQ toggle1;

     
    private AQ toggle2;

     
    private AQ toggle3;

     



     
    private PW state1;

     
    private BG state2;

     
    private mz state3;

     
    private mz state4;

     
    private boolean state5;

     
    private boolean state6;

     
    private boolean state7;

     
    private boolean state8;

     
    private boolean state9;

     
    private boolean state10;

     
    private boolean state11;

     
    private TU state12;

     
    private TU state13;

    public Freecam() {
        super(eu.B(76, false, zO.z).A(false).Y(true));
        this.slider1 = new bN(this, null  )
                .j(0.1)
                .B(10.0)
                .N(1.0)
                .F(3.0);
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.toggle3 = new AQ(this, null  )
                .A(false);

        
        
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void f(Yw event);

    
    public native void F(Yh event);

    @EventHandler
    
    public native void e(YY event);

    
    private native void t(Object[] args);

    
    private native void S(Object[] args);

    @EventHandler
    public void j(Yr event) {
        this.m(false);
    }

    @EventHandler
    
    public native void q(JV event);

    @EventHandler
    public void g(YA event) {
        long l = c ^ 0x50F6AADE48D6L;
        Freecam.b("t", (Object)yA, (boolean)true, (long)6613961738943172197L, (long)l);
    }

    @EventHandler(priority = Priority.CRITICAL)
    public void r(Yj event) {
        long l = c ^ 0x41FB14205083L;
        try {
            if (!((Boolean)((Object)Freecam.b("t", (Object)this.toggle3, (long)4875865660825071941L, (long)l))).booleanValue()) {
                Freecam.b("t", (Object)yj, (boolean)true, (long)4875768000301972923L, (long)l);
            }
        }
        catch (Pl pl) {
            throw Freecam.b("\u00f8", (Object)((Object)pl), (long)4869591026793657041L, (long)l);
        }
    }

    @EventHandler
    
    public native void i(Ji event);

    @Nullable
    
    public native oD f(cC value);

    public void x(cC x, J b, Dw c) {
        Freecam u92;
        long l;
        long l2;
        block4: {
            block5: {
                l2 = c ^ 0x73E476D4AAEEL;
                l = l2 ^ 0x4AEE38F626DCL;
                CallSite callSite = Freecam.b("\u00f8", (long)-5046267127882396256L, (long)l2);
                try {
                    try {
                        u92 = this;
                        if (callSite == false) break block4;
                        if (Freecam.b("t", (Object)((Object)u92), (long)-5047218312460634580L, (long)l2) != false) break block5;
                    }
                    catch (Pl pl) {
                        throw Freecam.b("\u00f8", (Object)((Object)pl), (long)-5045877514576869188L, (long)l2);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw Freecam.b("\u00f8", (Object)((Object)pl), (long)-5045877514576869188L, (long)l2);
                }
            }
            u92 = this;
        }
        Freecam.b("t", (Object)u92.R, (Object)Freecam.b("t", (Object)Freecam.b("t", (Object)Freecam.b("\u00fa", (long)-5048114448924101492L, (long)l2), (long)-5046493270126314991L, (long)l2), (float)Freecam.b("t", (Object)j, (long)-5044339632099130434L, (long)l2), (long)-5050207831214140839L, (long)l2), (Object)Freecam.b("t", (Object)Freecam.b("\u00fa", (long)-5048114448924101492L, (long)l2), (long)-5046493270126314991L, (long)l2), (long)-5047019391671741663L, (long)l2);
        Freecam.b("t", (Object)dw, () -> {
            l = c ^ l;
            Freecam.b("t", (Object)this.state1, (float)Freecam.b("t", (Object)j, (long)-8347156698575817112L, (long)l), (Object)Freecam.b("t", (Object)Freecam.b("\u00fa", (long)-8347588734303108774L, (long)l), (long)-8349295502140141625L, (long)l), (long)-8341274243798858390L, (long)l);
        }, (long)-5061743422385467924L, (long)l2);
    }

    @EventHandler
    
    public native void M(Y4 event);

    @EventHandler(priority = Priority.LOWEST)
    public void j(Jf event) {
        this.m(false);
    }

    
    public native void w(double x, double y);

    
    public native mz L(float value);

    public TU g(float value) {
        long l = c ^ 0x1E955E4C36DFL;
        return Freecam.b("\u00f8", (float)Freecam.b("\u00f8", (float)f, (float)Freecam.b("t", (Object)this.state13, (long)2720864622381177501L, (long)l), (float)Freecam.b("t", (Object)this.state12, (long)2720864622381177501L, (long)l), (long)2720878065328997375L, (long)l), (float)Freecam.b("\u00f8", (float)f, (float)Freecam.b("t", (Object)this.state13, (long)2722688142490738608L, (long)l), (float)Freecam.b("t", (Object)this.state12, (long)2722688142490738608L, (long)l), (long)2720878065328997375L, (long)l), (long)2721636927383562237L, (long)l);
    }

    public bN x() {
        return this.slider1;
    }

    public AQ g() {
        return this.toggle1;
    }

    
    public native AQ D();

    
    public native AQ y();

    
    public native PW G();

    
    public native BG Z();

    
    public native mz a();

    
    public native mz Z();

    
    public native boolean W();

    
    public native boolean p();

    
    public native boolean V();

    
    public native boolean Q();

    
    public native boolean R();

    
    public native boolean N();

    
    public native boolean o();

    
    public native TU F();

    
    public native TU a();
}

 


















































