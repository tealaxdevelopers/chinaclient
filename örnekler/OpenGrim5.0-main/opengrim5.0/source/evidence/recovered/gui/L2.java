 







package a;

import java.util.Objects;

public final class L2<T>
extends LZ<T> {

     
    private T d;

    L2(yT scene, T value) {
        super(scene);
        this.d = value;
    }

    @Override
    public T V() {
        return this.d;
    }

     
    public void y(T t) {
        if (Objects.equals(t, this.d)) {
            return;
        }
        this.d = t;
        this.H.r(this);
    }
}

 




