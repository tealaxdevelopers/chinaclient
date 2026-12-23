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
      return this.getMinimumDamage(target, null);
   }

   /**
    * Minimum damage the policy accepts for a target.
    *
    * @param target Living entity evaluated
    * @param snapshot Client-thread snapshot for the async scan, or {@code null}
    *        to read live state
    * @return Minimum accepted damage
    */
   public double getMinimumDamage(LivingEntity target, AutoCrystalScanSnapshot snapshot) {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return 0.0;
      AutoCrystalScanSnapshot.LivingSample sample = snapshot != null ? snapshot.sampleOf(target) : null;
      if (!ac.obsidianDropNearTarget && !ac.quiverThreatActive) {
         boolean facePlaceEnabled = snapshot != null ? snapshot.facePlaceEnabled() : ac.isFacePlaceEnabled();
         if (facePlaceEnabled) {
            float health = sample != null ? sample.health() : EntityUtils.getHealthWithAbsorption(target);

            Float healthLimit = ac.facePlaceHealthSetting.getValue();
            if (health <= healthLimit) {
               return 0.6;
            }

            if (target instanceof Player player) {
               float armor = sample != null
                  ? sample.lowestArmorDurabilityPercent()
                  : InventoryUtils.getLowestArmorDurabilityPercent(player);

               Integer armorLimit = ac.facePlaceArmorThresholdSetting.getValue();
               if (armor <= armorLimit.intValue()) {
                  return 0.6;
               }
            }

            boolean usingItem = sample != null ? sample.usingItem() : target.isUsingItem();
            if (usingItem) {
               ItemStack activeStack = sample != null ? sample.useItem() : target.getUseItem();
               Item shield = Items.SHIELD;
               if (activeStack.is(shield)) {
                  if (ac.facePlaceShieldBreakerSetting.getValue()) {
                     return 0.6;
                  }
               }
            }
         }

         BlockState feetState;
         if (sample != null) {
            feetState = sample.feetBlockState();
         } else {
            var portalLevel = ClientAccess.mc().level;
            feetState = portalLevel != null ? portalLevel.getBlockState(target.blockPosition()) : null;
         }
         if (feetState != null) {
            Block portal = Blocks.NETHER_PORTAL;
            if (feetState.is(portal)) {
               return 0.6;
            }
         }

         double placeMinimum = (ac.minPlaceDamageSetting.getValue()).floatValue();

         double hitMinimum = (ac.minBreakDamageSetting.getValue()).floatValue();

         if (ac.minPlaceDamageSetting.shouldDisplayBoundaryLabel()) {
            placeMinimum = sample != null ? sample.health() : EntityUtils.getHealthWithAbsorption(target);
         }

         boolean miningIgnore = snapshot != null ? snapshot.miningIgnore() : ac.shouldIgnoreMiningBlock();
         if (miningIgnore) {
            double miningMinimum = ac.alwaysIgnoreMiningSetting.getValue() ? 0.6 : 5.0;

            placeMinimum = Math.min(placeMinimum, miningMinimum);
            hitMinimum = 3.0;
         }

         double selectedMinimum = this == HIT ? hitMinimum : placeMinimum;
         double targetHealth = sample != null ? sample.health() : EntityUtils.getHealthWithAbsorption(target);
         return Math.min(selectedMinimum, targetHealth);
      } else {
         return 0.1;
      }
   }

   public double getMaximumSelfDamage() {
      return this.getMaximumSelfDamage(null);
   }

   /**
    * Maximum self damage the policy accepts.
    *
    * @param snapshot Client-thread snapshot for the async scan, or {@code null}
    *        to read live state
    * @return Maximum accepted self damage
    */
   public double getMaximumSelfDamage(AutoCrystalScanSnapshot snapshot) {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return 999.0;
      boolean selfInvulnerable = snapshot != null ? snapshot.selfInvulnerable() : ac.isSelfInvulnerable();
      if (selfInvulnerable) {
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
      return this.shouldRejectDamage(target, selfDamage, targetDamage, lethality, null);
   }

   /**
    * Damage policy check used by the async placement scan.
    *
    * @param target Living entity the placement damages
    * @param selfDamage Damage the local player would take
    * @param targetDamage Damage the target would take
    * @param lethality Lethality classification of the target damage
    * @param snapshot Client-thread snapshot, or {@code null} to read live state
    * @return {@code true} when the placement must be rejected
    */
   public boolean shouldRejectDamage(
      LivingEntity target, double selfDamage, double targetDamage, CrystalLethality lethality,
      AutoCrystalScanSnapshot snapshot
   ) {
      AutoCrystalModule ac = getAutoCrystal();
      if (ac == null) return false;
      Item totem = Items.TOTEM_OF_UNDYING;

      AutoCrystalScanSnapshot.LivingSample selfSample = snapshot != null ? snapshot.self() : null;
      var selfPlayer = ClientAccess.mc().player;
      boolean holdingTotem = selfSample != null
         ? selfSample.holdingTotem()
         : selfPlayer != null && selfPlayer.isHolding(totem);

      boolean selfInvulnerable = snapshot != null ? snapshot.selfInvulnerable() : ac.isSelfInvulnerable();
      if (selfInvulnerable) {
         selfDamage = 0.0;
      }

      if (ac.forceSuicideSetting.getValue()) {
         return false;
      }

      float selfHealth = selfSample != null ? selfSample.health() : EntityUtils.getPlayerHealthWithAbsorption();
      if (selfDamage >= selfHealth) {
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

      float targetHealth = snapshot != null && snapshot.sampleOf(target) != null
         ? snapshot.sampleOf(target).health()
         : EntityUtils.getHealthWithAbsorption(target);
      if (!(targetDamage >= targetHealth)) {
         if (!(targetDamage >= this.getMinimumDamage(target, snapshot))) {
            return true;
         }

         if (!(selfDamage <= this.getMaximumSelfDamage(snapshot))) {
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
