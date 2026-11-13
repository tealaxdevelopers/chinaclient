package grim.event;

public class PacketEvent {
    public enum Direction {
        INCOMING,
        OUTGOING
    }

    private final Direction direction;
    private final Object packet;

    public PacketEvent(Direction direction, Object packet) {
        this.direction = direction;
        this.packet = packet;
    }

    public Direction getDirection() {
        return direction;
    }

    public Object getPacket() {
        return packet;
    }
}
