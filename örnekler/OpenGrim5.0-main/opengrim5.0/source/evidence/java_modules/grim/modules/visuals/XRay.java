 











package grim.modules.visuals;

import grim.game.Block;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.MultiSelectSetting;
import grim.settings.SliderSetting;

import java.util.Locale;

public final class XRay extends Module {
    
    private final SliderSetting opacity = new SliderSetting("Opacity", 5.0, 0.0, 100.0, 1.0);
    private final BoolSetting water = new BoolSetting("Water", false);
    private final BoolSetting lava = new BoolSetting("Lava", false);
    private final MultiSelectSetting blocks = new MultiSelectSetting("Blocks");

    public XRay() {
        super("XRay", "Allows viewing selected blocks through walls", Category.VISUALS);
        registerSettings(opacity, water, lava, blocks);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        rebuildChunks();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        rebuildChunks();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        rebuildChunks();
    }

    @Override
    public void onBlockUpdate(grim.event.BlockUpdateEvent event) {
        if (isEnabled()) {
            rebuildChunks();
        }
    }

     
    public boolean isVisible(BlockPos pos) {
        return isVisible(MinecraftClient.getInstance().getWorld().getBlockState(pos));
    }

    public boolean isVisible(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block == Blocks.WATER) {
            return water.get();
        }
        if (block == Blocks.LAVA) {
            return lava.get();
        }
        String path = block.getPath().toLowerCase(Locale.ROOT);
        for (String selected : blocks.getSelected()) {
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

    public float getOpacity() {
        return opacity.getFloat() / 100.0f;
    }

    private void rebuildChunks() {
        
    }
}
