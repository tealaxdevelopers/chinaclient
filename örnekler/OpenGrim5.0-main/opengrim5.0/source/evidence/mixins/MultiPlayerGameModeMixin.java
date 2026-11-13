 

















package grim.mixins;

import a.ER;
import a.Ms;
import a.SI;
import a.TU;
import a.Yz;
import a._M;
import a.g2;
import a.jE;
import a.su;
import a.vv;
import com.google.common.collect.Lists;
import com.google.common.primitives.Shorts;
import com.google.common.primitives.SignedBytes;
import grim.mixin.Mixin;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.SharedConstants;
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
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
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
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.multiplayer.MultiPlayerGameMode")
public abstract class MultiPlayerGameModeMixin {
    
    
    
    private void onBlockBroken(BlockPos blockPos, CallbackInfoReturnable callbackInfoReturnable, BlockState blockState) {
        ((ClientPlayerBlockBreakEvents.After)ClientPlayerBlockBreakEvents.AFTER.invoker()).afterBlockBreak(this.minecraft.level, this.minecraft.player, blockPos, blockState);
    }

    
    
    private boolean redirectFabricItemContinueBlockBreakingInject(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3;
        ItemStack itemStack4;
        boolean bl = ItemStack.isSameItemSameComponents(itemStack, this.destroyingItem);
        if (!bl && (itemStack4 = this.destroyingItem).is((itemStack3 = this.minecraft.player.getMainHandItem()).getItem()) && itemStack4.getItem().allowContinuingBlockBreaking(this.minecraft.player, itemStack4, itemStack3)) {
            bl = true;
        }
        return bl;
    }

    
    
    public void onInteractItem(Player player, InteractionHand interactionHand, CallbackInfoReturnable callbackInfoReturnable) {
        InteractionResult interactionResult = ((UseItemCallback)UseItemCallback.EVENT.invoker()).interact(player, player.level(), interactionHand);
        if (interactionResult != InteractionResult.PASS) {
            if (interactionResult == InteractionResult.SUCCESS) {
                this.startPrediction((ClientLevel)player.level(), n -> new ServerboundUseItemPacket(interactionHand, n, player.getYRot(), player.getXRot()));
            }
            callbackInfoReturnable.setReturnValue((Object)interactionResult);
        }
    }

    
    
    public void onInteractBlock(LocalPlayer localPlayer, InteractionHand interactionHand, BlockHitResult blockHitResult, CallbackInfoReturnable callbackInfoReturnable) {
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

    
    
    public void onAttackBlock(BlockPos blockPos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
        this.fabric_fireAttackBlockCallback(blockPos, direction, callbackInfoReturnable);
    }

    
    
    public void onMethod_2902(BlockPos blockPos, Direction direction, CallbackInfoReturnable callbackInfoReturnable) {
        if (this.minecraft.player.getAbilities().instabuild) {
            this.fabric_fireAttackBlockCallback(blockPos, direction, callbackInfoReturnable);
        }
    }

    
    
    public void onAttackEntity(Player player, Entity entity, CallbackInfo callbackInfo) {
        InteractionResult interactionResult = ((AttackEntityCallback)AttackEntityCallback.EVENT.invoker()).interact(player, player.level(), InteractionHand.MAIN_HAND, entity, null);
        if (interactionResult != InteractionResult.PASS) {
            if (interactionResult == InteractionResult.SUCCESS) {
                this.connection.send((Packet<?>)new ServerboundAttackPacket(entity.getId()));
            }
            callbackInfo.cancel();
        }
    }

    
    
    public void handleContainerInput(int n, int n2, int n3, ContainerInput containerInput, Player player) {
        CancellableEvent event = new CancellableEvent(true);
        Yz yz = new Yz(vv.R((ContainerInput)containerInput), n2, n3, n);
        yz.R();
        if (yz.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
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

    
    private boolean sameDestroyTarget(BlockPos blockPos) {
        ItemStack itemStack;
        ItemStack itemStack2;
        ItemStack itemStack3 = this.minecraft.player.getMainHandItem();
        return blockPos.equals((Object)this.destroyBlockPos) && this.redirectFabricItemContinueBlockBreakingInject(itemStack2 = itemStack3, itemStack = this.destroyingItem);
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
            this.onBlockBroken(blockPos, null, blockState);
            block.destroy((LevelAccessor)clientLevel, blockPos, blockState);
        }
        if (SharedConstants.DEBUG_BLOCK_BREAK) {
            LOGGER.error("client broke {} {} -> {}", new Object[]{blockPos, blockState, clientLevel.getBlockState(blockPos)});
        }
        return bl;
    }

    
    public InteractionResult useItem(Player player, InteractionHand interactionHand) {
        if (this.localPlayerMode == GameType.SPECTATOR) {
            return InteractionResult.PASS;
        }
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("useItem", true);
        this.onInteractItem(player, interactionHand, callbackInfoReturnable);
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
            ER eR = GrimBridge.n();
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

    
    public boolean continueDestroyBlock(BlockPos blockPos, Direction direction) {
        this.ensureHasSentCarriedItem();
        if (this.destroyDelay > 0) {
            --this.destroyDelay;
            return true;
        }
        LocalPlayer localPlayer = this.minecraft.player;
        CallbackInfoReturnable callbackInfoReturnable = new CallbackInfoReturnable("continueDestroyBlock", true);
        this.onMethod_2902(blockPos, direction, callbackInfoReturnable);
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
        this.onAttackBlock(blockPos, direction, callbackInfoReturnable);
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
        this.onInteractBlock(localPlayer, interactionHand, blockHitResult, callbackInfoReturnable);
        if (callbackInfoReturnable.isCancelled()) {
            return (InteractionResult)callbackInfoReturnable.getReturnValue();
        }
        this.startPrediction(clientLevel, predictiveAction);
        return (InteractionResult)mutableObject.get();
    }

    
    public void attack(Player player, Entity entity) {
        CancellableEvent event = new CancellableEvent(true);
        if (!g2.X() && !g2.s((SI)su.f((Entity)entity))) {
            _M.L();
            event.setCancelled(true);
        }
        if (event.isCancelled()) {
            return;
        }
        this.ensureHasSentCarriedItem();
        ServerboundAttackPacket serverboundAttackPacket = new ServerboundAttackPacket(entity.getId());
        CallbackInfo callbackInfo = new CallbackInfo("attack", true);
        this.onAttackEntity(player, entity, callbackInfo);
        if (callbackInfo.isCancelled()) {
            return;
        }
        this.connection.send((Packet<?>)serverboundAttackPacket);
        player.attack(entity);
        player.resetAttackStrengthTicker();
        CancellableEvent event2 = new CancellableEvent(false);
        if (!g2.X()) {
            g2.a((SI)su.f((Entity)entity));
        }
        if (event2.isCancelled()) {
            return;
        }
    }

    
    public final void ensureHasSentCarriedItem() {
        int n;
        int n2 = this.minecraft.player.getInventory().getSelectedSlot();
        jE jE2 = GrimBridge.P();
        int n3 = n = jE2 == null ? n2 : jE2.r();
        if (n != this.carriedIndex) {
            this.carriedIndex = n;
            this.connection.send((Packet<?>)new ServerboundSetCarriedItemPacket(this.carriedIndex));
        }
    }

}
