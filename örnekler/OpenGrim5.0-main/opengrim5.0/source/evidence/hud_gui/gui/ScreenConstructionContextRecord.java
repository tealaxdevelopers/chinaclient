 














package grim.gui;
import java.util.function.Function;

public record ScreenConstructionContextRecord<M>(GUIHostRenderContext EU, GUIDrawRenderEvent sL, IF kP, M ae, O VX) {

     
    public static <M> ScreenConstructionContextRecord<M> y(GUIHostRenderContext host, Fv context, String title, Function<GUIDrawRenderEvent, M> modelFactory) {
        GUIDrawRenderEvent draw = host.h().e(ka.k);

        IF titleNode = new IF();
        titleNode.V(i2.U("w-grow h-grow"));

        M model = modelFactory.apply(draw);
        return new ScreenConstructionContextRecord<M>(host, draw, titleNode, model, context.t(draw, title, titleNode, model));
    }

     
    public UISceneWrapperAround v() {
        return new UISceneWrapperAround(this.kP);
    }
}

 




