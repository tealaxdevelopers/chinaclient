 
















package grim.hud;

import grim.gui.BaseFinderModel;
import grim.gui.BaseFinderRow;
import grim.gui.BaseLocation;
import grim.gui.FrameTimer;
import grim.gui.HUDWidgetBase;
import grim.gui.PlayerSnapshot;
import grim.gui.Waypoint;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class BaseFinderPanel
extends HUDWidgetBase<BaseFinderModel> {

     
    private static final int PAGE_SIZE = 8;

     
    private final FrameTimer refreshTimer;

     
    private final List<BaseFinderRow> rows;

     
    private boolean animating;

     
    private static boolean visible;

     
    private static final long REFRESH_INTERVAL_MS = 100L;

    public BaseFinderPanel() {
        super(1019, "BaseFinderPanel", "Base Finder", false,
                (factory, widgetId) -> new BaseFinderModel(factory, widgetId,
                        BaseFinderPanel::onRowClick));

        this.refreshTimer = FrameTimer.create();
        this.rows = new ArrayList<BaseFinderRow>();
    }

    @Override
    protected void update(BaseFinderModel model, @Nullable PlayerSnapshot player, boolean closing) {
        if (!this.refreshTimer.elapsed(REFRESH_INTERVAL_MS)) {
            return;
        }
        this.refreshTimer.reset();

        U2 finder = _P.w().m(U2.class);

        if (player == null || !finder.L()) {
            model.setRows(List.of(), 0);
            model.setVisible(false, closing);
            model.clear();
            this.animating = closing;
            return;
        }

        List<BaseLocation> bases = finder.p();
        BaseLocation nearest = finder.D();
        int dimension = _P.O().s();

        this.rows.clear();

        for (BaseLocation base : bases) {
            boolean isNearest = nearest != null && nearest.F() == base.F();
            boolean sameChunk = waypointPosition(base.F(), _P.O().s()) == null;

            this.rows.add(BaseFinderRow.create(base, player.f(), player.a(), isNearest, sameChunk));
        }

        model.setRows(this.rows, bases.size());
        model.setVisible(!this.rows.isEmpty(), closing);
        model.clear();

        this.animating = closing;
    }

     


    private static void onRowClick(BaseFinderRow row) {
        wF waypoints = _P.O();
        Waypoint target = waypointPosition(row.chunkSeed(), waypoints.s());

        if (target == null) {
            waypoints.K();
        } else {
            waypoints.p(target, t0.K().G());
        }

        announceWaypoint(target);
    }

     






    static @Nullable Waypoint waypointPosition(long chunkSeed, Waypoint current) {
        Waypoint position = new Waypoint(
                (M.n(chunkSeed) << 4) + 15,
                (M.m(chunkSeed) << 4) + 15);

        return position.equals(current) ? null : position;
    }

     






    private static void announceWaypoint(@Nullable Waypoint position) {
        
    }

    public static void setVisible(boolean value) {
        visible = value;
    }

    public static boolean visible() {
        return visible;
    }

    public static boolean hidden() {
        return !visible();
    }
}
