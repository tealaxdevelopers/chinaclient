package dev.tealaxdev.china.client.utils;

import dev.tealaxdev.china.client.utils.FrameTiming;
import dev.tealaxdev.china.client.ClientContext;

import java.util.function.Supplier;

public class InterpolatedFloat {
   public float currentValue;
   public float targetValue;
   public float previousValue;
   protected boolean easingEnabled;
   protected Supplier speedSupplier;

   public float getValue() {
      return this.currentValue;
   }

   public void setTarget(float value) {
      // The guard used to look at currentValue only. Mid-animation currentValue
      // can equal the new value while targetValue still holds an older target;
      // the call was then dropped and the animation kept drifting to the stale
      // target. Update whenever either differs.
      if (this.currentValue != value || this.targetValue != value) {
         this.previousValue = this.currentValue;
         this.currentValue = value;
         this.targetValue = value;
      }
   }

   public InterpolatedFloat(float speed, boolean easingEnabled) {
      this.speedSupplier = () -> speed;
      this.easingEnabled = easingEnabled;
   }

   public InterpolatedFloat(Supplier speedSupplier, boolean easingEnabled) {
      this.speedSupplier = speedSupplier;
      this.easingEnabled = easingEnabled;
   }

   public InterpolatedFloat(float speed) {
      this(speed, true);
   }

   public float updateAndGet() {
      FrameTiming frameTiming = ClientContext.frameTiming;
      float frameArgument = 0.5F;

      float frameFactor = frameTiming.getFrameFactor(frameArgument);
      Float speedValue = (Float)this.speedSupplier.get();
      float interpolationFactor = frameFactor * speedValue;

      if (this.easingEnabled) {
         float factorOffset = interpolationFactor - 1.0F;
         interpolationFactor = (float)(1.0D - (double)factorOffset * Math.pow(factorOffset, 3.0D));
      }

      // Lerp from the last animated value toward the target, then remember the
      // result. Callers that re-assert the target every frame (setTarget then
      // updateAndGet) behave exactly as before, while a one-shot setTarget()
      // now keeps converging instead of decaying back to the value it started
      // from (previousValue was never refreshed, so the old formula
      // interpolated target -> start and the animation collapsed).
      this.currentValue = this.previousValue + (this.targetValue - this.previousValue) * interpolationFactor;
      this.previousValue = this.currentValue;
      boolean shouldSnap = this.currentValue == this.targetValue;
      if (!shouldSnap) {
         float remainingDifference = this.targetValue - this.currentValue;
         // 0.01 like ClampedInterpolatedFloat (and the reference client): a 0.5
         // epsilon snapped every 0..1 progress animation at its midpoint.
         shouldSnap = Math.abs(remainingDifference) < 0.01F;
      }
      if (shouldSnap) {
         float snapValue = this.targetValue;
         this.setValue(snapValue);
      }

      int frameLimit = ClientContext.frameTiming.getFramesPerSecond();

      if (frameLimit <= 15) {
         // Snap both ends of the lerp: leaving previousValue stale makes the
         // first normal frame afterwards animate backwards from the old value.
         this.currentValue = this.targetValue;
         this.previousValue = this.targetValue;
      }
      return this.currentValue;
   }

   public void setValue(float value) {
      // Same guard as setTarget(): currentValue can already equal the new
      // value while targetValue still points at an older target, and the
      // animation would keep drifting there after the snap.
      if (this.currentValue != value || this.targetValue != value) {
         this.previousValue = value;
         this.currentValue = value;
         this.targetValue = value;
      }
   }

   public void setEasingEnabled(boolean easingEnabled) {
      this.easingEnabled = easingEnabled;
   }

   public void setSpeedSupplier(Supplier speedSupplier) {
      this.speedSupplier = speedSupplier;
   }

   public Supplier getSpeedSupplier() {
      return this.speedSupplier;
   }

}
