 














package grim.gui;
public abstract sealed class SealedIntegerWidgetBase
extends BaseGUILayoutWidget
permits IntegerSliderWidget, IconWidget {

    SealedIntegerWidgetBase(GUIWidgetTreeRoot scene) {
        super(scene);
    }

     
    public abstract int w();
}

 




