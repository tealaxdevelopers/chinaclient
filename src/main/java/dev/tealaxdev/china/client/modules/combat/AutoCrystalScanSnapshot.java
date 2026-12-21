package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.MovementPredictionManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.utils.ServerAddressUtils;
import dev.tealaxdev.china.client.settings.options.AntiCheatStrictDirectionChoice;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.inventory.EquipmentUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.utils.network.ServerSideDeathState;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Immutable, client-thread-captured view of every piece of world state the
 * asynchronous AutoCrystal placement scan reads.
 *
 * <p>The worker thread used to read the live {@link ClientLevel}, the entity
 * list, the movement prediction manager and the world-state maps while the
 * client thread mutated all of them. This snapshot copies the state when the
 * scan is scheduled, so the worker only ever touches plain immutable data.
 * Entity instances are kept for identity comparisons, but every mutable value
 * read from them (position, bounds, health, armor, held items, ...) is copied
 * at capture time.
 */
public final class AutoCrystalScanSnapshot {
   private static final Direction[] PLACEMENT_DIRECTIONS = {
      Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP
   };
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();

   /** Copied chunk sections served to vanilla shape and raycast code. */
   public static final class BlockView implements BlockGetter {
      private final Map<Long, LevelChunkSection> sections;
      private final Set<Long> loadedChunks;
      private final int minY;
      private final int height;

      private BlockView(Map<Long, LevelChunkSection> sections, Set<Long> loadedChunks, int minY, int height) {
         this.sections = sections;
         this.loadedChunks = loadedChunks;
         this.minY = minY;
         this.height = height;
      }

      static BlockView capture(ClientLevel level, List<AABB> regions) {
         int minY = level.getMinY();
         int height = level.getHeight();
         int minSectionY = minY >> 4;
         int maxSectionY = (minY + height - 1) >> 4;
         Map<Long, LevelChunkSection> sections = new HashMap<>();
         Set<Long> loadedChunks = new HashSet<>();
         Map<Long, LevelChunk> chunks = new HashMap<>();
         for (AABB region : regions) {
            int minChunkX = Mth.floor(region.minX) >> 4;
            int maxChunkX = Mth.floor(region.maxX) >> 4;
            int minChunkZ = Mth.floor(region.minZ) >> 4;
            int maxChunkZ = Mth.floor(region.maxZ) >> 4;
            int minSection = Math.max(minSectionY, Mth.floor(region.minY) >> 4);
            int maxSection = Math.min(maxSectionY, Mth.floor(region.maxY) >> 4);
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
               for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                  long chunkKey = chunkKey(chunkX, chunkZ);
                  LevelChunk chunk = chunks.get(chunkKey);
                  if (chunk == null) {
                     if (!level.isLoaded(new BlockPos(chunkX << 4, minY, chunkZ << 4))) {
                        continue;
                     }
                     chunk = level.getChunk(chunkX, chunkZ);
                     chunks.put(chunkKey, chunk);
                     loadedChunks.add(chunkKey);
                  }
                  for (int sectionY = minSection; sectionY <= maxSection; sectionY++) {
                     long sectionKey = sectionKey(chunkX, sectionY, chunkZ);
                     if (sections.containsKey(sectionKey)) {
                        continue;
                     }
                     sections.put(sectionKey, chunk.getSection(sectionY - minSectionY).copy());
                  }
               }
            }
         }
         return new BlockView(sections, loadedChunks, minY, height);
      }

      @Override
      public BlockState getBlockState(BlockPos position) {
         LevelChunkSection section = this.sections.get(
            sectionKey(position.getX() >> 4, position.getY() >> 4, position.getZ() >> 4)
         );
         if (section == null) {
            return AIR;
         }
         return section.getBlockState(position.getX() & 15, position.getY() & 15, position.getZ() & 15);
      }

      @Override
      public FluidState getFluidState(BlockPos position) {
         return this.getBlockState(position).getFluidState();
      }

      @Override
      public BlockEntity getBlockEntity(BlockPos position) {
         return null;
      }

      @Override
      public int getHeight() {
         return this.height;
      }

      @Override
      public int getMinY() {
         return this.minY;
      }

      public int getSectionsCount() {
         return (this.height - 1 >> 4) + 1;
      }

      public boolean isLoaded(BlockPos position) {
         return this.loadedChunks.contains(chunkKey(position.getX() >> 4, position.getZ() >> 4));
      }
   }

   /** Captured data of one entity in the level, for the placement validator. */
   public record EntitySample(
      Entity entity,
      boolean localPlayer,
      boolean player,
      boolean endCrystal,
      boolean itemEntity,
      boolean arrow,
      boolean experienceOrb,
      boolean itemFrame,
      boolean fireworkRocket,
      boolean thrownExperienceBottle,
      boolean removed,
      boolean alive,
      int tickCount,
      Vec3 position,
      AABB rawBounds,
      AABB interpolationBounds,
      boolean nextToWall,
      AABB[] predictedBounds
   ) {
   }

   /** Captured data of one living entity, for the damage calculation and policy. */
   public record LivingSample(
      LivingEntity entity,
      boolean localPlayer,
      boolean player,
      boolean validTarget,
      boolean serverSideDead,
      boolean friendEntity,
      boolean friendPlayer,
      boolean creative,
      boolean spectator,
      double distanceToPlayer,
      Vec3 position,
      Vec3 eyePosition,
      AABB bounds,
      AABB rawBounds,
      float health,
      float armorValue,
      float armorToughness,
      boolean hasResistance,
      float resistanceAmplifier,
      int protectionScore,
      boolean usingItem,
      ItemStack useItem,
      float yHeadRot,
      Vec3 viewVector,
      boolean holdingTotem,
      boolean holdingCrystal,
      boolean hasArmor,
      float lowestArmorDurabilityPercent,
      boolean fallFlying,
      boolean collisionAtFeet,
      BlockState feetBlockState,
      int tickCount
   ) {
   }

   private final Vec3 eyePosition;
   private final LocalPlayer player;
   private final LivingSample self;
   private final List<LivingSample> targets;
   private final List<EntitySample> entities;
   private final BlockView blocks;
   private final WorldStateManager.PlacementView placementView;
