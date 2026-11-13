 














package grim.gui;
import java.util.function.BooleanSupplier;

public final class ToggleCheckboxWidget
extends SealedBooleanWidgetBase {

     
    private final V5 r;

     
    private boolean Y;

    ToggleCheckboxWidget(GUIWidgetTreeRoot scene, BooleanSupplier value, BaseGUILayoutWidget... children) {
        super(scene);
        this.r = new Vn(this, scene, this, children, value);
    }

    @Override
    public boolean H() {
        return this.Y;
    }

     
    void m(Object[] objectArray) {
        this.r.g();
    }

     
    InteractiveWidgetBase r() {
        return this.r;
    }
}

 




