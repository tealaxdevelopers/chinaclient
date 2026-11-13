 














package grim.gui;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class GUIWidgetTreeRoot {

     
    private final rG N;

     
    private final List<GUIWidgetFactoryBuilder> u;

     
    private final List<BaseGUILayoutWidget> l;

     
    private final iV S;

     
    private final List<V5> z;

     
    private final List<pF> b;

     
    private long t;
    private long O;
    private long w;

     
    private boolean Q;

     
    private @Nullable ButtonWidget M;

     
    private boolean y;

    public GUIWidgetTreeRoot(Thread thread) {
        this.N = new rG();
        this.u = new java.util.ArrayList<GUIWidgetFactoryBuilder>();
        this.l = new java.util.ArrayList<BaseGUILayoutWidget>();
        this.S = new iV();
        this.z = new java.util.ArrayList<V5>();
        this.b = new java.util.ArrayList<pF>();
    }

     
    public GUIWidgetFactoryBuilder y() {
        GUIWidgetFactoryBuilder factory = new GUIWidgetFactoryBuilder(this, null);
        this.u.add(factory);
        return factory;
    }

     
    public void U() {
        ++this.w;
        for (GUIWidgetFactoryBuilder factory : this.u) {
            factory.y();
        }
    }

     
    public void K() {
        this.Q = true;
    }

     
    public boolean d() {
        return this.Q;
    }

     
    void r(BaseGUILayoutWidget widget) {
        this.K();
    }

     
    void s(InteractiveWidgetBase helper) {
        this.K();
    }

    public static void O(int[] nArray) {
        
    }

    public static int[] z() {
        return null;
    }
}

 




