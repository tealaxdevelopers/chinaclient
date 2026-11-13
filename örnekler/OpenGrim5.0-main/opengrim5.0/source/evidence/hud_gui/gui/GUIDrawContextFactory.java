 














package grim.gui;
import com.mojang.math.MatrixUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class GUIDrawContextFactory
implements lf {

     
    private final GuiGraphicsExtractor F;

    private GUIDrawContextFactory(GuiGraphicsExtractor extractor) {
        this.F = extractor;
    }

     
    public static _F W(GuiGraphicsExtractor extractor, double x, double y, float scale) {
        return _F.f(new GUIDrawContextFactory(extractor), (v2)z3.N, x, y, scale);
    }

     
    public static GuiGraphicsExtractor o(_F context) {
        return ((GUIDrawContextFactory)context.S()).F;
    }

     
    public static Matrix3x2fStack p(_F context) {
        return o(context).pose();
    }

     
    public static Matrix4f o4(_F context) {
        return new Matrix4f(o(context).pose().last().pose());
    }

    @Override
    public void T() {
        this.F.nextStratum();
    }

    @Override
    public void e() {
        this.F.flush();
    }

    @Override
    public void O(float f, float f2) {
        this.F.pose().pushMatrix();
        this.F.pose().translate(f, f2);
    }

    @Override
    public void p(float f, float f2) {
        this.F.pose().scale(f, f2);
    }

    @Override
    public void l(float f) {
        this.F.pose().rotate(f);
    }

    @Override
    public void e(float f, float f2, float f3) {
        this.F.pose().translate(f, f2);
        this.F.pose().rotate(f3);
    }

    public Gz k() {
        return this.F;
    }

    public void z(Gz gz) {
        
    }

    public Ra R(float f, float f2, float f3, float f4) {
        return new Ra(this.F, f, f2, f3, f4);
    }

    public static void L(String[] stringArray) {
        
    }

    public static String[] H() {
        return null;
    }
}

 




