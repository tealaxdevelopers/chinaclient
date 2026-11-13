 

















package grim.mixins;

import a.YM;
import a.YZ;
import a.vv;
import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalIntRefImpl;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import grim.mixin.Mixin;
import grim.modules.combat.AutoCrystal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.item.v1.CustomDamageHandler;
import net.fabricmc.fabric.impl.item.ItemExtensions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.world.item.ItemStack")
public abstract class ItemStackMixin {
    
    
    
    private DataComponentType modifyPreAppendComponentTooltip(DataComponentType dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        this.preAppendTooltip(dataComponentType, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        return dataComponentType;
    }

    
    
    private void onGetTooltip(Item.TooltipContext tooltipContext, Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable callbackInfoReturnable) {
        ((ItemTooltipCallback)ItemTooltipCallback.EVENT.invoker()).getTooltip(this, tooltipContext, tooltipFlag, (List)callbackInfoReturnable.getReturnValue());
    }

    
    
    private DataComponentType modifyPreShouldDisplay(DataComponentType dataComponentType, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        this.preAppendTooltip(dataComponentType, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        return dataComponentType;
    }

    
    
    private void onPostTooltipsAdvanced(Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, CallbackInfo callbackInfo, LocalIntRef localIntRef) {
        this.preAppendTooltip(null, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
    }

    
    
    private void onPreAttributeModifiers(Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, CallbackInfo callbackInfo, LocalIntRef localIntRef) {
        this.preAppendTooltip(DataComponents.ATTRIBUTE_MODIFIERS, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
    }

    
    
    private void wrapHookDamage(ItemStack itemStack, int n, ServerLevel serverLevel, ServerPlayer serverPlayer, Consumer consumer, Operation operation, LivingEntity livingEntity, EquipmentSlot equipmentSlot) {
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

    
    
    private boolean modifyPostTooltipsNonAdvanced(boolean bl, Item.TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Player player, TooltipFlag tooltipFlag, Consumer consumer, LocalIntRef localIntRef) {
        if (!bl) {
            this.preAppendTooltip(null, tooltipContext, tooltipDisplay, consumer, tooltipFlag, localIntRef);
        }
        return bl;
    }

    
    
    private InteractionResult wrapHandleUseOnEvent(Item item, UseOnContext useOnContext, Operation operation) {
        InteractionResult interactionResult = ((ItemEvents.UseOnCallback)ItemEvents.USE_ON.invoker()).useOn(useOnContext);
        if (interactionResult != null) {
            return interactionResult;
        }
        return (InteractionResult)operation.call(new Object[]{item, useOnContext});
    }

    
    
    private InteractionResult wrapHandleUseEvent(Item item, Level level, Player player, InteractionHand interactionHand, Operation operation) {
        InteractionResult interactionResult = ((ItemEvents.UseCallback)ItemEvents.USE.invoker()).use(level, player, interactionHand);
        if (interactionResult != null) {
            return interactionResult;
        }
        return (InteractionResult)operation.call(new Object[]{item, level, player, interactionHand});
    }

    
    
    private void bridge154(ItemStack itemStack, int n, ServerLevel serverLevel, ServerPlayer serverPlayer, Consumer consumer, Operation operation, LocalRef localRef, LocalRef localRef2) {
        this.wrapHookDamage(itemStack, n, serverLevel, serverPlayer, consumer, operation, (LivingEntity)localRef.get(), (EquipmentSlot)localRef2.get());
    }

    
    
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = this.copy();
        boolean bl = this.getUseDuration((LivingEntity)((Object)player)) <= 0;
        InteractionHand interactionHand2 = interactionHand;
        Player player2 = player;
        Level level2 = level;
        Item item = this.getItem();
        InteractionResult interactionResult = this.wrapHandleUseEvent(item, level2, player2, interactionHand2, objectArray -> {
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

    
    public InteractionResult useOn(UseOnContext useOnContext) {
        InteractionResult.Success success;
        CancellableEvent event = new CancellableEvent(true);
        YZ yZ = new YZ(vv.T((UseOnContext)useOnContext));
        yZ.R();
        if (yZ.w()) {
            event.setReturnValue((Object)InteractionResult.FAIL);
        }
        if (event.isCancelled()) {
            return (InteractionResult)event.getReturnValue();
        }
        Player player = useOnContext.getPlayer();
        BlockPos blockPos = useOnContext.getClickedPos();
        if (player != null && !player.getAbilities().mayBuild && !this.canPlaceOnBlockInAdventureMode(new BlockInWorld((LevelReader)useOnContext.getLevel(), blockPos, false))) {
            InteractionResult.Pass pass = InteractionResult.PASS;
            CancellableEvent event2 = new CancellableEvent(true, (Object)pass);
            YM yM = new YM(vv.T((UseOnContext)useOnContext), vv.H((InteractionResult)((InteractionResult)event2.getReturnValue())));
            yM.R();
            if (yM.w()) {
                event2.setReturnValue((Object)InteractionResult.FAIL);
            }
            return event2.isCancelled() ? (InteractionResult)event2.getReturnValue() : pass;
        }
        Item item = this.getItem();
        UseOnContext useOnContext2 = useOnContext;
        Item item2 = item;
        InteractionResult interactionResult = this.wrapHandleUseOnEvent(item2, useOnContext2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.item.Item, net.minecraft.world.item.context.UseOnContext]");
            return ((Item)objectArray[0]).useOn((UseOnContext)objectArray[1]);
        });
        if (player != null && interactionResult instanceof InteractionResult.Success && (success = (InteractionResult.Success)interactionResult).wasItemInteraction()) {
            player.awardStat(Stats.ITEM_USED.get((Object)item));
        }
        InteractionResult interactionResult2 = interactionResult;
        CancellableEvent event3 = new CancellableEvent(true, (Object)interactionResult2);
        YM yM = new YM(vv.T((UseOnContext)useOnContext), vv.H((InteractionResult)((InteractionResult)event3.getReturnValue())));
        yM.R();
        if (yM.w()) {
            event3.setReturnValue((Object)InteractionResult.FAIL);
        }
        return event3.isCancelled() ? (InteractionResult)event3.getReturnValue() : interactionResult2;
    }

    
    public int getPopTime() {
        AutoCrystal ho2;
        CancellableEvent event = new CancellableEvent(true);
        if (this.getItem() == Items.END_CRYSTAL && (ho2 = (AutoCrystal)GrimBridge.H(AutoCrystal.class)) != null && ho2.L() && ((Boolean)ho2.Z().f()).booleanValue()) {
            event.setReturnValue((Object)0);
        }
        if (event.isCancelled()) {
            return (Integer)event.getReturnValue();
        }
        return this.popTime;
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
            this.bridge154(itemStack, n2, serverLevel2, (ServerPlayer)level3, consumer, operation, (LocalRef)localRefImpl, (LocalRef)localRefImpl2);
            equipmentSlot = (EquipmentSlot)localRefImpl2.dispose();
            livingEntity = (LivingEntity)localRefImpl.dispose();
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
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.INSTRUMENT;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.MAP_ID;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BEES;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CONTAINER_LOOT;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CONTAINER;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BANNER_PATTERNS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.POT_DECORATIONS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.WRITTEN_BOOK_CONTENT;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.CHARGED_PROJECTILES;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.FIREWORKS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.FIREWORK_EXPLOSION;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.POTION_CONTENTS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.JUKEBOX_PLAYABLE;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.TRIM;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.STORED_ENCHANTMENTS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.ENCHANTMENTS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.DYED_COLOR;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.PROFILE;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.LORE;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.SULFUR_CUBE_CONTENT;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        this.onPreAttributeModifiers(tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, null, (LocalIntRef)localIntRefImpl);
        this.addAttributeTooltips(consumer, tooltipDisplay, player);
        this.addUnitComponentToTooltip(DataComponents.INTANGIBLE_PROJECTILE, INTANGIBLE_TOOLTIP, tooltipDisplay, consumer);
        this.addUnitComponentToTooltip(DataComponents.UNBREAKABLE, UNBREAKABLE_TOOLTIP, tooltipDisplay, consumer);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.OMINOUS_BOTTLE_AMPLIFIER;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.SUSPICIOUS_STEW_EFFECTS;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.BLOCK_STATE;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        tooltipFlag2 = tooltipFlag;
        consumer2 = consumer;
        tooltipDisplay2 = tooltipDisplay;
        tooltipContext2 = tooltipContext;
        dataComponentType = DataComponents.ENTITY_DATA;
        this.addToTooltip(this.modifyPreAppendComponentTooltip(dataComponentType, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl), tooltipContext2, tooltipDisplay2, consumer2, tooltipFlag2);
        if ((this.is(Items.SPAWNER) || this.is(Items.TRIAL_SPAWNER)) && tooltipDisplay.shows(this.modifyPreShouldDisplay(dataComponentType = DataComponents.BLOCK_ENTITY_DATA, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            adventureModePredicate2 = (TypedEntityData)this.get(DataComponents.BLOCK_ENTITY_DATA);
            Spawner.appendHoverText((TypedEntityData)adventureModePredicate2, consumer, (String)"SpawnData");
        }
        if ((adventureModePredicate2 = (AdventureModePredicate)this.get(DataComponents.CAN_BREAK)) != null && tooltipDisplay.shows(this.modifyPreShouldDisplay(dataComponentType = DataComponents.CAN_BREAK, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            consumer.accept(CommonComponents.EMPTY);
            consumer.accept(AdventureModePredicate.CAN_BREAK_HEADER);
            adventureModePredicate2.addToTooltip(consumer);
        }
        if ((adventureModePredicate = (AdventureModePredicate)this.get(DataComponents.CAN_PLACE_ON)) != null && tooltipDisplay.shows(this.modifyPreShouldDisplay(dataComponentType = DataComponents.CAN_PLACE_ON, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
            consumer.accept(CommonComponents.EMPTY);
            consumer.accept(AdventureModePredicate.CAN_PLACE_HEADER);
            adventureModePredicate.addToTooltip(consumer);
        }
        if (this.modifyPostTooltipsNonAdvanced(tooltipFlag.isAdvanced(), tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl)) {
            if (this.isDamaged() && tooltipDisplay.shows(this.modifyPreShouldDisplay(dataComponentType = DataComponents.DAMAGE, tooltipContext, tooltipDisplay, tooltipFlag, consumer, (LocalIntRef)localIntRefImpl))) {
                consumer.accept(Component.translatable((String)"item.durability", (Object[])new Object[]{this.getMaxDamage() - this.getDamageValue(), this.getMaxDamage()}));
            }
            Item item = this.getItem();
            this.onPostTooltipsAdvanced(tooltipContext, tooltipDisplay, player, tooltipFlag, consumer, null, (LocalIntRef)localIntRefImpl);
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
        this.onGetTooltip(tooltipContext, player, tooltipFlag, new CallbackInfoReturnable("getTooltipLines", false, (Object)arrayList2));
        return arrayList2;
    }

}
