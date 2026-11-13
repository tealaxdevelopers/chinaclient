 














package grim.gui;
import java.util.Objects;

public final class DropdownWidget<T>
extends SealedGenericValueWidget<T> {

     
    private final ButtonWidget l;

     
    private T Y;

    DropdownWidget(GUIWidgetTreeRoot scene, ButtonWidget trigger, T value) {
        super(scene);
        this.l = trigger;
        this.Y = Objects.requireNonNull(value);
    }

    @Override
    public T V() {
        return this.Y;
    }

     
    public void L(T t) {
        Objects.requireNonNull(t);

        this.H.s(this.l);
        this.Y = t;
        this.H.r(this);
    }

     
    void t(Object[] objectArray) {
        this.l.k();
    }
}

 




