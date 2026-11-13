 













package grim.modules.visuals;

import grim.game.Block;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.MultiSelectSetting;
import grim.settings.SliderSetting;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class BlockESP extends Module {
    
    private final MultiSelectSetting blocksToHighlight = new MultiSelectSetting("Blocks To Highlight");
    private final SliderSetting range = new SliderSetting(this.blocksToHighlight, "Range", 100.0, 1.0, 512.0, 1.0);

    private static final int MAX_RESULTS = 8192;

    private final Timer searchTimer = new Timer();
    private final Map<Long, List<BlockPos>> chunks = new LinkedHashMap<>();
    private int radius;

    public BlockESP() {
        super("Block ESP", "Highlights selected block types", Category.VISUALS);
        registerSettings(blocksToHighlight, range);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        chunks.clear();
        searchTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        chunks.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        chunks.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !searchTimer.hasElapsed(500)) {
            return;
        }
        searchTimer.reset();
        rebuild();
    }

    private void rebuild() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        chunks.clear();
        int rangeBlocks = (int) Math.ceil(range.get());
        int centerX = (int) Math.floor(player.getPos().x);
        int centerY = (int) Math.floor(player.getPos().y);
        int centerZ = (int) Math.floor(player.getPos().z);
        int count = 0;
        for (int x = -rangeBlocks; x <= rangeBlocks && count < MAX_RESULTS; x++) {
            for (int y = -rangeBlocks; y <= rangeBlocks && count < MAX_RESULTS; y++) {
                for (int z = -rangeBlocks; z <= rangeBlocks && count < MAX_RESULTS; z++) {
                    BlockPos pos = new BlockPos(centerX + x, centerY + y, centerZ + z);
                    if (matches(MinecraftClient.getInstance().getWorld().getBlockState(pos))) {
                        chunks.computeIfAbsent(chunkKey(pos), key -> new ArrayList<>()).add(pos);
                        count++;
                    }
                }
            }
        }
        radius = rangeBlocks;
    }

    private boolean matches(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        String path = block.getPath().toLowerCase(Locale.ROOT);
        for (String selected : blocksToHighlight.getSelected()) {
            String normalized = selected.toLowerCase(Locale.ROOT);
            int colon = normalized.indexOf(':');
            if (colon >= 0) {
                normalized = normalized.substring(colon + 1);
            }
            if (normalized.equals(path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        Color color = new Color(120, 200, 255, 220);
        for (List<BlockPos> positions : chunks.values()) {
            for (BlockPos pos : positions) {
                Box box = new Box(pos.x(), pos.y(), pos.z(), pos.x() + 1.0, pos.y() + 1.0, pos.z() + 1.0);
                context.drawBox(box, color, new Color(color.getRed(), color.getGreen(), color.getBlue(), 45), true, false);
            }
        }
    }

    private static long chunkKey(BlockPos pos) {
        return ((long) (pos.x() >> 4) << 32) ^ (pos.z() >> 4 & 0xFFFFFFFFL);
    }

    public int getSearchRadius() {
        return radius;
    }
}
