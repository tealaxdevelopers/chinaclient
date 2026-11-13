 














package grim.gui;
import java.util.function.IntSupplier;

public final class IntegerSliderWidget
extends SealedIntegerWidgetBase {

     
    private final V5 a;

     
    private int k;

    IntegerSliderWidget(GUIWidgetTreeRoot scene, IntSupplier value, BaseGUILayoutWidget... children) {
        super(scene);
        this.a = new V9(this, scene, this, children, value);
    }

    @Override
    public int w() {
        return this.k;
    }

    void m(Object[] objectArray) {
        this.a.g();
    }

    InteractiveWidgetBase N() {
        return this.a;
    }
}

 




