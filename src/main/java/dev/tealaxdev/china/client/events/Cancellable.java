package dev.tealaxdev.china.client.events;

public interface Cancellable {
   boolean isCancelled();

   default void cancel() {
      this.setCancelled(true);
   }

   void setCancelled(boolean cancelled);
}
