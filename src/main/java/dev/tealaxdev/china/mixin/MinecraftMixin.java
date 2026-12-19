package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.misc.AntiQuitModule;
import dev.tealaxdev.china.client.modules.combat.ArrowsModule;
import dev.tealaxdev.china.client.modules.combat.AutoClickerModule;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.player.AutoEatModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ConfirmGameCloseScreen;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.modules.client.DiscordModule;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
//#if MC_26_1_2
import dev.tealaxdev.china.client.render.GuiDeferredDraws;
//#endif
import dev.tealaxdev.china.client.modules.combat.NoHitDelayModule;
import dev.tealaxdev.china.client.modules.render.NoRenderModule;
import dev.tealaxdev.china.client.modules.client.UIModule;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.LockUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.modules.render.FreeLookModule;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.uiModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.multiTaskModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.autoEatModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.antiQuitModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noHitDelayModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.autoClickerModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.arrowsModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.autoCrystalModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noRenderModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.discordModule;
//#if MC_1_21_11
//#else
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.freecam;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.freelook;
//#endif

@Mixin(Minecraft.class)
public class MinecraftMixin {
   /**
    * Fabric runs the mod entrypoints from inside the Minecraft constructor,
    * before vanilla assigns Minecraft.instance. ClientAccess caches
    * Minecraft.getInstance() in a static final, so publish the instance first.
    */
   @Inject(
      method = "<init>",
//#if MC_26_1_2
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/thread/ReentrantBlockableEventLoop;<init>(Ljava/lang/String;Z)V",
         shift = Shift.AFTER
      )
//#else
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/thread/ReentrantBlockableEventLoop;<init>(Ljava/lang/String;)V",
         shift = Shift.AFTER
      )
//#endif
   )
   private void cnclient$publishInstance(CallbackInfo ci) {
      MinecraftAccessor.cnclient$setInstance((Minecraft) (Object) this);
   }

//#if MC_26_2
//#else
   @Unique
   private Screen previousScreen;
//#endif
//#if MC_1_21_11
//#else

   @Unique
   private boolean pickingFromFreecam = false;

   /**
    * MC 26.1.2: GameRenderer.pick(F) se movio a Minecraft.pick(F) (privado).
    * Migrado desde GameRendererMixin para conservar el comportamiento de
    * Freecam (raycast desde la posicion de la camara fantasma) y FreeLook.
    */
//#endif
   @Shadow
//#if MC_1_21_11
//#else
   private void pick(float partialTick) {
      throw new UnsupportedOperationException("Shadow stub (target private method)");
   }

   @Shadow
   public Entity getCameraEntity() {
      throw new UnsupportedOperationException("Shadow stub (target method)");
   }

   @Shadow
//#endif
   public int missTime;
//#if MC_26_2
   // 26.2 moved the screen state onto Gui (Minecraft.gui.screen()); the
   // setScreen hooks live in GuiMixin for this version.
//#else
   @Shadow
   @Nullable
   public Screen screen;
//#endif
   @Unique
   private static boolean shutdownSaveStarted = false;

   @Inject(method = "startAttack", at = @At("HEAD"))
   public void resetAttackMissTime(CallbackInfoReturnable<Boolean> callback) {
      if (noHitDelayModule.isToggled()
         || autoClickerModule.isToggled()) {
         this.missTime = 0;
      }
   }

   @Unique
   private void cnclient$clearDeferredGuiDraws() {
      //#if MC_26_1_2
      GuiDeferredDraws.clear();
      GuiDeferredDraws.deferEnabled = false;
      //#endif
   }

//#if MC_26_2
   // 26.2 folded destroy() into close(): close() is the teardown that stops
   // the level and releases the render stack.
   @Inject(method = "close", at = @At("HEAD"))
//#else
   @Inject(method = "destroy", at = @At("HEAD"))
