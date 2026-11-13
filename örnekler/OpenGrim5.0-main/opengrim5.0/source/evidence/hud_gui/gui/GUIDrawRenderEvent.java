 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class GUIDrawRenderEvent {

     
    private final U_ i;

     
    private final GUIWidgetFactoryBuilder P;

     
    private final vZ w;

     
    private boolean Q;

    GUIDrawRenderEvent(U_ u_, GUIWidgetFactoryBuilder uj, vZ vZ2) {
        this.i = u_;
        this.P = uj;
        this.w = vZ2;
    }

     
    public GUIWidgetFactoryBuilder e() {
        return this.P;
    }

     
    public vZ E() {
        return this.w;
    }

     
    public void v() {
        if (!this.Q) {
            this.Q = true;
            this.w.k();
        }
    }

     
    public A1 e2() {
        return this.i.k();
    }

     
    public void G() {
        if (this.Q) {
            this.Q = false;
            this.w.r();
        }
    }

     
    public boolean r() {
        return this.Q;
    }

    public static void f(AY[] aYArray) {
        
    }

    public static AY[] d() {
        return null;
    }
}

 




