package dev.tealaxdev.china.client.events;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventHandler {
   int priority() default 0;

   /**
    * When true, the handler is skipped for cancellable events that another
    * listener already cancelled. Defaults to false: every handler keeps
    * receiving every event unless it explicitly opts out.
    */
   boolean ignoreCancelled() default false;
}
