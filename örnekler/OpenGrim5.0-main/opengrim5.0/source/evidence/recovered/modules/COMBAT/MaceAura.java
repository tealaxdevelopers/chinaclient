 










package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class MaceAura extends xC implements zC, F5 {
    
    private final bN minFallDistance; 
    private final bv targets; 
    private final bu targetOptions; 
    private final rR ignoreFriends; 
    private final rR ignoreNaked; 
    private final rR ignoreInDamageTick; 
    private final b2 ignoreInDamageTick2; 
    private final bN hitDistance; 
    private final AQ changeArmor; 

    
    private Aw f;
    private bt M;
    private AV G;
    private A5 a;
    private Fc g;
    private d3 r;
    private zr E;

    public MaceAura() {
        super(eu.B(120, false, zO.c));
        this.minFallDistance = new bN(this, "Min Fall Distance"); 
        this.targets = new bv(this, "Targets");
        this.targetOptions = new bu(this, "Target Options");
        this.ignoreFriends = new rR(this.targetOptions, "Ignore Friends");
        this.ignoreNaked = new rR(this.targetOptions, "Ignore Naked");
        this.ignoreInDamageTick = new rR(this.targetOptions, "Ignore In Damage Tick");
        this.ignoreInDamageTick2 = new b2(this, "Ignore In Damage Tick");
        this.hitDistance = new bN(this, "Hit Distance"); 
        this.changeArmor = new AQ(this, "Change Armor");
        this.f = new Aw(this);
        this.M = new bt(this);
        this.G = new AV(this);
        this.g = new Fc();
        this.r = new d3();
    }

    
    public native void W();

    @Nullable
    public oD f(cC var1) {
        try {
            if (var1 == obfuscatedCall("G", 8336907111658803517L, 0x1ed646f673bcL)) {
                return obfuscatedCall("G", 8334180714206656721L, 0x1ed646f673bcL);
            }
        } catch (Pl var4) {
            throw obfuscatedCall("À", var4, 8334117187898197633L, 0x1ed646f673bcL);
        }

        return null;
    }

    public void x(cC var1, J var2, Dw var3) {
        obfuscatedCall("o", this.a, obfuscatedCall("o", var3, -5047584210623546337L, 0x2febd8b1b9e4L), -5050163344354609037L, 0x2febd8b1b9e4L);
    }

    @EventHandler
    
    public native void u(Yr var1);

    @EventHandler
    
    public native void e(Y4 var1);

    @EventHandler
    
    public native void a(Y5 var1);

    
    public native boolean S();

    
    public native dy l();

    
    public native boolean O();

    
    public native float J();

    
    private native void e(Object[] var1);

    
    private native mz r(Object[] var1);

    
    private native void k(Object[] var1);

    
    private native CJA R(Object[] var1);

    
    private native void i(Object[] var1);

    
    private native boolean W(Object[] var1);

    
    private native void s(Object[] var1);

    
    private native void T(Object[] var1);

    private boolean f(Object[] var1) {
        int var4 = (Integer)var1[0];
        int var2 = (Integer)var1[2];
        int var3 = (Integer)var1[1];
        long var5 = ((long)var4 << 32 | (long)var3 << 48 >>> 32 | (long)var2 << 48 >>> 48) ^ b;
        boolean var7 = obfuscatedCall("À", -8708382062749016673L, var5);

        try {
            double var9;
            int var10000 = (
                        var9 = obfuscatedCall("o", obfuscatedCall("o", obfuscatedCall("G", -8702730666774557638L, var5), -8707765421357099831L, var5), -8709917349700315582L, var5)
                            - obfuscatedCall("o", this.minFallDistance, -8708112358239512490L, var5)
                    )
                    == 0.0
                ? 0
                : (var9 < 0.0 ? -1 : 1);
            if (!var7) {
                return (boolean)var10000;
            }

            if (var10000 >= 0) {
                return (boolean)1;
            }
        } catch (Pl var8) {
            throw obfuscatedCall("À", var8, -8709491769920278008L, var5);
        }

        return (boolean)0;
    }

    
    private native boolean v(Object[] var1);

    
    private native boolean X(Object[] var1);

    
    private native zr u(Object[] var1);

    
    private native float S(Object[] var1);

    
    private void E(Object[] arg0) {
    if (this.g != 0) {
    this.g.A();
    this.E = 0;
    }
    }

    
    public zr N() {
    return this.E;
    }

}

 













































