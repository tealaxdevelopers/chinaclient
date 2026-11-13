package grim.event;

public class PacketEvent {
    public enum Direction {
        INCOMING,
        OUTGOING
    }

    private final Direction direction;
    private final Object packet;
    private boolean cancelled;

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

    public String getPacketName() {
        return packet == null ? "unknown" : packet.getClass().getSimpleName();
    }

    public boolean isIncoming() {
        return direction == Direction.INCOMING;
    }

    public boolean isOutgoing() {
        return direction == Direction.OUTGOING;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
