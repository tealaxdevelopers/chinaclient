 














package grim.hud;

import grim.gui.AnimationClock;
import grim.gui.AnimatedFloat;
import grim.gui.HUDInfoPillBase;
import grim.gui.HudInfoRow;
import grim.gui.PlayerSnapshot;

public final class PlayerInfoPill
extends HUDInfoPillBase {

     
    private final HudInfoRow fpsRow;

     
    private final HudInfoRow bpsRow;

     
    private final AnimationClock animation;

     
    private final AnimatedFloat fps;

     
    private final AnimatedFloat bps;

    public PlayerInfoPill() {
        
        super(1002, "InfoPill", "Player", false, false);

        this.fpsRow = row("FPS", "FPS");
        this.bpsRow = row("BPS", "BPS");
        this.animation = new AnimationClock();
        this.fps = this.animation.animate(0.0f);
        this.bps = this.animation.animate(0.0f);
    }

     






    @Override
    protected void fill(PlayerSnapshot player) {
        this.fps.set(an.L.R(), ANIMATION_STEP);
        this.bps.set(yt.R(), ANIMATION_STEP);

        this.fpsRow.value(String.valueOf((int)this.fps.value()));
        this.bpsRow.value(v_.c(this.bps.value()));
    }
}
