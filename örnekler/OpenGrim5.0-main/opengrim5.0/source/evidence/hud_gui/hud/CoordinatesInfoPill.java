 













package grim.hud;

import grim.gui.HUDInfoPillBase;
import grim.gui.HudInfoRow;
import grim.gui.PlayerSnapshot;

public final class CoordinatesInfoPill
extends HUDInfoPillBase {

     
    private final HudInfoRow xyzRow;

     
    private final HudInfoRow facingRow;

    public CoordinatesInfoPill() {
        super(1003, "InfoPill", "Coordinates", false, false);

        this.xyzRow = row("XYZ", "XYZ");
        this.facingRow = row("Facing", "Facing");
    }

    @Override
    protected void fill(PlayerSnapshot player) {
        this.xyzRow.value(
                Math.round(player.v()) + " " + Math.round(player.a()) + " " + Math.round(player.I()));
        this.facingRow.value(E.n(player.a()));
    }
}
