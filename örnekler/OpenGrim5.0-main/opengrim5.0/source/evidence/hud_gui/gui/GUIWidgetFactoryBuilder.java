 














package grim.gui;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class GUIWidgetFactoryBuilder {

     
    private final GUIWidgetTreeRoot J;

     
    private final @Nullable GUIWidgetFactoryBuilder t;

     
    private final List<BaseGUILayoutWidget> widgets = new ArrayList<BaseGUILayoutWidget>();

     
    private final List<VR> buttons = new ArrayList<VR>();

     
    private final List<GUIWidgetFactoryBuilder> s = new ArrayList<GUIWidgetFactoryBuilder>(0);

     
    private final List<Runnable> e = new ArrayList<Runnable>(0);

     
    private boolean o;

    private static boolean n;

    public GUIWidgetFactoryBuilder(GUIWidgetTreeRoot scene, @Nullable GUIWidgetFactoryBuilder parent) {
        this.J = scene;
        this.t = parent;
    }

    public GUIWindowLayerContainer u(boolean bl) {
        GUIWindowLayerContainer window = new GUIWindowLayerContainer(this.J, bl);
        this.widgets.add(window);
        return window;
    }

    public IconWidget d(int n) {
        IconWidget icon = new IconWidget(this.J, n);
        this.widgets.add(icon);
        return icon;
    }

    public FloatSliderWidget Y(float f) {
        FloatSliderWidget slider = new FloatSliderWidget(this.J, f);
        this.widgets.add(slider);
        return slider;
    }

    public TextLabelWidget O(int n) {
        TextLabelWidget label = new TextLabelWidget(this.J, "", n);
        this.widgets.add(label);
        return label;
    }

    public <T> GenericValueButtonCycle<T> w(T t) {
        GenericValueButtonCycle<T> button = new GenericValueButtonCycle<T>(this.J, t);
        this.buttons.add(button);
        return button;
    }

    public <T> ListWidget<T> c(int n) {
        ListWidget<T> list = new ListWidget<T>(this.J, n);
        this.widgets.add(list);
        return list;
    }

    public <T> DropdownWidget<T> f(ButtonWidget vR, T t) {
        DropdownWidget<T> dropdown = new DropdownWidget<T>(this.J, vR, t);
        this.widgets.add(dropdown);
        return dropdown;
    }

    public ToggleCheckboxWidget i(BooleanSupplier booleanSupplier, BaseGUILayoutWidget... hQArray) {
        ToggleCheckboxWidget toggle = new ToggleCheckboxWidget(this.J, booleanSupplier, hQArray);
        this.widgets.add(toggle);
        return toggle;
    }

    public IntegerSliderWidget i(IntSupplier intSupplier, BaseGUILayoutWidget... hQArray) {
        IntegerSliderWidget slider = new IntegerSliderWidget(this.J, intSupplier, hQArray);
        this.widgets.add(slider);
        return slider;
    }

    public TextInputFieldWidget s(EQ eQ, BaseGUILayoutWidget... hQArray) {
        TextInputFieldWidget field = new TextInputFieldWidget(this.J, eQ, hQArray);
        this.widgets.add(field);
        return field;
    }

    public <T> SupplierDrivenLabelWidget<T> K(Supplier<T> supplier, BaseGUILayoutWidget... hQArray) {
        SupplierDrivenLabelWidget<T> label = new SupplierDrivenLabelWidget<T>(this.J, supplier, hQArray);
        this.widgets.add(label);
        return label;
    }

    public ButtonWidget a(Runnable runnable, BaseGUILayoutWidget... hQArray) {
        ButtonWidget button = new ButtonWidget(this.J, this, runnable, hQArray, 0L);
        this.buttons.add(button);
        return button;
    }

    public ButtonWidget g(ButtonWidget vR, Runnable runnable, BaseGUILayoutWidget... hQArray) {
        return vR;
    }

     
    public GUIWidgetFactoryBuilder M() {
        GUIWidgetFactoryBuilder child = new GUIWidgetFactoryBuilder(this.J, this);
        this.s.add(child);
        return child;
    }

    public void U(Runnable runnable) {
        this.e.add(runnable);
    }

    public void B(Runnable runnable) {
        this.e.add(runnable);
    }

     
    public void y() {
        for (Runnable runnable : this.e) {
            runnable.run();
        }
        for (GUIWidgetFactoryBuilder child : this.s) {
            child.y();
        }
    }

    public boolean z() {
        return this.o;
    }

    public static void x(boolean bl) {
        n = bl;
    }

    public static boolean e() {
        return n;
    }

    public static boolean n() {
        return !n;
    }
}

 




