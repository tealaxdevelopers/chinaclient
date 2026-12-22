package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeHandleInventoryMouseClickEvent;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.WorldStateManager;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class ShulkerReturnController extends ChestStealerController {
   private final List<TrackedShulker> trackedShulkers = new ArrayList<>();
   private final Queue<TrackedShulker> pendingShulkers = new ArrayDeque<>();
   private boolean reopenRequested;
   private boolean handlingReturnClick;
   private boolean returnedThisTick;
   private boolean leftEnderChest;

   private boolean isPlayerInventorySlot(int slotIndex) {
      return slotIndex >= 0
         && slotIndex <= (26);
   }

   public ShulkerReturnController(ChestStealerModule module) {
      super(module);
   }

   public void onContainerSlotUpdate(int containerId, ItemStack stack) {
      if (ClientAccess.mc().player == null) {
         return;
      }
      Screen screen = ClientAccess.mc().screen;
      if (!InventoryUtils.isEnderChestScreen(screen)) {
         if (containerId == ClientAccess.mc().player.inventoryMenu.containerId) {
            for (TrackedShulker trackedShulker : this.trackedShulkers) {
               if (trackedShulker.matchesItemAndName(stack)) {
                  this.reopenRequested = true;
               }
            }
         }
      }
   }

   public void onInventoryMouseClick(
      MultiPlayerGameModeHandleInventoryMouseClickEvent event
   ) {
      Screen screen = ClientAccess.mc().screen;
      if (InventoryUtils.isEnderChestScreen(screen)
         && !this.handlingReturnClick) {
         AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
         int clickedSlotId = event.getSlotId();
         if (clickedSlotId < 0 || clickedSlotId >= menu.slots.size()) {
            return;
         }
         Slot slot = menu.getSlot(clickedSlotId);
         ShulkerReturnController.TrackedShulker trackedShulker = new ShulkerReturnController.TrackedShulker(
            getTrackedItem(slot), (Component)slot.getItem().get(DataComponents.CUSTOM_NAME), event.getSlotId()
         );
         int clickedSlot = event.getSlotId();
         if (this.isPlayerInventorySlot(clickedSlot)) {
            ItemStack clickedStack = slot.getItem();
            TagKey shulkerTag = ItemTags.SHULKER_BOXES;
            if (clickedStack.is(shulkerTag)) {
//#if MC_1_21_11
               if (event.getClickType() == ClickType.SWAP) {
//#else
               if (event.getContainerInput() == ContainerInput.SWAP) {
//#endif
                  if (event.getButton() < (9)) {
                     this.pendingShulkers.add(trackedShulker);
                  }
               }

//#if MC_1_21_11
               if (event.getClickType() == ClickType.QUICK_MOVE) {
//#else
               if (event.getContainerInput() == ContainerInput.QUICK_MOVE) {
//#endif
                  this.pendingShulkers.add(trackedShulker);
               }

//#if MC_1_21_11
               if (event.getClickType() == ClickType.PICKUP) {
//#else
               if (event.getContainerInput() == ContainerInput.PICKUP) {
//#endif
                  // Only cancel the entry that matches the clicked stack; the
                  // old code always dropped the queue head, even for an
                  // unrelated shulker.
                  TrackedShulker pendingShulker = this.pendingShulkers.peek();
                  if (pendingShulker != null && pendingShulker.matchesItemAndName(clickedStack)) {
                     this.pendingShulkers.poll();
                  }
               }

               return;
            }
         }
      }
   }

   private static Item getTrackedItem(Slot slot) {
      return slot.getItem().getItem();
   }

   private int findTrackedShulkerSlot(ShulkerReturnController.TrackedShulker trackedShulker) {
      AbstractContainerMenu menu = ClientAccess.mc().player.containerMenu;
      int slotIndex = 27;
      while (true) {
         // Custom menus can be shorter than a real ender chest; reading past
         // the slot list used to throw IndexOutOfBounds.
         if (slotIndex > (62) || slotIndex >= menu.slots.size()) {
            return -1;
         }

         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (trackedShulker.matchesItemAndName(stack)) {
            return slotIndex;
         }

         slotIndex++;
      }
   }

   public boolean hasReturnedThisTick() {
      return this.returnedThisTick;
   }

   private void swapSlotsInContainerMenu(int firstSlot, int secondSlot) {
      // InventoryUtils.swapSlotsWithPickup() bails out while a container
      // screen is open; the return flow is exactly that case.
//#if MC_1_21_11
      ClickType pickupType = ClickType.PICKUP;
//#else
      ContainerInput pickupType = ContainerInput.PICKUP;
//#endif
      InventoryUtils.clickSlot(firstSlot, 0, pickupType);
      InventoryUtils.clickSlot(secondSlot, 0, pickupType);
      if (!InventoryUtils.getCarriedStack().isEmpty()) {
         InventoryUtils.clickSlot(firstSlot, 0, pickupType);
      }
   }

   /** Drops in-flight return tracking and the pending reopen on disable. */
   public void reset() {
      this.trackedShulkers.clear();
      this.pendingShulkers.clear();
      this.reopenRequested = false;
      this.handlingReturnClick = false;
      this.returnedThisTick = false;
      this.leftEnderChest = false;
   }

   public void reopenRequestedShulker() {
      if (!this.reopenRequested) {
         return;
      }
      BlockPos position = this.findReopenPosition();
      if (position != null) {
         Direction fallbackDirection = Direction.UP;
         Direction direction = (Direction)BlockInteractionUtils.getStrictDirectionsOrFallback(position, fallbackDirection).getFirst();

         double hitOffset = 0.5D;
         BlockHitResult hitResult = new BlockHitResult(position.getCenter().relative(direction, hitOffset), direction, position, false);
         ClientAccess.mc().player.closeContainer();
         InteractionHand interactionHand = InteractionHand.MAIN_HAND;
         PacketSender.sendUseItemOn(interactionHand, hitResult);
         SwingInteractionManager swingManager = ClientContext.swingManager;
         InteractionHand swingHand = InteractionHand.MAIN_HAND;
         SwingAction swingType = SwingAction.INTERACT;
         swingManager.swing(swingHand, swingType);
         RotationManager rotationManager = ClientContext.rotationManager;

         float[] rotations = RotationManager.getRotationsToBlock(position);
         rotationManager.requestRotation(rotations, 250);
      }
      this.reopenRequested = false;
   }

   private BlockPos findReopenPosition() {
      BlockPos lastInteracted = ChestStealerModule.getLastInteractedBlock(this.module);
      if (lastInteracted != null && this.isWithinReopenRange(lastInteracted)
         && ClientAccess.mc().level.getBlockState(lastInteracted).is(Blocks.ENDER_CHEST)) {
         return lastInteracted;
      }
      BlockPos nearest = null;
      double nearestDistance = Double.MAX_VALUE;
      WorldStateManager containerTracker = ClientContext.worldStateManager;
      for (BlockEntity blockEntity : containerTracker.getBlockEntities()) {
         if (!(blockEntity instanceof EnderChestBlockEntity)) {
            continue;
         }
         BlockPos candidate = blockEntity.getBlockPos();
         LocalPlayer player = ClientAccess.mc().player;
         Vec3 eyePosition = player.getEyePosition();
         Vec3 center = candidate.getCenter();
         double distance = eyePosition.distanceTo(center);
         if (distance <= 5.0D && distance < nearestDistance) {
            nearestDistance = distance;
            nearest = candidate;
         }
      }
      return nearest;
   }

   private boolean isWithinReopenRange(BlockPos position) {
      LocalPlayer player = ClientAccess.mc().player;
      Vec3 eyePosition = player.getEyePosition();
      Vec3 center = position.getCenter();
      return eyePosition.distanceTo(center) <= 5.0D;
   }

   public void tick() {
      this.returnedThisTick = false;
      Screen screen = ClientAccess.mc().screen;
      if (!InventoryUtils.isEnderChestScreen(screen)) {
         this.leftEnderChest = true;
         while (!this.pendingShulkers.isEmpty()) {
            this.trackedShulkers.add(this.pendingShulkers.poll());
         }
      } else if (!this.trackedShulkers.isEmpty() && this.leftEnderChest) {
         if (!this.module.hasScreenOpenTimedOut()) {
            return;
         }
         if (ClientAccess.mc().player.containerMenu instanceof ChestMenu menu) {
            if (menu.getRowCount() == (3)) {
               // A carried stack would merge into the return swap instead of
               // being swapped; wait until the cursor is empty.
               if (!menu.getCarried().isEmpty()) {
                  return;
               }
               this.handlingReturnClick = true;
               try {
                  Iterator<TrackedShulker> trackedIterator = this.trackedShulkers.iterator();
                  while (trackedIterator.hasNext()) {
                     TrackedShulker selectedShulker = trackedIterator.next();
                     int matchingSlot = this.findTrackedShulkerSlot(selectedShulker);
                     if (matchingSlot == -1) {
                        continue;
                     }
                     boolean hotbarReturn = matchingSlot >= (54)
                        && matchingSlot <= (62);
                     // Each return costs one swap click or three pickup
                     // clicks; checking once before the loop could overshoot
                     // the click limit.
                     InventoryStateManager clickCoordinator = ClientContext.inventoryStateManager;
                     int requiredClicks = hotbarReturn ? 1 : 3;
                     if (InventoryStateManager.wouldReachClickLimit(clickCoordinator, requiredClicks)) {
                        break;
                     }
                     int originalSlot = selectedShulker.slotIndex();
                     if (hotbarReturn) {
                        int hotbarSlot = matchingSlot - (54);
                        InventoryUtils.swapWithHotbarSlot(originalSlot, hotbarSlot);
                     } else {
                        this.swapSlotsInContainerMenu(matchingSlot, originalSlot);
                     }

                     this.returnedThisTick = true;
                     this.leftEnderChest = false;
                     // Only drop shulkers that were actually returned; the
                     // rest must be retried on the next ender chest open.
                     trackedIterator.remove();
                  }
               } finally {
                  this.handlingReturnClick = false;
               }
            }
         }
      }
   }

   private record TrackedShulker(
      Item item,
      Component customName,
      int slotIndex
   ) {
      public boolean matchesItemAndName(ItemStack stack) {
         if (stack.getItem() != this.item) {
            return false;
         }
         Object stackName = stack.get(DataComponents.CUSTOM_NAME);
         return Objects.equals(stackName, this.customName);
      }

   }
}

