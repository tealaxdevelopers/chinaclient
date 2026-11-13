package grim.game;

public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack(null, 0, 0);

    private final Item item;
    private final int count;
    private final int maxDamage;
    private int damage;

    public ItemStack(Item item, int count, int maxDamage) {
        this.item = item;
        this.count = count;
        this.maxDamage = maxDamage;
    }

    public Item getItem() {
        return item;
    }

    public int getCount() {
        return count;
    }

    public boolean isEmpty() {
        return item == null || count <= 0;
    }

    public boolean isDamageable() {
        return maxDamage > 0;
    }

    public int getMaxDamage() {
        return maxDamage;
    }

    public Identifier getItemId() {
        return item == null ? Identifier.of("minecraft:air") : item.getId();
    }

    public boolean isShield() {
        return is("shield");
    }

    public boolean is(String path) {
        return item != null && getItemId().path().equals(path);
    }

    public boolean isItem(String path) {
        return is(path);
    }

    public String getItemName() {
        return getItemId().path();
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = Math.max(0, Math.min(maxDamage, damage));
    }

    public boolean isDamaged() {
        return damage > 0;
    }

    public int getMaxCount() {
        return 64;
    }

    public boolean isFood() {
        return is("apple") || is("golden_apple") || is("enchanted_golden_apple")
                || is("bread") || is("cooked_beef") || is("cooked_porkchop")
                || is("cooked_chicken") || is("cooked_mutton") || is("cooked_rabbit")
                || is("cooked_cod") || is("cooked_salmon") || is("baked_potato")
                || is("carrot") || is("golden_carrot") || is("melon_slice")
                || is("sweet_berries") || is("glow_berries") || is("cookie")
                || is("pumpkin_pie") || is("dried_kelp") || is("beef")
                || is("porkchop") || is("chicken") || is("mutton") || is("rabbit");
    }

    public boolean isArmor() {
        return is("leather_helmet") || is("leather_chestplate") || is("leather_leggings") || is("leather_boots")
                || is("chainmail_helmet") || is("chainmail_chestplate") || is("chainmail_leggings") || is("chainmail_boots")
                || is("iron_helmet") || is("iron_chestplate") || is("iron_leggings") || is("iron_boots")
                || is("golden_helmet") || is("golden_chestplate") || is("golden_leggings") || is("golden_boots")
                || is("diamond_helmet") || is("diamond_chestplate") || is("diamond_leggings") || is("diamond_boots")
                || is("netherite_helmet") || is("netherite_chestplate") || is("netherite_leggings") || is("netherite_boots")
                || is("turtle_helmet") || is("elytra");
    }

    public boolean isBlockItem() {
        return !isEmpty() && !isFood() && !isArmor() && !isSword() && !isTool()
                && !isBow() && !isCrossbow() && !isTrident() && !isPotion() && !isProjectile();
    }

    public boolean isThrowable() {
        return isProjectile() || is("snowball") || is("egg") || is("ender_pearl") || is("experience_bottle");
    }

    public boolean isProjectile() {
        return is("arrow") || is("spectral_arrow") || is("tipped_arrow") || is("trident")
                || is("snowball") || is("egg") || is("ender_pearl") || is("experience_bottle")
                || is("firework_rocket") || is("wind_charge");
    }

    public boolean isElytra() {
        return is("elytra");
    }

    public boolean isTotem() {
        return is("totem_of_undying");
    }

    public boolean isPotion() {
        return is("potion") || is("splash_potion") || is("lingering_potion");
    }

    public boolean isGapple() {
        return is("golden_apple") || is("enchanted_golden_apple");
    }

    public boolean isSword() {
        return is("wooden_sword") || is("stone_sword") || is("iron_sword") || is("golden_sword")
                || is("diamond_sword") || is("netherite_sword");
    }

    public boolean isPickaxe() {
        return is("wooden_pickaxe") || is("stone_pickaxe") || is("iron_pickaxe")
                || is("golden_pickaxe") || is("diamond_pickaxe") || is("netherite_pickaxe");
    }

    public boolean isAxe() {
        return is("wooden_axe") || is("stone_axe") || is("iron_axe")
                || is("golden_axe") || is("diamond_axe") || is("netherite_axe");
    }

    public boolean isShovel() {
        return is("wooden_shovel") || is("stone_shovel") || is("iron_shovel")
                || is("golden_shovel") || is("diamond_shovel") || is("netherite_shovel");
    }

    public boolean isHoe() {
        return is("wooden_hoe") || is("stone_hoe") || is("iron_hoe")
                || is("golden_hoe") || is("diamond_hoe") || is("netherite_hoe");
    }

    public boolean isTool() {
        return isPickaxe() || isAxe() || isShovel() || isHoe();
    }

    public boolean isBow() {
        return is("bow");
    }

    public boolean isCrossbow() {
        return is("crossbow");
    }

    public boolean isTrident() {
        return is("trident");
    }

    public boolean isMace() {
        return is("mace");
    }

    public boolean isSpear() {
        return is("spear") || is("wooden_spear") || is("stone_spear") || is("iron_spear")
                || is("golden_spear") || is("diamond_spear") || is("netherite_spear");
    }

    public boolean isCrystal() {
        return is("end_crystal");
    }

    public boolean isAnchor() {
        return is("respawn_anchor");
    }

    public boolean isFirework() {
        return is("firework_rocket");
    }

    public boolean isPearl() {
        return is("ender_pearl");
    }
}
