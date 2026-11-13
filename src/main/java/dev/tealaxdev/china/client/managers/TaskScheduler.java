/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.thread.BlockableEventLoop;

public final class TaskScheduler implements ClientAccess {
   private final ClientThreadTaskQueue rotationTasks = new ClientThreadTaskQueue();
   private final ClientThreadTaskQueue runTickTasks = new ClientThreadTaskQueue();

   public TaskScheduler() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   public void scheduleRotationTask(Runnable task, int delay) {
      this.rotationTasks.enqueue(task, delay);
   }

   public void scheduleRunTickTask(Runnable task) {
      this.runTickTasks.enqueue(task, 1);
   }

   @EventHandler(priority = -100)
   private void onRotationEvent(RotationRequestEvent event) {
      this.rotationTasks.run();
   }

   @EventHandler(priority = -100)
   private void onMinecraftRunTickEvent(MinecraftRunTickEvent event) {
      this.runTickTasks.run();
   }

   public void scheduleScreenChange(Screen screen) {
      this.scheduleRunTickTask(() -> {
         ClientAccess.cnclientMinecraft.setScreen(screen);
      });
   }

   private static final class ClientThreadTaskQueue {
      private final List<CountdownTask> activeTasks = Collections.synchronizedList(new ArrayList<>());
      private final Queue<CountdownTask> pendingTasks = new ArrayDeque<>();

      private void run() {
         synchronized (this.activeTasks) {
            while (!this.pendingTasks.isEmpty()) {
               this.activeTasks.add(this.pendingTasks.poll());
            }

            this.activeTasks.removeIf(CountdownTask::runIfReady);
         }
      }

      private void enqueue(CountdownTask task) {
         synchronized (this.activeTasks) {
            this.pendingTasks.add(task);
         }
      }

      private void enqueue(Runnable task, int delay) {
         Minecraft minecraft = Minecraft.getInstance();
         CountdownTask countdownTask = new CountdownTask(task, delay);
         if (minecraft.isSameThread()) {
            this.enqueue(countdownTask);
         } else {
            ((BlockableEventLoop<Runnable>)minecraft).executeIfPossible(() -> this.enqueue(countdownTask));
         }
      }
   }

   private static final class CountdownTask {
      private final Runnable task;
      private int remainingPasses;

      private CountdownTask(Runnable task, int remainingPasses) {
         this.task = task;
         this.remainingPasses = remainingPasses;
      }

      private boolean runIfReady() {
         if (this.remainingPasses-- <= 0) {
            try {
               this.task.run();
            } catch (Throwable failure) {
               // A throwing task must still be removed, otherwise removeIf
               // aborts and every later task in the queue is starved.
               ClientAccess.logger.error("Scheduled task failed", failure);
            }
            return true;
         }
         return false;
      }
   }
}
