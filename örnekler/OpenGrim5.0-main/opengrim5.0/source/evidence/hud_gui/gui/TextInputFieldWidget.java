 














package grim.gui;
public final class TextInputFieldWidget
extends SealedFloatWidgetBase {

     
    private final V5 l;

     
    private float a;

    TextInputFieldWidget(GUIWidgetTreeRoot scene, EQ text, BaseGUILayoutWidget... children) {
        super(scene);
        this.l = new Ve(this, scene, this, children, text);
    }

    @Override
    public float j() {
        return this.a;
    }

    void m(Object[] objectArray) {
        this.l.g();
    }

    InteractiveWidgetBase Z() {
        return this.l;
    }
}

 




