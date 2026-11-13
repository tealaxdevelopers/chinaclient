package grim.game;

public class LivingEntity extends Entity {
    private float health = 20.0f;
    private float maxHealth = 20.0f;
    private float absorption;
    private boolean usingItem;
    private int hurtTime;

    public LivingEntity(int id, String name) {
        super(id, name);
    }

    @Override
    public boolean isLiving() {
        return true;
    }

    public float getHealth() {
        return health;
    }

    public void setHealth(float health) {
        this.health = health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(float maxHealth) {
        this.maxHealth = maxHealth;
    }

    public float getAbsorption() {
        return absorption;
    }

    public void setAbsorption(float absorption) {
        this.absorption = absorption;
    }

    public boolean isUsingItem() {
        return usingItem;
    }

    public void setUsingItem(boolean usingItem) {
        this.usingItem = usingItem;
    }

    public float getHealthPercentage() {
        return maxHealth <= 0 ? 0 : health / maxHealth;
    }

    public int getHurtTime() {
        return hurtTime;
    }

    public void setHurtTime(int hurtTime) {
        this.hurtTime = Math.max(0, hurtTime);
    }
}
