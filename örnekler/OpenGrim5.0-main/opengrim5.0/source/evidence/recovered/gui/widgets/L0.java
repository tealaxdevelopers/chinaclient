 











package a;

public final class L0
extends LN {

     
    private float A;

    L0(yT scene, float value) {
        super(scene);
        this.A = value;
    }

    @Override
    public float j() {
        return this.A;
    }

     
    public void T(float f) {
        if (f == this.A) {
            return;
        }

        this.A = f;
        this.H.r(this);
    }
}

 




