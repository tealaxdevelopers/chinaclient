 
















package recovered.modules.combat;

import org.jspecify.annotations.Nullable;

public class WindChargeDeflect extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(WindChargeDeflect.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(WindChargeDeflect.class, site, args); }

    private final AQ boolSetting;
    private final AQ boolSetting2;
    private final AV sectionAV;
    private QQ p;

    public WindChargeDeflect() {
        super(eu.B("Wind Charge Deflect", false, zO.c));
        
    }

    @EventHandler
    public native void u(Y4 var1);   

    @EventHandler(priority = Priority.LOWEST)
    public native void i(Y5 var1);   

    private boolean e(Object[] var1) {
        boolean bl;
        long l = (Long)objectArray[0];
        l = a ^ l;
        try {
            bl = WindChargeDeflect.b("\u00f0", (long)8680387254110415396L, (long)l).N() != null;
        }
        catch (Pl pl) {
            throw WindChargeDeflect.b("\u00f0", (Object)((Object)pl), (long)8676697262312744771L, (long)l);
        }
        return bl;
    }

    @Nullable
    private native QQ C(Object[] var1);   

    @Nullable
    private QQ e(int var1, int var2, char var3, ff var4) {
        QQ qQ;
        long l;
        long l2 = l = ((long)n << 32 | (long)n2 << 48 >>> 32 | (long)c << 48 >>> 48) ^ a;
        long l3 = l2 ^ 0x4D803CC42392L;
        long l4 = l2 ^ 0x596880DF19EEL;
        int n3 = (int)(l4 >>> 48);
        int n4 = (int)(l4 << 16 >>> 32);
        int n5 = (int)(l4 << 48 >>> 48);
        TU tU = WindChargeDeflect.b("\u00f0", (long)-774498123624281377L, (long)l).y();
        CallSite callSite = WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f0", (Object)ff2, (long)-767119341486837279L, (long)l), (Object)WindChargeDeflect.b("\u00e6", (long)-773658872964566828L, (long)l), (long)-765827213428703149L, (long)l), (int)WindChargeDeflect.a("f", (int)20627, (long)(0x33A3D49504EE954DL ^ l)), (long)-767245807713565142L, (long)l), (double)((double)(WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00e6", (long)-767204451977392782L, (long)l), (long)-766513414363032008L, (long)l), (long)-773785051728116541L, (long)l) - WindChargeDeflect.a("f", (int)10345, (long)(0x1E608A3249F26D9AL ^ l)))), (long)-766220732679017236L, (long)l);
        CallSite callSite2 = WindChargeDeflect.b("\u00f0", (Object)callSite, (long)-774399048769216011L, (long)l);
        Object[] objectArray = new Object[6];
        objectArray[5] = l3;
        objectArray[4] = arg_0 -> this.lambda$predictTarget$0((short)n3, n4, tU, n5, arg_0);
        objectArray[3] = (double)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00e6", (long)-767204451977392782L, (long)l), (long)-774603912744060156L, (long)l), (long)-772958895085958000L, (long)l);
        objectArray[2] = WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00f3", (Object)WindChargeDeflect.b("\u00e6", (long)-767204451977392782L, (long)l), (long)-774603912744060156L, (long)l), (long)-766674694514305514L, (long)l);
        objectArray[1] = WindChargeDeflect.b("\u00f3", (Object)ff2, (long)-773871531783429604L, (long)l);
        objectArray[0] = callSite2;
        TU tU2 = JI.f((Object[])objectArray);
        try {
            qQ = tU2 == null ? null : new QQ(ff2, tU2);
        }
        catch (Pl pl) {
            throw WindChargeDeflect.b("\u00f0", (Object)((Object)pl), (long)-765684115336402315L, (long)l);
        }
        return qQ;
    }

    private native boolean i(Object[] var1);   

    private native boolean r(Object[] var1);   
}

 






























