 














package grim.gui;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class ClientMenuBodyCategoryModule {

     
    public static int I;
    public static int c;
    public static int u;
    public static int Z;
    public static int V;
    public static int K;
    public static int o;
    public static int B;
    public static int T;

     
    public final GUIWindowLayerContainer j;

     
    final IconWidget G;

     
    final GUIWindowLayerContainer J;

     
    final TextLabelWidget W;
    final TextLabelWidget P;
    final TextLabelWidget l;

     
    final ListWidget<MT> x;

     
    final GenericValueButtonCycle<@Nullable Bt> N;
    final GenericValueButtonCycle<@Nullable Bt> k;

     
    final TextLabelWidget Q;
    final TextLabelWidget d;

     
    final nn S;

     
    final CES r;

     
    final tn X;

     
    final we U;

     
    final fx b;

     
    final iG h;

     
    final CE5 z;

     
    final C06 R;

     
    final IconWidget C;

     
    private int O;

     
    private @Nullable AY Y;

     
    private final List<xC> e;

     
    private final List<MT> A;

     
    private int t;

     
    private int F;

     
    private final b1[] f;

     
    private final GUIWindowLayerContainer[] y;

     
    private final int[] w;

     
    private int s;
    private int a;

     
    private @Nullable yR p;

     
    private boolean q;

     
    private Runnable E;

    public ClientMenuBodyCategoryModule(GUIWidgetFactoryBuilder uj) {
        this.O = 0;
        this.e = new ArrayList<xC>();
        this.A = new ArrayList<MT>();
        this.F = 0;
        this.f = new b1[2];
        this.y = new GUIWindowLayerContainer[2];
        this.w = new int[]{-1, -1};
        this.s = 0;
        this.a = 0;
        this.E = ClientMenuBodyCategoryModule::lambda$new$0;

        this.j = uj.u(false);
        this.G = uj.d(0);
        this.J = uj.u(false);

        this.W = uj.O(0);
        this.P = uj.O(0);
        this.l = uj.O(0);
        this.x = uj.c(0);
        this.N = uj.w(null);
        this.Q = uj.O(0);
        this.d = uj.O(0);
        this.k = uj.w(null);

        this.S = new nn(uj);
        this.r = new CES(uj);
        this.X = new tn(uj);
        this.b = new fx(uj);
        this.U = new we(uj,
                (arg0, arg1) -> this.S(0L, arg0, arg1),
                this.b,
                arg0 -> this.m(0L, 0, arg0));
        this.C = uj.d(0);

        this.h = new iG(uj);
        this.h.M(() -> ClientMenuBodyCategoryModule.lambda$new$1(0L));

        this.z = new CE5(uj);
        this.R = new C06(uj, uj.O(0), () -> ClientMenuBodyCategoryModule.lambda$new$2(0L));

        this.r.l(() -> this.X.A());

        for (int i = 0; i < this.f.length; ++i) {
            this.f[i] = new b1(uj);
            this.f[i].b.D(arg0 -> this.s(0L, arg0));
            this.y[i] = uj.u(false);
        }
    }

     
    public native void f(Runnable var1);

     
    public void P() {
        for (int i = 0; i < this.f.length; ++i) {
            this.y[i].B(false);
            this.w[i] = -1;
        }

        this.s = 0;
        this.S.v();
        this.r.d();
        this.X.G();
        this.U.S();
        this.z.l();

        this.O = 0;
        this.Y = null;
        this.A(new Object[0]);
        this.j.B(true);
    }

     
    public native void O();

     



    public void r() {
        this.J.B(true);

        
        this.Q.W(Bm.C().lS());
        this.d.W("UID: " + Bm.C().mW());

        
        this.N(new Object[]{0L, 0L});
        this.r.c(this.Q.X(), this.d.X(), (Bt)this.k.f());
        this.r.T();
        this.S.T();
        this.X.T();
        this.z.T();
        this.R.T();

        
        for (int i = 0; i < this.A.size(); ++i) {
            MT row = this.A.get(i);
            xC entry = this.e.get(i);

            boolean active = entry.O() == this.O;

            MT updated = new MT(entry.Wk(), entry.WS(), entry.JK(), entry.JX(),
                    row.rF(), row.rQ(), row.r_(), active, entry.Wd());

            if (updated != row) {
                this.A.set(i, updated);
            }
        }

        this.x.N(this.A, MT::Wk);
    }

    private native void N(Object[] var1);

     


    native IconWidget NIcon(Object[] var1);

     
    public native void Y();

    private native void S(long var1, @Nullable xC var3, AY var4);

    private native void m(long var1, int var3, HS var4);

    private static native int m(Object[] var0);

    native void x(Object[] var1);

    native void M(Object[] var1);

    native void V(Object[] var1);

    b1 r(Object[] objectArray) {
        return this.f[0];
    }

     

    native b1 YPage(Object[] var1);

    native GUIWindowLayerContainer H(Object[] var1);

    native GUIWindowLayerContainer L(Object[] var1);

    native void Y(Object[] var1);

    private native void Q(Object[] var1);

    private native void Z(Object[] var1);

     
    private boolean P(Object[] objectArray) {
        int index = (Integer)objectArray[0];
        return this.w[0] == index || this.w[1] == index;
    }

    private native int p(Object[] var1);

    native void E(Object[] var1);

    private native void s(long var1, AY var3);

    private native void A(Object[] var1);

    private native void S(Object[] var1);

    private native MT W(Object[] var1);

    private native @Nullable xC c(Object[] var1);

    private static native @Nullable zO U(Object[] var0);

    private native   void lambda$options$1(int var1, long var2);

    private native   void lambda$options$0(int var1);

    private static native   long lambda$new$2(long var0);

    private static native   Collection lambda$new$1(long var0);

    private static native   void lambda$new$0();
}

 




