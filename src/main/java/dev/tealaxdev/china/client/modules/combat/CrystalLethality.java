package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

public enum CrystalLethality implements ClientAccess {
   NONE(false),
   INTERSECTION(false),
   POP(true),
   KILL(true);

   final boolean lethalDamage;

   CrystalLethality(boolean lethalDamage) {
      this.lethalDamage = lethalDamage;
   }

   public static CrystalLethality classifyLethality(
      LivingEntity target, double damage
   ) {
      return classifyLethality(target, damage, null);
   }

   /**
    * Snapshot-aware variant used by the async placement scan.
    *
    * @param target Living entity the damage applies to
    * @param damage Computed explosion damage
    * @param snapshot Client-thread snapshot, or {@code null} to read live state
    * @return Lethality classification for the damage
    */
   public static CrystalLethality classifyLethality(
      LivingEntity target, double damage, AutoCrystalScanSnapshot snapshot
   ) {
      AutoCrystalScanSnapshot.LivingSample sample = snapshot != null ? snapshot.sampleOf(target) : null;
      float health = sample != null ? sample.health() : EntityUtils.getHealthWithAbsorption(target);
      boolean lethalDamage = damage >= health;
      boolean holdingTotem;
      if (sample != null) {
         holdingTotem = sample.holdingTotem();
      } else {
         holdingTotem = target.getOffhandItem().is(Items.TOTEM_OF_UNDYING)
            || target.getMainHandItem().is(Items.TOTEM_OF_UNDYING);
      }

      return lethalDamage ? (holdingTotem ? POP : KILL) : NONE;
   }

   public boolean isKill() {
      return this == KILL;
   }

   public boolean isIntersection() {
      return this == INTERSECTION;
   }

}
