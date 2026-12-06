package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.FireworksModule;
import dev.tealaxdev.china.client.settings.Setting;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class VanillaElytraFlyHandler extends ElytraFlyModeHandler {
   private static AntiCheatModule antiCheatModule;
   private static FireworksModule fireworksModule;
   private final VanillaElytraFlyHandler.FireworkAction fireworkAction = new VanillaElytraFlyHandler.FireworkAction();
   private boolean descendingPhase;
   private boolean fireworkAscentPending;
   private float targetPitch;

   private float computeInitialPitch() {
      if (this.isWorldUnavailable()) {
         return 40.0F;
      }
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      return player.getXRot();
   }

   public VanillaElytraFlyHandler(ElytraFlyModule module) {
      super(module);
   }

   @Override
   public void onEnable() {
      this.descendingPhase = true;

      this.targetPitch = this.computeInitialPitch();
   }

   public float getTargetPitch() {
      return this.targetPitch;
   }

   private boolean isFlightActive() {
      return this.module.infDurabilitySetting.getValue().isDisabled()
         ? PlayerStateUtils.isFallFlying()
         : this.module.isDurabilityBypassActive() && !PlayerStateUtils.isInWater(ClientAccess.cnclientMinecraft.player);
   }

   private boolean isGrimAutoLaunchActive() {
      return fireworksModule != null && fireworksModule.isToggled()
         && fireworksModule.grimSetting != null && fireworksModule.grimSetting.getValue()
         && fireworksModule.boostSetting != null && fireworksModule.boostSetting.getValue()
         && fireworksModule.autoLaunchSetting != null && fireworksModule.autoLaunchSetting.getValue();
   }

   @Override
   public void handlePrePlayerTick(LocalPlayerPreTickEvent event) {
      boolean grimAutoLaunch = this.isGrimAutoLaunchActive();
      if (!this.isFlightActive()) {
         this.targetPitch = this.computeInitialPitch();
      } else {
         if (antiCheatModule != null && antiCheatModule.is2b2tEnabled()) {
            if (ClientAccess.cnclientMinecraft.player.isUsingItem()) {
               return;
            }
         }

         if (!EntityUtils.hasFirework(ClientAccess.cnclientMinecraft.player) || grimAutoLaunch) {
            if (this.fireworkAction.isUsePending()) {
               this.fireworkAction.run();
            } else {
               if (!this.descendingPhase) {
                  double fireworkHeight = ClientAccess.cnclientMinecraft.player.getY();
                  Integer fireworkMinimumValue = this.module.minYSetting.getValue();
                  int fireworkMinimumY = fireworkMinimumValue;

                  if (fireworkHeight
                     <= fireworkMinimumY - 10) {
                     Boolean triggerFirework = this.module.useFireworkSetting.getValue();
                     if (triggerFirework) {
                        if (ClientAccess.cnclientMinecraft.player.getDeltaMovement().y < 0.0) {
                           this.fireworkAscentPending = true;
                        }
                     }
                  }
               }

               double ascentHeight = ClientAccess.cnclientMinecraft.player.getY();
               if (ascentHeight >= this.getMaximumAltitude()) {
                  this.fireworkAscentPending = false;
               }

               if (this.fireworkAscentPending) {
                  Boolean usePendingFirework = this.module.useFireworkSetting.getValue();
                  if (usePendingFirework && !grimAutoLaunch) {
                     this.fireworkAction.requestUseAfterDelay();
                     return;
                  }
               }

               double descentHeight = ClientAccess.cnclientMinecraft.player.getY();
               if (descentHeight >= this.getMaximumAltitude()) {
                  this.descendingPhase = true;
               } else {
                  double currentMinimumHeight = ClientAccess.cnclientMinecraft.player.getY();
                  Integer descentMinimumY = this.module.minYSetting.getValue();
                  if (currentMinimumHeight <= descentMinimumY.intValue() && this.descendingPhase) {
                     this.descendingPhase = false;
                  }
               }

               if (this.descendingPhase) {
                  float previousDescendingPitch = this.targetPitch;

                  this.targetPitch = previousDescendingPitch + (grimAutoLaunch ? 8.0F : 2.0F);
               } else {
                  float previousAscendingPitch = this.targetPitch;

                  this.targetPitch = previousAscendingPitch - 5.45F;
               }

               float unclampedPitch = this.targetPitch;

               this.targetPitch = Mth.clamp(unclampedPitch, -40.0F, 40.0F);
            }
         }
      }
   }

   @Override
   public void handleClientTick(MinecraftRunTickEvent event) {
      if (!this.isWorldUnavailable()) {

         if (this.isFlightActive()) {
            if (event.hasPendingTicks()) {
               if (EntityUtils.hasFirework(ClientAccess.cnclientMinecraft.player)) {

                  if (this.isGrimAutoLaunchActive()) {
                     ClientAccess.cnclientMinecraft.player.setXRot(this.targetPitch);
                  } else {
                     this.targetPitch = -75.0F;
                  }
               }

               RotationManager rotationManager = ClientContext.rotationManager;
               float pitch = this.targetPitch;
               Float boxedPitch = pitch;

               int rotationPriority = 999;
               boolean forceRotation = true;
               Float yaw = null;
               rotationManager.requestRotation(yaw, boxedPitch, rotationPriority, forceRotation);
               ClientContext.rotationManager.forceRotationOverride();
            }
         }
      }
   }

   private float getMaximumAltitude() {
      Integer minimumValue = this.module.minYSetting.getValue();
      int minimumY = minimumValue;
      Setting<Integer> heightSetting = this.module.heightSetting;
      Integer height = heightSetting.getValue();
      return minimumY + height;
   }

   public static void bindModuleReferences(ModuleRegistry registry) {
      antiCheatModule = (AntiCheatModule)registry.getModule(
         AntiCheatModule.class
      );
      fireworksModule = (FireworksModule)registry.getModule(FireworksModule.class);
   }

   private static class FireworkAction implements Runnable {
      private final ElapsedTimer lastUseTimer = new ElapsedTimer();
      private boolean usePending;

      @Override
      public void run() {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return;
         }
         MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
         if (gameMode == null) {
            return;
         }
         Inventory inventory = player.getInventory();
         int selectedSlot = inventory.getSelectedSlot();
         boolean includeInventory = true;
         Item firework = Items.FIREWORK_ROCKET;
         InventoryUtils.SwapSlot fireworkSlot = InventoryUtils.findSwapSlot(
            firework, includeInventory
         );
         if (fireworkSlot.isFound()) {
            InventoryUtils.swapTo(fireworkSlot);
            try {
               InteractionHand useHand = fireworkSlot.hand();
               gameMode.useItem(player, useHand);
               SwingAction swingAction = SwingAction.INTERACT;
               InteractionHand swingHand = InteractionHand.MAIN_HAND;
               SwingInteractionManager swingManager = ClientContext.swingManager;
               if (swingManager != null) {
                  swingManager.swingPacket(swingHand, swingAction);
               }
            } finally {
               // Never leave the hotbar on the firework slot when useItem fails.
               InventoryUtils.swapBack(selectedSlot, fireworkSlot);
            }
            ElapsedTimer useTimer = this.lastUseTimer;

            useTimer.reset();
            this.usePending = false;
         }
      }

      public boolean isUsePending() {
         return this.usePending;
      }

      public void requestUseAfterDelay() {
         ElapsedTimer useTimer = this.lastUseTimer;

         long delayMillis = 250L;
         if (useTimer.hasElapsed(delayMillis)) {
            this.usePending = true;
         }
      }

   }
}
