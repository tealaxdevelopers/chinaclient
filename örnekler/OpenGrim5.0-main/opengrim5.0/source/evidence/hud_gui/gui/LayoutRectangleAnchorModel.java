 














package grim.gui;
import java.util.Objects;

public class LayoutRectangleAnchorModel {

     
    public static final LayoutRectangleAnchorModel a = new LayoutRectangleAnchorModel(0.0f, 0.0f);
     
    public static final LayoutRectangleAnchorModel H = new LayoutRectangleAnchorModel(1.0f, 1.0f);
     
    public static final LayoutRectangleAnchorModel i = new LayoutRectangleAnchorModel(1920.0f, 1080.0f);
     
    public static final LayoutRectangleAnchorModel P = new LayoutRectangleAnchorModel(1.0f, 1.0f);
     
    public static final LayoutRectangleAnchorModel U = new LayoutRectangleAnchorModel(16.0f, 16.0f);
    public static final LayoutRectangleAnchorModel X = new LayoutRectangleAnchorModel(0.5f, 0.5f);
    public static final LayoutRectangleAnchorModel J = new LayoutRectangleAnchorModel(2.0f, 2.0f);
    public static final LayoutRectangleAnchorModel j = new LayoutRectangleAnchorModel(4.0f, 4.0f);

     
    public final float R;

     
    public final float b;

    public LayoutRectangleAnchorModel(float f, float f2) {
        this.R = f;
        this.b = f2;
    }

     
    public LayoutRectangleAnchorModel j(float f) {
        return new LayoutRectangleAnchorModel(this.R * f, this.b * f);
    }

     
    public float M(LayoutRectangleAnchorModel eX2) {
        return this.R * eX2.R + this.b * eX2.b;
    }

     
    public LayoutRectangleAnchorModel z(LayoutRectangleAnchorModel eX2) {
        return new LayoutRectangleAnchorModel(this.R + eX2.R, this.b + eX2.b);
    }

     
    public LayoutRectangleAnchorModel B(float f) {
        return new LayoutRectangleAnchorModel(this.R + f, this.b + f);
    }

     
    public LayoutRectangleAnchorModel u() {
        return new LayoutRectangleAnchorModel(Math.max(0.0f, this.R), Math.max(0.0f, this.b));
    }

     
    public float l() {
        return Math.max(this.R, this.b);
    }

     
    public float t() {
        return Math.min(this.R, this.b);
    }

     
    public float C(LayoutRectangleAnchorModel eX2) {
        return this.R - eX2.R + (this.b - eX2.b);
    }

     
    public LayoutRectangleAnchorModel E() {
        return new LayoutRectangleAnchorModel(Math.min(this.R, this.b), Math.min(this.R, this.b));
    }

     
    public LayoutRectangleAnchorModel P(double d) {
        return new LayoutRectangleAnchorModel((float)((double)this.R * d), (float)((double)this.b * d));
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof LayoutRectangleAnchorModel other)) {
            return false;
        }
        return Float.compare(this.R, other.R) == 0 && Float.compare(this.b, other.b) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.R, this.b);
    }
}

 




