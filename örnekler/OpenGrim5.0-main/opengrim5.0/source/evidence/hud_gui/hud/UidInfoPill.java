 














package grim.hud;

import grim.gui.HUDInfoPillBase;
import grim.gui.HudInfoRow;
import grim.gui.HudLayoutNode;
import grim.gui.PlayerSnapshot;
import grim.settings.BoolSetting;

public final class UidInfoPill
extends HUDInfoPillBase {

     
    private static final float HEIGHT = 20.0f;

     
    private final BoolSetting protectName;

     
    private final HudInfoRow clientNameRow;

     
    private final HudInfoRow uidRow;

     
    private final HudInfoRow playerRow;

    public UidInfoPill() {
        super(1001, "InfoPill", "", true, true);

        this.protectName = new BoolSetting("Protect Name", true);

        this.clientNameRow = row("Client Name");
        this.uidRow = row("UID", "UID");
        this.playerRow = row("Player");

        registerSettings(this.protectName);

        this.uidRow.hideLabel();          
        this.clientNameRow.value("Grim Client");
        this.uidRow.value(String.valueOf(Bm.C().mW()));
    }

     
    @Override
    protected void onLayout(HudLayoutNode node) {
        node.J().Z(this.id(), HEIGHT, HEIGHT);
    }

    @Override
    protected void fill(PlayerSnapshot player) {
        xx protect = _P.w().m(xx.class);

        String name;
        if (this.protectName.get() && protect.L() && protect.Q().f() != null) {
            name = protect.Q().f();
        } else {
            name = player.K().u();
        }

        this.playerRow.value(name);
    }
}
