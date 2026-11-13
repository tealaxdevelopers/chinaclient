 














package grim.gui;
public abstract sealed class SealedGenericValueWidget<T>
extends BaseGUILayoutWidget
permits GenericValueButtonCycle, SupplierDrivenLabelWidget, DropdownWidget {

    SealedGenericValueWidget(GUIWidgetTreeRoot scene) {
        super(scene);
    }

     
    public abstract T V();
}

 




