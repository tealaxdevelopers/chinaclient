 














package grim.gui;
public final class FloatSliderWidget
extends SealedFloatWidgetBase {

     
    private float A;

    FloatSliderWidget(GUIWidgetTreeRoot scene, float value) {
        super(scene);
        this.A = value;
    }

    @Override
    public float j() {
        return this.A;
    }

     
    public void T(float f) {
        if (f == this.A) {
            return;
        }

        this.A = f;
        this.H.r(this);
    }
}

 