//#endif
   public void saveConfigurationOnDestroy(CallbackInfo callback) {
      if (shutdownSaveStarted || ClientContext.configurationManager == null) {
         return;
      }
      shutdownSaveStarted = true;
      // Deferred GUI draws still hold meshes for the frame being torn down;
      // release them while the render device is alive.
      this.cnclient$clearDeferredGuiDraws();
      // A failure while disabling or saving must never turn a clean exit into
      // a crash report.
      try {
         // MixinModuleBindings starts out null and is filled in during
         // initializeClient(); a shutdown before that point must not NPE.
         if (uiModule != null) {
            uiModule.disable();
         }
         ClientContext.configurationManager
            .save();
      } catch (RuntimeException | LinkageError shutdownFailure) {
         ClientAccess.logger.warn("Could not finish client shutdown cleanly", shutdownFailure);
      }
   }

   // Notify listeners before vanilla tears down the connection/level. Modules
   // such as Freecam restore player state in this event; once close() ran the
   // player may already be gone and the cleanup silently no-ops.
//#if MC_1_21_8
   // 1.21.8 / 1.21.5 only have disconnect(Screen, boolean); the 3-arg form never matched, so the
   // event (and Freecam-style cleanup) never fired there.
   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
   public void postDisconnectEvent(
      Screen screen, boolean ignoredDisconnectFlag1, CallbackInfo callback
   ) {
//#else
   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At("HEAD"))
   public void postDisconnectEvent(
      Screen screen, boolean ignoredDisconnectFlag1, boolean ignoredDisconnectFlag2, CallbackInfo callback
   ) {
//#endif
      // Deferred draws queued for the world being left reference render
      // targets that the disconnect closes.
      this.cnclient$clearDeferredGuiDraws();
      MinecraftDisconnectEvent event = new MinecraftDisconnectEvent();
      ClientAccess.eventBus
         .post(event);
   }

   @ModifyExpressionValue(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
   public boolean bypassUsingItemForContinueAttack(boolean originalUsingItem) {
      return !multiTaskModule.isToggled() && originalUsingItem;
   }

   @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isDestroying()Z"), require = 0)
   public boolean bypassDestroyingForStartUseItem(boolean originalDestroying) {
      return multiTaskModule.isToggled() ? false : originalDestroying;
   }

//#if MC_26_2
   // 26.2: Minecraft.setScreen moved to Gui.setScreen; both hooks are in
   // GuiMixin for this version.
//#else
   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void postBeforeScreenChange(Screen newScreen, CallbackInfo callback) {
      this.previousScreen = this.screen;
      ScreenChangeEvent.Before event = new ScreenChangeEvent.Before(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

//#if MC_1_21_8
   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(Lnet/minecraft/client/Minecraft;II)V", shift = Shift.AFTER), cancellable = true)
//#else
   @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init(II)V", shift = Shift.AFTER), cancellable = true)
//#endif
   private void postAfterScreenInit(Screen newScreen, CallbackInfo callback) {
      ScreenChangeEvent.AfterInit event = new ScreenChangeEvent.AfterInit(
         this.previousScreen, newScreen
      );
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }
//#endif

   @Inject(method = "tick", at = @At("HEAD"))
   private void postMinecraftTick(CallbackInfo callback) {
      // Singleton event: a cancel from one tick must not stick for every later tick.
      MinecraftTickEvent.INSTANCE.resetCancellation();
      try {
         ClientAccess.eventBus
            .post(
               MinecraftTickEvent.INSTANCE
            );
      } finally {
         // Leave the shared instance clean even if a handler cancels (or
         // throws) so a second post point can never observe a stale cancel.
         MinecraftTickEvent.INSTANCE.resetCancellation();
      }
   }

   @ModifyExpressionValue(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
   private boolean bypassUsingItemForAutoEat(boolean originalUsingItem) {
      return autoEatModule.isEating()
            && autoEatModule.isToggled()
         ? false
         : originalUsingItem;
   }

   @WrapWithCondition(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;stop()V"))
   private boolean confirmGameClose(Minecraft client) {
      if (antiQuitModule.isToggled()
         && antiQuitModule.gameCloseSetting.getValue()) {
         if (!(client.screen instanceof ConfirmGameCloseScreen)) {
            client.setScreen(new ConfirmGameCloseScreen());
         }

         return false;
      } else {
         return true;
      }
   }

   @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;runAllTasks()V", shift = Shift.AFTER))
   private void postMinecraftRunTick(
      boolean renderLevel, CallbackInfo callback, @Local int ticksToRun
   ) {
      ClientAccess.eventBus
         .post(new MinecraftRunTickEvent(ticksToRun >= 1));
   }

   @ModifyExpressionValue(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
   private boolean bypassUsingItemForArrows(boolean originalUsingItem) {
      return arrowsModule.shouldBypassUsingItemCheck()
         ? false
         : originalUsingItem;
   }

   @Inject(method = "startUseItem", at = @At("HEAD"))
   private void completeCrystalCalculationBeforeUse(CallbackInfo callback) {
      autoCrystalModule.completeCalculation();
   }

   @ModifyExpressionValue(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"))
   private boolean bypassHandsBusyForStartUseItem(boolean originalHandsBusy) {
      return multiTaskModule.isToggled() ? false : originalHandsBusy;
   }

   @ModifyExpressionValue(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"))
   private boolean bypassHandsBusyForStartAttack(boolean originalHandsBusy) {
      return multiTaskModule.isToggled() ? false : originalHandsBusy;
   }

   @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
   private void suppressEntityGlow(
      Entity entity, CallbackInfoReturnable<Boolean> callback
   ) {
      if (noRenderModule.isToggled()
         && noRenderModule.glowSetting.getValue()) {
         callback.setReturnValue(false);
      }
   }

   @Inject(method = "close", at = @At("HEAD"))
   public void closeDiscordClient(CallbackInfo callback) {
      if (discordModule != null) {
         discordModule.closeClient();
      }
   }

//#if MC_1_21_11
//#else

   /**
    * MC 26.1.2: migrado desde GameRendererMixin. El picking de crosshair vive
    * ahora en Minecraft.pick(F); Freecam reubica temporalmente la camara del
    * jugador para raycastear desde la posicion fantasma, y FreeLook cancela el
    * picking propio del jugador.
    */
   @Inject(method = "pick(F)V", at = @At("HEAD"), cancellable = true)
   private void applyCameraPicking(float partialTick, CallbackInfo callback) {
      if (freecam.isToggled()
         && this.getCameraEntity() != null
         && !this.pickingFromFreecam) {
         callback.cancel();
         Entity cameraEntity = this.getCameraEntity();
         double savedX = cameraEntity.getX();
         double savedY = cameraEntity.getY();
         double savedZ = cameraEntity.getZ();
         double savedPreviousX = cameraEntity.xo;
         double savedPreviousY = cameraEntity.yo;
         double savedPreviousZ = cameraEntity.zo;
         float savedYaw = cameraEntity.getYRot();
         float savedPitch = cameraEntity.getXRot();
         float savedPreviousYaw = cameraEntity.yRotO;
         float savedPreviousPitch = cameraEntity.xRotO;
         cameraEntity.xo = freecam.previousCameraPosition.x;
         cameraEntity.yo = freecam.previousCameraPosition.y
            - cameraEntity.getEyeHeight(cameraEntity.getPose());
         cameraEntity.zo = freecam.previousCameraPosition.z;
         cameraEntity.setYRot(freecam.cameraYaw);
         cameraEntity.setYHeadRot(freecam.cameraYaw);
         cameraEntity.setXRot(freecam.cameraPitch);
         cameraEntity.yRotO = freecam.previousCameraYaw;
         cameraEntity.xRotO = freecam.previousCameraPitch;
         this.pickingFromFreecam = true;
         try {
         LockUtils.runWithSharedLock(
            () -> {
               Vec3Utils.setComponents(
                  cameraEntity.position(),
                  freecam.cameraPosition.x,
                  freecam.cameraPosition.y
                     - cameraEntity.getEyeHeight(cameraEntity.getPose()),
                  freecam.cameraPosition.z
               );
               this.pick(partialTick);
               Vec3Utils.setComponents(
                  cameraEntity.position(), savedX, savedY, savedZ
               );
            });
         } finally {
            this.pickingFromFreecam = false;
            Vec3Utils.setComponents(cameraEntity.position(), savedX, savedY, savedZ);
            cameraEntity.xo = savedPreviousX;
            cameraEntity.yo = savedPreviousY;
            cameraEntity.zo = savedPreviousZ;
            cameraEntity.setYRot(savedYaw);
            cameraEntity.setXRot(savedPitch);
            cameraEntity.yRotO = savedPreviousYaw;
            cameraEntity.xRotO = savedPreviousPitch;
         }
      }

      if (freelook.isToggled() && !freecam.isToggled()) {
         callback.cancel();
      }
   }
//#endif
}

