 














package grim.gui;
public final class IconWidget
extends SealedIntegerWidgetBase {

     
    private int s;

    IconWidget(GUIWidgetTreeRoot scene, int icon) {
        super(scene);
        this.s = icon;
    }

    @Override
    public int w() {
        return this.s;
    }

     
    public void r(int n) {
        if (n == this.s) {
            return;
        }
        this.s = n;
        this.H.r(this);
    }
}

 




