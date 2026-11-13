package grim.game;

import grim.render.Vec3d;

public class PlayerEntity extends LivingEntity {
    private int ping;
    private boolean friend;
    private boolean bot;
    private boolean teammate;
    private boolean sprinting;
    private String gameMode = "survival";
    private String teamName = "";
    private int teamColor = -1;
    private final ItemStack[] armor = new ItemStack[4];
    private final PlayerInventory inventory = new PlayerInventory();
    private ItemStack mainHand = ItemStack.EMPTY;
    private ItemStack offHand = ItemStack.EMPTY;
    private int foodLevel = 20;
    private int hurtTime;
    private double fallDistance;
    private boolean inWater;
    private boolean inLava;
    private boolean fallFlying;
    private boolean swinging;
    private int useTicks;

    public PlayerEntity(int id, String name) {
        super(id, name);
        for (int i = 0; i < armor.length; i++) {
            armor[i] = ItemStack.EMPTY;
        }
    }

    @Override
    public boolean isPlayer() {
        return true;
    }

    public int getPing() {
        return ping;
    }

    public void setPing(int ping) {
        this.ping = ping;
    }

    public boolean isFriend() {
        return friend;
    }

    public void setFriend(boolean friend) {
        this.friend = friend;
    }

    public boolean isBot() {
        return bot;
    }

    public void setBot(boolean bot) {
        this.bot = bot;
    }

    public boolean isTeammate() {
        return teammate;
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public void setTeammate(boolean teammate) {
        this.teammate = teammate;
    }

    public String getGameMode() {
        return gameMode;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public int getTeamColor() {
        return teamColor;
    }

    public void setTeamColor(int teamColor) {
        this.teamColor = teamColor;
    }

    public ItemStack[] getArmorItems() {
        return armor;
    }

    public ItemStack[] getArmor() {
        return armor;
    }

    public PlayerInventory getInventory() {
        return inventory;
    }

    public ItemStack getMainHandStack() {
        return mainHand;
    }

    public void setMainHandStack(ItemStack mainHand) {
        this.mainHand = mainHand;
    }

    public ItemStack getOffHandStack() {
        return offHand;
    }

    public void setOffHandStack(ItemStack offHand) {
        this.offHand = offHand;
    }

    public ItemStack getHeldItem() {
        return mainHand;
    }

    public ItemStack getActiveItem() {
        return isUsingItem() ? mainHand : ItemStack.EMPTY;
    }

    public boolean isShielded() {
        return isUsingItem() && (mainHand.isShield() || offHand.isShield());
    }

    public boolean isBlocking() {
        return isShielded();
    }

    public int getFoodLevel() {
        return foodLevel;
    }

    public void setFoodLevel(int foodLevel) {
        this.foodLevel = Math.max(0, Math.min(20, foodLevel));
    }

    public int getHurtTime() {
        return hurtTime;
    }

    public void setHurtTime(int hurtTime) {
        this.hurtTime = Math.max(0, hurtTime);
    }

    public double getFallDistance() {
        return fallDistance;
    }

    public void setFallDistance(double fallDistance) {
        this.fallDistance = fallDistance;
    }

    public boolean isInWater() {
        return inWater;
    }

    public void setInWater(boolean inWater) {
        this.inWater = inWater;
    }

    public boolean isInLava() {
        return inLava;
    }

    public void setInLava(boolean inLava) {
        this.inLava = inLava;
    }

    public Vec3d getMotion() {
        return getVelocity();
    }

    public void setMotion(Vec3d motion) {
        setVelocity(motion);
    }

    public double getSpeed() {
        Vec3d velocity = getVelocity();
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }

    public void setRotation(float yaw, float pitch) {
        setYaw(yaw);
        setPitch(pitch);
    }

    public int getSelectedSlot() {
        return inventory.getSelectedSlot();
    }

    public void setSelectedSlot(int slot) {
        inventory.setSelectedSlot(slot);
    }

    public int getArmorValue() {
        int total = 0;
        for (ItemStack stack : armor) {
            if (!stack.isEmpty()) {
                total += stack.isArmor() ? 4 : 1;
            }
        }
        return Math.min(20, total);
    }

    public boolean isHolding(String itemPath) {
        return mainHand != null && mainHand.is(itemPath);
    }

    public double getAttackCooldown() {
        return MinecraftClient.getInstance().getAttackCooldown();
    }

    public boolean isFallFlying() {
        return fallFlying;
    }

    public void setFallFlying(boolean fallFlying) {
        this.fallFlying = fallFlying;
    }

    public boolean isSwinging() {
        return swinging;
    }

    public void setSwinging(boolean swinging) {
        this.swinging = swinging;
    }

    public float getSwingProgress(float tickDelta) {
        return 0.0f;
    }

    public int getTicksUsingItem() {
        return isUsingItem() ? useTicks : 0;
    }

    public void startUsingItem() {
        setUsingItem(true);
        useTicks = 0;
    }

    public void stopUsingItem() {
        setUsingItem(false);
        useTicks = 0;
    }

    public void tickItemUse() {
        if (isUsingItem()) {
            useTicks++;
        }
    }
}
