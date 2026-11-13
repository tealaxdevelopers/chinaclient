 











package grim.modules.visuals;

import grim.game.Block;
import grim.game.BlockPos;
import grim.game.BlockState;
import grim.game.Blocks;
import grim.game.Entity;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BaseFinder extends Module {
    
    private final GroupSetting tracers = new GroupSetting("Tracers");
    private final SliderSetting width = new SliderSetting(this.tracers, "Width", 1.0, 1.0, 3.0, 0.1);
    private final GroupSetting overlay = new GroupSetting("Overlay");
    private final BoolSetting outline = new BoolSetting(this.overlay, "Outline", true);
    private final SliderSetting customHeight = new SliderSetting(this.overlay, "Custom Height", 64.0, -64.0, 320.0, 1.0);
    private final ColorSetting color = new ColorSetting(this.overlay, "Color", new Color(140, 82, 255, 255));
    private final ModeSetting height = new ModeSetting(this.overlay, "Height", "Ground", "Player Level", "Sea Level", "Custom", "Ground");
    private final BoolSetting markers = new BoolSetting("Markers", true);
    private final BoolSetting details = new BoolSetting("Details", true);
    private final ColorSetting markerColor = new ColorSetting("Marker Color", new Color(180, 90, 255, 255));
    private final TextSetting seed = new TextSetting("Seed", "");
    private final SliderSetting range = new SliderSetting("Range", 32.0, 4.0, 64.0, 1.0);
    private final MultiKeybindSetting growth = new MultiKeybindSetting("Growth", "Kelp", "Bee Nests", "Cave Vines", "Amethyst", "Stems");
    private final SliderSetting sensitivity = new SliderSetting("Sensitivity", 8.0, 1.0, 60.0, 1.0);
    private final MultiKeybindSetting placedBlocks = new MultiKeybindSetting("Placed Blocks", "Rotated Deepslate", "Raised Deepslate", "Beehives", "Crafted Blocks", "Storage", "Redstone", "Deepslate Bricks", "Spawners", "Dug Shafts", "Cobble Lines");
    private final MultiKeybindSetting mobs = new MultiKeybindSetting("Mobs", "Wandering Traders", "Pets", "Named Mobs", "Mob Crowds");
    private final MultiKeybindSetting activity = new MultiKeybindSetting("Activity", "Players", "Dropped Items");

    private final List<Marker> found = new ArrayList<>();
    private final Timer scanTimer = new Timer();

    public BaseFinder() {
        super("Base Finder", "Finds likely bases and shows the evidence", Category.VISUALS);
        registerSettings(tracers, width, overlay, outline, customHeight, color, height, markers, details, markerColor,
                seed, range, growth, sensitivity, placedBlocks, mobs, activity);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        found.clear();
        scanTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        found.clear();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        found.clear();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || !scanTimer.hasElapsed(1000)) {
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
        found.clear();
        int radius = (int) Math.ceil(range.get());
        int chunkRadius = Math.max(1, radius >> 4);
        int pcx = (int) Math.floor(player.getPos().x) >> 4;
        int pcz = (int) Math.floor(player.getPos().z) >> 4;
        for (int cx = pcx - chunkRadius; cx <= pcx + chunkRadius; cx++) {
            for (int cz = pcz - chunkRadius; cz <= pcz + chunkRadius; cz++) {
                Score score = scanChunk(cx, cz, player);
                if (score.total >= sensitivity.get()) {
                    found.add(new Marker(cx, cz, score.total, score.evidence, markerY(player)));
                }
            }
        }
        scanEntities(player);
    }

    private Score scanChunk(int chunkX, int chunkZ, PlayerEntity player) {
        Score score = new Score();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = Math.max(-64, (int) player.getPos().y - 48);
        int maxY = Math.min(320, (int) player.getPos().y + 48);
        for (int x = baseX; x < baseX + 16; x += 2) {
            for (int z = baseZ; z < baseZ + 16; z += 2) {
                for (int y = minY; y < maxY; y += 2) {
                    BlockState state = MinecraftClient.getInstance().getWorld().getBlockState(new BlockPos(x, y, z));
                    if (!state.isAir()) {
                        classifyBlock(state.getBlock(), score);
                    }
                }
            }
        }
        return score;
    }

    private void classifyBlock(Block block, Score score) {
        if (block == Blocks.DEEPSLATE && placedBlocks.isEnabled("Rotated Deepslate")) {
            score.add("Rotated Deepslate", 1);
        }
        if (block == Blocks.COBBLED_DEEPSLATE && placedBlocks.isEnabled("Raised Deepslate")) {
            score.add("Raised Deepslate", 1);
        }
        if ((block == Blocks.BEEHIVE || block == Blocks.BEE_NEST) && placedBlocks.isEnabled("Beehives")) {
            score.add("Beehives", 2);
        }
        if ((block == Blocks.CRAFTING_TABLE || block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE
                || block == Blocks.SMOKER || block == Blocks.ENCHANTING_TABLE || block == Blocks.ANVIL)
                && placedBlocks.isEnabled("Crafted Blocks")) {
            score.add("Crafted Blocks", 2);
        }
        if ((block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.BARREL
                || block == Blocks.SHULKER_BOX || block == Blocks.HOPPER || block == Blocks.DROPPER
                || block == Blocks.DISPENSER) && placedBlocks.isEnabled("Storage")) {
            score.add("Storage", 3);
        }
        if ((block == Blocks.REDSTONE_BLOCK || block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE
                || block == Blocks.TORCH) && placedBlocks.isEnabled("Redstone")) {
            score.add("Redstone", 1);
        }
        if ((block == Blocks.DEEPSLATE_BRICKS || block == Blocks.DEEPSLATE_TILES) && placedBlocks.isEnabled("Deepslate Bricks")) {
            score.add("Deepslate Bricks", 1);
        }
        if (block == Blocks.SPAWNER && placedBlocks.isEnabled("Spawners")) {
            score.add("Spawners", 8);
        }
        if (block == Blocks.COBBLESTONE && placedBlocks.isEnabled("Cobble Lines")) {
            score.add("Cobble Lines", 1);
        }
        if ((block == Blocks.KELP || block == Blocks.KELP_PLANT) && growth.isEnabled("Kelp")) {
            score.add("Kelp", 1);
        }
        if ((block == Blocks.BEE_NEST || block == Blocks.BEEHIVE) && growth.isEnabled("Bee Nests")) {
            score.add("Bee Nests", 2);
        }
        if ((block == Blocks.CAVE_VINES || block == Blocks.CAVE_VINES_PLANT) && growth.isEnabled("Cave Vines")) {
            score.add("Cave Vines", 1);
        }
        if ((block == Blocks.AMETHYST_CLUSTER || block == Blocks.BUDDING_AMETHYST) && growth.isEnabled("Amethyst")) {
            score.add("Amethyst", 2);
        }
        if ((block == Blocks.MUSHROOM_STEM || block == Blocks.BROWN_MUSHROOM_BLOCK
                || block == Blocks.RED_MUSHROOM_BLOCK) && growth.isEnabled("Stems")) {
            score.add("Stems", 1);
        }
    }

    private void scanEntities(PlayerEntity player) {
        for (Entity entity : MinecraftClient.getInstance().getWorld().getEntities()) {
            if (entity == player) {
                continue;
            }
            if (entity.getPos().distanceTo(player.getPos()) > range.get()) {
                continue;
            }
            String name = entity.getClass().getSimpleName().toLowerCase();
            String evidence = null;
            if (name.contains("wanderingtrader") && mobs.isEnabled("Wandering Traders")) {
                evidence = "Wandering Traders";
            } else if ((name.contains("wolf") || name.contains("cat") || name.contains("parrot"))
                    && mobs.isEnabled("Pets")) {
                evidence = "Pets";
            } else if (name.contains("item") && activity.isEnabled("Dropped Items")) {
                evidence = "Dropped Items";
            } else if (entity instanceof PlayerEntity && activity.isEnabled("Players")) {
                evidence = "Players";
            }
            if (evidence != null) {
                int cx = (int) Math.floor(entity.getPos().x) >> 4;
                int cz = (int) Math.floor(entity.getPos().z) >> 4;
                Marker marker = findMarker(cx, cz);
                if (marker == null) {
                    found.add(new Marker(cx, cz, 1, new ArrayList<>(List.of(evidence)), markerY(player)));
                } else {
                    marker.score += 1;
                    marker.evidence.add(evidence);
                }
            }
        }
    }

    private Marker findMarker(int cx, int cz) {
        for (Marker marker : found) {
            if (marker.chunkX == cx && marker.chunkZ == cz) {
                return marker;
            }
        }
        return null;
    }

    private double markerY(PlayerEntity player) {
        return switch (height.get()) {
            case "Player Level" -> player.getPos().y;
            case "Sea Level" -> 63.0;
            case "Custom" -> customHeight.get();
            default -> player.getPos().y;
        };
    }

    @Override
    public void onRender(RenderContext context, float tickDelta) {
        if (!isEnabled() || found.isEmpty()) {
            return;
        }
        Vec3d origin = context.cameraPos();
        for (Marker marker : found) {
            Vec3d center = new Vec3d((marker.chunkX << 4) + 8.0, marker.y, (marker.chunkZ << 4) + 8.0);
            if (markers.get()) {
                Box box = new Box(center.x - 6.0, center.y - 2.0, center.z - 6.0,
                        center.x + 6.0, center.y + 4.0, center.z + 6.0);
                context.drawBox(box, markerColor.get(), markerColor.get(), outline.get(), false);
            }
            context.drawTracer(origin, center, color.get(), width.getFloat());
            if (details.get()) {
                context.drawText("Base " + marker.score + " " + marker.evidence, center.add(0.0, 2.0, 0.0),
                        markerColor.get(), 0.6f, true);
            }
        }
    }

    public int getMarkerCount() {
        return found.size();
    }

    private static final class Score {
        private int total;
        private final List<String> evidence = new ArrayList<>();

        private void add(String name, int weight) {
            total += weight;
            if (!evidence.contains(name)) {
                evidence.add(name);
            }
        }
    }

    private static final class Marker {
        private final int chunkX;
        private final int chunkZ;
        private int score;
        private final List<String> evidence;
        private final double y;

        private Marker(int chunkX, int chunkZ, int score, List<String> evidence, double y) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.score = score;
            this.evidence = evidence;
            this.y = y;
        }
    }
}
