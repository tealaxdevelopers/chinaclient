package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.ClientAccess;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.util.Mth;

public final class FrameTiming implements ClientAccess {
   private static final long NANOS_PER_SECOND = 1000000000L;
   private final Deque<Long> frameExpirationsNanos = new ArrayDeque<>();
   private long lastFrameTimeNanos;
   private long lastFrameRate;
   private int framesPerSecond;

   public int getFramesPerSecond() {
      return this.framesPerSecond;
   }

   public float getFrameFactor(float rateScale) {
      return Mth.clamp(1.0F / ((float)this.lastFrameRate * rateScale), 0.0F, 1.0F);
   }

   public void recordFrame() {
      long sampledTimeNanos = System.nanoTime();
      Deque<Long> expirationQueue = this.frameExpirationsNanos;

      long expirationNanos = sampledTimeNanos + NANOS_PER_SECOND;
      expirationQueue.add(expirationNanos);

      while (!this.frameExpirationsNanos.isEmpty()) {
         Long headExpirationNanos = this.frameExpirationsNanos.peekFirst();
         if (sampledTimeNanos <= headExpirationNanos) {
            break;
         }

         this.frameExpirationsNanos.remove();
      }

      this.framesPerSecond = this.frameExpirationsNanos.size();

      long frameDeltaNanos = sampledTimeNanos - this.lastFrameTimeNanos;
      // nanoTime can return the same value twice on coarse-resolution timers;
      // dividing by zero here threw on the render/tick thread and left the
      // frame rate stuck at its last value.
      if (frameDeltaNanos > 0L) {
         this.lastFrameRate = NANOS_PER_SECOND / frameDeltaNanos;
      }
      this.lastFrameTimeNanos = sampledTimeNanos;
   }

   public FrameTiming() {
      this.lastFrameTimeNanos = System.nanoTime();
   }

}
