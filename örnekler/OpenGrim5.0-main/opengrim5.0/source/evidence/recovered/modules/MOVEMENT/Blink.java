 










package recovered.modules.movement;

import org.jspecify.annotations.Nullable;

 










public class Blink extends xC implements F5 {

     



     
    private final AQ toggle1;

     
    private final AQ toggle2;

     
    private final bN slider1;

     
    private final AQ toggle3;

     
    private final bN slider2;

     
    private final bE keybind1;

     



     
    private final PW state1;

     
    private mz state2;

     
    private nI state3;

     
    private mz state4;

     
    private W5 state5;

     
    private float state6;

     
    private boolean state7;

    public Blink() {
        super(eu.B(45, false, zO.P).A(false));
        this.toggle1 = new AQ(this, null  )
                .A(false);
        this.toggle2 = new AQ(this, null  )
                .A(false);
        this.slider1 = new bN(this, null  )
                .j(1.0)
                .B(1000.0)
                .N(1.0)
                .F(17.0);
        this.toggle3 = new AQ(this, null  )
                .A(false);
        this.slider2 = new bN(this, null  )
                .j(1.0)
                .B(1000.0)
                .N(1.0)
                .F(17.0);
        this.keybind1 = new bE(this, null  );

        
        
        

        
        
        
        
        
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void M(Yr event);

    @EventHandler
    
    public native void I(Yo event);

    
    private native void k(long value);

    @EventHandler
    
    public native void H(Y5 event);

    @Nullable
    
    public native oD f(cC value);

    public void x(cC x, J b, Dw c) {
        Blink h72;
        long l;
        long l2;
        block7: {
            block8: {
                l2 = a ^ 0x47AAD0937AD8L;
                l = l2 ^ 0x551168E70965L;
                CallSite callSite = Blink.b("\u00df", (long)-5047378397717027372L, (long)l2);
                try {
                    try {
                        h72 = this;
                        if (callSite != null) break block7;
                        if (Blink.b("\u00a4", (Object)((Object)h72), (long)-5050286001071424838L, (long)l2) != false) break block8;
                    }
                    catch (Pl pl) {
                        throw Blink.b("\u00df", (Object)((Object)pl), (long)-5049710698000523860L, (long)l2);
                    }
                    return;
                }
                catch (Pl pl) {
                    throw Blink.b("\u00df", (Object)((Object)pl), (long)-5049710698000523860L, (long)l2);
                }
            }
            h72 = this;
        }
        try {
            if (h72.V == null) {
                return;
            }
        }
        catch (Pl pl) {
            throw Blink.b("\u00df", (Object)((Object)pl), (long)-5049710698000523860L, (long)l2);
        }
        Blink.b("\u00a4", (Object)dw, () -> {
            l = a ^ l;
            Blink.b("\u00a4", (Object)this.state1, (float)Blink.b("\u00a4", (Object)j, (long)8338078510924554657L, (long)l), (Object)Blink.b("\u00a4", (Object)Blink.b("M", (long)8335196918113901485L, (long)l), (long)8336808127537366212L, (long)l), (long)8336215171719414210L, (long)l);
        }, (long)-5046406568689438366L, (long)l2);
    }

    
    private native void V(Object[] args);

    
    private native boolean c(long x, YW b);

    
    private native void S(Object[] args);

    
    private native void s(Object[] args);
}

 

































