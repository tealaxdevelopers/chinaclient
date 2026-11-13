 















package grim.hud;

import grim.gui.FrameTimer;
import grim.gui.HUDWidgetBase;
import grim.gui.ModelRefresher;
import grim.gui.PlayerSnapshot;
import grim.gui.StaffModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public final class StaffPanel
extends HUDWidgetBase<StaffModel> {

     
    private static final Comparator<PlayerListEntry> BY_NAME =
            Comparator.comparing(PlayerListEntry::nS);

     
    private final ModelRefresher refresher;

     
    private final FrameTimer rescanTimer;

     
    private final List<PlayerListEntry> staff;

     
    private final Set<String> seenNames;

     
    private static final long RESCAN_INTERVAL_MS = 300L;

    public StaffPanel() {
        super(1015, "StaffPanel", "Staff List", false, StaffModel::new);

        this.refresher = new ModelRefresher(this, true);
        this.rescanTimer = FrameTimer.create();
        this.staff = new ArrayList<PlayerListEntry>();
        this.seenNames = new HashSet<String>();
    }

    @Override
    protected void update(StaffModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.refresher.refresh(model);

        if (this.rescanTimer.elapsed(RESCAN_INTERVAL_MS)) {
            List<PlayerListEntry> players = player == null
                    ? List.of()
                    : nD.O(player);

            rebuild(model, players);
            this.rescanTimer.reset();
        }

        model.setVisible(!this.staff.isEmpty(), closing);
    }

     






    void rebuild(StaffModel model, List<PlayerListEntry> players) {
        this.staff.clear();
        this.seenNames.clear();

        for (PlayerListEntry player : players) {
            if (this.seenNames.add(player.nS())) {
                this.staff.add(player);
            }
        }

        this.staff.sort(BY_NAME);
        model.R.rows(this.staff, PlayerListEntry::nS);
    }
}
