package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.movement.MovementPhysics;
import dev.tealaxdev.china.client.utils.entity.PlayerStateTracker;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.render.FeatureBoxRenderer;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AntiPhaseMaterialChoice;

import java.awt.Color;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class AntiPhaseModule extends Module {
   private static MultiTaskModule multiTask;

   private static MultiTaskModule getMultiTask() {
      if (multiTask == null) {
         multiTask = ClientContext.getModule(MultiTaskModule.class);
      }
      return multiTask;
   }
   final Setting<AntiPhaseMaterialChoice> materialSetting;
   public final Setting<Boolean> bannerSetting;
   private final Setting<Float> rangeSetting;
   protected final Setting<Integer> delaySetting;
   protected final Setting<Integer> blocksPerTickSetting;
   protected final Setting<Boolean> rotateSetting;
   protected final Setting<Boolean> noCrawlSetting;
   protected final Setting<Boolean> smartSetting;
   protected final Setting<Boolean> selfSetting;
   protected final Setting<Boolean> blockerSetting;
   protected final Setting<Boolean> renderSetting;
   protected final Setting<Color> fillSetting;
   protected final Setting<Color> outlineSetting;
   protected final Setting<Float> lineWidthSetting;
   protected final Setting<Boolean> fadeSetting;
   protected final Setting<Float> fadeTimeSetting;
   private final ElapsedTimer placementTimer;
   // Every swap done during one cycle is undone in reverse order: a second
   // placement in the same tick used to overwrite the first pending swap and
   // left the player on the material slot.
   private final java.util.Deque<AntiPhaseModule.PendingSwap> pendingSwaps = new java.util.ArrayDeque<>();
   private boolean useBanner;

   protected AntiPhasePlacementPlanner selectPlacementPlanner() {
      AntiPhaseMaterialChoice material = this.materialSetting.getValue();
      return switch (material) {
         case LADDER -> new AntiPhaseLadderPlanner();
         case SCAFFOLDING -> new AntiPhaseFullBlockPlanner();
         case VINE -> new AntiPhaseVinePlanner();
         case ITEMFRAME -> this.selectItemFramePlanner();
      };
   }

   protected boolean shouldUseBanner(Player target) {
      BlockPos targetPosition = PlayerStateUtils.getRoundedBlockPosition((net.minecraft.world.entity.LivingEntity)(target));

      if (this.bannerSetting.getValue()) {
         if (!(
            WorldUtils.getBlock(targetPosition) instanceof AbstractBannerBlock
         )) {
            return true;
         }
      }

      return false;
   }

   protected AntiPhasePlacementPlanner selectItemFramePlanner() {
      return this.useBanner
         ? new AntiPhaseFullBlockPlanner()
         : new AntiPhaseItemFramePlanner();
   }

   protected boolean isValidTarget(Player target) {
      LocalPlayer localPlayer = ClientAccess.mc().player;
      if (target.isAlive()) {
         // Self off: never work on our own player. Self on makes the local
         // player an explicit target, so the identity guard is conditional.
         if (target == localPlayer && !this.selfSetting.getValue()) {
            return false;
         }
         if (!target.isSwimming()) {
            if (ClientContext.socialRegistry.isFriendPlayer(target)) {
               return false;
            }

            Set<BlockPos> occupiedPositions = PlayerStateUtils.getOccupiedBlockPositions(target);
            if (occupiedPositions.size() != 1) {
               return false;
            }

            BlockPos roundedPosition = PlayerStateUtils.getRoundedBlockPosition(
               (net.minecraft.world.entity.LivingEntity)(target));

            if (this.hasItemFrame(roundedPosition)) {
               return false;
            }

            if (!PlayerStateUtils.hasArmor(target)) {
               return false;
            }

            if (this.noCrawlSetting.getValue()) {
               double targetHeight = target.getBoundingBox().getYsize();

               if (targetHeight <= 1.0D) {
                  return false;
               }
            }

            if (this.smartSetting.getValue()) {
               double targetSpeed = MovementPhysics.getHorizontalSpeedKmh(target);

               if (targetSpeed > 18.0D) {
                  return false;
               }

               AABB expandedBounds = target.getBoundingBox().inflate(0.08D, 0.0, 0.08D);

               if (ClientAccess.mc().level.noBlockCollision(target, expandedBounds)) {
                  return false;
               }

               if (!EntityUtils.hasCollisionBelow(target)) {
                  return false;
               }
            }

            float distance = target.distanceTo(ClientAccess.mc().player);
            Float range = this.rangeSetting.getValue();
            return distance <= range;
         }
      }

      return false;
   }

   private boolean placeMaterial(AntiPhasePlacement placement) {
      Item materialItem = (this.materialSetting.getValue()).getItem();

      int hotbarSlot = InventoryUtils.findHotbarSlot(materialItem);
      int inventorySlot = InventoryUtils.findMenuSlot(materialItem);
      if (this.useBanner) {
         Predicate<ItemStack> bannerPredicate = stack -> {
            ItemStack bannerStack = stack;

            return bannerStack.getItem() instanceof BannerItem;
         };

         hotbarSlot = InventoryUtils.findHotbarSlot(bannerPredicate);
         Predicate<ItemStack> inventoryBannerPredicate = stack -> {
            ItemStack bannerStack = stack;

            return bannerStack.getItem() instanceof BannerItem;
         };
         inventorySlot = InventoryUtils.findInventorySlot(inventoryBannerPredicate, true);
      }

      int previousSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      if (hotbarSlot == -1 && inventorySlot == -1) {
         return false;
      }

      if (hotbarSlot != -1) {
         InventoryUtils.selectHotbarSlot(hotbarSlot);
         this.pendingSwaps.addLast(new AntiPhaseModule.PendingSwap(
            previousSlot, false
         ));
      } else {
         InventoryUtils.swapIntoSelectedSlot(inventorySlot);
         this.pendingSwaps.addLast(new AntiPhaseModule.PendingSwap(
            inventorySlot, true
         ));
      }

      BlockHitResult hit = new BlockHitResult(
         placement.getHitPosition(), placement.direction(), placement.supportPosition(), false
      );
      PlayerStateTracker interactionScheduler = ClientContext.playerStateTracker;
      Runnable interaction = () -> {
         InteractionHand interactionHand = InteractionHand.MAIN_HAND;
         PacketSender.sendUseItemOn(interactionHand, hit);
         SwingAction swingKind = SwingAction.INTERACT;
         InteractionHand swingHand = InteractionHand.MAIN_HAND;

         ClientContext.swingManager.swingPacket(swingHand, swingKind);
      };

      interactionScheduler.runSneaking(interaction);
      return true;
   }

   /**
    * Blocker mode: destroy the enemy's own anti-phase blocks (ladder, vine,
    * scaffolding, item frame) so their pearl-phase protection is defeated.
    * Runs before our own placement in the same tick.
    */
   private void breakEnemyAntiPhaseBlocks(Player target) {
      // Enemy-only by design. With Self enabled the local player is also a
      // valid placement target; never tear down our own protective blocks.
      if (target == ClientAccess.mc().player) {
         return;
      }

      if (!this.blockerSetting.getValue()) {
         return;
      }

      Set<BlockPos> occupiedPositions = PlayerStateUtils.getOccupiedBlockPositions(target);
      boolean brokeAny = false;

      for (BlockPos position : occupiedPositions) {
         AABB positionBounds = new AABB(position);

         for (Entity entity : ClientAccess.mc().level.entitiesForRendering()) {
            // Item frames are entities, not blocks: a block-destroy packet on
            // their position does nothing. Attack the frame itself.
            if (entity instanceof ItemFrame frame
               && frame.getBoundingBox().intersects(positionBounds)) {
               PacketSender.sendAttack(frame.getId());
               brokeAny = true;
            }
         }

         net.minecraft.world.level.block.Block block = WorldUtils.getBlock(position);
         if (block == null || block instanceof net.minecraft.world.level.block.AirBlock) {
            continue;
         }

         boolean isEnemyAntiPhaseBlock = block instanceof net.minecraft.world.level.block.LadderBlock
            || block instanceof net.minecraft.world.level.block.ScaffoldingBlock
            || block instanceof net.minecraft.world.level.block.VineBlock;

         if (!isEnemyAntiPhaseBlock) {
            continue;
         }

         // The face has to be the one the player can actually see, otherwise
         // the server rejects the action as "too far" / invalid face.
         Direction face = this.getBreakDirection(position);
         PacketSender.sendPlayerAction(
            net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,
            position,
            face
         );
         PacketSender.sendPlayerAction(
            net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK,
            position,
            face
         );
         brokeAny = true;
      }

      if (brokeAny) {
         ClientContext.swingManager.swingPacket(
            InteractionHand.MAIN_HAND, SwingAction.MINING
         );
      }
   }

   /**
    * Picks the block face closest to the player's line of sight.
    *
    * @param position Block being broken
    * @return Dominant-axis face from the block towards the player's eyes
    */
   private Direction getBreakDirection(BlockPos position) {
      Vec3 eye = ClientAccess.mc().player.getEyePosition();
      Vec3 center = position.getCenter();
      double deltaX = eye.x - center.x;
      double deltaY = eye.y - center.y;
      double deltaZ = eye.z - center.z;
      double absoluteX = Math.abs(deltaX);
      double absoluteY = Math.abs(deltaY);
      double absoluteZ = Math.abs(deltaZ);
      if (absoluteX >= absoluteY && absoluteX >= absoluteZ) {
         return deltaX > 0.0D ? Direction.EAST : Direction.WEST;
      }
      if (absoluteY >= absoluteX && absoluteY >= absoluteZ) {
         return deltaY > 0.0D ? Direction.UP : Direction.DOWN;
      }
      return deltaZ > 0.0D ? Direction.SOUTH : Direction.NORTH;
   }

   protected boolean hasItemFrame(BlockPos position) {
      AABB boundsSnapshot = new AABB(position);

      AABB checkedBounds = boundsSnapshot.expandTowards(0.0, 0.1D, 0.0);

      Iterable<Entity> renderedEntities = ClientAccess.mc().level.entitiesForRendering();
      for (Entity entity : renderedEntities) {
         if (entity instanceof ItemFrame) {
            boundsSnapshot = entity.getBoundingBox();

            if (boundsSnapshot.intersects(checkedBounds)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void onDisable() {
      if (this.isWorldUnavailable()) {
         this.pendingSwaps.clear();
         return;
      }
      // An interrupted cycle can leave swaps applied; undo them in reverse.
      AntiPhaseModule.PendingSwap pendingSwap;
      while ((pendingSwap = this.pendingSwaps.pollLast()) != null) {
         if (pendingSwap.inventorySwap) {
            InventoryUtils.swapIntoSelectedSlot(pendingSwap.slot);
         } else {
            InventoryUtils.selectHotbarSlotForPlacement(pendingSwap.slot);
         }
      }
   }

   @EventHandler
   private void onPlayerUpdate(RotationRequestEvent event) {
      ElapsedTimer placementTimerSnapshot = this.placementTimer;

      long delayMillisSnapshot = (this.delaySetting.getValue()).intValue();

      if (!placementTimerSnapshot.hasElapsedAndReset(delayMillisSnapshot)) {
         return;
      }
      MultiTaskModule multiTaskSnapshot = getMultiTask();
      if (multiTaskSnapshot != null && multiTaskSnapshot.shouldPauseModule(this)) {
         return;
      }
      try {
         int placedCount = 0;

         List<AbstractClientPlayer> levelPlayers = ClientAccess.mc().level.players();
         for (AbstractClientPlayer target : levelPlayers) {
            this.useBanner = this.shouldUseBanner(
               target
            );

            if (this.isValidTarget(target)) {
               // Blocker: defeat the target's own anti-phase protection first.
               this.breakEnemyAntiPhaseBlocks(target);

               AntiPhasePlacement placement = this.selectPlacementPlanner().findPlacement(target);
               if (placement != null) {
                  if (this.placeMaterial(placement)) {
                     if (this.rotateSetting.getValue()) {
                        float[] rotations = RotationManager.getRotationsToPosition(
                           placement.getHitPosition()
                        );

                        ClientContext.rotationManager.requestRotation(rotations, 25);
                     }

                     if (this.renderSetting.getValue()) {
                        FeatureBoxRenderer rendererSnapshot = ClientContext.featureBoxRenderer;

                        AABB renderBounds = placement.bounds();
                        rendererSnapshot.addBox(this, renderBounds);
                     }

                     placedCount++;
                  }

                  Integer placementLimit = this.blocksPerTickSetting.getValue();
                  if (placedCount >= placementLimit) {
                     break;
                  }
               }
            }
         }
      } finally {
         // A throwing placement must not leave the player on the material slot:
         // undo every swap this cycle made, in reverse order.
         AntiPhaseModule.PendingSwap pendingSwap;
         while ((pendingSwap = this.pendingSwaps.pollLast()) != null) {
            if (pendingSwap.inventorySwap) {
               InventoryUtils.swapIntoSelectedSlot(pendingSwap.slot);
            } else {
               InventoryUtils.selectHotbarSlotForPlacement(pendingSwap.slot);
            }
         }
      }
   }

   public static void bindMultiTaskModule(ModuleRegistry registry) {
      multiTask = (MultiTaskModule)registry.getModule(
         MultiTaskModule.class
      );
   }

   public AntiPhaseModule() {
      super("AntiPhase", "Prevents your enemies from pearl-phasing into blocks.", ModuleCategory.COMBAT, new String[0]);
      this.materialSetting = this.add(new EnumSetting<>("Material", AntiPhaseMaterialChoice.LADDER));
      Predicate bannerVisibility = unused -> this.materialSetting.getValue() == AntiPhaseMaterialChoice.ITEMFRAME;
      this.bannerSetting = this.add(new BooleanSetting("Banner", false, bannerVisibility));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5F, 0.1F, 6.0F));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 0, 250).withUnit("ms"));
      this.blocksPerTickSetting = this.add(new NumberSetting<>("BPT", 6, 1, 6));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", false));
      this.noCrawlSetting = this.add(new BooleanSetting("NoCrawl", false));
      this.smartSetting = this.add(new BooleanSetting("Smart", false));
      this.selfSetting = this.add(new BooleanSetting("Self", false));
      this.blockerSetting = this.add(new BooleanSetting("Blocker", false));
      this.renderSetting = this.add(new BooleanSetting("Render", false).markVisibilityDependency());
      Predicate fillVisibility = unused -> this.renderSetting.isExpanded();
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(146643455, true), fillVisibility));
      Predicate outlineVisibility = unused -> this.renderSetting.isExpanded();
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(1539152383, true), outlineVisibility));
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 3.0F).dependsOn(this.renderSetting));
      this.fadeSetting = this.add(new BooleanSetting("Fade", true).dependsOn(this.renderSetting));
      this.fadeTimeSetting = this.add(new NumberSetting<>("FadeTime", 1.0F, 0.1F, 1.0F).withUnit("s").dependsOn(this.renderSetting, this.fadeSetting));
      this.placementTimer = new ElapsedTimer();
      FeatureBoxRenderer rendererSnapshot = ClientContext.featureBoxRenderer;
      FeatureBoxRenderer.RenderConfiguration renderConfiguration = new FeatureBoxRenderer.RenderConfiguration(
         this, this.fillSetting, this.outlineSetting, this.lineWidthSetting, this.fadeTimeSetting,
         () -> true, this.fadeSetting,
         450
      );

      rendererSnapshot.register(renderConfiguration);
   }

   record PendingSwap(
      int slot,
      boolean inventorySwap
   ) {
   }
}
