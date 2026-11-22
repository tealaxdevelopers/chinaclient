package dev.tealaxdev.china.client.events.bus;

public interface EventListener {
   boolean isStatic();

   Class<?> getEventType();

   int getPriority();

   void call(Object event);
}
