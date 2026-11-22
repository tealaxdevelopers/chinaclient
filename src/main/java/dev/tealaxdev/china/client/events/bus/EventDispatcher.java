package dev.tealaxdev.china.client.events.bus;

public interface EventDispatcher {
   void subscribe(Object subscriber);

   void unsubscribeStatic(Class<?> listenerClass);

   void unsubscribe(Object subscriber);

   void subscribeListener(EventListener listener);

   void unsubscribeListener(EventListener listener);

   Object post(Object event);

   void subscribeStatic(Class<?> listenerClass);
}
