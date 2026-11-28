package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.exploit.RocketExtenderModule;
import dev.tealaxdev.china.client.modules.movement.FireworksModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class MiddleClickModule extends Module {
   private static FireworksModule fireworksModule;
   private static RocketExtenderModule rocketExtenderModule;
   private final Setting<Boolean> friendsSetting;
   private final Setting<Boolean> fireworksSetting;
   private final Setting<Boolean> onGroundSetting;
   private final Setting<Boolean> alternativeSetting;
   private boolean middleButtonHeld;
   private boolean launchAgainNextTick;

   private void handleMiddleClick() {
      HitResult hitResult = ClientAccess.cnclientMinecraft.hitResult;
      boolean canLaunch = true;
      if (!PlayerStateUtils.isFallFlying()) {
         FireworksModule fireworksSnapshot = fireworksModule;

         boolean forceFastLaunch = false;
         if (!fireworksSnapshot.canFastLaunch(forceFastLaunch)) {
            canLaunch = false;
            Setting<Boolean> fastLaunchOption = fireworksModule.fastLaunchSetting;
            Boolean fastLaunch = fastLaunchOption.getValue();
            if (fastLaunch) {
               canLaunch = PlayerStateUtils.isLocalWearingElytra();
            }
         }
      }
      LocalPlayer groundPlayer = ClientAccess.cnclientMinecraft.player;
      if (groundPlayer.onGround()) {
         Setting<Boolean> onGroundOption = this.onGroundSetting;
         Boolean allowOnGround = onGroundOption.getValue();
         if (!allowOnGround) {
            canLaunch = false;
         }
      }

      if (canLaunch) {
         Setting<Boolean> fireworksOption = this.fireworksSetting;
         Boolean useFireworks = fireworksOption.getValue();
         if (useFireworks) {
            LocalPlayer launchGroundPlayer = ClientAccess.cnclientMinecraft.player;
            if (launchGroundPlayer.onGround()) {
               InputOverrideManager jumpManagerSnapshot = ClientContext.inputOverrides;
               jumpManagerSnapshot.requestJump((true));

               this.launchFirework();
               this.launchAgainNextTick = true;
            } else {

               this.launchFirework();
            }

            return;
         }
      }

      if (hitResult instanceof EntityHitResult entityHit) {
         Entity hitEntity = entityHit.getEntity();
         if (hitEntity instanceof Player targetPlayer) {
            Setting<Boolean> friendsOption = this.friendsSetting;
            Boolean toggleFriends = friendsOption.getValue();
            if (toggleFriends) {
               GameProfile profile = targetPlayer.getGameProfile();
               String playerName = profile.name();
               SocialRegistry friendCheckerSnapshot = ClientContext.socialRegistry;

               if (friendCheckerSnapshot.isFriendName(playerName)) {
                  SocialRegistry friendRemoverSnapshot = ClientContext.socialRegistry;

                  friendRemoverSnapshot.removeSocial(playerName);
               } else {
                  SocialRegistry friendAdderSnapshot = ClientContext.socialRegistry;

                  friendAdderSnapshot.addFriend(playerName);
               }
            }
         }
      }
   }

   public void launchFirework() {
      Item rocketItem = Items.FIREWORK_ROCKET;

      InteractionHand heldRocketHand = InventoryUtils.getHandForItem(rocketItem);
      LocalPlayer selectionPlayer = ClientAccess.cnclientMinecraft.player;
      Inventory selectionInventory = selectionPlayer.getInventory();
      int previousHotbarSlot = selectionInventory.getSelectedSlot();
      Item inventoryRocketItem = Items.FIREWORK_ROCKET;
      int inventoryRocketSlot = InventoryUtils.findMenuSlot(inventoryRocketItem);
      rocketItem = Items.FIREWORK_ROCKET;

      int hotbarRocketSlot = InventoryUtils.findHotbarSlot(rocketItem);
      if (heldRocketHand != null) {
         MultiPlayerGameMode heldGameMode = ClientAccess.cnclientMinecraft.gameMode;
         LocalPlayer heldUsePlayer = ClientAccess.cnclientMinecraft.player;
         heldGameMode.useItem(heldUsePlayer, heldRocketHand);
      } else if (inventoryRocketSlot != -1) {
         boolean useInventorySwap = true;
         if (hotbarRocketSlot != -1) {
            Setting<Boolean> alternativeOption = this.alternativeSetting;
            Boolean alternative = alternativeOption.getValue();
            useInventorySwap = alternative;
         }

         this.selectOrSwapRocket(hotbarRocketSlot, inventoryRocketSlot, useInventorySwap);
         MultiPlayerGameMode inventoryGameMode = ClientAccess.cnclientMinecraft.gameMode;
         LocalPlayer inventoryUsePlayer = ClientAccess.cnclientMinecraft.player;
         InteractionHand inventoryUseHand = InteractionHand.MAIN_HAND;
         inventoryGameMode.useItem(inventoryUsePlayer, inventoryUseHand);
         RocketExtenderModule extender = rocketExtenderModule;
         LocalPlayer launchPositionPlayer = ClientAccess.cnclientMinecraft.player;
         extender.launchPosition = launchPositionPlayer.position();
         this.selectOrSwapRocket(previousHotbarSlot, inventoryRocketSlot, useInventorySwap);
      }
   }
   private void selectOrSwapRocket(int hotbarSlot, int inventorySlot, boolean useInventorySwap) {
      if (useInventorySwap) {

         InventoryUtils.swapIntoSelectedSlot(inventorySlot);
      } else {

         InventoryUtils.selectHotbarSlotForPlacement(hotbarSlot);
      }
   }

   @Override
   public void onDisable() {
      // The second launch is armed from the ground-click branch and consumed on
      // the next pre-tick. Disabling in between used to leave it armed, so the
      // first tick after re-enabling (possibly on another server) fired a
      // firework nobody asked for. Keep middleButtonHeld alone: it mirrors the
      // physical button and must not re-trigger a click on re-enable.
      this.launchAgainNextTick = false;
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      // The same armed second launch survives a disconnect too: modules stay
      // enabled across sessions, so onDisable() alone cannot clear it. Without
      // this the first pre-tick on the next server consumes the stale flag and
      // fires an unsolicited firework. middleButtonHeld still mirrors the
      // physical button and is deliberately left alone here.
      this.launchAgainNextTick = false;
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.launchAgainNextTick) {

         this.launchFirework();
         this.launchAgainNextTick = false;
      }

      if (ClientAccess.cnclientMinecraft.screen == null) {
         Minecraft pressClient = ClientAccess.cnclientMinecraft;
         Window pressWindow = pressClient.getWindow();
         long windowHandle = pressWindow.handle();

         if (GLFW.glfwGetMouseButton(windowHandle, 2) == 1
            && !this.middleButtonHeld) {
            this.middleButtonHeld = true;

            this.handleMiddleClick();
         } else {
            Minecraft releaseClient = ClientAccess.cnclientMinecraft;
            Window releaseWindow = releaseClient.getWindow();
            windowHandle = releaseWindow.handle();

            if (GLFW.glfwGetMouseButton(windowHandle, 2) == 0) {
               this.middleButtonHeld = false;
            }
         }
      }
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      fireworksModule = (FireworksModule)registry.getModule(
         FireworksModule.class
      );
      rocketExtenderModule = (RocketExtenderModule)registry.getModule(
         RocketExtenderModule.class
      );
   }

   public MiddleClickModule() {
      super("MiddleClick", "Middle click actions.", ModuleCategory.PLAYER, new String[0]);
      this.friendsSetting = this.add(new BooleanSetting("Friends", true));
      BooleanSetting fireworks = new BooleanSetting("Fireworks", true);
      fireworks.markVisibilityDependency();
      this.fireworksSetting = this.add(fireworks);
      this.onGroundSetting = this.add(new BooleanSetting("OnGround", true).dependsOn(this.fireworksSetting));
      this.alternativeSetting = this.add(new BooleanSetting("Alternative", false).dependsOn(this.fireworksSetting));
      this.setDrawn(false);
   }

}
