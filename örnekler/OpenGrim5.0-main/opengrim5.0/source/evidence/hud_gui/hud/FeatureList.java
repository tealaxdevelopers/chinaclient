 




















package grim.hud;

import grim.gui.AnimationClock;
import grim.gui.FeatureListModel;
import grim.gui.FeatureRow;
import grim.gui.HUDWidgetBase;
import grim.gui.HudHitTest;
import grim.gui.ModuleRowRenderer;
import grim.gui.PlayerSnapshot;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.ModeSetting;
import grim.settings.SliderSetting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public final class FeatureList
extends HUDWidgetBase<FeatureListModel> {

     
    private static final float BASE_ROW_HEIGHT = 14.0f;

     
    private static final Comparator<FeatureRow> WIDEST_FIRST =
            Comparator.comparingDouble(FeatureList::rowWidth);

     
    private final ModeSetting style;

     
    private final ModeSetting font;

     
    private final BoolSetting showKeybind;

     
    private final BoolSetting hideIcons;

     
    private final ColorSetting accentColor;

     
    private final SliderSetting gradientSpeed;

     
    private final AnimationClock animation;

     
    private final CEA gradientRenderer;

     
    private final Map<pV, FeatureRow> rowCache;

     
    private final List<FeatureRow> sortedRows;

     
    private final List<ModuleRowRenderer> renderRows;

     
    private int nextRowId;

     
    private @Nullable wi fontMetrics;

     
    private @Nullable CJl gradient;

     
    private @Nullable CJl secondaryGradient;

     
    private @Nullable pD cachedAccent;

     
    private long cachedFrame;

     
    private @Nullable oN layout;

    public FeatureList() {
        super(1017, "FeatureList", "Arraylist", false, FeatureListModel::new);

        this.style = new ModeSetting("Style", "Modern", "Modern", "Classic");
        this.font = new ModeSetting("Font", "Regular", "Regular", "Medium", "Bold");

        this.showKeybind = new BoolSetting("Show Keybind", false);
        this.hideIcons = new BoolSetting("Hide Icons", true);
        this.accentColor = new ColorSetting("Color", _P.y().e().z());

        this.gradientSpeed = new SliderSetting("Gradient Speed", 0.4, 0.01, 5.0, 3.0);

        registerSettings(this.style, this.font, this.showKeybind, this.hideIcons,
                this.accentColor, this.gradientSpeed);

        this.animation = new AnimationClock();
        this.gradientRenderer = new CEA(this.animation);

        this.rowCache = new IdentityHashMap<pV, FeatureRow>();
        this.sortedRows = new ArrayList<FeatureRow>();
        this.renderRows = new ArrayList<ModuleRowRenderer>();

        
        this.font.onChange(this::requestRefresh);
        this.showKeybind.onChange(this::requestRefresh);
        this.hideIcons.onChange(this::requestRefresh);
        this.gradientSpeed.onChange(this::requestRefresh);
    }

    @Override
    protected void onLayout(HudLayoutNode node) {
        this.layout = node;
    }

    @Override
    protected void update(FeatureListModel model, @Nullable PlayerSnapshot player, boolean closing) {
        if (this.layout == null || !this.isEnabled()) {
            return;
        }
        renderRows(model, _P.w().L().values(), this.layout.J(), closing);
    }

     






    public void renderRows(FeatureListModel model, Collection<? extends pV> modules,
                           boolean closing, boolean animateOut) {
        pD accent = this.accentColor.getColor();

        model.S.y(this.gradientRenderer);

        if (this.style.is("Classic")) {
            
            this.gradientRenderer.p(modules, Gp.m.M(18.0f));
            this.gradientRenderer.o(accent, this.gradientSpeed.get(), closing);
            model.l.B(true);
            model.setVisible(anySuffix(modules) || this.gradientRenderer.U() || animateOut);
            return;
        }

        if (model.l.H()) {
            
            model.l.B(false);
            model.setVisible(anySuffix(modules) || animateOut);
            return;
        }

        model.N.B(closing);
        model.V.B(!this.hideIcons.get());
        model.X.r(this.font.selectedIndex());
        model.K.rows(buildRows(modules, accent), ModuleRowRenderer::key);
        model.setVisible(!this.renderRows.isEmpty() || animateOut);
    }

     


    private List<ModuleRowRenderer> buildRows(Collection<? extends pV> modules, pD accent) {
        wi metrics = fontMetrics();
        boolean showKeys = this.showKeybind.get();
        float rowHeight = this.hideIcons.get() ? 14.0f : 36.0f;

        this.sortedRows.clear();

        for (pV module : modules) {
            if (!module.L() || !module.r()) {
                continue;   
            }

            FeatureRow row = this.rowCache.get(module);
            if (row == null) {
                row = new FeatureRow(++this.nextRowId);
                this.rowCache.put(module, row);
            }

            String keybind = showKeys && module.w() != null
                    ? module.w().G().Y()
                    : "";
            row.p = keybind;

            row.O = module.U() != null && module.U().E() == vL.n;

            if (!Arrays.equals(row.T, module.U())) {
                row.T = module.U();
                row.Z = N9.N(row.T);
            }

            float suffixWidth = row.p.isEmpty()
                    ? 0.0f
                    : 14.0f + metrics.G(row.p);

            row.P = rowHeight + suffixWidth + metrics.G(row.p);
            this.sortedRows.add(row);
        }

        this.sortedRows.sort(WIDEST_FIRST);

        
        
        double speed = this.gradientSpeed.get();
        long frame = Vc.T(speed);

        if (this.gradient == null || this.cachedAccent != accent || this.cachedFrame != frame) {
            At gradient = new At(accent, frame);
            this.gradient = new CJl(gradient);
            this.secondaryGradient = new CJl(gradient.R());
            this.cachedAccent = accent;
            this.cachedFrame = frame;
        }

        this.renderRows.clear();

        for (FeatureRow row : this.sortedRows) {
            ModuleRowRenderer render = row.z;

            if (render == null
                    || !render.Ai().equals(row.Z)
                    || !render.Pm().equals(row.p)
                    || render.Bq() != row.O
                    || render.C3() != this.gradient) {
                render = new ModuleRowRenderer(row.g, row.Z, row.p, row.O,
                        this.gradient, this.secondaryGradient);
            }

            row.z = render;
            this.renderRows.add(render);
        }

        return this.renderRows;
    }

     



    private wi fontMetrics() {
        if (this.fontMetrics == null) {
            this.fontMetrics = Gp.m.M(14.0f);
        }
        return this.fontMetrics;
    }

     



    public boolean hitTest(HudHitTest hitTest) {
        for (int i = 0; i < hitTest.j(); ++i) {
            if (hitTest.g(i) == this.id() && hitTest.k(i) > 0.5f) {
                return true;
            }
        }
        return false;
    }

     
    private static boolean anySuffix(Collection<? extends pV> modules) {
        for (pV module : modules) {
            if (module.L() && !module.r() && module.U() != null) {
                return true;
            }
        }
        return false;
    }

     
    private void requestRefresh() {
        this.renderRows.clear();
    }

    private static double rowWidth(FeatureRow row) {
        return -row.P;
    }
}
