 














package grim.gui;
import org.jspecify.annotations.Nullable;

public class AutoMarketModuleScreen
extends InternalClientGUIScreen {

     
    public static String Z;

     
    private static ScreenOpenCloseHolder<AutoMarketModuleScreen> T;

     
    private final PA N;

    public AutoMarketModuleScreen(ScreenConstructionContextRecord<PA> yg2) {
        super(yg2.EU(), yg2.sL(), yg2.v(), 1132.0f, 542.0f);

        this.N = (PA)yg2.ae();
        this.N.bindScreen(this);
    }

     
    public static native void O();

     
    public static native void O(@Nullable CF0 var0);

     
    public native void T();

    @Override
    public void k(_F _F2) {
        this.N.refresh();
        super.k(_F2);
    }

    @Override
    public void U() {
        super.U();
    }

    public native void Q();

     
    public static native AutoMarketModuleScreen H(GUIHostRenderContext host, Fv context);

    private static native   PA lambda$made$0(long var0, GUIDrawRenderEvent var2);

    private static native   AutoMarketModuleScreen lambda$static$0(long var0);
}

 




