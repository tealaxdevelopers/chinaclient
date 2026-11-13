 










package recovered.modules.combat;

import java.util.Map;

public class AutoPotion extends xC {
    
    private final bZ mode; 
    private final ri heal; 
    private final ri buff; 
    private final ri both; 
    private final bZ activation; 
    private final ri auto; 
    private final ri look; 
    private final bZ throwAngle; 
    private final ri up; 
    private final ri down; 
    private final bu buffs; 
    private final rR strength; 
    private final rR speed; 
    private final rR fireResistance; 
    private final bu healings; 
    private final rR instantHealing; 
    private final rR regeneration; 
    private final bZ regenerationTrigger; 
    private final ri noEffect; 
    private final ri threshold; 
    private final bN regenerationThreshold; 
    private final bN requiredAngle; 
    private final bZ healUntil; 
    private final ri reachesThreshold; 
    private final bN healThreshold; 
    private final ri fullHealth; 
    private final bN potionTypeDelay; 
    private final bN perPotionDelay; 

    
    private aZ v;

    public AutoPotion() {
        super(eu.B(127, false, zO.c));
        this.mode = new bZ(this, "Mode");
        this.heal = new ri(this.mode, "Heal");
        this.buff = new ri(this.mode, "Buff");
        this.both = new ri(this.mode, "Both");
        this.activation = new bZ(this, "Activation");
        this.auto = new ri(this.activation, "Auto");
        this.look = new ri(this.activation, "Look");
        this.throwAngle = new bZ(this, "Throw Angle");
        this.up = new ri(this.throwAngle, "Up");
        this.down = new ri(this.throwAngle, "Down"); 
        this.buffs = new bu(this, "Buffs");
        this.strength = new rR(this.buffs, "Strength");
        this.speed = new rR(this.buffs, "Speed");
        this.fireResistance = new rR(this.buffs, "Fire Resistance");
        this.healings = new bu(this, "Healings");
        this.instantHealing = new rR(this.healings, "Instant Healing");
        this.regeneration = new rR(this.healings, "Regeneration");
        this.regenerationTrigger = new bZ(this, "Regeneration Trigger");
        this.noEffect = new ri(this.regenerationTrigger, "No Effect");
        this.threshold = new ri(this.regenerationTrigger, "Threshold");
        this.regenerationThreshold = new bN(this, "Regeneration Threshold"); 
        this.requiredAngle = new bN(this, "Required Angle"); 
        this.healUntil = new bZ(this, "Heal Until");
        this.reachesThreshold = new ri(this.healUntil, "Reaches Threshold");
        this.healThreshold = new bN(this, "Heal Threshold"); 
        this.fullHealth = new ri(this.healUntil, "Full Health");
        this.potionTypeDelay = new bN(this, "Potion Type Delay"); 
        this.perPotionDelay = new bN(this, "Per Potion Delay"); 
    }

    
    public native void W();

    @EventHandler
    
    public native void y(Y5 var1);

    
    private native void c(Object[] var1);

    
    private native boolean c(long var1);

    
    private native boolean M(Object[] var1);

    
    private native boolean D(long var1);

    
    private native boolean l(char var1, int var2, int var3);

    
    private native PT N(Object[] var1);

    
    private native boolean n(Object[] var1);

    
    private native void d(Object[] var1);

    
    private native boolean f(Object[] var1);

    
    private native CFZ G(Object[] var1);

    
    private static boolean lambda$findPotionSource$0(CN2 arg0, Pg arg1) {
    return (CP8.h(arg1, arg0) != 0);
    }

    
    private native boolean lambda$submitThrow$0(long var1);

    
    private native Boolean lambda$new$5(long var1);

    
    private native Boolean lambda$new$4(long var1);

    
    private native Boolean lambda$new$3(char var1, int var2, short var3);

    
    private native Boolean lambda$new$2(long var1);

    
    private native Boolean lambda$new$1(long var1);

    
    private native Boolean lambda$new$0(int var1, int var2, int var3);

}

 





















































