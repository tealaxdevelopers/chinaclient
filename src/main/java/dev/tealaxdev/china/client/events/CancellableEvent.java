package dev.tealaxdev.china.client.events;

public class CancellableEvent {
   private boolean cancelled;

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   public void resetCancellation() {
      this.setCancelled(false);
   }

   public void cancel() {
      this.setCancelled(true);
   }
}
