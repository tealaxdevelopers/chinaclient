package dev.tealaxdev.china.client.modules.render;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
//#endif
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.events.MouseHandlerOnScrollEvent;
import dev.tealaxdev.china.client.utils.InterpolatedFloat;
import dev.tealaxdev.china.client.utils.movement.EntityMotionAccess;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.GameOptionsOverrides;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.joml.Vector2f;

public class FreeLookModule extends Module {

//#if MC_1_21_11
   private static FreecamModule freecamModule = (FreecamModule)ClientContext.getModule(FreecamModule.class);
//#else
   private static FreecamModule freecamModule;
//#endif
   private final InterpolatedFloat cameraDistanceAnimation;
   private final Vector2f cameraRotation;
   private CameraType cameraType;
   private float cameraDistance;
   public final Setting<Boolean> scrollSetting;

   @Override
   public void onEnable() {
      if (this.isWorldUnavailable()) {
         this.disable();
         return;
      }

      this.cameraDistance = 1e+02F;
      this.cameraDistanceAnimation.setValue(0.0F);
      Options options = ClientAccess.mc().options;
      CameraType selectedCameraType;
      if (options.getCameraType() == CameraType.FIRST_PERSON) {
         selectedCameraType = CameraType.THIRD_PERSON_BACK;
      } else {
         selectedCameraType = ClientAccess.mc().options.getCameraType();
      }
      this.cameraType = selectedCameraType;
      GameOptionsOverrides.registerCameraOverride(this);
      Vector2f rotation = this.cameraRotation;
      float yaw = ClientAccess.mc().player.getYRot();
      float pitch = ClientAccess.mc().player.getXRot();
      rotation.set(yaw, pitch);
      if (ClientAccess.mc().player instanceof EntityMotionAccess cameraPlayer) {
         float cameraYaw = this.cameraRotation.x;
         cameraPlayer.setCameraYaw(cameraYaw);
         float cameraPitch = this.cameraRotation.y;
         cameraPlayer.setCameraPitch(cameraPitch);
      }
   }

   @Override
   public void onDisable() {
      GameOptionsOverrides.unregisterCameraOverride(this);
//#if MC_1_21_11
//#else
      // Do not restore a stale third-person type: it leaves the local body
      // visible right after FreeLook is disabled. Only touch the option when
      // FreeLook actually activated: a title-screen toggle calls disable()
      // from onEnable and must not reset the user's camera type.
      if (this.cameraType != null) {
         ClientAccess.mc().options.setCameraType(CameraType.FIRST_PERSON);
         this.cameraType = null;
      }
//#endif
      LocalPlayer yawPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
      if (yawPlayer == null) {
         return;
      }
//#else
      if (yawPlayer == null) {
         return;
      }
//#endif
      Vector2f yawRotation = this.cameraRotation;
      float yaw = yawRotation.x();
      yawPlayer.setYRot(yaw);
      LocalPlayer previousYawBobPlayer = ClientAccess.mc().player;
      LocalPlayer yawBobPlayer = ClientAccess.mc().player;
      LocalPlayer previousYawPlayer = ClientAccess.mc().player;
      Vector2f previousYawRotation = this.cameraRotation;
      previousYawBobPlayer.yBobO = yawBobPlayer.yBob = previousYawPlayer.yRotO = previousYawRotation.x();
      LocalPlayer pitchPlayer = ClientAccess.mc().player;
      Vector2f pitchRotation = this.cameraRotation;
      float pitch = pitchRotation.y();
      pitchPlayer.setXRot(pitch);
      LocalPlayer previousPitchBobPlayer = ClientAccess.mc().player;
      LocalPlayer pitchBobPlayer = ClientAccess.mc().player;
      LocalPlayer previousPitchPlayer = ClientAccess.mc().player;
      Vector2f previousPitchRotation = this.cameraRotation;
      previousPitchBobPlayer.xBobO = pitchBobPlayer.xBob = previousPitchPlayer.xRotO = previousPitchRotation.y();
      Camera camera = ClientAccess.mc().gameRenderer.getMainCamera();
      ClientLevel level = ClientAccess.mc().level;
      LocalPlayer cameraPlayer = ClientAccess.mc().player;
//#if MC_1_21_11
      camera.setup(level, cameraPlayer, false, false, 1.0F);
//#else
      // 26.1.2 removed Camera.setup; the equivalent is entity + update(DeltaTracker).
      // The player rotation/bob fields were just overwritten above, so the update pass
      // picks them up exactly like the old setup(..., 1.0F) did.
      camera.setEntity(cameraPlayer);
      camera.update(ClientAccess.mc().getDeltaTracker());
//#endif
   }

