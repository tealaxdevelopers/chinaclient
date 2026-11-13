 














package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.PlayerSnapshot;
import grim.settings.ModeSetting;
import org.jspecify.annotations.Nullable;

public final class MusicPlayer
extends HUDWidgetBase<MusicPlayerModel> {

     
    private final ModeSetting barsColorMode;

    public MusicPlayer() {
        super(1010, "MusicPlayer", "Music", false,
                (factory, widgetId) -> new MusicPlayerModel(factory, widgetId, _P.K()));

        this.barsColorMode = new ModeSetting(
                this, "Bars Color Mode", "Static", "Synced", "Static");

        registerSettings(this.barsColorMode);
    }

    @Override
    protected void update(MusicPlayerModel model, @Nullable PlayerSnapshot player, boolean closing) {
        Kb kb = model.V.V();

        
        model.a.B(this.barsColorMode.is("Synced"));
        model.c.B(kb.B() != null);

        
        model.W.B(kb.h());
        model.X.r(kb.C());

        
        
        model.setVisible(kb.c() || closing);
    }
}
