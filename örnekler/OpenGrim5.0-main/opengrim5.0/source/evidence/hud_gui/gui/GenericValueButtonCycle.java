 














package grim.gui;
import java.util.Objects;

public final class GenericValueButtonCycle<T>
extends SealedGenericValueWidget<T> {

     
    private T d;

    GenericValueButtonCycle(GUIWidgetTreeRoot scene, T value) {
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

 