//#if MC_1_21_11
//#else
   private final WorldStateManager.ServerBlockView serverBlockView;
//#endif
   private final boolean assumeBlockBreaking;
   private final boolean movementSyncEnabled;
   private final boolean selfInvulnerable;
   private final boolean facePlaceEnabled;
   private final boolean miningIgnore;
   private final boolean youngItemsIgnore;
   private final BlockPos miningPosition;
   private final Set<BlockPos> ignoredBlocks;
   private final BlockPos unconfirmedBreak;
   private final List<Vec3> bodySamples;
   private final int minY;
   private final float topY;
   private final WorldBorder border;
   private final Difficulty difficulty;
   private final DamageSources damageSources;
   private final boolean retryBasePlacement;
   private final AntiCheatStrictDirectionChoice strictDirectionChoice;
   private final int predictionTicks;
//#if MC_1_21_11
//#else
   private final boolean crystalPvpCC;
//#endif

   private AutoCrystalScanSnapshot(
      Vec3 eyePosition,
      LocalPlayer player,
      LivingSample self,
      List<LivingSample> targets,
      List<EntitySample> entities,
      BlockView blocks,
      WorldStateManager.PlacementView placementView,
//#if MC_1_21_11
//#else
      WorldStateManager.ServerBlockView serverBlockView,
//#endif
      boolean assumeBlockBreaking,
      boolean movementSyncEnabled,
      boolean selfInvulnerable,
      boolean facePlaceEnabled,
      boolean miningIgnore,
      boolean youngItemsIgnore,
      BlockPos miningPosition,
      Set<BlockPos> ignoredBlocks,
      BlockPos unconfirmedBreak,
      List<Vec3> bodySamples,
      int minY,
      float topY,
      WorldBorder border,
      Difficulty difficulty,
      DamageSources damageSources,
      boolean retryBasePlacement,
      AntiCheatStrictDirectionChoice strictDirectionChoice,
      int predictionTicks
//#if MC_1_21_11
//#else
      , boolean crystalPvpCC
//#endif
   ) {
      this.eyePosition = eyePosition;
      this.player = player;
      this.self = self;
      this.targets = targets;
      this.entities = entities;
      this.blocks = blocks;
      this.placementView = placementView;
//#if MC_1_21_11
//#else
      this.serverBlockView = serverBlockView;
//#endif
      this.assumeBlockBreaking = assumeBlockBreaking;
      this.movementSyncEnabled = movementSyncEnabled;
      this.selfInvulnerable = selfInvulnerable;
      this.facePlaceEnabled = facePlaceEnabled;
      this.miningIgnore = miningIgnore;
      this.youngItemsIgnore = youngItemsIgnore;
      this.miningPosition = miningPosition;
      this.ignoredBlocks = ignoredBlocks;
      this.unconfirmedBreak = unconfirmedBreak;
      this.bodySamples = bodySamples;
      this.minY = minY;
      this.topY = topY;
      this.border = border;
      this.difficulty = difficulty;
      this.damageSources = damageSources;
      this.retryBasePlacement = retryBasePlacement;
      this.strictDirectionChoice = strictDirectionChoice;
      this.predictionTicks = predictionTicks;
//#if MC_1_21_11
//#else
      this.crystalPvpCC = crystalPvpCC;
//#endif
   }

   /**
    * Captures the worker-visible world state. Must run on the client thread.
    *
    * @param module AutoCrystal module whose settings shape the capture
    * @param targets Target list already taken from the targeting cache
    * @param regions World regions the scan may query, used to bound the
    *        block-section copy
    * @return Immutable snapshot, or {@code null} when no level/player exists
    */
   static AutoCrystalScanSnapshot capture(
      AutoCrystalModule module, List<LivingEntity> targets, List<AABB> regions
   ) {
      ClientLevel level = ClientAccess.mc().level;
      LocalPlayer player = ClientAccess.mc().player;
      if (level == null || player == null) {
         return null;
      }
      MovementPredictionManager predictionManager = ClientContext.movementPredictionManager;
      WorldStateManager worldState = ClientContext.worldStateManager;
      int predictionTicks = module.scanPredictionTicks();
      List<EntitySample> entitySamples = captureEntities(level, predictionManager, predictionTicks);
      LivingSample self = captureLiving(level, module, player);
      List<LivingSample> targetSamples = new ArrayList<>(targets.size());
      for (LivingEntity target : targets) {
         if (target != null) {
            targetSamples.add(captureLiving(level, module, target));
         }
      }
      BlockView blocks = BlockView.capture(level, regions);
      double scale = player.getAttributeValue(Attributes.SCALE);
      Vec3 position = player.position();
      List<Vec3> samples = new ArrayList<>();
      for (float sampleHeight : PlayerStateUtils.getBodySampleHeights()) {
         samples.add(position.add(0.0D, sampleHeight * scale, 0.0D));
      }
      List<Vec3> bodySamples = List.copyOf(samples);
      AntiCheatStrictDirectionChoice strictDirectionChoice = AntiCheatStrictDirectionChoice.OFF;
      boolean assumeBlockBreaking = false;
      AntiCheatModule antiCheat = ClientContext.getModule(AntiCheatModule.class);
      if (antiCheat != null) {
         if (antiCheat.strictDirectionSetting != null) {
            strictDirectionChoice = antiCheat.strictDirectionSetting.getValue();
         }
         if (antiCheat.assumeBlockBreakingSetting != null) {
            assumeBlockBreaking = antiCheat.assumeBlockBreakingSetting.getValue();
         }
      }
      WorldBorder border = level.getWorldBorder();
      WorldBorder borderSnapshot = new WorldBorder();
      borderSnapshot.setCenter(border.getCenterX(), border.getCenterZ());
      borderSnapshot.setSize(border.getSize());
      return new AutoCrystalScanSnapshot(
         player.getEyePosition(),
         player,
         self,
         List.copyOf(targetSamples),
         entitySamples,
         blocks,
         worldState.snapshotPlacementView(),
//#if MC_1_21_11
//#else
         worldState.snapshotServerBlockView(),
//#endif
         assumeBlockBreaking,
         RotationManager.isMovementSyncEnabled(),
         module.isSelfInvulnerable(),
         module.isFacePlaceEnabled(),
         module.shouldIgnoreMiningBlock(),
         module.scanYoungItemsIgnore(),
         module.scanMiningPosition(),
         module.scanIgnoredBlocks(),
         worldState.getUnconfirmedBreak(),
         bodySamples,
         level.getMinY(),
         level.getMinY() + level.getHeight(),
         borderSnapshot,
         level.getDifficulty(),
         level.damageSources(),
         module.scanCanRetryBasePlacement(),
         strictDirectionChoice,
         predictionTicks
//#if MC_1_21_11
//#else
         , ServerAddressUtils.isCrystalPvpCC()
//#endif
      );
   }

   private static List<EntitySample> captureEntities(
      ClientLevel level, MovementPredictionManager predictionManager, int predictionTicks
   ) {
      List<EntitySample> samples = new ArrayList<>();
      for (Entity entity : level.entitiesForRendering()) {
         if (entity == null) {
            continue;
         }
         boolean playerEntity = entity instanceof Player;
         AABB rawBounds = entity.getBoundingBox();
         AABB interpolationBounds = entity instanceof LivingEntity living
            ? BoundingBoxUtils.getInterpolationBounds(living)
            : rawBounds;
         AABB[] predictedBounds = EMPTY_PREDICTIONS;
         if (playerEntity && predictionTicks > 0 && predictionManager != null) {
            predictedBounds = new AABB[predictionTicks];
            for (int tick = 1; tick <= predictionTicks; tick++) {
               predictedBounds[tick - 1] = predictionManager.getPredictedBoundingBox((Player) entity, tick);
            }
         }
         samples.add(new EntitySample(
            entity,
            entity == ClientAccess.mc().player,
            playerEntity,
            entity instanceof EndCrystal,
            entity instanceof ItemEntity,
            entity instanceof Arrow,
            entity instanceof ExperienceOrb,
            entity instanceof ItemFrame,
            entity instanceof FireworkRocketEntity,
            entity instanceof ThrownExperienceBottle,
            entity.isRemoved(),
            entity.isAlive(),
            entity.tickCount,
            entity.position(),
            rawBounds,
            interpolationBounds,
            playerEntity && ((PlayerState) entity).cnclient$isNextToWall(),
            predictedBounds
         ));
      }
      return List.copyOf(samples);
   }

   private static final AABB[] EMPTY_PREDICTIONS = new AABB[0];

   private static LivingSample captureLiving(
      ClientLevel level, AutoCrystalModule module, LivingEntity entity
   ) {
      boolean playerEntity = entity instanceof Player;
      Player playerInstance = playerEntity ? (Player) entity : null;
      float health = EntityUtils.getHealthWithAbsorption(entity);
      float toughness = (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
      float resistanceAmplifier = 0.0F;
      MobEffectInstance resistance = entity.getEffect(MobEffects.RESISTANCE);
      if (resistance != null) {
         resistanceAmplifier = resistance.getAmplifier();
      }
      boolean hasResistance = entity.hasEffect(MobEffects.RESISTANCE);
      int protectionScore = 0;
      float lowestArmor = 100.0F;
      if (playerInstance != null) {
         for (ItemStack armorStack : EquipmentUtils.getArmorStacks(playerInstance)) {
            if (!armorStack.isEmpty()) {
               Map enchantments = EnchantmentUtils.getLevels(armorStack);
               ResourceKey blastProtectionKey = Enchantments.BLAST_PROTECTION;
               int blastContribution = (Integer) enchantments.getOrDefault(blastProtectionKey, 0);
               blastContribution *= 2;
               ResourceKey protectionKey = Enchantments.PROTECTION;
               Integer protectionLevel = (Integer) enchantments.getOrDefault(protectionKey, 0);
               protectionScore += blastContribution + protectionLevel;
            }
         }
         lowestArmor = InventoryUtils.getLowestArmorDurabilityPercent(playerInstance);
      }
      float yHeadRot = entity.getYHeadRot();
      boolean fallFlying = entity.isFallFlying();
      boolean collisionAtFeet = false;
      if (playerInstance != null) {
         collisionAtFeet = WallsVelocityHandler.hasCollisionAtHeight(playerInstance, playerInstance.getY() + 0.1D);
      }
      return new LivingSample(
         entity,
         entity == ClientAccess.mc().player,
         playerEntity,
         !module.isInvalidTarget(entity),
         ((ServerSideDeathState) entity).isServerSideDead(),
         ClientContext.socialRegistry.isFriendEntity(entity),
         playerInstance != null && ClientContext.socialRegistry.isFriendPlayer(playerInstance),
         playerInstance != null && playerInstance.isCreative(),
         entity.isSpectator(),
         entity.distanceTo(ClientAccess.mc().player),
         entity.position(),
         entity.getEyePosition(),
         module.getTargetBounds(entity),
         entity.getBoundingBox(),
         health,
         entity.getArmorValue(),
         toughness,
         hasResistance,
         resistanceAmplifier,
         protectionScore,
         entity.isUsingItem(),
         entity.getUseItem().copy(),
         yHeadRot,
         entity.calculateViewVector(0.0F, yHeadRot),
         entity.getOffhandItem().is(Items.TOTEM_OF_UNDYING) || entity.getMainHandItem().is(Items.TOTEM_OF_UNDYING),
         entity.isHolding(Items.END_CRYSTAL),
         PlayerStateUtils.hasArmor(entity),
         lowestArmor,
         fallFlying,
         collisionAtFeet,
         level.getBlockState(entity.blockPosition()),
         entity.tickCount
      );
   }

   public Vec3 eyePosition() {
      return this.eyePosition;
   }

   public LocalPlayer player() {
      return this.player;
   }

   public LivingSample self() {
      return this.self;
   }

   public List<LivingSample> targets() {
      return this.targets;
   }

   public List<EntitySample> entities() {
      return this.entities;
   }

   public BlockView blocks() {
      return this.blocks;
   }

   public boolean selfInvulnerable() {
      return this.selfInvulnerable;
   }

   public boolean facePlaceEnabled() {
      return this.facePlaceEnabled;
   }

   public boolean miningIgnore() {
      return this.miningIgnore;
   }

   public boolean youngItemsIgnore() {
      return this.youngItemsIgnore;
   }

   public BlockPos miningPosition() {
      return this.miningPosition;
   }

   public Set<BlockPos> ignoredBlocks() {
      return this.ignoredBlocks;
   }

   public BlockPos unconfirmedBreak() {
      return this.unconfirmedBreak;
   }

   public boolean movementSyncEnabled() {
      return this.movementSyncEnabled;
   }

   public boolean retryBasePlacement() {
      return this.retryBasePlacement;
   }

   public int predictionTicks() {
      return this.predictionTicks;
   }

   public boolean strictDirectionEnabled() {
      return this.strictDirectionChoice != AntiCheatStrictDirectionChoice.OFF;
   }

//#if MC_1_21_11
//#else
   public boolean crystalPvpCC() {
      return this.crystalPvpCC;
   }
//#endif

   public LivingSample sampleOf(LivingEntity entity) {
      if (entity == this.self.entity) {
         return this.self;
      }
      for (LivingSample sample : this.targets) {
         if (sample.entity() == entity) {
            return sample;
         }
      }
      return null;
   }

   public BlockState getBlockState(BlockPos position) {
      return this.blocks.getBlockState(position);
   }

   public boolean isLoaded(BlockPos position) {
      return this.blocks.isLoaded(position);
   }

   /**
    * Reimplements {@code WorldUtils.isBedrockOrObsidian} against the snapshot.
    */
   public boolean isBedrockOrObsidian(BlockPos position) {
      BlockState state = this.getBlockState(position);
      return state.is(Blocks.BEDROCK) || state.is(Blocks.OBSIDIAN);
   }

   /**
    * Reimplements {@code WorldStateManager.isPlacementOccupied} against the
    * snapshot.
    */
   public boolean isPlacementOccupied(BlockPos position) {
      BlockPos key = position.immutable();
      if (this.placementView.activeGlassUpdates().contains(key) && this.movementSyncEnabled) {
         return false;
      }
      if (this.assumeBlockBreaking && this.placementView.rollbackPositions().contains(key)) {
         return false;
      }
      BlockState state = this.getBlockState(key);
      return !state.canBeReplaced() || this.placementView.currentTickPlacements().contains(key);
   }

//#if MC_1_21_11
//#else
   /**
    * Reimplements {@code WorldStateManager.isServerAir} against the snapshot.
    */
   public boolean isServerAir(BlockPos position) {
      BlockPos key = position.immutable();
      if (this.serverBlockView.ghostBlocks().containsKey(key)) {
         return false;
      }
      BlockState clientState = this.getBlockState(key);
      if (clientState.is(Blocks.BEDROCK)) {
         return false;
      }
      long placementTime = this.placementTime(key);
      Long breakTimestamp = this.serverBlockView.serverAirPositions().get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = this.serverBlockView.pendingPlacements().get(key).block();
         return block != null && block.defaultBlockState().isAir();
      }
      if (breakTime != Long.MIN_VALUE) {
         if (clientState.is(Blocks.OBSIDIAN)) {
            return false;
         }
         return true;
      }
      return clientState.isAir();
   }

   /**
    * Reimplements {@code WorldStateManager.isServerBedrockOrObsidian}.
    */
   public boolean isServerBedrockOrObsidian(BlockPos position) {
      BlockPos key = position.immutable();
      BlockState ghostState = this.serverBlockView.ghostBlocks().get(key);
      if (ghostState != null) {
         return ghostState.is(Blocks.OBSIDIAN) || ghostState.is(Blocks.BEDROCK);
      }
      long placementTime = this.placementTime(key);
      Long breakTimestamp = this.serverBlockView.serverAirPositions().get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = this.serverBlockView.pendingPlacements().get(key).block();
         return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
      }
      if (breakTime != Long.MIN_VALUE) {
         return false;
      }
      Block block = this.getBlockState(key).getBlock();
      return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
   }

   /**
    * Reimplements {@code WorldStateManager.getServerBlockState}.
    */
   public BlockState getServerBlockState(BlockPos position) {
      BlockPos key = position.immutable();
      BlockState ghostState = this.serverBlockView.ghostBlocks().get(key);
      if (ghostState != null) {
         return ghostState;
      }
      long placementTime = this.placementTime(key);
      Long breakTimestamp = this.serverBlockView.serverAirPositions().get(key);
      long breakTime = breakTimestamp != null ? breakTimestamp : Long.MIN_VALUE;
      if (placementTime > breakTime) {
         Block block = this.serverBlockView.pendingPlacements().get(key).block();
         return block != null ? block.defaultBlockState() : AIR;
      }
      if (breakTime != Long.MIN_VALUE) {
         return AIR;
      }
      return this.getBlockState(key);
   }

   private long placementTime(BlockPos position) {
      var placement = this.serverBlockView.pendingPlacements().get(position);
      return placement != null ? placement.createdAtMillis() : Long.MIN_VALUE;
   }