   public float getCameraDistanceOffset() {
      float offset = this.cameraDistanceAnimation.getValue();
      return offset / 1e+01F;
   }

   public boolean isScrollEnabled() {
      return this.isToggled() && this.scrollSetting.getValue();
   }

   @EventHandler(priority = -200)
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      FreecamModule freecam = freecamModule;
      if (freecam != null && freecam.isToggled()) {
         return;
      }
      LocalPlayer rotationPlayer = ClientAccess.mc().player;
      if (rotationPlayer instanceof EntityMotionAccess rotationAccess) {
         // The live camera rotation is stored on the entity while freelooking;
         // cameraRotation is read by the pick override and restored on disable,
         // so it must follow the camera instead of staying at its enable-time
         // value.
         Vector2f rotation = this.cameraRotation;
         rotation.set(rotationAccess.getCameraYaw(), rotationAccess.getCameraPitch());
      }
      Options options = ClientAccess.mc().options;
      CameraType selectedCameraType = this.cameraType;
      options.setCameraType(selectedCameraType);
      Minecraft minecraft = ClientAccess.mc();
      LocalPlayer pickPlayer = ClientAccess.mc().player;
      double range = ClientAccess.mc().player.blockInteractionRange();
      float partialTick = RenderUtils.getPartialTick();
      minecraft.hitResult = pickPlayer.pick(range, partialTick, false);
   }

   @EventHandler
   private void onMouseHandlerOnScrollEvent(MouseHandlerOnScrollEvent event) {
      Boolean enabled = this.scrollSetting.getValue();
      if (enabled) {
         float previousDistance = this.cameraDistance;
         float scrollDelta = (float)event.getVerticalOffset() * this.cameraDistance;
         this.cameraDistance = previousDistance - scrollDelta * 0.08F;
         float distance = this.cameraDistance;
         this.cameraDistance = Mth.clamp(distance, 1.0F, 2e+02F);
         event.cancel();
      }
   }

   @EventHandler
//#if MC_1_21_11
//#else
   private void onDisconnect(MinecraftDisconnectEvent event) {
      this.disable();
   }

   @EventHandler
//#endif
   private void onMinecraftSetScreenEvent(
      ScreenChangeEvent.Before event
   ) {
      if (event.getNewScreen() instanceof LevelLoadingScreen) {
         this.disable();
      }
   }

   @EventHandler(priority = 200)
   private void onMinecraftRunTickEvent(MinecraftRunTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      InterpolatedFloat targetAnimation = this.cameraDistanceAnimation;
      float distance = this.cameraDistance;
      float target = distance - 1e+02F;
      targetAnimation.setTarget(target);
      this.cameraDistanceAnimation.updateAndGet();
   }

   public Vector2f getCameraRotation() {
      return this.cameraRotation;
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      freecamModule = (FreecamModule)registry.getModule(
         FreecamModule.class
      );
   }

   public FreeLookModule() {
      super("FreeLook", "Allows you to rotate your 3rd person camera without rotating your player.", ModuleCategory.RENDER, new String[0]);
      this.cameraDistanceAnimation = new InterpolatedFloat(2.0F, true);
      this.cameraRotation = new Vector2f();
      Boolean scrollDefault = false;
      String scrollName = new String("Scroll");
      BooleanSetting scroll = new BooleanSetting(scrollName, scrollDefault);
      this.scrollSetting = this.add(scroll);
   }

}

