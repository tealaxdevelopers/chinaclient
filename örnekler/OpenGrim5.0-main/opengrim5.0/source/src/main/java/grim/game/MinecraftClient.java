package grim.game;

import java.util.HashSet;
import java.util.Set;

public final class MinecraftClient {
    private static final MinecraftClient INSTANCE = new MinecraftClient();
    private World world;
    private ClientPlayerEntity player;
    private final GameOptions options = new GameOptions();
    private Object currentScreen;
    private float tickDelta = 1.0f;
    private double attackCooldown = 1.0;
    private boolean singleplayer = true;
    private String serverAddress = "singleplayer";
    private final Set<Integer> keysDown = new HashSet<>();
    private final Set<Integer> mouseDown = new HashSet<>();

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

    public void closeScreen() {
        this.currentScreen = null;
    }

    public ClientPlayerEntity getCameraEntity() {
        return player;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public void setTickDelta(float tickDelta) {
        this.tickDelta = tickDelta;
    }

    public double getAttackCooldown() {
        return attackCooldown;
    }

    public void setAttackCooldown(double attackCooldown) {
        this.attackCooldown = Math.max(0.0, Math.min(1.0, attackCooldown));
    }

    public boolean isSingleplayer() {
        return singleplayer;
    }

    public void setSingleplayer(boolean singleplayer) {
        this.singleplayer = singleplayer;
    }

    public String getServerAddress() {
        return serverAddress;
    }

    public void setServerAddress(String serverAddress) {
        this.serverAddress = serverAddress;
    }

    public void sendChat(String message) {
        if (player != null) {
            player.sendChatMessage(message);
        }
    }

    public void sendCommand(String command) {
        if (player != null) {
            player.sendCommand(command.startsWith("/") ? command.substring(1) : command);
        }
    }

    public void setRotation(float yaw, float pitch) {
        if (player != null) {
            player.setRotation(yaw, pitch);
        }
    }

    public boolean isKeyDown(int key) {
        return keysDown.contains(key);
    }

    public void setKeyDown(int key, boolean down) {
        if (down) {
            keysDown.add(key);
        } else {
            keysDown.remove(key);
        }
    }

    public boolean isMouseDown(int button) {
        return mouseDown.contains(button);
    }

    public void setMouseDown(int button, boolean down) {
        if (down) {
            mouseDown.add(button);
        } else {
            mouseDown.remove(button);
        }
    }

    public void sendPacket(Object packet) {
        
        
    }
}
