package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.InventoryActionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.inventory.NoSlowInventoryMode;
import dev.tealaxdev.china.client.integrations.ProtocolCompatibility;
import dev.tealaxdev.china.mixin.LocalPlayerAccessor;
import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.entity.player.Input;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.ItemStack;

public class NoSlowInventoryGrimStrictMode extends NoSlowInventoryMode {
   private final Queue<Runnable> pendingActions = new ArrayDeque<>();
   private boolean flushPending;
   private boolean replayingAction;
   private boolean inputActive;
   private boolean inventoryInputSuppressed;

   // Same monitor as queueOrRunAction(): onPacketSend can enqueue from the
   // Netty thread while the client thread drains the ArrayDeque here, and an
   // unsynchronized poll during a concurrent add corrupts the deque.
   private synchronized void flushQueuedActions() {
      // Replayed actions cannot enqueue new ones (queueOrRunAction returns
      // while replaying), so the queue only shrinks. An arbitrary cut-off used
      // to drop the remaining clicks silently, which lost inventory actions the
      // server had already been told about.
      Runnable action = this.pendingActions.poll();
      while (action != null) {
         this.runReplayedAction(action);
         action = this.pendingActions.poll();
      }
   }

   public NoSlowInventoryGrimStrictMode(NoSlowModule noSlow) {
      super(noSlow);
   }

   private boolean isDelayablePacket(Packet packet) {
      return packet instanceof ServerboundUseItemPacket
         || packet instanceof ServerboundSwingPacket
         || packet instanceof PosRot && RotationManager.isSilentRotationMode();
   }

   @Override
   public void onPacketSend(PacketEvent.Send event) {
      if (this.replayingAction) return;
      if (this.usesLegacyClickProtocol()) return;
      Packet packet = event.getPacket();
      if (this.isDelayablePacket(packet) && this.inputActive && !this.pendingActions.isEmpty()) {
         this.queueOrRunAction(() -> {
            PacketSender.send(event.getPacket());
         });
         event.cancel();
      }
      if (event.getPacket() instanceof ServerboundContainerClosePacket closePacket && this.inputActive) {
         this.queueOrRunAction(() -> PacketSender.send(closePacket));
         event.cancel();
      }
      if (event.getPacket() instanceof ServerboundPlayerCommandPacket command) {
         if (command.getAction() == Action.START_FALL_FLYING) {
            this.inputActive = false;
            this.flushQueuedActions();
         }
      }
   }

   @Override
   public void onInventoryClickIntercept(MultiPlayerGameModeHandleInventoryMouseClickEvent.AfterStackHash event) {
      if (this.usesLegacyClickProtocol()) return;
      if (this.replayingAction || !this.inputActive) return;
      int containerId = event.getContainerId();
      int slotId = event.getSlotId();
      int button = event.getButton();
//#if MC_1_21_11
      ClickType clickType = event.getClickType();
//#else
      ContainerInput clickType = event.getContainerInput();
//#endif
      this.queueOrRunAction(() -> {
//#if MC_1_21_11
         ClientAccess.mc().gameMode.handleInventoryMouseClick(containerId, slotId, button, clickType, ClientAccess.mc().player);
//#else
         ClientAccess.mc().gameMode.handleContainerInput(containerId, slotId, button, clickType, ClientAccess.mc().player);
//#endif
      });
      event.cancel();
   }

   @Override
   public void beforeMenuClick(MultiPlayerGameModeHandleInventoryMouseClickEvent.BeforeContainerClick event) {
      if (this.usesLegacyClickProtocol()) return;
      if (this.replayingAction) {
         event.cancel();
      }
   }

   @Override
   public void onTickStart(LocalPlayerPreTickEvent event) {
      if (this.flushPending) {
         this.flushQueuedActions();
         this.flushPending = false;
      }
      this.inputActive = this.hasPlayerInput();
      boolean keepPendingFlush = false;
      if (this.inputActive && ClientAccess.mc().screen instanceof AbstractContainerScreen) {
         ItemStack cursorStack = InventoryUtils.getCarriedStack();
         keepPendingFlush = !cursorStack.isEmpty();
      }
      if (!keepPendingFlush) this.flushPending = !this.pendingActions.isEmpty();
      if (this.flushPending) {
         ClientContext.inputOverrides.requestReset();
         ClientAccess.mc().player.setSprinting(false);
      }
   }

   @Override
   public void onInventoryAction(InventoryActionEvent event) {
      if (this.usesLegacyClickProtocol() && !this.inventoryInputSuppressed) {
         Input emptyInput = new Input(false, false, false, false, false, false, false);
         PacketSender.send(new ServerboundPlayerInputPacket(emptyInput));
         PacketSender.sendPlayerCommand(Action.STOP_SPRINTING);
         ((LocalPlayerAccessor)ClientAccess.mc().player).cnclient$setLastPlayerInput(emptyInput);
         ((LocalPlayerAccessor)ClientAccess.mc().player).cnclient$setLastSprinting(false);
         ClientContext.inputOverrides.blockSprint();
         this.inventoryInputSuppressed = true;
      }
   }

   private boolean canQueueInCurrentScreen() {
      if (ClientAccess.mc().screen instanceof AbstractContainerScreen screen) {
         if (!this.noSlow.containersSetting.getValue()) {
            return screen.getMenu() == ClientAccess.mc().player.inventoryMenu;
         }
      }
      return true;
   }

   private boolean hasPlayerInput() {
      Input input = ClientAccess.mc().player.input.keyPresses;
      if (input.forward()) return true;
      if (input.backward()) return true;
      if (input.left()) return true;
      if (input.right()) return true;
      if (input.jump()) return true;
      if (input.shift()) return true;
      return input.sprint();
   }

   private synchronized void runReplayedAction(Runnable action) {
      this.replayingAction = true;
      try {
         action.run();
      } finally {
         // A failed replay must not block every later inventory click.
         this.replayingAction = false;
      }
   }

   @Override
   public void onPlayerAiStep() {
      if (this.flushPending || this.inventoryInputSuppressed) {
         ClientAccess.mc().player.setSprinting(false);
      }
   }

   public boolean isReplayingAction() {
      return this.replayingAction;
   }

   @Override
   public void onTickBeforePassengerCheck() {
      this.inputActive = this.hasPlayerInput();
      this.inventoryInputSuppressed = false;
   }

   private boolean usesLegacyClickProtocol() {
      return ProtocolCompatibility.getTargetVersion().olderEq_1_21_5();
   }

   public synchronized void queueOrRunAction(Runnable action) {
      if (this.replayingAction) return;
      if (this.noSlow.guiMoveSetting.getValue()) {
         if (this.canQueueInCurrentScreen()) {
            this.pendingActions.add(action);
            return;
         }
      }
      this.runReplayedAction(action);
   }
}

