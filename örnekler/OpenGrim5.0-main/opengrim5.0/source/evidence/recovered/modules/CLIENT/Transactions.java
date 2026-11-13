 















package recovered.modules.client;

public class Transactions extends xC {
    private static <T> T c(String site, Object... args) { return rec.support.NativeMember.access(Transactions.class, site, args); }
    private static <T> T a(String site, Object... args) { return rec.support.NativeMember.decoder(Transactions.class, site, args); }

    public Transactions() {
        
        super(eu.B("Transactions", false, zO.r).A(false));
    }

    @EventHandler
    public void R(Yo param1) {
        block8: {
            CallSite callSite;
            CallSite callSite2;
            long l;
            int n;
            long l2;
            block7: {
                l2 = a ^ 0x331B3446E6E9L;
                long l3 = l2 ^ 0x49723B2E8F6BL;
                n = (int)(l3 >>> 56);
                l = l3 << 8 >>> 8;
                CallSite callSite3 = Transactions.a("U", (long)8042875502357477407L, (long)l2);
                try {
                    if (Transactions.a("S", (Object)((Object)this), (long)8041607315719700019L, (long)l2) == false) {
                        return;
                    }
                }
                catch (Pl pl) {
                    throw Transactions.a("U", (Object)((Object)pl), (long)8043325253874980511L, (long)l2);
                }
                callSite2 = Transactions.a("S", (Object)yo, (long)8043184175730131506L, (long)l2);
                try {
                    try {
                        callSite = callSite2;
                        if (callSite3 == null) break block7;
                        if (!(callSite instanceof i7)) break block8;
                    }
                    catch (Pl pl) {
                        throw Transactions.a("U", (Object)((Object)pl), (long)8043325253874980511L, (long)l2);
                    }
                    callSite = callSite2;
                }
                catch (Pl pl) {
                    throw Transactions.a("U", (Object)((Object)pl), (long)8043325253874980511L, (long)l2);
                }
            }
            i7 i72 = (i7)callSite;
            callSite2 = Transactions.a("U", b + (int)Transactions.a("S", (Object)i72, (long)8043251723028933587L, (long)l2), (long)8042440165739962471L, (long)l2);
            Transactions.a("S", (Object)Transactions.a("U", (long)8042974987455201220L, (long)l2), (long)8043391796140197924L, (long)l2).execute(() -> Transactions.lambda$onPacket$0((byte)n, (sa)callSite2, l));
        }
    }

}

 




