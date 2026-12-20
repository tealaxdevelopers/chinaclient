package dev.tealaxdev.china.mixin;

import org.spongepowered.asm.mixin.Unique;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.client.AntiCheatModule;
import dev.tealaxdev.china.client.modules.combat.AutoClickerModule;
import dev.tealaxdev.china.client.modules.player.AutoToolModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.world.BlockBreakingState;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.modules.player.InventoryTweaksModule;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeDestroyBlockEvent;
import dev.tealaxdev.china.client.events.GameModeUseItemPacketEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeReleaseUsingItemEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeStartDestroyBlockEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeUseItemOnEvent;
import dev.tealaxdev.china.client.modules.player.NoInteractModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.modules.movement.SprintModule;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.modules.exploit.XCarryModule;
//#endif
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeInteractionMixin implements BlockBreakingState {
   @Shadow
   private boolean isDestroying;
   @Shadow
   private float destroyProgress;
   @Shadow
   private BlockPos destroyBlockPos;
   @Shadow
   private int destroyDelay;

   @Shadow
//#if MC_1_21_11
   public abstract void handleInventoryMouseClick(int containerId, int slotId, int mouseButton, ClickType clickType, Player actingPlayer);
//#else
   public abstract void handleContainerInput(int containerId, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer);
//#endif

   @Shadow
   protected abstract void startPrediction(ClientLevel level, PredictiveAction action);

//#if MC_1_21_11
   // HEAD of attack runs before the attack packet is written, so a packet sent
   // here reaches the server ahead of the hit.
   @Inject(method = "attack", at = @At("HEAD"))
   private void onAttackPacketPre(Player player, Entity target, CallbackInfo callback) {
      SprintModule sprintModule = cnclient$MultiPlayerGameModeInteractionMixin$getSprintModule();
      if (sprintModule != null) {
         sprintModule.onPreAttackPacket();
      }
   }
//#endif

   @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
   private void postDestroyBlockEvent(
      BlockPos blockPos, CallbackInfoReturnable<Boolean> callback
   ) {
      MultiPlayerGameModeDestroyBlockEvent event = new MultiPlayerGameModeDestroyBlockEvent(blockPos);
      ClientAccess.eventBus.post(
         event
      );
      if (event.isCancelled()) {
         callback.setReturnValue(false);
         callback.cancel();
      }
   }

   @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void postStartDestroyBlockEvent(
      BlockPos blockPos, Direction face, CallbackInfoReturnable<Boolean> callback
   ) {
      MultiPlayerGameModeStartDestroyBlockEvent event = new MultiPlayerGameModeStartDestroyBlockEvent(blockPos, face);
      ClientAccess.eventBus.post(
         event
      );
      if (event.isCancelled()) {
         callback.setReturnValue(true);
         callback.cancel();
      }
   }

//#if MC_1_21_11
   @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
//#endif
   public void applyInventoryClickTweaks(
//#if MC_1_21_11
      int containerId, int slotId, int mouseButton, ClickType clickType, Player actingPlayer, CallbackInfo callback
//#else
      int containerId, int slotId, int mouseButton, ContainerInput clickType, Player actingPlayer, CallbackInfo callback
//#endif
   ) {
//#if MC_1_21_11
      if (cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().isToggled()) {
//#else
      if (cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().isToggled()) {
//#endif
         AbstractContainerMenu menu = actingPlayer.containerMenu;
//#if MC_1_21_11
         if (cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().fastArmorSetting.getValue()
//#else
         if (cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().fastArmorSetting.getValue()
//#endif
            && mouseButton == 1
//#if MC_1_21_11
            && clickType == ClickType.QUICK_MOVE) {
//#else
            && clickType == ContainerInput.QUICK_MOVE) {
//#endif
            Slot clickedSlot = menu.getSlot(slotId);
            if (clickedSlot.getItem().has(DataComponents.EQUIPPABLE) || clickedSlot.getItem().is(Items.ELYTRA)) {
               InventoryUtils.swapSlotsWithPickup(
                  slotId,
                  8
                     - ClientAccess.mc().player
                        .getEquipmentSlotForItem(clickedSlot.getItem())
                        .getIndex()
               );
               callback.cancel();
               return;
            }
         }
//#if MC_1_21_11
//#else
      }
//#endif

//#if MC_1_21_11
         if (cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().xCarryTweaksSetting.getValue()
            && mouseButton == 1
            && clickType == ClickType.QUICK_MOVE
            && slotId > 4
            && menu instanceof InventoryMenu) {
            for (int craftingSlotIndex = 0;
               craftingSlotIndex
                  < 4;
               craftingSlotIndex++
            ) {
               ItemStack craftingStack = ClientAccess.mc().player
                  .inventoryMenu
                  .getCraftSlots()
                  .getItems()
                  .get(craftingSlotIndex);
               if (craftingStack.isEmpty()) {
                  this.handleInventoryMouseClick(
                     containerId,
                     slotId,
                     0,
                     ClickType.PICKUP,
                     ClientAccess.mc().player
                  );
                  this.handleInventoryMouseClick(
                     containerId,
                     craftingSlotIndex + 1,
                     0,
                     ClickType.PICKUP,
                     ClientAccess.mc().player
                  );
                  callback.cancel();
                  return;
               }
//#else
      boolean xCarryQuickMove = cnclient$MultiPlayerGameModeInteractionMixin$getXCarryModule().isToggled()
         || cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().isToggled() && cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule().xCarryTweaksSetting.getValue();
      if (xCarryQuickMove
         && mouseButton == 1
         && clickType == ContainerInput.QUICK_MOVE
         && slotId > 4
         && actingPlayer.containerMenu instanceof InventoryMenu) {
         for (int craftingSlotIndex = 0;
            craftingSlotIndex
               < 4;
            craftingSlotIndex++
         ) {
            ItemStack craftingStack = ClientAccess.mc().player
               .inventoryMenu
               .getCraftSlots()
               .getItems()
               .get(craftingSlotIndex);
            if (craftingStack.isEmpty()) {
               this.handleContainerInput(
                  containerId,
                  slotId,
                  0,
                  ContainerInput.PICKUP,
                  ClientAccess.mc().player
               );
               this.handleContainerInput(
                  containerId,
                  craftingSlotIndex + 1,
                  0,
                  ContainerInput.PICKUP,
                  ClientAccess.mc().player
               );
               callback.cancel();
               return;
//#endif
            }
         }
      }
   }

   @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
   private void postUseItemOnAndApplyNoInteract(
      LocalPlayer actingPlayer, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback
   ) {
      MultiPlayerGameModeUseItemOnEvent event = new MultiPlayerGameModeUseItemOnEvent(hit, hand);
      ClientAccess.eventBus.post(
         event
      );
      if (event.isCancelled()) {
         callback.setReturnValue(InteractionResult.FAIL);
         callback.cancel();
      } else {
         hand = NoInteractModule.selectUsableHand();
         ItemStack heldStack = ClientAccess.mc().player
            .getItemInHand(
               NoInteractModule.selectUsableHand()
            );
//#if MC_1_21_11
         if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldBlockInteraction(
//#else
         if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldBlockInteraction(
//#endif
            heldStack, hit.getBlockPos()
         )) {
//#if MC_1_21_11
            if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().modeSetting.getValue()
//#else
            if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().modeSetting.getValue()
//#endif
               == NoInteractModule.ModeChoice.SHIFT) {
//#if MC_1_21_11
               cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking = ClientContext.serverStateManager == null || !ClientContext.serverStateManager.isServerSneaking();
//#else
               cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking = ClientContext.serverStateManager == null || !ClientContext.serverStateManager.isServerSneaking();
//#endif
               if (ClientContext.playerStateTracker != null) {
                  ClientContext.playerStateTracker
                     .setSneaking(true);
               }
            } else {
               callback.setReturnValue(InteractionResult.FAIL);
               callback.cancel();
            }

            ClientAccess.mc().gameMode
               .useItem(ClientAccess.mc().player, hand);
         }
      }
   }

   // The 1.21.x family maps the use-on packet prediction lambda as method_41933.
//#if MC_1_21_11
   @ModifyReturnValue(method = "method_41933(Lorg/apache/commons/lang3/mutable/MutableObject;Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;I)Lnet/minecraft/network/protocol/Packet;", at = @At("RETURN"))
//#else
   @ModifyReturnValue(method = "lambda$useItemOn$0(Lorg/apache/commons/lang3/mutable/MutableObject;Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;I)Lnet/minecraft/network/protocol/Packet;", at = @At("RETURN"))
//#endif
   private Packet<?> markImportantUseItemOnPacket(
      Packet<?> packet, @Local(argsOnly = true) LocalPlayer actingPlayer
   ) {
      if (actingPlayer.isUsingItem()) {
         PacketSender.markImportant(packet);
      }
      return packet;
   }

   // The 1.21.x family maps the use-item packet prediction lambda as method_41929.
//#if MC_1_21_11
   @Inject(method = "method_41929(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/player/Player;Lorg/apache/commons/lang3/mutable/MutableObject;I)Lnet/minecraft/network/protocol/Packet;", at = @At("TAIL"))
//#else
   @Inject(method = "lambda$useItem$0(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/player/Player;Lorg/apache/commons/lang3/mutable/MutableObject;I)Lnet/minecraft/network/protocol/Packet;", at = @At("TAIL"))
//#endif
   private void markImportantUseItemPacket(
      InteractionHand hand, Player actingPlayer, MutableObject result, int sequence, CallbackInfoReturnable<Packet<?>> callback, @Local ServerboundUseItemPacket packet
   ) {
      if (actingPlayer.isUsingItem() || ItemUtils.isFood(actingPlayer.getItemInHand(hand))) {
         PacketSender.markImportant(packet);
      }
   }

   @Inject(method = "useItemOn", at = @At("RETURN"))
   private void restoreSneakingAfterUseItemOn(
      LocalPlayer actingPlayer, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback
   ) {
//#if MC_1_21_11
      if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking
//#else
      if (cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking
//#endif
         )
       {
         if (ClientContext.playerStateTracker != null) {
            ClientContext.playerStateTracker
               .setSneaking(false);
         }
//#if MC_1_21_11
         cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking = false;
//#else
         cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule().shouldStopSneaking = false;
//#endif
      }
   }

   @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
   private void postReleaseUsingItemEvent(Player actingPlayer, CallbackInfo callback) {
      MultiPlayerGameModeReleaseUsingItemEvent event = new MultiPlayerGameModeReleaseUsingItemEvent();
      ClientAccess.eventBus.post(
         event
      );
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
   private void postUseItemEvent(
      Player actingPlayer, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback
   ) {
      MultiPlayerGameModeUseItemEvent event = new MultiPlayerGameModeUseItemEvent(hand);
      ClientAccess.eventBus.post(
         event
      );
      if (event.isCancelled()) {
         callback.cancel();
         callback.setReturnValue(InteractionResult.FAIL);
      }
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   private void protectFriendsFromAttack(
      Player actingPlayer, Entity attackedEntity, CallbackInfo callback
   ) {
//#if MC_1_21_11
      if (cnclient$MultiPlayerGameModeInteractionMixin$getAutoClickerModule().shouldProtectFriend(
//#else
      if (cnclient$MultiPlayerGameModeInteractionMixin$getAutoClickerModule().shouldProtectFriend(
//#endif
            attackedEntity)
         && actingPlayer == ClientAccess.mc().player) {
         callback.cancel();
      }
   }

   @WrapWithCondition(method = "stopDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
   private boolean allowStopDestroyBlockPacket(ClientPacketListener connection, Packet packet) {
//#if MC_1_21_11
      return !cnclient$MultiPlayerGameModeInteractionMixin$getSpeedmine().isToggled();
//#else
      return !cnclient$MultiPlayerGameModeInteractionMixin$getSpeedmine().isToggled();
//#endif
   }

   @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
   private void clearDestroyDelayForSpeedMine(
      BlockPos blockPos, Direction face, CallbackInfoReturnable<Boolean> callback
   ) {
//#if MC_1_21_11
      if (cnclient$MultiPlayerGameModeInteractionMixin$getSpeedmine().isToggled()) {
//#else
      if (cnclient$MultiPlayerGameModeInteractionMixin$getSpeedmine().isToggled()) {
//#endif
         this.destroyDelay = 0;
      }
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "method_41929(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/player/Player;Lorg/apache/commons/lang3/mutable/MutableObject;I)Lnet/minecraft/network/protocol/Packet;", at = @At(value = "NEW", target = "(Lnet/minecraft/world/InteractionHand;IFF)Lnet/minecraft/network/protocol/game/ServerboundUseItemPacket;"))
//#else
   @ModifyExpressionValue(method = "lambda$useItem$0(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/player/Player;Lorg/apache/commons/lang3/mutable/MutableObject;I)Lnet/minecraft/network/protocol/Packet;", at = @At(value = "NEW", target = "(Lnet/minecraft/world/InteractionHand;IFF)Lnet/minecraft/network/protocol/game/ServerboundUseItemPacket;"))
//#endif
   private ServerboundUseItemPacket modifyPredictedUseItemPacket(ServerboundUseItemPacket packet) {
      GameModeUseItemPacketEvent event = new GameModeUseItemPacketEvent(packet);
      ClientAccess.eventBus.post(
         event
      );
      return event.isCancelled() ? event.getPacket() : packet;
   }

   // continueDestroyBlock holds five 1.0 float constants (tutorial progress,
   // hit-sound volume, the destroyTicks increment, the clamp bound and the
   // destroyProgress comparison). A bare CONSTANT selector rewrote all five;
   // the damage threshold is the one right after the second destroyProgress
   // read (the comparison), so the slice pins the search to that region.
   @ModifyExpressionValue(
      method = "continueDestroyBlock",
      at = @At(
         value = "CONSTANT",
         args = "floatValue=1.0",
         slice = @Slice(
            from = @At(
               value = "FIELD",
               target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;destroyProgress:F",
               ordinal = 1
            )
         )
      ),
      require = 0
   )
   private float modifyContinueDestroyBlockDamageThreshold(float originalThreshold) {
//#if MC_1_21_11
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()
         ? cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue()
//#else
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()
         ? cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue()
//#endif
         : originalThreshold;
   }

//#if MC_1_21_11
   @ModifyExpressionValue(method = "method_41930(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;I)Lnet/minecraft/network/protocol/Packet;", at = @At(value = "CONSTANT", args = "floatValue=1.0"), require = 0)
//#else
   @ModifyExpressionValue(method = "lambda$startDestroyBlock$1(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;I)Lnet/minecraft/network/protocol/Packet;", at = @At(value = "CONSTANT", args = "floatValue=1.0"), require = 0)
//#endif
   private float modifyPredictedBlockDamageThreshold(float originalThreshold) {
//#if MC_1_21_11
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()
         ? cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue()
//#else
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()
         ? cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue()
//#endif
         : originalThreshold;
   }

   @Inject(
      method = "startDestroyBlock",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startPrediction(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/multiplayer/prediction/PredictiveAction;)V",
         ordinal = 1,
         shift = Shift.AFTER
      )
   )
   private void finishBlockAfterStartPrediction(
      BlockPos blockPos, Direction face, CallbackInfoReturnable<Boolean> callback, @Local BlockState blockState
   ) {
//#if MC_1_21_11
      float damageThreshold = cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue();
      if (cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()) {
//#else
      float damageThreshold = cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().blockDamageSetting.getValue();
      if (cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isBlockDamageOverrideActive()) {
//#endif
         if (blockState.getDestroyProgress(
                  ClientAccess.mc().player,
                  ClientAccess.mc().player.level(),
                  blockPos
               )
               >= damageThreshold
            && !blockState.isAir()) {
            this.startPrediction(
               ClientAccess.mc().level,
               sequence -> new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, blockPos, face, sequence)
            );
//#if MC_1_21_11
            if (cnclient$MultiPlayerGameModeInteractionMixin$getAntiCheatModule().is2b2tEnabled()) {
//#else
            if (cnclient$MultiPlayerGameModeInteractionMixin$getAntiCheatModule().is2b2tEnabled()) {
//#endif
               this.startPrediction(
                  ClientAccess.mc().level,
                  sequence -> new ServerboundPlayerActionPacket(Action.ABORT_DESTROY_BLOCK, blockPos, face, sequence)
               );
            }
         }
      }
   }

   @ModifyExpressionValue(method = "continueDestroyBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;destroyDelay:I", ordinal = 0))
   private int modifyDestroyDelayForAutoTool(int originalDelay) {
//#if MC_1_21_11
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isToggled()
            && cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().noBreakDelaySetting.getValue()
//#else
      return cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().isToggled()
            && cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule().noBreakDelaySetting.getValue()
//#endif
         ? 0
         : originalDelay;
   }

   @Override
   public boolean isBreakingBlock() {
      return this.isDestroying;
   }

   @Override
   public void setBreakingBlock(boolean breaking) {
      this.isDestroying = breaking;
   }

   @Override
   public float getBreakingProgress() {
      return this.destroyProgress;
   }

   @Override
   public void setBreakingProgress(float progress) {
      this.destroyProgress = progress;
   }

   @Override
   public BlockPos getCurrentBreakingBlock() {
      return this.destroyBlockPos;
   }

   @Override
   public void setCurrentBreakingBlock(BlockPos blockPos) {
      this.destroyBlockPos = blockPos;
   }
   @Unique
   private static AutoToolModule cnclient$MultiPlayerGameModeInteractionMixin$getAutoToolModule() {
      return ClientContext.getModule(AutoToolModule.class);
   }
   @Unique
   private static AutoClickerModule cnclient$MultiPlayerGameModeInteractionMixin$getAutoClickerModule() {
      return ClientContext.getModule(AutoClickerModule.class);
   }
   @Unique
   private static NoInteractModule cnclient$MultiPlayerGameModeInteractionMixin$getNoInteractModule() {
      return ClientContext.getModule(NoInteractModule.class);
   }
   @Unique
   private static InventoryTweaksModule cnclient$MultiPlayerGameModeInteractionMixin$getInventoryTweaksModule() {
      return ClientContext.getModule(InventoryTweaksModule.class);
   }
//#if MC_1_21_11
//#else
   @Unique
   private static XCarryModule cnclient$MultiPlayerGameModeInteractionMixin$getXCarryModule() {
      return ClientContext.getModule(XCarryModule.class);
   }
//#endif
   @Unique
   private static AntiCheatModule cnclient$MultiPlayerGameModeInteractionMixin$getAntiCheatModule() {
      return ClientContext.getModule(AntiCheatModule.class);
   }
   @Unique
   private static SpeedMineModule cnclient$MultiPlayerGameModeInteractionMixin$getSpeedmine() {
      return ClientContext.getModule(SpeedMineModule.class);
   }
//#if MC_1_21_11
   @Unique
   private static SprintModule cnclient$MultiPlayerGameModeInteractionMixin$getSprintModule() {
      return ClientContext.getModule(SprintModule.class);
   }
//#endif
}

