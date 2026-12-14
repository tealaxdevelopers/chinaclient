package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.render.GameOptionsOverrides;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

public class ZoomOptionsUpdater implements ClientAccess {
   private final ZoomModule zoomModule;

   public ZoomOptionsUpdater(ZoomModule zoomModule) {
      this.zoomModule = zoomModule;
   }

   @EventHandler
   private void onMinecraftRunTickEvent(MinecraftRunTickEvent event) {
      ZoomModule fovModule = this.zoomModule;
      int fov = fovModule.calculateFov();
      OptionInstance fovOption = ClientAccess.mc().options.fov();
      Integer fovValue = fov;
      GameOptionsOverrides.forceSetOptionValue(fovOption, fovValue);
      Options cameraOptions = ClientAccess.mc().options;
      ZoomModule toggleModule = this.zoomModule;
      if (toggleModule.isToggled()) {
         Setting<Boolean> smoothCameraSetting = this.zoomModule.smoothCameraSetting;
         cameraOptions.smoothCamera = smoothCameraSetting.getValue();
      }
      if (fov >= this.zoomModule.baselineFov) {
         ZoomModule currentToggleModule = this.zoomModule;
         if (!currentToggleModule.isToggled()) {
            // The scroll offset can push the computed FOV above the captured
            // baseline; unsubscribing without restoring it would leave the
            // user's FOV changed after Zoom is disabled.
            GameOptionsOverrides.forceSetOptionValue(fovOption, this.zoomModule.baselineFov);
            EventBus bus = ClientAccess.eventBus;
            bus.unsubscribe(this);
            this.zoomModule.fovUpdateActive = false;
            return;
         }
      }
      this.zoomModule.fovUpdateActive = true;
   }

}
