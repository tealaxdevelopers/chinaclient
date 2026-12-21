package dev.tealaxdev.china.client.events.bus;

import dev.tealaxdev.china.client.events.EventHandler;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EventBus implements EventDispatcher {
   private static final Logger LOGGER = LoggerFactory.getLogger(EventBus.class);
   private static final long FAILURE_LOG_WINDOW_MILLIS = 30_000L;
   private static final int FAILURE_LOG_STATE_LIMIT = 256;

   // Repeated packet-driven failures used to emit one full stack trace per
   // packet. Keyed failures are logged in full once per window and throttled
   // in between; nothing is swallowed silently.
   private final Map<String, FailureLogState> failureLogStates = new ConcurrentHashMap<>();

   // Cache entry and registration change together under this lock, so a
   // concurrent subscribe cannot resurrect an entry that unsubscribe just
   // removed. Dispatch never takes it.
   private final Object subscriptionLock = new Object();
   private final Map<Object, List<EventListener>> instanceListenerCache = new IdentityHashMap<>();
   private final Map<Class<?>, List<EventListener>> staticListenerCache = new ConcurrentHashMap<>();
   private final Map<Class<?>, CopyOnWriteArrayList<EventListener>> listenersByEventClass = new ConcurrentHashMap<>();

   @Override
   public void subscribe(Object subscriber) {
      synchronized (this.subscriptionLock) {
         List<EventListener> listeners = this.instanceListenerCache.computeIfAbsent(
            subscriber, ignored -> this.collectListeners(subscriber.getClass(), subscriber)
         );
         this.subscribeListeners(listeners);
      }
   }

   @Override
   public void unsubscribe(Object subscriber) {
      // Remove the cache entry first: rebuilding the listeners (reflection
      // plus method handle binding) just to discard them for an object that
      // was never subscribed is wasted work, and unregistering before the
      // removal leaves a window where a concurrent subscribe re-adds it.
      synchronized (this.subscriptionLock) {
         List<EventListener> listeners = this.instanceListenerCache.remove(subscriber);
         if (listeners != null) {
            this.unsubscribeListeners(listeners);
         }
      }
   }

   @Override
   public void subscribeStatic(Class<?> listenerClass) {
      synchronized (this.subscriptionLock) {
         List<EventListener> listeners = this.staticListenerCache.computeIfAbsent(
            listenerClass, type -> this.collectListeners(type, null)
         );
         this.subscribeListeners(listeners);
      }
   }

   @Override
   public void unsubscribeStatic(Class<?> listenerClass) {
      synchronized (this.subscriptionLock) {
         List<EventListener> listeners = this.staticListenerCache.remove(listenerClass);
         if (listeners != null) {
            this.unsubscribeListeners(listeners);
         }
      }
   }

   private List<EventListener> collectListeners(Class<?> listenerClass, Object subscriber) {
      List<EventListener> listeners = new ArrayList<>();
      // An overridden handler must be registered once (the most derived one);
      // otherwise the virtual call would run the override once per class level.
      java.util.Set<String> seenInstanceHandlers = new java.util.HashSet<>();
      for (Class<?> type = listenerClass; type != null; type = type.getSuperclass()) {
         for (Method method : type.getDeclaredMethods()) {
            if (method.isAnnotationPresent(EventHandler.class)
               && method.getReturnType() == void.class
               && method.getParameterCount() == 1
               && !method.getParameterTypes()[0].isPrimitive()) {
               boolean isStaticHandler = java.lang.reflect.Modifier.isStatic(method.getModifiers());
               // A static subscription has no receiver (binding an instance
               // handler to null would throw), and an instance subscription
               // never registers static handlers: each cache collects only its
               // own kind, so no handler is bound twice.
               if (isStaticHandler != (subscriber == null)) {
                  continue;
               }
               if (!isStaticHandler && !java.lang.reflect.Modifier.isPrivate(method.getModifiers())
                  && !seenInstanceHandlers.add(method.getName() + "#" + method.getParameterTypes()[0].getName())) {
                  continue;
               }
               listeners.add(new MethodEventListener(type, subscriber, method));
            }
         }
      }
      return List.copyOf(listeners);
   }

   private void subscribeListeners(List<EventListener> listeners) {
      for (EventListener listener : listeners) {
         this.subscribeListener(listener);
      }
   }

   private void unsubscribeListeners(List<EventListener> listeners) {
      for (EventListener listener : listeners) {
         this.unsubscribeListener(listener);
      }
   }

   @Override
   public void subscribeListener(EventListener listener) {
      CopyOnWriteArrayList<EventListener> listeners = this.listenersByEventClass.computeIfAbsent(
         listener.getEventType(), ignored -> new CopyOnWriteArrayList<>()
      );
      synchronized (listeners) {
         // A module may subscribe in its constructor and again from enable();
         // the cached listener instances are identical, so keep a single copy.
         if (listeners.contains(listener)) {
            return;
         }
         int insertionIndex = 0;
         while (insertionIndex < listeners.size()
            && listener.getPriority() <= listeners.get(insertionIndex).getPriority()) {
            insertionIndex++;
         }
         listeners.add(insertionIndex, listener);
      }
   }

   @Override
   public void unsubscribeListener(EventListener listener) {
      List<EventListener> listeners = this.listenersByEventClass.get(listener.getEventType());
      if (listeners != null) {
         // subscribeListener computes an insertion index under this same lock;
         // matching it here prevents a concurrent remove from invalidating that index.
         synchronized (listeners) {
            listeners.remove(listener);
         }
      }
   }

   @Override
   public Object post(Object event) {
      List<EventListener> listeners = this.listenersByEventClass.get(event.getClass());
      if (listeners != null) {
         for (EventListener listener : listeners) {
            this.dispatch(listener, event);
         }
      }
      return event;
   }

   /**
    * A single failing listener must never abort the whole event: render and tick
    * events fan out to every module, so an exception here would otherwise take
    * the game down with it. JVM/Linker level errors are the exception: those
    * are rethrown instead of being hidden. Repeated identical failures are
    * throttled in the log, but always remain visible at DEBUG level.
    */
   // ThreadDeath is deprecated for removal, but it must still be rethrown
   // instead of being logged and swallowed like an ordinary listener failure.
   @SuppressWarnings("removal")
   private void dispatch(EventListener listener, Object event) {
      try {
         // shouldInvoke shares the isolation: a filter that throws must not
         // take the event down either.
         if (listener.shouldInvoke(event)) {
            listener.call(event);
         }
      } catch (Throwable failure) {
         if (failure instanceof VirtualMachineError
            || failure instanceof ThreadDeath
            || failure instanceof LinkageError) {
            LOGGER.error("Fatal failure in event listener {} while handling {}", listener, event.getClass().getName(), failure);
            throw failure;
         }
         this.logListenerFailure(listener, event, failure);
      }
   }

   private void logListenerFailure(EventListener listener, Object event, Throwable failure) {
      StackTraceElement[] trace = failure.getStackTrace();
      String origin = trace.length > 0 ? trace[0].toString() : "<no stack>";
      String key = System.identityHashCode(listener) + "|"
         + event.getClass().getName() + "|"
         + failure.getClass().getName() + "|" + origin;
      long now = System.currentTimeMillis();
      if (this.failureLogStates.size() >= FAILURE_LOG_STATE_LIMIT) {
         this.pruneFailureLogStates(now);
      }
      FailureLogState state = this.failureLogStates.computeIfAbsent(key, ignored -> new FailureLogState());
      FailureLogDecision decision = state.record(now);
      if (decision.logFull()) {
         if (decision.suppressed() == 0L) {
            LOGGER.error("Event listener {} failed while handling {}", listener, event.getClass().getName(), failure);
         } else {
            LOGGER.warn(
               "Event listener {} failed {} more times while handling {} (latest failure below)",
               listener, decision.suppressed(), event.getClass().getName(), failure
            );
         }
      } else if (LOGGER.isDebugEnabled()) {
         LOGGER.debug(
            "Event listener {} failed while handling {}: {}",
            listener, event.getClass().getName(), failure.toString()
         );
      }
   }

   /**
    * Failure keys are effectively unique per listener, event and origin, so
    * the throttle map must not grow forever. Entries silent for a whole log
    * window are dropped; they only affect log throttling, never behaviour.
    */
   private void pruneFailureLogStates(long now) {
      long cutoff = now - FAILURE_LOG_WINDOW_MILLIS;
      this.failureLogStates.entrySet().removeIf(entry -> entry.getValue().isStaleSince(cutoff));
   }

   private record FailureLogDecision(boolean logFull, long suppressed) {
   }

   private static final class FailureLogState {
      private long lastLogMillis;
      private long suppressed;

      synchronized FailureLogDecision record(long now) {
         if (this.lastLogMillis == 0L
            || now - this.lastLogMillis >= FAILURE_LOG_WINDOW_MILLIS) {
            long count = this.suppressed;
            this.suppressed = 0L;
            this.lastLogMillis = now;
            return new FailureLogDecision(true, count);
         }
         this.suppressed++;
         return new FailureLogDecision(false, this.suppressed);
      }

      synchronized boolean isStaleSince(long cutoffMillis) {
         return this.lastLogMillis < cutoffMillis;
      }
   }
}
