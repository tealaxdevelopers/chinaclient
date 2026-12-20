package dev.tealaxdev.china.client.utils.movement;

import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.world.WorldUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.commands.FakeplayerCommand;
import dev.tealaxdev.china.client.events.LocalPlayerMoveEvent;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.movement.SpeedModeHandler;
import dev.tealaxdev.china.client.modules.movement.SpeedModule;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GrimSpeedHandler extends SpeedModeHandler {
   private static AntiCheatModule antiCheatModule;
   private AABB lastPlayerBounds;

   public GrimSpeedHandler(SpeedModule speedModule) {
      super(speedModule);
   }

   private boolean intersectsNearbyEntity(Entity entity) {
      boolean strictBounds = antiCheatModule != null && antiCheatModule.is2b2tEnabled();
      AABB entityBounds = entity.getBoundingBox();
      AABB playerBounds = this.lastPlayerBounds;
      AABB expandedPlayerBounds = strictBounds
         ? playerBounds.inflate((double)0.4F, (double)0.2F, (double)0.4F)
         : playerBounds.inflate(1.0D);
      return entityBounds.intersects(expandedPlayerBounds);
   }

   @Override
   public void onSendPosition(LocalPlayerSendPositionEvent event) {
      if (EventStage.Post == event.getStage()) {
         this.lastPlayerBounds = ClientAccess.mc().player.getBoundingBox();
      }
   }

   @Override
   public void onMove(LocalPlayerMoveEvent event) {
      if (this.lastPlayerBounds == null || !MovementPhysics.isLocalPlayerMoving()
         || !ClientContext.serverStateManager.hasElapsedSinceSetback(100L)) {
         return;
      }
      int collisionWeight = 0;
      for (BlockEntity blockEntity : WorldUtils.getLoadedBlockEntities()) {
         if (blockEntity instanceof ShulkerBoxBlockEntity shulkerBox) {
            AABB expandedPlayerBounds = this.lastPlayerBounds.inflate(0.5D);
            AABB shulkerBounds = shulkerBox.getBoundingBox(Blocks.SHULKER_BOX.defaultBlockState())
               .move(blockEntity.getBlockPos());
            if (expandedPlayerBounds.intersects(shulkerBounds)
               && shulkerBox.getAnimationStatus() != AnimationStatus.CLOSED
               && (antiCheatModule == null || !antiCheatModule.is2b2tEnabled())) {
               collisionWeight += 4;
            }
         }
      }
      float collisionBoost = (antiCheatModule != null && antiCheatModule.is2b2tEnabled()) ? 0.06F : 0.08F;
      for (Entity entity : ClientAccess.mc().level.entitiesForRendering()) {
         if (!(entity instanceof FakeplayerCommand.SimulatedPlayer)
            && entity != ClientAccess.mc().player
            && entity.isPushable() && this.intersectsNearbyEntity(entity)) {
            if (entity instanceof Boat) {
               collisionWeight += 4;
            }
            collisionWeight++;
         }
      }
      if (collisionWeight != 0) {
         Vec3 velocity = event.getVelocity();
         // Normalize only the horizontal component. Normalizing the full
         // vector first divided the horizontal direction by its share of the
         // vertical speed, so a falling or jumping player received only a
         // fraction of the configured collision boost.
         Vec3 horizontalDirection = new Vec3(velocity.x, 0.0D, velocity.z).normalize();
         float boost = collisionBoost * collisionWeight;
         event.setVelocity(velocity.add(horizontalDirection.scale(boost)));
      }
   }

   public static void bindModules(ModuleRegistry modules) {
      antiCheatModule = (AntiCheatModule)modules.getModule(
         AntiCheatModule.class
      );
   }
}
