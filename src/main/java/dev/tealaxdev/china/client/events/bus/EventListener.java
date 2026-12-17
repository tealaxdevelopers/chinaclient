package dev.tealaxdev.china.client.events.bus;

public interface EventListener {
   boolean isStatic();

   Class<?> getEventType();

   int getPriority();

   /**
    * Whether this listener wants the given event. Checked by the bus before
    * {@link #call(Object)}; a handler that opted into ignoreCancelled is
    * filtered here once the event is already cancelled.
    */
   default boolean shouldInvoke(Object event) {
      return true;
   }

   void call(Object event);
}
