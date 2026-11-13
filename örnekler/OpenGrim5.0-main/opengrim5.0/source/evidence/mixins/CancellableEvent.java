 











package grim.mixins;

public final class CancellableEvent {
    private final boolean cancellable;
    private boolean cancelled;
    private Object returnValue;
    private boolean returnValueSet;

    public CancellableEvent(boolean cancellable) {
        this.cancellable = cancellable;
    }

    public CancellableEvent(boolean cancellable, Object returnValue) {
        this.cancellable = cancellable;
        this.returnValue = returnValue;
        this.returnValueSet = true;
    }

    public boolean isCancellable() {
        return this.cancellable;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        if (cancelled && !this.cancellable) {
            throw new IllegalArgumentException("Cannot cancel a non-cancellable callback");
        }
        this.cancelled = cancelled;
    }

    public Object getReturnValue() {
        if (!this.returnValueSet) {
            throw new IllegalStateException("Return value not set");
        }
        return this.returnValue;
    }

    public <T> T getResult() {
        return (T) this.getReturnValue();
    }

    public void setReturnValue(Object returnValue) {
        this.setCancelled(true);
        this.returnValue = returnValue;
        this.returnValueSet = true;
    }

    public void cancel() {
        this.setCancelled(true);
    }
}
