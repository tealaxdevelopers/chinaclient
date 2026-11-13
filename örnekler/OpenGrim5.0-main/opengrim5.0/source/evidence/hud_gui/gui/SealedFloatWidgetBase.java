 














package grim.gui;
public abstract sealed class SealedFloatWidgetBase
extends BaseGUILayoutWidget
permits FloatSliderWidget, TextInputFieldWidget {

    SealedFloatWidgetBase(GUIWidgetTreeRoot scene) {
        super(scene);
    }

     
    public abstract float j();
}

 




