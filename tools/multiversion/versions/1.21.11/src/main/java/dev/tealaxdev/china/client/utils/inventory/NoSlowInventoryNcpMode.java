/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.utils.inventory;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.InventoryActionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.settings.options.MultiTaskModeChoice;
import dev.tealaxdev.china.client.settings.options.NoSlowModeChoice;

import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;

public class NoSlowInventoryNcpMode extends NoSlowInventoryMode {
   private static MultiTaskModule multiTask;
   private final ElapsedTimer airborneTimer = new ElapsedTimer();
   private boolean groundSpoofPending;
   private boolean positionOffsetSent;

   public NoSlowInventoryNcpMode(NoSlowModule noSlow) {
      super(noSlow);
   }

   static {
      multiTask = (MultiTaskModule)ClientContext.getModule(MultiTaskModule.class);
   }

   @Override
   public void onInventoryAction(InventoryActionEvent event) {
      Boolean guiMoveEnabled = this.noSlow.guiMoveSetting.getValue();
      if (!guiMoveEnabled) return;
      NoSlowModule guiModule = this.noSlow;
      if (!guiModule.isGuiMoveAllowed()) return;
      if (event.getStage() == EventStage.Pre) {
         boolean releaseItem = true;
         if (multiTask.getMode() == MultiTaskModeChoice.ALL) {
            releaseItem = this.noSlow.modeSetting.getValue() == NoSlowModeChoice.CONSTANTIAM;
         }
         if (releaseItem && !this.noSlow.releasedUsingItemThisTick) {
            MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
            LocalPlayer releasePlayer = ClientAccess.cnclientMinecraft.player;
            gameMode.releaseUsingItem(releasePlayer);
            this.noSlow.releasedUsingItemThisTick = true;
         }
         if (!MovementPhysics.isLocalPlayerMoving()) return;
         if (ClientContext.playerStateTracker.getGroundedTicks() > 1 && !this.positionOffsetSent) {
            double x = ClientAccess.cnclientMinecraft.player.getX();
            double offsetY = ClientAccess.cnclientMinecraft.player.getY() + 0.0626D;
            double z = ClientAccess.cnclientMinecraft.player.getZ();
            PacketSender.sendPosition(x, offsetY, z, false);
            this.positionOffsetSent = true;
            this.groundSpoofPending = true;
         }
         LocalPlayer sprintPlayer = ClientAccess.cnclientMinecraft.player;
         if (sprintPlayer.isSprinting()) {
            ServerboundPlayerCommandPacket stopSprinting = new ServerboundPlayerCommandPacket(ClientAccess.cnclientMinecraft.player, Action.STOP_SPRINTING);
            PacketSender.send(stopSprinting);
         }
         LocalPlayer shiftPlayer = ClientAccess.cnclientMinecraft.player;
         if (shiftPlayer.isShiftKeyDown()) {
            PlayerStateTracker shiftState = ClientContext.playerStateTracker;
            shiftState.setSneaking(false);
         }
      } else if (event.getStage() == EventStage.Post && MovementPhysics.isLocalPlayerMoving()) {
         LocalPlayer sprintPlayer = ClientAccess.cnclientMinecraft.player;
         if (sprintPlayer.isSprinting()) {
            ServerboundPlayerCommandPacket startSprinting = new ServerboundPlayerCommandPacket(ClientAccess.cnclientMinecraft.player, Action.START_SPRINTING);
            PacketSender.send(startSprinting);
         }
         LocalPlayer shiftPlayer = ClientAccess.cnclientMinecraft.player;
         if (shiftPlayer.isShiftKeyDown()) {
            PlayerStateTracker shiftState = ClientContext.playerStateTracker;
            shiftState.setSneaking(true);
         }
      }
   }

   @Override
   public void onTickStart(LocalPlayerPreTickEvent event) {
      LocalPlayer groundPlayer = ClientAccess.cnclientMinecraft.player;
      if (!groundPlayer.onGround()) {
         this.airborneTimer.reset();
      }
      this.positionOffsetSent = false;
   }

   @Override
   public void onPacketSend(PacketEvent.Send event) {
      if (!(event.getPacket() instanceof ServerboundMovePlayerPacket packet)) return;
      ServerboundMovePlayerPacketAccessor accessor = (ServerboundMovePlayerPacketAccessor)packet;
      Boolean guiMoveEnabled = this.noSlow.guiMoveSetting.getValue();
      if (!guiMoveEnabled || !this.groundSpoofPending) return;
      if (ClientAccess.cnclientMinecraft.player.isHandsBusy()) return;
      LocalPlayer groundPlayer = ClientAccess.cnclientMinecraft.player;
      if (!groundPlayer.onGround()) return;
      ElapsedTimer timer = this.airborneTimer;
      if (!timer.hasElapsed(200L)) return;
      if (ClientAccess.cnclientMinecraft.player.isFallFlying()) return;
      accessor.setOnGround(false);
      this.groundSpoofPending = false;
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      multiTask = (MultiTaskModule)registry.getModule(
         MultiTaskModule.class
      );
   }
}
