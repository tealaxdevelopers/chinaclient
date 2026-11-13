 
























package grim.logic;

import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.ColorSetting;
import grim.settings.GroupSetting;
import grim.settings.ModeSetting;
import grim.settings.MultiKeybindSetting;
import grim.settings.Setting;
import grim.settings.SliderSetting;
import grim.settings.TextSetting;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;

public final class BaseFinder extends Module {

    
    
    

     




    private static final int SCAN_INTERVAL_TICKS = 20;

     
    private static final double SEA_LEVEL = 63.0D;

     
    private static final String OPTION_WANDERING_TRADERS = "Wandering Traders";
    private static final String OPTION_PETS = "Pets";
    private static final String OPTION_NAMED_MOBS = "Named Mobs";
    private static final String OPTION_MOB_CROWDS = "Mob Crowds";
    private static final String OPTION_PLAYERS = "Players";
    private static final String OPTION_DROPPED_ITEMS = "Dropped Items";
    private static final String OPTION_LIVE_ACTIVITY = "Live Activity";

    private static final List<String> GROWTH_OPTIONS = List.of(
            "Kelp", "Bee Nests", "Cave Vines", "Vines", "Amethyst", "Stems");

    private static final List<String> PLACED_BLOCK_OPTIONS = List.of(
            "Rotated Deepslate", "Raised Deepslate", "Beehives", "Crafted Blocks",
            "Storage", "Redstone", "Deepslate Bricks", "Spawners", "Dug Shafts",
            "Cobble Lines", "Deep Obsidian", "Deep Stairs");

    private static final List<String> MOB_OPTIONS = List.of(
            "Wandering Traders", "Pets", "Named Mobs", "Mob Crowds");

    private static final List<String> ACTIVITY_OPTIONS = List.of(
            "Players", "Dropped Items", "Live Activity");

    
    
    
    

    private final GroupSetting tracers = new GroupSetting("Tracers");
    private final BoundSlider width = new BoundSlider(this.tracers, "Width", 1.0D, 1.0D, 3.0D, 0.1D);

    private final GroupSetting overlay = new GroupSetting("Overlay");
    private final BoundBool outline = new BoundBool(this.overlay, "Outline", true);
    private final BoundSlider customHeight = new BoundSlider(this.overlay, "Custom Height", 64.0D, -64.0D, 320.0D, 1.0D);
    private final BoundColor overlayColor = new BoundColor(this.overlay, "Color", new Color(140, 82, 255, 255));
    private final BoundMode height = new BoundMode(this.overlay, "Height", "Ground",
            "Player Level", "Sea Level", "Custom", "Ground");

    private final BoundBool markers = new BoundBool("Markers", true);
    private final BoundBool details = new BoundBool("Details", true);
    private final BoundColor markerColor = new BoundColor("Marker Color", new Color(180, 90, 255, 255));
    private final BoundText seed = new BoundText("Seed", "");

    private final BoundSlider range = new BoundSlider("Range", 32.0D, 4.0D, 64.0D, 1.0D);
    private final BoundMultiKeybind growth = new BoundMultiKeybind("Growth",
            GROWTH_OPTIONS.toArray(String[]::new),
            "Kelp", "Bee Nests", "Cave Vines", "Amethyst", "Stems");

    private final BoundSlider sensitivity = new BoundSlider("Sensitivity", 8.0D, 1.0D, 60.0D, 1.0D);

    private final BoundMultiKeybind placedBlocks = new BoundMultiKeybind("Placed Blocks",
            PLACED_BLOCK_OPTIONS.toArray(String[]::new),
            PLACED_BLOCK_OPTIONS.toArray(String[]::new));

    private final BoundMultiKeybind mobs = new BoundMultiKeybind("Mobs",
            MOB_OPTIONS.toArray(String[]::new),
            MOB_OPTIONS.toArray(String[]::new));

    private final BoundMultiKeybind activity = new BoundMultiKeybind("Activity",
            ACTIVITY_OPTIONS.toArray(String[]::new),
            "Players", "Dropped Items");

    
    
    

    private WorldView world;
    private long currentSeed;
    private String lastSeedText = "";

    private int scanCooldown;

     
    private final Map<Long, List<Evidence>> evidenceByChunk = new LinkedHashMap<>();

     
    private final Map<Long, int[]> entityCounts = new LinkedHashMap<>();

     
    private List<Candidate> candidates = List.of();
    private Candidate best;
    private Candidate nearest;

     
    private HudInfo hudInfo;

    
    
    

