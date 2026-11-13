 
















package net.minecraft.world.item;

import a.P2;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.item.v1.CustomDamageHandler;
import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.impl.item.FabricItemInternals;
import net.fabricmc.fabric.impl.item.ItemExtensions;
import net.fabricmc.fabric.impl.transfer.item.ItemVariantCache;
import net.fabricmc.fabric.impl.transfer.item.ItemVariantImpl;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class Item
implements ItemLike,
FeatureElement,
FabricItem,
ItemExtensions,
ItemVariantCache {
    public static final Codec<Holder<Item>> CODEC = BuiltInRegistries.ITEM.holderByNameCodec().validate(holder -> holder.is(Items.AIR.builtInRegistryHolder()) ? DataResult.error(() -> "Item must not be minecraft:air") : DataResult.success((Object)holder));
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey)Registries.ITEM);
    public static final Codec<Holder<Item>> CODEC_WITH_BOUND_COMPONENTS = CODEC.validate(holder -> {
        if (!holder.areComponentsBound()) {
            return DataResult.error(() -> "Item " + holder.getRegisteredName() + " does not have components yet");
        }
        return DataResult.success((Object)holder);
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Map<Block, Item> BY_BLOCK = Maps.newHashMap();
    public static final Identifier BASE_ATTACK_DAMAGE_ID = Identifier.withDefaultNamespace((String)"base_attack_damage");
    public static final Identifier BASE_ATTACK_SPEED_ID = Identifier.withDefaultNamespace((String)"base_attack_speed");
    public static final int DEFAULT_MAX_STACK_SIZE = 64;
    public static final int ABSOLUTE_MAX_STACK_SIZE = 99;
    public static final int MAX_BAR_WIDTH = 13;
    protected static final int APPROXIMATELY_INFINITE_USE_DURATION = 72000;
    private final Holder.Reference<Item> builtInRegistryHolder;
    private final ItemStackTemplate craftingRemainingItem;
    protected final String descriptionId;
    private final FeatureFlagSet requiredFeatures;
    private EquipmentSlotProvider equipmentSlotProvider;
    private CustomDamageHandler customDamageHandler;
    private final ItemVariant cachedItemVariant = new ItemVariantImpl(this, DataComponentPatch.EMPTY);

    public Component getName(ItemStack itemStack) {
        return (Component)itemStack.getComponents().getOrDefault(DataComponents.ITEM_NAME, (Object)CommonComponents.EMPTY);
    }

    public Item(Properties properties) {
        String string;
        this.builtInRegistryHolder = BuiltInRegistries.ITEM.createIntrusiveHolder((Object)this);
        this.descriptionId = properties.effectiveDescriptionId();
        DataComponentInitializers.Initializer initializer = properties.finalizeInitializer((Component)Component.translatable((String)this.descriptionId), properties.effectiveModel());
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(properties.itemIdOrThrow(), initializer);
        this.craftingRemainingItem = properties.craftingRemainingItem;
        this.requiredFeatures = properties.requiredFeatures;
        if (SharedConstants.IS_RUNNING_IN_IDE && !(string = this.getClass().getSimpleName()).endsWith("Item")) {
            LOGGER.error("Item classes should end with Item and {} doesn't.", (Object)string);
        }
        this.handler$zhc000$fabric-item-api-v1$onConstruct(properties, null);
    }

    public String toString() {
        return BuiltInRegistries.ITEM.wrapAsHolder((Object)this).getRegisteredName();
    }

    public static int getId(Item item) {
        return item == null ? 0 : BuiltInRegistries.ITEM.getId((Object)item);
    }

    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        Consumable consumable = (Consumable)itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.startConsuming((LivingEntity)((Object)player), itemStack, interactionHand);
        }
        Equippable equippable = (Equippable)itemStack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.swappable()) {
            return equippable.swapWithEquipmentSlot(itemStack, player);
        }
        if (itemStack.has(DataComponents.BLOCKS_ATTACKS)) {
            player.startUsingItem(interactionHand);
            return InteractionResult.CONSUME;
        }
        KineticWeapon kineticWeapon = (KineticWeapon)itemStack.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon != null) {
            player.startUsingItem(interactionHand);
            kineticWeapon.makeSound((Entity)((Object)player));
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public DataComponentMap components() {
        return this.builtInRegistryHolder.components();
    }

    public CustomDamageHandler fabric_getCustomDamageHandler() {
        return this.customDamageHandler;
    }

    public final FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }

    @VisibleForTesting
    public final String getDescriptionId() {
        return this.descriptionId;
    }

    public static Item byId(int n) {
        return (Item)BuiltInRegistries.ITEM.byId(n);
    }

    public void hurtEnemy(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        return InteractionResult.PASS;
    }

    public boolean mineBlock(ItemStack itemStack, Level level, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        Tool tool = (Tool)itemStack.get(DataComponents.TOOL);
        if (tool == null) {
            return false;
        }
        if (!level.isClientSide() && blockState.getDestroySpeed((BlockGetter)level, blockPos) != 0.0f && tool.damagePerBlock() > 0) {
            itemStack.hurtAndBreak(tool.damagePerBlock(), livingEntity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    public boolean isFoil(ItemStack itemStack) {
        return itemStack.isEnchanted();
    }

    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int n) {
    }

    @Deprecated
    public Holder.Reference<Item> builtInRegistryHolder() {
        return this.builtInRegistryHolder;
    }

    public float getDestroySpeed(ItemStack itemStack, BlockState blockState) {
        Tool tool = (Tool)itemStack.get(DataComponents.TOOL);
        return tool != null ? tool.getMiningSpeed(blockState) : 1.0f;
    }

    
    private void handler$zhc000$fabric-item-api-v1$onConstruct(Properties properties, CallbackInfo callbackInfo) {
        FabricItemInternals.onBuild((Properties)properties, (Item)this);
    }

    protected static BlockHitResult getPlayerPOVHitResult(Level level, Player player, ClipContext.Fluid fluid) {
        Vec3 vec3 = player.getEyePosition();
        Player player2 = player;
        Player player3 = player;
        Vec3 vec32 = vec3.add(player.calculateViewVector(P2.C((Player)player2), P2.g((Player)player3)).scale(player.blockInteractionRange()));
        return level.clip(new ClipContext(vec3, vec32, ClipContext.Block.OUTLINE, fluid, (Entity)((Object)player)));
    }

    public boolean canFitInsideContainerItems() {
        return true;
    }

    public float getAttackDamageBonus(Entity entity, float f, DamageSource damageSource) {
        return 0.0f;
    }

    public void fabric_setCustomDamageHandler(CustomDamageHandler customDamageHandler) {
        this.customDamageHandler = customDamageHandler;
    }

    public void fabric_setEquipmentSlotProvider(EquipmentSlotProvider equipmentSlotProvider) {
        this.equipmentSlotProvider = equipmentSlotProvider;
    }

    public ItemVariant fabric_getCachedItemVariant() {
        return this.cachedItemVariant;
    }

    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }

    @Deprecated
    public static Item byBlock(Block block) {
        return BY_BLOCK.getOrDefault(block, Items.AIR);
    }

    public Item asItem() {
        return this;
    }

    public int getDefaultMaxStackSize() {
        return (Integer)this.components().getOrDefault(DataComponents.MAX_STACK_SIZE, (Object)1);
    }

    @Deprecated
    public DamageSource getItemDamageSource(LivingEntity livingEntity) {
        return null;
    }

    public final ItemStackTemplate getCraftingRemainder() {
        return this.craftingRemainingItem;
    }

    public void onDestroyed(ItemEntity itemEntity) {
    }

    public boolean canDestroyBlock(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, LivingEntity livingEntity) {
        Tool tool = (Tool)itemStack.get(DataComponents.TOOL);
        if (tool == null) return true;
        if (tool.canDestroyBlocksInCreative()) return true;
        if (!(livingEntity instanceof Player)) return true;
        Player player = (Player)((Object)livingEntity);
        if (player.getAbilities().instabuild) return false;
        return true;
    }

    public void inventoryTick(ItemStack itemStack, ServerLevel serverLevel, Entity entity, EquipmentSlot equipmentSlot) {
    }

    public void onCraftedBy(ItemStack itemStack, Player player) {
        this.onCraftedPostProcess(itemStack, player.level());
    }

    public void onCraftedPostProcess(ItemStack itemStack, Level level) {
    }

    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        Consumable consumable = (Consumable)itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.consumeTicks();
        }
        if (itemStack.has(DataComponents.BLOCKS_ATTACKS) || itemStack.has(DataComponents.KINETIC_WEAPON)) {
            return 72000;
        }
        return 0;
    }

    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        Consumable consumable = (Consumable)itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.animation();
        }
        if (itemStack.has(DataComponents.BLOCKS_ATTACKS)) {
            return ItemUseAnimation.BLOCK;
        }
        if (itemStack.has(DataComponents.KINETIC_WEAPON)) {
            return ItemUseAnimation.SPEAR;
        }
        return ItemUseAnimation.NONE;
    }

    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int n) {
        return false;
    }

    public boolean isCorrectToolForDrops(ItemStack itemStack, BlockState blockState) {
        Tool tool = (Tool)itemStack.get(DataComponents.TOOL);
        return tool != null && tool.isCorrectForDrops(blockState);
    }

    public boolean isBarVisible(ItemStack itemStack) {
        return itemStack.isDamaged();
    }

    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity livingEntity) {
        Consumable consumable = (Consumable)itemStack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.onConsume(level, livingEntity, itemStack);
        }
        return itemStack;
    }

    public boolean overrideStackedOnOther(ItemStack itemStack, Slot slot, ClickAction clickAction, Player player) {
        return false;
    }

    public InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity livingEntity, InteractionHand interactionHand) {
        return InteractionResult.PASS;
    }

    public int getBarColor(ItemStack itemStack) {
        int n = itemStack.getMaxDamage();
        float f = Math.max(0.0f, ((float)n - (float)itemStack.getDamageValue()) / (float)n);
        return Mth.hsvToRgb((float)(f / 3.0f), (float)1.0f, (float)1.0f);
    }

    public int getBarWidth(ItemStack itemStack) {
        return Mth.clamp((int)Math.round(13.0f - (float)itemStack.getDamageValue() * 13.0f / (float)itemStack.getMaxDamage()), (int)0, (int)13);
    }

    public boolean overrideOtherStackedOnMe(ItemStack itemStack, ItemStack itemStack2, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        return false;
    }

    public Optional<TooltipComponent> getTooltipImage(ItemStack itemStack) {
        return Optional.empty();
    }

    public void postHurtEnemy(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
    }

    public boolean useOnRelease(ItemStack itemStack) {
        return false;
    }

    public boolean shouldPrintOpWarning(ItemStack itemStack, Player player) {
        return false;
    }

    @Deprecated
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
    }

    public EquipmentSlotProvider fabric_getEquipmentSlotProvider() {
        return this.equipmentSlotProvider;
    }
}
