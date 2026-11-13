 
















package grim.mixins;

import a.EventHandler;
import a.Jn;
import a.aB;
import a.v1;
import a.z4;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaConversionException;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Supplier;

public final class QOMixin {
    
    private static final Z[] I;
    private static final Map<Class<? extends Jn>, Z[]> v;
    private static final Map<Method, MethodHandle> S;
    private static final MethodHandles.Lookup p;
    private static final MethodType R;
    private static final MethodType w;
    private static final Comparator<Z> X;
    private static final Object c;
    private static final String a;
    private static final ThreadLocal<Object> W;
    private static volatile boolean t;

    
    
    public static Object a() {
        return W.get();
    }

    
    static Object h(Object[] objectArray) {
        Object object = W.get();
        W.set(objectArray[0]);
        return object;
    }

    
    static void C(Object[] objectArray) {
        block5: {
            long l = (Long)objectArray[1];
            Object object = objectArray[0];
            l = 0L;
            CallSite callSite = EventBus.a("\u00d4", (long)-4843220110662416947L, (long)l);
            try {
                block4: {
                    try {
                        if (object != null) break block4;
                        W.remove();
                        if (callSite != false) break block5;
                    }
                    catch (RuntimeException runtimeException) {
                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)-4842909878089969461L, (long)l);
                    }
                }
                W.set(object);
            }
            catch (RuntimeException runtimeException) {
                throw EventBus.a("\u00d4", (Object)runtimeException, (long)-4842909878089969461L, (long)l);
            }
        }
    }

    
    public static <T> T w(Object object, Supplier<T> supplier) {
        T t;
        long l = 0L;
        long l2 = 0L;
        Object object2 = EventBus.h(new Object[]{object});
        try {
            t = supplier.get();
        }
        catch (Throwable throwable) {
            Object[] objectArray = new Object[2];
            objectArray[1] = l2;
            objectArray[0] = object2;
            EventBus.C(objectArray);
            throw throwable;
        }
        Object[] objectArray = new Object[2];
        objectArray[1] = l2;
        objectArray[0] = object2;
        EventBus.C(objectArray);
        return t;
    }

    
    public static boolean j() {
        return OfflineModuleState.eventsReady();
    }

    
    public static void i() {
        long l = 0L;
        t = (int)d;
    }

    
    public static void f(Object object) {
        EventBus.Q(object, null);
    }

    
    public static void Q(Object object, Class<? extends Jn> clazz) {
        long l;
        long l2 = 0L;
        long l3 = 0L;
        long l4 = 0L;
        Object object2 = c;
        synchronized (object2) {
            Class<?> clazz2 = object.getClass();
            while (true) {
                Method[] methodArray;
                try {
                    if (clazz2 == null || clazz2 == Object.class) break;
                }
                catch (RuntimeException runtimeException) {
                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)-5123423634462894876L, (long)l);
                }
                for (Method method : methodArray = clazz2.getDeclaredMethods()) {
                    try {
                        Object[] objectArray = new Object[3];
                        objectArray[2] = clazz;
                        objectArray[1] = l4;
                        objectArray[0] = method;
                        if (!EventBus.b(objectArray)) continue;
                        Object[] objectArray2 = new Object[3];
                        objectArray2[2] = object;
                        objectArray2[1] = method;
                        objectArray2[0] = l3;
                        EventBus.Y(objectArray2);
                    }
                    catch (RuntimeException runtimeException) {
                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)-5123423634462894876L, (long)l);
                    }
                }
                clazz2 = clazz2.getSuperclass();
            }
        }
    }

    
    private static boolean b(Object[] objectArray) {
        boolean bl;
        block19: {
            block16: {
                Class<Jn> clazz = (Class<Jn>)objectArray[2];
                long l = (Long)objectArray[1];
                Method method = (Method)objectArray[0];
                l = 0L;
                try {
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        Class<Jn> clazz2;
                                        block17: {
                                            block18: {
                                                try {
                                                    try {
                                                        if (method.getParameterCount() != 1) break block16;
                                                        clazz2 = clazz;
                                                        if (0L > l) break block17;
                                                        if (clazz2 == null) break block18;
                                                    }
                                                    catch (RuntimeException runtimeException) {
                                                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                                                    }
                                                    if (!method.getParameterTypes()[0].equals(clazz)) break block16;
                                                }
                                                catch (RuntimeException runtimeException) {
                                                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                                                }
                                            }
                                            clazz2 = Jn.class;
                                        }
                                        if (!clazz2.isAssignableFrom(method.getParameterTypes()[0])) break block16;
                                    }
                                    catch (RuntimeException runtimeException) {
                                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                                    }
                                    if (!method.isAnnotationPresent(EventHandler.class)) break block16;
                                }
                                catch (RuntimeException runtimeException) {
                                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                                }
                                if (method.getReturnType() != Void.TYPE) break block16;
                            }
                            catch (RuntimeException runtimeException) {
                                throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                            }
                            if (!Modifier.isPublic(method.getModifiers())) break block16;
                        }
                        catch (RuntimeException runtimeException) {
                            throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                        }
                        if (Modifier.isStatic(method.getModifiers())) break block16;
                    }
                    catch (RuntimeException runtimeException) {
                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                    }
                    bl = true;
                    break block19;
                }
                catch (RuntimeException runtimeException) {
                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)8273663183057805008L, (long)l);
                }
            }
            bl = false;
        }
        return bl;
    }

    
    private static void Y(Object[] objectArray) {
        Z z;
        Z z2;
        Z z3;
        Class<Jn> clazz;
        block6: {
            Method method = (Method)objectArray[1];
            Object object = objectArray[2];
            long l = (Long)objectArray[0];
            l = 0L;
            clazz = method.getParameterTypes()[0].asSubclass(Jn.class);
            z2 = z3 = v.getOrDefault(clazz, I);
            int n = ((Z[])z2).length;
            int n2 = 0;
            while (n2 < n) {
                z = z2[n2];
                if (l < 0L) break block6;
                Z z4 = z;
                if (1L <= l) {
                    block7: {
                        try {
                            try {
                                if (z4.GD() != object || !z4.ze().equals(method)) break block7;
                            }
                            catch (RuntimeException runtimeException) {
                                throw EventBus.a("\u00d4", (Object)runtimeException, (long)2039548241838747724L, (long)l);
                            }
                            return;
                        }
                        catch (RuntimeException runtimeException) {
                            throw EventBus.a("\u00d4", (Object)runtimeException, (long)2039548241838747724L, (long)l);
                        }
                    }
                    ++n2;
                }
                if (0L < l) continue;
            }
            Object[] objectArray2 = new Object[2];
            objectArray2[1] = object;
            objectArray2[0] = method;
            z = new Z(object, method, EventBus.c(objectArray2), method.getAnnotation(EventHandler.class).priority().getPriority());
        }
        z2 = z;
        Z[] zArray = (Z[])Arrays.copyOf(z3, ((Z)z3).length + 1);
        zArray[((Z)z3).length] = z2;
        Arrays.sort(zArray, X);
        v.put(clazz, zArray);
    }

    
    private static aB c(Object[] objectArray) {
        Method method = (Method)objectArray[0];
        MethodHandle methodHandle = S.computeIfAbsent(method, EventBus::a);
        try {
            return methodHandle.invokeExact(objectArray[1]);
        }
        catch (Error | RuntimeException throwable) {
            throw throwable;
        }
        catch (Throwable throwable) {
            throw new IllegalStateException(throwable);
        }
    }

    
    private static MethodHandle a(Method method) {
        try {
            Class<?> clazz = method.getDeclaringClass();
            Class<?> clazz2 = method.getParameterTypes()[0];
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(clazz, p);
            MethodHandle methodHandle = lookup.unreflect(method);
            CallSite callSite = LambdaMetafactory.metafactory(lookup, a, MethodType.methodType(aB.class, clazz), R, methodHandle, MethodType.methodType(Void.TYPE, clazz2));
            return callSite.getTarget().asType(w);
        }
        catch (IllegalAccessException | LambdaConversionException exception) {
            throw new IllegalStateException(exception);
        }
    }

    
    public static void a(Object var0) {
        local1_1 = 0L;
        local3_2 = 0L;
        local6_3 = EventBus.c;
        synchronized (local6_3) {
            block22: {
                block24: {
                    block23: {
                        block18: {
                            local5_4 = EventBus.a("\u00d4", (long)-8191402371350366378L, (long)local1_1);
                            for (Map.Entry<Class<? extends Jn>, Z[]> local8_6 : EventBus.v.entrySet()) {
                                block21: {
                                    block26: {
                                        block19: {
                                            block20: {
                                                local9_7 = local8_6.getValue();
                                                if (local5_4 == false) break block18;
                                                v0 = new Object[3];
                                                v0[2] = var0;
                                                v0[1] = local9_7;
                                                v0[0] = local3_2;
                                                local10_8 = EventBus.S(v0);
                                                v1 = local10_8;
                                                if (local5_4 == false) break block19;
                                                try {
                                                    block25: {
                                                        if (v1 != local9_7) break block20;
                                                        break block25;
                                                        catch (RuntimeException v2) {
                                                            throw EventBus.a("\u00d4", (Object)v2, (long)-8191589127714921904L, (long)local1_1);
                                                        }
                                                    }
                                                    if (local5_4 != false) continue;
                                                }
                                                catch (RuntimeException v3) {
                                                    throw EventBus.a("\u00d4", (Object)v3, (long)-8191589127714921904L, (long)local1_1);
                                                }
                                            }
                                            v1 = local10_8;
                                        }
                                        v4 = v1.length;
                                        if (local5_4 == false) break block21;
                                        if (v4 != 0) continue;
                                        break block26;
                                        catch (RuntimeException v5) {
                                            throw EventBus.a("\u00d4", (Object)v5, (long)-8191589127714921904L, (long)local1_1);
                                        }
                                    }
                                    try {
                                        block27: {
                                            EventBus.v.remove(local8_6.getKey(), local9_7);
                                            if (local5_4 != false) break block21;
                                            break block27;
                                            catch (RuntimeException v6) {
                                                throw EventBus.a("\u00d4", (Object)v6, (long)-8191589127714921904L, (long)local1_1);
                                            }
                                        }
                                        v4 = (int)EventBus.v.replace(local8_6.getKey(), local9_7, local10_8);
                                    }
                                    catch (RuntimeException v7) {
                                        throw EventBus.a("\u00d4", (Object)v7, (long)-8191589127714921904L, (long)local1_1);
                                    }
                                }
                                if (local5_4 != false) continue;
                            }
                        }
                        try {
                            try {
                                if (EventBus.a("\u00d4", (long)-8191439957635599355L, (long)local1_1) != false) break block22;
                                if (local5_4 == false) break block23;
                            }
                            catch (RuntimeException v8) {
                                throw EventBus.a("\u00d4", (Object)v8, (long)-8191589127714921904L, (long)local1_1);
                            }
                            v9 = false;
                            break block24;
                        }
                        catch (RuntimeException v10) {
                            throw EventBus.a("\u00d4", (Object)v10, (long)-8191589127714921904L, (long)local1_1);
                        }
                    }
                    v9 = true;
                }
                EventBus.a("\u00d4", (boolean)v9, (long)-8191235447756637722L, (long)local1_1);
            }
            return;
        }
    }

    
    private static Z[] S(Object[] objectArray) {
        Z[] zArray;
        block26: {
            Z[] zArray2;
            CallSite callSite;
            Z[] zArray3;
            Object object;
            long l;
            block19: {
                Z[] zArray4;
                block20: {
                    l = (Long)objectArray[0];
                    zArray4 = (Z[])objectArray[1];
                    object = objectArray[2];
                    l = 0L;
                    int n = 0;
                    zArray3 = zArray4;
                    int n2 = zArray3.length;
                    int n3 = 0;
                    callSite = EventBus.a("\u00d4", (long)-996942438203126994L, (long)l);
                    while (n3 < n2) {
                        CallSite callSite2;
                        block21: {
                            block22: {
                                block23: {
                                    zArray2 = zArray3;
                                    if (0L >= l) break block19;
                                    Z z = zArray2[n3];
                                    try {
                                        try {
                                            try {
                                                if (callSite == false) break block20;
                                                callSite2 = callSite;
                                                if (1L > l) break block21;
                                                if (callSite2 == false) break block22;
                                            }
                                            catch (RuntimeException runtimeException) {
                                                throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                            }
                                            if (z.GD() == object) break block23;
                                        }
                                        catch (RuntimeException runtimeException) {
                                            throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                        }
                                        ++n;
                                    }
                                    catch (RuntimeException runtimeException) {
                                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                    }
                                }
                                ++n3;
                            }
                            callSite2 = callSite;
                        }
                        if (callSite2 != false) continue;
                    }
                    if (0L <= l) {
                        int n4;
                        block24: {
                            block25: {
                                try {
                                    try {
                                        n4 = n;
                                        Object object2 = callSite;
                                        if (0L <= l) {
                                            if (object2 == false) break block24;
                                            object2 = zArray4.length;
                                        }
                                        if (n4 != object2) break block25;
                                    }
                                    catch (RuntimeException runtimeException) {
                                        throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                    }
                                    return zArray4;
                                }
                                catch (RuntimeException runtimeException) {
                                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                }
                            }
                            zArray3 = new Z[n];
                            n4 = 0;
                        }
                        n2 = n4;
                    }
                }
                zArray2 = zArray4;
            }
            Z[] zArray5 = zArray2;
            int n = zArray5.length;
            int n5 = 0;
            while (n5 < n) {
                CallSite callSite3;
                block27: {
                    block28: {
                        block29: {
                            zArray = zArray5;
                            Object object3 = callSite;
                            if (-5043672146369414506L < l) {
                                if (object3 == false) break block26;
                                object3 = n5;
                            }
                            Z z = zArray[object3];
                            try {
                                try {
                                    callSite3 = callSite;
                                    if (1L > l) break block27;
                                    if (callSite3 == false) break block28;
                                    if (z.GD() == object) break block29;
                                }
                                catch (RuntimeException runtimeException) {
                                    throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                                }
                                zArray3[n2++] = z;
                            }
                            catch (RuntimeException runtimeException) {
                                throw EventBus.a("\u00d4", (Object)runtimeException, (long)-997039593160974808L, (long)l);
                            }
                        }
                        ++n5;
                    }
                    callSite3 = callSite;
                }
                if (callSite3 != false) continue;
            }
            zArray = zArray3;
        }
        return zArray;
    }

    
    static Z[] i(Object[] objectArray) {
        return v.getOrDefault(objectArray[0], I);
    }

    
    public static void m() {
        Object object = c;
        synchronized (object) {
            v.clear();
            S.clear();
        }
    }

}
