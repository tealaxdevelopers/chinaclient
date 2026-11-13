 











package a;

import org.jspecify.annotations.Nullable;

public class Pe {

     
    private final U_ i;

     
    private final Uj P;

     
    private final vZ w;

     
    private boolean Q;

    Pe(U_ u_, Uj uj, vZ vZ2) {
        this.i = u_;
        this.P = uj;
        this.w = vZ2;
    }

     
    public Uj e() {
        return this.P;
    }

     
    public vZ E() {
        return this.w;
    }

     
    public void v() {
        if (!this.Q) {
            this.Q = true;
            this.w.k();
        }
    }

     
    public A1 e2() {
        return this.i.k();
    }

     
    public void G() {
        if (this.Q) {
            this.Q = false;
            this.w.r();
        }
    }

     
    public boolean r() {
        return this.Q;
    }

    public static void f(AY[] aYArray) {
        
    }

    public static AY[] d() {
        return null;
    }
}

 




