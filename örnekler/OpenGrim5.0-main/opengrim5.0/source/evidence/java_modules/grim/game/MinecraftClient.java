package grim.game;

public final class MinecraftClient {
    private static final MinecraftClient INSTANCE = new MinecraftClient();
    private World world;
    private ClientPlayerEntity player;
    private final GameOptions options = new GameOptions();
    private Object currentScreen;

    public static MinecraftClient getInstance() {
        return INSTANCE;
    }

    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public ClientPlayerEntity getPlayer() {
        return player;
    }

    public void setPlayer(ClientPlayerEntity player) {
        this.player = player;
    }

    public GameOptions getOptions() {
        return options;
    }

    public Object getCurrentScreen() {
        return currentScreen;
    }

    public void setCurrentScreen(Object currentScreen) {
        this.currentScreen = currentScreen;
    }
}
