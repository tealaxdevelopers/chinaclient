 






 





package recovered.modules.visuals;

import a.AG;
import a.AR;
import a.E;
import a.EventHandler;
import a.F5;
import a.H_;
import a.J;
import a.J1;
import a.N9;
import a.SI;
import a.Y5;
import a._P;
import a.an_2;
import a.bn_1;
import a.bu_2;
import a.bz_1;
import a.cb_1;
import a.cc_1;
import a.ces_0;
import a.di_0;
import a.do_0;
import a.dw_0;
import a.eu_2;
import a.ff_2;
import a.hn_0;
import a.ia_2;
import a.li_2;
import a.m2_0;
import a.mv_2;
import a.mz_2;
import a.od_1;
import a.od_2;
import a.odd;
import a.pl_0;
import a.ri_2;
import a.rr_1;
import a.vi_2;
import a.vx_2;
import a.xc_1;
import a.yo_0;
import a.yr_0;
import a.yt_2;
import a.zo_1;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.Key;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Predicate;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import org.jspecify.annotations.Nullable;

public class Particles
extends xc_1
implements F5 {
    private final bz_1 g;
    private final ri_2 w;
    private final ri_2 k;
    private final ri_2 u;
    private final ri_2 h;
    private final ri_2 s;
    private final ri_2 f;
    private final ri_2 R;
    private final ri_2 O;
    private final AG X;
    private final bz_1 p;
    private final ri_2 M;
    private final ri_2 b;
    private final bn_1 F;
    private final bn_1 G;
    private final bu_2 c;
    private final rr_1 I;
    private final rr_1 N;
    private final rr_1 D;
    private final rr_1 r;
    private final rr_1 L;
    private final rr_1 z;
    private final rr_1 Z;
    private final AR l;
    private final List<m2_0> a;
    private static final long d;
    private static final long[] j;
    private static final ConcurrentMap n;
    private static final Map o;
    private static final Object[] q;
    private static final String[] v;

    public Particles() {
        long l = d ^ 0x7C0D00FD9A6L;
        super(eu_2.B((int)Particles.a("p", (int)6945, (long)(0x3FF90BAD9D6F1782L ^ l)), false, zo_1.Z));
        int[] nArray = new int[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))];
        nArray[0] = (int)Particles.a("p", (int)27290, (long)(0x30F98FD41C7BE602L ^ l));
        nArray[1] = (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l));
        nArray[2] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray[3] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        nArray[4] = (int)Particles.a("p", (int)19460, (long)(0x55E985974EC34094L ^ l));
        nArray[5] = (int)Particles.a("p", (int)6887, (long)(0x7CBFEC73C62B9647L ^ l));
        nArray[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l));
        nArray[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.g = new bz_1(this, N9.N(nArray));
        this.w = new ri_2(this.g, N9.N(new int[]{(int)Particles.a("p", (int)7177, (long)(0x2D56C4EFA07490A8L ^ l)), (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l)), (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l)), (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l)), (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l))}));
        int[] nArray2 = new int[Particles.a("p", (int)10872, (long)(0x4E65D012A9FEA6C0L ^ l))];
        nArray2[0] = (int)Particles.a("p", (int)7177, (long)(0x2D56C4EFA07490A8L ^ l));
        nArray2[1] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray2[2] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray2[3] = (int)Particles.a("p", (int)10671, (long)(0x7BCB7D973B15A51FL ^ l));
        nArray2[4] = (int)Particles.a("p", (int)28909, (long)(0x5055FCCCC1D97C72L ^ l));
        nArray2[5] = (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l));
        nArray2[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l));
        nArray2[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)6602, (long)(0x31928E9DB6F1551L ^ l));
        nArray2[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray2[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.k = new ri_2(this.g, N9.N(nArray2));
        this.u = new ri_2(this.g, N9.N(new int[]{(int)Particles.a("p", (int)16211, (long)(0x4672C947B41533F6L ^ l)), (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l)), (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l))}));
        int[] nArray3 = new int[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))];
        nArray3[0] = (int)Particles.a("p", (int)8541, (long)(0x420366B4361F2DF3L ^ l));
        nArray3[1] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray3[2] = (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l));
        nArray3[3] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray3[4] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        nArray3[5] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.h = new ri_2(this.g, N9.N(nArray3));
        int[] nArray4 = new int[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))];
        nArray4[0] = (int)Particles.a("p", (int)18936, (long)(0x52B6191412304549L ^ l));
        nArray4[1] = (int)Particles.a("p", (int)19460, (long)(0x55E985974EC34094L ^ l));
        nArray4[2] = (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l));
        nArray4[3] = (int)Particles.a("p", (int)12654, (long)(0x16612DF28CF7BDCCL ^ l));
        nArray4[4] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray4[5] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray4[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray4[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.s = new ri_2(this.g, N9.N(nArray4));
        int[] nArray5 = new int[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))];
        nArray5[0] = (int)Particles.a("p", (int)1602, (long)(0x732A2A59490C8ADCL ^ l));
        nArray5[1] = (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l));
        nArray5[2] = (int)Particles.a("p", (int)17662, (long)(0x4C838371670CC86AL ^ l));
        nArray5[3] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray5[4] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray5[5] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray5[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray5[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.f = new ri_2(this.g, N9.N(nArray5));
        this.R = new ri_2(this.g, N9.N(new int[]{(int)Particles.a("p", (int)28388, (long)(0x2C3597CA9254E24DL ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l)), (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l))}));
        int[] nArray6 = new int[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))];
        nArray6[0] = (int)Particles.a("p", (int)6282, (long)(0x214129FBD3939427L ^ l));
        nArray6[1] = (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l));
        nArray6[2] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray6[3] = (int)Particles.a("p", (int)17662, (long)(0x4C838371670CC86AL ^ l));
        nArray6[4] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray6[5] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.O = new ri_2(this.g, N9.N(nArray6));
        this.X = new AG(this, N9.N(new int[]{(int)Particles.a("p", (int)6282, (long)(0x214129FBD3939427L ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l))})).Y(_P.y().e().z());
        int[] nArray7 = new int[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))];
        nArray7[0] = (int)Particles.a("p", (int)27290, (long)(0x30F98FD41C7BE602L ^ l));
        nArray7[1] = (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l));
        nArray7[2] = (int)Particles.a("p", (int)21855, (long)(0x40BC535D84F2D9F9L ^ l));
        nArray7[3] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        nArray7[4] = (int)Particles.a("p", (int)19460, (long)(0x55E985974EC34094L ^ l));
        nArray7[5] = (int)Particles.a("p", (int)6887, (long)(0x7CBFEC73C62B9647L ^ l));
        nArray7[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)3258, (long)(0x613FDDC9883A0012L ^ l));
        this.p = new bz_1(this, N9.N(nArray7));
        this.M = new ri_2(this.p, N9.N(new int[]{(int)Particles.a("p", (int)28367, (long)(0x169C952F2EA9E252L ^ l)), (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l)), (int)Particles.a("p", (int)21855, (long)(0x40BC535D84F2D9F9L ^ l))}));
        this.b = new ri_2(this.p, N9.N(new int[]{(int)Particles.a("p", (int)18936, (long)(0x52B6191412304549L ^ l)), (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l)), (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l)), (int)Particles.a("p", (int)10372, (long)(0x3A5A92BCBA29A42EL ^ l))}));
        this.F = new bn_1(this, N9.N(new int[]{(int)Particles.a("p", (int)7177, (long)(0x2D56C4EFA07490A8L ^ l)), (int)Particles.a("p", (int)6887, (long)(0x7CBFEC73C62B9647L ^ l)), (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l)), (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l)), (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l))})).N(0.01).j(1.0).B(10.0).F(3.0);
        int[] nArray8 = new int[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))];
        nArray8[0] = (int)Particles.a("p", (int)30494, (long)(0x44F89453D8667BB9L ^ l));
        nArray8[1] = (int)Particles.a("p", (int)12654, (long)(0x16612DF28CF7BDCCL ^ l));
        nArray8[2] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray8[3] = (int)Particles.a("p", (int)17662, (long)(0x4C838371670CC86AL ^ l));
        nArray8[4] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray8[5] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        this.G = new bn_1(this, N9.N(nArray8)).N(10.0).j(20.0).B(800.0).F(200.0);
        int[] nArray9 = new int[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))];
        nArray9[0] = (int)Particles.a("p", (int)30494, (long)(0x44F89453D8667BB9L ^ l));
        nArray9[1] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray9[2] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray9[3] = (int)Particles.a("p", (int)4552, (long)(0x7645042C41C89D7DL ^ l));
        nArray9[4] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray9[5] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        this.c = new bu_2(this, N9.N(nArray9));
        this.I = new rr_1(this.c, N9.N(new int[]{(int)Particles.a("p", (int)22039, (long)(0x6F682B34ECCEDAA1L ^ l)), (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l)), (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l)), (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l))})).O();
        int[] nArray10 = new int[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))];
        nArray10[0] = (int)Particles.a("p", (int)28388, (long)(0x2C3597CA9254E24DL ^ l));
        nArray10[1] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray10[2] = (int)Particles.a("p", (int)812, (long)(0x7F71DABDF7BC0F93L ^ l));
        nArray10[3] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray10[4] = (int)Particles.a("p", (int)12654, (long)(0x16612DF28CF7BDCCL ^ l));
        nArray10[5] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray10[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray10[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        this.N = new rr_1(this.c, N9.N(nArray10));
        int[] nArray11 = new int[Particles.a("p", (int)5032, (long)(0x6B78E81205299F22L ^ l))];
        nArray11[0] = (int)Particles.a("p", (int)27290, (long)(0x30F98FD41C7BE602L ^ l));
        nArray11[1] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray11[2] = (int)Particles.a("p", (int)743, (long)(0x56CB1794DF888E71L ^ l));
        nArray11[3] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray11[4] = (int)Particles.a("p", (int)9840, (long)(0x51092AF47698AAC2L ^ l));
        nArray11[5] = (int)Particles.a("p", (int)4552, (long)(0x7645042C41C89D7DL ^ l));
        nArray11[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)1602, (long)(0x732A2A59490C8ADCL ^ l));
        nArray11[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l));
        nArray11[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray11[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray11[Particles.a("p", (int)10872, (long)(0x4E65D012A9FEA6C0L ^ l))] = (int)Particles.a("p", (int)10671, (long)(0x7BCB7D973B15A51FL ^ l));
        this.D = new rr_1(this.c, N9.N(nArray11));
        int[] nArray12 = new int[Particles.a("p", (int)10872, (long)(0x4E65D012A9FEA6C0L ^ l))];
        nArray12[0] = (int)Particles.a("p", (int)30494, (long)(0x44F89453D8667BB9L ^ l));
        nArray12[1] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray12[2] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray12[3] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray12[4] = (int)Particles.a("p", (int)10671, (long)(0x7BCB7D973B15A51FL ^ l));
        nArray12[5] = (int)Particles.a("p", (int)4552, (long)(0x7645042C41C89D7DL ^ l));
        nArray12[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)7177, (long)(0x2D56C4EFA07490A8L ^ l));
        nArray12[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l));
        nArray12[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray12[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        this.r = new rr_1(this.c, N9.N(nArray12));
        int[] nArray13 = new int[Particles.a("p", (int)31574, (long)(0x79B9F237E019F7E5L ^ l))];
        nArray13[0] = (int)Particles.a("p", (int)1602, (long)(0x732A2A59490C8ADCL ^ l));
        nArray13[1] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray13[2] = (int)Particles.a("p", (int)19460, (long)(0x55E985974EC34094L ^ l));
        nArray13[3] = (int)Particles.a("p", (int)14004, (long)(0x47D3D18A18D5BA27L ^ l));
        nArray13[4] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray13[5] = (int)Particles.a("p", (int)14725, (long)(0x14B93FF6E78DB517L ^ l));
        nArray13[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        nArray13[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)4552, (long)(0x7645042C41C89D7DL ^ l));
        nArray13[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)1602, (long)(0x732A2A59490C8ADCL ^ l));
        nArray13[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))] = (int)Particles.a("p", (int)17527, (long)(0x3CEFEC7EAB65C8C9L ^ l));
        nArray13[Particles.a("p", (int)10872, (long)(0x4E65D012A9FEA6C0L ^ l))] = (int)Particles.a("p", (int)19319, (long)(0x6ACE7CE70D01C7EDL ^ l));
        nArray13[Particles.a("p", (int)5032, (long)(0x6B78E81205299F22L ^ l))] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray13[Particles.a("p", (int)11371, (long)(0x105EF8534D48A0CFL ^ l))] = (int)Particles.a("p", (int)10671, (long)(0x7BCB7D973B15A51FL ^ l));
        this.L = new rr_1(this.c, N9.N(nArray13));
        int[] nArray14 = new int[Particles.a("p", (int)6412, (long)(0x6D45BB20BF1E95B6L ^ l))];
        nArray14[0] = (int)Particles.a("p", (int)1602, (long)(0x732A2A59490C8ADCL ^ l));
        nArray14[1] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray14[2] = (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l));
        nArray14[3] = (int)Particles.a("p", (int)4477, (long)(0x68898F7D7E771DC6L ^ l));
        nArray14[4] = (int)Particles.a("p", (int)12654, (long)(0x16612DF28CF7BDCCL ^ l));
        nArray14[5] = (int)Particles.a("p", (int)4552, (long)(0x7645042C41C89D7DL ^ l));
        nArray14[Particles.a("p", (int)3686, (long)(0x40CC287FA84E02FAL ^ l))] = (int)Particles.a("p", (int)27290, (long)(0x30F98FD41C7BE602L ^ l));
        nArray14[Particles.a("p", (int)21979, (long)(0x6043F9DAF752D942L ^ l))] = (int)Particles.a("p", (int)17851, (long)(0x285FA2DD465B4917L ^ l));
        nArray14[Particles.a("p", (int)19326, (long)(0x2FD29F7C0A08C7EFL ^ l))] = (int)Particles.a("p", (int)10372, (long)(0x3A5A92BCBA29A42EL ^ l));
        this.z = new rr_1(this.c, N9.N(nArray14));
        this.Z = new rr_1(this.c, N9.N(new int[]{(int)Particles.a("p", (int)8541, (long)(0x420366B4361F2DF3L ^ l)), (int)Particles.a("p", (int)19460, (long)(0x55E985974EC34094L ^ l)), (int)Particles.a("p", (int)9831, (long)(0x35189CDC36EAADEL ^ l))}));
        this.l = new AR(this).L();
        this.a = new ArrayList<m2_0>();
    }

    @Override
    public void W() {
        super.W();
        this.a.clear();
    }

    @EventHandler
    public void H(yr_0 yr_02) {
        this.a.clear();
    }

     





    @EventHandler
    public void b(Y5 local1_1) {
        block64: {
            v0 = local2_2 = Particles.d ^ 118891567588117L;
            local4_3 = v0 ^ 135882250896898L;
            local6_4 = v0 ^ 74950946072399L;
            local8_5 = Particles.b("e", (long)-8179128976474298917L, (long)local2_2);
            v1 = local14_6 = this.k();
            try {
                if (local8_5 != null) break block64;
                if (v1 == 0) {
                }
                
            }
            catch (pl_0 v2) {
                throw Particles.b("e", (Object)v2, (long)-8179374344042099548L, (long)local2_2);
            }
            local15_7 = local14_6 ^ Particles.a("p", (int)27629, (long)(6811444751142297058L ^ local2_2));
            try {
                if (local8_5 == null) {   }

                

                v1 = local14_6 ^ Particles.a("p", (int)363, (long)(7689155723306006380L ^ local2_2));
            }
            catch (pl_0 v3) {
                throw Particles.b("e", (Object)v3, (long)-8179374344042099548L, (long)local2_2);
            }
        }
        local15_7 = v1;
        try {
            if (local8_5 != null) {
                return;
            }
            if (true) {   }
        }
        catch (pl_0 v4) {
            throw Particles.b("e", (Object)v4, (long)-8179374344042099548L, (long)local2_2);
        }
        block55: while (true) {
            block77: {
                block78: {
                    block76: {
                        block79: {
                            block74: {
                                block75: {
                                    local9_8 = v5;
                                    while (local9_8.hasNext()) {
                                        block73: {
                                            block71: {
                                                block72: {
                                                    block70: {
                                                        block68: {
                                                            block69: {
                                                                block67: {
                                                                    block65: {
                                                                        block66: {
                                                                            v5 = local9_8;
                                                                            if (local8_5 != null) continue block55;
                                                                            local10_10 = v5.next();
                                                                            local11_12 = local10_10.S();
                                                                            local12_14 = false;
                                                                            try {
                                                                                try {
                                                                                    try {
                                                                                        v6 = local11_12;
                                                                                        if (local8_5 != null) break block65;
                                                                                        if (v6.c() != li_2.d) break block66;
                                                                                    }
                                                                                    catch (pl_0 v7) {
                                                                                        throw Particles.b("e", (Object)v7, (long)-8179374344042099548L, (long)local2_2);
                                                                                    }
                                                                                    v8 = this.D.P();
                                                                                    if (local8_5 != null) break block67;
                                                                                }
                                                                                catch (pl_0 v9) {
                                                                                    throw Particles.b("e", (Object)v9, (long)-8179374344042099548L, (long)local2_2);
                                                                                }
                                                                                if (!v8) break block66;
                                                                            }
                                                                            catch (pl_0 v10) {
                                                                                throw Particles.b("e", (Object)v10, (long)-8179374344042099548L, (long)local2_2);
                                                                            }
                                                                            local12_14 = true;
                                                                        }
                                                                        v6 = local11_12;
                                                                    }
                                                                    try {
                                                                        if (local8_5 != null) break block68;
                                                                        v8 = v6 instanceof ff_2;
                                                                    }
                                                                    catch (pl_0 v11) {
                                                                        throw Particles.b("e", (Object)v11, (long)-8179374344042099548L, (long)local2_2);
                                                                    }
                                                                }
                                                                try {
                                                                    if (!v8) break block69;
                                                                    v6 = (ff_2)local11_12;
                                                                    if (local8_5 != null) break block68;
                                                                }
                                                                catch (pl_0 v12) {
                                                                    throw Particles.b("e", (Object)v12, (long)-8179374344042099548L, (long)local2_2);
                                                                }
                                                                local13_16 = v6;
                                                                try {
                                                                    try {
                                                                        try {
                                                                            try {
                                                                                if (local13_16.c() != li_2.K) break block69;
                                                                                v13 = this.L.P();
                                                                                if (local8_5 != null) break block70;
                                                                            }
                                                                            catch (pl_0 v14) {
                                                                                throw Particles.b("e", (Object)v14, (long)-8179374344042099548L, (long)local2_2);
                                                                            }
                                                                            if (!v13) break block69;
                                                                        }
                                                                        catch (pl_0 v15) {
                                                                            throw Particles.b("e", (Object)v15, (long)-8179374344042099548L, (long)local2_2);
                                                                        }
                                                                        v6 = local13_16;
                                                                        if (local8_5 != null) break block68;
                                                                    }
                                                                    catch (pl_0 v16) {
                                                                        throw Particles.b("e", (Object)v16, (long)-8179374344042099548L, (long)local2_2);
                                                                    }
                                                                    if (v6.S()) break block69;
                                                                }
                                                                catch (pl_0 v17) {
                                                                    throw Particles.b("e", (Object)v17, (long)-8179374344042099548L, (long)local2_2);
                                                                }
                                                                local12_14 = true;
                                                            }
                                                            v6 = local11_12;
                                                        }
                                                        v13 = v6 instanceof ff_2;
                                                    }
                                                    try {
                                                        if (local8_5 != null) break block71;
                                                        if (!v13) break block72;
                                                    }
                                                    catch (pl_0 v18) {
                                                        throw Particles.b("e", (Object)v18, (long)-8179374344042099548L, (long)local2_2);
                                                    }
                                                    local13_16 = (ff_2)local11_12;
                                                    try {
                                                        try {
                                                            try {
                                                                try {
                                                                    try {
                                                                        v13 = local13_16.Q(hn_0.k);
                                                                        if (local8_5 != null) break block71;
                                                                        if (!v13) break block72;
                                                                    }
                                                                    catch (pl_0 v19) {
                                                                        throw Particles.b("e", (Object)v19, (long)-8179374344042099548L, (long)local2_2);
                                                                    }
                                                                    v13 = this.r.P();
                                                                    if (local8_5 != null) break block71;
                                                                }
                                                                catch (pl_0 v20) {
                                                                    throw Particles.b("e", (Object)v20, (long)-8179374344042099548L, (long)local2_2);
                                                                }
                                                                if (!v13) break block72;
                                                            }
                                                            catch (pl_0 v21) {
                                                                throw Particles.b("e", (Object)v21, (long)-8179374344042099548L, (long)local2_2);
                                                            }
                                                            v13 = local13_16.S();
                                                            if (local8_5 != null) break block71;
                                                        }
                                                        catch (pl_0 v22) {
                                                            throw Particles.b("e", (Object)v22, (long)-8179374344042099548L, (long)local2_2);
                                                        }
                                                        if (v13) break block72;
                                                    }
                                                    catch (pl_0 v23) {
                                                        throw Particles.b("e", (Object)v23, (long)-8179374344042099548L, (long)local2_2);
                                                    }
                                                    local12_14 = true;
                                                }
                                                v13 = local12_14;
                                            }
                                            try {
                                                try {
                                                    if (local8_5 != null || !v13) break block73;
                                                }
                                                catch (pl_0 v24) {
                                                    throw Particles.b("e", (Object)v24, (long)-8179374344042099548L, (long)local2_2);
                                                }
                                                v25 = new Object[1];
                                                v25[0] = local6_4;
                                                v13 = this.a.add(new mv_2(local11_12.f(), vi_2.x, this.u(v25), this.F.O()));
                                            }
                                            catch (pl_0 v26) {
                                                throw Particles.b("e", (Object)v26, (long)-8179374344042099548L, (long)local2_2);
                                            }
                                        }
                                        if (local8_5 == null) continue;
                                    }
                                    try {
                                        v27 = this;
                                        if (local8_5 != null) break block74;
                                        if (!v27.I.P()) break block75;
                                    }
                                    catch (pl_0 v28) {
                                        throw Particles.b("e", (Object)v28, (long)-8179374344042099548L, (long)local2_2);
                                    }
                                    local9_9 = (float)E.a(an_2.L.B());
                                    for (local10_11 = this.a.size(); local10_11 < this.G.c(); ++local10_11) {
                                        if (local8_5 == null) {
                                            local11_13 = 20.0f;
                                            local12_15 = new mz_2(an_2.L.B().v() + (double)J1.P(-local11_13, local11_13), an_2.L.B().a() + (double)J1.P(Math.max(-local9_9, -local11_13), local11_13), an_2.L.B().I() + (double)J1.P(-local11_13, local11_13));
                                            v29 = new Object[1];
                                            v29[0] = local6_4;
                                            this.a.add(new mv_2(local12_15, vi_2.x, this.u(v29), this.F.O()));
                                            if (local8_5 == null) continue;
                                        }
                                        break block76;
                                    }
                                }
                                v27 = this;
                            }
                            v30 = v27.N.P();
                            if (local8_5 != null) break block79;
                            local14_6 = v30;
                            if (v30 == 0) {   }
                            local15_7 = local14_6 ^ Particles.a("p", (int)31335, (long)(1672771254003960899L ^ local2_2));
                            try {
                                if (local8_5 == null) break block77;

                                

                                v30 = local14_6 ^ Particles.a("p", (int)17168, (long)(5451934441417061662L ^ local2_2));
                            }
                            catch (pl_0 v31) {
                                throw Particles.b("e", (Object)v31, (long)-8179374344042099548L, (long)local2_2);
                            }
                        }
                        local15_7 = v30;
                    }
                    try {
                        if (local8_5 == null) break block77;

                        

                        while (true) {
                            cfr_temp_0 = yt_2.R() - 0.1f;
                            v32 = cfr_temp_0 == 0.0f ? 0 : (cfr_temp_0 > 0.0f ? 1 : -1);
                            v33    = v32;
                            v34 = v32;
                            if (local8_5 != null) break block78;
                            break;
                        }
                    }
                    catch (pl_0 v35) {
                        throw Particles.b("e", (Object)v35, (long)-8179374344042099548L, (long)local2_2);
                    }
                    local14_6 = (int)v33   ;
                    if (v34 <= 0) {   }
                    local15_7 = local14_6 ^ Particles.a("p", (int)8262, (long)(1445363629080106590L ^ local2_2));
                    try {
                        if (local8_5 == null) break block77;

                        

                        v34 = local14_6;
                        v33    = (float)Particles.a("p", (int)8362, (long)(8438136339296867980L ^ local2_2));
                    }
                    catch (pl_0 v36) {
                        throw Particles.b("e", (Object)v36, (long)-8179374344042099548L, (long)local2_2);
                    }
                }
                local15_7 = v34 ^ v33   ;
                if (local8_5 != null) {   }
            }
            switch (local15_7 ^ local14_6 ^ Particles.a("p", (int)8262, (long)(1445363629080106590L ^ local2_2))) {
                case 5: {
                    return;
                }
                case 2: {
                    this.a.removeIf(  (m2_0 value) -> false);
                    v5 = cb_1.u().X().iterator();
                    continue block55;
                }
                case 3: {
                    
                }
                case 0:
                

                {
                    v37 = new Object[3];
                    v37[2] = local4_3;
                    v37[1] = 1;
                    v37[0] = an_2.L.B();
                    this.s(v37);
                    return;
                }
                case 1:
                case 4: {
                    return;
                }
            }
            break;
        }
        throw null;
    }

    @EventHandler
    public void s(yo_0 yo_02) {
        block29: {
            SI sI;
            di_0 di_02;
            di_0 di_03;
            long l;
            long l2;
            block28: {
                boolean bl;
                di_0 di_04;
                block27: {
                    CallSite callSite;
                    block25: {
                        block26: {
                            l2 = d ^ 0x1833D4EBCDC6L;
                            l = l2 ^ 0x65CB85F59C73L;
                            callSite = Particles.b("e", (long)6966665745617505032L, (long)l2);
                            try {
                                if (!this.k()) {
                                    return;
                                }
                            }
                            catch (pl_0 pl_02) {
                                throw Particles.b("e", (Object)pl_02, (long)6966631346598945399L, (long)l2);
                            }
                            di_04 = yo_02.i();
                            try {
                                try {
                                    di_03 = di_04;
                                    if (callSite != null) break block25;
                                    if (!(di_03 instanceof vx_2)) break block26;
                                }
                                catch (pl_0 pl_03) {
                                    throw Particles.b("e", (Object)pl_03, (long)6966631346598945399L, (long)l2);
                                }
                                di_03 = di_04;
                                if (callSite != null) break block25;
                            }
                            catch (pl_0 pl_04) {
                                throw Particles.b("e", (Object)pl_04, (long)6966631346598945399L, (long)l2);
                            }
                            di_02 = (vx_2)di_03;
                            try {
                                try {
                                    try {
                                        if (di_02.u() != do_0.U) break block26;
                                        bl = this.z.P();
                                        if (callSite != null) break block27;
                                    }
                                    catch (pl_0 pl_05) {
                                        throw Particles.b("e", (Object)pl_05, (long)6966631346598945399L, (long)l2);
                                    }
                                    if (!bl) break block26;
                                }
                                catch (pl_0 pl_06) {
                                    throw Particles.b("e", (Object)pl_06, (long)6966631346598945399L, (long)l2);
                                }
                                di_03 = di_02;
                                if (callSite != null) break block25;
                            }
                            catch (pl_0 pl_07) {
                                throw Particles.b("e", (Object)pl_07, (long)6966631346598945399L, (long)l2);
                            }
                            sI = di_03.a(an_2.L.j());
                            try {
                                if (sI != null) {
                                    Object[] objectArray = new Object[3];
                                    objectArray[2] = l;
                                    objectArray[1] = (int)Particles.a("p", (int)2549, (long)(0x43F0658CC6B1122L ^ l2));
                                    objectArray[0] = sI;
                                    this.f(objectArray);
                                }
                            }
                            catch (pl_0 pl_08) {
                                throw Particles.b("e", (Object)pl_08, (long)6966631346598945399L, (long)l2);
                            }
                        }
                        di_03 = di_04;
                    }
                    try {
                        if (callSite != null) break block28;
                        bl = di_03 instanceof H_;
                    }
                    catch (pl_0 pl_09) {
                        throw Particles.b("e", (Object)pl_09, (long)6966631346598945399L, (long)l2);
                    }
                }
                if (!bl) break block29;
                di_03 = di_04;
            }
            di_02 = (H_)di_03;
            if (this.Z.P()) {
                sI = an_2.L.j().C(di_02.g());
                try {
                    if (sI instanceof ces_0) {
                        Object[] objectArray = new Object[3];
                        objectArray[2] = l;
                        objectArray[1] = (int)Particles.a("p", (int)2267, (long)(0x6C1231DC28059014L ^ l2));
                        objectArray[0] = sI;
                        this.f(objectArray);
                    }
                }
                catch (pl_0 pl_010) {
                    throw Particles.b("e", (Object)pl_010, (long)6966631346598945399L, (long)l2);
                }
            }
        }
    }

    private void f(Object[] objectArray) {
        SI sI = (SI)objectArray[0];
        long l = (Long)objectArray[2];
        int n = (Integer)objectArray[1];
        long l2 = (l = d ^ l) ^ 0x1405B5E49AA5L;
        ia_2.N().M().execute(() -> {
            block9: {
                Object[] objectArray;
                Particles uJ;
                block10: {
                    long l2;
                    block11: {
                        Object[] objectArray2;
                        block8: {
                            l2 = (l2 = d ^ l2) ^ 0x7E49F0162E07L;
                            objectArray2 = Particles.b("e", (long)7383898273145736670L, (long)l2);
                            try {
                                try {
                                    uJ = this;
                                    if (objectArray2 != null) break block8;
                                    if (!uJ.L()) break block9;
                                }
                                catch (pl_0 pl_02) {
                                    throw Particles.b("e", (Object)pl_02, (long)7383655449027978401L, (long)l2);
                                }
                                uJ = this;
                            }
                            catch (pl_0 pl_03) {
                                throw Particles.b("e", (Object)pl_03, (long)7383655449027978401L, (long)l2);
                            }
                        }
                        try {
                            try {
                                objectArray = objectArray2;
                                if (-4620487417355665251L >= l2) break block10;
                                if (objectArray != null) break block11;
                                if (!uJ.k()) break block9;
                            }
                            catch (pl_0 pl_04) {
                                throw Particles.b("e", (Object)pl_04, (long)7383655449027978401L, (long)l2);
                            }
                            uJ = this;
                        }
                        catch (pl_0 pl_05) {
                            throw Particles.b("e", (Object)pl_05, (long)7383655449027978401L, (long)l2);
                        }
                    }
                    Object[] objectArray3 = new Object[3];
                    objectArray3[2] = l2;
                    objectArray3[1] = n;
                    objectArray = objectArray3;
                    objectArray3[0] = sI;
                }
                uJ.s(objectArray);
            }
        });
    }

    private void s(Object[] objectArray) {
        int n = (Integer)objectArray[1];
        long l = (Long)objectArray[2];
        SI sI = (SI)objectArray[0];
        long l2 = (l = d ^ l) ^ 0x278496054C24L;
        CallSite callSite = Particles.b("e", (long)-1939215076340511056L, (long)l);
        for (int i = 0; i < n; ++i) {
            mz_2 mz_22 = new mz_2(sI.v() + (double)J1.P(-0.2f, 0.2f), sI.a() + (double)J1.P(0.0f, sI.T()), sI.I() + (double)J1.P(-0.2f, 0.2f));
            Object[] objectArray2 = new Object[1];
            objectArray2[0] = l2;
            this.a.add(new mv_2(mz_22, vi_2.x, this.u(objectArray2), this.F.O()));
            if (callSite == null) continue;
        }
    }

    private mz_2 u(Object[] objectArray) {
        long l = (Long)objectArray[0];
        l = d ^ l;
        try {
            if (this.p.L(1)) {
                return new mz_2(0.0, J1.P(-0.2f, -0.05f), 0.0);
            }
        }
        catch (pl_0 pl_02) {
            throw Particles.b("e", (Object)pl_02, (long)313943897890080386L, (long)l);
        }
        return new mz_2(J1.P(-0.03f, 0.03f), J1.P(-0.03f, 0.03f), J1.P(-0.03f, 0.03f));
    }

    @Override
    public @Nullable od_1 f(cc_1 cc_12) {
        od_1 od_12;
        try {
            od_12 = cc_12 == cc_1.A ? od_1.Q : null;
        }
        catch (pl_0 pl_02) {
            throw Particles.a(pl_02);
        }
        return od_12;
    }

     


    @Override
    public void x(cc_1 local1_1, J local2_2, dw_0 local3_3) {
         


















        throw new IllegalStateException("Decompilation failed");
    }

    private static   od_2 lambda$submit$0(od_2 od_22) {
        return od_22.m(255.0);
    }

     


    static {
        block9: {
            block8: {
                Particles.d = odd.WB(MethodHandles.lookup().lookupClass());
                Particles.q = new Object[7];
                Particles.v = new String[7];
                Particles.a();
                Particles.o = new HashMap<K, V>(13);
                var0 = Particles.d ^ 46546487356792L;
                local2_1 = Cipher.getInstance("DES/CBC/NoPadding");
                v0 = SecretKeyFactory.getInstance("DES");
                v1 = new byte[8];
                v2 = v1;
                v1[0] = (byte)(var0 >>> 56);
                for (local3_2 = 1; local3_2 < 8; ++local3_2) {
                    v2 = v2;
                    v2[local3_2] = (byte)(var0 << local3_2 * 8 >>> 56);
                }
                local2_1.init(2, (Key)v0.generateSecret(new DESKeySpec(v2)), new IvParameterSpec(new byte[8]));
                local8_3 = new long[49];
                local5_4 = 0;
                local6_5 = "\u00fc\u001fvQ\u00c0;_h\u00b1\u0097\u0011\u00c4l\u009d6\u00af\u00bb\u001b\u00d4%%\u00d8/o\u0002\u008a!5\u00b6^\u001f\u0011\u00ff\u008dT^\u0003B\u00e8b#\u0005\u00df\u00fc[\u001c\u0003IJ7\u0005v\u00f2\u00a6\u00e8\u00f6n\u0001L|M\u0012Ij\u0001\u00bc\u00019/`\u00b6S\u00b4\u00a4\u001cR,~O\u00dbR\u00ad\u00a0\u009d\u00d4:\u0004\u00b2\u00f8\u00db\u00ea\u0004\u0019\u00e8\u00ab\u00a6\u0097\u00afY\u008f\u00f3\u00cbN\u00c5\u00fe\u0011\u0093\u000e/\u00a3\r\u0001\u00db\u0013\u0016\u0087\u008d\u00ad\u0015K\u00e6\u00eb`n\u001c\u00e0Hq\u00df\u00f9s\u00aa\u00d5PRO\u00ba\u00b2[F\u000b\u00a5+\u00d3x\u0080\u0093s\u00dd\u00f3\u00be\u0093*T\u0007S\u00f0\u00d5\u00d1\u00e3$\u0083\u00b0D*\u00d4\u00d4:j\u00d3p\u0082i\u00db\u00fd\u00b1\u00c4\u00e0\u0006\u0083\u0083;v\u00b9\u00fe<\u00f8!bop5j\u00e2\u00a5\u00f75\u00f3\u0012\u00ef\u0083\u00ebj\u0081\u00a8%\u00f3X \u00ce+A\u0095f\u008c\u008d\u0011L\u00c0~\b\u00a0R3\u0098\u00a7$J\u00dc\u0006@\u009a\u00e5?\u000e(g\u00cb\u00e6\u00ae \u009c9e\u00fa\u00e6\u00bfn\u0080=\u0082)\u009c\u008fe\u0007\u001e\u00f3\u00d4\u00d1\u0015\u0080\u00d0/\u00e2\u00ee}%\u009f\u0001\u00b5\u0003\u00ce\u00ab?\u00f6:\u009f\u00ba$@\u00d3K_\u00ee{\u00cez\u0095\u00ed\u009e(3%\u0011{\u00a9`\u00a7\u0018t\u00b75C\u00ee\u00fe\u00b1g\u0006\u0018\u00db6\u0000\u0015\u00ca9\u00ee\u0093\u001eF\u00f8X\u00c5\u00c6\u00c2\u001e\u00d8\u001f_\u00e6\u00d0\u00c6yP,\u00c3\u00d8v\u00ac\u00e0@\u00c4\u009e\u009a\u00a6\u0001B`\u00af\u00dd\u00e3A\u008f\u00f5\u00b6p\u00c85\u000f\u008e\u00b7\u0017l\u00c1\u00da\u00b3`\u00dd\u00e0\u00e8:\u00b1Q\u0089\u000e\u00cb";
                local7_6 = "\u00fc\u001fvQ\u00c0;_h\u00b1\u0097\u0011\u00c4l\u009d6\u00af\u00bb\u001b\u00d4%%\u00d8/o\u0002\u008a!5\u00b6^\u001f\u0011\u00ff\u008dT^\u0003B\u00e8b#\u0005\u00df\u00fc[\u001c\u0003IJ7\u0005v\u00f2\u00a6\u00e8\u00f6n\u0001L|M\u0012Ij\u0001\u00bc\u00019/`\u00b6S\u00b4\u00a4\u001cR,~O\u00dbR\u00ad\u00a0\u009d\u00d4:\u0004\u00b2\u00f8\u00db\u00ea\u0004\u0019\u00e8\u00ab\u00a6\u0097\u00afY\u008f\u00f3\u00cbN\u00c5\u00fe\u0011\u0093\u000e/\u00a3\r\u0001\u00db\u0013\u0016\u0087\u008d\u00ad\u0015K\u00e6\u00eb`n\u001c\u00e0Hq\u00df\u00f9s\u00aa\u00d5PRO\u00ba\u00b2[F\u000b\u00a5+\u00d3x\u0080\u0093s\u00dd\u00f3\u00be\u0093*T\u0007S\u00f0\u00d5\u00d1\u00e3$\u0083\u00b0D*\u00d4\u00d4:j\u00d3p\u0082i\u00db\u00fd\u00b1\u00c4\u00e0\u0006\u0083\u0083;v\u00b9\u00fe<\u00f8!bop5j\u00e2\u00a5\u00f75\u00f3\u0012\u00ef\u0083\u00ebj\u0081\u00a8%\u00f3X \u00ce+A\u0095f\u008c\u008d\u0011L\u00c0~\b\u00a0R3\u0098\u00a7$J\u00dc\u0006@\u009a\u00e5?\u000e(g\u00cb\u00e6\u00ae \u009c9e\u00fa\u00e6\u00bfn\u0080=\u0082)\u009c\u008fe\u0007\u001e\u00f3\u00d4\u00d1\u0015\u0080\u00d0/\u00e2\u00ee}%\u009f\u0001\u00b5\u0003\u00ce\u00ab?\u00f6:\u009f\u00ba$@\u00d3K_\u00ee{\u00cez\u0095\u00ed\u009e(3%\u0011{\u00a9`\u00a7\u0018t\u00b75C\u00ee\u00fe\u00b1g\u0006\u0018\u00db6\u0000\u0015\u00ca9\u00ee\u0093\u001eF\u00f8X\u00c5\u00c6\u00c2\u001e\u00d8\u001f_\u00e6\u00d0\u00c6yP,\u00c3\u00d8v\u00ac\u00e0@\u00c4\u009e\u009a\u00a6\u0001B`\u00af\u00dd\u00e3A\u008f\u00f5\u00b6p\u00c85\u000f\u008e\u00b7\u0017l\u00c1\u00da\u00b3`\u00dd\u00e0\u00e8:\u00b1Q\u0089\u000e\u00cb".length();
                local4_7 = 0;
                while (true) {
                    local9_8 = local6_5.substring(local4_7, local4_7 += 8).getBytes("ISO-8859-1");
                    v3 = local8_3;
                    v4 = local5_4++;
                    v5 = ((long)local9_8[0] & 255L) << 56 | ((long)local9_8[1] & 255L) << 48 | ((long)local9_8[2] & 255L) << 40 | ((long)local9_8[3] & 255L) << 32 | ((long)local9_8[4] & 255L) << 24 | ((long)local9_8[5] & 255L) << 16 | ((long)local9_8[6] & 255L) << 8 | (long)local9_8[7] & 255L;
                    v6 = -1;
                    break block8;
                    break;
                }

                

                while (true) {
                    v3[v4] = v7;
                    if (local4_7 < local7_6) {   }
                    local6_5 = "(p1D\u00fd\u00ebf\u00c8A\u0085\u008cR\u00f4\u0015\u009b\u00f3";
                    local7_6 = "(p1D\u00fd\u00ebf\u00c8A\u0085\u008cR\u00f4\u0015\u009b\u00f3".length();
                    local4_7 = 0;
                    while (true) {
                        local9_8 = local6_5.substring(local4_7, local4_7 += 8).getBytes("ISO-8859-1");
                        v3 = local8_3;
                        v4 = local5_4++;
                        v5 = ((long)local9_8[0] & 255L) << 56 | ((long)local9_8[1] & 255L) << 48 | ((long)local9_8[2] & 255L) << 40 | ((long)local9_8[3] & 255L) << 32 | ((long)local9_8[4] & 255L) << 24 | ((long)local9_8[5] & 255L) << 16 | ((long)local9_8[6] & 255L) << 8 | (long)local9_8[7] & 255L;
                        v6 = 0;
                        break block8;
                        break;
                    }
                    break;
                }

                

                while (true) {
                    v3[v4] = v7;
                    if (local4_7 < local7_6) {   }
                    break block9;
                    break;
                }
            }
            local10_9 = v5;
            local12_10 = local2_1.doFinal(new byte[]{(byte)(local10_9 >>> 56), (byte)(local10_9 >>> 48), (byte)(local10_9 >>> 40), (byte)(local10_9 >>> 32), (byte)(local10_9 >>> 24), (byte)(local10_9 >>> 16), (byte)(local10_9 >>> 8), (byte)local10_9});
            v7 = ((long)local12_10[0] & 255L) << 56 | ((long)local12_10[1] & 255L) << 48 | ((long)local12_10[2] & 255L) << 40 | ((long)local12_10[3] & 255L) << 32 | ((long)local12_10[4] & 255L) << 24 | ((long)local12_10[5] & 255L) << 16 | ((long)local12_10[6] & 255L) << 8 | (long)local12_10[7] & 255L;
            switch (v6) {
                default: {
                    
                }
                

                

                
            }
        }
        Particles.j = local8_3;
        Particles.n = new ConcurrentHashMap<K, V>();
    }

    private static pl_0 a(pl_0 pl_02) {
        return pl_02;
    }

    private static int a(int n, long l) {
        byte[] byArray;
        int n2 = n ^ (int)(l & 0x7FFFL) ^ 0x7875;
        UUID uUID = new UUID(n2, l);
        Object v = Particles.n.get(uUID);
        if (v != null) {
            return (Integer)v;
        }
        byte[] byArray2 = new byte[]{(byte)(l >>> 56), (byte)(l >>> 48), (byte)(l >>> 40), (byte)(l >>> 32), (byte)(l >>> 24), (byte)(l >>> 16), (byte)(l >>> 8), (byte)l};
        long l2 = j[n2];
        byte[] byArray3 = new byte[]{(byte)(l2 >>> 56), (byte)(l2 >>> 48), (byte)(l2 >>> 40), (byte)(l2 >>> 32), (byte)(l2 >>> 24), (byte)(l2 >>> 16), (byte)(l2 >>> 8), (byte)l2};
        Long l3 = Thread.currentThread().threadId();
        Object[] objectArray = (Object[])o.get(l3);
        try {
            if (objectArray == null) {
                objectArray = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
                o.put(l3, objectArray);
            }
            DESKeySpec dESKeySpec = new DESKeySpec(byArray2);
            SecretKey secretKey = ((SecretKeyFactory)objectArray[1]).generateSecret(dESKeySpec);
            Cipher cipher = (Cipher)objectArray[0];
            cipher.init(2, (Key)secretKey, (IvParameterSpec)objectArray[2]);
            byArray = cipher.doFinal(byArray3);
        }
        catch (Exception exception) {
            throw new RuntimeException("a/Particles", exception);
        }
        int n3 = (byArray[4] & 0xFF) << 24 | (byArray[5] & 0xFF) << 16 | (byArray[6] & 0xFF) << 8 | byArray[7] & 0xFF;
        Integer n4 = n3;
        Integer n5 = Particles.n.putIfAbsent(uUID, n4);
        if (n5 == null) {
            n5 = n4;
        }
        return n5;
    }

    private static int a(int n, long l, int n2, int n3, long l2) {
        if (n == n3 && l == l2) {
            return n2;
        }
        throw new IllegalArgumentException();
    }

    private static int a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, Object[] objectArray) {
        int n = (Integer)objectArray[0];
        long l = (Long)objectArray[1];
        int n2 = Particles.a(n, l);
        mutableCallSite.setTarget(MethodHandles.insertArguments(cfr_ldc_0(), 0, n, l, n2));
        return n2;
    }

    private static CallSite a(MethodHandles.Lookup lookup, String string, MethodType methodType) {
        MutableCallSite mutableCallSite = new MutableCallSite(methodType);
        try {
            mutableCallSite.setTarget(MethodHandles.explicitCastArguments(MethodHandles.insertArguments(cfr_ldc_1().asCollector(Object[].class, methodType.parameterCount()), 0, lookup, mutableCallSite, string), methodType));
        }
        catch (Exception exception) {
            throw new RuntimeException("a/Particles" + " : " + string + " : " + methodType.toString(), exception);
        }
        return mutableCallSite;
    }

    private static int a(long l, long l2) {
        int n;
        int n2;
        int n3 = (int)((l ^= l2 << 48 | l2) >>> 46);
        if (v[n3] != null) {
            return n3;
        }
        Object object = q[n3];
        if (!(object instanceof String)) {
            return n3;
        }
        int n4 = 0;
        n4 = switch ((int)(l >>> 42 & 0x3FL)) {
            case 0 -> 27;
            case 1 -> 20;
            case 2 -> 18;
            case 3 -> 13;
            case 4 -> 21;
            case 5 -> 2;
            case 6 -> 1;
            case 7 -> 15;
            case 8 -> 44;
            case 9 -> 41;
            case 10 -> 10;
            case 11 -> 16;
            case 12 -> 24;
            case 13 -> 49;
            case 14 -> 7;
            case 15 -> 58;
            case 16 -> 3;
            case 17 -> 53;
            case 18 -> 52;
            case 19 -> 6;
            case 20 -> 9;
            case 21 -> 57;
            case 22 -> 26;
            case 23 -> 25;
            case 24 -> 62;
            case 25 -> 14;
            case 26 -> 33;
            case 27 -> 61;
            case 28 -> 29;
            case 29 -> 28;
            case 30 -> 45;
            case 31 -> 17;
            case 32 -> 60;
            case 33 -> 4;
            case 34 -> 35;
            case 35 -> 31;
            case 36 -> 55;
            case 37 -> 50;
            case 38 -> 63;
            case 39 -> 43;
            case 40 -> 40;
            case 41 -> 51;
            case 42 -> 37;
            case 43 -> 19;
            case 44 -> 32;
            case 45 -> 22;
            case 46 -> 34;
            case 47 -> 56;
            case 48 -> 46;
            case 49 -> 5;
            case 50 -> 39;
            case 51 -> 12;
            case 52 -> 0;
            case 53 -> 42;
            case 54 -> 36;
            case 55 -> 11;
            case 56 -> 23;
            case 57 -> 30;
            case 58 -> 8;
            case 59 -> 47;
            case 60 -> 48;
            case 61 -> 59;
            case 62 -> 38;
            default -> 54;
        };
        int[] nArray = new int[6];
        int n5 = 0;
        while (n5 < 6) {
            n2 = 7 * (5 - n5);
            n = (int)(l >>> n2 & 0x7FL);
            if ((n -= n4) < 0) {
                n += 128;
            }
            nArray[n5] = n;
            ++n5;
        }
        char[] cArray = ((String)object).toCharArray();
        n2 = 0;
        while (n2 < cArray.length) {
            n = nArray[n2 % nArray.length];
            if (n == 0) break;
            cArray[n2] = (char)(cArray[n2] ^ n);
            ++n2;
        }
        Particles.v[n3] = new String(cArray);
        return n3;
    }

    private static void a() {
        Object[] objectArray = q;
        q[0] = "\u0011\u00062]";
        objectArray[1] = "HW0S$k=w;\\5$@o([<m(";
        objectArray[2] = ";_0b";
        objectArray[3] = "*?FI";
        objectArray[4] = "ozG@f'duV\u000f\u0007)o~RU";
        objectArray[5] = "\u001aF@V\u0011\u000f\u001dID^`Z#\u001fF\u0015\u0003MO\\F\u0015\u001f3\u0019HP\r\u001e_ZHP\u0011`";
        Object[] objectArray2 = objectArray;
        objectArray[6] = "I\u0010\u0014\u0005M\u0012\u000f@k\u0000(AK\u0013\u0013\u000fSE\u001e\u0014\u0019c";
    }

    private static Class b(long l, long l2) {
        Object object;
        Class<?> clazz;
        block2: {
            clazz = null;
            int n = Particles.a(l, l2);
            object = q[n];
            try {
                if (!(object instanceof String)) break block2;
                Particles.q[n] = clazz = Class.forName(v[n], false, Particles.class.getClassLoader());
            }
            catch (Exception exception) {
                throw new RuntimeException(exception.toString());
            }
        }
        clazz = (Class<?>)object;
        return clazz;
    }

    private static Field a(Class clazz, String string, Class clazz2) {
        for (Field field : clazz.getDeclaredFields()) {
            if (!field.getName().equals(string) || field.getType() != clazz2) continue;
            return field;
        }
        return null;
    }

    private static Field b(Class clazz, String string, Class clazz2) {
        Field field = Particles.a(clazz, string, clazz2);
        if (field != null) {
            return field;
        }
        Class<?>[] classArray = clazz.getInterfaces();
        if (classArray != null) {
            for (int i = 0; i < classArray.length; ++i) {
                field = Particles.b(classArray[i], string, clazz2);
                if (field == null) continue;
                return field;
            }
        }
        return null;
    }

    private static Field c(long l, long l2) {
        int n = Particles.a(l, l2);
        Object object = q[n];
        if (object instanceof String) {
            String string = v[n];
            int n2 = string.indexOf(8);
            Class clazz = Particles.b(Long.parseLong(string.substring(0, n2), 36), 0L);
            int n3 = string.indexOf(8, ++n2);
            String string2 = string.substring(n2, n3);
            Class clazz2 = Particles.b(Long.parseLong(string.substring(++n3), 36), 0L);
            Class clazz3 = clazz;
            while (true) {
                Field field;
                if ((field = Particles.a(clazz3, string2, clazz2)) != null) {
                    Particles.q[n] = new AbstractMap.SimpleImmutableEntry<Field, Class>(field, clazz);
                    return field;
                }
                Class<?>[] classArray = clazz3.getInterfaces();
                if (classArray != null) {
                    for (int i = 0; i < classArray.length; ++i) {
                        field = Particles.b(classArray[i], string2, clazz2);
                        if (field == null) continue;
                        Particles.q[n] = new AbstractMap.SimpleImmutableEntry<Field, Class>(field, clazz);
                        return field;
                    }
                }
                if (clazz3.getName().equals("java.lang.Object")) break;
                if ((clazz3 = clazz3.getSuperclass()) != null) continue;
                clazz3 = Particles.b(330586722692187L, 0L);
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchFieldException in ").append(clazz.getName()).append(' ').append(clazz2.getName()).append(' ').append(string2);
            throw new RuntimeException(stringBuffer.toString());
        }
        return (Field)((AbstractMap.SimpleImmutableEntry)object).getKey();
    }

    private static Method a(Class clazz, String string, Class clazz2, int n, Class[] classArray) {
        block0: for (Method method : clazz.getDeclaredMethods()) {
            Class<?>[] classArray2;
            if (!method.getName().equals(string) || method.getReturnType() != clazz2 || (classArray2 = method.getParameterTypes()).length != n) continue;
            for (int i = 0; i < n; ++i) {
                if (classArray2[i] != classArray[i]) continue block0;
            }
            return method;
        }
        return null;
    }

    private static Method b(Class clazz, String string, Class clazz2, int n, Class[] classArray) {
        Method method = Particles.a(clazz, string, clazz2, n, classArray);
        if (method != null) {
            return method;
        }
        Class<?>[] classArray2 = clazz.getInterfaces();
        if (classArray2 != null) {
            for (int i = 0; i < classArray2.length; ++i) {
                method = Particles.b(classArray2[i], string, clazz2, n, classArray);
                if (method == null) continue;
                return method;
            }
        }
        return null;
    }

    private static Method d(long l, long l2) {
        int n = Particles.a(l, l2);
        Object object = q[n];
        if (object instanceof String) {
            Class<?>[] classArray;
            Class clazz;
            Class clazz2;
            Class[] classArray2;
            int n2;
            String string;
            Class clazz3;
            block10: {
                String string2 = v[n];
                int n3 = string2.indexOf(8);
                clazz3 = Particles.b(Long.parseLong(string2.substring(0, n3), 36), 0L);
                int n4 = string2.indexOf(8, ++n3);
                string = string2.substring(n3, n4);
                int n5 = -1;
                int n6 = n4;
                do {
                    ++n5;
                    ++n6;
                } while ((n6 = string2.indexOf(8, n6)) > -1);
                n2 = n5 - 1;
                classArray2 = new Class[n2];
                clazz2 = null;
                n6 = n4 + 1;
                for (int i = 0; i < n5; ++i) {
                    int n7 = string2.indexOf(8, n6);
                    clazz2 = Particles.b(Long.parseLong(string2.substring(n6, n7), 36), 0L);
                    if (i < n2) {
                        classArray2[i] = clazz2;
                    }
                    n6 = n7 + 1;
                }
                clazz = clazz3;
                do {
                    if ((classArray = Particles.a(clazz, string, clazz2, n2, classArray2)) != null) {
                        Particles.q[n] = new AbstractMap.SimpleImmutableEntry<Method, Class>((Method)classArray, clazz3);
                        return classArray;
                    }
                    if (clazz.getName().equals("java.lang.Object")) break block10;
                } while ((clazz = clazz.getSuperclass()) != null);
                clazz = Particles.b(330586722692187L, 0L);
            }
            clazz = clazz3;
            while (true) {
                if ((classArray = clazz.getInterfaces()) != null) {
                    for (int i = 0; i < classArray.length; ++i) {
                        Method method = Particles.b(classArray[i], string, clazz2, n2, classArray2);
                        if (method == null) continue;
                        Particles.q[n] = new AbstractMap.SimpleImmutableEntry<Method, Class>(method, clazz3);
                        return method;
                    }
                }
                if (clazz.getName().equals("java.lang.Object")) break;
                if ((clazz = clazz.getSuperclass()) != null) continue;
                clazz = Particles.b(330586722692187L, 0L);
            }
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("NoSuchMethodException in ").append(clazz3.getName()).append(' ').append(clazz2.getName()).append(' ').append(string).append('(');
            int n8 = 0;
            while (n8 < n2) {
                stringBuffer.append(classArray2[n8].getName());
                if (++n8 >= n2) continue;
                stringBuffer.append(", ");
            }
            stringBuffer.append(')');
            throw new RuntimeException(stringBuffer.toString());
        }
        return (Method)((AbstractMap.SimpleImmutableEntry)object).getKey();
    }

    private static MethodHandle a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, MethodType methodType, long l, long l2) {
        char c = string.charAt(0);
        MethodHandle methodHandle = null;
        Field field = null;
        Method method = null;
        try {
            if (c == '\u00ec' || c == 'z' || c == 'N' || c == 'n') {
                field = Particles.c(l, l2);
                Class clazz = (Class)((AbstractMap.SimpleImmutableEntry)q[Particles.a(l, l2)]).getValue();
                String string2 = field.getName();
                Class<?> clazz2 = field.getType();
                methodHandle = c == '\u00ec' ? lookup.findGetter(clazz, string2, clazz2) : (c == 'z' ? lookup.findSetter(clazz, string2, clazz2) : (c == 'N' ? lookup.findStaticGetter(clazz, string2, clazz2) : lookup.findStaticSetter(clazz, string2, clazz2)));
            } else {
                method = Particles.d(l, l2);
                Class clazz = (Class)((AbstractMap.SimpleImmutableEntry)q[Particles.a(l, l2)]).getValue();
                String string3 = method.getName();
                MethodType methodType2 = MethodType.methodType(method.getReturnType(), method.getParameterTypes());
                methodHandle = c == 'k' ? lookup.findVirtual(clazz, string3, methodType2) : (c == 'e' ? lookup.findStatic(clazz, string3, methodType2) : lookup.findSpecial(clazz, string3, methodType2, clazz));
            }
            return MethodHandles.dropArguments(methodHandle, methodType.parameterCount() - 2, new Class[]{Long.TYPE, Long.TYPE});
        }
        catch (Exception exception) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(exception.getClass().getName()).append(" : ").append(field != null ? field.toString() : (method != null ? method.toString() : " null ")).append(" : ").append(exception.toString());
            throw new RuntimeException(stringBuilder.toString());
        }
    }

    private static Object a(MethodHandles.Lookup lookup, MutableCallSite mutableCallSite, String string, MethodType methodType, Object[] objectArray) {
        int n = objectArray.length - 2;
        long l = (Long)objectArray[n];
        long l2 = (Long)objectArray[++n];
        MethodHandle methodHandle = Particles.a(lookup, mutableCallSite, string, methodType, l, l2);
        mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
        return methodHandle.asSpreader(Object[].class, objectArray.length).invoke(objectArray);
    }

    private static CallSite b(MethodHandles.Lookup lookup, String string, MethodType methodType) {
        MutableCallSite mutableCallSite = new MutableCallSite(methodType);
        try {
            mutableCallSite.setTarget(MethodHandles.explicitCastArguments(MethodHandles.insertArguments(cfr_ldc_2().asCollector(Object[].class, methodType.parameterCount()), 0, lookup, mutableCallSite, string, methodType), methodType));
        }
        catch (Exception exception) {
            throw new RuntimeException("a/Particles" + " : " + string + " : " + methodType.toString(), exception);
        }
        return mutableCallSite;
    }

     


    static MethodHandle cfr_ldc_0() {
        try {
            return MethodHandles.lookup().findStatic(Particles.class, "a", MethodType.fromMethodDescriptorString("(IJIIJ)I", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }

     


    static MethodHandle cfr_ldc_1() {
        try {
            return MethodHandles.lookup().findStatic(Particles.class, "a", MethodType.fromMethodDescriptorString("(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/invoke/MutableCallSite;Ljava/lang/String;[Ljava/lang/Object;)I", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }

     


    static MethodHandle cfr_ldc_2() {
        try {
            return MethodHandles.lookup().findStatic(Particles.class, "a", MethodType.fromMethodDescriptorString("(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/invoke/MutableCallSite;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/Object;", null));
        }
        catch (NoSuchMethodException | IllegalAccessException except) {
            throw new IllegalArgumentException(except);
        }
    }
}

 