//#endif

   public boolean hasCrystalBase(BlockPos base, boolean serverBlockPos) {
//#if MC_1_21_11
      return this.isBedrockOrObsidian(base);
//#else
      return serverBlockPos ? this.isServerBedrockOrObsidian(base) : this.isBedrockOrObsidian(base);
//#endif
   }

   /**
    * Reimplements {@code WorldUtils.canSee} against the snapshot block view.
    */
   public boolean canSee(Vec3 origin, Vec3 target, BlockPos targetBlock, Direction targetFace) {
      if (target.distanceTo(origin) > 128.0D) {
         return false;
      }
      BlockRaycastContext context =
         new BlockRaycastContext.Builder(origin, target)
            .withCollisionContext(CollisionContext.empty())
            .build();
      BlockHitResult hit = RaycastUtils.raycast(this.blocks, context);
      if (hit.getType() == HitResult.Type.MISS) {
         return true;
      }
      if (hit.getLocation().distanceToSqr(target) < 1.0E-6D) {
         return true;
      }
      if (!hit.getBlockPos().equals(targetBlock)) {
         return false;
      }
      return hit.getDirection() == targetFace || targetFace == null;
   }

   public boolean canSee(Vec3 origin, Vec3 target) {
      return this.canSee(origin, target, BlockPos.containing(target), null);
   }

   public boolean canSeeAny(Vec3 origin, Iterable<Vec3> points) {
      for (Vec3 point : points) {
         if (this.canSee(origin, point)) {
            return true;
         }
      }
      return false;
   }

   /**
    * Reimplements {@code BlockInteractionUtils.isOutsidePlacementBounds}.
    */
   public boolean isOutsidePlacementBounds(BlockPos position) {
      if (!this.borderContains(position)) {
         return true;
      }
      if (!Level.isInSpawnableBounds(position)) {
         return true;
      }
      if (position.getY() >= this.topY) {
         return true;
      }
      return !(position.getY() >= this.minY);
   }

   private boolean borderContains(BlockPos position) {
      return this.border.isWithinBounds(position);
   }

   /**
    * Reimplements {@code BlockInteractionUtils.getStrictDirections}.
    */
   public List<Direction> getStrictDirections(BlockPos position) {
      ArrayList<Direction> directions = new ArrayList<>(List.of(PLACEMENT_DIRECTIONS));
      if (position == null) {
         return directions;
      }
      if (this.strictDirectionChoice == AntiCheatStrictDirectionChoice.NCP) {
         for (Direction direction : PLACEMENT_DIRECTIONS) {
            BlockPos neighbor = position.relative(direction);
            BlockState neighborState = this.getBlockState(neighbor);
            if (this.isPlacementOccupied(neighbor)) {
               if (neighborState.isSolidRender()) {
                  directions.remove(direction);
               }
            }
         }
      }
      // getTopY() is the exclusive build ceiling: the top face of a block at
      // ceiling-1 has no block above it to click against. Use >= to match
      // BlockInteractionUtils.getStrictDirections, otherwise the snapshot scan
      // proposes UP placements the live path (and the server) reject.
      if ((position.getY() + 1) >= this.topY) {
         directions.remove(Direction.UP);
      }
      double deltaX = this.eyePosition.x - position.getCenter().x;
      double deltaZ = this.eyePosition.z - position.getCenter().z;
      if (deltaX > 0.5D) {
         directions.remove(Direction.WEST);
      } else if (deltaX < -0.5D) {
         directions.remove(Direction.EAST);
      } else {
         directions.remove(Direction.WEST);
         directions.remove(Direction.EAST);
      }
      if (deltaZ > 0.5D) {
         directions.remove(Direction.NORTH);
      } else if (deltaZ < -0.5D) {
         directions.remove(Direction.SOUTH);
      } else {
         directions.remove(Direction.NORTH);
         directions.remove(Direction.SOUTH);
      }
      if (this.strictDirectionChoice == AntiCheatStrictDirectionChoice.GRIM) {
         boolean sampleAbove = this.bodySamples.stream().noneMatch(sample -> sample.y > position.getY() + 1);
         boolean sampleBelow = this.bodySamples.stream().noneMatch(sample -> sample.y < position.getY());
         if (sampleAbove) {
            directions.remove(Direction.UP);
         }
         if (sampleBelow) {
            directions.remove(Direction.DOWN);
         }
      } else {
         if (this.eyePosition.y < position.getY()) {
            directions.remove(Direction.UP);
         }
         if (this.eyePosition.y > position.getY()) {
            directions.remove(Direction.DOWN);
         }
      }
      return directions;
   }

   /**
    * Reimplements {@code BlockInteractionUtils.findSupportDirection}.
    */
   public Direction findSupportDirection(BlockPos position, boolean strictDirection) {
      for (Direction direction : PLACEMENT_DIRECTIONS) {
         BlockPos neighbor = position.relative(direction);
         if (neighbor.getY() >= this.topY) {
            continue;
         }
         if (!this.borderContains(neighbor)) {
            continue;
         }
         if (this.isPlacementOccupied(neighbor)) {
            if (!strictDirection) {
               return direction;
            }
            if (this.getStrictDirections(neighbor).contains(direction.getOpposite())) {
               return direction;
            }
         }
      }
      return null;
   }

   /**
    * Reimplements {@code BlockInteractionUtils.hasBlockingEntity}.
    */
   private boolean hasBlockingEntity(AABB bounds, boolean playersOnly, boolean ignoreCrystals) {
      for (EntitySample sample : this.entities) {
         if (sample.removed()) {
            continue;
         }
         if (!sample.rawBounds().intersects(bounds)) {
            continue;
         }
         if (sample.thrownExperienceBottle() || sample.itemEntity() || sample.itemFrame()
            || sample.fireworkRocket() || sample.experienceOrb()) {
            continue;
         }
         AABB entityBounds = sample.rawBounds();
         if (!BoundingBoxUtils.hasVolumeOverlap(bounds, entityBounds) && !sample.localPlayer()) {
            continue;
         }
         if (sample.endCrystal() && ignoreCrystals) {
            continue;
         }
         if (sample.arrow()) {
            continue;
         }
         if (sample.player()) {
            if (sample.rawBounds().intersects(bounds)) {
               return true;
            }
         } else if (!playersOnly) {
            return true;
         }
      }
      return false;
   }

   /**
    * Reimplements {@code BlockInteractionUtils.canPlaceAt}.
    */
   public boolean canPlaceAt(BlockPos position) {
      if (this.isOutsidePlacementBounds(position)) {
         return false;
      }
      if (this.isPlacementOccupied(position)) {
         return false;
      }
      return !this.hasBlockingEntity(new AABB(position), false, false);
   }

   /**
    * Explosion damage computed entirely from snapshot data.
    *
    * @param explosionPosition Center of the explosion
    * @param sample Captured target data
    * @param ignoredPositions Blocks treated as transparent by the exposure ray
    * @param solidPosition Block treated as solid by the exposure ray
    * @return Damage the target would take
    */
   public float getExplosionDamage(
      Vec3 explosionPosition, LivingSample sample, Collection<BlockPos> ignoredPositions, BlockPos solidPosition
   ) {
      return DamageUtils.getExplosionDamage(
         this.blocks, this.damageSources, this.difficulty, sample, explosionPosition,
         6.0D, true, ignoredPositions, solidPosition
      );
   }

   /**
    * Mirrors {@code AutoCrystalModule.calculateExplosionDamage} against the
    * snapshot.
    */
   public float calculateExplosionDamage(LivingSample sample, BlockPos base, boolean ignoreBaseBlock) {
      BlockPos trackedBlock = this.unconfirmedBreak;
      boolean useIgnoredBlocks = ignoreBaseBlock
         || (trackedBlock != null && this.miningPosition != null && trackedBlock.equals(this.miningPosition));
      Collection<BlockPos> damageIgnoredBlocks = useIgnoredBlocks
         ? this.ignoredBlocks
         : Collections.emptyList();
      BlockPos ignoredBase = ignoreBaseBlock ? base.immutable() : null;
      if (sample.player() && !sample.fallFlying() && sample.collisionAtFeet()) {
         Set<BlockPos> phasedBlocks = new HashSet<>(damageIgnoredBlocks);
         AABB bounds = sample.bounds();
         for (BlockPos position : BlockPos.betweenClosed(
            Mth.floor(bounds.minX), Mth.floor(bounds.minY), Mth.floor(bounds.minZ),
            Mth.floor(bounds.maxX), Mth.floor(bounds.maxY), Mth.floor(bounds.maxZ)
         )) {
            phasedBlocks.add(position.immutable());
         }
         damageIgnoredBlocks = phasedBlocks;
      }
      Vec3 explosionPosition = Vec3.upFromBottomCenterOf(base, 1.0D);
      return this.getExplosionDamage(explosionPosition, sample, damageIgnoredBlocks, ignoredBase);
   }

   private static long chunkKey(int chunkX, int chunkZ) {
      return ((long) chunkX & 0xFFFFFFFFL) | (((long) chunkZ & 0xFFFFFFFFL) << 32);
   }

   private static long sectionKey(int sectionX, int sectionY, int sectionZ) {
      return ((long) (sectionX & 0x3FFFFFF) << 38)
         | ((long) (sectionZ & 0x3FFFFFF) << 12)
         | (sectionY & 0xFFF);
   }
}
