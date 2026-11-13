 






















package grim.hud;

import grim.gui.FrameTimer;
import grim.gui.HUDWidgetBase;
import grim.gui.MarkerCache;
import grim.gui.PlayerEntity;
import grim.gui.PlayerSnapshot;
import grim.gui.RadarModel;
import grim.gui.ZoomAnimation;
import grim.settings.BoolSetting;
import grim.settings.GroupSetting;
import grim.settings.SliderSetting;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class RadarPanel
extends HUDWidgetBase<RadarModel> {

     
    private static final int LAYER_COUNT = 3;

     
    private final SliderSetting range;

     
    private final GroupSetting show;

     
    private final BoolSetting baseFinder;

     
    private final BoolSetting waypoints;

     
    private final BoolSetting players;

     
    private final FrameTimer updateTimer;

     
    private final MarkerCache markers;

     
    private final ZoomAnimation zoomAnimation;

     
    private static final long UPDATE_INTERVAL_MS = 50L;

    public RadarPanel() {
        super(1020, "RadarPanel", "Radar", false, RadarModel::new);

        this.range = new SliderSetting("Range", 16.0, 1.0, 256.0, 64.0)
                .suffix(" blocks");
        this.show = new GroupSetting("Show");
        this.baseFinder = new BoolSetting(this.show, "Base Finder", false);
        this.waypoints = new BoolSetting(this.show, "Waypoints", false);
        this.players = new BoolSetting(this.show, "Players", false);

        registerSettings(this.range, this.show, this.baseFinder, this.waypoints, this.players);

        this.updateTimer = FrameTimer.create();
        this.markers = new MarkerCache();
        this.zoomAnimation = new ZoomAnimation();
    }

    @Override
    protected void update(RadarModel model, @Nullable PlayerSnapshot player, boolean closing) {
        PlayerEntity local = an.L.j();

        if (player == null || local == null) {
            model.setVisible(false);
            this.markers.clear();
            model.markers(List.of());
            return;
        }

        model.setVisible(true);

        int range = model.x();
        if (range != 0) {
            this.range.set(ZoomAnimation.clamp(this.range.get(), range));
        }

        double zoom = this.zoomAnimation.value(this.range.get(), FrameTimer.now());

        
        model.X.T(normalizeYaw(player.a()));

        
        
        if (!this.updateTimer.elapsed(UPDATE_INTERVAL_MS) && !this.zoomAnimation.running()) {
            return;
        }

        double scale = 74.0 / zoom;

        if (this.baseFinder.get()) {
            baseFinderLayer(player, scale);
        }
        if (this.waypoints.get()) {
            waypointLayer(player, scale);
        }
        if (this.players.get()) {
            playerLayer(local, player, scale);
        }

        model.markers(this.markers.markers());
    }

     
    static float normalizeYaw(float yaw) {
        return wK.Y(yaw + 180.0f);
    }

     





    private void baseFinderLayer(PlayerSnapshot player, double scale) {
        
    }

     


    private void waypointLayer(PlayerSnapshot player, double scale) {
        RD waypoints = _P.M();
        if (waypoints == null) {
            return;
        }

        for (E0 waypoint : waypoints.u()) {
            mz position = waypoint.O();
            if (position == null) {
                continue;
            }
            if (!waypoint.H()) {
                continue;
            }
            if (!waypoint.W()) {
                continue;
            }

            this.markers.marker(waypoint)
                    .C(2, "Waypoint", waypoint.J(),
                            position.l - player.v(),
                            position.T - player.I(),
                            scale);
        }
    }

     


    private void playerLayer(CE2 world, PlayerSnapshot player, double scale) {
        for (PlayerEntity other : world.d()) {
            int state = other.P() == player.P() || _P.l().V(other) ? 1 : 0;

            im marker = this.markers.player(other.P());
            marker.G(other.K().u());
            marker.C(state, "Player", other.H(),
                    other.v() - player.v(),
                    other.I() - player.I(),
                    scale);
        }
    }
}
