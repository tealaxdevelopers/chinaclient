package dev.tealaxdev.china.client.utils.combat;

import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;

import java.util.Comparator;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Items;

public final class TargetSelector implements ClientAccess {
   private boolean playersEnabled;
   private boolean neutralsEnabled;
   private boolean animalsEnabled;
   private boolean villagersEnabled;
   private boolean hostilesEnabled;
   private boolean crystalsEnabled;
   private boolean projectilesEnabled;
   private boolean vehiclesEnabled;
   private float wallRange;
   private float visibleRange;
   private boolean extraRangeEnabled;
   private boolean ignoreNamedEntities;
   private boolean requireArmor;
   private boolean ignoreInvisiblePlayers;
   private Comparator<Entity> comparator;
   private Predicate<Entity> predicate;

   public TargetSelector() {
      // Resolve the local player at compare time: the constructor can run while
      // no world is joined, and the player instance changes on respawn.
      this.comparator = (first, second) -> {
         LocalPlayer player = ClientAccess.mc().player;
         if (player == null) {
            return 0;
         }
         return Double.compare(player.distanceToSqr(first), player.distanceToSqr(second));
      };
   }

   public Entity select() {
      Entity selected = null;
      ClientLevel level = ClientAccess.mc().level;
      if (level == null || ClientAccess.mc().player == null) {
         return null;
      }

      for (Entity candidate : level.entitiesForRendering()) {
         if (!this.isEligible(candidate)) {
            continue;
         }
         if (selected == null || this.comparator.compare(candidate, selected) < 0) {
            selected = candidate;
         }
      }

      return selected;
   }

   /**
    * Runs the same filters {@link #select()} applies to every candidate.
    * Callers that hold a target across ticks (aura lock) use this to decide
    * whether the held target is still valid instead of re-running selection.
    *
    * @param candidate Entity to test
    * @return true if the entity would be considered for selection
    */
   public boolean isEligible(Entity candidate) {
      if (candidate == null || candidate.isRemoved() || candidate instanceof ExperienceOrb) {
         return false;
      }

      if (!WorldUtils.isTargetable(candidate) || !this.matchesTargetType(candidate)) {
         return false;
      }
      if (!(candidate instanceof Player) && candidate.hasCustomName() && this.ignoreNamedEntities) {
         return false;
      }
      if (candidate instanceof Player playerCandidate) {

         if (playerCandidate.isInvisible() && this.ignoreInvisiblePlayers) {
            return false;
         }
      }
      if (this.predicate != null && !this.predicate.test(candidate)) {
         return false;
      }

      boolean useExtraRange = this.extraRangeEnabled;
      double distance = WorldUtils.getEntityDistance(candidate, useExtraRange);
      float wallLimit = this.wallRange;
      float visibleLimit = this.visibleRange;
      if (distance > Math.max(visibleLimit, wallLimit)) {
         return false;
      }

      float rangeDifference = this.wallRange - this.visibleRange;
      boolean useVisibleRange = Math.abs(rangeDifference) <= 0.01D;
      if (!useVisibleRange) {
         useVisibleRange = RaycastUtils.hasVisibleEntitySample(candidate);
      }
      float applicableRange = useVisibleRange ? this.visibleRange : this.wallRange;
      return distance <= applicableRange;
   }

   private boolean matchesTargetType(Entity candidate) {
      if (candidate instanceof Player playerCandidate && this.playersEnabled) {

         if (this.isEligiblePlayer(playerCandidate)) {
            return true;
         }
      }
      return EntityUtils.isPassive(candidate) && this.animalsEnabled && !(candidate instanceof Villager)
         || candidate instanceof Villager && this.villagersEnabled
         || EntityUtils.isHostile(candidate) && this.hostilesEnabled
            && (!EntityUtils.isNeutral(candidate) || EntityUtils.isLookingAtPlayer(candidate))
         || !(candidate instanceof PiglinBrute) && candidate instanceof Piglin && this.neutralsEnabled
         || candidate instanceof NeutralMob && this.neutralsEnabled
         || candidate instanceof EndCrystal && this.crystalsEnabled
         || (candidate instanceof Fireball || candidate instanceof WindCharge || candidate instanceof ShulkerBullet)
            && this.projectilesEnabled
         || candidate instanceof VehicleEntity && this.vehiclesEnabled;
   }

   private boolean isEligiblePlayer(Player player) {
      if (this.requireArmor) {

         if (!PlayerStateUtils.hasArmor((LivingEntity)player)) {
            return false;
         }
      }

      return player.isAlive() && player.deathTime <= 0;
   }

   public TargetSelector withPlayers(boolean enabled) {
      this.playersEnabled = enabled;
      return this;
   }

   public TargetSelector withNeutrals(boolean enabled) {
      this.neutralsEnabled = enabled;
      return this;
   }

   public TargetSelector withAnimals(boolean enabled) {
      this.animalsEnabled = enabled;
      return this;
   }

   public TargetSelector withVillagers(boolean enabled) {
      this.villagersEnabled = enabled;
      return this;
   }

   public TargetSelector withHostiles(boolean enabled) {
      this.hostilesEnabled = enabled;
      return this;
   }

   public TargetSelector withCrystals(boolean enabled) {
      this.crystalsEnabled = enabled;
      return this;
   }

   public TargetSelector withProjectiles(boolean enabled) {
      this.projectilesEnabled = enabled;
      return this;
   }

   public TargetSelector withVehicles(boolean enabled) {
      this.vehiclesEnabled = enabled;
      return this;
   }

   public TargetSelector wallRange(float range) {
      this.wallRange = range;
      return this;
   }

   public TargetSelector range(float range) {
      this.visibleRange = range;
      this.wallRange = range;
      return this;
   }

   public TargetSelector visibleRange(float range) {
      this.visibleRange = range;
      return this;
   }

   public TargetSelector useExtraRange(boolean enabled) {
      this.extraRangeEnabled = enabled;
      return this;
   }

   public TargetSelector ignoreNamed(boolean enabled) {
      this.ignoreNamedEntities = enabled;
      return this;
   }

   public TargetSelector ignoreNakeds(boolean enabled) {
      this.requireArmor = enabled;
      return this;
   }

   public TargetSelector ignoreInvisibles(boolean enabled) {
      this.ignoreInvisiblePlayers = enabled;
      return this;
   }

   public TargetSelector sortBy(Comparator<Entity> comparator) {
      this.comparator = comparator;
      return this;
   }

   public TargetSelector filter(Predicate<Entity> predicate) {
      this.predicate = predicate;
      return this;
   }

   /**
    * Nearest enemy player holding up a shield within range. Shared by the
    * shield-breaking modules so both apply the same eligibility rules.
    *
    * @param player local player used for the distance check
    * @param range maximum distance in blocks
    * @return the closest shield-using player, or null when none is in range
    */
   public static Player findNearestShieldUser(LocalPlayer player, double range) {
      Player closest = null;
      double closestDistance = range;
      for (Player candidate : ClientAccess.mc().level.players()) {
         if (candidate == player
            || !candidate.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(candidate)) {
            continue;
         }
         if (!candidate.isUsingItem() || !candidate.getUseItem().is(Items.SHIELD)) {
            continue;
         }
         double distance = player.distanceTo(candidate);
         if (distance <= closestDistance) {
            closestDistance = distance;
            closest = candidate;
         }
      }
      return closest;
   }

}
