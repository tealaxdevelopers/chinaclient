 










package recovered.modules.combat;

public class AutoCrystal extends xC {
    
    private final AQ activateOnKey; 
    private final bE activationKey; 
    private final AQ simulateMouse; 
    private final bJ placeDelay; 
    private final bJ breakDelay; 
    private final AQ noCountGlitch; 
    private final AQ noBounce; 
    private final AQ stopOnKill; 
    private final bN stopTime; 
    private final AQ damageTick; 
    private final AQ predictId; 

    
    private aZ D;
    private aZ c;
    private int j;
    private Set<Integer> G;
    private zD I;

    public AutoCrystal() {
        super(eu.B(28, false, zO.c));
        this.activateOnKey = new AQ(this, "Activate On Key");
        this.activationKey = new bE(this, "Activation Key");
        this.simulateMouse = new AQ(this, "Simulate Mouse");
        this.placeDelay = new bJ(this, "Place Delay"); 
        this.breakDelay = new bJ(this, "Break Delay"); 
        this.noCountGlitch = new AQ(this, "No Count Glitch");
        this.noBounce = new AQ(this, "No Bounce");
        this.stopOnKill = new AQ(this, "Stop on Kill");
        this.stopTime = new bN(this, "Stop Time"); 
        this.damageTick = new AQ(this, "Damage Tick");
        this.predictId = new AQ(this, "Predict Id");
    }

    
    public native void R();

    
    public native void W();

    @EventHandler
    
    public native void C(Y5 var1);

    
    private native void J(Object[] var1);

    
    private native void G(Object[] var1);

    
    private native boolean R(Object[] var1);

    
    private native void P(Object[] var1);

    
    private native void Y(Object[] var1);

    
    private native boolean t(Object[] var1);

    private static boolean E(int var0, char var1, char var2, CEs var3) {
        long var4 = ((long)var0 << 32 | (long)var1 << 48 >>> 32 | (long)var2 << 48 >>> 48) ^ a;
        int[] var10000 = obfuscatedCall("Ê", -6159869016699088370L, var4);
        CEK var7 = obfuscatedCall("â", var3, -6160227789337550389L, var4);
        int[] var6 = var10000;

        label33: {
            try {
                var10 = var7;
                if (var6 != null) {
                    break label33;
                }

                if (var7 == null) {
                    return false;
                }
            } catch (Pl var9) {
                throw obfuscatedCall("Ê", var9, -6160097885302583642L, var4);
            }

            var10 = var7;
        }

        try {
            boolean var11 = obfuscatedCall("â", var10, obfuscatedCall("Æ", -6159647678734175531L, var4), -6157012882781657155L, var4);
            if (var6 != null) {
                return var11;
            }

            if (var11) {
                return true;
            }
        } catch (Pl var8) {
            throw obfuscatedCall("Ê", var8, -6160097885302583642L, var4);
        }

        return false;
    }

    
    private native boolean N(Object[] var1);

    
    private native void g(Object[] var1);

    
    public AQ n() {
    return this.activateOnKey;
    }

    
    public native bE R();

    
    public AQ h() {
    return this.simulateMouse;
    }

    
    public native bJ g();

    
    public bJ f() {
    return this.breakDelay;
    }

    
    public AQ T() {
    return this.noCountGlitch;
    }

    
    public AQ Z() {
    return this.noBounce;
    }

    
    public native AQ G();

    
    public native bN N();

    
    public AQ c() {
    return this.predictId;
    }

    
    public native aZ N();

    
    public native aZ G();

}

 




















































