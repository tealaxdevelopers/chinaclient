package dev.tealaxdev.china.client.modules.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

public record CrystalPlacementResult(
   BlockPos base,
   LivingEntity target,
   double damage,
   CrystalPlacementKind kind
) {

   public CrystalPlacementResult selectBetterPlacement(CrystalPlacementResult other) {
      if (other == null) {
         return this;
      }
      int priority = this.kind.ordinal();
      int otherPriority = other.kind.ordinal();
      if (priority < otherPriority) {
         return this;
      }
      if (priority > otherPriority) {
         return other;
      }
      return other.damage > this.damage ? other : this;
   }

}
