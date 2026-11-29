//#if MC_1_21_11
package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;

public class AutoMLGModule extends Module {
   private final Setting<ModeChoice> modeSetting;
   private final Setting<Float> thresholdSetting;
   private final Setting<Boolean> anchorSetting;
   private final Setting<Boolean> pickUpSetting;
   private final ElapsedTimer placeTimer;
   private BlockPos placedPosition;

   public AutoMLGModule() {
      super("AutoMLG", "Places blocks below you to prevent fall damage.", ModuleCategory.COMBAT, new String[0]);
      this.modeSetting = this.add(new EnumSetting<>("Mode", ModeChoice.WATER));
      this.thresholdSetting = this.add(new NumberSetting<>("Threshold", 4.0F, 3.0F, 15.0F));
      this.anchorSetting = this.add(new BooleanSetting("AnchorPlayer", false));
      this.pickUpSetting = this.add(new BooleanSetting("PickUp", false));
      this.placeTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (this.pickUpSetting.getValue()) {
         this.tryPickUp(player);
      }

      if (player.onGround()
         || player.getDeltaMovement().y >= 0.0D
         || player.isInWater()
         || player.isInLava()
         || player.fallDistance < this.thresholdSetting.getValue()) {
         return;
      }
      if (!this.placeTimer.hasElapsed(50L)) {
         return;
      }

      BlockPos belowPosition = this.findPlacement(player);
      if (belowPosition == null) {
         return;
      }

      Item item = this.getModeItem();
      InventoryUtils.SwapSlot itemSlot = InventoryUtils.findSwapSlot(item, false);
      if (!itemSlot.isFound()) {
         return;
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      InventoryUtils.swapTo(itemSlot);
      boolean placed;
      if (this.modeSetting.getValue() == ModeChoice.WATER) {
         BlockHitResult hitResult = new BlockHitResult(belowPosition.getCenter(), Direction.UP, belowPosition, false);
         placed = ClientAccess.cnclientMinecraft.gameMode.useItemOn(
            player, InteractionHand.MAIN_HAND, hitResult
         ).consumesAction();
      } else {
         Direction placementFace = BlockInteractionUtils.findSupportDirection(belowPosition, false);
         placed = placementFace != null && BlockInteractionUtils.placeBlockIgnoringCrystals(
            belowPosition,
            belowPosition.getCenter(),
            placementFace,
            false,
            InteractionHand.MAIN_HAND,
            itemSlot.getStack()
         );
      }
      InventoryUtils.swapBack(previousSlot, itemSlot);

      if (placed) {
         this.placedPosition = belowPosition;
         this.placeTimer.reset();
      }
   }

   private BlockPos findPlacement(LocalPlayer player) {
      BlockPos position = player.blockPosition().below();
      if (!this.anchorSetting.getValue()) {
         double velocityX = player.getDeltaMovement().x;
         double velocityZ = player.getDeltaMovement().z;
         BlockPos lead = BlockPos.containing(
            player.getX() + velocityX * 2.0D,
            player.getY() - 1.0D,
            player.getZ() + velocityZ * 2.0D
         );
         if (ClientAccess.cnclientMinecraft.level.getBlockState(lead).canBeReplaced()) {
            position = lead;
         }
      }
      return ClientAccess.cnclientMinecraft.level.getBlockState(position).canBeReplaced() ? position : null;
   }

   private Item getModeItem() {
      return switch (this.modeSetting.getValue()) {
         case WATER -> Items.WATER_BUCKET;
         case SLIME -> Items.SLIME_BLOCK;
         case HONEY -> Items.HONEY_BLOCK;
         case COBWEB -> Items.COBWEB;
         case HAY -> Items.HAY_BLOCK;
      };
   }

   private void tryPickUp(LocalPlayer player) {
      if (this.placedPosition == null || !player.onGround()) {
         return;
      }
      if (!ClientAccess.cnclientMinecraft.level.getBlockState(this.placedPosition).is(net.minecraft.world.level.block.Blocks.WATER)) {
         this.placedPosition = null;
         return;
      }

      InventoryUtils.SwapSlot bucketSlot = InventoryUtils.findSwapSlot(Items.BUCKET, false);
      if (!bucketSlot.isFound()) {
         this.placedPosition = null;
         return;
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      InventoryUtils.swapTo(bucketSlot);
      BlockHitResult hitResult = new BlockHitResult(
         this.placedPosition.getCenter(), Direction.UP, this.placedPosition, false
      );
      ClientAccess.cnclientMinecraft.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hitResult);
      InventoryUtils.swapBack(previousSlot, bucketSlot);
      this.placedPosition = null;
   }

   private enum ModeChoice implements NamedEntry {
      WATER("Water"),
      SLIME("Slime"),
      HONEY("Honey"),
      COBWEB("Cobweb"),
      HAY("Hay");

      private final String displayName;

      ModeChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
//#endif
