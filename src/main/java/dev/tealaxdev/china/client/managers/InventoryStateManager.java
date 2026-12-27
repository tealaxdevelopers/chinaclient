package dev.tealaxdev.china.client.managers;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.InventoryActionEvent;
import dev.tealaxdev.china.client.events.SelectedSlotChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.exploit.XCarryModule;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class InventoryStateManager implements ClientAccess {
   private static final long CLICK_WINDOW_MILLIS = 4000L;
   private static final AntiCheatModule antiCheat;
   private static final XCarryModule xCarry;
   private final Map<Integer, DeferredSlotUpdate> deferredSlotUpdates = Collections.synchronizedMap(new HashMap<>());
   private final Queue<Long> clickTimestamps = new ConcurrentLinkedDeque<>();
   private final ElapsedTimer lastClickTimer = new ElapsedTimer();
   private final ElapsedTimer enderChestUseTimer = new ElapsedTimer();
   private volatile boolean containerOpen;
   private volatile boolean clickBatching;
   private volatile boolean clickBatchCompleted;
   // Written from Netty packet handlers, read from the client thread.
   private volatile boolean localEntityEventPending;
   private volatile int serverSelectedSlot = -1;
   // Client-thread copies of the held stacks for the Netty-thread packet
   // handler, which must not read the live inventory (see ServerStateManager's
   // threading note). Refreshed once per tick in onLocalPlayerPreTick.
   private volatile int selectedSlotSnapshot = -1;
   private volatile ItemStack offhandSnapshot = ItemStack.EMPTY;
   private volatile List<ItemStack> hotbarSnapshots = List.of();

   /** Hotbar slot the server believes is selected, or -1 when unknown. */
   public int getServerSelectedSlot() {
      return this.serverSelectedSlot;
   }
   private volatile boolean slotResyncArmed;

   public void setClickBatching(boolean batching) {
      if (this.clickBatching != batching) {
         this.clickBatching = batching;

         if (!(ClientAccess.mc().screen instanceof AbstractContainerScreen)) {
            if (RotationManager.isMovementSyncEnabled()) {
               XCarryModule xCarryModule = xCarry;
               if (!(xCarryModule != null && xCarryModule.isKeepingOnClose())
                  && !this.clickBatching
                  && this.clickBatchCompleted) {
                  this.close();
               }
            }
         }
         this.clickBatchCompleted = false;
      }
   }

   public InventoryStateManager() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   static {
      antiCheat = ClientContext.getModule(AntiCheatModule.class);
      if (antiCheat == null) {
         ClientAccess.logger.warn("AntiCheatModule not found during InventoryStateManager initialization");
      }
      xCarry = ClientContext.getModule(XCarryModule.class);
      if (xCarry == null) {
         ClientAccess.logger.warn("XCarryModule not found during InventoryStateManager initialization");
      }
   }

   public void close() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         this.containerOpen = false;
         return;
      }
      // XCarry deliberately keeps the player inventory container open; its
      // packet handler would swallow this close and leave containerOpen
      // lying about the server state.
      if (player.containerMenu == player.inventoryMenu && xCarry != null && xCarry.isKeepingOnClose()) {
         return;
      }
      Packet packet = new ServerboundContainerClosePacket(player.containerMenu.containerId);
      PacketSender.send(packet);
      this.containerOpen = false;
   }

   public static boolean wouldReachClickLimit(InventoryStateManager manager, int additionalClicks) {
      java.util.Objects.requireNonNull(manager);
      return antiCheat != null && antiCheat.is2b2tEnabled() && manager.clickTimestamps.size() + additionalClicks >= 71;
   }

   private void resendHeldSlot(int slot) {
      if (RotationManager.isMovementSyncEnabled() && this.slotResyncArmed) {
         PacketSender.sendSelectedSlot((slot + 1) % 9);
         PacketSender.sendSelectedSlot(slot);
      }
   }

   @EventHandler
   private void onConnectionDoSendPacketEvent(
      PacketEvent.PostSend event
   ) {
      if (event.getPacket() instanceof ServerboundContainerClickPacket
         && (
            !this.clickBatching
               || !this.clickBatchCompleted
         )) {
         EventBus capturedEventBus = ClientAccess.eventBus;
         InventoryActionEvent postEvent = new InventoryActionEvent(EventStage.Post);

         capturedEventBus.post(postEvent);
         this.clickBatchCompleted = true;
      }
   }

   @EventHandler
   private void onClientPacketListenerHandleSetHeldSlotEvent(
      SelectedSlotChangeEvent.ClientPacketListenerHandleSetHeldSlotEvent event
   ) {
      this.serverSelectedSlot = event.getSlot();
      if (ClientAccess.mc().player == null || antiCheat == null) {
         return;
      }
      int selectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      Minecraft minecraft = ClientAccess.mc();
      if (!minecraft.isLocalServer()) {
         Setting<Boolean> noServerSlotSetting = antiCheat.noServerSlotSetting;
         if (noServerSlotSetting.getValue()) {
            int slotWord = event.getSlot();
            this.resendHeldSlot(slotWord);

            if (ClientAccess.mc().player.tickCount < (5)) {
               return;
            }

            event.cancel();

            if (RotationManager.isMovementSyncEnabled()) {
               TaskScheduler scheduler = ClientContext.taskScheduler;
               Runnable restoreHeldSlot = () -> {
                  PacketSender.sendSelectedSlot(selectedSlot);
                  LocalPlayer releasePlayer = ClientAccess.mc().player;
                  MultiPlayerGameMode releaseGameMode = ClientAccess.mc().gameMode;
                  if (releasePlayer != null && releaseGameMode != null && releasePlayer.isUsingItem()) {
                     releaseGameMode.releaseUsingItem(releasePlayer);
                  }
               };
               scheduler.scheduleRotationTask(restoreHeldSlot, 0);
            } else {
               PacketSender.sendSelectedSlot(selectedSlot);
            }

            return;
         }
      }
   }

   private boolean matchesOtherHeldStack(ItemStack stack, int menuSlot) {
      ItemStack offhandStack = ClientAccess.mc().player.getOffhandItem();
      if (ItemStack.matches(offhandStack, stack)) {
         return true;
      }

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (menuSlot - (36) != hotbarSlot) {
            ItemStack hotbarStack = ClientAccess.mc().player.getInventory().getItem(hotbarSlot);
            if (ItemStack.matches(hotbarStack, stack)) {
               return true;
            }
         }
      }
      return false;
   }

   /**
    * Netty-thread variant of {@link #matchesOtherHeldStack}: reads the
    * client-thread snapshots instead of the live inventory.
    */
   private boolean matchesOtherHeldStackSnapshot(ItemStack stack, int menuSlot) {
      if (ItemStack.matches(this.offhandSnapshot, stack)) {
         return true;
      }
      List<ItemStack> hotbar = this.hotbarSnapshots;
      for (int hotbarSlot = 0; hotbarSlot < hotbar.size(); hotbarSlot++) {
         if (menuSlot - (36) != hotbarSlot && ItemStack.matches(hotbar.get(hotbarSlot), stack)) {
            return true;
         }
      }
      return false;
   }

   @EventHandler(priority = -100, ignoreCancelled = true)
   private void onMultiPlayerGameModeHandleInventoryMouseClickEvent(
      MultiPlayerGameModeHandleInventoryMouseClickEvent event
   ) {
      Minecraft minecraft = ClientAccess.mc();
      Runnable recordClick = this::recordClick;
      minecraft.execute(recordClick);
      this.containerOpen = true;

      this.lastClickTimer.reset();
      if (!this.clickBatching
         || !this.clickBatchCompleted) {
         EventBus capturedEventBus = ClientAccess.eventBus;
         InventoryActionEvent preEvent = new InventoryActionEvent(EventStage.Pre);

         capturedEventBus.post(preEvent);
      }
   }

   private void recordClick() {
      Queue<Long> timestamps = this.clickTimestamps;
      long now = System.currentTimeMillis();
      timestamps.add(now);
   }

   @EventHandler(priority = -100)
   private void onInventoryClickAfter(
      MultiPlayerGameModeHandleInventoryMouseClickEvent.After event
   ) {
      if (!this.clickBatching
         || !this.clickBatchCompleted) {
         EventBus capturedEventBus = ClientAccess.eventBus;
         InventoryActionEvent postEvent = new InventoryActionEvent(EventStage.Post);

         capturedEventBus.post(postEvent);
         this.clickBatchCompleted = true;
      }
   }

   @EventHandler
   private void onMultiPlayerGameModeUseItemOnEvent(MultiPlayerGameModeUseItemOnEvent event) {
      LocalPlayer sneakPlayer = ClientAccess.mc().player;
      if (sneakPlayer == null) {
         // The interaction can still be posted while the level is being torn
         // down; every other handler in this manager guards the player too.
         return;
      }
      if (!sneakPlayer.isShiftKeyDown()) {
         BlockPos capturedPosition = event.getHitResult().getBlockPos();

         if (WorldUtils.getBlock(capturedPosition)
            == Blocks.ENDER_CHEST) {
            this.enderChestUseTimer.reset();
         }
      }
   }

   @EventHandler(priority = 200)
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      this.clickTimestamps.removeIf(timestamp -> {
         long ageMillis = System.currentTimeMillis();
         ageMillis -= timestamp;

         return ageMillis >= CLICK_WINDOW_MILLIS;
      });
      this.refreshHeldStackSnapshots();
   }

   private void refreshHeldStackSnapshots() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return;
      }
      this.selectedSlotSnapshot = player.getInventory().getSelectedSlot();
      this.offhandSnapshot = player.getOffhandItem().copy();
      List<ItemStack> hotbar = new ArrayList<>(9);
      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         hotbar.add(player.getInventory().getItem(hotbarSlot).copy());
      }
      this.hotbarSnapshots = hotbar;
   }

   @EventHandler(priority = -100, ignoreCancelled = true)
   private void onConnectionSendPacketEvent(
      PacketEvent.Send event
   ) {
      if (event.getPacket() instanceof ServerboundContainerClickPacket) {
         this.containerOpen = true;

         this.lastClickTimer.reset();

         if (!this.clickBatching
            || !this.clickBatchCompleted) {
            EventBus capturedPreEventBus = ClientAccess.eventBus;
            InventoryActionEvent preEvent = new InventoryActionEvent(EventStage.Pre);

            capturedPreEventBus.post(preEvent);
         }
      }

      if (event.getPacket() instanceof ServerboundContainerClosePacket) {
         this.containerOpen = false;
      }

      if (event.getPacket() instanceof ServerboundSetCarriedItemPacket carriedItemPacket) {
         if (carriedItemPacket.getSlot() != this.serverSelectedSlot) {
            EventBus capturedSlotEventBus = ClientAccess.eventBus;
            SelectedSlotChangeEvent slotChangeEvent = new SelectedSlotChangeEvent(carriedItemPacket.getSlot());

            capturedSlotEventBus.post(slotChangeEvent);
            this.serverSelectedSlot = carriedItemPacket.getSlot();
         }
      }
   }

   @EventHandler(priority = -200)
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      if (event.getStage() == EventStage.Post) {
         return;
      }

      synchronized (this.deferredSlotUpdates) {
         ArrayList<Integer> readySlots = new ArrayList<>();
         this.deferredSlotUpdates.forEach(
            (slot, update) -> {
               if (System.currentTimeMillis() >= update.resumeAtMillis()) {
                  readySlots.add(slot);
               }
            }
         );
         Iterator<Integer> slotsIterator = readySlots.iterator();

         while (slotsIterator.hasNext()) {
            Integer readySlot = slotsIterator.next();
            InventoryStateManager.DeferredSlotUpdate removedUpdate = this.deferredSlotUpdates.remove(readySlot);
            LocalPlayer replayPlayer = ClientAccess.mc().player;
            if (replayPlayer == null || removedUpdate == null) {
               continue;
            }
            ClientboundContainerSetSlotPacket packet = removedUpdate.packet();
            InventoryMenu inventoryMenu = replayPlayer.inventoryMenu;
            if (packet.getSlot() < 0 || packet.getSlot() >= inventoryMenu.slots.size()) {
               continue;
            }
            // setItem() inside handleContainerSetSlot overwrites the menu state
            // id with the packet's. Replaying a packet older than the current
            // state would rewind it, so drop anything a newer update replaced.
            if (inventoryMenu.getStateId() >= packet.getStateId()) {
               continue;
            }
            if (ItemStack.matches(inventoryMenu.getSlot(packet.getSlot()).getItem(), packet.getItem())) {
               continue;
            }
            // The deferral only exists for stacks equal to another held stack;
            // that condition may no longer hold when the replay finally runs.
            if (!this.matchesOtherHeldStack(packet.getItem(), packet.getSlot())) {
               continue;
            }
            ClientPacketListener capturedConnection = replayPlayer.connection;
            if (capturedConnection != null) {
               capturedConnection.handleContainerSetSlot(packet);
            }
         }
      }

      this.localEntityEventPending = false;
      if ((xCarry != null && xCarry.isKeepingOnClose())
         || ClientAccess.mc().screen instanceof AbstractContainerScreen) {
         return;
      }
      ElapsedTimer capturedTimer = this.lastClickTimer;

      if (!capturedTimer.hasElapsed(50L) || !this.containerOpen) {
         return;
      }
      long nowMillis = System.currentTimeMillis();
      ServerStateManager capturedTickTracker = ClientContext.serverStateManager;

      if ((nowMillis - capturedTickTracker.getLastPacketTime()) > 2500L) {
         return;
      }
      if (RotationManager.is2b2tMode()) {
         capturedTimer = this.enderChestUseTimer;
         if (!capturedTimer.hasElapsed(200L)) {
            return;
         }
      }

      this.close();
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      this.containerOpen = false;
      this.clickBatching = false;
      this.clickBatchCompleted = false;
      this.localEntityEventPending = false;
      this.serverSelectedSlot = -1;
      this.slotResyncArmed = false;
      this.selectedSlotSnapshot = -1;
      this.offhandSnapshot = ItemStack.EMPTY;
      this.hotbarSnapshots = List.of();
      this.clickTimestamps.clear();
      this.deferredSlotUpdates.clear();
   }

   @EventHandler(priority = 100)
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundLoginPacket) {
         this.slotResyncArmed = true;
         this.deferredSlotUpdates.clear();
      }

      if (event.getPacket() instanceof ClientboundContainerClosePacket closePacket) {
         this.containerOpen = false;
         this.deferredSlotUpdates.clear();
      }

      if (event.getPacket() instanceof ClientboundDisconnectPacket) {
         // Clientbound packets never reach the send handler; reset here so a
         // stale open container does not leak into the next session.
         this.containerOpen = false;
         this.serverSelectedSlot = -1;
         this.deferredSlotUpdates.clear();
      }

      if (event.getPacket() instanceof ClientboundContainerSetContentPacket) {
         this.deferredSlotUpdates.clear();
      }

      if (event.getPacket() instanceof ClientboundContainerSetSlotPacket slotPacket) {
         if (RotationManager.isMovementSyncEnabled()) {
            LocalPlayer player = ClientAccess.mc().player;
            if (player == null) {
               return;
            }
            int slotWord = slotPacket.getSlot();
            if (slotWord == (36) + this.selectedSlotSnapshot) {
               return;
            }

            slotWord = slotPacket.getSlot();

            if (slotWord < (36)) {
               return;
            }

            slotWord = slotPacket.getSlot();

            if (slotWord > (44)) {
               return;
            }

            ItemStack capturedItem = slotPacket.getItem();
            int itemSlot = slotPacket.getSlot();

            if (!this.matchesOtherHeldStackSnapshot(capturedItem, itemSlot)) {
               Map<Integer, DeferredSlotUpdate> removeMap = this.deferredSlotUpdates;
               int removeSlot = slotPacket.getSlot();
               removeMap.remove(removeSlot);
               return;
            }

            Map<Integer, DeferredSlotUpdate> deferredMap = this.deferredSlotUpdates;
            int deferredSlot = slotPacket.getSlot();
            deferredMap.put(deferredSlot, new InventoryStateManager.DeferredSlotUpdate(slotPacket, System.currentTimeMillis() + 500L));

            event.cancel();
         }
      }

      if (event.getPacket() instanceof ClientboundEntityEventPacket entityPacket) {
         if (entityPacket.getEventId() == 35) {
            // Resolving the entity walks the level's entity storage, which is
            // owned by the client thread.
            Minecraft minecraft = ClientAccess.mc();
            minecraft.execute(() -> {
               ClientLevel level = minecraft.level;
               if (level != null && entityPacket.getEntity(level) == minecraft.player) {
                  this.localEntityEventPending = true;
               }
            });
         }
      }
   }

   public boolean hasPendingLocalEntityEvent() {
      return this.localEntityEventPending;
   }

   public static boolean isClickRateLimited(InventoryStateManager manager) {
      return wouldReachClickLimit(manager, 0);
   }

   private record DeferredSlotUpdate(ClientboundContainerSetSlotPacket packet, long resumeAtMillis) {
   }
}
