 














package grim.gui;
public class SwingAnimationsModuleScreen
extends InternalClientGUIScreen {

     
    public static String I;

     
    private static ScreenOpenCloseHolder<SwingAnimationsModuleScreen> y;

     
    private final C0a M;

    public SwingAnimationsModuleScreen(ScreenConstructionContextRecord<C0a> yg2) {
        super(yg2.EU(), yg2.sL(), yg2.v(), 1184.0f, 516.0f);

        this.M = (C0a)yg2.ae();
        this.M.bindScreen(this);
    }

     
    public static native void N();

    @Override
    public void k(_F _F2) {
        this.M.refresh();
        super.k(_F2);

        
        long frame = this.M.frame();
        int period = Math.max(1, Math.round(this.M.period()));
        if (frame % period == 0L) {
            this.M.tick();
        }
    }

    @Override
    public void U() {
        super.U();
    }

    public native void Q();

     
    public static native SwingAnimationsModuleScreen f(GUIHostRenderContext host, Fv context);

    private static native   C0a lambda$made$0(long var0, GUIDrawRenderEvent var2);

    private static native   SwingAnimationsModuleScreen lambda$static$0(int var0, int var1, short var2);
}

 




