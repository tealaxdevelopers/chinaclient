package dev.tealaxdev.china.client.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.managers.SwingInteractionManager;
import dev.tealaxdev.china.client.managers.InputOverrideManager;
import dev.tealaxdev.china.client.modules.movement.FireworksModule;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class FireworksCommand extends Command {
   private static FireworksModule fireworksModule;
   private int launchTicksRemaining;

   public FireworksCommand() {
      super("fireworks");
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   /**
    * Resolved lazily: a static snapshot taken at class load could run before
    * the module registry is populated and stay null forever.
    */
   private static FireworksModule fireworks() {
      FireworksModule resolved = fireworksModule;
      if (resolved == null) {
         resolved = ClientContext.getModule(FireworksModule.class);
         fireworksModule = resolved;
      }
      return resolved;
   }

   private void useRocket() {
      int selectedSlot;
      int rocketSlot;
      boolean useInventorySwap;
      rocketSlotSelection: {
         selectedSlot = InventoryUtils.getSelectedSlot();
         Item rocketItem = Items.FIREWORK_ROCKET;
         rocketSlot = InventoryUtils.findHotbarSlot(rocketItem);
         Item inventoryRocketItem = Items.FIREWORK_ROCKET;
         int inventoryRocketSlot = InventoryUtils.findMenuSlot(inventoryRocketItem);
         useInventorySwap = false;
         if (rocketSlot != -1) {
            LocalPlayer usingItemPlayer = ClientAccess.mc().player;
            if (!usingItemPlayer.isUsingItem()) {
               break rocketSlotSelection;
            }

            LocalPlayer usedHandPlayer = ClientAccess.mc().player;
            if (usedHandPlayer.getUsedItemHand() != InteractionHand.MAIN_HAND) {
               break rocketSlotSelection;
            }
         }

         rocketSlot = inventoryRocketSlot;
         useInventorySwap = true;
      }

      this.withTemporaryRocketSlot(selectedSlot, rocketSlot, useInventorySwap, () -> {
         FireworksModule module = fireworks();
         if (module != null) {
            ElapsedTimer rocketUseTimer = module.rocketUseTimer;
            rocketUseTimer.reset();
         }
         MultiPlayerGameMode gameMode = ClientAccess.mc().gameMode;
         LocalPlayer player = ClientAccess.mc().player;
         InteractionHand useHand = InteractionHand.MAIN_HAND;
         gameMode.useItem(player, useHand);
         SwingInteractionManager swingManager = ClientContext.swingManager;
         InteractionHand swingHand = InteractionHand.MAIN_HAND;
         SwingAction swingAction = SwingAction.INTERACT;
         swingManager.swing(swingHand, swingAction);
      });
   }

   @Override
   public void exec(LiteralArgumentBuilder builder) {
      builder.then(Command.literal("launch").executes(context -> {
         this.launchTicksRemaining = 3;
         return 1;
      }));
   }

   private void withTemporaryRocketSlot(int selectedSlot, int rocketSlot, boolean useInventorySwap, Runnable useRocket) {
      if (rocketSlot != -1) {
         if (useInventorySwap) {
            int menuSlot = InventoryUtils.toMenuSlot(rocketSlot);
            InventoryUtils.swapIntoSelectedSlot(menuSlot);
            try {
               useRocket.run();
            } finally {
               // Restore the hotbar even when using the rocket fails.
               InventoryUtils.swapIntoSelectedSlot(InventoryUtils.toMenuSlot(rocketSlot));
            }
         } else {
            InventoryUtils.selectHotbarSlot(rocketSlot);
            try {
               useRocket.run();
            } finally {
               InventoryUtils.selectHotbarSlot(selectedSlot);
            }
         }
      }
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerPreTickEvent event) {
      if (this.launchTicksRemaining > 0) {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null) {
            this.launchTicksRemaining = 0;
            return;
         }
         this.launchTicksRemaining--;
         InputOverrideManager inputOverrides = ClientContext.inputOverrides;
         if (inputOverrides != null) {
            inputOverrides.requestJump(true);
         }
         if (!player.onGround()) {
            this.useRocket();
            this.launchTicksRemaining = 0;
         }
      }
   }
}
