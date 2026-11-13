/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoBowReleaseModule extends Module {
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> crossbowSetting;
   private boolean releasedDuringUse;

   public AutoBowReleaseModule() {
      super("AutoBowRelease", "Shoots your bow automatically.", ModuleCategory.COMBAT, new String[]{"bowspam"});
      this.delaySetting = this.add(new NumberSetting<>("Delay", 5, 2, 20));
      this.crossbowSetting = this.add(new BooleanSetting("Crossbow", false));
   }

   @EventHandler
   private void onPlayerTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }

      ArrowsModule arrows = (ArrowsModule)ClientContext.getModule(ArrowsModule.class);

      if (arrows != null && arrows.isAutoShooting()) {
         return;
      }
      if (!this.hasArrowAccess()
         || ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }

      if (this.crossbowSetting.getValue() && this.fireFirstChargedCrossbow()) {
         return;
      }

      this.releaseBowIfReady();
   }

   private void releaseBowIfReady() {
      if (!ClientAccess.cnclientMinecraft.player.isUsingItem()) {
         KeyMapping useKey = ClientAccess.cnclientMinecraft.options.keyUse;
         if (!useKey.isDown()) {
            this.releasedDuringUse = false;
         }
      }

      if (!this.hasArrowAccess()) {
         return;
      }

      if (!this.isBowReadyToRelease()) {
         return;
      }

      ClientAccess.cnclientMinecraft.gameMode.releaseUsingItem(ClientAccess.cnclientMinecraft.player);
      KeyMapping useKey = ClientAccess.cnclientMinecraft.options.keyUse;
      if (useKey.isDown()) {
         InteractionHand usedHand = ClientAccess.cnclientMinecraft.player.getUsedItemHand();
         PacketSender.sendUseItem(usedHand);
         InteractionHand swingHand = InteractionHand.MAIN_HAND;
         PacketSender.sendSwing(swingHand);
      }
      this.releasedDuringUse = true;
   }

   private boolean fireFirstChargedCrossbow() {
      for (InteractionHand hand : InteractionHand.values()) {
         ItemStack stack = ClientAccess.cnclientMinecraft.player.getItemInHand(hand);
         Item crossbowItem = Items.CROSSBOW;

         if (stack.is(crossbowItem) && CrossbowItem.isCharged(stack)) {
            PacketSender.sendUseItem(hand);
            InteractionHand swingHand = InteractionHand.MAIN_HAND;
            PacketSender.sendSwing(swingHand);
            return true;
         }
      }

      return false;
   }

   private boolean hasArrowAccess() {
      if (ClientAccess.cnclientMinecraft.player.isCreative()) {
         return true;
      }

      Predicate<ItemStack> arrowPredicate = candidate -> {
         return candidate.getItem() instanceof ArrowItem;
      };

      return InventoryUtils.countItems(arrowPredicate) > 0;
   }

   private boolean isBowReadyToRelease() {
      int releaseTicks = this.getReleaseTicks();

      if (!ClientAccess.cnclientMinecraft.player.isUsingItem()) {
         return false;
      }

      int useTicks = ClientAccess.cnclientMinecraft.player.getTicksUsingItem();
      if (useTicks < releaseTicks) {
         return false;
      }

      ItemStack useStack = ClientAccess.cnclientMinecraft.player.getUseItem();
      Item bowItem = Items.BOW;

      return useStack.is(bowItem);
   }

   public int getReleaseTicks() {
      return this.delaySetting.getValue() + (this.releasedDuringUse ? 0 : 1);
   }

   public int getInitialReleaseTicks() {
      return this.delaySetting.getValue() + 1;
   }
}
