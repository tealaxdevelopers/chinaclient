 














package a;

import java.util.ArrayList;
import java.util.List;

public abstract sealed class HQ
permits HG, LF, LN, LZ, LA, LM {

     
    final yT H;

     
    long F;

     
    boolean I;

     
    private final List<Vw> E = new ArrayList<Vw>(0);

    HQ(yT scene) {
        this.H = scene;
    }

     
    public long L() {
        return this.F;
    }

     
    void B() {
        if (!this.I) {
            this.I = true;
        }
        this.H.r(this);
    }

     
    void m() {
    }

     
    void C() {
        ++this.F;
        this.H.r(this);
    }

     
    void I() {
    }

    void t(Vw child) {
        this.E.add(child);
    }

    void b(Vw child) {
        this.E.remove(child);
    }

     
    static int I(int value, int max) {
        if (value < 0 || value >= max) {
            throw new IllegalArgumentException("index out of range: " + value);
        }
        return value;
    }

    int t() {
        return this.E.size();
    }

     
    void r(long revision) {
        for (int i = 0; i < this.E.size(); ++i) {
            this.E.get(i).a(revision);
        }
    }
}

 




