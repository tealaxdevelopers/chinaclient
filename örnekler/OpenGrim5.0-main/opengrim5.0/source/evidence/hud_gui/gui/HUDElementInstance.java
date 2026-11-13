 














package grim.gui;
import java.util.Objects;

public class HUDElementInstance
extends lN {

     
    private final HUDGroupContainerNode<?> x;

     
    private final long G;

     
    private final WA W;

     
    private final Object r;

     
    private final I8 J;

     
    private long N;
    private double A;
    private double p;
    private double y;
    private boolean X;

     
    private LH h;

     
    private GUIWidgetFactoryBuilder j;

     
    private final HUDUIElementGroup c;

    HUDElementInstance(HUDSceneLayoutManager r5, HUDGroupContainerNode n3, long l, GUIWidgetFactoryBuilder uj, WA wA, WA wA2, long l2, Object object, I8 i8) {
        super(uj, wA2, null, n3.f2(), 1, null);
        this.X = true;
        this.c = new HUDUIElementGroup();
        this.x = n3;
        this.G = l;
        this.W = wA;
        this.r = object;
        this.J = i8;
        this.j = uj;
    }

     
    void attach() {
        if (!this.x.f()) {
            this.W.a(0);
        }
        this.X = true;
    }

     
    void O(Object[] objectArray) {
        gM model = (gM)objectArray[1];

        this.h = new LH(this.W, model, 0, this.J, this.j, 0, this.W, this.c, this.r);
    }

     
    void D(Object[] objectArray) {
        this.x.w(null);
    }
}

 




