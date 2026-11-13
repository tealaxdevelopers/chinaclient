 














package grim.gui;
import java.util.function.Supplier;

public final class SupplierDrivenLabelWidget<T>
extends SealedGenericValueWidget<T> {

     
    private final V5 p;

     
    private T f;

    SupplierDrivenLabelWidget(GUIWidgetTreeRoot scene, Supplier<T> supplier, BaseGUILayoutWidget... children) {
        super(scene);
        this.p = new VK(this, scene, this, children, supplier);
    }

    @Override
    public T V() {
        return this.f;
    }

    void m(Object[] objectArray) {
        this.p.g();
    }

    InteractiveWidgetBase X() {
        return this.p;
    }
}

 




