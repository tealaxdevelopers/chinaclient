package grim.game;

import java.util.HashMap;
import java.util.Map;

 
public final class Blocks {
    private static final Map<String, Block> REGISTRY = new HashMap<>();

    public static final Block AIR = block("air");
    public static final Block STONE = block("stone");
    public static final Block COBWEB = block("cobweb");
    public static final Block RESPAWN_ANCHOR = block("respawn_anchor");
    public static final Block SCAFFOLDING = block("scaffolding");
    public static final Block END_CRYSTAL = block("end_crystal");
    public static final Block SLIME_BLOCK = block("slime_block");
    public static final Block HONEY_BLOCK = block("honey_block");
    public static final Block SOUL_SAND = block("soul_sand");
    public static final Block LADDER = block("ladder");
    public static final Block DEEPSLATE = block("deepslate");
    public static final Block DEEPSLATE_BRICKS = block("deepslate_bricks");
    public static final Block DEEPSLATE_TILES = block("deepslate_tiles");
    public static final Block COBBLED_DEEPSLATE = block("cobbled_deepslate");
    public static final Block COBBLESTONE = block("cobblestone");
    public static final Block OBSIDIAN = block("obsidian");
    public static final Block CRYING_OBSIDIAN = block("crying_obsidian");
    public static final Block BEDROCK = block("bedrock");
    public static final Block ANCIENT_DEBRIS = block("ancient_debris");
    public static final Block DIAMOND_ORE = block("diamond_ore");
    public static final Block DEEPSLATE_DIAMOND_ORE = block("deepslate_diamond_ore");
    public static final Block GOLD_ORE = block("gold_ore");
    public static final Block DEEPSLATE_GOLD_ORE = block("deepslate_gold_ore");
    public static final Block IRON_ORE = block("iron_ore");
    public static final Block DEEPSLATE_IRON_ORE = block("deepslate_iron_ore");
    public static final Block COAL_ORE = block("coal_ore");
    public static final Block DEEPSLATE_COAL_ORE = block("deepslate_coal_ore");
    public static final Block REDSTONE_ORE = block("redstone_ore");
    public static final Block DEEPSLATE_REDSTONE_ORE = block("deepslate_redstone_ore");
    public static final Block LAPIS_ORE = block("lapis_ore");
    public static final Block DEEPSLATE_LAPIS_ORE = block("deepslate_lapis_ore");
    public static final Block EMERALD_ORE = block("emerald_ore");
    public static final Block DEEPSLATE_EMERALD_ORE = block("deepslate_emerald_ore");
    public static final Block COPPER_ORE = block("copper_ore");
    public static final Block DEEPSLATE_COPPER_ORE = block("deepslate_copper_ore");
    public static final Block NETHER_GOLD_ORE = block("nether_gold_ore");
    public static final Block NETHER_QUARTZ_ORE = block("nether_quartz_ore");
    public static final Block SPAWNER = block("spawner");
    public static final Block CHEST = block("chest");
    public static final Block TRAPPED_CHEST = block("trapped_chest");
    public static final Block ENDER_CHEST = block("ender_chest");
    public static final Block BARREL = block("barrel");
    public static final Block SHULKER_BOX = block("shulker_box");
    public static final Block HOPPER = block("hopper");
    public static final Block DROPPER = block("dropper");
    public static final Block DISPENSER = block("dispenser");
    public static final Block FURNACE = block("furnace");
    public static final Block BLAST_FURNACE = block("blast_furnace");
    public static final Block SMOKER = block("smoker");
    public static final Block CRAFTING_TABLE = block("crafting_table");
    public static final Block ENCHANTING_TABLE = block("enchanting_table");
    public static final Block ANVIL = block("anvil");
    public static final Block BEACON = block("beacon");
    public static final Block BEEHIVE = block("beehive");
    public static final Block BEE_NEST = block("bee_nest");
    public static final Block KELP = block("kelp");
    public static final Block KELP_PLANT = block("kelp_plant");
    public static final Block CAVE_VINES = block("cave_vines");
    public static final Block CAVE_VINES_PLANT = block("cave_vines_plant");
    public static final Block AMETHYST_CLUSTER = block("amethyst_cluster");
    public static final Block BUDDING_AMETHYST = block("budding_amethyst");
    public static final Block MUSHROOM_STEM = block("mushroom_stem");
    public static final Block BROWN_MUSHROOM_BLOCK = block("brown_mushroom_block");
    public static final Block RED_MUSHROOM_BLOCK = block("red_mushroom_block");
    public static final Block NETHER_WART = block("nether_wart");
    public static final Block WATER = block("water");
    public static final Block LAVA = block("lava");
    public static final Block GLOWSTONE = block("glowstone");
    public static final Block SEA_LANTERN = block("sea_lantern");
    public static final Block SHROOMLIGHT = block("shroomlight");
    public static final Block TORCH = block("torch");
    public static final Block WALL_TORCH = block("wall_torch");
    public static final Block LANTERN = block("lantern");
    public static final Block SOUL_LANTERN = block("soul_lantern");
    public static final Block CAMPFIRE = block("campfire");
    public static final Block SOUL_CAMPFIRE = block("soul_campfire");
    public static final Block FIRE = block("fire");
    public static final Block SOUL_FIRE = block("soul_fire");
    public static final Block MAGMA_BLOCK = block("magma_block");
    public static final Block NETHERRACK = block("netherrack");
    public static final Block END_STONE = block("end_stone");
    public static final Block GRASS_BLOCK = block("grass_block");
    public static final Block DIRT = block("dirt");
    public static final Block SAND = block("sand");
    public static final Block GRAVEL = block("gravel");
    public static final Block CLAY = block("clay");
    public static final Block SNOW = block("snow");
    public static final Block ICE = block("ice");
    public static final Block PACKED_ICE = block("packed_ice");
    public static final Block BLUE_ICE = block("blue_ice");
    public static final Block NETHERITE_BLOCK = block("netherite_block");
    public static final Block GOLD_BLOCK = block("gold_block");
    public static final Block IRON_BLOCK = block("iron_block");
    public static final Block DIAMOND_BLOCK = block("diamond_block");
    public static final Block EMERALD_BLOCK = block("emerald_block");
    public static final Block REDSTONE_BLOCK = block("redstone_block");
    public static final Block LAPIS_BLOCK = block("lapis_block");
    public static final Block COAL_BLOCK = block("coal_block");
    public static final Block QUARTZ_BLOCK = block("quartz_block");
    public static final Block COPPER_BLOCK = block("copper_block");
    public static final Block EXPOSED_COPPER = block("exposed_copper");
    public static final Block WEATHERED_COPPER = block("weathered_copper");
    public static final Block OXIDIZED_COPPER = block("oxidized_copper");

    private Blocks() {
    }

    private static Block block(String path) {
        Block block = new Block("minecraft:" + path);
        REGISTRY.put(path, block);
        return block;
    }

    public static Block byPath(String path) {
        return REGISTRY.get(path);
    }
}
