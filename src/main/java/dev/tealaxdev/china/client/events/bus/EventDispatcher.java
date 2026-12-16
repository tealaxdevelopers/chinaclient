package dev.tealaxdev.china.client.events.bus;

public interface EventDispatcher {
   void subscribe(Object subscriber);

   void unsubscribeStatic(Class<?> listenerClass);

   void unsubscribe(Object subscriber);

   void subscribeListener(EventListener listener);

   void unsubscribeListener(EventListener listener);

   /**
    * Delivers the event to every listener registered for its exact runtime
    * class, in priority order (highest first).
    *
    * <p>Dispatch is a full fan-out: cancelling a {@link
    * dev.tealaxdev.china.client.events.CancellableEvent} does not stop the
    * remaining listeners. Lower-priority listeners rely on observing the
    * cancelled state (guards and last-run trackers), and the caller checks
    * {@code isCancelled()} after the post to decide whether vanilla logic
    * runs. A failing listener is isolated and logged; it never aborts the
    * event for the others.
    *
    * @return the same event instance, for convenient chaining
    */
   Object post(Object event);

   void subscribeStatic(Class<?> listenerClass);
}
