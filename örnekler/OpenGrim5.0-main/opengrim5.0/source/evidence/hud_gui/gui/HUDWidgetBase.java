 















package grim.gui;

import grim.hud.HudWidget;
import grim.settings.SliderSetting;
import org.jspecify.annotations.Nullable;

public abstract class HUDWidgetBase<P extends HUDWidgetBase.Model>
extends HudWidget {

     
    public interface Model {
         
        void configure(boolean enabled, float scale);

         
        double openFactor();

         
        void openFactor(double value);
    }

     
    @FunctionalInterface
    public interface ModelFactory<P> {
        P create(GUIWidgetFactoryBuilder factory, int widgetId);
    }

     
    protected final SliderSetting size;

     
    private final int id;

     
    private int @Nullable [] layoutRectangle;

     
    private final ModelFactory<P> modelFactory;

     
    private boolean wasEnabled;

     
    private @Nullable P model;

    protected HUDWidgetBase(int id, String component, String label, boolean enabled,
                            ModelFactory<P> modelFactory) {
        super(component, label, enabled);

        this.size = new SliderSetting("Size", 100.0, 1.0, 200.0, 100.0);
        this.id = id;
        this.modelFactory = modelFactory;

        registerSettings(this.size);
    }

     
    public final int id() {
        return this.id;
    }

     
    public int[] layoutRectangle() {
        if (this.layoutRectangle == null) {
            this.layoutRectangle = mf.E(this.id);
        }
        return this.layoutRectangle;
    }

     
    public final boolean isEnabled() {
        return this.enabled;
    }

     
    public final void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

     
    public final float scale() {
        return (float)this.size.get() / 100.0f;
    }

     
    protected static boolean hudVisible() {
        return !ia.N().J().G();
    }

     
    protected final @Nullable P model() {
        return this.model;
    }

     
    public void onLoad() {
    }

     
    public P createModel(GUIWidgetFactoryBuilder factory) {
        return this.modelFactory.create(factory, this.id);
    }

     
    protected void onLayout(HudLayoutNode node) {
    }

     
    protected abstract void update(P model, @Nullable PlayerSnapshot player, boolean closing);

     
    protected boolean keepAlive() {
        return false;
    }

     
    final void sceneCreate(Object[] args) {
        HudLayoutNode node = (HudLayoutNode)args[0];
        P model = this.createModel(node.q().e().M());

        _P.U().t(node.q(), this.label, node.id(), model);
        this.model = model;

        this.onLayout(node);
    }

     
    final void sceneRender(Object @Nullable [] args) {
        P model = this.model;
        if (model == null) {
            return;
        }

        model.configure(this.enabled, this.scale());

        if (!this.enabled && !this.wasEnabled && !this.keepAlive()) {
            return;
        }

        this.update(model, (PlayerSnapshot)args[0], (Boolean)args[1]);
        this.wasEnabled = this.enabled;
    }
}
