package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.settings.NamedEntry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
public enum CrystalDamagePolicy implements ClientAccess, NamedEntry {
   PLACE("Place"),
   HIT("Hit");
   private final String displayName;
   private static AutoCrystalModule autoCrystal;
   private static AutoCrystalModule getAutoCrystal() {
      if (autoCrystal == null) autoCrystal = (AutoCrystalModule)ClientContext.getModule(AutoCrystalModule.class);
      return autoCrystal;
   }
   CrystalDamagePolicy(String displayName) {
      this.displayName = displayName;
   }

   public double getMinimumDamage(LivingEntity target) {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return 0.0;
      if (!ac.obsidianDropNearTarget && !ac.quiverThreatActive) {
         if (ac.isFacePlaceEnabled()) {
            float health = EntityUtils.getHealthWithAbsorption(target);

            Float healthLimit = ac.facePlaceHealthSetting.getValue();
            if (health <= healthLimit) {
               return 0.6;
            }

            if (target instanceof Player player) {
               float armor = InventoryUtils.getLowestArmorDurabilityPercent(player);

               Integer armorLimit = ac.facePlaceArmorThresholdSetting.getValue();
               if (armor <= armorLimit.intValue()) {
                  return 0.6;
               }
            }

            if (target.isUsingItem()) {
               ItemStack activeStack = target.getUseItem();
               Item shield = Items.SHIELD;
               if (activeStack.is(shield)) {
                  if (ac.facePlaceShieldBreakerSetting.getValue()) {
                     return 0.6;
                  }
               }
            }
         }

         BlockState stateSnapshot = ClientAccess.cnclientMinecraft.level.getBlockState(target.blockPosition());
         Block portal = Blocks.NETHER_PORTAL;
         if (stateSnapshot.is(portal)) {
            return 0.6;
         }

         double placeMinimum = (ac.minPlaceDamageSetting.getValue()).floatValue();

         double hitMinimum = (ac.minBreakDamageSetting.getValue()).floatValue();

         if (ac.minPlaceDamageSetting.shouldDisplayBoundaryLabel()) {
            placeMinimum = EntityUtils.getHealthWithAbsorption(target);
         }

         if (ac.shouldIgnoreMiningBlock()) {
            double miningMinimum = ac.alwaysIgnoreMiningSetting.getValue() ? 0.6 : 5.0;

            placeMinimum = Math.min(placeMinimum, miningMinimum);
            hitMinimum = 3.0;
         }

         double selectedMinimum = this == HIT ? hitMinimum : placeMinimum;
         double targetHealth = EntityUtils.getHealthWithAbsorption(target);
         return Math.min(selectedMinimum, targetHealth);
      } else {
         return 0.1;
      }
   }
   public double getMaximumSelfDamage() {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return 999.0;
      if (ac.isSelfInvulnerable()) {
         return 999.0;
      }

      Float selectedMaximum;
      if (this == HIT) {
         selectedMaximum = ac.maxBreakSelfDamageSetting.getValue();
      } else {
         selectedMaximum = ac.maxPlaceSelfDamageSetting.getValue();
      }

      return selectedMaximum.floatValue();
   }

   public boolean shouldRejectDamage(
      LivingEntity target, double selfDamage, double targetDamage, CrystalLethality lethality
   ) {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return false;
      Item totem = Items.TOTEM_OF_UNDYING;

      boolean holdingTotem = ClientAccess.cnclientMinecraft.player.isHolding(totem);

      if (ac.isSelfInvulnerable()) {
         selfDamage = 0.0;
      }

      if (ac.forceSuicideSetting.getValue()) {
         return false;
      }

      if (selfDamage >= EntityUtils.getPlayerHealthWithAbsorption()) {
         if (ac.antiSuicideSetting.getValue()) {
            if (!lethality.isKill() || !holdingTotem) {
               return true;
            }
         }
      }

      if (this == HIT) {
         if (lethality.isIntersection()) {
            return false;
         }
      }

      if (lethality.isKill()) {
         return false;
      }

      if (this == PLACE && selfDamage > 0.0) {
         double damageRatio = targetDamage / selfDamage;

         Float minimumRatio = ac.placeDamageRatioSetting.getValue();
         if (damageRatio < minimumRatio.floatValue()) {
            return true;
         }
      }

      if (!(targetDamage >= EntityUtils.getHealthWithAbsorption(target))) {
         if (!(targetDamage >= this.getMinimumDamage(target))) {
            return true;
         }

         if (!(selfDamage <= this.getMaximumSelfDamage())) {
            return true;
         }
      }

      return false;
   }

   @Override
   public String getName() {
      return this.displayName;
   }
}

