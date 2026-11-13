 
















package net.minecraft.world.level.block;

import a.FJ;
import a.UZ;
import a.V3;
import a._P;
import a.uM;
import b.b;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.block.v1.FabricBlock;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

public class Block
extends BlockBehaviour
implements ItemLike,
FabricBlock {
    public static final MapCodec<Block> CODEC = Block.simpleCodec(Block::new);
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Holder.Reference<Block> builtInRegistryHolder = BuiltInRegistries.BLOCK.createIntrusiveHolder((Object)this);
    public static final IdMapper<BlockState> BLOCK_STATE_REGISTRY = new IdMapper();
    private static final LoadingCache<VoxelShape, Boolean> SHAPE_FULL_BLOCK_CACHE = CacheBuilder.newBuilder().maximumSize(512L).weakKeys().build((CacheLoader)new  );
    public static final int UPDATE_NEIGHBORS = 1;
    public static final int UPDATE_CLIENTS = 2;
    public static final int UPDATE_INVISIBLE = 4;
    public static final int UPDATE_IMMEDIATE = 8;
    public static final int UPDATE_KNOWN_SHAPE = 16;
    public static final int UPDATE_SUPPRESS_DROPS = 32;
    public static final int UPDATE_MOVE_BY_PISTON = 64;
    public static final int UPDATE_SKIP_SHAPE_UPDATE_ON_WIRE = 128;
    public static final int UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS = 256;
    public static final int UPDATE_SKIP_ON_PLACE = 512;
    public static final int UPDATE_NONE = 260;
    public static final int UPDATE_ALL = 3;
    public static final int UPDATE_ALL_IMMEDIATE = 11;
    public static final int UPDATE_SKIP_ALL_SIDEEFFECTS = 816;
    public static final float INDESTRUCTIBLE = -1.0f;
    public static final float INSTANT = 0.0f;
    public static final int UPDATE_LIMIT = 512;
    protected final StateDefinition<Block, BlockState> stateDefinition;
    private BlockState defaultBlockState;
    private Item item;
    private static final int CACHE_SIZE = 256;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<ShapePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
        2 var0 = new  ;
        var0.defaultReturnValue((byte)127);
        return var0;
    });

    public MutableComponent getName() {
        return Component.translatable((String)this.getDescriptionId());
    }

    public Block(BlockBehaviour.Properties properties) {
        super(properties);
        String string;
        StateDefinition.Builder builder = new StateDefinition.Builder((Object)this);
        this.createBlockStateDefinition((StateDefinition.Builder<Block, BlockState>)builder);
        this.stateDefinition = builder.create(Block::defaultBlockState, BlockState::new);
        this.registerDefaultState((BlockState)this.stateDefinition.any());
        if (SharedConstants.IS_RUNNING_IN_IDE && !(string = this.getClass().getSimpleName()).endsWith("Block")) {
            LOGGER.error("Block classes should end with Block and {} doesn't.", (Object)string);
        }
    }

    public String toString() {
        return "Block{" + BuiltInRegistries.BLOCK.wrapAsHolder((Object)this).getRegisteredName() + "}";
    }

    public static int getId(BlockState blockState) {
        if (blockState == null) {
            return 0;
        }
        int n = BLOCK_STATE_REGISTRY.getId((Object)blockState);
        return n == -1 ? 0 : n;
    }

    public void destroy(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState) {
    }

    public static VoxelShape box(double d, double d2, double d3, double d4, double d5, double d6) {
        return Shapes.box((double)(d / 16.0), (double)(d2 / 16.0), (double)(d3 / 16.0), (double)(d4 / 16.0), (double)(d5 / 16.0), (double)(d6 / 16.0));
    }

    public static VoxelShape column(double d, double d2, double d3) {
        return Block.column(d, d, d2, d3);
    }

    public static VoxelShape column(double d, double d2, double d3, double d4) {
        double d5 = d / 2.0;
        double d6 = d2 / 2.0;
        return Block.box(8.0 - d5, d3, 8.0 - d6, 8.0 + d5, d4, 8.0 + d6);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    public StateDefinition<Block, BlockState> getStateDefinition() {
        return this.stateDefinition;
    }

    protected static boolean dropFromBlockInteractLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, BlockState blockState, BlockEntity blockEntity, ItemInstance itemInstance, Entity entity, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        return Block.dropFromLootTable(serverLevel, resourceKey, builder -> builder.withParameter(LootContextParams.BLOCK_STATE, (Object)blockState).withOptionalParameter(LootContextParams.BLOCK_ENTITY, (Object)blockEntity).withOptionalParameter(LootContextParams.INTERACTING_ENTITY, (Object)entity).withOptionalParameter(LootContextParams.TOOL, (Object)itemInstance).create(LootContextParamSets.BLOCK_INTERACT), biConsumer);
    }

    public static VoxelShape cube(double d) {
        return Block.cube(d, d, d);
    }

    public static VoxelShape cube(double d, double d2, double d3) {
        double d4 = d2 / 2.0;
        return Block.column(d, d3, 8.0 - d4, 8.0 + d4);
    }

    protected final void registerDefaultState(BlockState blockState) {
        this.defaultBlockState = blockState;
    }

    public final BlockState defaultBlockState() {
        return this.defaultBlockState;
    }

    protected Function<BlockState, VoxelShape> getShapeForEachState(Function<BlockState, VoxelShape> function) {
        return arg_0 -> ((ImmutableMap)((ImmutableMap)this.stateDefinition.getPossibleStates().stream().collect(ImmutableMap.toImmutableMap(Function.identity(), function)))).get(arg_0);
    }

    protected Function<BlockState, VoxelShape> getShapeForEachState(Function<BlockState, VoxelShape> function, Property<?> ... propertyArray) {
        Map<Property, Object> map = Arrays.stream(propertyArray).collect(Collectors.toMap(property -> property, property -> property.getPossibleValues().getFirst()));
        ImmutableMap immutableMap = (ImmutableMap)this.stateDefinition.getPossibleStates().stream().filter(blockState -> map.entrySet().stream().allMatch(entry -> blockState.getValue((Property)entry.getKey()) == entry.getValue())).collect(ImmutableMap.toImmutableMap(Function.identity(), function));
        return blockState -> {
            for (Map.Entry entry : map.entrySet()) {
                blockState = Block.setValueHelper(blockState, (Property)entry.getKey(), entry.getValue());
            }
            return (VoxelShape)immutableMap.get(blockState);
        };
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return this.defaultBlockState();
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    }

    public static BlockState updateFromNeighbourShapes(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockState blockState2 = blockState;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (Direction direction : UPDATE_SHAPE_ORDER) {
            mutableBlockPos.setWithOffset((Vec3i)blockPos, direction);
            blockState2 = blockState2.updateShape((LevelReader)levelAccessor, (ScheduledTickAccess)levelAccessor, blockPos, direction, (BlockPos)mutableBlockPos, levelAccessor.getBlockState((BlockPos)mutableBlockPos), levelAccessor.getRandom());
        }
        return blockState2;
    }

    public static void updateOrDestroy(BlockState blockState, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, int n, int n2) {
        if (blockState2 != blockState) {
            if (blockState2.isAir()) {
                if (!levelAccessor.isClientSide()) {
                    levelAccessor.destroyBlock(blockPos, (n & 0x20) == 0, null, n2);
                }
            } else {
                levelAccessor.setBlock(blockPos, blockState2, n & 0xFFFFFFDF, n2);
            }
        }
    }

    public static void updateOrDestroy(BlockState blockState, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, int n) {
        Block.updateOrDestroy(blockState, blockState2, levelAccessor, blockPos, n, 512);
    }

    public static boolean isExceptionForConnection(BlockState blockState) {
        return blockState.getBlock() instanceof LeavesBlock || blockState.is((Object)Blocks.BARRIER) || blockState.is((Object)Blocks.CARVED_PUMPKIN) || blockState.is((Object)Blocks.JACK_O_LANTERN) || blockState.is((Object)Blocks.MELON) || blockState.is((Object)Blocks.PUMPKIN) || blockState.is(BlockTags.SHULKER_BOXES);
    }

    protected void spawnDestroyParticles(Level level, Player player, BlockPos blockPos, BlockState blockState) {
        level.levelEvent((Entity)((Object)player), 2001, blockPos, Block.getId(blockState));
    }

    public BlockState playerWillDestroy(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        this.spawnDestroyParticles(level, player, blockPos, blockState);
        if (blockState.is(BlockTags.GUARDED_BY_PIGLINS) && level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            PiglinAi.angerNearbyPiglins((ServerLevel)serverLevel, (Player)player, (boolean)false);
        }
        level.gameEvent((Holder)GameEvent.BLOCK_DESTROY, blockPos, GameEvent.Context.of((Entity)((Object)player), (BlockState)blockState));
        return blockState;
    }

    public static BlockState pushEntitiesUp(BlockState blockState, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos) {
        VoxelShape voxelShape = Shapes.joinUnoptimized((VoxelShape)blockState.getCollisionShape((BlockGetter)levelAccessor, blockPos), (VoxelShape)blockState2.getCollisionShape((BlockGetter)levelAccessor, blockPos), (BooleanOp)BooleanOp.ONLY_SECOND).move((Vec3i)blockPos);
        if (voxelShape.isEmpty()) {
            return blockState2;
        }
        List list = levelAccessor.getEntities(null, voxelShape.bounds());
        for (Entity entity : list) {
            double d = Shapes.collide((Direction.Axis)Direction.Axis.Y, (AABB)entity.getBoundingBox().move(0.0, 1.0, 0.0), List.of(voxelShape), (double)-1.0);
            entity.teleportRelative(0.0, 1.0 + d, 0.0);
        }
        return blockState2;
    }

    @Deprecated
    public Holder.Reference<Block> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource) {
    }

    public boolean dropFromExplosion(Explosion explosion) {
        return true;
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState blockState, BlockState blockState2, Property<T> property) {
        return (BlockState)blockState2.setValue(property, blockState.getValue(property));
    }

    public final BlockState withPropertiesOf(BlockState blockState) {
        BlockState blockState2 = this.defaultBlockState();
        for (Property property : blockState.getBlock().getStateDefinition().getProperties()) {
            if (!blockState2.hasProperty(property)) continue;
            blockState2 = Block.copyProperty(blockState, blockState2, property);
        }
        return blockState2;
    }

    protected void popExperience(ServerLevel serverLevel, BlockPos blockPos, int n) {
        if (((Boolean)serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue()) {
            ExperienceOrb.award((ServerLevel)serverLevel, (Vec3)Vec3.atCenterOf((Vec3i)blockPos), (int)n);
        }
    }

    public boolean hasDynamicShape() {
        return this.dynamicShape;
    }

    public float getExplosionResistance() {
        return this.explosionResistance;
    }

    public float getFriction() {
        b b2 = new b(true);
        uM uM2 = (uM)_P.H(uM.class);
        if (uM2 != null && uM2.L()) {
            Block block = this;
            if (uM2.r().P() && block == Blocks.SLIME_BLOCK) {
                b2.d((Object)Float.valueOf(Blocks.OBSIDIAN.getFriction()));
            }
            if (uM2.G().P() && (block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.BLUE_ICE || block == Blocks.FROSTED_ICE) && !V3.p.options.keyJump.isDown()) {
                b2.d((Object)Float.valueOf(Blocks.OBSIDIAN.getFriction()));
            }
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        return this.friction;
    }

    public static boolean shouldRenderFace(BlockState blockState, BlockState blockState2, Direction direction) {
        VoxelShape voxelShape = blockState2.getFaceOcclusionShape(direction.getOpposite());
        if (voxelShape == Shapes.block()) {
            boolean bl = false;
            b b2 = new b(true, (Object)bl);
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L()) {
                b2.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b2.b()).booleanValue()));
            }
            return b2.a() ? (Boolean)b2.b() : bl;
        }
        if (blockState.skipRendering(blockState2, direction)) {
            boolean bl = false;
            b b3 = new b(true, (Object)bl);
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L()) {
                b3.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b3.b()).booleanValue()));
            }
            return b3.a() ? (Boolean)b3.b() : bl;
        }
        if (voxelShape == Shapes.empty()) {
            boolean bl = true;
            b b4 = new b(true, (Object)bl);
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L()) {
                b4.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b4.b()).booleanValue()));
            }
            return b4.a() ? (Boolean)b4.b() : bl;
        }
        VoxelShape voxelShape2 = blockState.getFaceOcclusionShape(direction);
        if (voxelShape2 == Shapes.empty()) {
            boolean bl = true;
            b b5 = new b(true, (Object)bl);
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L()) {
                b5.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b5.b()).booleanValue()));
            }
            return b5.a() ? (Boolean)b5.b() : bl;
        }
        ShapePairKey shapePairKey = new ShapePairKey(voxelShape2, voxelShape);
        Object2ByteLinkedOpenHashMap<ShapePairKey> object2ByteLinkedOpenHashMap = OCCLUSION_CACHE.get();
        byte by = object2ByteLinkedOpenHashMap.getAndMoveToFirst((Object)shapePairKey);
        if (by != 127) {
            boolean bl = by != 0;
            b b6 = new b(true, (Object)bl);
            UZ uZ = (UZ)_P.H(UZ.class);
            if (uZ != null && uZ.L()) {
                b6.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b6.b()).booleanValue()));
            }
            return b6.a() ? (Boolean)b6.b() : bl;
        }
        boolean bl = Shapes.joinIsNotEmpty((VoxelShape)voxelShape2, (VoxelShape)voxelShape, (BooleanOp)BooleanOp.ONLY_FIRST);
        if (object2ByteLinkedOpenHashMap.size() == 256) {
            object2ByteLinkedOpenHashMap.removeLastByte();
        }
        object2ByteLinkedOpenHashMap.putAndMoveToFirst((Object)shapePairKey, (byte)(bl ? 1 : 0));
        boolean bl2 = bl;
        b b7 = new b(true, (Object)bl2);
        UZ uZ = (UZ)_P.H(UZ.class);
        if (uZ != null && uZ.L()) {
            b7.d((Object)uZ.p(FJ.I((BlockState)blockState), ((Boolean)b7.b()).booleanValue()));
        }
        return b7.a() ? (Boolean)b7.b() : bl2;
    }

    public static void dropResources(BlockState blockState, Level level, BlockPos blockPos, BlockEntity blockEntity, Entity entity, ItemStack itemStack2) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            Block.getDrops(blockState, serverLevel, blockPos, blockEntity, entity, itemStack2).forEach(itemStack -> Block.popResource(level, blockPos, itemStack));
            blockState.spawnAfterBreak(serverLevel, blockPos, itemStack2, true);
        }
    }

    public static void dropResources(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, BlockEntity blockEntity) {
        if (levelAccessor instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)levelAccessor;
            Block.getDrops(blockState, serverLevel, blockPos, blockEntity).forEach(itemStack -> Block.popResource((Level)serverLevel, blockPos, itemStack));
            blockState.spawnAfterBreak(serverLevel, blockPos, ItemStack.EMPTY, true);
        }
    }

    public static void dropResources(BlockState blockState, Level level, BlockPos blockPos) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            Block.getDrops(blockState, serverLevel, blockPos, null).forEach(itemStack -> Block.popResource(level, blockPos, itemStack));
            blockState.spawnAfterBreak(serverLevel, blockPos, ItemStack.EMPTY, true);
        }
    }

    public void wasExploded(ServerLevel serverLevel, BlockPos blockPos, Explosion explosion) {
    }

    public float getSpeedFactor() {
        b b2 = new b(true);
        uM uM2 = (uM)_P.H(uM.class);
        if (uM2 != null && uM2.L()) {
            Block block = this;
            if (uM2.w().P() && block == Blocks.SOUL_SAND) {
                b2.d((Object)Float.valueOf(Blocks.OBSIDIAN.getSpeedFactor()));
            }
            if (uM2.R().P() && block == Blocks.HONEY_BLOCK) {
                b2.d((Object)Float.valueOf(Blocks.OBSIDIAN.getSpeedFactor()));
            }
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        return this.speedFactor;
    }

    public float getJumpFactor() {
        return this.jumpFactor;
    }

    public void handlePrecipitation(BlockState blockState, Level level, BlockPos blockPos, Biome.Precipitation precipitation) {
    }

    public boolean isPossibleToRespawnInThis(BlockState blockState) {
        return !blockState.isSolid() && !blockState.liquid();
    }

    protected static boolean dropFromLootTable(ServerLevel serverLevel, ResourceKey<LootTable> resourceKey, Function<LootParams.Builder, LootParams> function, BiConsumer<ServerLevel, ItemStack> biConsumer) {
        LootParams lootParams;
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(resourceKey);
        ObjectArrayList objectArrayList = lootTable.getRandomItems(lootParams = function.apply(new LootParams.Builder(serverLevel)));
        if (!objectArrayList.isEmpty()) {
            objectArrayList.forEach(itemStack -> biConsumer.accept(serverLevel, (ItemStack)itemStack));
            return true;
        }
        return false;
    }

    private static void popResource(Level level, Supplier<ItemEntity> supplier, ItemStack itemStack) {
        block3: {
            block2: {
                if (!(level instanceof ServerLevel)) break block2;
                ServerLevel serverLevel = (ServerLevel)level;
                if (!itemStack.isEmpty() && ((Boolean)serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue()) break block3;
            }
            return;
        }
        ItemEntity itemEntity = supplier.get();
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity((Entity)itemEntity);
    }

    public static void popResource(Level level, BlockPos blockPos, ItemStack itemStack) {
        double d = (double)EntityTypes.ITEM.getHeight() / 2.0;
        RandomSource randomSource = level.getRandom();
        double d2 = (double)blockPos.getX() + 0.5 + Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25);
        double d3 = (double)blockPos.getY() + 0.5 + Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25) - d;
        double d4 = (double)blockPos.getZ() + 0.5 + Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25);
        Block.popResource(level, () -> new ItemEntity(level, d2, d3, d4, itemStack), itemStack);
    }

    public void playerDestroy(Level level, Player player, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack) {
        player.awardStat(Stats.BLOCK_MINED.get((Object)this));
        player.causeFoodExhaustion(0.005f);
        Block.dropResources(blockState, level, blockPos, blockEntity, (Entity)((Object)player), itemStack);
    }

    public static boolean canSupportRigidBlock(BlockGetter blockGetter, BlockPos blockPos) {
        return blockGetter.getBlockState(blockPos).isFaceSturdy(blockGetter, blockPos, Direction.UP, SupportType.RIGID);
    }

    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
    }

    public static boolean canSupportCenter(LevelReader levelReader, BlockPos blockPos, Direction direction) {
        BlockState blockState = levelReader.getBlockState(blockPos);
        if (direction == Direction.DOWN && blockState.is(BlockTags.UNSTABLE_BOTTOM_CENTER)) {
            return false;
        }
        return blockState.isFaceSturdy((BlockGetter)levelReader, blockPos, direction, SupportType.CENTER);
    }

    public float getBounceRestitution() {
        return this.bounceRestitution;
    }

    public static boolean isShapeFullBlock(VoxelShape voxelShape) {
        return (Boolean)SHAPE_FULL_BLOCK_CACHE.getUnchecked((Object)voxelShape);
    }

    public static void popResourceFromFace(Level level, BlockPos blockPos, Direction direction, ItemStack itemStack) {
        int n = direction.getStepX();
        int n2 = direction.getStepY();
        int n3 = direction.getStepZ();
        double d = (double)EntityTypes.ITEM.getWidth() / 2.0;
        double d2 = (double)EntityTypes.ITEM.getHeight() / 2.0;
        RandomSource randomSource = level.getRandom();
        double d3 = (double)blockPos.getX() + 0.5 + (n == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25) : (double)n * (0.5 + d));
        double d4 = (double)blockPos.getY() + 0.5 + (n2 == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25) : (double)n2 * (0.5 + d2)) - d2;
        double d5 = (double)blockPos.getZ() + 0.5 + (n3 == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)-0.25, (double)0.25) : (double)n3 * (0.5 + d));
        double d6 = n == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)-0.1, (double)0.1) : (double)n * 0.1;
        double d7 = n2 == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)0.0, (double)0.1) : (double)n2 * 0.1 + 0.1;
        double d8 = n3 == 0 ? Mth.nextDouble((RandomSource)randomSource, (double)-0.1, (double)0.1) : (double)n3 * 0.1;
        Block.popResource(level, () -> new ItemEntity(level, d3, d4, d5, itemStack, d6, d7, d8), itemStack);
    }

    protected void tryDropExperience(ServerLevel serverLevel, BlockPos blockPos, ItemStack itemStack, IntProvider intProvider) {
        int n = EnchantmentHelper.processBlockExperience((ServerLevel)serverLevel, (ItemStack)itemStack, (int)intProvider.sample(serverLevel.getRandom()));
        if (n > 0) {
            this.popExperience(serverLevel, blockPos, n);
        }
    }

    private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(S s, Property<T> property, Object object) {
        return (S)((StateHolder)s.setValue(property, (Comparable)object));
    }

    public static VoxelShape boxZ(double d, double d2, double d3, double d4) {
        double d5 = d2 / 2.0;
        return Block.boxZ(d, 8.0 - d5, 8.0 + d5, d3, d4);
    }

    public static VoxelShape boxZ(double d, double d2, double d3) {
        return Block.boxZ(d, d, d2, d3);
    }

    public static VoxelShape boxZ(double d, double d2, double d3, double d4, double d5) {
        double d6 = d / 2.0;
        return Block.box(8.0 - d6, d2, d4, 8.0 + d6, d3, d5);
    }

    public static BlockState stateById(int n) {
        BlockState blockState = (BlockState)BLOCK_STATE_REGISTRY.byId(n);
        return blockState == null ? Blocks.AIR.defaultBlockState() : blockState;
    }

    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
    }

    public static VoxelShape[] boxes(int n, IntFunction<VoxelShape> intFunction) {
        return (VoxelShape[])IntStream.rangeClosed(0, n).mapToObj(intFunction).toArray(VoxelShape[]::new);
    }

    public static Block byItem(Item item) {
        if (item instanceof BlockItem) {
            BlockItem blockItem = (BlockItem)item;
            return blockItem.getBlock();
        }
        return Blocks.AIR;
    }

    public static List<ItemStack> getDrops(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, BlockEntity blockEntity, Entity entity, ItemInstance itemInstance) {
        LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, (Object)Vec3.atCenterOf((Vec3i)blockPos)).withParameter(LootContextParams.TOOL, (Object)itemInstance).withOptionalParameter(LootContextParams.THIS_ENTITY, (Object)entity).withOptionalParameter(LootContextParams.BLOCK_ENTITY, (Object)blockEntity);
        return blockState.getDrops(builder);
    }

    public static List<ItemStack> getDrops(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, BlockEntity blockEntity) {
        LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, (Object)Vec3.atCenterOf((Vec3i)blockPos)).withParameter(LootContextParams.TOOL, (Object)ItemStack.EMPTY).withOptionalParameter(LootContextParams.BLOCK_ENTITY, (Object)blockEntity);
        return blockState.getDrops(builder);
    }

    public static boolean isFaceFull(VoxelShape voxelShape, Direction direction) {
        VoxelShape voxelShape2 = voxelShape.getFaceShape(direction);
        return Block.isShapeFullBlock(voxelShape2);
    }

    @Override
    protected Block asBlock() {
        return this;
    }

    @Override
    public Item asItem() {
        if (this.item == null) {
            this.item = Item.byBlock(this);
        }
        return this.item;
    }

    public void fallOn(Level level, BlockState blockState, BlockPos blockPos, Entity entity, double d) {
        entity.causeFallDamage(d, 1.0f, entity.damageSources().fall());
    }
}