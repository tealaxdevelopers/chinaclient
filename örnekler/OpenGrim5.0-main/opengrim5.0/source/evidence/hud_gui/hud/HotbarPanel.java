 



















package grim.hud;

import grim.gui.AnimatedFloat;
import grim.gui.AnimationClock;
import grim.gui.AnimationConfig;
import grim.gui.HUDPanelBase;
import grim.gui.HotbarModel;
import grim.gui.HotbarSlotRow;
import grim.gui.ItemStack;
import grim.gui.PlayerSnapshot;
import grim.settings.BoolSetting;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class HotbarPanel
extends HUDPanelBase<HotbarModel> {

     
    public static final int SLOT_COUNT = 9;

     
    private static final AnimationConfig HIGHLIGHT_ANIMATION = null;

     
    private final BoolSetting colors;

     
    private final BoolSetting showItem;

     
    private final List<HotbarSlotRow> hotbarRows;

     
    private final List<HotbarSlotRow> offhandRows;

     
    private final AnimationClock highlightAnimation;

     
    private final AnimatedFloat[] slotHighlights;

     
    private final C09[] rowBuilders;

     
    private boolean renderedLastFrame;

    public HotbarPanel() {
        super(1005, "HotbarPanel", "Hotbar", false, HotbarModel::new);

        this.colors = new BoolSetting("Colors", false);
        this.showItem = new BoolSetting("Show Item", false);

        registerSettings(this.colors, this.showItem);

        this.hotbarRows = new ArrayList<HotbarSlotRow>(SLOT_COUNT);
        this.offhandRows = new ArrayList<HotbarSlotRow>(1);

        this.highlightAnimation = new AnimationClock();
        this.slotHighlights = new AnimatedFloat[SLOT_COUNT];
        this.rowBuilders = new C09[SLOT_COUNT];

        for (int i = 0; i < SLOT_COUNT; ++i) {
            this.slotHighlights[i] = this.highlightAnimation.animate(0.0f);
            this.rowBuilders[i] = new C09(i);
        }
    }

    @Override
    protected void update(HotbarModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.tick();

        this.renderedLastFrame = this.panelVisible() && player != null && !ia.N().g().b();
        model.c(this.hasBorder() ? 0.5f : -1.0f, this.hasBorder() ? 1.0f : -1.0f);
        model.setVisible(this.renderedLastFrame);
        model.p.B(this.showItem.get());

        if (player == null) {
            return;
        }

        
        float guiScale = ia.N().M().x(false);
        float bob = 0.8f + 0.2f * (float)Math.sin(((float)player.I() + guiScale) * 0.3f);
        int selected = _P.P().d();

        boolean inWater = player.w() && player.Z() == M3.i;
        uB highlightModule = _P.w().m(uB.class);
        boolean highlightEnabled = highlightModule.L();

        this.hotbarRows.clear();

        for (int slot = 0; slot < SLOT_COUNT; ++slot) {
            boolean slotSelected = player.j().d() == slot;
            ItemStack stack = player.j().s(slot);
            boolean active = slot == selected;
            boolean highlighted = highlightEnabled && highlightModule.E(slot);

            float flash = this.slotFlash(slot, slotSelected, bob);
            this.hotbarRows.add(this.buildRow(slot, player, stack, active, highlighted, flash, guiScale));
        }

        
        boolean offhand = player.w() && player.Z() == M3.x;
        HotbarSlotRow offhandRow = this.buildRow(SLOT_COUNT, player, player.E(), false, false,
                this.slotFlash(SLOT_COUNT, offhand, bob), guiScale);

        this.offhandRows.clear();
        if (offhandRow.uy()) {
            this.offhandRows.add(offhandRow);
        }

        model.M.rows(this.hotbarRows, HotbarSlotRow::key);
        model.G.rows(this.offhandRows, HotbarSlotRow::key);
        model.D.B(player.U().d() == pl.R);
    }

     


    private HotbarSlotRow buildRow(int slot, PlayerSnapshot player, ItemStack stack,
                                   boolean selected, boolean highlighted,
                                   float flash, float guiScale) {
        float durability = stack.W() ? 0.0f : player.F().Z(stack, ia.N().M().x(true));

        return this.rowBuilders[slot].X(
                stack,
                durability,
                selected,
                highlighted,
                flash,
                Math.max(0.0f, (float)stack.A() - guiScale));
    }

     


    private float slotFlash(int slot, boolean selected, float bob) {
        AnimatedFloat animation = this.slotHighlights[slot];
        animation.set(selected ? 1.0f : 0.0f, HIGHLIGHT_ANIMATION);
        return 1.0f - (1.0f - bob) * Math.clamp(animation.value(), 0.0f, 1.0f);
    }

     
    public boolean wasRendered() {
        return this.renderedLastFrame;
    }
}
