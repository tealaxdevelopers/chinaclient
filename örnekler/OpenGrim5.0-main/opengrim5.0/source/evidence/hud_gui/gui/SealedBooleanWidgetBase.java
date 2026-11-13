 














package grim.gui;
public abstract sealed class SealedBooleanWidgetBase
extends BaseGUILayoutWidget
permits GUIWindowLayerContainer, ToggleCheckboxWidget {

    SealedBooleanWidgetBase(GUIWidgetTreeRoot scene) {
        super(scene);
    }

     
    public abstract boolean H();
}

 