    public BaseFinder() {
        super("Base Finder", "Finds likely bases and shows the evidence", Category.VISUALS);
        registerSettings(
                this.tracers, this.width,
                this.overlay, this.outline, this.customHeight, this.overlayColor, this.height,
                this.markers, this.details, this.markerColor, this.seed,
                this.range, this.growth, this.sensitivity,
                this.placedBlocks, this.mobs, this.activity);
        this.scanCooldown = 0;
    }

     
    public List<Setting> settings() {
        return List.of(
                this.tracers, this.width,
                this.overlay, this.outline, this.customHeight, this.overlayColor, this.height,
                this.markers, this.details, this.markerColor, this.seed,
                this.range, this.growth, this.sensitivity,
                this.placedBlocks, this.mobs, this.activity);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        resetState();
        this.scanCooldown = 0;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        resetState();
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        resetState();
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            resetState();
            return;
        }
        WorldView current = this.world;
        if (current == null) {
            return;
        }

         









        if (--this.scanCooldown <= 0) {
            this.scanCooldown = SCAN_INTERVAL_TICKS;
            updateSeed(current);
            collectEvidence(current);
        }

        rebuildCandidates(current);
        updateSelection(current);
    }

    
    
    

     
    public void bindWorld(WorldView world) {
        this.world = world;
        resetState();
        this.scanCooldown = 0;
    }

     
    public void unbindWorld() {
        this.world = null;
        resetState();
    }

     
    public List<Candidate> candidates() {
        return this.candidates;
    }

     
    public Optional<Candidate> nearest() {
        return Optional.ofNullable(this.nearest);
    }

     
    public Optional<Candidate> best() {
        return Optional.ofNullable(this.best);
    }

     
    public Optional<HudInfo> hudInfo() {
        return Optional.ofNullable(this.hudInfo);
    }

     












    public void render(float partialTicks, RenderSink sink) {
        if (!isEnabled() || sink == null) {
            return;
        }
        WorldView current = this.world;
        if (current == null) {
            return;
        }

        int lineColor = this.overlayColor.value().getRGB();
        int markerArgb = this.markerColor.value().getRGB();

        if (this.best != null) {
            double y = resolveHeight(this.best, current);
            sink.tracer(this.best.x(), y, this.best.z(), lineColor, (float) this.width.value());
        }

        for (Candidate candidate : this.candidates) {
            double y = resolveHeight(candidate, current);
            sink.overlay(candidate.x(), y, candidate.z(),
                    candidate.alpha(this.sensitivity.value()), lineColor);
        }

        if (this.markers.value()) {
            for (Candidate candidate : this.candidates) {
                double y = resolveHeight(candidate, current);
                String label = this.details.value()
                        ? candidate.title() + " (" + Math.round(candidate.score()) + ")"
                        : "";
                sink.marker(candidate.x(), y, candidate.z(), label, markerArgb);
            }
        }

        if (this.details.value() && this.nearest != null && this.nearest.hasBounds()) {
            double y = resolveHeight(this.nearest, current);
            int minY = (int) Math.floor(Math.min(this.nearest.minY(), y));
            int maxY = (int) Math.ceil(Math.max(this.nearest.maxY() + 1.0D, y));
            sink.box(
                    (int) Math.floor(this.nearest.x()) - 1,
                    minY,
                    (int) Math.floor(this.nearest.z()) - 1,
                    (int) Math.floor(this.nearest.x()) + 1,
                    maxY,
                    (int) Math.floor(this.nearest.z()) + 1,
                    lineColor,
                    this.outline.value());
        }

    }

    
    
    

     
    private void updateSeed(WorldView current) {
        String text = this.seed.value().trim();
        if (!text.equals(this.lastSeedText)) {
            this.lastSeedText = text;
            this.currentSeed = parseSeed(text).orElse(current.worldSeed());
            
            
            this.evidenceByChunk.clear();
            this.entityCounts.clear();
            this.candidates = List.of();
            this.best = null;
            this.nearest = null;
            this.hudInfo = null;
        }
    }

     
    static OptionalLong parseSeed(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(trimmed));
        } catch (NumberFormatException ignored) {
            return OptionalLong.of(trimmed.hashCode());
        }
    }

     










    private void collectEvidence(WorldView current) {
        this.evidenceByChunk.clear();
        this.entityCounts.clear();
        this.boundsByChunk.clear();

        int rangeChunks = (int) Math.round(this.range.value());
        int playerChunkX = Math.floorDiv((int) Math.floor(current.playerX()), 16);
        int playerChunkZ = Math.floorDiv((int) Math.floor(current.playerZ()), 16);

        for (EntityView entity : current.loadedEntities()) {
            if (!entity.alive()) {
                continue;
            }

            Evidence evidence = classifyEntity(entity);
            if (evidence != null) {
                addEvidence(chunkKey(
                        Math.floorDiv((int) Math.floor(entity.x()), 16),
                        Math.floorDiv((int) Math.floor(entity.z()), 16)), evidence);
            }

            int[] counts = this.entityCounts.computeIfAbsent(chunkKey(
                            Math.floorDiv((int) Math.floor(entity.x()), 16),
                            Math.floorDiv((int) Math.floor(entity.z()), 16)),
                    ignored -> new int[2]);

            
            if (this.mobs.selected(OPTION_MOB_CROWDS)
                    && entity.isLiving() && !entity.isPlayer()) {
                counts[0]++;
            }
            if (this.activity.selected(OPTION_DROPPED_ITEMS)
                    && entity.isItem() && entity.y() < 0.0D) {
                counts[1]++;
            }
        }

        
        for (Map.Entry<Long, int[]> entry : this.entityCounts.entrySet()) {
            int mobCount = entry.getValue()[0];
            int itemCount = entry.getValue()[1];
            if (mobCount >= 4) {
                
                addEvidence(entry.getKey(), new Evidence(EvidenceType.MOBS,
                        OPTION_MOB_CROWDS, mobCount, mobCount * 0.5D));
            }
            if (itemCount > 0) {
                
                addEvidence(entry.getKey(), new Evidence(EvidenceType.ACTIVE,
                        OPTION_DROPPED_ITEMS, itemCount, itemCount * 0.5D));
            }
        }

        
        
        Collection<BlockChange> changes = current.drainBlockChanges();
        if (changes != null && this.activity.selected(OPTION_LIVE_ACTIVITY)) {
            for (BlockChange change : changes) {
                if (change == null || !change.kind().liveActivity()) {
                    continue;
                }
                addEvidence(chunkKey(
                                Math.floorDiv(change.x(), 16),
                                Math.floorDiv(change.z(), 16)),
                        new Evidence(EvidenceType.ACTIVE, change.kind().label(),
                                1, change.kind().weight()));
            }
        }

        
        
        for (ChunkView chunk : current.loadedChunks()) {
            if (chunk == null) {
                continue;
            }
            if (Math.abs(chunk.x() - playerChunkX) > rangeChunks
                    || Math.abs(chunk.z() - playerChunkZ) > rangeChunks) {
                continue;
            }
            scanChunk(current, chunk);
        }
    }

     



    private Evidence classifyEntity(EntityView entity) {
        String typeId = entity.typeId();
        if (typeId == null) {
            typeId = "";
        }
        if (this.mobs.selected(OPTION_WANDERING_TRADERS)
                && (typeId.equals("minecraft:wandering_trader")
                || typeId.equals("minecraft:trader_llama"))) {
            return new Evidence(EvidenceType.MOBS, OPTION_WANDERING_TRADERS, 1, 5.0D);
        }
        if (this.mobs.selected(OPTION_PETS) && entity.isTamed()) {
            return new Evidence(EvidenceType.MOBS, OPTION_PETS, 1, 5.0D);
        }
        if (this.activity.selected(OPTION_PLAYERS) && entity.isPlayer() && !entity.isLocalPlayer()) {
            return new Evidence(EvidenceType.ACTIVE, OPTION_PLAYERS, 1, 4.0D);
        }
        if (this.mobs.selected(OPTION_NAMED_MOBS) && entity.hasCustomName()) {
            return new Evidence(EvidenceType.MOBS, OPTION_NAMED_MOBS, 1, 3.0D);
        }
        return null;
    }

     





    private void scanChunk(WorldView current, ChunkView chunk) {
        Map<PlacedRule, Integer> placedCounts = new LinkedHashMap<>();
        Map<PlacedRule, Integer> placedMinY = new LinkedHashMap<>();
        Map<PlacedRule, Integer> placedMaxY = new LinkedHashMap<>();
        Map<GrowthRule, Integer> growthCounts = new LinkedHashMap<>();
        Map<Long, Integer> surfaceCache = new LinkedHashMap<>();

        
        
        int movedAmethyst = 0;

        
        
        int misplacedDeepslate = 0;
        int misplacedMinY = Integer.MAX_VALUE;
        int misplacedMaxY = Integer.MIN_VALUE;

        for (BlockEntry entry : chunk.blocks()) {
            if (entry == null || entry.block() == null || entry.block().isAir()) {
                continue;
            }
            int x = entry.x();
            int y = entry.y();
            int z = entry.z();
            long column = ((long) x << 32) | (z & 0xFFFFFFFFL);
            int surface = surfaceCache.computeIfAbsent(column,
                    ignored -> current.surfaceY(x, z));

            for (PlacedRule rule : PlacedRule.values()) {
                if (!this.placedBlocks.selected(rule.option)) {
                    continue;
                }
                if (rule.matches(entry.block(), x, y, z, current, surface)) {
                    placedCounts.merge(rule, 1, Integer::sum);
                    placedMinY.merge(rule, y, Math::min);
                    placedMaxY.merge(rule, y, Math::max);
                }
            }

            for (GrowthRule rule : GrowthRule.values()) {
                if (!this.growth.selected(rule.option)) {
                    continue;
                }
                if (rule.matches(entry.block(), x, y, z, current)) {
                    growthCounts.merge(rule, 1, Integer::sum);
                }
            }

            if (this.growth.selected("Amethyst")
                    && isMovedAmethyst(entry.block(), x, y, z, current)) {
                movedAmethyst++;
            }

            if (!this.lastSeedText.isEmpty()
                    && current instanceof SeedTerrain oracle
                    && PlacedRule.isDeepslate(entry.block())
                    && oracle.expectedStone(x, y, z, this.currentSeed)) {
                misplacedDeepslate++;
                misplacedMinY = Math.min(misplacedMinY, y);
                misplacedMaxY = Math.max(misplacedMaxY, y);
            }
        }

        long key = chunkKey(chunk.x(), chunk.z());
        for (Map.Entry<PlacedRule, Integer> entry : placedCounts.entrySet()) {
            PlacedRule rule = entry.getKey();
            int count = entry.getValue();
            if (count <= 0) {
                continue;
            }
            addEvidence(key, new Evidence(rule.type, rule.option, count, count * rule.weight));
            rememberBounds(key, placedMinY.get(rule), placedMaxY.get(rule));
        }
        for (Map.Entry<GrowthRule, Integer> entry : growthCounts.entrySet()) {
            GrowthRule rule = entry.getKey();
            int count = entry.getValue();
            if (count <= 0) {
                continue;
            }
            addEvidence(key, new Evidence(EvidenceType.GROWN, rule.option,
                    count, count * rule.weight));
        }
        if (movedAmethyst > 0) {
            addEvidence(key, new Evidence(EvidenceType.CLUSTER,
                    "Amethyst", movedAmethyst, movedAmethyst));
        }
        if (misplacedDeepslate > 0) {
            addEvidence(key, new Evidence(EvidenceType.BUILT,
                    "Deepslate", misplacedDeepslate, misplacedDeepslate));
            rememberBounds(key, misplacedMinY, misplacedMaxY);
        }
    }

     
    private static boolean isMovedAmethyst(Block block, int x, int y, int z, WorldView world) {
        if (!block.id().equals("minecraft:amethyst_block")) {
            return false;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (world.blockAt(x + dx, y + dy, z + dz).id()
                            .equals("minecraft:budding_amethyst")) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

     
    private final Map<Long, int[]> boundsByChunk = new LinkedHashMap<>();

    private void rememberBounds(long key, Integer min, Integer max) {
        if (min == null || max == null) {
            return;
        }
        int[] bounds = this.boundsByChunk.computeIfAbsent(key,
                ignored -> new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE});
        bounds[0] = Math.min(bounds[0], min);
        bounds[1] = Math.max(bounds[1], max);
    }

    private void addEvidence(long key, Evidence evidence) {
        if (evidence == null) {
            return;
        }
        this.evidenceByChunk.computeIfAbsent(key, ignored -> new ArrayList<>()).add(evidence);
    }

     






    private void rebuildCandidates(WorldView current) {
        int rangeChunks = (int) Math.round(this.range.value());
        int playerChunkX = Math.floorDiv((int) Math.floor(current.playerX()), 16);
        int playerChunkZ = Math.floorDiv((int) Math.floor(current.playerZ()), 16);

        List<Candidate> result = new ArrayList<>();
        for (Map.Entry<Long, List<Evidence>> entry : this.evidenceByChunk.entrySet()) {
            long key = entry.getKey();
            int chunkX = (int) (key & 0xFFFFFFFFL);
            int chunkZ = (int) (key >>> 32);
            if (Math.abs(chunkX - playerChunkX) > rangeChunks
                    || Math.abs(chunkZ - playerChunkZ) > rangeChunks) {
                continue;
            }
            List<Evidence> evidence = entry.getValue();
            if (evidence == null || evidence.isEmpty()) {
                continue;
            }
            double score = 0.0D;
            List<Evidence> merged = mergeEvidence(evidence);
            for (Evidence clue : merged) {
                score += clue.weight();
            }
            if (score < this.sensitivity.value()) {
                continue;
            }
            int[] bounds = this.boundsByChunk.get(key);
            result.add(new Candidate(chunkX, chunkZ, merged,
                    bounds == null ? 0 : bounds[0],
                    bounds == null ? 0 : bounds[1],
                    bounds != null));
        }
        result.sort(Comparator.comparingDouble(Candidate::score).reversed());
        this.candidates = Collections.unmodifiableList(result);
        this.best = result.isEmpty() ? null : result.get(0);
        this.boundsByChunk.keySet().retainAll(this.evidenceByChunk.keySet());
    }

     
    private static List<Evidence> mergeEvidence(List<Evidence> input) {
        Map<String, Evidence> merged = new LinkedHashMap<>();
        for (Evidence clue : input) {
            String key = clue.type().name() + '\u0000' + clue.label();
            Evidence previous = merged.get(key);
            merged.put(key, previous == null ? clue : previous.merge(clue));
        }
        return List.copyOf(merged.values());
    }

     





    private void updateSelection(WorldView current) {
        if (!this.details.value()) {
            this.nearest = null;
            updateHud(current);
            return;
        }

        Candidate closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Candidate candidate : this.candidates) {
            double dx = candidate.x() - current.playerX();
            double dz = candidate.z() - current.playerZ();
            double dy = resolveHeight(candidate, current) - current.playerY();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = candidate;
            }
        }
        this.nearest = closest;
        updateHud(current);
    }

    private void updateHud(WorldView current) {
        if (this.best != null) {
            this.hudInfo = new HudInfo(this.best.title(),
                    this.best.x(), resolveHeight(this.best, current), this.best.z(),
                    current.tick());
        } else {
            this.hudInfo = null;
        }
    }

     






    private double resolveHeight(Candidate candidate, WorldView current) {
        return switch (this.height.value()) {
            case "Sea Level" -> SEA_LEVEL;
            case "Custom" -> this.customHeight.value();
            case "Player Level" -> Math.floor(current.playerY());
            default -> current.surfaceY((int) Math.floor(candidate.x()), (int) Math.floor(candidate.z()));
        };
    }

    
    
    

    private void resetState() {
        this.evidenceByChunk.clear();
        this.entityCounts.clear();
        this.boundsByChunk.clear();
        this.candidates = List.of();
        this.best = null;
        this.nearest = null;
        this.hudInfo = null;
        this.scanCooldown = 0;
        this.lastSeedText = "";
        this.currentSeed = 0L;
    }

     
    static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkZ << 32) | (chunkX & 0xFFFFFFFFL);
    }

    
    
    

     



    public enum EvidenceType {
        GROWN("Lived In", "sprout"),
        BUILT("Build", "hammer"),
        STASH("Stash", "chest"),
        REDSTONE("Redstone", "redstone"),
        SPAWNERS("Spawners", "spawner"),
        DUG("Dug Shaft", "shovel"),
        MOBS("Mobs", "sword"),
        ACTIVE("Active", "player"),
        CLUSTER("Cluster", "diamond");

        private final String displayName;
        private final String icon;

        EvidenceType(String displayName, String icon) {
            this.displayName = displayName;
            this.icon = icon;
        }

        public String displayName() {
            return this.displayName;
        }

         
        public String icon() {
            return this.icon;
        }
    }

     
    public record Evidence(EvidenceType type, String label, int count, double weight) {
        public Evidence {
            if (count < 0) {
                throw new IllegalArgumentException("count must be >= 0");
            }
        }

        public Evidence merge(Evidence other) {
            if (this.type != other.type || !this.label.equals(other.label)) {
                throw new IllegalArgumentException("different evidence");
            }
            return new Evidence(this.type, this.label, this.count + other.count,
                    this.weight + other.weight);
        }
    }

     




    public static final class Candidate {
        private final int chunkX;
        private final int chunkZ;
        private final List<Evidence> evidence;
        private final int minY;
        private final int maxY;
        private final boolean hasBounds;

        Candidate(int chunkX, int chunkZ, List<Evidence> evidence,
                  int minY, int maxY, boolean hasBounds) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.evidence = List.copyOf(evidence);
            this.minY = minY;
            this.maxY = maxY;
            this.hasBounds = hasBounds;
        }

        public int chunkX() {
            return this.chunkX;
        }

        public int chunkZ() {
            return this.chunkZ;
        }

        public long chunkKey() {
            return BaseFinder.chunkKey(this.chunkX, this.chunkZ);
        }

         
        public double x() {
            return (this.chunkX << 4) + 8.0D;
        }

        public double z() {
            return (this.chunkZ << 4) + 8.0D;
        }

        public List<Evidence> evidence() {
            return this.evidence;
        }

        public int minY() {
            return this.minY;
        }

        public int maxY() {
            return this.maxY;
        }

        public boolean hasBounds() {
            return this.hasBounds;
        }

         
        public double score() {
            double total = 0.0D;
            for (Evidence clue : this.evidence) {
                total += clue.weight();
            }
            return total;
        }

         
        public double categoryShare(EvidenceType type) {
            double total = score();
            if (total <= 0.0D) {
                return 0.0D;
            }
            double sum = 0.0D;
            for (Evidence clue : this.evidence) {
                if (clue.type() == type) {
                    sum += clue.weight();
                }
            }
            return sum / total;
        }

         
        public EvidenceType dominantType() {
            EvidenceType best = null;
            double bestWeight = 0.0D;
            boolean tie = false;
            for (EvidenceType type : EvidenceType.values()) {
                double weight = 0.0D;
                for (Evidence clue : this.evidence) {
                    if (clue.type() == type) {
                        weight += clue.weight();
                    }
                }
                if (weight > bestWeight) {
                    best = type;
                    bestWeight = weight;
                    tie = false;
                } else if (weight > 0.0D && weight == bestWeight) {
                    tie = true;
                }
            }
            return tie ? null : best;
        }

         
        public String title() {
            EvidenceType type = dominantType();
            return type == null ? "Mixed" : type.displayName();
        }

         
        public String icon() {
            EvidenceType type = dominantType();
            return type == null ? "magnifyingglass" : type.icon();
        }

         
        public float alpha(double sensitivity) {
            if (sensitivity <= 0.0D) {
                return 0.0F;
            }
            double value = (score() - sensitivity) / (sensitivity * 3.0D);
            return (float) Math.max(0.0D, Math.min(1.0D, value));
        }

         
        public String detail() {
            if (!this.hasBounds) {
                return "";
            }
            if (this.minY == this.maxY) {
                return Integer.toString(this.minY);
            }
            return this.minY + ".." + this.maxY;
        }

         
        public String arrow(double playerX, double playerZ) {
            double angle = Math.toDegrees(Math.atan2(this.z() - playerZ, this.x() - playerX));
            String[] arrows = {"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
            int index = (int) Math.floor(((angle + 22.5D + 360.0D) % 360.0D) / 45.0D);
            return arrows[index & 7];
        }
    }

     
    public record HudInfo(String label, double x, double y, double z, long tick) {
    }

    
    
    

    private enum PlacedRule {
        ROTATED_DEEPSLATE("Rotated Deepslate", EvidenceType.BUILT, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return isDeepslate(block) && !"y".equals(block.property("axis"));
            }
        },
        RAISED_DEEPSLATE("Raised Deepslate", EvidenceType.BUILT, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return isDeepslate(block) && y >= 0;
            }
        },
        BEEHIVES("Beehives", EvidenceType.STASH, 2.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return block.id().equals("minecraft:beehive");
            }
        },
        CRAFTED_BLOCKS("Crafted Blocks", EvidenceType.STASH, 2.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                String id = block.id();
                return id.contains("shulker_box")
                        || id.equals("minecraft:beacon")
                        || id.equals("minecraft:anvil")
                        || id.equals("minecraft:chipped_anvil")
                        || id.equals("minecraft:damaged_anvil")
                        || id.equals("minecraft:coal_block")
                        || id.equals("minecraft:iron_block")
                        || id.equals("minecraft:copper_block")
                        || id.equals("minecraft:gold_block")
                        || id.equals("minecraft:redstone_block")
                        || id.equals("minecraft:lapis_block")
                        || id.equals("minecraft:diamond_block")
                        || id.equals("minecraft:emerald_block")
                        || id.equals("minecraft:netherite_block")
                        || id.equals("minecraft:quartz_block")
                        || id.equals("minecraft:amethyst_block");
            }
        },
        STORAGE("Storage", EvidenceType.STASH, 1.5D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                String id = block.id();
                return id.equals("minecraft:chest")
                        || id.equals("minecraft:trapped_chest")
                        || id.equals("minecraft:barrel")
                        || id.equals("minecraft:hopper");
            }
        },
        REDSTONE("Redstone", EvidenceType.REDSTONE, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                String id = block.id();
                return id.equals("minecraft:redstone_wire")
                        || id.equals("minecraft:redstone_torch")
                        || id.equals("minecraft:redstone_block")
                        || id.equals("minecraft:repeater")
                        || id.equals("minecraft:comparator")
                        || id.equals("minecraft:observer")
                        || id.equals("minecraft:piston")
                        || id.equals("minecraft:sticky_piston")
                        || id.equals("minecraft:dispenser")
                        || id.equals("minecraft:dropper")
                        || id.equals("minecraft:target")
                        || id.equals("minecraft:lever")
                        || id.equals("minecraft:daylight_detector")
                        || id.equals("minecraft:tripwire_hook")
                        || id.equals("minecraft:note_block")
                        || id.endsWith("_button")
                        || id.endsWith("_pressure_plate");
            }
        },
        DEEPSLATE_BRICKS("Deepslate Bricks", EvidenceType.BUILT, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                String id = block.id();
                return id.equals("minecraft:deepslate_bricks")
                        || id.equals("minecraft:cracked_deepslate_bricks")
                        || id.equals("minecraft:deepslate_tiles")
                        || id.equals("minecraft:cracked_deepslate_tiles")
                        || id.equals("minecraft:chiseled_deepslate")
                        || id.equals("minecraft:polished_deepslate");
            }
        },
        SPAWNERS("Spawners", EvidenceType.SPAWNERS, 3.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return block.id().equals("minecraft:spawner")
                        || block.id().equals("minecraft:trial_spawner");
            }
        },
        DUG_SHAFTS("Dug Shafts", EvidenceType.DUG, 2.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                
                String id = block.id();
                if (!id.equals("minecraft:ladder")
                        && !id.equals("minecraft:scaffolding")
                        && !id.equals("minecraft:torch")
                        && !id.equals("minecraft:wall_torch")) {
                    return false;
                }
                return y < surface - 4
                        && world.blockAt(x, y - 1, z).isAir()
                        && world.blockAt(x, y - 2, z).isAir()
                        && world.blockAt(x, y - 3, z).isAir();
            }
        },
        COBBLE_LINES("Cobble Lines", EvidenceType.DUG, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                
                if (!isCobble(block) || y >= surface - 4) {
                    return false;
                }
                boolean previous = isCobble(world.blockAt(x - 1, y, z))
                        || isCobble(world.blockAt(x, y, z - 1));
                if (previous) {
                    return false;
                }
                return isCobble(world.blockAt(x + 1, y, z))
                        && isCobble(world.blockAt(x + 2, y, z))
                        || isCobble(world.blockAt(x, y, z + 1))
                        && isCobble(world.blockAt(x, y, z + 2));
            }
        },
        DEEP_OBSIDIAN("Deep Obsidian", EvidenceType.STASH, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return y < 20 && (block.id().equals("minecraft:obsidian")
                        || block.id().equals("minecraft:crying_obsidian"));
            }
        },
        DEEP_STAIRS("Deep Stairs", EvidenceType.BUILT, 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world, int surface) {
                return y < 0 && block.id().endsWith("_stairs");
            }
        };

        final String option;
        final EvidenceType type;
        final double weight;

        PlacedRule(String option, EvidenceType type, double weight) {
            this.option = option;
            this.type = type;
            this.weight = weight;
        }

        abstract boolean matches(Block block, int x, int y, int z, WorldView world, int surface);

        static boolean isDeepslate(Block block) {
            return block.id().equals("minecraft:deepslate")
                    || block.id().equals("minecraft:cobbled_deepslate")
                    || block.id().startsWith("minecraft:deepslate_");
        }

        static boolean isCobble(Block block) {
            String id = block.id();
            return id.equals("minecraft:cobblestone")
                    || id.equals("minecraft:cobbled_deepslate")
                    || id.equals("minecraft:mossy_cobblestone");
        }
    }

    
    
    
    

    private enum GrowthRule {
        KELP("Kelp", 1.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                return block.id().equals("minecraft:kelp") && block.intProperty("age", 0) >= 20;
            }
        },
        BEE_NESTS("Bee Nests", 3.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                return block.id().equals("minecraft:bee_nest") && block.intProperty("honey_level", 0) >= 5;
            }
        },
        CAVE_VINES("Cave Vines", 0.5D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                return block.id().equals("minecraft:cave_vines") && block.boolProperty("berries", false);
            }
        },
        VINES("Vines", 0.5D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                if (!block.id().equals("minecraft:vine")) {
                    return false;
                }
                Block below = world.blockAt(x, y - 1, z);
                return !below.id().equals("minecraft:vine") && !below.isAir();
            }
        },
        AMETHYST("Amethyst", 0.5D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                return block.id().equals("minecraft:amethyst_cluster");
            }
        },
        STEMS("Stems", 3.0D) {
            @Override
            boolean matches(Block block, int x, int y, int z, WorldView world) {
                return block.id().equals("minecraft:attached_melon_stem")
                        || block.id().equals("minecraft:attached_pumpkin_stem");
            }
        };

        final String option;
        final double weight;

        GrowthRule(String option, double weight) {
            this.option = option;
            this.weight = weight;
        }

        abstract boolean matches(Block block, int x, int y, int z, WorldView world);
    }

    
    
    

    public enum ActivityKind {
        LIGHT_UPDATE("light worked out again", 1.0D, true),
        BLOCK_CHANGE("blocks changed lately", 2.0D, true),
        GROWTH("plants ticked lately", 1.0D, true),
        BLOCK_BREAK("blocks broken out of sight", 2.0D, true),
        CONTAINER_OPEN("containers opened", 3.0D, true),
        WORKED_LEFTOVER("blocks gone while it stayed loaded", 0.5D, false),
        TICKED_LEFTOVER("plants grown while it stayed loaded", 0.5D, false);

        private final String label;
        private final double weight;
        private final boolean liveActivity;

        ActivityKind(String label, double weight, boolean liveActivity) {
            this.label = label;
            this.weight = weight;
            this.liveActivity = liveActivity;
        }

        public String label() {
            return this.label;
        }

        public double weight() {
            return this.weight;
        }

        public boolean liveActivity() {
            return this.liveActivity;
        }
    }

    
    
    

     




    public interface WorldView {
        int minY();

        int maxY();

        double playerX();

        double playerY();

        double playerZ();

        long tick();

        long worldSeed();

        int surfaceY(int x, int z);

        Collection<ChunkView> loadedChunks();

        Collection<EntityView> loadedEntities();

        Block blockAt(int x, int y, int z);

         



        List<BlockChange> drainBlockChanges();
    }

     
    public interface ChunkView {
        int x();

        int z();

        int minY();

        int maxY();

        Iterable<BlockEntry> blocks();
    }

     
    public interface EntityView {
        String typeId();

        double x();

        double y();

        double z();

        boolean alive();

        boolean isLiving();

        boolean isPlayer();

        boolean isLocalPlayer();

        boolean isTamed();

        boolean hasCustomName();

        boolean isItem();
    }

     
    public interface Block {
        String id();

        String property(String name);

        default int intProperty(String name, int fallback) {
            String value = property(name);
            if (value == null) {
                return fallback;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }

        default boolean boolProperty(String name, boolean fallback) {
            String value = property(name);
            if (value == null) {
                return fallback;
            }
            return Boolean.parseBoolean(value);
        }

        default boolean isAir() {
            return id().equals("minecraft:air")
                    || id().equals("minecraft:cave_air")
                    || id().equals("minecraft:void_air");
        }
    }

     
    public record SimpleBlock(String id, Map<String, String> properties) implements Block {
        public SimpleBlock {
            properties = Map.copyOf(properties);
        }

        @Override
        public String property(String name) {
            return this.properties.get(name);
        }
    }

    public static Block block(String id) {
        return new SimpleBlock(id, Map.of());
    }

    public record BlockEntry(int x, int y, int z, Block block) {
    }

     
    public record BlockChange(int x, int y, int z, ActivityKind kind) {
        public BlockChange {
            if (kind == null) {
                throw new IllegalArgumentException("kind");
            }
        }
    }

     




    public interface SeedTerrain {
        boolean expectedStone(int x, int y, int z, long seed);
    }

     
    public interface RenderSink {
        void tracer(double x, double y, double z, int argb, float width);

        void marker(double x, double y, double z, String label, int argb);

        void box(int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                 int argb, boolean outline);

        void overlay(double x, double y, double z, float alpha, int argb);
    }

    
    
    
    
    
    
    
    

    public static final class BoundSlider extends SliderSetting {
        private final double min;
        private final double max;
        private double value;

        BoundSlider(Setting parent, String label, double def, double min, double max, double step) {
            super(parent, label, def, min, max, step);
            this.value = def;
            this.min = min;
            this.max = max;
        }

        BoundSlider(String label, double def, double min, double max, double step) {
            this(null, label, def, min, max, step);
        }

        public double value() {
            return this.value;
        }

        public void set(double value) {
            this.value = Math.max(this.min, Math.min(this.max, value));
        }
    }

    public static final class BoundBool extends BoolSetting {
        private boolean value;

        BoundBool(Setting parent, String label, boolean def) {
            super(parent, label, def);
            this.value = def;
        }

        BoundBool(String label, boolean def) {
            this(null, label, def);
        }

        public boolean value() {
            return this.value;
        }

        public void set(boolean value) {
            this.value = value;
        }
    }

    public static final class BoundColor extends ColorSetting {
        private Color value;

        BoundColor(Setting parent, String label, Color def) {
            super(parent, label, def);
            this.value = def;
        }

        BoundColor(String label, Color def) {
            this(null, label, def);
        }

        public Color value() {
            return this.value;
        }

        public void set(Color value) {
            this.value = value;
        }
    }

    public static final class BoundMode extends ModeSetting {
        private final List<String> options;
        private String value;

        BoundMode(Setting parent, String label, String def, String... options) {
            super(parent, label, def, options);
            this.value = def;
            this.options = List.of(options);
        }

        BoundMode(String label, String def, String... options) {
            this(null, label, def, options);
        }

        public String value() {
            return this.value;
        }

        public List<String> options() {
            return this.options;
        }

        public void set(String value) {
            if (this.options.contains(value)) {
                this.value = value;
            }
        }
    }

    public static final class BoundText extends TextSetting {
        private String value;

        BoundText(Setting parent, String label, String def) {
            super(parent, label, def);
            this.value = def;
        }

        BoundText(String label, String def) {
            this(null, label, def);
        }

        public String value() {
            return this.value;
        }

        public void set(String value) {
            this.value = value == null ? "" : value;
        }
    }

    public static final class BoundMultiKeybind extends MultiKeybindSetting {
        private final List<String> options;
        private final Set<String> selected = new LinkedHashSet<>();

        BoundMultiKeybind(Setting parent, String label, String[] options, String... selected) {
            super(parent, label, selected);
            this.options = List.of(options);
            Collections.addAll(this.selected, selected);
        }

        BoundMultiKeybind(String label, String[] options, String... selected) {
            this(null, label, options, selected);
        }

        public boolean selected(String option) {
            return this.selected.contains(option);
        }

        public List<String> options() {
            return this.options;
        }

        public Set<String> selected() {
            return Collections.unmodifiableSet(this.selected);
        }

        public void setSelected(String option, boolean enabled) {
            if (!this.options.contains(option)) {
                return;
            }
            if (enabled) {
                this.selected.add(option);
            } else {
                this.selected.remove(option);
            }
        }
    }
}


