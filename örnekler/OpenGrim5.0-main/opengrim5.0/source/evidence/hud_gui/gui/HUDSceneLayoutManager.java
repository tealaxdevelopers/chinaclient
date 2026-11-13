 














package grim.gui;
import java.util.List;

public class HUDSceneLayoutManager {

     
    private final CE4 v;

     
    private final UISceneRootRender h;

     
    private final GUIWidgetFactoryBuilder F;

     
    private final HUDUIElementGroup j;

     
    private int r;

     
    private final List<HUDGroupContainerNode<?>> V;

     
    private final double[] z;

     
    private boolean o;

    private HUDSceneLayoutManager(GUIDrawRenderEvent pe, long l, CE4 cE4, UISceneRootRender iI) {
        this.v = cE4;
        this.h = iI;
        this.F = pe.e();
        this.j = new HUDUIElementGroup();
        this.V = new java.util.ArrayList<HUDGroupContainerNode<?>>();
        this.z = new double[4];
    }

     
    public static HUDSceneLayoutManager L(GUIDrawRenderEvent pe, CE4 cE4, UISceneRootRender iI) {
        return new HUDSceneLayoutManager(pe, 0L, cE4, iI);
    }

     
    public <M> HUDGroupContainerNode<M> K(gM model, Class<M> type, jR renderer) {
        HUDGroupContainerNode<M> group = new HUDGroupContainerNode<M>(this, model, null, 0L, renderer);
        this.V.add(group);
        return group;
    }

     
    public void M(sl sl2, double d, double d2, double d3) {
        for (HUDGroupContainerNode<?> group : this.V) {
            group.P();
        }
    }

     
    public void K(float f) {
        for (HUDGroupContainerNode<?> group : this.V) {
            group.o();
        }
    }

     
    public void a() {
    }

     
    public void s() {
        this.o = true;
    }

     
    public boolean L() {
        return this.o;
    }

     
    public int q() {
        return this.V.size();
    }

    private void L(Object[] objectArray) {
    }

    private void o(Object[] local1_1) {
    }

    public static void l(String[] stringArray) {
    }

    public static String[] J() {
        return null;
    }
}

 




