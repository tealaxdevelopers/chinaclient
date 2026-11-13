 















package a;

import java.util.function.Function;

public record yg<M>(gF EU, Pe sL, IF kP, M ae, O VX) {

     
    public static <M> yg<M> y(gF host, Fv context, String title, Function<Pe, M> modelFactory) {
        Pe draw = host.h().e(ka.k);

        IF titleNode = new IF();
        titleNode.V(i2.U("w-grow h-grow"));

        M model = modelFactory.apply(draw);
        return new yg<M>(host, draw, titleNode, model, context.t(draw, title, titleNode, model));
    }

     
    public cJ v() {
        return new cJ(this.kP);
    }
}

 




