package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.utils.network.InteractPacketUtils;
import dev.tealaxdev.china.client.utils.network.PacketSender;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

public class AntiWeaknessModule extends Module {
   private final Setting<Integer> delaySetting;
   private final ElapsedTimer swapTimer;
   private boolean reentrant;

   public AntiWeaknessModule() {
      super("AntiWeakness", "Swaps to a weapon when weakness would reduce your damage.", ModuleCategory.COMBAT, new String[0]);
      this.delaySetting = this.add(new NumberSetting<>("Delay", 100, 0, 1000).withUnit("ms"));
      this.swapTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onAttack(PacketEvent.Send event) {
      if (this.isWorldUnavailable() || this.reentrant) {
         return;
      }
      // 26.1.2 carries ATTACK in its own packet; older mappings keep it on the interact packet.
      boolean dedicatedAttackPacket = event.getPacket() instanceof ServerboundAttackPacket;
      if (!dedicatedAttackPacket) {
         if (!(event.getPacket() instanceof ServerboundInteractPacket packet)) {
            return;
         }
         if (InteractPacketUtils.getAction(packet) != InteractPacketUtils.Action.ATTACK) {
            return;
         }
      }
      if (!this.swapTimer.hasElapsed(this.delaySetting.getValue().longValue())) {
         return;
      }

      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      ItemStack heldStack = player.getMainHandItem();
      if (this.isWeapon(heldStack)) {
         return;
      }

      MobEffectInstance weakness = player.getEffect(MobEffects.WEAKNESS);
      if (weakness == null) {
         return;
      }
      MobEffectInstance strength = player.getEffect(MobEffects.STRENGTH);
      if (strength != null && strength.getAmplifier() > weakness.getAmplifier()) {
         return;
      }

      InventoryUtils.SwapSlot weaponSlot = InventoryUtils.findSwapSlot(this::isWeapon, false);
      if (!weaponSlot.isFound() || weaponSlot.hand() == net.minecraft.world.InteractionHand.OFF_HAND) {
         return;
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      this.reentrant = true;
      try {
         InventoryUtils.swapTo(weaponSlot);
         // Reset before re-sending: the outgoing packet re-enters this handler
         // through PacketEvent.Send, and a hotbar swap would otherwise keep the
         // guard open long enough to recurse.
         this.swapTimer.reset();
         PacketSender.send(event.getPacket());
         event.cancel();
      } finally {
         InventoryUtils.swapBack(previousSlot, weaponSlot);
         this.reentrant = false;
      }
   }

   private boolean isWeapon(ItemStack stack) {
      return ItemUtils.isSword(stack) || ItemUtils.isAxe(stack) || stack.is(ItemTags.PICKAXES);
   }
}
