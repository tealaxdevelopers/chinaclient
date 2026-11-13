 

















package net.minecraft.client.multiplayer;

import a.ER;
import a.Ms;
import a.SI;
import a.TU;
import a.Yz;
import a._M;
import a._P;
import a.g2;
import a.jE;
import a.su;
import a.vv;
import b.b;
import com.google.common.collect.Lists;
import com.google.common.primitives.Shorts;
import com.google.common.primitives.SignedBytes;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import java.util.OptionalInt;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSpectatorActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class MultiPlayerGameMode {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final ClientPacketListener connection;
    private BlockPos destroyBlockPos = new BlockPos(-1, -1, -1);
    private ItemStack destroyingItem = ItemStack.EMPTY;
    public float destroyProgress;
    private float destroyTicks;
    public int destroyDelay;
    private boolean isDestroying;
    private GameType localPlayerMode = GameType.DEFAULT_MODE;
    private GameType previousLocalPlayerMode;
    private int carriedIndex;

    public MultiPlayerGameMode(Minecraft minecraft, ClientPacketListener clientPacketListener) {
        this.minecraft = minecraft;
        this.connection = clientPacketListener;
    }

    public void handleSlotStateChanged(int n, int n2, boolean bl) {
        this.connection.send((Packet<?>)new ServerboundContainerSlotStateChangedPacket(n, n2, bl));
    }

    public void handleContainerInput(int n, int n2, int n3, ContainerInput containerInput, Player player) {
        b b2 = new b(true);
        Yz yz = new Yz(vv.R((ContainerInput)containerInput), n2, n3, n);
        yz.R();
        if (yz.w()) {
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        AbstractContainerMenu abstractContainerMenu = player.containerMenu;
        if (n != abstractContainerMenu.containerId) {
            LOGGER.warn("Ignoring click in mismatching container. Click in {}, player has {}.", (Object)n, (Object)abstractContainerMenu.containerId);
            return;
        }
        NonNullList nonNullList = abstractContainerMenu.slots;
        int n4 = nonNullList.size();
        ArrayList arrayList = Lists.newArrayListWithCapacity((int)n4);
        for (Slot slot : nonNullList) {
            arrayList.add(slot.getItem().copy());
        }
        abstractContainerMenu.clicked(n2, n3, containerInput, player);
        Iterator iterator = new Int2ObjectOpenHashMap();
        for (int i = 0; i < n4; ++i) {
            ItemStack itemStack;
            ItemStack itemStack2 = (ItemStack)arrayList.get(i);
            if (ItemStack.matches(itemStack2, itemStack = ((Slot)nonNullList.get(i)).getItem())) continue;
            iterator.put(i, HashedStack.create((ItemStack)itemStack, (HashedPatchMap.HashGenerator)this.connection.decoratedHashOpsGenenerator()));
        }
        HashedStack hashedStack = HashedStack.create((ItemStack)abstractContainerMenu.getCarried(), (HashedPatchMap.HashGenerator)this.connection.decoratedHashOpsGenenerator());
        this.connection.send((Packet<?>)new ServerboundContainerClickPacket(n, abstractContainerMenu.getStateId(), Shorts.checkedCast((long)n2), SignedBytes.checkedCast((long)n3), containerInput, (Int2ObjectMap)iterator, hashedStack));
    }

    public void tick() {
        this.ensureHasSentCarriedItem();
        if (this.connection.getConnection().isConnected()) {
            this.connection.getConnection().tick();
        } else {
            this.connection.getConnection().handleDisconnection();
        }
    }

    private void fabric_fireAttackBlockCallback(BlockPos blockPos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
        InteractionResult interactionResult = ((AttackBlockCallback)AttackBlockCallback.EVENT.invoker()).interact((Player)this.minecraft.player, (Level)this.minecraft.level, InteractionHand.MAIN_HAND, blockPos, direction);
        if (interactionResult != InteractionResult.PASS) {
            callbackInfoReturnable.setReturnValue((Object)(interactionResult == InteractionResult.SUCCESS ? 1 : 0));
            if (interactionResult.consumesAction()) {
                this.startPrediction(this.minecraft.level, n -> new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction, n));
            }
        }
    }

    
    private void handler$zfo000$fabric-events-interaction-v0$fabric$onBlockBroken(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable, BlockState blockState) {
        ((ClientPlayerBlockBreakEvents.After)ClientPlayerBlockBreakEvents.AFTER.invoker()).afterBlockBreak(this.minecraft.level, this.minecraft.player, blockPos, blockState);
    }

    
    private boolean redirect$zhg000$fabric-item-api-v1$fabricItemContinueBlockBreakingInject(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3;
        ItemStack itemStack4;
        boolean bl = ItemStack.isSameItemSameComponents(itemStack, this.destroyingItem);
        if (!bl && (itemStack4 = this.destroyingItem).is((itemStack3 = this.minecraft.player.getMainHandItem()).getItem()) && itemStack4.getItem().allowContinuingBlockBreaking(this.minecraft.player, itemStack4, itemStack3)) {
            bl = true;
        }
        return bl;
    }

    
    public void handler$zfo000$fabric-events-interaction-v0$interactItem(Player player, InteractionHand interactionHand, CallbackInfoReturnable callbackInfoReturnable) {
        InteractionResult interactionResult = ((UseItemCallback)UseItemCallback.EVENT.invoker()).interact(player, player.level(), interactionHand);
        if (interactionResult != InteractionResult.PASS) {
            if (interactionResult == InteractionResult.SUCCESS) {
                this.startPrediction((ClientLevel)player.level(), n -> new ServerboundUseItemPacket(interactionHand, n, player.getYRot(), player.getXRot()));
            }
            callbackInfoReturnable.setReturnValue((Object)interactionResult);
        }
    }

    
    public void handler$zfo000$fabric-events-interaction-v0$interactBlock(LocalPlayer localPlayer, InteractionHand interactionHand, BlockHitResult blockHitResult, CallbackInfoReturnable callbackInfoReturnable) {
        if (localPlayer.isSpectator()) {
            return;
        }
        InteractionResult interactionResult = ((UseBlockCallback)UseBlockCallback.EVENT.invoker()).interact((Player)localPlayer, localPlayer.level(), interactionHand, blockHitResult);
        if (interactionResult != InteractionResult.PASS) {
            if (interactionResult.consumesAction()) {
                this.startPrediction((ClientLevel)localPlayer.level(), n -> new ServerboundUseItemOnPacket(interactionHand, blockHitResult, n));
            }
            callbackInfoReturnable.setReturnValue((Object)interactionResult);
        }
    }

    
    public void handler$zfo000$fabric-events-interaction-v0$attackBlock(BlockPos blockPos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
        this.fabric_fireAttackBlockCallback(blockPos, direction, callbackInfoReturnable);
    }

    
    public void handler$zfo000$fabric-events-interaction-v0$method_2902(BlockPos blockPos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.minecraft.player.getAbilities().instabuild) {
            this.fabric_fireAttackBlockCallback(blockPos, direction, callbackInfoReturnable);
        }
    }

    
    public void handler$zfo000$fabric-events-interaction-v0$attackEntity(Player player, Entity entity, CallbackInfo callbackInfo) {
        InteractionResult interactionResult = ((AttackEntityCallback)AttackEntityCallback.EVENT.invoker()).interact(player, player.level(), InteractionHand.MAIN_HAND, entity, null);
        if (interactionResult != InteractionResult.PASS) {
            if (interactionResult == InteractionResult.SUCCESS) {
                this.connection.send((Packet<?>)new ServerboundAttackPacket(entity.getId()));
            }
            callbackInfo.cancel();
        }
    }

    public int getDestroyStage() {
        return this.destroyProgress > 0.0f ? (int)(this.destroyProgress * 10.0f) : -1;
    }

    private InteractionResult performUseItemOn(LocalPlayer localPlayer, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        UseOnContext useOnContext;
        BlockState blockState;
        boolean bl;
        BlockPos blockPos = blockHitResult.getBlockPos();
        ItemStack itemStack = localPlayer.getItemInHand(interactionHand);
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.CONSUME;
        }
        boolean bl2 = !localPlayer.getMainHandItem().isEmpty() || !localPlayer.getOffhandItem().isEmpty();
        boolean bl3 = bl = localPlayer.isSecondaryUseActive() && bl2;
        if (!bl) {
            InteractionResult interactionResult;
            blockState = this.minecraft.level.getBlockState(blockPos);
            if (!this.connection.isFeatureEnabled(blockState.getBlock().requiredFeatures())) {
                return InteractionResult.FAIL;
            }
            useOnContext = blockState.useItemOn(localPlayer.getItemInHand(interactionHand), (Level)this.minecraft.level, (Player)localPlayer, interactionHand, blockHitResult);
            if (useOnContext.consumesAction()) {
                return useOnContext;
            }
            if (useOnContext instanceof InteractionResult.TryEmptyHandInteraction && interactionHand == InteractionHand.MAIN_HAND && (interactionResult = blockState.useWithoutItem((Level)this.minecraft.level, (Player)localPlayer, blockHitResult)).consumesAction()) {
                return interactionResult;
            }
        }
        if (itemStack.isEmpty() || localPlayer.getCooldowns().isOnCooldown(itemStack)) {
            return InteractionResult.PASS;
        }
        useOnContext = new UseOnContext(localPlayer, interactionHand, blockHitResult);
        if (localPlayer.hasInfiniteMaterials()) {
            int n = itemStack.getCount();
            blockState = itemStack.useOn(useOnContext);
            itemStack.setCount(n);
        } else {
            blockState = itemStack.useOn(useOnContext);
        }
        return blockState;
    }

    private boolean sameDestroyTarget(BlockPos blockPos) {
        ItemStack itemStack;
        ItemStack itemStack2;
        ItemStack itemStack3 = this.minecraft.player.getMainHandItem();
        return blockPos.equals((Object)this.destroyBlockPos) && this.redirect$zhg000$fabric-item-api-v1$fabricItemContinueBlockBreakingInject(itemStack2 = itemStack3, itemStack = this.destroyingItem);
    }

    private void startPrediction(ClientLevel clientLevel, PredictiveAction predictiveAction) {
        try (BlockStatePredictionHandler blockStatePredictionHandler = clientLevel.getBlockStatePredictionHandler().startPredicting();){
            int n = blockStatePredictionHandler.currentSequence();
            Packet packet = predictiveAction.predict(n);
            this.connection.send(packet);
        }
    }

    public void handleInventoryButtonClick(int n, int n2) {
        this.connection.send((Packet<?>)new ServerboundContainerButtonClickPacket(n, n2));
    }

    public boolean destroyBlock(BlockPos blockPos) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, blockPos, this.localPlayerMode)) {
            return false;
        }
        ClientLevel clientLevel = this.minecraft.level;
        BlockState blockState = clientLevel.getBlockState(blockPos);
        if (!this.minecraft.player.getMainHandItem().canDestroyBlock(blockState, clientLevel, blockPos, this.minecraft.player)) {
            return false;
        }
        Block block = blockState.getBlock();
        if (block instanceof GameMasterBlock && !this.minecraft.player.canUseGameMasterBlocks()) {
            return false;
        }
        if (blockState.isAir()) {
            return false;
        }
        block.playerWillDestroy(clientLevel, blockPos, blockState, this.minecraft.player);
        FluidState fluidState = clientLevel.getFluidState(blockPos);
        boolean bl = clientLevel.setBlock(blockPos, fluidState.createLegacyBlock(), 11);
        if (bl) {
            this.handler$zfo000$fabric-events-interaction-v0$fabric$onBlockBroken(blockPos, null, blockState);
            block.destroy((LevelAccessor)clientLevel, blockPos, blockState);
        }
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            LOGGER.error("client broke {} {} -> {}", new Object[]{blockPos, blockState, clientLevel.getBlockState(blockPos)});
        }
        return bl;
    }

    public boolean isSpectator() {
        return this.localPlayerMode == GameType.SPECTATOR;
    }

    public InteractionResult useItem(Player player, InteractionHand interactionHand) {
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("useItem", true);
        this.handler$zfo000$fabric-events-interaction-v0$interactItem(player, interactionHand, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (InteractionResult)callbackInfoReturnable.getReturnValue();
        }
        this.ensureHasSentCarriedItem();
        MutableObject mutableObject = new MutableObject();
        this.startPrediction(this.minecraft.level, n -> {
            ItemStack itemStack;
            TU tU;
            float f = player.getXRot();
            float f2 = player.getYRot();
            int n2 = n;
            InteractionHand interactionHand2 = interactionHand;
            Object[] objectArray = new Object[]{interactionHand2, n2, Float.valueOf(f2), Float.valueOf(f)};
            Ms ms = new Ms(objectArray);
            ER eR = _P.n();
            if (eR != null && (tU = eR.Y()) != null) {
                ms.w(2, (Object)Float.valueOf(tU.b()));
                ms.w(3, (Object)Float.valueOf(tU.i()));
            }
            ServerboundUseItemPacket serverboundUseItemPacket = new ServerboundUseItemPacket((InteractionHand)objectArray[0], ((Integer)objectArray[1]).intValue(), ((Float)objectArray[2]).floatValue(), ((Float)objectArray[3]).floatValue());
            ItemStack itemStack2 = player.getItemInHand(interactionHand);
            if (player.getCooldowns().isOnCooldown(itemStack2)) {
                mutableObject.setValue((Object)InteractionResult.PASS);
                return serverboundUseItemPacket;
            }
            InteractionResult interactionResult = itemStack2.use(this.minecraft.level, player, interactionHand);
            if (interactionResult instanceof InteractionResult.Success) {
                InteractionResult.Success success = (InteractionResult.Success)interactionResult;
                itemStack = Objects.requireNonNullElseGet(success.heldItemTransformedTo(), () -> player.getItemInHand(interactionHand));
            } else {
                itemStack = player.getItemInHand(interactionHand);
            }
            if (itemStack != itemStack2) {
                player.setItemInHand(interactionHand, itemStack);
            }
            mutableObject.setValue((Object)interactionResult);
            return serverboundUseItemPacket;
        });
        return (InteractionResult)mutableObject.get();
    }

    public void stopDestroyBlock() {
        if (this.isDestroying) {
            BlockState blockState = this.minecraft.level.getBlockState(this.destroyBlockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, this.destroyBlockPos, blockState, -1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Stop dest {} {}", (Object)this.destroyBlockPos, (Object)blockState);
            }
            this.connection.send((Packet<?>)new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, Direction.DOWN));
            this.isDestroying = false;
            this.destroyProgress = 0.0f;
            this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, -1);
            this.minecraft.player.resetAttackStrengthTicker();
        }
    }

    public boolean hasMissTime() {
        return !this.localPlayerMode.isCreative();
    }

    public void spectatorNoAction() {
        this.connection.send((Packet<?>)new ServerboundSpectatorActionPacket(OptionalInt.empty()));
    }

    public boolean continueDestroyBlock(BlockPos blockPos, Direction direction) {
        this.ensureHasSentCarriedItem();
        if (this.destroyDelay > 0) {
            --this.destroyDelay;
            return true;
        }
        LocalPlayer localPlayer = this.minecraft.player;
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("continueDestroyBlock", true);
        this.handler$zfo000$fabric-events-interaction-v0$method_2902(blockPos, direction, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        if (localPlayer.getAbilities().instabuild && this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
            this.destroyDelay = 5;
            BlockState blockState = this.minecraft.level.getBlockState(blockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState, 1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Creative cont {} {}", (Object)blockPos, (Object)blockState);
            }
            this.startPrediction(this.minecraft.level, n -> {
                this.destroyBlock(blockPos);
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction, n);
            });
            return true;
        }
        if (this.sameDestroyTarget(blockPos)) {
            BlockState blockState = this.minecraft.level.getBlockState(blockPos);
            if (blockState.isAir()) {
                this.isDestroying = false;
                return false;
            }
            this.destroyProgress += blockState.getDestroyProgress((Player)this.minecraft.player, (BlockGetter)this.minecraft.player.level(), blockPos);
            if (this.destroyTicks % 4.0f == 0.0f) {
                SoundType soundType = blockState.getSoundType();
                this.minecraft.getSoundManager().play((SoundInstance)new SimpleSoundInstance(soundType.getHitSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0f) / 8.0f, soundType.getPitch() * 0.5f, SoundInstance.createUnseededRandom(), blockPos));
            }
            this.destroyTicks += 1.0f;
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState, Mth.clamp((float)this.destroyProgress, (float)0.0f, (float)1.0f));
            if (this.destroyProgress >= 1.0f) {
                this.isDestroying = false;
                if (SharedConstants.DEBUG_BLOCK_BREAK) {
                    LOGGER.info("Finished breaking {} {}", (Object)blockPos, (Object)blockState);
                }
                this.startPrediction(this.minecraft.level, n -> {
                    this.destroyBlock(blockPos);
                    return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, blockPos, direction, n);
                });
                this.destroyProgress = 0.0f;
                this.destroyTicks = 0.0f;
                this.destroyDelay = 5;
            }
        } else {
            return this.startDestroyBlock(blockPos, direction);
        }
        this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, this.getDestroyStage());
        return true;
    }

    public boolean startDestroyBlock(BlockPos blockPos, Direction direction) {
        if (this.minecraft.player.blockActionRestricted(this.minecraft.level, blockPos, this.localPlayerMode)) {
            return false;
        }
        if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockPos)) {
            return false;
        }
        LocalPlayer localPlayer = this.minecraft.player;
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("startDestroyBlock", true);
        this.handler$zfo000$fabric-events-interaction-v0$attackBlock(blockPos, direction, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return callbackInfoReturnable.getReturnValueZ();
        }
        if (localPlayer.getAbilities().instabuild) {
            BlockState blockState = this.minecraft.level.getBlockState(blockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState, 1.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Creative start {} {}", (Object)blockPos, (Object)blockState);
            }
            this.startPrediction(this.minecraft.level, n -> {
                this.destroyBlock(blockPos);
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction, n);
            });
            this.destroyDelay = 5;
        } else if (!this.isDestroying || !this.sameDestroyTarget(blockPos)) {
            if (this.isDestroying) {
                if (SharedConstants.DEBUG_BLOCK_BREAK) {
                    LOGGER.info("Abort old break {} {}", (Object)blockPos, (Object)this.minecraft.level.getBlockState(blockPos));
                }
                this.connection.send((Packet<?>)new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, this.destroyBlockPos, direction));
            }
            BlockState blockState = this.minecraft.level.getBlockState(blockPos);
            this.minecraft.getTutorial().onDestroyBlock(this.minecraft.level, blockPos, blockState, 0.0f);
            if (SharedConstants.DEBUG_BLOCK_BREAK) {
                LOGGER.info("Start break {} {}", (Object)blockPos, (Object)blockState);
            }
            this.startPrediction(this.minecraft.level, n -> {
                boolean bl;
                boolean bl2 = bl = !blockState.isAir();
                if (bl && this.destroyProgress == 0.0f) {
                    blockState.attack((Level)this.minecraft.level, blockPos, (Player)this.minecraft.player);
                }
                if (bl && blockState.getDestroyProgress((Player)this.minecraft.player, (BlockGetter)this.minecraft.player.level(), blockPos) >= 1.0f) {
                    this.destroyBlock(blockPos);
                } else {
                    this.isDestroying = true;
                    this.destroyBlockPos = blockPos;
                    this.destroyingItem = this.minecraft.player.getMainHandItem();
                    this.destroyProgress = 0.0f;
                    this.destroyTicks = 0.0f;
                    this.minecraft.level.destroyBlockProgress(this.minecraft.player.getId(), this.destroyBlockPos, this.getDestroyStage());
                }
                return new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction, n);
            });
        }
        return true;
    }

    public boolean isDestroying() {
        return this.isDestroying;
    }

    public void piercingAttack(PiercingWeapon piercingWeapon) {
        this.ensureHasSentCarriedItem();
        this.connection.send((Packet<?>)new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.STAB, BlockPos.ZERO, Direction.DOWN));
        this.minecraft.player.onAttack();
        this.minecraft.player.postPiercingAttack();
        piercingWeapon.makeSound((Entity)((Object)this.minecraft.player));
    }

    public void handlePickItemFromEntity(Entity entity, boolean bl) {
        this.connection.send((Packet<?>)new ServerboundPickItemFromEntityPacket(entity.getId(), bl));
    }

    public void handlePickItemFromBlock(BlockPos blockPos, boolean bl) {
        this.connection.send((Packet<?>)new ServerboundPickItemFromBlockPacket(blockPos, bl));
    }

    public void releaseUsingItem(Player player) {
        this.ensureHasSentCarriedItem();
        this.connection.send((Packet<?>)new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM, BlockPos.ZERO, Direction.DOWN));
        player.releaseUsingItem();
    }

    public GameType getPreviousPlayerMode() {
        return this.previousLocalPlayerMode;
    }

    public boolean isServerControlledInventory() {
        return this.minecraft.player.isPassenger() && this.minecraft.player.getVehicle() instanceof HasCustomInventoryScreen;
    }

    public InteractionResult interact(Player player, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand) {
        this.ensureHasSentCarriedItem();
        Vec3 vec3 = entityHitResult.getLocation().subtract(entity.getX(), entity.getY(), entity.getZ());
        this.connection.send((Packet<?>)new ServerboundInteractPacket(entity.getId(), interactionHand, vec3, player.isShiftKeyDown()));
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }
        return player.interactOn(entity, interactionHand, vec3);
    }

    public InteractionResult useItemOn(LocalPlayer localPlayer, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        this.ensureHasSentCarriedItem();
        if (!this.minecraft.level.getWorldBorder().isWithinBounds(blockHitResult.getBlockPos())) {
            return InteractionResult.FAIL;
        }
        MutableObject mutableObject = new MutableObject();
        ClientLevel clientLevel = this.minecraft.level;
        PredictiveAction predictiveAction = n -> {
            mutableObject.setValue((Object)this.performUseItemOn(localPlayer, interactionHand, blockHitResult));
            return new ServerboundUseItemOnPacket(interactionHand, blockHitResult, n);
        };
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("useItemOn", true);
        this.handler$zfo000$fabric-events-interaction-v0$interactBlock(localPlayer, interactionHand, blockHitResult, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (InteractionResult)callbackInfoReturnable.getReturnValue();
        }
        this.startPrediction(clientLevel, predictiveAction);
        return (InteractionResult)mutableObject.get();
    }

    public void attack(Player player, Entity entity) {
        b b2 = new b(true);
        if (!g2.X() && !g2.s((SI)su.f((Entity)entity))) {
            _M.L();
            b2.c(true);
        }
        if (b2.a()) {
            return;
        }
        this.ensureHasSentCarriedItem();
        ServerboundAttackPacket serverboundAttackPacket = new ServerboundAttackPacket(entity.getId());
        CallbackInfo callbackInfo = new CallbackInfo("attack", true);
        this.handler$zfo000$fabric-events-interaction-v0$attackEntity(player, entity, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        this.connection.send((Packet<?>)serverboundAttackPacket);
        player.attack(entity);
        player.resetAttackStrengthTicker();
        b b3 = new b(false);
        if (!g2.X()) {
            g2.a((SI)su.f((Entity)entity));
        }
        if (b3.a()) {
            return;
        }
    }

    public GameType getPlayerMode() {
        return this.localPlayerMode;
    }

    public LocalPlayer createPlayer(ClientLevel clientLevel, StatsCounter statsCounter, ClientRecipeBook clientRecipeBook, Input input, boolean bl) {
        return new LocalPlayer(this.minecraft, clientLevel, this.connection, statsCounter, clientRecipeBook, input, bl, this.minecraft.computeChatAbilities());
    }

    public LocalPlayer createPlayer(ClientLevel clientLevel, StatsCounter statsCounter, ClientRecipeBook clientRecipeBook) {
        return this.createPlayer(clientLevel, statsCounter, clientRecipeBook, Input.EMPTY, false);
    }

    public void setLocalMode(GameType gameType) {
        if (gameType != this.localPlayerMode) {
            this.previousLocalPlayerMode = this.localPlayerMode;
        }
        this.localPlayerMode = gameType;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public void setLocalMode(GameType gameType, GameType gameType2) {
        this.localPlayerMode = gameType;
        this.previousLocalPlayerMode = gameType2;
        this.localPlayerMode.updatePlayerAbilities(this.minecraft.player.getAbilities());
    }

    public void adjustPlayer(Player player) {
        this.localPlayerMode.updatePlayerAbilities(player.getAbilities());
    }

    public void handlePlaceRecipe(int n, RecipeDisplayId recipeDisplayId, boolean bl) {
        this.connection.send((Packet<?>)new ServerboundPlaceRecipePacket(n, recipeDisplayId, bl));
    }

    public void handleCreativeModeItemDrop(ItemStack itemStack) {
        boolean bl;
        boolean bl2 = bl = this.minecraft.gui.screen() instanceof AbstractContainerScreen && !(this.minecraft.gui.screen() instanceof CreativeModeInventoryScreen);
        if (this.minecraft.player.hasInfiniteMaterials() && !bl && !itemStack.isEmpty() && this.connection.isFeatureEnabled(itemStack.getItem().requiredFeatures())) {
            this.connection.send((Packet<?>)new ServerboundSetCreativeModeSlotPacket(-1, itemStack));
            this.minecraft.player.getDropSpamThrottler().increment();
        }
    }

    public void spectate(Entity entity) {
        this.connection.send((Packet<?>)new ServerboundSpectatorActionPacket(OptionalInt.of(entity.getId())));
    }

    public boolean hasExperience() {
        return this.localPlayerMode.isSurvival();
    }

    public boolean canHurtPlayer() {
        return this.localPlayerMode.isSurvival();
    }

    public void handleCreativeModeItemAdd(ItemStack itemStack, int n) {
        if (this.minecraft.player.hasInfiniteMaterials() && this.connection.isFeatureEnabled(itemStack.getItem().requiredFeatures())) {
            this.connection.send((Packet<?>)new ServerboundSetCreativeModeSlotPacket(n, itemStack));
        }
    }

    public final void ensureHasSentCarriedItem() {
        int n;
        int n2 = this.minecraft.player.getInventory().getSelectedSlot();
        jE jE2 = _P.P();
        int n3 = n = jE2 == null ? n2 : jE2.r();
        if (n != this.carriedIndex) {
            this.carriedIndex = n;
            this.connection.send((Packet<?>)new ServerboundSetCarriedItemPacket(this.carriedIndex));
        }
    }
}
