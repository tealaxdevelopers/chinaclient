 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class ClientMenuMainScreenClickGUI
extends InternalClientGUIScreen {

     
    public static String e;

     
    private static ScreenOpenCloseHolder<ClientMenuMainScreenClickGUI> m;

     
    private static float n = 40.0f;

     
    private final ClientMenuBodyCategoryModule L;

     
    private final IF U;

     
    private boolean v;

    public ClientMenuMainScreenClickGUI(ScreenConstructionContextRecord<ClientMenuBodyCategoryModule> yg2) {
        super(yg2.EU(), yg2.sL(), yg2.v(), 978.0f, 708.0f);

        this.L = (ClientMenuBodyCategoryModule)yg2.ae();
        this.U = yg2.kP();

        
        this.L.f(() -> this.M(40L));
    }

     
    public static native boolean Y();

     
    public native ClientMenuBodyCategoryModule s();

     
    public native void T();

     
    public native void Q();

    @Override
    public void k(_F _F2) {
        this.L.P();
        super.k(_F2);
    }

    @Override
    public void U() {
        super.U();
    }

     
    public native boolean c(TT key);

     
    private native void M(long delay);

     
    private static native @Nullable Il u(Object[] args);

     
    public static native ClientMenuMainScreenClickGUI o(GUIHostRenderContext host, Fv context);

    private static native   ClientMenuBodyCategoryModule lambda$made$0(long delay, int width, GUIDrawRenderEvent context);

    private static native   void lambda$removed$0(long delay);

    private static native   ClientMenuMainScreenClickGUI lambda$static$0(long unused);
}

 




