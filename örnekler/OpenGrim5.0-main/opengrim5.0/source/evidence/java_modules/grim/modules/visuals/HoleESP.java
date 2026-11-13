 











package grim.modules.visuals;

import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.settings.*;
import grim.util.ColorUtil;
import grim.util.Timer;

import java.awt.Color;
import java.util.LinkedHashSet;
import java.util.Set;

public final class HoleESP extends Module {
    
    private final BoolSetting _void = new BoolSetting("Void", false);
    private final BoolSetting ignoreSelf = new BoolSetting("Ignore Self", false);
    private final BoolSetting outline = new BoolSetting("Outline", true);
    private final BoolSetting obsidianBedrock = new BoolSetting("Obsidian-Bedrock", true);
    private final BoolSetting deepslate = new BoolSetting("Deepslate", false);
    private final SliderSetting size = new SliderSetting("Size", 1.0, -1.0, 1.0, 0.01);
    private final ColorSetting obsidianColor = new ColorSetting("Obsidian Color", new Color(255, 0, 0, 80));
    private final SliderSetting rangeY = new SliderSetting("Range Y", 3.0, 0.0, 16.0, 0.5);
    private final SliderSetting range = new SliderSetting("Range", 5.0, 3.0, 25.0, 0.5);
    private final BoolSetting quad = new BoolSetting("Quad", false);
    private final ColorSetting voidColor = new ColorSetting("Void Color", new Color(255, 0, 0, 140));
    private final ModeSetting mode = new ModeSetting("Mode", "Boxes", "Boxes", "Fade");
    private final ColorSetting obsidianBedrockColor = new ColorSetting("Obsidian-Bedrock Color", new Color(255, 255, 0, 80));
    private final BoolSetting obsidian = new BoolSetting("Obsidian", true);
    private final BoolSetting _double = new BoolSetting("Double", false);
    private final ColorSetting bedrockColor = new ColorSetting("Bedrock Color", new Color(0, 255, 0, 80));

    private final Set<BlockPos> holes = new LinkedHashSet<>();
    private final Timer scanTimer = new Timer();

    public HoleESP() {
        super("Hole ESP", "Highlights nearby safe hole locations", Category.VISUALS);
        registerSettings(_void, ignoreSelf, outline, obsidianBedrock, deepslate, size, obsidianColor, rangeY,
                range, quad, voidColor, mode, obsidianBedrockColor, obsidian, _double, bedrockColor);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        holes.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        holes.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(250)) {
            return;
        }
        scanTimer.reset();
        holes.clear();
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        int r = (int) Math.ceil(range.get());
        int ry = (int) Math.ceil(rangeY.get());
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int y = -ry; y <= ry; y++) {
                    BlockPos base = new BlockPos(px + x, py + y, pz + z);
                    if (isHole(base) && !(!ignoreSelf.get() && isPlayerInside(base))) {
                        holes.add(base);
                    }
                }
            }
        }
    }

    private boolean isHole(BlockPos base) {
        BlockState floor = state(base.down());
        boolean validFloor = isSide(floor);
        if (!validFloor && !_void.get()) {
            return false;
        }
        if (!state(base).isAir() || !state(base.up()).isAir() || !state(base.up().up()).isAir()) {
            return false;
        }
        boolean fourSides = isSide(state(base.north())) && isSide(state(base.south()))
                && isSide(state(base.east())) && isSide(state(base.west()));
        if (fourSides) {
            return true;
        }
        if (!_double.get()) {
            return false;
        }
        return isSide(state(base.north())) && isSide(state(base.south())) && isSide(state(base.east()))
                && isSide(state(base.west().west()));
    }

    private boolean isSide(BlockState state) {
        return state.isOf(Blocks.OBSIDIAN) || state.isOf(Blocks.CRYING_OBSIDIAN)
                || state.isOf(Blocks.BEDROCK) || state.isOf(Blocks.DEEPSLATE)
                || state.isOf(Blocks.COBBLED_DEEPSLATE);
    }

    private BlockState state(BlockPos pos) {
        return MinecraftClient.getInstance().getWorld().getBlockState(pos);
    }

    private boolean isPlayerInside(BlockPos base) {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        return player != null && player.getBox().intersects(new Box(base.x(), base.y(), base.z(),
                base.x() + 1.0, base.y() + 1.0, base.z() + 1.0));
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        for (BlockPos pos : holes) {
            BlockState floor = state(pos.down());
            Color color = colorFor(floor);
            double shrink = (1.0 - size.get()) * 0.5;
            Box box = new Box(pos.x() + shrink, pos.y() + 0.01, pos.z() + shrink,
                    pos.x() + 1.0 - shrink, pos.y() + 1.0, pos.z() + 1.0 - shrink);
            boolean fade = mode.is("Fade");
            Color drawColor = fade ? ColorUtil.multiplyAlpha(color, 0.6f) : color;
            context.drawBox(box, drawColor, drawColor, outline.get(), true);
        }
    }

    private Color colorFor(BlockState floor) {
        if (floor.isOf(Blocks.BEDROCK)) {
            return bedrockColor.get();
        }
        if (floor.isOf(Blocks.OBSIDIAN) || floor.isOf(Blocks.CRYING_OBSIDIAN)) {
            return obsidianColor.get();
        }
        if (floor.isOf(Blocks.DEEPSLATE) || floor.isOf(Blocks.COBBLED_DEEPSLATE)) {
            return deepslate.get() ? obsidianBedrockColor.get() : obsidianColor.get();
        }
        return voidColor.get();
    }

    public int getHoleCount() {
        return holes.size();
    }
}
