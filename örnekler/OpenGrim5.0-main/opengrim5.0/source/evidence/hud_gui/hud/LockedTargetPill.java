 














package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.PlayerEntity;
import grim.gui.PlayerSnapshot;
import grim.gui.TargetPillModel;
import org.jspecify.annotations.Nullable;

public final class LockedTargetPill
extends HUDWidgetBase<TargetPillModel> {

    public LockedTargetPill() {
        super(1018, "TargetPill", "Locked Target", false, TargetPillModel::new);
    }

     





    @Override
    public void onLoad() {
        
    }

    @Override
    protected void update(TargetPillModel model, @Nullable PlayerSnapshot player, boolean closing) {
        hD combat = _P.w().m(hD.class);

        PlayerEntity target = combat.L() ? combat.z() : null;
        if (target == null && closing) {
            target = player;
        }

        if (target == null) {
            model.setVisible(false);
            return;
        }

        String name = target.K().u();

        
        
        model.V.M(name);
        model.z.M(target == player ? _P.w().m(xx.class).o(name) : name);

        model.setVisible(true);
    }
}
