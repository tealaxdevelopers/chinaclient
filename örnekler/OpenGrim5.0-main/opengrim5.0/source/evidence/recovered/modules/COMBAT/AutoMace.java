 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class AutoMace extends xC implements zC, F5 {
    
    private final bN fallDistance; 
    private final bJ cps; 
    private final AQ simulateMouse; 
    private final AQ workWithMaceSwap; 
    private final AQ autoAim; 
    private final AQ cancelWhileGliding; 
    private final AQ cancelInScreens; 
    private final bv target; 
    private final bu targetOptions; 
    private final rR ignoreFriends; 
    private final rR ignoreNaked; 
    private final rR ignoreWalls; 
    private final bN range; 
    private final bN limitFOV; 
    private final AQ randomize; 

    
    private Aw X;
    private AV b;
    private bt w;
    private b2 u;
    private A5 z;
    private d3 R;
    private Fc d;
    private Sz p;
    private zr k;

    public AutoMace() {
        super(eu.B(172, false, zO.c));
        this.fallDistance = new bN(this, "Fall Distance");
        this.cps = new bJ(this, "CPS");
        this.simulateMouse = new AQ(this, "Simulate Mouse");
        this.workWithMaceSwap = new AQ(this, "Work With Mace Swap");
        this.autoAim = new AQ(this, "Auto Aim");
        this.cancelWhileGliding = new AQ(this, "Cancel While Gliding");
        this.cancelInScreens = new AQ(this, "Cancel In Screens");
        this.target = new bv(this, "Target");
        this.targetOptions = new bu(this, "Target Options");
        this.ignoreFriends = new rR(this, "Ignore Friends");
        this.ignoreNaked = new rR(this, "Ignore Naked");
        this.ignoreWalls = new rR(this, "Ignore Walls");
        this.range = new bN(this, "Range");
        this.limitFOV = new bN(this, "Limit FOV");
        this.randomize = new AQ(this, "Randomize");
    }

    
    public native void W();

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == obfuscatedCall("Ï", 8335104881869071278L, 0x1ed646f673bcL)) {
                return obfuscatedCall("Ï", 8332219469549719822L, 0x1ed646f673bcL);
            }
        } catch (Pl var4) {
            throw obfuscatedCall("Æ", var4, 8333898592174901253L, 0x1ed646f673bcL);
        }

        return null;
    }

    public void x(cC var1, J var2, Dw var3) {
        obfuscatedCall("Ô", this.z, obfuscatedCall("Ô", var3, -5045613656301589336L, 0x2febd8b1b9e4L), -5044954277499313995L, 0x2febd8b1b9e4L);
    }

    
    public native void y(Y4 var1);

    @EventHandler
    
    public native void C(Y5 var1);

    @EventHandler
    
    public native void v(Yr var1);

    
    public native zr N();

    
    public native dy l();

    @Nullable
    
    public native dy V(double var1);

    
    public native boolean O();

    
    public native float J();

    
    public native boolean n();

    
    public native boolean S();

    @EventHandler
    public void x(Ya var1) {
        this.I(new Object[]{var4});
    }

    
    private native zr G(Object[] var1);

    
    private native zr p(Object[] var1);

    
    private native NY M(Object[] var1);

    @Nullable
    
    private native dy k(Object[] var1);

    
    private native boolean l(Object[] var1);

    
    private native boolean A(Object[] var1);

    private boolean x(Object[] param1) {
        Object object;
        block8: {
            block7: {
                CallSite callSite;
                long l;
                block6: {
                    l = (Long)objectArray[0];
                    l = c ^ l;
                    callSite = AutoMace.d("\u00c6", (long)-8102299485986188355L, (long)l);
                    try {
                        try {
                            object = AutoMace.d("\u00d4", (Object)AutoMace.d("\u00d4", (Object)AutoMace.d("\u00cf", (long)-8103784862285411330L, (long)l), (long)-8103019154013451952L, (long)l), (long)-8105818123720472589L, (long)l);
                            if (callSite == false) break block6;
                            if (object == false) break block7;
                        }
                        catch (Pl pl) {
                            throw AutoMace.d("\u00c6", (Object)((Object)pl), (long)-8104854524066302937L, (long)l);
                        }
                        object = AutoMace.d("\u00d4", (Object)this.X, (Object)AutoMace.d("\u00d4", (Object)AutoMace.d("\u00d4", (Object)AutoMace.d("\u00d4", (Object)AutoMace.d("\u00cf", (long)-8103784862285411330L, (long)l), (long)-8103019154013451952L, (long)l), (long)-8104913540660918240L, (long)l), (long)-8105282918132425479L, (long)l), (long)-8102244866907785978L, (long)l);
                    }
                    catch (Pl pl) {
                        throw AutoMace.d("\u00c6", (Object)((Object)pl), (long)-8104854524066302937L, (long)l);
                    }
                }
                try {
                    if (callSite == false) break block8;
                    if (object == false) break block7;
                }
                catch (Pl pl) {
                    throw AutoMace.d("\u00c6", (Object)((Object)pl), (long)-8104854524066302937L, (long)l);
                }
                object = true;
                break block8;
            }
            object = false;
        }
        return (boolean)object;
    }

    
    private native boolean i(Object[] var1);

    
    private native void I(Object[] var1);

    
    private void e(Object[] arg0) {
    if (this.d != 0) {
    this.d.A();
    this.k = 0;
    }
    }

    
    private native void k(Object[] var1);

    
    public native bN N();

    
    public native bJ j();

    
    public native AQ h();

    
    public native AQ v();

    
    public AQ E() {
    return this.autoAim;
    }

    
    public AQ r() {
    return this.cancelWhileGliding;
    }

    
    public native AQ L();

    
    public native Aw I();

    
    public native bv j();

    
    public native bu L();

    
    public native rR A();

    
    public native rR W();

    
    public rR T() {
    return this.ignoreWalls;
    }

    
    public native AV N();

    
    public bt Z() {
    return this.w;
    }

    
    public native b2 I();

    
    public native bN C();

    
    public native A5 O();

    
    public bN Y() {
    return this.limitFOV;
    }

    
    public native AQ C();

    
    public native d3 h();

    
    public Fc s() {
    return this.d;
    }

    
    public Sz u() {
    return this.p;
    }

}

 









































































