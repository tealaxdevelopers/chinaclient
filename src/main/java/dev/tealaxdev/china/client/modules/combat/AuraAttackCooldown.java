package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class AuraAttackCooldown implements ClientAccess {
   private final AuraModule aura;

   public AuraAttackCooldown(AuraModule aura) {
      this.aura = aura;
   }

   public float getAttackStrength(ItemStack stack) {
      double elapsedTicks = ((PlayerState)ClientAccess.mc().player).cnclient$getLastAttackedTicksServer()
         + MathConstants.ONE_HALF;
      if (this.aura.tPSSyncSetting.getValue()) {
         // attackStrengthTicker advances on server ticks; the client counter
         // advances at 20 tps. Scale the elapsed ticks instead of subtracting
         // (20 - tickRate) from the partial tick, which went negative.
         ServerStateManager tickManager = ClientContext.serverStateManager;
         float tickRate = tickManager.getTickRate();
         if (tickRate <= 0.0F) {
            tickRate = 20.0F;
         }
         elapsedTicks *= Mth.clamp(tickRate / 20.0F, 0.05F, 1.0F);
      }

      LocalPlayer attackSpeedPlayer = ClientAccess.mc().player;
      Holder attackSpeedAttribute = Attributes.ATTACK_SPEED;
      double attackSpeed = attackSpeedPlayer.getAttributeBaseValue(attackSpeedAttribute);
      double effectiveSpeed = attackSpeed;
      DataComponentType<ItemAttributeModifiers> modifierType = DataComponents.ATTRIBUTE_MODIFIERS;
      ItemAttributeModifiers modifiers = stack.get(modifierType);
      Item mace = Items.MACE;
      if (stack.is(mace) && PlayerStateUtils.getTrackedFallDistance() > 1.0F) {
         effectiveSpeed = attackSpeed;
      } else if (modifiers != null) {
         Holder modifierAttribute = Attributes.ATTACK_SPEED;
         List modifierEntries = modifiers.modifiers();
         effectiveSpeed = ItemAttributeUtils.applyModifiers(modifierAttribute, attackSpeed, modifierEntries);
      }
      if (!(effectiveSpeed > 0.0D)) {
         // A modifier chain that cancels attack speed would make the cooldown
         // infinite and Aura would wait forever; fall back to the base speed.
         effectiveSpeed = attackSpeed;
      }
      if (!(effectiveSpeed > 0.0D)) {
         return 1.0F;
      }
      double attackPeriod = 1.0D / effectiveSpeed;
      float attackTicks = (float)(attackPeriod * 20.0D);
      float strength = (float)(elapsedTicks / attackTicks);
      return Mth.clamp(strength, 0.0F, 1.0F);
   }

   public float getSlotAttackStrength(InventoryUtils.SwapSlot slot) {
      ItemStack stack;
      if (!slot.isFound()) {
         stack = ClientAccess.mc().player.getMainHandItem();
      } else {
         stack = slot.getStack();
      }
      return this.getAttackStrength(stack);
   }
}
