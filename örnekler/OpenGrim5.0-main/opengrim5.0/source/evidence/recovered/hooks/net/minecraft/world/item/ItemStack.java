 

















package net.minecraft.world.item;

import a.YM;
import a.YZ;
import a._P;
import a.ho;
import a.vv;
import b.b;
import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalIntRefImpl;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.item.v1.CustomDamageHandler;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.fabricmc.fabric.impl.item.ItemComponentTooltipProviderRegistryImpl;
import net.fabricmc.fabric.impl.item.ItemExtensions;
import net.fabricmc.fabric.impl.item.VanillaTooltipProviderOrder;
import net.fabricmc.fabric.mixin.transfer.ItemStackAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import org.apache.commons.lang3.function.TriConsumer;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class ItemStack
implements DataComponentHolder,
ItemInstance,
FabricItemStack,
ItemStackAccessor {
    private static final List<Component> OP_NBT_WARNING = List.of(Component.translatable((String)"item.op_warning.line1").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), Component.translatable((String)"item.op_warning.line2").withStyle(ChatFormatting.RED), Component.translatable((String)"item.op_warning.line3").withStyle(ChatFormatting.RED));
    private static final Component UNBREAKABLE_TOOLTIP = Component.translatable((String)"item.unbreakable").withStyle(ChatFormatting.BLUE);
    private static final Component INTANGIBLE_TOOLTIP = Component.translatable((String)"item.intangible").withStyle(ChatFormatting.GRAY);
    public static final MapCodec<ItemStack> MAP_CODEC = MapCodec.recursive((String)"ItemStack", codec -> RecordCodecBuilder.mapCodec(instance -> instance.group((App)Item.CODEC_WITH_BOUND_COMPONENTS.fieldOf("id").forGetter(ItemStack::typeHolder), (App)ExtraCodecs.optionalAlwaysPresentFieldOf((Codec)ExtraCodecs.intRange((int)1, (int)99), (String)"count", (Object)1).forGetter(ItemStack::getCount), (App)DataComponentPatch.CODEC.optionalFieldOf("components", (Object)DataComponentPatch.EMPTY).forGetter(itemStack -> itemStack.components.asPatch())).apply((Applicative)instance, ItemStack::new)));
    public static final Codec<ItemStack> CODEC = Codec.lazyInitialized(() -> MAP_CODEC.codec());
    public static final Codec<ItemStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(optional -> optional.orElse(EMPTY), itemStack -> itemStack.isEmpty() ? Optional.empty() : Optional.of(itemStack));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC = ItemStack.createOptionalStreamCodec((StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>)DataComponentPatch.STREAM_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_UNTRUSTED_STREAM_CODEC = ItemStack.createOptionalStreamCodec((StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch>)DataComponentPatch.DELIMITED_STREAM_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> STREAM_CODEC = new  ;
    public static final StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC = OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.collection(NonNullList::createWithCapacity));
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ItemStack EMPTY = new ItemStack((Void)null);
    private static final Component DISABLED_ITEM_TOOLTIP = Component.translatable((String)"item.disabled").withStyle(ChatFormatting.RED);
    private int count;
    private int popTime;
    @Deprecated
    private final Holder<Item> item;
    private final PatchedDataComponentMap components;

    private ItemStack(Void void_) {
        this.item = null;
        this.components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
    }

    private ItemStack(Holder<Item> holder, int n, PatchedDataComponentMap patchedDataComponentMap) {
        this.item = holder;
        this.count = n;
        this.components = patchedDataComponentMap;
    }

    public ItemStack(Holder<Item> holder, int n, DataComponentPatch dataComponentPatch) {
        this(holder, n, PatchedDataComponentMap.fromPatch((DataComponentMap)holder.components(), (DataComponentPatch)dataComponentPatch));
    }

    public ItemStack(ItemLike itemLike, int n) {
        this((Holder<Item>)itemLike.asItem().builtInRegistryHolder(), n);
    }

    public ItemStack(ItemLike itemLike) {
        this((Holder<Item>)itemLike.asItem().builtInRegistryHolder(), 1);
    }

    public ItemStack(Holder<Item> holder, int n) {
        this(holder, n, new PatchedDataComponentMap(holder.components()));
    }

    public ItemStack(Holder<Item> holder) {
        this(holder, 1);
    }

    public <T> T remove(DataComponentType<? extends T> dataComponentType) {
        return (T)this.components.remove(dataComponentType);
    }

    public String toString() {
        return this.getCount() + " " + String.valueOf(this.getItem());
    }

    public <T> T update(DataComponentType<T> dataComponentType, T t, UnaryOperator<T> unaryOperator) {
        Object object = this.getOrDefault(dataComponentType, t);
        return this.set(dataComponentType, unaryOperator.apply(object));
    }

    public <T, U> T update(DataComponentType<T> dataComponentType, T t, U u, BiFunction<T, U, T> biFunction) {
        return this.set(dataComponentType, biFunction.apply(this.getOrDefault(dataComponentType, t), u));
    }

    public ItemStack copy() {
        if (this.isEmpty()) {
            return EMPTY;
        }
        ItemStack itemStack = new ItemStack(this.typeHolder(), this.count, this.components.copy());
        itemStack.setPopTime(this.getPopTime());
        return itemStack;
    }

    public boolean isEmpty() {
        return this == EMPTY || this.item.value() == Items.AIR || this.count <= 0;
    }

    public static boolean matches(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == itemStack2) {
            return true;
        }
        if (itemStack.getCount() != itemStack2.getCount()) {
            return false;
        }
        return ItemStack.isSameItemSameComponents(itemStack, itemStack2);
    }

    public ItemStack split(int n) {
        int n2 = Math.min(n, this.getCount());
        ItemStack itemStack = this.copyWithCount(n2);
        this.shrink(n2);
        return itemStack;
    }

    public int count() {
        return this.getCount();
    }

    public boolean is(Predicate<Holder<Item>> predicate) {
        return predicate.test(this.typeHolder());
    }

    public <T> T set(DataComponentType<T> dataComponentType, T t) {
        return (T)this.components.set(dataComponentType, t);
    }

    public <T> T set(TypedDataComponent<T> typedDataComponent) {
        return (T)this.components.set(typedDataComponent);
    }

    public int getCount() {
        return this.isEmpty() ? 0 : this.count;
    }

    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = this.copy();
        boolean bl = this.getUseDuration((LivingEntity)((Object)player)) <= 0;
        InteractionHand interactionHand2 = interactionHand;
        Player player2 = player;
        Level level2 = level;
        Item item = this.getItem();
        InteractionResult interactionResult = this.wrapOperation$zfi000$fabric-events-interaction-v0$handleUseEvent(item, level2, player2, interactionHand2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)4, (String)"[net.minecraft.world.item.Item, net.minecraft.world.level.Level, net.minecraft.world.entity.player.Player, net.minecraft.world.InteractionHand]");
            Object[] objectArray2 = objectArray;
            return ((Item)objectArray[0]).use((Level)objectArray2[1], (Player)((Object)((Object)objectArray2[2])), (InteractionHand)objectArray2[3]);
        });
        if (bl && interactionResult instanceof InteractionResult.Success) {
            InteractionResult.Success success;
            return success.heldItemTransformedTo((success = (InteractionResult.Success)interactionResult).heldItemTransformedTo() == null ? this.applyAfterUseComponentSideEffects((LivingEntity)((Object)player), itemStack) : success.heldItemTransformedTo().applyAfterUseComponentSideEffects((LivingEntity)((Object)player), itemStack));
        }
        return interactionResult;
    }

    public void grow(int n) {
        this.setCount(this.getCount() + n);
    }

    public void onCraftedBySystem(Level level) {
        this.getItem().onCraftedPostProcess(this, level);
    }

    public Component getDisplayName() {
        MutableComponent mutableComponent = Component.empty().append(this.getHoverName());
        if (this.has(DataComponents.CUSTOM_NAME)) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }
        MutableComponent mutableComponent2 = ComponentUtils.wrapInSquareBrackets((Component)mutableComponent);
        if (!this.isEmpty()) {
            mutableComponent2.withStyle(this.getRarity().color()).withStyle(style -> style.withHoverEvent((HoverEvent)new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack((ItemStack)this))));
        }
        return mutableComponent2;
    }

    public <T> void copyFrom(DataComponentType<T> dataComponentType, DataComponentGetter dataComponentGetter) {
        this.set(dataComponentType, dataComponentGetter.get(dataComponentType));
    }

    public boolean canPlaceOnBlockInAdventureMode(BlockInWorld blockInWorld) {
        AdventureModePredicate adventureModePredicate = (AdventureModePredicate)this.get(DataComponents.CAN_PLACE_ON);
        return adventureModePredicate != null && adventureModePredicate.test(blockInWorld);
    }

    private ItemStack applyAfterUseComponentSideEffects(LivingEntity livingEntity, ItemStack itemStack) {
        UseRemainder useRemainder = (UseRemainder)itemStack.get(DataComponents.USE_REMAINDER);
        UseCooldown useCooldown = (UseCooldown)itemStack.get(DataComponents.USE_COOLDOWN);
        int n = itemStack.getCount();
        ItemStack itemStack2 = this;
        if (useRemainder != null) {
            itemStack2 = useRemainder.convertIntoRemainder(itemStack2, n, livingEntity.hasInfiniteMaterials(), livingEntity::handleExtraItemsCreatedOnUse);
        }
        if (useCooldown != null) {
            useCooldown.apply(itemStack, livingEntity);
        }
        return itemStack2;
    }

    public boolean canBreakBlockInAdventureMode(BlockInWorld blockInWorld) {
        AdventureModePredicate adventureModePredicate = (AdventureModePredicate)this.get(DataComponents.CAN_BREAK);
        return adventureModePredicate != null && adventureModePredicate.test(blockInWorld);
    }

    private DataComponentType modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(DataComponentType dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        this.preAppendTooltip(dataComponentType, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        return dataComponentType;
    }

    
    private void handler$zhi000$fabric-item-api-v1$getTooltip(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable callbackInfoReturnable) {
        ((ItemTooltipCallback)ItemTooltipCallback.EVENT.invoker()).getTooltip(this, tooltipContext, tooltipFlag, (List)callbackInfoReturnable.getReturnValue());
    }

    private DataComponentType modify$zhd000$fabric-item-api-v1$preShouldDisplay(DataComponentType dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        this.preAppendTooltip(dataComponentType, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        return dataComponentType;
    }

    
    private void handler$zhd000$fabric-item-api-v1$postTooltipsAdvanced(Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, CallbackInfo callbackInfo, LocalIntRef localIntRef) {
        this.preAppendTooltip(null, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
    }

    
    private void handler$zhd000$fabric-item-api-v1$preAttributeModifiers(Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, CallbackInfo callbackInfo, LocalIntRef localIntRef) {
        this.preAppendTooltip(DataComponents.ATTRIBUTE_MODIFIERS, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
    }

    public void consume(int n, LivingEntity livingEntity) {
        if (livingEntity == null || !livingEntity.hasInfiniteMaterials()) {
            this.shrink(n);
        }
    }

    
    private void wrapOperation$zhd000$fabric-item-api-v1$hookDamage(ItemStack itemStack, int n, ServerLevel serverLevel, ServerPlayer serverPlayer, Consumer consumer, Operation operation, LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        CustomDamageHandler customDamageHandler = ((ItemExtensions)this.getItem()).fabric_getCustomDamageHandler();
        if (customDamageHandler != null && !livingEntity.hasInfiniteMaterials()) {
            MutableBoolean mutableBoolean = new MutableBoolean(false);
            n = customDamageHandler.hurtAndBreak(this, n, livingEntity, equipmentSlot, () -> {
                mutableBoolean.setTrue();
                this.shrink(1);
                consumer.accept(this.getItem());
            });
            if (mutableBoolean.booleanValue()) {
                return;
            }
        }
        operation.call(new Object[]{itemStack, n, serverLevel, serverPlayer, consumer});
    }

    public Item getItem() {
        return (Item)this.typeHolder().value();
    }

    public static boolean isSameItemSameComponents(ItemStack itemStack, ItemStack itemStack2) {
        if (!itemStack.is(itemStack2.getItem())) {
            return false;
        }
        if (itemStack.isEmpty() && itemStack2.isEmpty()) {
            return true;
        }
        return Objects.equals(itemStack.components, itemStack2.components);
    }

    public void shrink(int n) {
        this.grow(-n);
    }

    
    private boolean modifyExpressionValue$zhd000$fabric-item-api-v1$postTooltipsNonAdvanced(boolean bl, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        if (!bl) {
            this.preAppendTooltip(null, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        }
        return bl;
    }

    private void wrapOperation$zhd000$fabric-item-api-v1$hookDamage$mixinextras$bridge$154(ItemStack itemStack, int n, ServerLevel serverLevel, ServerPlayer serverPlayer, Consumer consumer, Operation operation, LocalRef localRef, LocalRef localRef2) {
        this.wrapOperation$zhd000$fabric-item-api-v1$hookDamage(itemStack, n, serverLevel, serverPlayer, consumer, operation, (LivingEntity)localRef.get(), (EquipmentSlot)localRef2.get());
    }

    
    private InteractionResult wrapOperation$zfi000$fabric-events-interaction-v0$handleUseOnEvent(Item item, UseOnContext useOnContext, Operation operation) {
        InteractionResult interactionResult = ((ItemEvents.UseOnCallback)ItemEvents.USE_ON.invoker()).useOn(useOnContext);
        if (interactionResult != null) {
            return interactionResult;
        }
        return (InteractionResult)operation.call(new Object[]{item, useOnContext});
    }

    
    private InteractionResult wrapOperation$zfi000$fabric-events-interaction-v0$handleUseEvent(Item item, Level level, Player player, InteractionHand interactionHand, Operation operation) {
        InteractionResult interactionResult = ((ItemEvents.UseCallback)ItemEvents.USE.invoker()).use(level, player, interactionHand);
        if (interactionResult != null) {
            return interactionResult;
        }
        return (InteractionResult)operation.call(new Object[]{item, level, player, interactionHand});
    }

    public void limitSize(int n) {
        if (!this.isEmpty() && this.getCount() > n) {
            this.setCount(n);
        }
    }

    public void applyComponents(DataComponentPatch dataComponentPatch) {
        this.components.applyPatch(dataComponentPatch);
    }

    public void applyComponents(DataComponentMap dataComponentMap) {
        this.components.setAll(dataComponentMap);
    }

    public ItemStack copyWithCount(int n) {
        if (this.isEmpty()) {
            return EMPTY;
        }
        ItemStack itemStack = this.copy();
        itemStack.setCount(n);
        return itemStack;
    }

    public ItemStack transmuteCopy(ItemLike itemLike, int n) {
        if (this.isEmpty()) {
            return EMPTY;
        }
        return this.transmuteCopyIgnoreEmpty(itemLike, n);
    }

    public ItemStack transmuteCopy(ItemLike itemLike) {
        return this.transmuteCopy(itemLike, this.getCount());
    }

    public void enchant(Holder<Enchantment> holder, int n) {
        EnchantmentHelper.updateEnchantments((ItemStack)this, mutable -> mutable.upgrade(holder, n));
    }

    public static MapCodec<ItemStack> lenientOptionalFieldOf(String string) {
        return CODEC.lenientOptionalFieldOf(string).xmap(optional -> optional.orElse(EMPTY), itemStack -> itemStack.isEmpty() ? Optional.empty() : Optional.of(itemStack));
    }

    public boolean hurtEnemy(LivingEntity livingEntity, LivingEntity livingEntity2) {
        Item item = this.getItem();
        item.hurtEnemy(this, livingEntity, livingEntity2);
        if (this.has(DataComponents.WEAPON)) {
            if (livingEntity2 instanceof Player) {
                Player player = (Player)((Object)livingEntity2);
                player.awardStat(Stats.ITEM_USED.get((Object)item));
            }
            return true;
        }
        return false;
    }

    public boolean isDamaged() {
        return this.isDamageableItem() && this.getDamageValue() > 0;
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        InteractionResult.Success success;
        b b2 = new b(true);
        YZ yZ = new YZ(vv.T((UseOnContext)useOnContext));
        yZ.R();
        if (yZ.w()) {
            b2.d((Object)InteractionResult.FAIL);
        }
        if (b2.a()) {
            return (InteractionResult)b2.b();
        }
        Player player = useOnContext.getPlayer();
        BlockPos blockPos = useOnContext.getClickedPos();
        if (player != null && !player.getAbilities().mayBuild && !this.canPlaceOnBlockInAdventureMode(new BlockInWorld((LevelReader)useOnContext.getLevel(), blockPos, false))) {
            InteractionResult.Pass pass = InteractionResult.PASS;
            b b3 = new b(true, (Object)pass);
            YM yM = new YM(vv.T((UseOnContext)useOnContext), vv.H((InteractionResult)((InteractionResult)b3.b())));
            yM.R();
            if (yM.w()) {
                b3.d((Object)InteractionResult.FAIL);
            }
            return b3.a() ? (InteractionResult)b3.b() : pass;
        }
        Item item = this.getItem();
        UseOnContext useOnContext2 = useOnContext;
        Item item2 = item;
        InteractionResult interactionResult = this.wrapOperation$zfi000$fabric-events-interaction-v0$handleUseOnEvent(item2, useOnContext2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.item.Item, net.minecraft.world.item.context.UseOnContext]");
            return ((Item)objectArray[0]).useOn((UseOnContext)objectArray[1]);
        });
        if (player != null && interactionResult instanceof InteractionResult.Success && (success = (InteractionResult.Success)interactionResult).wasItemInteraction()) {
            player.awardStat(Stats.ITEM_USED.get((Object)item));
        }
        InteractionResult interactionResult2 = interactionResult;
        b b4 = new b(true, (Object)interactionResult2);
        YM yM = new YM(vv.T((UseOnContext)useOnContext), vv.H((InteractionResult)((InteractionResult)b4.b())));
        yM.R();
        if (yM.w()) {
            b4.d((Object)InteractionResult.FAIL);
        }
        return b4.a() ? (InteractionResult)b4.b() : interactionResult2;
    }

    public void setCount(int n) {
        this.count = n;
    }

    public boolean isBroken() {
        return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage();
    }

    public void mineBlock(Level level, BlockState blockState, BlockPos blockPos, Player player) {
        Item item = this.getItem();
        if (item.mineBlock(this, level, blockState, blockPos, (LivingEntity)((Object)player))) {
            player.awardStat(Stats.ITEM_USED.get((Object)item));
        }
    }

    public int getPopTime() {
        ho ho2;
        b b2 = new b(true);
        if (this.getItem() == Items.END_CRYSTAL && (ho2 = (ho)_P.H(ho.class)) != null && ho2.L() && ((Boolean)ho2.Z().f()).booleanValue()) {
            b2.d((Object)0);
        }
        if (b2.a()) {
            return (Integer)b2.b();
        }
        return this.popTime;
    }

    public void setPopTime(int n) {
        this.popTime = n;
    }

    public Rarity getRarity() {
        Rarity rarity = (Rarity)this.getOrDefault(DataComponents.RARITY, Rarity.COMMON);
        if (!this.isEnchanted()) {
            return rarity;
        }
        return switch (4.$SwitchMap$net$minecraft$world$item$Rarity[rarity.ordinal()]) {
            case 1, 2 -> Rarity.RARE;
            case 3 -> Rarity.EPIC;
            default -> rarity;
        };
    }

    public void onUseTick(Level level, LivingEntity livingEntity, int n) {
        KineticWeapon kineticWeapon;
        Consumable consumable = (Consumable)this.get(DataComponents.CONSUMABLE);
        if (consumable != null && consumable.shouldEmitParticlesAndSounds(n)) {
            consumable.emitParticlesAndSounds(livingEntity.getRandom(), livingEntity, this, 5);
        }
        if ((kineticWeapon = (KineticWeapon)this.get(DataComponents.KINETIC_WEAPON)) != null && !level.isClientSide()) {
            kineticWeapon.damageEntities(this, n, livingEntity, livingEntity.getUsedItemHand().asEquipmentSlot());
            return;
        }
        this.getItem().onUseTick(level, livingEntity, this, n);
    }

    public boolean hasFoil() {
        Boolean bl = (Boolean)this.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        if (bl != null) {
            return bl;
        }
        return this.getItem().isFoil(this);
    }

    public static boolean isSameItem(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.is(itemStack2.getItem());
    }

    public float getDestroySpeed(BlockState blockState) {
        return this.getItem().getDestroySpeed(this, blockState);
    }

    public Component getCustomName() {
        String string;
        Component component = (Component)this.get(DataComponents.CUSTOM_NAME);
        if (component != null) {
            return component;
        }
        WrittenBookContent writtenBookContent = (WrittenBookContent)this.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (writtenBookContent != null && !StringUtil.isBlank((String)(string = (String)writtenBookContent.title().raw()))) {
            return Component.literal((String)string);
        }
        return null;
    }

    public void hurtAndBreak(int n, LivingEntity livingEntity, InteractionHand interactionHand) {
        this.hurtAndBreak(n, livingEntity, interactionHand.asEquipmentSlot());
    }

    public void hurtAndBreak(int n, LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        Level level = livingEntity.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            Level level2 = livingEntity instanceof ServerPlayer ? (level = (ServerPlayer)livingEntity) : null;
            Consumer<Item> consumer = item -> livingEntity.onEquippedItemBroken((Item)item, equipmentSlot);
            Level level3 = level2;
            ServerLevel serverLevel2 = serverLevel;
            int n2 = n;
            ItemStack itemStack = this;
            Operation operation = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)5, (String)"[net.minecraft.world.item.ItemStack, int, net.minecraft.server.level.ServerLevel, net.minecraft.server.level.ServerPlayer, java.util.function.Consumer]");
                Object[] objectArray2 = objectArray;
                ((ItemStack)objectArray[0]).hurtAndBreak((Integer)objectArray2[1], (ServerLevel)objectArray2[2], (ServerPlayer)objectArray2[3], (Consumer)objectArray2[4]);
                return null;
            };
            LocalRefImpl localRefImpl = new LocalRefImpl();
            LocalRefImpl localRefImpl2 = new LocalRefImpl();
            localRefImpl.init((Object)livingEntity);
            localRefImpl2.init((Object)equipmentSlot);
            this.wrapOperation$zhd000$fabric-item-api-v1$hookDamage$mixinextras$bridge$154(itemStack, n2, serverLevel2, (ServerPlayer)level3, consumer, operation, (LocalRef)localRefImpl, (LocalRef)localRefImpl2);
            equipmentSlot = (EquipmentSlot)localRefImpl2.dispose();
            livingEntity = (LivingEntity)localRefImpl.dispose();
        }
    }

    public void hurtAndBreak(int n, ServerLevel serverLevel, ServerPlayer serverPlayer, Consumer<Item> consumer) {
        int n2 = this.processDurabilityChange(n, serverLevel, serverPlayer);
        if (n2 != 0) {
            this.applyDamage(this.getDamageValue() + n2, serverPlayer, consumer);
        }
    }

    public DataComponentMap getComponents() {
        return !this.isEmpty() ? this.components : DataComponentMap.EMPTY;
    }

    public DamageSource getDamageSource(LivingEntity livingEntity) {
        return Optional.ofNullable((Holder)this.get(DataComponents.DAMAGE_TYPE)).map(holder -> new DamageSource(holder, (Entity)livingEntity)).or(() -> Optional.ofNullable(this.getItem().getItemDamageSource(livingEntity))).orElseGet(livingEntity::createDamageSource);
    }

    public boolean isItemEnabled(FeatureFlagSet featureFlagSet) {
        return this.isEmpty() || this.getItem().isEnabled(featureFlagSet);
    }

    public DataComponentPatch getComponentsPatch() {
        return !this.isEmpty() ? this.components.asPatch() : DataComponentPatch.EMPTY;
    }

    private static DataResult<?> validateComponents(DataComponentMap dataComponentMap) {
        DataResult<?> dataResult;
        ChargedProjectiles chargedProjectiles;
        BundleContents bundleContents;
        if (dataComponentMap.has(DataComponents.MAX_DAMAGE) && (Integer)dataComponentMap.getOrDefault(DataComponents.MAX_STACK_SIZE, (Object)1) > 1) {
            return DataResult.error(() -> "Item cannot be both damageable and stackable");
        }
        ItemContainerContents itemContainerContents = (ItemContainerContents)dataComponentMap.get(DataComponents.CONTAINER);
        if (itemContainerContents != null && (bundleContents = ItemStack.validateContainedItemSizes(itemContainerContents.nonEmptyItems())).isError()) {
            return bundleContents;
        }
        bundleContents = (BundleContents)dataComponentMap.get(DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            chargedProjectiles = ItemStack.validateContainedItemSizes(bundleContents.items());
            if (chargedProjectiles.isError()) {
                return chargedProjectiles;
            }
            chargedProjectiles = bundleContents.weight();
            if (chargedProjectiles.isError()) {
                return chargedProjectiles;
            }
        }
        if ((chargedProjectiles = (ChargedProjectiles)dataComponentMap.get(DataComponents.CHARGED_PROJECTILES)) != null && (dataResult = ItemStack.validateContainedItemSizes(chargedProjectiles.items())).isError()) {
            return dataResult;
        }
        return DataResult.success((Object)Unit.INSTANCE);
    }

    public ItemStack consumeAndReturn(int n, LivingEntity livingEntity) {
        ItemStack itemStack = this.copyWithCount(n);
        this.consume(n, livingEntity);
        return itemStack;
    }

    public <T extends TooltipProvider> void addToTooltip(DataComponentType<T> dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        TooltipProvider tooltipProvider = (TooltipProvider)this.get(dataComponentType);
        if (tooltipProvider != null && tooltipDisplay.shows(dataComponentType)) {
            tooltipProvider.addToTooltip(tooltipContext, consumer, tooltipFlag, (DataComponentGetter)this.components);
        }
    }

    public Holder<Item> typeHolder() {
        return this.isEmpty() ? Items.AIR.builtInRegistryHolder() : this.item;
    }

    public ItemEnchantments getEnchantments() {
        return (ItemEnchantments)this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    public boolean isEnchantable() {
        if (!this.has(DataComponents.ENCHANTABLE)) {
            return false;
        }
        ItemEnchantments itemEnchantments = (ItemEnchantments)this.get(DataComponents.ENCHANTMENTS);
        return itemEnchantments != null && itemEnchantments.isEmpty();
    }

    public SwingAnimation getSwingAnimation() {
        return (SwingAnimation)this.getOrDefault(DataComponents.SWING_ANIMATION, SwingAnimation.DEFAULT);
    }

    public void forEachModifier(EquipmentSlotGroup equipmentSlotGroup, TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> triConsumer) {
        ItemAttributeModifiers itemAttributeModifiers = (ItemAttributeModifiers)this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        itemAttributeModifiers.forEach(equipmentSlotGroup, triConsumer);
        EnchantmentHelper.forEachModifier((ItemStack)this, (EquipmentSlotGroup)equipmentSlotGroup, (holder, attributeModifier) -> triConsumer.accept(holder, attributeModifier, (Object)ItemAttributeModifiers.Display.attributeModifiers()));
    }

    public void forEachModifier(EquipmentSlot equipmentSlot, BiConsumer<Holder<Attribute>, AttributeModifier> biConsumer) {
        ItemAttributeModifiers itemAttributeModifiers = (ItemAttributeModifiers)this.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        itemAttributeModifiers.forEach(equipmentSlot, biConsumer);
        EnchantmentHelper.forEachModifier((ItemStack)this, (EquipmentSlot)equipmentSlot, biConsumer);
    }

    public boolean canBeHurtBy(DamageSource damageSource) {
        DamageResistant damageResistant = (DamageResistant)this.get(DataComponents.DAMAGE_RESISTANT);
        return damageResistant == null || !damageResistant.isResistantTo(damageSource);
    }

    private void preAppendTooltip(DataComponentType dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer consumer, TooltipFlag tooltipFlag, LocalIntRef localIntRef) {
        DataComponentType dataComponentType2;
        if (!ItemComponentTooltipProviderRegistryImpl.hasModdedEntries()) {
            return;
        }
        if (localIntRef.get() == 0) {
            ItemComponentTooltipProviderRegistryImpl.onFirst((ItemStack)this, (Item.TooltipContext)tooltipContext, (TooltipDisplay)tooltipDisplay, (Consumer)consumer, (TooltipFlag)tooltipFlag);
        }
        List list = VanillaTooltipProviderOrder.getVanillaOrder();
        if (localIntRef.get() > list.size()) {
            return;
        }
        do {
            HashSet<DataComponentType> hashSet;
            if (localIntRef.get() > 0) {
                dataComponentType2 = (DataComponentType)list.get(localIntRef.get() - 1);
                hashSet = new HashSet<DataComponentType>();
                hashSet.add(dataComponentType2);
                ItemComponentTooltipProviderRegistryImpl.onAfter((ItemStack)this, (DataComponentType)dataComponentType2, (Item.TooltipContext)tooltipContext, (TooltipDisplay)tooltipDisplay, (Consumer)consumer, (TooltipFlag)tooltipFlag, hashSet);
            }
            if (localIntRef.get() == list.size()) {
                localIntRef.set(localIntRef.get() + 1);
                break;
            }
            dataComponentType2 = (DataComponentType)list.get(localIntRef.get());
            hashSet = new HashSet();
            hashSet.add(dataComponentType2);
            ItemComponentTooltipProviderRegistryImpl.onBefore((ItemStack)this, (DataComponentType)dataComponentType2, (Item.TooltipContext)tooltipContext, (TooltipDisplay)tooltipDisplay, (Consumer)consumer, (TooltipFlag)tooltipFlag, hashSet);
            localIntRef.set(localIntRef.get() + 1);
        } while (dataComponentType2 != dataComponentType);
        if (dataComponentType == null) {
            ItemComponentTooltipProviderRegistryImpl.onLast((ItemStack)this, (Item.TooltipContext)tooltipContext, (TooltipDisplay)tooltipDisplay, (Consumer)consumer, (TooltipFlag)tooltipFlag);
        }
    }

    public boolean isEnchanted() {
        return !((ItemEnchantments)this.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)).isEmpty();
    }

    public boolean isValidRepairItem(ItemStack itemStack) {
        Repairable repairable = (Repairable)this.get(DataComponents.REPAIRABLE);
        return repairable != null && repairable.isValidRepairItem(itemStack);
    }

    public void onDestroyed(ItemEntity itemEntity) {
        this.getItem().onDestroyed(itemEntity);
    }

    public boolean canDestroyBlock(BlockState blockState, Level level, BlockPos blockPos, Player player) {
        return this.getItem().canDestroyBlock(this, blockState, level, blockPos, (LivingEntity)((Object)player));
    }

    public int getDamageValue() {
        return Mth.clamp((int)((Integer)this.getOrDefault(DataComponents.DAMAGE, 0)), (int)0, (int)this.getMaxDamage());
    }

    public int getMaxDamage() {
        return (Integer)this.getOrDefault(DataComponents.MAX_DAMAGE, 0);
    }

    public void inventoryTick(Level level, Entity entity, EquipmentSlot equipmentSlot) {
        if (this.popTime > 0) {
            --this.popTime;
        }
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.getItem().inventoryTick(this, serverLevel, entity, equipmentSlot);
        }
    }

    public void onCraftedBy(Player player, int n) {
        player.awardStat(Stats.ITEM_CRAFTED.get((Object)this.getItem()), n);
        this.getItem().onCraftedBy(this, player);
    }

    public int getUseDuration(LivingEntity livingEntity) {
        return this.getItem().getUseDuration(this, livingEntity);
    }

    public ItemUseAnimation getUseAnimation() {
        return this.getItem().getUseAnimation(this);
    }

    public void releaseUsing(Level level, LivingEntity livingEntity, int n) {
        ItemStack itemStack;
        ItemStack itemStack2 = this.copy();
        if (this.getItem().releaseUsing(this, level, livingEntity, n) && (itemStack = this.applyAfterUseComponentSideEffects(livingEntity, itemStack2)) != this) {
            livingEntity.setItemInHand(livingEntity.getUsedItemHand(), itemStack);
        }
    }

    public ItemStack hurtAndConvertOnBreak(int n, ItemLike itemLike, LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
        this.hurtAndBreak(n, livingEntity, equipmentSlot);
        if (this.isEmpty()) {
            ItemStack itemStack = this.transmuteCopyIgnoreEmpty(itemLike, 1);
            if (itemStack.isDamageableItem()) {
                itemStack.setDamageValue(0);
            }
            return itemStack;
        }
        return this;
    }

    public boolean nextDamageWillBreak() {
        return this.isDamageableItem() && this.getDamageValue() >= this.getMaxDamage() - 1;
    }

    public boolean isCorrectToolForDrops(BlockState blockState) {
        return this.getItem().isCorrectToolForDrops(this, blockState);
    }

    private static DataResult<?> validateContainedItemSizes(Iterable<? extends ItemInstance> iterable) {
        for (ItemInstance itemInstance : iterable) {
            int n;
            int n2 = itemInstance.count();
            if (n2 <= (n = itemInstance.getMaxStackSize())) continue;
            return DataResult.error(() -> "Item stack with count of " + n2 + " was larger than maximum: " + n);
        }
        return DataResult.success((Object)Unit.INSTANCE);
    }

    public boolean isBarVisible() {
        return this.getItem().isBarVisible(this);
    }

    public ItemStack finishUsingItem(Level level, LivingEntity livingEntity) {
        ItemStack itemStack = this.copy();
        ItemStack itemStack2 = this.getItem().finishUsingItem(this, level, livingEntity);
        return itemStack2.applyAfterUseComponentSideEffects(livingEntity, itemStack);
    }

    public void hurtWithoutBreaking(int n, Player player) {
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            int n2 = this.processDurabilityChange(n, serverPlayer.level(), serverPlayer);
            if (n2 == 0) {
                return;
            }
            int n3 = Math.min(this.getDamageValue() + n2, this.getMaxDamage() - 1);
            this.applyDamage(n3, serverPlayer, item -> {});
        }
    }

    public boolean overrideStackedOnOther(Slot slot, ClickAction clickAction, Player player) {
        return this.getItem().overrideStackedOnOther(this, slot, clickAction, player);
    }

    public InteractionResult interactLivingEntity(Player player, LivingEntity livingEntity, InteractionHand interactionHand) {
        InteractionResult interactionResult;
        Equippable equippable = (Equippable)this.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.equipOnInteract() && (interactionResult = equippable.equipOnTarget(player, livingEntity, this)) != InteractionResult.PASS) {
            return interactionResult;
        }
        return this.getItem().interactLivingEntity(this, player, livingEntity, interactionHand);
    }

    public static StreamCodec<RegistryFriendlyByteBuf, ItemStack> validatedStreamCodec(StreamCodec<RegistryFriendlyByteBuf, ItemStack> streamCodec) {
        return new  ;
    }

    public static int hashItemAndComponents(ItemStack itemStack) {
        if (itemStack != null) {
            int n = 31 + itemStack.getItem().hashCode();
            return 31 * n + itemStack.getComponents().hashCode();
        }
        return 0;
    }

    private static StreamCodec<RegistryFriendlyByteBuf, ItemStack> createOptionalStreamCodec(StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> streamCodec) {
        return new  ;
    }

    public int getBarColor() {
        return this.getItem().getBarColor(this);
    }

    public int getBarWidth() {
        return this.getItem().getBarWidth(this);
    }

    @Deprecated
    public static int hashStackList(List<ItemStack> list) {
        int n = 0;
        for (ItemStack itemStack : list) {
            n = n * 31 + ItemStack.hashItemAndComponents(itemStack);
        }
        return n;
    }

    private int processDurabilityChange(int n, ServerLevel serverLevel, ServerPlayer serverPlayer) {
        if (!this.isDamageableItem()) {
            return 0;
        }
        if (serverPlayer != null && serverPlayer.hasInfiniteMaterials()) {
            return 0;
        }
        if (n > 0) {
            return EnchantmentHelper.processDurabilityChange((ServerLevel)serverLevel, (ItemStack)this, (int)n);
        }
        return n;
    }

    private void applyDamage(int n, ServerPlayer serverPlayer, Consumer<Item> consumer) {
        if (serverPlayer != null) {
            CriteriaTriggers.ITEM_DURABILITY_CHANGED.trigger(serverPlayer, this, n);
        }
        this.setDamageValue(n);
        if (this.isBroken()) {
            Item item = this.getItem();
            this.shrink(1);
            consumer.accept(item);
        }
    }

    private ItemStack transmuteCopyIgnoreEmpty(ItemLike itemLike, int n) {
        return new ItemStack((Holder<Item>)itemLike.asItem().builtInRegistryHolder(), n, this.components.asPatch());
    }

    public void setDamageValue(int n) {
        this.set(DataComponents.DAMAGE, Mth.clamp((int)n, (int)0, (int)this.getMaxDamage()));
    }

    public static DataResult<ItemStack> validateStrict(ItemStack itemStack) {
        DataResult<?> dataResult = ItemStack.validateComponents(itemStack.getComponents());
        if (dataResult.isError()) {
            return dataResult.map(object -> itemStack);
        }
        if (itemStack.getCount() > itemStack.getMaxStackSize()) {
            return DataResult.error(() -> "Item stack with stack size of " + itemStack.getCount() + " was larger than maximum: " + itemStack.getMaxStackSize());
        }
        return DataResult.success((Object)itemStack);
    }

    public boolean hasNonDefault(DataComponentType<?> dataComponentType) {
        return !this.isEmpty() && this.components.hasNonDefault(dataComponentType);
    }

    public boolean overrideOtherStackedOnMe(ItemStack itemStack, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        return this.getItem().overrideOtherStackedOnMe(this, itemStack, slot, clickAction, player, slotAccess);
    }

    @Deprecated
    public static boolean listMatches(List<ItemStack> list, List<ItemStack> list2) {
        if (list.size() != list2.size()) {
            return false;
        }
        for (int i = 0; i < list.size(); ++i) {
            if (ItemStack.matches(list.get(i), list2.get(i))) continue;
            return false;
        }
        return true;
    }

    public DataComponentMap getPrototype() {
        return !this.isEmpty() ? this.typeHolder().components() : DataComponentMap.EMPTY;
    }

    public Optional<TooltipComponent> getTooltipImage() {
        return this.getItem().getTooltipImage(this);
    }

    public boolean isDamageableItem() {
        return this.has(DataComponents.MAX_DAMAGE) && !this.has(DataComponents.UNBREAKABLE) && this.has(DataComponents.DAMAGE);
    }

    public void postHurtEnemy(LivingEntity livingEntity, LivingEntity livingEntity2) {
        this.getItem().postHurtEnemy(this, livingEntity, livingEntity2);
        Weapon weapon = (Weapon)this.get(DataComponents.WEAPON);
        if (weapon != null) {
            this.hurtAndBreak(weapon.itemDamagePerAttack(), livingEntity2, EquipmentSlot.MAINHAND);
        }
    }

    public static boolean matchesIgnoringComponents(ItemStack itemStack, ItemStack itemStack2, Predicate<DataComponentType<?>> predicate) {
        if (itemStack == itemStack2) {
            return true;
        }
        if (itemStack.getCount() != itemStack2.getCount()) {
            return false;
        }
        if (!itemStack.is(itemStack2.getItem())) {
            return false;
        }
        if (itemStack.isEmpty() && itemStack2.isEmpty()) {
            return true;
        }
        if (itemStack.components.size() != itemStack2.components.size()) {
            return false;
        }
        for (DataComponentType dataComponentType : itemStack.components.keySet()) {
            Object object = itemStack.components.get(dataComponentType);
            Object object2 = itemStack2.components.get(dataComponentType);
            if (object == null || object2 == null) {
                return false;
            }
            if (Objects.equals(object, object2) || predicate.test(dataComponentType)) continue;
            return false;
        }
        return true;
    }

    public boolean isStackable() {
        return this.getMaxStackSize() > 1 && (!this.isDamageableItem() || !this.isDamaged());
    }

    public DataComponentMap immutableComponents() {
        return !this.isEmpty() ? this.components.toImmutableMap() : DataComponentMap.EMPTY;
    }

    public ItemStack copyAndClear() {
        if (this.isEmpty()) {
            return EMPTY;
        }
        ItemStack itemStack = this.copy();
        this.setCount(0);
        return itemStack;
    }

    public boolean useOnRelease() {
        return this.getItem().useOnRelease(this);
    }

    public Component getItemName() {
        return this.getItem().getName(this);
    }

    public Component getStyledHoverName() {
        MutableComponent mutableComponent = Component.empty().append(this.getHoverName()).withStyle(this.getRarity().color());
        if (this.has(DataComponents.CUSTOM_NAME)) {
            mutableComponent.withStyle(ChatFormatting.ITALIC);
        }
        return mutableComponent;
    }

    public void applyComponentsAndValidate(DataComponentPatch dataComponentPatch) {
        DataComponentPatch dataComponentPatch2 = this.components.asPatch();
        this.components.applyPatch(dataComponentPatch);
        Optional optional = ItemStack.validateStrict(this).error();
        if (optional.isPresent()) {
            LOGGER.error("Failed to apply component patch '{}' to item: '{}'", (Object)dataComponentPatch, (Object)((DataResult.Error)optional.get()).message());
            this.components.restorePatch(dataComponentPatch2);
        }
    }

    public Component getHoverName() {
        Component component = this.getCustomName();
        if (component != null) {
            return component;
        }
        return this.getItemName();
    }

    public void causeUseVibration(Entity entity, Holder.Reference<GameEvent> reference) {
        UseEffects useEffects = (UseEffects)this.get(DataComponents.USE_EFFECTS);
        if (useEffects != null && useEffects.interactVibrations()) {
            entity.gameEvent((Holder<GameEvent>)reference);
        }
    }

    public void addDetailsToTooltip(Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer<Component> consumer) {
        int n;
        AdventureModePredicate adventureModePredicate;
        AdventureModePredicate adventureModePredicate2;
        LocalIntRefImpl localIntRefImpl = new LocalIntRefImpl();
        localIntRefImpl.init(0);
        this.getItem().appendHoverText(this, tooltipContext, tooltipDisplay, consumer, tooltipFlag);
        TooltipFlag tooltipFlag2 = tooltipFlag;
        Consumer<Component> consumer2 = consumer;
        TooltipDisplay tooltipDisplay2 = tooltipDisplay;
        Item.TooltipContext tooltipContext2 = tooltipContext;
        DataComponentType dataComponentType = DataComponents.TROPICAL_FISH_PATTERN;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.INSTRUMENT;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.MAP_ID;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BEES;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CONTAINER_LOOT;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CONTAINER;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BANNER_PATTERNS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.POT_DECORATIONS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.WRITTEN_BOOK_CONTENT;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CHARGED_PROJECTILES;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.FIREWORKS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.FIREWORK_EXPLOSION;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.POTION_CONTENTS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.JUKEBOX_PLAYABLE;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.TRIM;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.STORED_ENCHANTMENTS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.ENCHANTMENTS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.DYED_COLOR;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.PROFILE;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.LORE;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.SULFUR_CUBE_CONTENT;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        this.handler$zhd000$fabric-item-api-v1$preAttributeModifiers(tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, null, (LocalIntRef)localIntRefImpl);
        this.addAttributeTooltips(consumer, tooltipDisplay, player);
        this.addUnitComponentToTooltip(DataComponents.INTANGIBLE_PROJECTILE, INTANGIBLE_TOOLTIP, tooltipDisplay, consumer);
        this.addUnitComponentToTooltip(DataComponents.UNBREAKABLE, UNBREAKABLE_TOOLTIP, tooltipDisplay, consumer);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.OMINOUS_BOTTLE_AMPLIFIER;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.SUSPICIOUS_STEW_EFFECTS;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BLOCK_STATE;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.ENTITY_DATA;
        this.addToTooltip(this.modify$zhd000$fabric-item-api-v1$preAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        if ((this.is(Items.SPAWNER) || this.is(Items.TRIAL_SPAWNER)) && tooltipDisplay.shows(this.modify$zhd000$fabric-item-api-v1$preShouldDisplay(dataComponentType = DataComponents.BLOCK_ENTITY_DATA, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            adventureModePredicate2 = (TypedEntityData)this.get(DataComponents.BLOCK_ENTITY_DATA);
            Spawner.appendHoverText((TypedEntityData)adventureModePredicate2, consumer, (String)"SpawnData");
        }
        if ((adventureModePredicate2 = (AdventureModePredicate)this.get(DataComponents.CAN_BREAK)) != null && tooltipDisplay.shows(this.modify$zhd000$fabric-item-api-v1$preShouldDisplay(dataComponentType = DataComponents.CAN_BREAK, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            consumer.accept(CommonComponents.EMPTY);
            consumer.accept(AdventureModePredicate.CAN_BREAK_HEADER);
            adventureModePredicate2.addToTooltip(consumer);
        }
        if ((adventureModePredicate = (AdventureModePredicate)this.get(DataComponents.CAN_PLACE_ON)) != null && tooltipDisplay.shows(this.modify$zhd000$fabric-item-api-v1$preShouldDisplay(dataComponentType = DataComponents.CAN_PLACE_ON, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            consumer.accept(CommonComponents.EMPTY);
            consumer.accept(AdventureModePredicate.CAN_PLACE_HEADER);
            adventureModePredicate.addToTooltip(consumer);
        }
        if (this.modifyExpressionValue$zhd000$fabric-item-api-v1$postTooltipsNonAdvanced(tooltipFlag.isAdvanced(), tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl)) {
            if (this.isDamaged() && tooltipDisplay.shows(this.modify$zhd000$fabric-item-api-v1$preShouldDisplay(dataComponentType = DataComponents.DAMAGE, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
                consumer.accept(Component.translatable((String)"item.durability", (Object[])new Object[]{this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()}));
            }
            Item item = this.getItem();
            this.handler$zhd000$fabric-item-api-v1$postTooltipsAdvanced(tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, null, (LocalIntRef)localIntRefImpl);
            consumer.accept(Component.literal((String)BuiltInRegistries.ITEM.getKey((Object)item).toString()).withStyle(ChatFormatting.DARK_GRAY));
            n = this.components.size();
            if (n > 0) {
                consumer.accept(Component.translatable((String)"item.components", (Object[])new Object[]{n}).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (player != null && !this.getItem().isEnabled(player.level().enabledFeatures())) {
            consumer.accept(DISABLED_ITEM_TOOLTIP);
        }
        if ((n = this.getItem().shouldPrintOpWarning(this, player)) != 0) {
            OP_NBT_WARNING.forEach(consumer);
        }
    }

    public List<Component> getTooltipLines(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag) {
        TooltipDisplay tooltipDisplay = (TooltipDisplay)this.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!tooltipFlag.isCreative() && tooltipDisplay.hideTooltip()) {
            boolean bl = this.getItem().shouldPrintOpWarning(this, player);
            return bl ? OP_NBT_WARNING : List.of();
        }
        ArrayList arrayList = Lists.newArrayList();
        arrayList.add(this.getStyledHoverName());
        this.addDetailsToTooltip(tooltipContext, tooltipDisplay, player, tooltipFlag, arrayList::add);
        ArrayList arrayList2 = arrayList;
        this.handler$zhi000$fabric-item-api-v1$getTooltip(tooltipContext, player, tooltipFlag, new CallbackInfoReturnable("getTooltipLines", false, (Object)arrayList2));
        return arrayList2;
    }

    private void addUnitComponentToTooltip(DataComponentType<?> dataComponentType, Component component, TooltipDisplay tooltipDisplay, Consumer<Component> consumer) {
        if (this.has(dataComponentType) && tooltipDisplay.shows(dataComponentType)) {
            consumer.accept(component);
        }
    }

    private void addAttributeTooltips(Consumer<Component> consumer, TooltipDisplay tooltipDisplay, Player player) {
        if (!tooltipDisplay.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
            return;
        }
        for (EquipmentSlotGroup equipmentSlotGroup : EquipmentSlotGroup.values()) {
            MutableBoolean mutableBoolean = new MutableBoolean(true);
            this.forEachModifier(equipmentSlotGroup, (TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display>)((TriConsumer)(holder, attributeModifier, display) -> {
                if (display == ItemAttributeModifiers.Display.hidden()) {
                    return;
                }
                if (mutableBoolean.isTrue()) {
                    consumer.accept(CommonComponents.EMPTY);
                    consumer.accept(Component.translatable((String)("item.modifiers." + equipmentSlotGroup.getSerializedName())).withStyle(ChatFormatting.GRAY));
                    mutableBoolean.setFalse();
                }
                display.apply(consumer, player, holder, attributeModifier);
            }));
        }
    }

    public static  DataResult validateComponents$fabric-transfer-api-v1_$md$b63664$1(DataComponentMap dataComponentMap) {
        return ItemStack.validateComponents(dataComponentMap);
    }
}
