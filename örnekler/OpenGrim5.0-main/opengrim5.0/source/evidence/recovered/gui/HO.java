 











package a;

public final class HO
extends HG {

     
    private boolean T;

    HO(yT scene, boolean visible) {
        super(scene);
        this.T = visible;
    }

    @Override
    public boolean H() {
        return this.T;
    }

     
    public void B(boolean bl) {
        if (bl == this.T) {
            return;
        }
        this.T = bl;
        this.H.r(this);
    }
}

 




