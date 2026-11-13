 











package grim.modules.visuals;

import grim.game.Block;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.ClientPlayerEntity;
import grim.game.MinecraftClient;
import grim.game.PlayerEntity;
import grim.modules.Category;
import grim.modules.Module;
import grim.render.Box;
import grim.render.RenderContext;
import grim.render.Vec3d;
import grim.settings.*;
import grim.util.Timer;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class LeakESP extends Module {
    
    private final BoolSetting onlyHidden = new BoolSetting("Only Hidden", true);
    private final GroupSetting tracers = new GroupSetting("Tracers");
    private final SliderSetting width = new SliderSetting(this.tracers, "Width", 1.0, 1.0, 3.0, 0.1);
    private final RangeSetting height = new RangeSetting("Height", -64.0, 320.0, 1.0);
    private final MultiKeybindSetting show = new MultiKeybindSetting("Show", "Storage", "Spawners", "Light Sources");
    private final BoolSetting labels = new BoolSetting("Labels", true);
    private final ColorSetting visibleColor = new ColorSetting("Visible Color", new Color(64, 200, 255, 255));
    private final ColorSetting hiddenColor = new ColorSetting("Hidden Color", new Color(255, 64, 64, 255));
    private final SliderSetting range = new SliderSetting("Range", 160.0, 16.0, 512.0, 8.0);
    private final GroupSetting light = new GroupSetting("Light");
    private final ColorSetting color = new ColorSetting(this.light, "Color", new Color(255, 200, 64, 255));
    private final RangeSetting lightHeight = new RangeSetting(this.light, "Height", -64.0, 319.0, 1.0);
    private final BoolSetting onlySources = new BoolSetting(this.light, "Only Sources", true);
    private final SliderSetting minLight = new SliderSetting(this.light, "Min Light", 8.0, 0.0, 15.0, 1.0);
    private final SliderSetting maxDistance = new SliderSetting(this.light, "Max Distance", 128.0, 16.0, 512.0, 8.0);
    private final SliderSetting chunkRadius = new SliderSetting(this.light, "Chunk Radius", 4.0, 1.0, 16.0, 1.0);
    private final BoolSetting thermalColors = new BoolSetting(this.light, "Thermal Colors", false);
    private final BoolSetting fill = new BoolSetting(this.light, "Fill", true);
    private final MultiKeybindSetting sources = new MultiKeybindSetting(this.light, "Sources", "Natural", "Torches", "Glowstone", "Redstone", "Beacons");
    private final BoolSetting distanceLimit = new BoolSetting(this.light, "Distance Limit", true);
    private final BoolSetting logToChat = new BoolSetting("Log To Chat", false);

    private final List<Finding> findings = new ArrayList<>();
    private final Timer scanTimer = new Timer();

    public LeakESP() {
        super("Leak ESP", "Reveals hidden storage, spawners and underground light", Category.VISUALS);
        registerSettings(onlyHidden, tracers, width, height, show, labels, visibleColor, hiddenColor, range,
                light, color, lightHeight, onlySources, minLight, maxDistance, chunkRadius, thermalColors, fill,
                sources, distanceLimit, logToChat);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        findings.clear();
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        findings.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        findings.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(750)) {
            return;
        }
        scanTimer.reset();
        scan();
    }

    private void scan() {
        PlayerEntity player = MinecraftClient.getInstance().getPlayer();
        if (player == null) {
            return;
        }
        findings.clear();
        int radius = Math.min(64, (int) Math.ceil(range.get()));
        int minY = Math.max(-64, (int) height.getLow());
        int maxY = Math.min(320, (int) height.getHigh());
        int px = (int) Math.floor(player.getPos().x);
        int py = (int) Math.floor(player.getPos().y);
        int pz = (int) Math.floor(player.getPos().z);
        for (int x = -radius; x <= radius; x += 2) {
            for (int z = -radius; z <= radius; z += 2) {
                for (int y = Math.max(minY, py - 40); y <= Math.min(maxY, py + 40); y++) {
                    BlockPos pos = new BlockPos(px + x, y, pz + z);
                    BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    Block block = state.getBlock();
                    boolean isStorage = isStorage(block);
                    boolean isSpawner = block == Blocks.SPAWNER;
                    boolean isLight = isLightSource(block);
                    if (isStorage && show.isEnabled("Storage")) {
                        add(pos, "Storage", isStorage(block) && isHidden(pos));
                    }
                    if (isSpawner && show.isEnabled("Spawners")) {
                        add(pos, "Spawner", isHidden(pos));
                    }
                    if (isLight && show.isEnabled("Light Sources") && inLightRange(pos, player)) {
                        add(pos, "Light", isHidden(pos));
                    }
                }
            }
        }
    }

    private void add(BlockPos pos, String type, boolean hidden) {
        if (onlyHidden.get() && !hidden) {
            return;
        }
        findings.add(new Finding(pos, type, hidden));
        if (logToChat.get() && MinecraftClient.getInstance().getPlayer() instanceof ClientPlayerEntity self) {
            self.sendChatMessage(type + " at " + pos.x() + ", " + pos.y() + ", " + pos.z());
        }
    }

    private boolean isStorage(Block block) {
        return block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.ENDER_CHEST
                || block == Blocks.BARREL || block == Blocks.SHULKER_BOX || block == Blocks.HOPPER
                || block == Blocks.DROPPER || block == Blocks.DISPENSER || block == Blocks.FURNACE
                || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER;
    }

    private boolean isLightSource(Block block) {
        return block == Blocks.TORCH || block == Blocks.WALL_TORCH || block == Blocks.LANTERN
                || block == Blocks.SOUL_LANTERN || block == Blocks.GLOWSTONE || block == Blocks.SEA_LANTERN
                || block == Blocks.SHROOMLIGHT || block == Blocks.CAMPFIRE || block == Blocks.SOUL_CAMPFIRE
                || block == Blocks.BEACON || block == Blocks.LAVA || block == Blocks.MAGMA_BLOCK;
    }

    private boolean inLightRange(BlockPos pos, PlayerEntity player) {
        if (pos.y() < lightHeight.getLow() || pos.y() > lightHeight.getHigh()) {
            return false;
        }
        return !distanceLimit.get() || pos.center().distanceTo(player.getPos()) <= maxDistance.get();
    }

    private boolean isHidden(BlockPos pos) {
        if (MinecraftClient.getInstance().getWorld().getBlockState(pos.up()).isSolid()) {
            return true;
        }
        int solidSides = 0;
        if (MinecraftClient.getInstance().getWorld().getBlockState(pos.north()).isSolid()) solidSides++;
        if (MinecraftClient.getInstance().getWorld().getBlockState(pos.south()).isSolid()) solidSides++;
        if (MinecraftClient.getInstance().getWorld().getBlockState(pos.east()).isSolid()) solidSides++;
        if (MinecraftClient.getInstance().getWorld().getBlockState(pos.west()).isSolid()) solidSides++;
        return solidSides >= 3;
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled()) {
            return;
        }
        Vec3d origin = context.cameraPos();
        for (Finding finding : findings) {
            Color drawColor = finding.type.equals("Light")
                    ? color.get()
                    : finding.hidden ? hiddenColor.get() : visibleColor.get();
            Box box = new Box(finding.pos.x() - 0.05, finding.pos.y() - 0.05, finding.pos.z() - 0.05,
                    finding.pos.x() + 1.05, finding.pos.y() + 1.05, finding.pos.z() + 1.05);
            context.drawBox(box, drawColor, drawColor, true, fill.get() && finding.type.equals("Light"));
            context.drawTracer(origin, finding.pos.center(), drawColor, width.getFloat());
            if (labels.get()) {
                context.drawText(finding.type, finding.pos.center().add(0.0, 0.8, 0.0), drawColor, 0.55f, true);
            }
        }
    }

    public int getFindingCount() {
        return findings.size();
    }

    private record Finding(BlockPos pos, String type, boolean hidden) {
    }
}
