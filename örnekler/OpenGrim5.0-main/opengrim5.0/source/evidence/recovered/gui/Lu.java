 







package a;

public final class Lu
extends LF {

     
    private int s;

    Lu(yT scene, int icon) {
        super(scene);
        this.s = icon;
    }

    @Override
    public int w() {
        return this.s;
    }

     
    public void r(int n) {
        if (n == this.s) {
            return;
        }
        this.s = n;
        this.H.r(this);
    }
}

 




