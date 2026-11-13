 














package grim.gui;
import java.util.Arrays;

public final class TextLabelWidget
extends BaseGUILayoutWidget {

     
    private final CharSequence f;

     
    private int[] J;

     
    private int o;

    TextLabelWidget(GUIWidgetTreeRoot scene, CharSequence text, int maxWidth) {
        super(scene);
        this.f = text;
        this.J = new int[text.length()];
        this.o = 0;
        this.M(text);
    }

     
    public CharSequence F() {
        return this.f;
    }

     
    public int Z() {
        return this.o;
    }

     
    public int length() {
        return this.J.length;
    }

     






    public void M(CharSequence text) {
        
    }

     


    public void W(int n) {
        if (n > this.J.length) {
            this.resize(n);
        }
    }

    private void resize(int newLength) {
        int[] resized = Arrays.copyOf(this.J, Math.max(newLength, 0));
        Arrays.fill(this.J, 0);
        this.J = resized;
    }

     
    private boolean m(Object[] local1_1) {
        return false;
    }
}

 




