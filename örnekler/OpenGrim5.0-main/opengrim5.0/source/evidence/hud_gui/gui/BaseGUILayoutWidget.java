 














package grim.gui;
import java.util.ArrayList;
import java.util.List;

public abstract sealed class BaseGUILayoutWidget
permits SealedBooleanWidgetBase, SealedIntegerWidgetBase, SealedFloatWidgetBase, SealedGenericValueWidget, TextLabelWidget, ListWidget {

     
    final GUIWidgetTreeRoot H;

     
    long F;

     
    boolean I;

     
    private final List<BaseGUILayoutWidget> E = new ArrayList<BaseGUILayoutWidget>(0);

    BaseGUILayoutWidget(GUIWidgetTreeRoot scene) {
        this.H = scene;
    }

     
    public long L() {
        return this.F;
    }

     
    void B() {
        if (!this.I) {
            this.I = true;
        }
        this.H.r(this);
    }

     
    void m() {
    }

     
    void C() {
        ++this.F;
        this.H.r(this);
    }

     
    void I() {
    }

    void t(BaseGUILayoutWidget child) {
        this.E.add(child);
    }

    void b(BaseGUILayoutWidget child) {
        this.E.remove(child);
    }

     
    static int I(int value, int max) {
        if (value < 0 || value >= max) {
            throw new IllegalArgumentException("index out of range: " + value);
        }
        return value;
    }

    int t() {
        return this.E.size();
    }

     
    void r(long revision) {
        for (int i = 0; i < this.E.size(); ++i) {
            this.E.get(i).r(revision);
        }
    }
}

 




