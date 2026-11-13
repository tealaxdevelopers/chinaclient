 

















package a;

public abstract class UU<P extends cm>
extends UI<P> {

     
    private final AQ k;

     
    private final AQ E;

    protected UU(int n, De de, String string, ym<P> ym2) {
        super(n, de, string, ym2);

        this.k = new AQ(this, "Background").A(true);
        this.E = new AQ(this, "Border").A(true);
    }

     



    public final void tick() {
        if (!this.k.f()) {
            return;
        }

        double target = this.b() == null ? 0.0 : 50.0 * this.b().m();
        if (this.b() != null && this.b().m() != target) {
            this.b().d(target);
        }
    }

     
    protected final boolean q() {
        return this.E.f();
    }

     
    protected final native boolean O();

    private native   Boolean lambda$new$0(long var1, short var3);
}

 




