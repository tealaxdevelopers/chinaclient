 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class ClientUIHUDRuntime {

     
    private final GUIHostRenderContext k;

     
    private final CE4 K;

     
    private final UISceneRootRender X;

     
    private final TK G;

     
    private final float[] i;

     
    private final double[] V;

     
    private final sl U;

     
    private @Nullable BV S;

     
    private @Nullable HUDSceneLayoutManager Y;

     
    private long W;
    private float r;
    private float J;
    private float q;

    public ClientUIHUDRuntime(GUIHostRenderContext gF2) {
        this.k = gF2;
        this.K = new CE4();
        this.X = new UISceneRootRender();
        this.G = new TK();
        this.i = new float[2];
        this.V = new double[4];
        this.U = new sl();
    }

     
    public @Nullable LowLevelUIRender c(float f, float f2) {
        return this.X.Q(f, f2);
    }

     
    public CE4 T() {
        return this.K;
    }

     
    public long u() {
        return this.W;
    }

     
    public HUDSceneLayoutManager o() {
        this.Y = HUDSceneLayoutManager.L(new GUIDrawRenderEvent(null, null, null), this.K, this.X);
        return this.Y;
    }

     
    public long Q() {
        return this.W;
    }

     
    public UISceneRootRender E() {
        return this.X;
    }

    public void e(Y5 y5) {
    }

    public void F(Yw yw) {
    }

    public void t(JR local1_1) {
    }

    public void n(Ja local1_1) {
    }

    public void I(J9 j9) {
    }

    public void d(Ya ya) {
    }

    public void l(Yr yr) {
    }

    public @Nullable oD f(cC cC2) {
        return null;
    }

    public void x(cC local1_1, J local2_2, Dw local3_3) {
    }

    private void i(Object[] objectArray) {
    }

    private static boolean S(int n, char c, short s, double d, double d2, double d3, double d4, double d5, double d6) {
        return false;
    }

    private void y(Object[] objectArray) {
    }

    private static float j(Object[] objectArray) {
        return 0.0f;
    }
}

 




