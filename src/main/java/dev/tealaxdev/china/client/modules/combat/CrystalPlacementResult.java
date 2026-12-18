package dev.tealaxdev.china.client.modules.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public record CrystalPlacementResult(
   BlockPos base,
   LivingEntity target,
   double damage,
   CrystalPlacementKind kind
) {

   /**
    * Selection priority, lowest wins. Normal placements rank above raytrace
    * ones, base placements rank below both, and mob placements rank last so a
    * player target is always preferred at equal reachability. A base-place
    * candidate is never demoted by the mob rule: the OBSIDIAN kind is what
    * triggers the forced base placement.
    *
    * @return Selection priority for this result
    */
   public int priority() {
      if (this.kind == CrystalPlacementKind.OBSIDIAN) {
         return CrystalPlacementKind.OBSIDIAN.ordinal();
      }
      if (!(this.target instanceof Player)) {
         return CrystalPlacementKind.values().length;
      }
      return this.kind.ordinal();
   }

   public CrystalPlacementResult selectBetterPlacement(CrystalPlacementResult other) {
      if (other == null) {
         return this;
      }
      int priority = this.priority();
      int otherPriority = other.priority();
      if (priority < otherPriority) {
         return this;
      }
      if (priority > otherPriority) {
         return other;
      }
      return other.damage > this.damage ? other : this;
   }

}
