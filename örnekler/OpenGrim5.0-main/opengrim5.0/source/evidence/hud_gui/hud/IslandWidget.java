 

















package grim.hud;

import grim.gui.FrameTimer;
import grim.gui.HUDWidgetBase;
import grim.gui.HudHitTest;
import grim.gui.IslandModel;
import grim.gui.PlayerSnapshot;
import grim.gui.Text;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class IslandWidget
extends HUDWidgetBase<IslandModel> {

     
    public static final int ELEMENT_COUNT = 12;

     
    private static final long SAMPLE_INTERVAL_MS = 500L;

     
    private final OptionGroup actives;

     
    private final List<IslandElement> elements;

     
    private final FrameTimer colorTimer;

     
    private volatile boolean lightBackground;

     
    private @Nullable HudHitTest layout;

     
    private @Nullable IslandElement selected;

     
    private static String staticText;

    public IslandWidget() {
        super(1004, "Island", "Island", false,
                (factory, widgetId) -> new IslandModel(factory, widgetId, _P.K()));

        this.actives = new OptionGroup(this, "Actives").keepOpen(true);

        IslandElement[] elements = new IslandElement[] {
                new rT(this.actives),
                new rb(this.actives),
                new rh(this.actives),
                new rS(this.actives),
                new rx(this.actives),
                new rB(this.actives),
                new r4(this.actives),
                new rV(this.actives),
                new rC(this.actives),
                new rz(this.actives),
                new rL(this.actives),
                new ra(this.actives)
        };

        this.elements = List.of(elements);
        this.colorTimer = FrameTimer.create();

        QO.f(this);
    }

     
    @Override
    protected void onLayout(HudLayoutNode node) {
        this.layout = node.J();
        _P.M().Z(this::refresh);
    }

     
    public boolean visible() {
        return this.isEnabled() && this.model() != null
                && this.selected instanceof rB && hudVisible();
    }

     
    public float height() {
        IslandModel model = this.model();
        if (!this.isEnabled() || model == null || !hudVisible()) {
            return 0.0f;
        }
        return 14.0f + model.F.V().m() * this.scale();
    }

     
    public void updateMemberStatus(String value, boolean flag) {
        for (IslandElement element : this.elements) {
            if (element instanceof rb row) {
                row.V(value, flag);
            }
        }
    }

    @Override
    protected void update(IslandModel model, @Nullable PlayerSnapshot player, boolean closing) {
        model.setVisible(true);
    }

     





    private void refresh() {
        IslandModel model = this.model();
        if (model == null) {
            return;
        }

        
        sampleBackground();
        model.o.y(this.lightBackground ? od.Y : od.T);

        for (IslandElement element : this.elements) {
            element.F(model);
        }

        
        
        
        
        
        IslandElement selected = null;
        IslandElement secondary = null;

        for (OptionRow option : this.actives.rows()) {
            if (!(option instanceof IslandElement)) {
                continue;
            }
            IslandElement element = (IslandElement)option;
            if (!element.P()) {
                continue;
            }
            if (element.z()) {
                selected = element;
            } else if (element.A()) {
                secondary = element;
            }
        }

        this.selected = selected;

        for (IslandElement element : this.elements) {
            if (selected != null) {
                element.n(model).L.B(element == selected);
            }
            if (secondary != null) {
                element.n(model).G.B(element == secondary);
            }
        }

        model.L.B(this.selected != null && this.selected.e() != 0);
        

        model.t.B(false);

        
        if (an.L.B() != null) {
            model.A.M(v_.s());
            model.D.B(ia.N().q().w(an.L.B().i()) == null);
        }

        if (an.L.B() != null) {
            model.f.r(E.p(an.L.B()));
        }
    }

     



    @EventHandler(priority = Priority.NORMAL)
    public void onKey(JR event) {
        IslandModel model = this.model();

        if (event.w() || model == null) {
            return;
        }
        if (!model.t.H()) {
            return;
        }
        if (event.H() != aW.k) {
            return;
        }

        model.t.B(false);
        event.e(true);
    }

     
    private static boolean serverAllowsWidget() {
        eq connection = ia.N().g();

        if (connection.P() == CT.n) {
            return true;
        }
        if (connection.V() instanceof lK) {
            return true;
        }
        return an.L.B() == null;
    }

     






    private void sampleBackground() {
        if (!this.colorTimer.elapsed(SAMPLE_INTERVAL_MS)) {
            return;
        }

        nQ hud = ia.N().J();
        hud.Y(hud.s() / 2, hud.T() - 30, color -> {
            float brightness = (color.W() + color.Z() + color.e()) / 3.0f - 70.0f;
            this.lightBackground = brightness > 0.0f;
        });

        this.colorTimer.reset();
    }

    public static void staticText(String value) {
        staticText = value;
    }

    public static String staticText() {
        return staticText;
    }
}
