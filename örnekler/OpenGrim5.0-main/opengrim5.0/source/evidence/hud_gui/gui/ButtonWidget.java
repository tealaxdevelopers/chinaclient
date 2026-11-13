 














package grim.gui;
public class ButtonWidget
extends InteractiveWidgetBase {

     
    private final GUIWidgetFactoryBuilder B;

     
    private final Runnable O;

     
    private final long r;

    ButtonWidget(GUIWidgetTreeRoot scene, GUIWidgetFactoryBuilder factory, Runnable action, BaseGUILayoutWidget[] children, long style) {
        super(scene, children);
        this.B = factory;
        this.O = action;
        this.r = style;
    }

     
    public void k() {
        if (!this.t()) {
            return;
        }
        this.O.run();
        this.B.a(this);
    }

     
    public boolean t() {
        return true;
    }

    long o(Object[] objectArray) {
        return this.r;
    }

     
    void I(Object[] local1_1) {
        
    }
}

 




