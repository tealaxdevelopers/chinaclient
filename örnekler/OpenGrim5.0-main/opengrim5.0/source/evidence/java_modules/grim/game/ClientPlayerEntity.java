package grim.game;

public class ClientPlayerEntity extends PlayerEntity {
    public ClientPlayerEntity(int id, String name) {
        super(id, name);
    }

    public void sendCommand(String command) {
    }

    public void sendChatMessage(String message) {
    }
}
