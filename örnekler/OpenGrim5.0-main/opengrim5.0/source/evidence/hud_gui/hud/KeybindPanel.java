 
















package grim.hud;

import grim.gui.HUDWidgetBase;
import grim.gui.KeybindModel;
import grim.gui.KeybindRow;
import grim.gui.ModelRefresher;
import grim.gui.PlayerSnapshot;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public final class KeybindPanel
extends HUDWidgetBase<KeybindModel> {

     
    private final ModelRefresher refresher;

     
    private final BoolSetting onlyActive;

     
    private final BoolSetting dynamicColor;

     
    private final BoolSetting hideModeIcon;

     
    private final ColorSetting enabledColor;

     
    private final ColorSetting disabledColor;

     
    private final Kv enabledPalette;

     
    private final Kv disabledPalette;

     
    private final List<KeybindRow> rows;

     
    private final Map<v4, ft> animations;

     
    private List<nH> binds;

     
    private long lastPlayerHash;

     
    private static final long NO_PLAYER = -1L;

    public KeybindPanel() {
        super(1013, "KeybindPanel", "Keybinds", false, KeybindModel::new);

        this.refresher = new ModelRefresher(this, false);

        this.onlyActive = new BoolSetting("Only Active", true);
        this.dynamicColor = new BoolSetting("Dynamic Color", true);
        this.hideModeIcon = new BoolSetting("Hide Mode Icon", false);

        this.enabledColor = new ColorSetting("Enabled Color", Kf.I);
        this.disabledColor = new ColorSetting("Disabled Color", Kf.G);

        registerSettings(this.onlyActive, this.dynamicColor, this.hideModeIcon,
                this.enabledColor, this.disabledColor);

        this.enabledPalette = new Kv();
        this.disabledPalette = new Kv();

        this.rows = new ArrayList<KeybindRow>();
        this.animations = new IdentityHashMap<v4, ft>();

        this.binds = List.of();
        this.lastPlayerHash = NO_PLAYER;

        
        
        this.dynamicColor.visibleWhen(() -> !this.onlyActive.get());
        this.enabledColor.visibleWhen(() -> !(this.dynamicColor.get() && this.onlyActive.get()));
        this.disabledColor.visibleWhen(() -> !(this.dynamicColor.get() && this.onlyActive.get()));
    }

    @Override
    protected void update(KeybindModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.refresher.refresh(model);

        model.M.B(this.hideModeIcon.get());

        rebuild();   

        boolean onlyActive = this.onlyActive.get();
        boolean dynamic = this.dynamicColor.get();

        this.rows.clear();

        for (nH bind : this.binds) {
            boolean visible = bind.U(onlyActive) || onlyActive;
            if (!visible) {
                continue;
            }

            Kv palette = bind.z() ? this.enabledPalette : this.disabledPalette;
            ft animation = this.animations.computeIfAbsent(bind.uk(), key -> new ft());

            this.rows.add(animation.I(
                    bind.uk(),
                    bind.BA(),
                    palette.C().k,
                    palette.C().O));
        }

        model.f.rows(this.rows, KeybindRow::key);
        model.setVisible(!this.rows.isEmpty(), closing);
    }

     





    private void rebuild() {
        long hash = v4.w();
        if (this.lastPlayerHash == hash) {
            return;
        }

        wi font = Gp.A.M(14.0f);

        this.binds = nH.P(_P.w().L().values())
                .stream()
                .sorted(Comparator.comparingDouble(bind ->
                        font.G(bind.uk().G().Y()) + font.w(bind.BA()) + 62.0f))
                .toList();

        this.animations.clear();
        this.lastPlayerHash = hash;
    }

    private static ft newAnimation(v4 key) {
        return new ft();
    }
}
