package dev.tealaxdev.china.client.commands;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.settings.NamedEntry;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif

public class InventoryCommand extends Command {

   private int openInventory(CommandContext context) {
//#if MC_1_21_11
//#else
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null) {
         return 0;
      }
//#endif
      MultiPlayerGameMode gameMode = ClientAccess.cnclientMinecraft.gameMode;
//#if MC_1_21_11
      if (gameMode.isServerControlledInventory()) {
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
//#else
      if (gameMode != null && gameMode.isServerControlledInventory()) {
//#endif
         player.sendOpenInventory();
         return 1;
      } else {
//#if MC_1_21_11
         InventoryScreen inventoryScreen = new InventoryScreen(ClientAccess.cnclientMinecraft.player);
//#else
         InventoryScreen inventoryScreen = new InventoryScreen(player);
//#endif
         this.scheduleScreenChange(inventoryScreen);
         return 1;
      }
   }

   public InventoryCommand() {
      super("inventory");
   }

   @Override
   public void exec(LiteralArgumentBuilder root) {

      LiteralArgumentBuilder openBuilder = Command.literal("open");
      com.mojang.brigadier.Command<Object> openExecutor = this::openInventory;
      ArgumentBuilder openAction = openBuilder.executes(openExecutor);
      root.then(openAction);

      LiteralArgumentBuilder closeBuilder = Command.literal("close");
      com.mojang.brigadier.Command<Object> closeExecutor = this::closeInventory;
      ArgumentBuilder closeAction = closeBuilder.executes(closeExecutor);
      root.then(closeAction);

      LiteralArgumentBuilder clickBuilder = Command.literal("click");

      IntegerArgumentType slotType = IntegerArgumentType.integer();
      RequiredArgumentBuilder slotBuilder = Command.argument("slot", slotType);

      IntegerArgumentType buttonType = IntegerArgumentType.integer(0);
      RequiredArgumentBuilder buttonBuilder = Command.argument("button", buttonType);

      EnumArgumentType clickTypeArgument = new EnumArgumentType(InventoryCommand.ClickAction.class);
      RequiredArgumentBuilder typeBuilder = Command.argument("type", clickTypeArgument);
      com.mojang.brigadier.Command<Object> clickExecutor = this::clickInventory;
      ArgumentBuilder typeAction = typeBuilder.executes(clickExecutor);
      ArgumentBuilder buttonWithType = buttonBuilder.then(typeAction);
      ArgumentBuilder slotWithButton = slotBuilder.then(buttonWithType);
      ArgumentBuilder clickWithSlot = clickBuilder.then(slotWithButton);
      root.then(clickWithSlot);
   }

   private int clickInventory(CommandContext context) {

      int slot = (Integer)context.getArgument("slot", Integer.class);

      int button = (Integer)context.getArgument("button", Integer.class);

      InventoryCommand.ClickAction clickAction = (InventoryCommand.ClickAction)context.getArgument("type", InventoryCommand.ClickAction.class);
//#if MC_1_21_11
      ClickType clickType = clickAction.getClickType();
//#else
      ContainerInput clickType = clickAction.getContainerInput();
//#endif

      try {
         InventoryUtils.clickSlot(slot, button, clickType);
      } catch (Throwable failure) {
         StringBuilder message = new StringBuilder();

         message.append("Failed to click in inventory due to: ");
         if (failure instanceof ReportedException) {
            Throwable cause = failure.getCause();
//#if MC_1_21_11
            String causeMessage = cause.getMessage();
//#else
            String causeMessage = cause != null ? cause.getMessage() : failure.getMessage();
//#endif
            message.append(causeMessage);
         } else {
            String failureMessage = failure.getMessage();
            message.append(failureMessage);
         }

         String text = message.toString();
         Component failureMessage = Component.nullToEmpty(text);
         MessageSignature failureSignature = ChatUtils.DEFAULT_SIGNATURE;
         ChatUtils.MessagePriority failurePriority = ChatUtils.MessagePriority.HIGH;
         ChatUtils.printChat(failureMessage, failureSignature, failurePriority);
      }

      return 1;
   }

   private int closeInventory(CommandContext context) {
      Minecraft minecraft = ClientAccess.cnclientMinecraft;
      minecraft.setScreen(null);
      return 1;
   }

   public enum ClickAction implements NamedEntry {
//#if MC_1_21_11
      PICKUP(ClickType.PICKUP, "pickup"),
      QUICK_MOVE(ClickType.QUICK_MOVE, "quick_move"),
      SWAP(ClickType.SWAP, "swap"),
      CLONE(ClickType.CLONE, "clone"),
      THROW(ClickType.THROW, "throw"),
      QUICK_CRAFT(ClickType.QUICK_CRAFT, "quick_craft"),
      PICKUP_ALL(ClickType.PICKUP_ALL, "pickup_all");
//#else
      PICKUP(ContainerInput.PICKUP, "pickup"),
      QUICK_MOVE(ContainerInput.QUICK_MOVE, "quick_move"),
      SWAP(ContainerInput.SWAP, "swap"),
      CLONE(ContainerInput.CLONE, "clone"),
      THROW(ContainerInput.THROW, "throw"),
      QUICK_CRAFT(ContainerInput.QUICK_CRAFT, "quick_craft"),
      PICKUP_ALL(ContainerInput.PICKUP_ALL, "pickup_all");
//#endif

//#if MC_1_21_11
      private final ClickType clickType;
//#else
      private final ContainerInput clickType;
//#endif
      private final String argumentName;

//#if MC_1_21_11
      public ClickType getClickType() {
//#else
      public ContainerInput getContainerInput() {
//#endif
         return this.clickType;
      }

      @Override
      public String getName() {
         return this.argumentName;
      }

//#if MC_1_21_11
      ClickAction(ClickType clickType, String argumentName) {
//#else
      ClickAction(ContainerInput clickType, String argumentName) {
//#endif
         this.clickType = clickType;
         this.argumentName = argumentName;
      }

   }
}

