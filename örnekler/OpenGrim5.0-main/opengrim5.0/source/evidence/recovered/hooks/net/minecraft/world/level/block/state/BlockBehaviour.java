 
















package net.minecraft.world.level.block.state;

import a.FJ;
import a.YJ;
import a.Yx;
import b.b;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.fabricmc.fabric.mixin.content.registry.BlockBehaviourAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BlockBehaviour
implements FeatureElement,
BlockBehaviourAccessor {
    protected static final Direction[] UPDATE_SHAPE_ORDER = new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP};
    protected final boolean hasCollision;
    protected final float explosionResistance;
    protected final boolean isRandomlyTicking;
    protected final SoundType soundType;
    protected final float friction;
    protected final float speedFactor;
    protected final float jumpFactor;
    protected final float bounceRestitution;
    protected final boolean dynamicShape;
    protected final FeatureFlagSet requiredFeatures;
    protected final Properties properties;
    protected final Optional<ResourceKey<LootTable>> drops;
    protected final String descriptionId;

    public BlockBehaviour(Properties properties) {
        this.hasCollision = properties.hasCollision;
        this.drops = properties.effectiveDrops();
        this.descriptionId = properties.effectiveDescriptionId();
        this.explosionResistance = properties.explosionResistance;
        this.isRandomlyTicking = properties.isRandomlyTicking;
        this.soundType = properties.soundType;
        this.friction = properties.friction;
        this.speedFactor = properties.speedFactor;
        this.jumpFactor = properties.jumpFactor;
        this.bounceRestitution = properties.bounceRestitution;
        this.dynamicShape = properties.dynamicShape;
        this.requiredFeatures = properties.requiredFeatures;
        this.properties = properties;
    }

    public Properties properties() {
        return this.properties;
    }

    protected BlockState rotate(BlockState blockState, Rotation rotation) {
        return blockState;
    }

    protected long getSeed(BlockState blockState, BlockPos blockPos) {
        return Mth.getSeed((Vec3i)blockPos);
    }

    protected void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
    }

    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return Shapes.block();
    }

    protected abstract MapCodec<? extends Block> codec();

    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }

    public final String getDescriptionId() {
        return this.descriptionId;
    }

    protected boolean shouldChangedStateKeepBlockEntity(BlockState blockState) {
        return false;
    }

    protected VoxelShape getEntityInsideCollisionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Entity entity) {
        return Shapes.block();
    }

    protected void updateIndirectNeighbourShapes(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, int n, int n2) {
    }

    protected void affectNeighborsAfterRemoval(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, boolean bl) {
    }

    protected BlockState updateShape(BlockState blockState, LevelReader levelReader, ScheduledTickAccess scheduledTickAccess, BlockPos blockPos, Direction direction, BlockPos blockPos2, BlockState blockState2, RandomSource randomSource) {
        return blockState;
    }

    public static <B extends Block> MapCodec<B> simpleCodec(Function<Properties, B> function) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(BlockBehaviour.propertiesCodec()).apply((Applicative)instance, function));
    }

    protected void entityInside(BlockState blockState, Level level, BlockPos blockPos, Entity entity, InsideBlockEffectApplier insideBlockEffectApplier, boolean bl) {
    }

    protected VoxelShape getCollisionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return this.hasCollision ? blockState.getShape(blockGetter, blockPos) : Shapes.empty();
    }

    public final Optional<ResourceKey<LootTable>> getLootTable() {
        return this.drops;
    }

    protected void spawnAfterBreak(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, ItemStack itemStack, boolean bl) {
    }

    protected boolean skipRendering(BlockState blockState, BlockState blockState2, Direction direction) {
        return false;
    }

    protected boolean hasAnalogOutputSignal(BlockState blockState) {
        return false;
    }

    protected float getMaxHorizontalOffset() {
        return 0.25f;
    }

    protected float getMaxVerticalOffset() {
        return 0.2f;
    }

    protected boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return blockState.canBeReplaced() && (blockPlaceContext.getItemInHand().isEmpty() || !blockPlaceContext.getItemInHand().is(this.asItem()));
    }

    protected boolean canBeReplaced(BlockState blockState, Fluid fluid) {
        return blockState.canBeReplaced() || !blockState.isSolid();
    }

    protected VoxelShape getOcclusionShape(BlockState blockState) {
        return blockState.getShape((BlockGetter)EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    protected VoxelShape getBlockSupportShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return this.getCollisionShape(blockState, blockGetter, blockPos, CollisionContext.empty());
    }

    protected boolean isRandomlyTicking(BlockState blockState) {
        return this.isRandomlyTicking;
    }

    protected static <B extends Block> RecordCodecBuilder<B, Properties> propertiesCodec() {
        return Properties.CODEC.fieldOf("properties").forGetter(BlockBehaviour::properties);
    }

    protected FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.defaultFluidState();
    }

    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        return InteractionResult.PASS;
    }

    protected boolean triggerEvent(BlockState blockState, Level level, BlockPos blockPos, int n, int n2) {
        return false;
    }

    protected RenderShape getRenderShape(BlockState blockState) {
        RenderShape renderShape = RenderShape.MODEL;
        b b2 = new b(true, (Object)renderShape);
        Yx yx = new Yx(FJ.I((BlockState)blockState));
        yx.R();
        if (yx.w()) {
            b2.d((Object)RenderShape.INVISIBLE);
        }
        return b2.a() ? (RenderShape)b2.b() : renderShape;
    }

    protected boolean useShapeForLightOcclusion(BlockState blockState) {
        return false;
    }

    protected void onExplosionHit(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, Explosion explosion, BiConsumer<ItemStack, BlockPos> biConsumer) {
        if (blockState.isAir() || explosion.getBlockInteraction() == Explosion.BlockInteraction.TRIGGER_BLOCK) {
            return;
        }
        Block block = blockState.getBlock();
        boolean bl = explosion.getIndirectSourceEntity() instanceof Player;
        if (block.dropFromExplosion(explosion)) {
            BlockEntity blockEntity = blockState.hasBlockEntity() ? serverLevel.getBlockEntity(blockPos) : null;
            LootParams.Builder builder = new LootParams.Builder(serverLevel).withParameter(LootContextParams.ORIGIN, (Object)Vec3.atCenterOf((Vec3i)blockPos)).withParameter(LootContextParams.TOOL, (Object)ItemStack.EMPTY).withOptionalParameter(LootContextParams.BLOCK_ENTITY, (Object)blockEntity).withOptionalParameter(LootContextParams.THIS_ENTITY, (Object)explosion.getDirectSourceEntity());
            if (explosion.getBlockInteraction() == Explosion.BlockInteraction.DESTROY_WITH_DECAY) {
                builder.withParameter(LootContextParams.EXPLOSION_RADIUS, (Object)Float.valueOf(explosion.radius()));
            }
            blockState.spawnAfterBreak(serverLevel, blockPos, ItemStack.EMPTY, bl);
            blockState.getDrops(builder).forEach(itemStack -> biConsumer.accept((ItemStack)itemStack, blockPos));
        }
        serverLevel.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
        block.wasExploded(serverLevel, blockPos, explosion);
    }

    protected boolean isCollisionShapeFullBlock(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return Block.isShapeFullBlock(blockState.getCollisionShape(blockGetter, blockPos));
    }

    protected boolean isPathfindable(BlockState blockState, PathComputationType pathComputationType) {
        return switch (1.$SwitchMap$net$minecraft$world$level$pathfinder$PathComputationType[pathComputationType.ordinal()]) {
            case 1 -> {
                if (!blockState.isCollisionShapeFullBlock((BlockGetter)EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                    yield true;
                }
                yield false;
            }
            case 2 -> blockState.getFluidState().is(FluidTags.WATER);
            case 3 -> {
                if (!blockState.isCollisionShapeFullBlock((BlockGetter)EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    protected void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, Orientation orientation, boolean bl) {
    }

    protected VoxelShape getVisualShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return this.getCollisionShape(blockState, blockGetter, blockPos, collisionContext);
    }

    protected float getDestroyProgress(BlockState blockState, Player player, BlockGetter blockGetter, BlockPos blockPos) {
        float f = blockState.getDestroySpeed(blockGetter, blockPos);
        if (f == -1.0f) {
            return 0.0f;
        }
        int n = player.hasCorrectToolForDrops(blockState) ? 30 : 100;
        return player.getDestroySpeed(blockState) / f / (float)n;
    }

    public float defaultDestroyTime() {
        return this.properties.destroyTime;
    }

    protected void onProjectileHit(Level level, BlockState blockState, BlockHitResult blockHitResult, Projectile projectile) {
    }

    protected VoxelShape getInteractionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return Shapes.empty();
    }

    protected float getShadeBrightness(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        b b2 = new b(true);
        YJ yJ = new YJ();
        yJ.R();
        if (yJ.w()) {
            b2.d((Object)Float.valueOf(yJ.L()));
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        return blockState.isCollisionShapeFullBlock(blockGetter, blockPos) ? 0.2f : 1.0f;
    }

    protected boolean isSignalSource(BlockState blockState) {
        return false;
    }

    protected MenuProvider getMenuProvider(BlockState blockState, Level level, BlockPos blockPos) {
        return null;
    }

    protected int getLightDampening(BlockState blockState) {
        if (blockState.isSolidRender()) {
            return 15;
        }
        return blockState.propagatesSkylightDown() ? 0 : 1;
    }

    public boolean callIsRandomlyTicking(BlockState blockState) {
        return this.isRandomlyTicking(blockState);
    }

    protected int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos blockPos, Direction direction) {
        return 0;
    }

    protected int getDirectSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return 0;
    }

    protected ItemStack getCloneItemStack(LevelReader levelReader, BlockPos blockPos, BlockState blockState, boolean bl) {
        return new ItemStack(this.asItem());
    }

    protected SoundType getSoundType(BlockState blockState) {
        return this.soundType;
    }

    public MapColor defaultMapColor() {
        return (MapColor)this.properties.mapColor.apply(this.asBlock().defaultBlockState());
    }

    protected boolean propagatesSkylightDown(BlockState blockState) {
        return !Block.isShapeFullBlock(blockState.getShape((BlockGetter)EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) && blockState.getFluidState().isEmpty();
    }

    protected boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
        return true;
    }

    protected void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
    }

    protected List<ItemStack> getDrops(BlockState blockState, LootParams.Builder builder) {
        if (this.drops.isEmpty()) {
            return Collections.emptyList();
        }
        LootParams lootParams = builder.withParameter(LootContextParams.BLOCK_STATE, (Object)blockState).create(LootContextParamSets.BLOCK);
        ServerLevel serverLevel = lootParams.getLevel();
        LootTable lootTable = serverLevel.getServer().reloadableRegistries().getLootTable(this.drops.get());
        return lootTable.getRandomItems(lootParams);
    }

    protected abstract Block asBlock();

    protected InteractionResult useItemOn(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    protected void attack(BlockState blockState, Level level, BlockPos blockPos, Player player) {
    }

    protected BlockState mirror(BlockState blockState, Mirror mirror) {
        return blockState;
    }

    protected int ownSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return 0;
    }

    public abstract Item asItem();

    protected int getSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return this.ownSignal(blockState, blockGetter, blockPos);
    }

    protected void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
    }
}
