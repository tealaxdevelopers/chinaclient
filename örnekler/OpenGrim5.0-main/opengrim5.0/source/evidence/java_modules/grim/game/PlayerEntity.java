package grim.game;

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
}
