 










package recovered.modules.combat;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class AntiBot extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(AntiBot.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(AntiBot.class, site, args); }

    
    private final bu checks; 
    private final rR ping; 
    private final rR name; 
    private final rR ticksExisted; 
    private final bN ticksExisted2; 
    private final rR touchedGround; 
    private final bZ groundCheckMode; 
    private final ri onGround; 
    private final ri offGround; 
    private final rR sleep; 
    private final rR dead; 
    private final rR swing; 
    private final bZ swingMode; 
    private final ri mainHand; 
    private final ri offHand; 
    private final rR movement; 
    private final rR sound; 
    private final bN soundDistance; 
    private final bN minimalVolume; 
    private final rR velocity; 

    
    private Set<CEs> V;
    private Set<CEs> s;
    private Set<CEs> l;
    private Set<CEs> q;
    private Set<CEs> F;
    private List<Collection<CEs>> R;
    private Predicate<CEs> Z;
    private Predicate<CEs> G;
    private Predicate<CEs> a;
    private Predicate<CEs> o;
    private Predicate<CEs> k;
    private Predicate<CEs> J;
    private Predicate<CEs> d;
    private Predicate<CEs> r;
    private Predicate<CEs> X;

    public AntiBot() {
        super(eu.B(12, false, zO.c));
        this.checks = new bu(this, "Checks");
        this.ping = new rR(this.checks, "Ping");
        this.name = new rR(this.checks, "Name");
        this.ticksExisted = new rR(this.checks, "Ticks Existed");
        this.ticksExisted2 = new bN(this, "Ticks Existed"); 
        this.touchedGround = new rR(this.checks, "Touched Ground");
        this.groundCheckMode = new bZ(this, "Ground Check Mode");
        this.onGround = new ri(this.groundCheckMode, "On Ground");
        this.offGround = new ri(this.groundCheckMode, "Off Ground");
        this.sleep = new rR(this.checks, "Sleep");
        this.dead = new rR(this.checks, "Dead");
        this.swing = new rR(this.checks, "Swing");
        this.swingMode = new bZ(this, "Swing Mode");
        this.mainHand = new ri(this.swingMode, "Main Hand");
        this.offHand = new ri(this.swingMode, "Off Hand");
        this.movement = new rR(this.checks, "Movement");
        this.sound = new rR(this.checks, "Sound");
        this.soundDistance = new bN(this, "Sound Distance"); 
        this.minimalVolume = new bN(this, "Minimal Volume"); 
        this.velocity = new rR(this.checks, "Velocity");
    }

    @EventHandler
    
    public native void E(Ya var1);

    @EventHandler
    
    public native void x(Jm var1);

    
    protected native void R();

    
    public native void W();

    @EventHandler
    
    public native void y(Yo var1);

    
    private native void S(Object[] var1);

    @EventHandler
    
    public native void e(Y5 var1);

    
    private native void K(Object[] var1);

    
    private native void M(Object[] var1);

    public boolean c(CEs cEs) {
        boolean bl;
        block8: {
            block7: {
                AntiBot x_2;
                CallSite callSite;
                long l;
                block6: {
                    l = ab ^ 0x441C2DDE4AAEL;
                    callSite = AntiBot.c("\u00dd", (long)-283609225781136499L, (long)l);
                    try {
                        try {
                            x_2 = this;
                            if (callSite == false) break block6;
                            if (AntiBot.c("\u00f1", (Object)((Object)x_2), (long)-281528454604145702L, (long)l) == false) break block7;
                        }
                        catch (Pl pl) {
                            throw AntiBot.c("\u00dd", (Object)((Object)pl), (long)-283085079943771724L, (long)l);
                        }
                        x_2 = this;
                    }
                    catch (Pl pl) {
                        throw AntiBot.c("\u00dd", (Object)((Object)pl), (long)-283085079943771724L, (long)l);
                    }
                }
                try {
                    bl = x_2.V.contains(cEs);
                    if (callSite == false) break block8;
                    if (!bl) break block7;
                }
                catch (Pl pl) {
                    throw AntiBot.c("\u00dd", (Object)((Object)pl), (long)-283085079943771724L, (long)l);
                }
                bl = true;
                break block8;
            }
            bl = false;
        }
        return bl;
    }

    
    private native boolean lambda$record$1(mz var1, long var2, CEs var4);

    
    private native boolean lambda$record$0(long var1, CEs var3);

    
    private native void lambda$onPacket$0(Di var1, long var2);

    
    private native boolean lambda$new$6(short var1, long var2, CEs var4);

    
    private native boolean lambda$new$5(char var1, int var2, char var3, CEs var4);

    
    private native boolean lambda$new$4(long var1, CEs var3);

    
    private native boolean lambda$new$3(int var1, int var2, char var3, CEs var4);

    
    private native boolean lambda$new$2(long var1, CEs var3);

    
    private static native boolean lambda$new$1(long var0, CEs var2);

    
    private static native boolean lambda$new$0(long var0, CEs var2);

    public static void Y(int n) {
        O = n;
    }

    public static int l() {
        return O;
    }

    public static int z() {
        int n = AntiBot.l();
        if (n == 0) {
            return 119;
        }
        return 0;
    }

}

 












































