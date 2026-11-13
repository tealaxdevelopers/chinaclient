 






 


package recovered.modules.client;

import a.DA;
import a.HQ;
import a.PC;
import a._A;
import a.cnr_0;
import a.dj_1;
import a.f9_0;
import a.lr_1;
import a.ma_2;
import a.odd;
import a.pl_0;
import a.sq_0;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.security.Key;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;

public class Protect
extends PC<dj_1> {
    public static final Protect G;
    private static final long a;
    private static final String[] b;
    private static final ConcurrentMap c;
    private static final Map e;

    private Protect(long l) {
        l = a ^ l;
        super(new ma_2((String)((Object)Protect.a("p", (int)8740, (long)(0x195AA330EA996796L ^ l))), List.of(new cnr_0((String)((Object)Protect.a("p", (int)9728, (long)(0x30610E2DFE45E3BEL ^ l))), new lr_1(f9_0.g, null, false), true), new cnr_0((String)((Object)Protect.a("p", (int)3690, (long)(0x2C36DCF01301CBD9L ^ l))), new lr_1(f9_0.g, null, false), true), new cnr_0((String)((Object)Protect.a("p", (int)8553, (long)(0x77D7F3213D6564DCL ^ l))), new lr_1(f9_0.K, null, false), true), new cnr_0((String)((Object)Protect.a("p", (int)15663, (long)(0x181F14FE20FA789EL ^ l))), new lr_1(f9_0.B, (String)((Object)Protect.a("p", (int)11951, (long)(0x718F796A0787EB1FL ^ l))), false), true), new cnr_0((String)((Object)Protect.a("p", (int)7174, (long)(0x27B500091BA759B0L ^ l))), new lr_1(f9_0.q, null, false), true), new cnr_0((String)((Object)Protect.a("p", (int)5326, (long)(0x8FDC8889DB9D17AL ^ l))), new lr_1(f9_0.g, null, false), true), new cnr_0((String)((Object)Protect.a("p", (int)30716, (long)(0x42E1CD06AC90B24BL ^ l))), new lr_1(f9_0.q, null, false), true)), List.of(), List.of()), dj_1.class);
    }

    @Override
    public List<_A<?>> s() {
        return List.of(sq_0.D);
    }

     


    @Override
    public HQ s(dj_1 local1_1, int local2_2) {
         


















        throw new IllegalStateException("Decompilation failed");
    }

    public void H(dj_1 dj_12, int n, DA dA) {
        switch (n) {
            default:
        }
        throw this.F(n);
    }

    public Object d(dj_1 dj_12, int n) {
        throw this.P(n);
    }

     


    static {
        block11: {
            block10: {
                Protect.a = odd.vH(MethodHandles.lookup().lookupClass());
                var9 = Protect.a ^ 5291022576332L;
                local11_1 = var9 ^ 106721108753491L;
                Protect.e = new HashMap<K, V>(13);
                local0_2 = Cipher.getInstance("DES/CBC/PKCS5Padding");
                v0 = SecretKeyFactory.getInstance("DES");
                v1 = new byte[8];
                v2 = v1;
                v1[0] = (byte)(var9 >>> 56);
                for (local1_3 = 1; local1_3 < 8; ++local1_3) {
                    v2 = v2;
                    v2[local1_3] = (byte)(var9 << local1_3 * 8 >>> 56);
                }
                local0_2.init(2, (Key)v0.generateSecret(new DESKeySpec(v2)), new IvParameterSpec(new byte[8]));
                local7_4 = new String[9];
                local5_5 = 0;
                local4_6 = "\u0014)&'\u00da\u00e6\u00de\u00d3\u00b7\u0016\r\u00b5y\u00e4\u00d01\u0010\u00a4\u00aat=\u000b\u00d5\u00819\u00ac\u00c9\u0016\u00a5\u00db[.\u00d9\u0010R\u009bo\u0080\bQ\u0087\u00e48\u00a7\u00ca\u0097\"%g\u0019\u0010\u008f\u00bafC+?s\u00fc\u0084\u0082+\u0013\u00efu\u00bb\u009e\u0018\u0004\u00a0\u00cf\u00a4\u0099\u00d1\u00ec\u00bc7\u009fC\u00dd\u00d8Oi\u0013\u001b\u00be\u00db\u00aa3\u00ea#\u00ea\u0010\u00e8\u0006\u000e\u00c4\u0097\u00a7e >=\u00f2N\u0014\u00d12\u0098\u0018d\u00b0\u00b1\u0014\u00c7!\u001b\u0092\u0012\u0090\u00fb\u0018\u0017b6\u0094\u0082oLT\u00ef>\u0085\u00bd";
                local6_7 = "\u0014)&'\u00da\u00e6\u00de\u00d3\u00b7\u0016\r\u00b5y\u00e4\u00d01\u0010\u00a4\u00aat=\u000b\u00d5\u00819\u00ac\u00c9\u0016\u00a5\u00db[.\u00d9\u0010R\u009bo\u0080\bQ\u0087\u00e48\u00a7\u00ca\u0097\"%g\u0019\u0010\u008f\u00bafC+?s\u00fc\u0084\u0082+\u0013\u00efu\u00bb\u009e\u0018\u0004\u00a0\u00cf\u00a4\u0099\u00d1\u00ec\u00bc7\u009fC\u00dd\u00d8Oi\u0013\u001b\u00be\u00db\u00aa3\u00ea#\u00ea\u0010\u00e8\u0006\u000e\u00c4\u0097\u00a7e >=\u00f2N\u0014\u00d12\u0098\u0018d\u00b0\u00b1\u0014\u00c7!\u001b\u0092\u0012\u0090\u00fb\u0018\u0017b6\u0094\u0082oLT\u00ef>\u0085\u00bd".length();
                local3_8 = 16;
                local2_9 = -1;

                

                while (true) {
                    v3 = ++local2_9;
                    v4 = local4_6.substring(v3, v3 + local3_8);
                    v5 = -1;
                    break block10;
                    break;
                }

                

                while (true) {
                    local7_4[local5_5++] = Protect.a(local8_10).intern();
                    if ((local2_9 += local3_8) < local6_7) {
                        local3_8 = local4_6.charAt(local2_9);
                        
                    }
                    local4_6 = "\u00b6\u00882DA\u00c8=\u00d5[\u00f4.\u00f0,\u001eW*\u0010\u00f0\u00e5(x\u0092%\u0097\u0095qD\u008e\u00d1\u00d8W\u00f8D";
                    local6_7 = "\u00b6\u00882DA\u00c8=\u00d5[\u00f4.\u00f0,\u001eW*\u0010\u00f0\u00e5(x\u0092%\u0097\u0095qD\u008e\u00d1\u00d8W\u00f8D".length();
                    local3_8 = 16;
                    local2_9 = -1;

                    

                    while (true) {
                        v6 = ++local2_9;
                        v4 = local4_6.substring(v6, v6 + local3_8);
                        v5 = 0;
                        break block10;
                        break;
                    }
                    break;
                }

                

                while (true) {
                    local7_4[local5_5++] = Protect.a(local8_10).intern();
                    if ((local2_9 += local3_8) < local6_7) {
                        local3_8 = local4_6.charAt(local2_9);
                        
                    }
                    break block11;
                    break;
                }
            }
            local8_10 = local0_2.doFinal(v4.getBytes("ISO-8859-1"));
            switch (v5) {
                default: {
                    
                }
                

                

                
            }
        }
        Protect.b = local7_4;
        Protect.c = new ConcurrentHashMap<K, V>();
        Protect.G = new Protect(local11_1);
    }

    private static pl_0 a(pl_0 pl_02) {
        return pl_02;
    }

    private static String a(byte[] byArray) {
        int n = 0;
        int n2 = byArray.length;
        char[] cArray = new char[n2];
        for (int i = 0; i < n2; ++i) {
            char c;
            int n3 = 0xFF & byArray[i];
            if (n3 < 192) {
                cArray[n++] = (char)n3;
                continue;
            }
            if (n3 < 224) {
                c = (char)((char)(n3 & 0x1F) << 6);
                n3 = byArray[++i];
                c = (char)(c | (char)(n3 & 0x3F));
                cArray[n++] = c;
                continue;
            }
            if (i >= n2 - 2) continue;
            c = (char)((char)(n3 & 0xF) << 12);
            n3 = byArray[++i];
            c = (char)(c | (char)(n3 & 0x3F) << 6);
            n3 = byArray[++i];
            c = (char)(c | (char)(n3 & 0x3F));
            cArray[n++] = c;
        }
        return new String(cArray, 0, n);
    }

    private static String a(int n, long l) {
        Object[] objectArray;
        int n2 = n ^ (int)(l & 0x7FFFL) ^ 0x5329;
        UUID uUID = new UUID(n2, l);
        Object v = c.get(uUID);
        if (v != null) {
            return (String)v;
        }
        try {
            Long l2 = Thread.currentThread().threadId();
            objectArray = (Object[])e.get(l2);
            if (objectArray == null) {
                objectArray = new Object[]{Cipher.getInstance("DES/CBC/PKCS5Padding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                e.put(l2, objectArray);
            }
        }
        catch (Exception exception) {
            throw new RuntimeException("a/Protect", exception);
        }
        byte[] byArray = new byte[8];
        byArray[0] = (byte)(l >>> 56);
        for (int i = 1; i < 8; ++i) {
            byArray[i] = (byte)(l << i * 8 >>> 56);
        }
        DESKeySpec dESKeySpec = new DESKeySpec(byArray);
        SecretKey secretKey = ((SecretKeyFactory)objectArray[1]).generateSecret(dESKeySpec);
        ((Cipher)objectArray[0]).init(2, (Key)secretKey, (IvParameterSpec)objectArray[2]);
        Object object = b[n2].getBytes("ISO-8859-1");
        object = Protect.a(((Cipher)objectArray[0]).doFinal((byte[])object));
        byte[] byArray2 = c.putIfAbsent(uUID, object);
        if (byArray2 == null) {
            byArray2 = object;
        }
        return (String)byArray2;
    }

    private static String a(int n, long l, String string, int n2, long l2) {
        if (n == n2 && l == l2) {
            return string;
        }
        throw new IllegalArgumentException();
    }

    private static Object a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, Object[] objectArray) {
        int n = (Integer)objectArray[0];
        long l = (Long)objectArray[1];
        String string2 = Protect.a(n, l);
        mutableCallSite.setTarget(MethodHandles.insertArguments(cfr_ldc_0(), 0, n, l, string2));
        return string2;
    }

    private static CallSite a(MethodHandles.Lookup lookup, String string, MethodType methodType) {
        MutableCallSite mutableCallSite = new MutableCallSite(methodType);
        try {
            mutableCallSite.setTarget(MethodHandles.explicitCastArguments(MethodHandles.insertArguments(cfr_ldc_1().asCollector(Object[].class, methodType.parameterCount()), 0, lookup, mutableCallSite, string), methodType));
        }
        catch (Exception exception) {
            throw new RuntimeException("a/Protect" + " : " + string + " : " + methodType.toString(), exception);
        }
        return mutableCallSite;
    }

     


    static MethodHandle cfr_ldc_0() {
        try {
            return MethodHandles.lookup().findStatic(Protect.class, "a", MethodType.fromMethodDescriptorString("(IJLjava/lang/String;IJ)Ljava/lang/String;", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }

     


    static MethodHandle cfr_ldc_1() {
        try {
            return MethodHandles.lookup().findStatic(Protect.class, "a", MethodType.fromMethodDescriptorString("(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/invoke/MutableCallSite;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }
}

 




