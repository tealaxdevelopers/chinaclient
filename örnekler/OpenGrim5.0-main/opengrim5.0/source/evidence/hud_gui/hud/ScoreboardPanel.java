 















package grim.hud;

import grim.gui.HUDPanelBase;
import grim.gui.HudLayoutNode;
import grim.gui.PlayerSnapshot;
import grim.gui.ScoreboardModel;
import grim.gui.SidebarLayout;
import grim.gui.SidebarLine;
import grim.gui.SidebarObjective;
import grim.gui.ScoreboardRow;
import java.util.ArrayList;
import org.jspecify.annotations.Nullable;

public final class ScoreboardPanel
extends HUDPanelBase<ScoreboardModel> {

     
    private static final int PADDING = 4;

     
    private static final float FIRST_ROW_OFFSET = 10.0f;

     
    private @Nullable HudLayoutNode layoutNode;

     
    private static int[] cachedLayout;

     
    private static final float TITLE_ROW_HEIGHT = 14.0f;

    public ScoreboardPanel() {
        super(1006, "SidebarPanel", "Scoreboard", false, ScoreboardModel::new);
    }

    @Override
    protected void onLayout(HudLayoutNode node) {
        this.layoutNode = node;
    }

    @Override
    protected void update(ScoreboardModel model, @Nullable PlayerSnapshot player, boolean closing) {
        this.tick();

        SidebarObjective sidebar = player == null ? null : ia.N().t().B();
        SidebarLayout layout = sidebar == null ? SidebarLayout.EMPTY : buildLayout(sidebar);

        float open = -1.0f;
        float progress = -1.0f;

        if (this.hasBorder() && sidebar != null && this.layoutNode != null) {
            open = 1.0f;
            progress = openProgress(this.layoutNode.J().s(), sidebar.FQ().size(),
                    layout.tC() * this.scale());
        }

        model.X.y(layout);
        model.c(open, progress);
        model.setVisible(this.isEnabled() && !layout.as().isEmpty());
    }

     
    public boolean visible() {
        return this.isEnabled() && this.model() != null;
    }

     





    private static SidebarLayout buildLayout(SidebarObjective sidebar) {
        Lb font = ia.N().K();
        Bd title = sidebar.bu();

        int titleWidth = font.E(title) * 2;
        int lineIndent = font.Z(" ") * 2;
        int maxWidth = titleWidth;

        int[] prefixWidths = new int[sidebar.FQ().size()];

        for (int i = 0; i < prefixWidths.length; ++i) {
            SidebarLine line = sidebar.FQ().get(i);

            prefixWidths[i] = font.E(line.hX()) * 2;
            int extra = prefixWidths[i] > 0 ? lineIndent + prefixWidths[i] : 0;

            maxWidth = Math.max(maxWidth, font.E(line.hW()) * 2 + extra);
        }

        int width = maxWidth + PADDING;
        int height = width + sidebar.FQ().size() * PADDING;

        ArrayList<ScoreboardRow> rows = new ArrayList<ScoreboardRow>(1 + 2 * prefixWidths.length);

        rows.add(new ScoreboardRow(title,
                TITLE_ROW_HEIGHT + (float)(maxWidth - titleWidth) / 2.0f,
                FIRST_ROW_OFFSET, od.T, false));

        for (int i = 0; i < prefixWidths.length; ++i) {
            SidebarLine line = sidebar.FQ().get(i);

            float rowY = 14.0f + (float)(i * PADDING);

            rows.add(new ScoreboardRow(line.hW(), 14.0f, rowY, od.T, false));
            rows.add(new ScoreboardRow(line.hX(), width - PADDING - prefixWidths[i],
                    rowY, od.T, false));
        }

        return new SidebarLayout(rows, width, height);
    }

     


    private float openProgress(float viewportHeight, int lineCount, float scale) {
        float contentHeight = (float)(lineCount * PADDING) * this.scale();
        float visible = viewportHeight / 2.0f + contentHeight / 3.0f - contentHeight
                - 20.0f * this.scale();
        float overflow = viewportHeight - scale;

        if (overflow > 0.0f) {
            return Math.clamp(visible / overflow, 0.0f, 1.0f);
        }
        return 0.0f;
    }

    public static void setLayout(int[] layout) {
        cachedLayout = layout;
    }

    public static int[] layout() {
        return cachedLayout;
    }
}
