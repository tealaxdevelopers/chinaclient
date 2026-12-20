package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.CameraSetupEvent;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;

import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class HeavenModule extends Module {
   private long deathTimeMillis;

   @EventHandler
   private void onCameraSetupEvent(CameraSetupEvent event) {
      if (!(ClientAccess.mc().screen instanceof DeathScreen)) {
         return;
      }
      long elapsedSinceDeath = System.currentTimeMillis() - this.deathTimeMillis;

      float clampedElapsed = (float)Mth.clamp(elapsedSinceDeath, 0L, 10000L);

      float riseProgress = clampedElapsed / 10000.0F;
      Vec3 capturedPosition = event.getPosition();

      double riseOffset = riseProgress * 400.0F;
      Vec3 position = capturedPosition.add(0.0D, riseOffset, 0.0D);
      Axis yAxis = Axis.Y;
      double capturedY = position.y;

      // Cap the rise relative to where the camera started: clamping the
      // absolute Y to 400 teleported the camera DOWN when dying above y=400.
      double heightLimit = 400.0D;
      double clampedY = Math.min(capturedY, capturedPosition.y + heightLimit);
      position = position.with(yAxis, clampedY);
      event.setPosition(position);
      event.cancel();
   }

   @EventHandler
   private void onScreenChange(ScreenChangeEvent.AfterInit event) {
      if (event.getNewScreen() instanceof DeathScreen) {
         this.deathTimeMillis = System.currentTimeMillis();
      }
   }

   @Override
   public void onEnable() {
      // Enabled while the death screen is already open: without a fresh
      // timestamp the camera would use a stale (often zero) death time and snap
      // straight to the maximum rise.
      if (ClientAccess.mc().screen instanceof DeathScreen) {
         this.deathTimeMillis = System.currentTimeMillis();
      }
   }

   public HeavenModule() {
      super("Heaven", "Brings you to heaven after you die.", ModuleCategory.RENDER, new String[0]);
   }

}
