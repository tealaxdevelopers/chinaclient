package grim.event;

public class ChatEvent {
    private final String message;
    private boolean cancelled;

    public ChatEvent(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String getText() {
        return message;
    }

    public boolean isCommand() {
        return message != null && message.startsWith("/");
    }

    public String getCommand() {
        return isCommand() ? message.substring(1) : message;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
