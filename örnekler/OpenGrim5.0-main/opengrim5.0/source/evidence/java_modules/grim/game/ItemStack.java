package grim.game;

public final class ItemStack {
    public static final ItemStack EMPTY = new ItemStack(null, 0, 0);

    private final Item item;
    private final int count;
    private final int maxDamage;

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
        return item != null && item.getId().path().equals("shield");
    }
}
