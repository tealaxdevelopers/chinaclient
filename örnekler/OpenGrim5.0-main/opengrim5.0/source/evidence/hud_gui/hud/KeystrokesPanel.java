 















package grim.hud;

import grim.gui.FrameTimer;
import grim.gui.FlashTimer;
import grim.gui.HUDWidgetBase;
import grim.gui.KeystrokesModel;
import grim.gui.PlayerSnapshot;
import org.jspecify.annotations.Nullable;

public final class KeystrokesPanel
extends HUDWidgetBase<KeystrokesModel> {

     
    private final FlashTimer attackFlash;

     
    private final FlashTimer useFlash;

     
    private static KeyLabel[] keyLabels;

    public KeystrokesPanel() {
        super(1021, "KeystrokesPanel", "Keystrokes", false, KeystrokesModel::new);

        this.attackFlash = new FlashTimer();
        this.useFlash = new FlashTimer();

        QO.f(this);   
    }

     


    @EventHandler
    public void onKey(YL event) {
        if (event.s() != LD.z) {
            return;
        }
        if (event.n() == null || ia.N().g().P() != CT.W) {
            return;
        }

        int key = event.n().w();

        if (key == ei.v(CP.ATTACK).S()) {
            this.attackFlash.stamp(FrameTimer.now());
            return;
        }

        if (key == ei.v(CP.USE).S()) {
            this.useFlash.stamp(FrameTimer.now());
        }
    }

    @Override
    protected void update(KeystrokesModel model, @Nullable PlayerSnapshot player, boolean closing) {
        if (player == null) {
            model.setVisible(false);
            this.attackFlash.clear();
            this.useFlash.clear();
            return;
        }

        model.setVisible(true);

        
        model.C.M(ei.v(CP.FORWARD).Y());
        model.y.M(ei.v(CP.LEFT).Y());
        model.m.M(ei.v(CP.BACK).Y());
        model.q.M(ei.v(CP.RIGHT).Y());

        
        model.N.B(ei.C(CP.FORWARD));
        model.b.B(ei.C(CP.LEFT));
        model.G.B(ei.C(CP.BACK));
        model.v.B(ei.C(CP.RIGHT));
        model.D.B(ei.C(CP.ATTACK));
        model.E.B(ei.C(CP.USE));
        model.X.B(ei.C(CP.JUMP));

        
        long now = FrameTimer.now();
        model.z.r(this.attackFlash.remaining(now));
        model.U.r(this.useFlash.remaining(now));
    }

     
    public static void setKeyLabels(KeyLabel[] labels) {
        keyLabels = labels;
    }

     
    public static KeyLabel[] keyLabels() {
        return keyLabels;
    }
}
