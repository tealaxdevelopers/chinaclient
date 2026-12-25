package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.settings.options.DimensionType;
import dev.tealaxdev.china.client.settings.options.BlockSampleMode;

import com.google.common.collect.AbstractIterator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WorldUtils implements ClientAccess {
   private static AutoCrystalModule autoCrystal;
   private static AutoCrystalModule getAutoCrystal() {
      if (autoCrystal == null) {
         autoCrystal = (AutoCrystalModule)ClientContext.getModule(AutoCrystalModule.class);
      }
      return autoCrystal;
   }
   public static final List BASTION_FLOOR_BLOCKS;
   public static final List ANCIENT_CITY_FLOOR_BLOCKS;
   public static final List TRIAL_CHAMBER_FLOOR_BLOCKS;

   public static float getTopY() {
      ClientLevel heightLevel = ClientAccess.mc().level;
      if (heightLevel == null) {
         return 320.0F;
      }
      int minimumY = heightLevel.getMinY();
      return minimumY + heightLevel.getHeight();
   }

   public static List<LevelChunk> getLoadedChunks() {
      List<LevelChunk> chunks = new ArrayList<>();
      if (ClientAccess.mc().level == null || ClientAccess.mc().player == null) {
         return chunks;
      }
      int distance = ClientAccess.mc().options.renderDistance().get();
      // Integer division truncates toward zero, so (int)getX()/16 mapped block
      // coordinates -16..-1 onto chunk 0 instead of chunk -1. Every other chunk
      // lookup in this client uses x >> 4 (floor division). Use the player's
      // floored block position and the same shift so negative coordinates scan
      // the real surrounding chunks instead of a mirror image at the origin.
      BlockPos playerBlockPosition = ClientAccess.mc().player.blockPosition();
      for (int x = -distance; x <= distance; x++) {
         for (int z = -distance; z <= distance; z++) {
            LevelChunk chunk = ClientAccess.mc().level.getChunkSource().getChunkNow(
               (playerBlockPosition.getX() >> 4) + x,
               (playerBlockPosition.getZ() >> 4) + z
            );
            if (chunk != null) chunks.add(chunk);
         }
      }
      return chunks;
   }

   public static DimensionType getDimension() {
      if (ClientAccess.mc().level == null) {
         return DimensionType.OVERWORLD;
      }
      net.minecraft.resources.Identifier dimensionId = ClientAccess.mc().level.dimension().identifier();
      return switch (dimensionId.getPath()) {
         case "the_nether" -> DimensionType.THE_NETHER;
         case "the_end" -> DimensionType.THE_END;
         default -> DimensionType.OVERWORLD;
      };
   }

   public static List<BlockEntity> getLoadedBlockEntities() {
      ArrayList<BlockEntity> blockEntities = new ArrayList<>();
      Iterator<LevelChunk> chunks = getLoadedChunks().iterator();
      while (chunks.hasNext()) {
         LevelChunk chunk = chunks.next();
         if (!chunk.getBlockEntities().isEmpty()) {
            try {
               blockEntities.addAll(new ArrayList<>(chunk.getBlockEntities().values()));
            } catch (Throwable failure) {
               AutoCrystalModule ac = getAutoCrystal();
               if (ac != null) {
                  ac.completeCalculation();
               }
               break;
            }
         }
      }
      return blockEntities;
   }

   public static boolean hasFluid(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      FluidState fluidState = level.getFluidState(position);
      return !fluidState.isEmpty();
   }

   public static boolean hasCollision(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      BlockState collisionState = level.getBlockState(position);
      ClientLevel collisionLevel = level;
      VoxelShape collisionShape = collisionState.getCollisionShape(collisionLevel, position);
      return !collisionShape.isEmpty();
   }

   public static boolean isReplaceable(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      return level.getBlockState(position).canBeReplaced();
   }

   private WorldUtils() {
   }

   static {
      BASTION_FLOOR_BLOCKS = List.of(Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE);
      ANCIENT_CITY_FLOOR_BLOCKS = List.of(
         Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES,
         Blocks.CRACKED_DEEPSLATE_TILES, Blocks.DEEPSLATE, Blocks.CHISELED_DEEPSLATE, Blocks.SCULK
      );
      TRIAL_CHAMBER_FLOOR_BLOCKS = List.of(
         //#if MC_26_2
         Blocks.COPPER_BLOCK.waxed().oxidized(), Blocks.CUT_COPPER.waxed().oxidized(), Blocks.COPPER_BLOCK.waxed().unaffected(),
         Blocks.COPPER_GRATE.waxed().oxidized(), Blocks.CHISELED_TUFF_BRICKS
         //#else
         Blocks.WAXED_OXIDIZED_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_COPPER_BLOCK,
         Blocks.WAXED_OXIDIZED_COPPER_GRATE, Blocks.CHISELED_TUFF_BRICKS
         //#endif
      );
   }

   public static float getHardness(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return -1.0F;
      }
      BlockState hardnessState = level.getBlockState(position);
      ClientLevel hardnessLevel = level;
      return hardnessState.getDestroySpeed(hardnessLevel, position);
   }

   public static boolean canSeeFromEyes(Vec3 target) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }
      Vec3 eyePosition = player.getEyePosition();
      return canSee(eyePosition, target);
   }

   public static void reloadRenderer() {
      if (ClientAccess.mc().level != null) {
         //#if MC_26_2
         ClientAccess.mc().levelRenderer.invalidateCompiledGeometry(
            ClientAccess.mc().level,
            ClientAccess.mc().options,
            ClientAccess.mc().gameRenderer.mainCamera(),
            ClientAccess.mc().getBlockColors()
         );
         //#else
         ClientAccess.mc().levelRenderer.allChanged();
         //#endif
      }
   }

   public static boolean isPlacementOccupied(BlockPos position) {
      return ClientContext.worldStateManager.isPlacementOccupied(position);
   }

   public static Block getBlock(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return Blocks.AIR;
      }
      return level.getBlockState(position).getBlock();
   }

   public static double getBreakProgress(
      ItemStack stack, BlockState state, boolean onGround
   ) {
      return getBreakProgress(stack, state, onGround, false);
   }

   public static double getBreakProgress(
      ItemStack stack, BlockState state, boolean onGround, boolean ignoreMiningPenalties
   ) {
      float hardness = state.getDestroySpeed(null, null);
      if (hardness == -1.0F) {
         return 0.0;
      }
      if (hardness == 0.0F) {
         // Instantly breakable block: 0 would make the progress Infinity.
         return 1.0;
      }
      double damagePerHardness = getMiningSpeed(stack, state, onGround, ignoreMiningPenalties) / hardness;
      if (state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state)) {
         return damagePerHardness / (100);
      }
      return damagePerHardness / (30);
   }

   public static boolean isInteractive(HitResult hit) {
      if (hit == null) {
         return false;
      }
      if (hit instanceof BlockHitResult blockHit) {
         BlockPos position = blockHit.getBlockPos();
         ClientLevel level = ClientAccess.mc().level;
         if (level == null) {
            return false;
         }
         BlockState state = level.getBlockState(position);
         if (state.hasBlockEntity()) {
            return true;
         }
         Block block = state.getBlock();
         if (BlockInteractionUtils.isInteractiveBlock(block)) {
            return true;
         }
      }
      if (!(hit instanceof EntityHitResult matchedEntityHit)) {
         return false;
      }
      Entity entity = matchedEntityHit.getEntity();
      return entity instanceof VehicleEntity || entity instanceof Villager;
   }

   public static boolean canSeeAny(Vec3 origin, Iterable points) {
      Iterator<?> pointsIterator = points.iterator();
      while (pointsIterator.hasNext()) {
         Vec3 point = (Vec3)pointsIterator.next();
         if (canSee(origin, point)) {
            return true;
         }
      }
      return false;
   }

   /** Snapshot variant of {@link #canSeeAny(Vec3, Iterable)}. */
   public static boolean canSeeAny(BlockGetter blockView, Vec3 origin, Iterable points) {
      Iterator<?> pointsIterator = points.iterator();
      while (pointsIterator.hasNext()) {
         Vec3 point = (Vec3)pointsIterator.next();
         BlockPos capturedTargetBlock = BlockPos.containing(point);
         if (canSee(blockView, origin, point, capturedTargetBlock, null)) {
            return true;
         }
      }
      return false;
   }

   /** Snapshot variant of {@link #canSee(Vec3, Vec3)}. */
   public static boolean canSee(BlockGetter blockView, Vec3 origin, Vec3 target) {
      BlockPos capturedTargetBlock = BlockPos.containing(target);
      return canSee(blockView, origin, target, capturedTargetBlock, null);
   }

   public static double distanceToBounds(Vec3 point, AABB bounds) {
      Vec3 nearestPoint = BoundingBoxUtils.clampToBounds(point, bounds);
      return point.distanceTo(nearestPoint);
   }

   public static boolean isStructureChest(
      ChunkAccess chunk, BlockPos position, boolean fortress, boolean bastion, boolean ancientCity, boolean dungeon, boolean trialChambers
   ) {
      BlockState chestState = chunk.getBlockState(position);
      Block chestBlock = Blocks.CHEST;
      if (!chestState.is(chestBlock)) {
         return false;
      }
      BlockPos belowPosition = position.below();
      BlockState floorState = chunk.getBlockState(belowPosition);
      EnumProperty chestTypeProperty = ChestBlock.TYPE;
      boolean singleChest = chestState.getValue(chestTypeProperty) == ChestType.SINGLE;
      if (getDimension() == DimensionType.THE_NETHER) {
         if (fortress && singleChest) {
            Block fortressFloorBlock = Blocks.NETHER_BRICKS;
            if (floorState.is(fortressFloorBlock)) {
               return true;
            }
         }
         if (bastion) {
            if (BASTION_FLOOR_BLOCKS.contains(floorState.getBlock())) {
               return true;
            }
         }
         return false;
      }
      if (getDimension() == DimensionType.OVERWORLD) {
         if (!singleChest) {
            return false;
         }
         if (trialChambers && isTrialChamberChest(chunk, position, floorState)) {
            return true;
         }
         if (ancientCity && isAncientCityChest(position, floorState)) {
            return true;
         }
         if (dungeon) {
            Block mossyFloorBlock = Blocks.MOSSY_COBBLESTONE;
            if (floorState.is(mossyFloorBlock)) {
               return true;
            }
            Block cobbleFloorBlock = Blocks.COBBLESTONE;
            if (floorState.is(cobbleFloorBlock)) {
               return true;
            }
         }
         return false;
      }
      return false;
   }

   private static boolean isTrialChamberChest(ChunkAccess chunk, BlockPos position, BlockState floorState) {
      if (position.getY() > (34)) {
         return false;
      }
      if (!TRIAL_CHAMBER_FLOOR_BLOCKS.contains(floorState.getBlock())) {
         return false;
      }
      BlockPos polishedTuffAbovePosition = position.above(3);
      BlockState polishedTuffState = chunk.getBlockState(polishedTuffAbovePosition);
      Block polishedTuffBlock = Blocks.POLISHED_TUFF;
      boolean polishedTuffAbove = polishedTuffState.is(polishedTuffBlock);
      boolean clearAbove = true;
      for (int heightOffset = 1; ; heightOffset++) {
         if (heightOffset > (2)) {
            return clearAbove && polishedTuffAbove;
         }
         BlockPos abovePosition = position.above(heightOffset);
         BlockState clearanceState = chunk.getBlockState(abovePosition);
         if (!(clearanceState.getBlock() instanceof AirBlock)) {
            clearAbove = false;
         }
      }
   }

   private static boolean isAncientCityChest(BlockPos position, BlockState floorState) {
      if (position.getY() > (-32)) {
         return false;
      }
      if (position.getY() < (-51)) {
         return false;
      }
      return ANCIENT_CITY_FLOOR_BLOCKS.contains(floorState.getBlock());
   }

   public static boolean canSee(
      Vec3 origin, Vec3 target, BlockPos targetBlock, Direction targetFace
   ) {
      return canSee(ClientAccess.mc().level, origin, target, targetBlock, targetFace);
   }

   /**
    * Snapshot variant: the ray is traced against the given block view instead
    * of the live level, so worker threads never touch client world state.
    */
   public static boolean canSee(
      BlockGetter blockView, Vec3 origin, Vec3 target, BlockPos targetBlock, Direction targetFace
   ) {
      if (target.distanceTo(origin) > 128.0D) {
         return false;
      }
      BlockRaycastContext context = (new BlockRaycastContext.Builder(origin, target)).build();
      BlockHitResult hit = RaycastUtils.raycast(blockView, context);
      if (hit.getType() == Type.MISS) {
         return true;
      }
      // The hit location is produced by slab intersections, so it is only
      // float-close to the requested target, never exactly equal - an exact
      // equals() check made this branch dead. Within a millimetre counts as
      // "the ray reached the target".
      if (hit.getLocation().distanceToSqr(target) < 1.0E-6D) {
         return true;
      }
      if (!hit.getBlockPos().equals(targetBlock)) {
         return false;
      }
      return hit.getDirection() == targetFace || targetFace == null;
   }

   public static boolean canSee(Vec3 origin, Vec3 target) {
      BlockPos capturedTargetBlock = BlockPos.containing(target);
      return canSee(origin, target, capturedTargetBlock, null);
   }

   public static boolean canSeeBlock(Vec3i position) {
      Vec3 capturedCenter = Vec3.atCenterOf(position);
      return canSeeFromEyes(capturedCenter);
   }

   public static boolean canSeeAny(Iterable points) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return false;
      }
      Vec3 eyePosition = player.getEyePosition();
      return canSeeAny(eyePosition, points);
   }

   public static Vec3 findVisiblePoint(
      BlockPos position, BlockSampleMode samplingMode
   ) {
      Iterator<Vec3> points = samplingMode.sampleBlock(position).iterator();
      while (points.hasNext()) {
         Vec3 point = points.next();
         if (canSeeFromEyes(point)) {
            return point;
         }
      }
      return null;
   }

   public static Stream<BlockPos> streamSphereBlocks(Vec3 center, float radius) {
      Iterator<BlockPos> positions = new WorldUtils.SphereBlockIterator(center, radius);
      Spliterator<BlockPos> spliterator = Spliterators.spliteratorUnknownSize(positions, 0);
      return StreamSupport.stream(spliterator, false);
   }

   public static List<BlockPos> collectSphereBlocks(
      Vec3 center, float radius, boolean excludeAir
   ) {
      return streamSphereBlocks(center, radius).filter(position -> !excludeAir || !isAir(position)).toList();
   }

   public static boolean isTargetable(Entity entity) {
      if (entity == null || entity == ClientAccess.mc().player) {
         return false;
      }
      if (entity instanceof Player player) {
         if (ClientContext.socialRegistry.isFriendPlayer(player)) {
            return false;
         }
      }
      return entity.isAlive();
   }

   private static double getMiningSpeed(
      ItemStack stack, BlockState state, boolean onGround, boolean ignoreMiningPenalties
   ) {
      double speed = stack.getDestroySpeed(state);
      if (speed > 1.0D) {
         ResourceKey efficiencyEnchantment = Enchantments.EFFICIENCY;
         int efficiency = EnchantmentUtils.getLevel(efficiencyEnchantment, stack);
         if (efficiency > 0 && !stack.isEmpty()) {
            speed += efficiency * efficiency + 1;
         }
      }
      LocalPlayer hastePlayer = ClientAccess.mc().player;
      if (hastePlayer == null) {
         return speed;
      }
      if (MobEffectUtil.hasDigSpeed(hastePlayer)) {
         float hasteBase = 1.0F;
         LocalPlayer hasteAmplifierPlayer = ClientAccess.mc().player;
         float hasteAmplifier = MobEffectUtil.getDigSpeedAmplification(hasteAmplifierPlayer) + 1;
         speed *= hasteBase + hasteAmplifier * 0.2F;
      }
      LocalPlayer fatiguePlayer = ClientAccess.mc().player;
      Holder miningFatigue = MobEffects.MINING_FATIGUE;
      if (!ignoreMiningPenalties && fatiguePlayer.hasEffect(miningFatigue)) {
         LocalPlayer fatigueInstancePlayer = ClientAccess.mc().player;
         Holder fatigueEffect = MobEffects.MINING_FATIGUE;
         MobEffectInstance fatigue = fatigueInstancePlayer.getEffect(fatigueEffect);
         float selectedFatigueFactor;
         switch (fatigue == null ? 0 : fatigue.getAmplifier()) {
            case 0:
               selectedFatigueFactor = 0.3F;
               break;
            case 1:
               selectedFatigueFactor = 0.09F;
               break;
            case 2:
               selectedFatigueFactor = 0.0027F;
               break;
            default:
               selectedFatigueFactor = 0.00081F;
         }
         speed *= selectedFatigueFactor;
      }
      LocalPlayer fluidPlayer = ClientAccess.mc().player;
      TagKey waterTag = FluidTags.WATER;
      if (!ignoreMiningPenalties && fluidPlayer.isEyeInFluid(waterTag)) {
         ResourceKey aquaAffinity = Enchantments.AQUA_AFFINITY;
         EquipmentSlot headSlot = EquipmentSlot.HEAD;
         if (!EnchantmentUtils.hasEnchantment(aquaAffinity, headSlot)) {
            speed /= 5.0D;
         }
      }
      if (!onGround) {
         speed /= 5.0D;
      }
      return speed;
   }

   public static double getEntityDistance(Entity entity, boolean sampleBody) {
      WorldUtils.EntityRange range = getEntityRange(
         entity, sampleBody
      );
      return range.distance();
   }

   public static boolean isBedrockOrObsidian(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return false;
      }
      if (level.getBlockState(position).getBlock() != Blocks.BEDROCK) {
         if (level.getBlockState(position).getBlock() != Blocks.OBSIDIAN) {
            return false;
         }
      }
      return true;
   }

   public static boolean isAir(BlockPos position) {
      ClientLevel level = ClientAccess.mc().level;
      if (level == null) {
         return true;
      }
      return level.getBlockState(position).isAir();
   }

   public static WorldUtils.EntityRange getEntityRange(
      Entity entity, boolean sampleBody
   ) {
      if (ClientAccess.mc().player == null) {
         return new WorldUtils.EntityRange(Double.MAX_VALUE, entity.position());
      }
      float[] selectedHeights;
      if (sampleBody) {
         selectedHeights = PlayerStateUtils.getBodySampleHeights();
      } else {
         selectedHeights = new float[1];
         LocalPlayer eyeHeightPlayer = ClientAccess.mc().player;
         selectedHeights[0] = eyeHeightPlayer.getEyeHeight();
      }
      float[] sampleHeights = selectedHeights;
      float selectedScale;
      if (sampleBody) {
         LocalPlayer scalePlayer = ClientAccess.mc().player;
         Holder scaleAttribute = Attributes.SCALE;
         selectedScale = (float)scalePlayer.getAttributeValue(scaleAttribute);
      } else {
         selectedScale = 1.0F;
      }
      LocalPlayer capturedBoundsPlayer = ClientAccess.mc().player;
      Vec3 basePosition = BoundingBoxUtils.getInterpolationBounds(capturedBoundsPlayer).getBottomCenter();
      AABB entityBounds = entity.getBoundingBox();
      double minimumDistance = Double.MAX_VALUE;
      Vec3 closestOrigin = null;
      for (float sampleHeight : sampleHeights) {
         double scaledSampleHeight = sampleHeight * selectedScale;
         Vec3 origin = basePosition.add(0.0, scaledSampleHeight, 0.0);
         if (entity instanceof EnderDragon dragon) {
            for (EnderDragonPart part : dragon.getSubEntities()) {
               AABB partBounds = part.getBoundingBox();
               double partDistance = distanceToBounds(origin, partBounds);
               if (partDistance < minimumDistance) {
                  minimumDistance = partDistance;
                  closestOrigin = origin;
               }
            }
         } else {
            double boundsDistance = distanceToBounds(origin, entityBounds);
            if (boundsDistance < minimumDistance) {
               minimumDistance = boundsDistance;
               closestOrigin = origin;
            }
         }
      }
      if (closestOrigin == null) {
         // Ender dragon without loaded parts (or an empty sample list) would
         // otherwise hand a null origin to the aura aiming code.
         closestOrigin = basePosition;
         minimumDistance = distanceToBounds(basePosition, entityBounds);
      }
      return new WorldUtils.EntityRange(minimumDistance, closestOrigin);
   }

   public static boolean canMineBlock(BlockPos position) {
      if (position == null) {
         return false;
      }
      ClientLevel level = ClientAccess.mc().level;
      LocalPlayer player = ClientAccess.mc().player;
      if (level == null || player == null) {
         return false;
      }
      BlockState state = level.getBlockState(position);
      if (!player.isCreative()) {
         ClientLevel hardnessLevel = level;
         if (state.getDestroySpeed(hardnessLevel, position) < 0.0F) {
            return false;
         }
      }
      if (state.isAir()) {
         return false;
      }
      Block waterBlock = Blocks.WATER;
      if (!state.is(waterBlock)) {
         Block lavaBlock = Blocks.LAVA;
         if (!state.is(lavaBlock)) {
            ClientLevel shapeLevel = ClientAccess.mc().level;
            return !state.getShape(shapeLevel, position).isEmpty();
         }
      }
      return false;
   }

   private static class SphereBlockIterator extends AbstractIterator<BlockPos> {
      private final BlockPos center;
      private final float radius;
      private final int extent;
      private int offsetX;
      private int offsetY;
      private int offsetZ;

      public SphereBlockIterator(Vec3 center, float radius) {
         this.center = BlockPos.containing(center);
         this.radius = radius;
         double radiusAsDouble = radius;
         this.extent = (int)Math.ceil(radiusAsDouble);
         this.offsetX = -this.extent;
         this.offsetY = -this.extent;
         this.offsetZ = -this.extent;
      }

      @Override
      protected BlockPos computeNext() {
         while (this.offsetX <= this.extent) {
            while (this.offsetY <= this.extent) {
               while (this.offsetZ <= this.extent) {
                  int z = this.offsetZ;
                  int y = this.offsetY;
                  int x = this.offsetX;
                  BlockPos position = this.center.offset(x, y, z);
                  this.offsetZ++;
                  double radiusAsDouble = this.radius;
                  if (this.center.closerThan(position, radiusAsDouble)) {
                     return position;
                  }
               }

               this.offsetZ = -this.extent;
               this.offsetY++;
            }

            this.offsetY = -this.extent;
            this.offsetX++;
         }

         return this.endOfData();
      }

   }

   public record EntityRange(double distance, Vec3 origin) {}
}
