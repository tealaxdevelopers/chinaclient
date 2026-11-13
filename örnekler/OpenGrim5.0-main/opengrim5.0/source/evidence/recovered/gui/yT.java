 











package a;

import java.util.List;
import org.jspecify.annotations.Nullable;

public class yT {

     
    private final rG N;

     
    private final List<Uj> u;

     
    private final List<HQ> l;

     
    private final iV S;

     
    private final List<V5> z;

     
    private final List<pF> b;

     
    private long t;
    private long O;
    private long w;

     
    private boolean Q;

     
    private @Nullable VR M;

     
    private boolean y;

    public yT(Thread thread) {
        this.N = new rG();
        this.u = new java.util.ArrayList<Uj>();
        this.l = new java.util.ArrayList<HQ>();
        this.S = new iV();
        this.z = new java.util.ArrayList<V5>();
        this.b = new java.util.ArrayList<pF>();
    }

     
    public Uj y() {
        Uj factory = new Uj(this, null);
        this.u.add(factory);
        return factory;
    }

     
    public void U() {
        ++this.w;
        for (Uj factory : this.u) {
            factory.y();
        }
    }

     
    public void K() {
        this.Q = true;
    }

     
    public boolean d() {
        return this.Q;
    }

     
    void r(HQ widget) {
        this.K();
    }

     
    void s(Vw helper) {
        this.K();
    }

    public static void O(int[] nArray) {
        
    }

    public static int[] z() {
        return null;
    }
}

 




