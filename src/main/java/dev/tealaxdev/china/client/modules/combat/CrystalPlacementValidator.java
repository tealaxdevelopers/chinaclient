package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import java.util.Iterator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
//#if MC_1_21_11
//#else
import net.minecraft.world.entity.ExperienceOrb;
//#endif
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
public final class CrystalPlacementValidator implements ClientAccess {
   private boolean requireUpperAir;
   private boolean checkEntityCollisions = true;
   private boolean blockNearbyCrystals;
   private boolean allowFire = true;
   private boolean lowerHitbox;
   private boolean expandMovingPlayers;
   private boolean ignoreBaseBlock;
   private boolean ignoreYoungItems;
   private boolean ignoreSelf;
//#if MC_1_21_11
//#else
   private boolean ignorePlayers;
   private boolean exactServerHitbox;
   private boolean useServerBlocks;
//#endif
   private int predictionTicks;
   private float ignoredCrystalRangeSquared;
   public CrystalPlacementValidator() {
      this.ignoredCrystalRangeSquared = 16.0F;
   }

   public boolean canPlace(BlockPos base) {
//#if MC_1_21_11
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null || !level.isLoaded(base) || !level.isLoaded(base.above())) {
         return false;
      }
//#else
      ClientLevel level = ClientAccess.cnclientMinecraft.level;
      if (level == null || !level.isLoaded(base) || !level.isLoaded(base.above())) {
         return false;
      }
//#endif
      if (!this.ignoreBaseBlock) {
//#if MC_1_21_11
         if (!WorldUtils.isBedrockOrObsidian(base)) {
//#else
         boolean hasBase = this.useServerBlocks
            ? ClientContext.worldStateManager.isServerBedrockOrObsidian(base)
            : WorldUtils.isBedrockOrObsidian(base);
         if (!hasBase) {
//#endif
            return false;
         }
      }

      BlockPos crystalSpace = base.offset(0, 1, 0);

//#if MC_1_21_11
      BlockState spaceState = ClientAccess.cnclientMinecraft.level.getBlockState(crystalSpace);
//#else
      BlockState spaceState = this.useServerBlocks
         ? ClientContext.worldStateManager.getServerBlockState(crystalSpace)
         : ClientAccess.cnclientMinecraft.level.getBlockState(crystalSpace);
//#endif
      Block spaceBlock = spaceState.getBlock();
      boolean clearSpace;
//#if MC_1_21_11
      if (spaceBlock instanceof AirBlock) {
         clearSpace = true;
//#else
      if (this.useServerBlocks) {
         clearSpace = ClientContext.worldStateManager.isServerAir(crystalSpace)
            || (crystalSpace.equals(ClientContext.worldStateManager.getUnconfirmedBreak())
                && spaceBlock != Blocks.BEDROCK
                && spaceBlock != Blocks.OBSIDIAN);
//#endif
      } else {
//#if MC_1_21_11
         clearSpace = crystalSpace.equals(ClientContext.worldStateManager.getUnconfirmedBreak());
//#else
         clearSpace = spaceBlock instanceof AirBlock;
//#endif
      }

      FluidState fluid = spaceState.getFluidState();
      if (!fluid.isEmpty()) {
         clearSpace = false;
      }

      if (this.allowFire) {
         if (!clearSpace && spaceBlock != Blocks.FIRE) {
            return false;
         }
      } else if (!clearSpace) {
         return false;
      }

      if (this.requireUpperAir) {
         ClientLevel upperLevel = ClientAccess.cnclientMinecraft.level;
         BlockPos upperSpace = base.offset(0, 2, 0);
//#if MC_1_21_11
         BlockState upperState = upperLevel.getBlockState(upperSpace);
         if (!(upperState.getBlock() instanceof AirBlock)) {
//#else
         boolean upperClear;
         if (this.useServerBlocks) {
            upperClear = ClientContext.worldStateManager.isServerAir(upperSpace);
         } else {
            BlockState upperState = upperLevel.getBlockState(upperSpace);
            upperClear = upperState.getBlock() instanceof AirBlock;
         }
         if (!upperClear) {
//#endif
            return false;
         }
      }

      AABB spaceBounds = new AABB(crystalSpace);
      int spaceY = crystalSpace.getY();
      double hitboxHeight;
//#if MC_1_21_11
      if (this.lowerHitbox) {
//#else
      if (this.lowerHitbox || this.exactServerHitbox) {
//#endif
         hitboxHeight = 0.9D;
      } else {
         hitboxHeight = 2.0D;
      }

      double top = spaceY + hitboxHeight;
      AABB collisionBox = spaceBounds.setMaxY(top);
      int collisionCount = 0;

      Iterator<?> entities = ClientAccess.cnclientMinecraft.level.entitiesForRendering().iterator();
      while (entities.hasNext()) {
         Entity entity = (Entity)entities.next();
         if (entity == null) {
            continue;
         }

         if (entity.isRemoved() || !entity.isAlive()) {
            continue;
         }

         if (this.ignoreSelf && entity == ClientAccess.cnclientMinecraft.player) {
            // ForceSuicide places the crystal inside the local hitbox on purpose.
            continue;
         }

         AABB entityBounds = entity.getBoundingBox();
//#if MC_1_21_11
         if (entity instanceof Player && entity != ClientAccess.cnclientMinecraft.player) {
//#else
         if (this.ignorePlayers
            && entity instanceof Player
            && entity != ClientAccess.cnclientMinecraft.player) {
            continue;
         }
         if (this.exactServerHitbox) {
            // Match the target server's own entity check: current bounds only,
            // no interpolation, inflation or movement prediction.
            if (entity instanceof ExperienceOrb) {
               continue;
            }
            if (entity instanceof EndCrystal && !this.blockNearbyCrystals) {
               if (ClientAccess.cnclientMinecraft.player.getEyePosition().distanceToSqr(entity.position()) <= this.ignoredCrystalRangeSquared) {
                  continue;
               }
            }
            if (entity instanceof ItemEntity && this.ignoreYoungItems && entity.tickCount < 3) {
               continue;
            }
         } else if (entity instanceof Player && entity != ClientAccess.cnclientMinecraft.player) {
//#endif
            entityBounds = BoundingBoxUtils.getInterpolationBounds(((LivingEntity)entity));
            if (this.expandMovingPlayers) {
               if (!((PlayerState)entity).cnclient$isNextToWall()) {
                  entityBounds = entityBounds.inflate(0.01D, 0.0, 0.01D);
               }
            }

            for (int predictionTick = 1; predictionTick <= this.predictionTicks; predictionTick++) {
               Player predictionPlayer = (Player)entity;

               AABB predictedBox = ClientContext.movementPredictionManager.getPredictedBoundingBox(predictionPlayer, predictionTick);
               double currentTop = entityBounds.maxY;
               AABB predictedTop = predictedBox.setMaxY(currentTop);
               double currentBottom = entityBounds.minY;
               AABB predictedBounds = predictedTop.setMinY(currentBottom);
               if (predictedBounds.intersects(collisionBox)) {
                  collisionCount++;
               }
            }
         } else {
            if (entity instanceof EndCrystal && !this.blockNearbyCrystals) {
               if (ClientAccess.cnclientMinecraft.player.getEyePosition().distanceToSqr(entity.position()) <= this.ignoredCrystalRangeSquared) {
                  continue;
               }
            }

            if (entity instanceof ItemEntity && this.ignoreYoungItems) {
               int itemAge = entity.tickCount;
               if (itemAge < 3) {
                  continue;
               }
            }
         }

         if (entityBounds.intersects(collisionBox)) {
            collisionCount++;
            break;
         }
      }

      return !(this.checkEntityCollisions && collisionCount != 0);
   }

   public CrystalPlacementValidator requireUpperAir(boolean enabled) {
      this.requireUpperAir = enabled;
      return this;
   }

   public CrystalPlacementValidator checkEntityCollisions(boolean enabled) {
      this.checkEntityCollisions = enabled;
      return this;
   }

   public CrystalPlacementValidator blockNearbyCrystals(boolean enabled) {
      this.blockNearbyCrystals = enabled;
      return this;
   }

   public CrystalPlacementValidator allowFire(boolean enabled) {
      this.allowFire = enabled;
      return this;
   }

   public CrystalPlacementValidator lowerHitbox(boolean enabled) {
      this.lowerHitbox = enabled;
      return this;
   }

   public CrystalPlacementValidator expandMovingPlayers(boolean enabled) {
      this.expandMovingPlayers = enabled;
      return this;
   }

   public CrystalPlacementValidator ignoreBaseBlock(boolean enabled) {
      this.ignoreBaseBlock = enabled;
      return this;
   }

   public CrystalPlacementValidator ignoreYoungItems(boolean enabled) {
      this.ignoreYoungItems = enabled;
      return this;
   }

   public CrystalPlacementValidator ignoreSelf(boolean enabled) {
      this.ignoreSelf = enabled;
      return this;
   }

//#if MC_1_21_11
//#else
   public CrystalPlacementValidator ignorePlayers(boolean enabled) {
      this.ignorePlayers = enabled;
      return this;
   }

   public CrystalPlacementValidator exactServerHitbox(boolean enabled) {
      this.exactServerHitbox = enabled;
      return this;
   }

   public CrystalPlacementValidator useServerBlocks(boolean enabled) {
      this.useServerBlocks = enabled;
      return this;
   }

//#endif
   public CrystalPlacementValidator predictionTicks(int ticks) {
      this.predictionTicks = ticks;
      return this;
   }

   public CrystalPlacementValidator ignoredCrystalRange(float range) {
      this.ignoredCrystalRangeSquared = range * range;
      return this;
   }
}

