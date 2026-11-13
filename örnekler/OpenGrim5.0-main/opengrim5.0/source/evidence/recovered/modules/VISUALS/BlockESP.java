 






 


package recovered.modules.visuals;

import a.CFY;
import a.W5;
import a.mz_2;
import a.pl_0;
import a.z1_0;
import a.zr_2;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class BlockESP {
    private final CFY k;
    private int c;
    private int h;
    private int A;
    private mz_2 n;
    private int d;
    private int U;
    private int t;
    private W5 W;
    static   boolean s;
    private static long a;
    private static String b;
    private static long[] e;
    private static ConcurrentMap f;
    private static Map g;
    private static Object[] i;
    private static String[] j;

    public BlockESP() {
        long l = a ^ 0x21C689483726L;
        this.k = new CFY();
        this.c = (int)BlockESP.a("b", (int)16219, (long)(0x4E5D991B78A5D9C4L ^ l));
        this.A = (int)BlockESP.a("b", (int)7329, (long)(0x13A2BA2C8DFC7A3FL ^ l));
        this.d = (int)BlockESP.a("b", (int)16219, (long)(0x4E5D991B78A5D9C4L ^ l));
    }

    public native int F(int var1);

    public native mz_2 Q();

    public native W5 u(zr_2 var1, int var2);

    private static native   boolean lambda$targetBoxIn$0(z1_0 var0);

    static {
         
        BlockESP._54808b41f72782448aeccfcd147ebb3f();
    }

    private static native pl_0 a(pl_0 var0);

    private static native String a(byte[] var0);

    private static native int a(int var0, long var1);

    private static native int a(int var0, long var1, int var3, int var4, long var5);

    private static native int a(MethodHandles.Lookup var0, MutableCallSite var1, String var2, Object[] var3);

    private static native CallSite a(MethodHandles.Lookup var0, String var1, MethodType var2);

    private static native int a(long var0, long var2);

    private static native void a();

    private static native Class b(long var0, long var2);

    private static native Field a(Class var0, String var1, Class var2);

    private static native Field b(Class var0, String var1, Class var2);

    private static native Field c(long var0, long var2);

    private static native Method a(Class var0, String var1, Class var2, int var3, Class[] var4);

    private static native Method b(Class var0, String var1, Class var2, int var3, Class[] var4);

    private static native Method d(long var0, long var2);

    private static native MethodHandle a(MethodHandles.Lookup var0, MutableCallSite var1, String var2, MethodType var3, long var4, long var6);

    private static native Object a(MethodHandles.Lookup var0, MutableCallSite var1, String var2, MethodType var3, Object[] var4);

    private static native CallSite b(MethodHandles.Lookup var0, String var1, MethodType var2);

    private static native void _54808b41f72782448aeccfcd147ebb3f();
}

 




