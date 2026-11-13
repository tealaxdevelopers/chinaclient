 













package grim.hud;

import grim.gui.HUDInfoPillBase;
import grim.gui.HudInfoRow;
import grim.gui.PlayerSnapshot;

public final class ServerInfoPill
extends HUDInfoPillBase {

     
    private final HudInfoRow addressRow;

     
    private final HudInfoRow tpsRow;

    public ServerInfoPill() {
        super(1007, "InfoPill", "Server", false, false);

        this.addressRow = row("Address");
        this.tpsRow = row("TPS", "TPS");
    }

    @Override
    protected void fill(PlayerSnapshot player) {
        this.addressRow.value(Qo.O());
        this.tpsRow.value(v_.c(_P.W().Z()));
    }
}
