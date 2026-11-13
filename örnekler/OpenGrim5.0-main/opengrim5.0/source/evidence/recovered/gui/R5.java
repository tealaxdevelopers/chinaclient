 










package a;

import java.util.List;

public class R5 {

     
    private final CE4 v;

     
    private final II h;

     
    private final Uj F;

     
    private final CFF j;

     
    private int r;

     
    private final List<N3<?>> V;

     
    private final double[] z;

     
    private boolean o;

    private R5(Pe pe, long l, CE4 cE4, II iI) {
        this.v = cE4;
        this.h = iI;
        this.F = pe.e();
        this.j = new CFF();
        this.V = new java.util.ArrayList<N3<?>>();
        this.z = new double[4];
    }

     
    public static R5 L(Pe pe, CE4 cE4, II iI) {
        return new R5(pe, 0L, cE4, iI);
    }

     
    public <M> N3<M> K(gM model, Class<M> type, jR renderer) {
        N3<M> group = new N3<M>(this, model, null, 0L, renderer);
        this.V.add(group);
        return group;
    }

     
    public void M(sl sl2, double d, double d2, double d3) {
        for (N3<?> group : this.V) {
            group.P();
        }
    }

     
    public void K(float f) {
        for (N3<?> group : this.V) {
            group.o();
        }
    }

     
    public void a() {
    }

     
    public void s() {
        this.o = true;
    }

     
    public boolean L() {
        return this.o;
    }

     
    public int q() {
        return this.V.size();
    }

    private void L(Object[] objectArray) {
    }

    private void o(Object[] local1_1) {
    }

    public static void l(String[] stringArray) {
    }

    public static String[] J() {
        return null;
    }
}

 




