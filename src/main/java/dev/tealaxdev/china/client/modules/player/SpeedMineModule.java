package dev.tealaxdev.china.client.modules.player;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientLevelAddEntityEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.SelectedSlotChangeEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerSendPositionEvent;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.MultiPlayerGameModeStartDestroyBlockEvent;
import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.TaskScheduler;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.ExtraBreakTarget;
import dev.tealaxdev.china.client.utils.world.BlockBreakingState;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.utils.entity.SwingAction;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.inventory.ExtraBreakTracker;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.mixin.ServerboundMovePlayerPacketAccessor;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.managers.TickRateController;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.combat.AnchorAuraModule;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.modules.combat.AutoArmorModule;
import dev.tealaxdev.china.client.modules.combat.AutoExpModule;
import dev.tealaxdev.china.client.modules.combat.AutoMineModule;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.render.LogoutSpotsModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BlockSampleMode;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;
import dev.tealaxdev.china.client.settings.options.SpeedMineAutoSwapChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineColorModeChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineModeChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineRebreakChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineRenderModeChoice;
import dev.tealaxdev.china.client.settings.options.SpeedMineValue121Choice;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.StatusOnly;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SpeedMineModule extends Module {
   private static AutoExpModule autoExpModule;
   private static AutoCrystalModule autoCrystalModule;
   private static AutoMineModule autoMineModule;
   private static NoGlitchBlocksModule noGlitchBlocksModule;
   private static ItemSaverModule itemSaverModule;
   private static LogoutSpotsModule logoutSpotsModule;
   private static MultiTaskModule multiTaskModule;
   private static AnchorAuraModule anchorAuraModule;
   private static AutoArmorModule autoArmorModule;
   public static boolean automatedMiningStart;
   protected final Setting<Set<Block>> blocksSetting;
   public final Setting<ListFilterMode> modeSetting;
   final Setting<SpeedMineModeChoice> mineModeSetting;
   public final Setting<Boolean> airMineSetting;
   public final Setting<Boolean> aquaHelmetSetting;
   final Setting<Float> hazThresholdSetting;
   final Setting<Integer> hazFudgeTicksSetting;
   final Setting<Integer> hazBreakDelaySetting;
   final Setting<Boolean> hazPauseOnEatSetting;
   final Setting<Boolean> hazDecoySetting;
   final Setting<Boolean> hazDoubleBreakSetting;
   final Setting<Boolean> hazBreakAheadSetting;
   final Setting<Boolean> hazRebreakSetting;
   final Setting<Boolean> hazSwingSetting;
   public final Setting<Float> damageSetting;
   public final Setting<Float> rangeSetting;
   public final Setting<Boolean> grimSetting;
   private final Setting<Boolean> tpsSyncSetting;
   public final Setting<Boolean> noBreakDelaySetting;
   public final Setting<Boolean> smartDelaySetting;
   public final Setting<Boolean> extraBreakSetting;
   public final Setting<Boolean> doubleMineSetting;
   public final Setting<Boolean> sneakExtendSetting;
   public final Setting<Boolean> rebreakEnabledSetting;
   public final Setting<SpeedMineRebreakChoice> rebreakSetting;
   public final Setting<Boolean> asyncSetting;
   protected final Setting<Float> instantDelaySetting;
   private final Setting<Boolean> holdingBestSetting;
   public final Setting<Boolean> autoSwapSetting;
   final Setting<SpeedMineAutoSwapChoice> autoSwapModeSetting;
   final Setting<Boolean> swapBackSetting;
   final Setting<SpeedMineValue121Choice> value121Setting;
   public final Setting<Boolean> alternativeSetting;
   public final Setting<Boolean> swapResetSetting;
   final Setting<Boolean> rotateSetting;
   private final Setting<Float> limitSetting;
   final Setting<Boolean> renderSetting;
   public final Setting<Float> lineWidthSetting;
   public final Setting<SpeedMineRenderModeChoice> renderModeSetting;
   public final Setting<Boolean> airSetting;
   public final Setting<Boolean> fadeSetting;
   public final Setting<SpeedMineColorModeChoice> colorModeSetting;
   public final Setting<Color> fillSetting;
   public final Setting<Color> outlineSetting;
   private final Setting<Boolean> abortSetting;
   private final SpeedMineRebreakTracker rebreakTracker;
   private final SpeedMineRenderQueue renderQueue;
   private final SpeedMineHazMode hazMode;
   private final ExtraBreakTracker extraBreakTracker;
   private final ArrayDeque<Boolean> pendingBreakPositions;
   private final ElapsedTimer startDestroyRetryTimer;
   private final ElapsedTimer retargetTimer;
   private final ElapsedTimer breakDelayTimer;
   private final ElapsedTimer itemSpawnTimer;
   private final ElapsedTimer crystalDelayTimer;
   private final ElapsedTimer extraBreakTimer;
   private final ElapsedTimer stalledBreakTimer;
   private final ElapsedTimer aquaHelmetRetryTimer;
   private static final AtomicBoolean swapPending = new AtomicBoolean();
   private static final AtomicBoolean restartPending = new AtomicBoolean();
   // The server finishes a primed extra break on its own, so the estimate can
   // sit at 1.0 while the block update is still on its way. Give up only when
   // the estimate stops moving for this many ticks.
   private static final int EXTRA_BREAK_STALL_LIMIT_TICKS = 100;
   protected float miningProgress;
   private boolean waitingForRebreak;
   private float silentSwapProgress;
   private int bestToolSlot;
   private int previousSelectedSlot;
   private ExtraBreakTarget extraBreakTarget;
   private boolean aquaHelmetBorrowed;
   private boolean airMineGroundClaimSent;
   private int aquaHelmetSourceSlot = -1;
   private ItemStack previousHelmet = ItemStack.EMPTY;
   private ItemStack borrowedHelmet = ItemStack.EMPTY;
   private int extraBreakTicks;
   private int extraBreakStallTicks;
   private float extraBreakLastProgress;
   private boolean extraBreakFinished;
   protected BlockPos miningPos;
   protected BlockPos lastMiningPos;
   public volatile boolean crystalAttackPending;

   public boolean isInMiningRange(BlockPos blockPos) {
      return SpeedMineRange.isInRange(blockPos, this.rangeSetting.getValue());
   }

   private void rotateToBlock(BlockPos blockPos) {
      Boolean rotationEnabled = this.rotateSetting.getValue();
      if (!rotationEnabled) {
         return;
      }
      if (RotationManager.isSilentRotationMode()) {
         return;
      }
      if (!WorldUtils.canMineBlock(blockPos)) {
         return;
      }
      BlockSampleMode sampleMode = BlockSampleMode.X8;
      Vec3 targetPoint = WorldUtils.findVisiblePoint(
         blockPos, sampleMode
      );
      if (targetPoint == null) {
         targetPoint = blockPos.getCenter();
      }

      float[] rotations = RotationManager.getRotationsToPosition(targetPoint);
      RotationManager rotationManager = ClientContext.rotationManager;
      rotationManager.requestRotation(rotations, 150, true);

   }

   public int getMiningToolSlot() {
      if (this.bestToolSlot < 0) {
         return ClientAccess.mc().player.getInventory().getSelectedSlot();
      } else {
         return this.bestToolSlot;
      }
   }

   public static void clearRebreakAndReset(SpeedMineModule owner) {
      owner.lastMiningPos = null;
      reset(owner);
   }

   private boolean canBreakNearCrystal() {
      BlockPos miningPosition = this.miningPos;

      if (WorldUtils.getBlock(miningPosition)
         != Blocks.OBSIDIAN) {
         BlockPos currentPosition = this.miningPos;
         if (!WorldUtils.isAir(currentPosition)) {
            return true;
         }
      }

      AABB miningBounds = new AABB(this.getMiningPos());
      Iterator entities = ClientAccess.mc().level.entitiesForRendering().iterator();

      while (entities.hasNext()) {
         Entity entity = (Entity)entities.next();
         if (entity instanceof EndCrystal) {
            AABB crystalBounds = entity.getBoundingBox();
            double verticalInset = MathConstants.ONE_QUARTER;
            if (crystalBounds.inflate(0.0, verticalInset, 0.0).intersects(miningBounds)) {
               return true;
            }
         }
      }

      BlockPos positionAboveCheck = this.getMiningPos();

      if (this.isPlayerAboveBlock(positionAboveCheck)) {
         ElapsedTimer crystalDelay = this.crystalDelayTimer;

         float baseDelayMillis = 1e+03F;
         ServerStateManager serverState = ClientContext.serverStateManager;

         long scaledDelayMillis = (long)(baseDelayMillis / serverState.getTickRateScale());
         if (!crystalDelay.hasElapsed(scaledDelayMillis)) {
            return false;
         }
      }

      return true;
   }

   public boolean isBlockAllowed(BlockPos blockPos) {
      if (WorldUtils.canMineBlock(blockPos)) {
         ListFilterMode filterMode = this.modeSetting.getValue();
         Block block = ClientAccess.mc().level.getBlockState(blockPos).getBlock();
         Setting<Set<Block>> selectedBlocks = this.blocksSetting;
         if (ListFilterMode.matches(filterMode, block, selectedBlocks)) {
            return true;
         }
      }

      return false;
   }

   public ExtraBreakTracker getExtraBreakTracker() {
      return this.extraBreakTracker;
   }

   public boolean isDoubleMiningActive() {
      return this.doubleMineSetting.getValue();
   }

   private boolean isPlayerAboveBlock(BlockPos blockPos) {
      if (blockPos == null) {
         return true;
      }

      AABB blockBounds = new AABB(blockPos);
      ClientLevel level = ClientAccess.mc().level;
      ArrayList players = new ArrayList<>(level.players());
      if (logoutSpotsModule.isToggled()) {
         Collection logoutPlayers = logoutSpotsModule.getSpotPlayers();
         players.addAll(logoutPlayers);
      }

      Iterator playerIterator = players.iterator();

      while (playerIterator.hasNext()) {
         LivingEntity player = (LivingEntity)playerIterator.next();
         if (player != ClientAccess.mc().player) {
            AABB playerBounds = player.getBoundingBox();

            playerBounds = playerBounds.expandTowards(0.0, 1.0D, 0.0);

            if (playerBounds.inflate(1.0D, 0.0, 1.0D).intersects(blockBounds)) {
               if (this.getMiningPos().getY() - player.getBlockY() > 0) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public BlockPos getMiningPos() {
      return this.miningPos;
   }

   public BlockPos getMiningOrNearlyBrokenPos() {
      if (this.isToggled()) {
         return this.miningPos;
      }

      if (ClientAccess.mc().gameMode.isDestroying()) {
         if ((((BlockBreakingState)ClientAccess.mc().gameMode).getBreakingProgress()) >= 0.9D) {
            return ((BlockBreakingState)ClientAccess.mc().gameMode).getCurrentBreakingBlock();
         }
      }

      return null;
   }

   public static boolean isSwapPending() {
      return swapPending.get();
   }

   public float getMiningProgress() {
      return Mth.clamp(this.miningProgress, 0.0F, 1.0F);
   }

   private void playBreakEffects(BlockPos blockPos) {
      if (ClientAccess.mc().level.getFluidState(blockPos).isEmpty()) {
         BlockState state = ClientAccess.mc().level.getBlockState(blockPos);
         if (!state.isAir()) {
            SoundType soundType = state.getSoundType();
            SoundEvent sound = soundType.getBreakSound();
            float soundValue = soundType.getVolume();

            soundValue += 1.0F;

            float volume = soundValue / 2.0F;
            soundValue = soundType.getPitch();
            float pitch = soundValue * 0.8F;
            SoundSource soundSource = SoundSource.BLOCKS;
            ClientAccess.mc().level.playLocalSound(blockPos, sound, soundSource, volume, pitch, false);
         }

         ClientLevel level = ClientAccess.mc().level;
         BlockState destroyedState = ClientAccess.mc().level.getBlockState(blockPos);
         level.addDestroyBlockEffect(blockPos, destroyedState);
      }
   }

   public float getLineWidth() {
      return this.lineWidthSetting.getValue();
   }

   public BlockPos getRebreakPos() {
      SpeedMineRebreakChoice rebreakMode = this.rebreakSetting.getValue();
      switch (rebreakMode) {
         case NONE:
            return null;
         case FAST:
            return this.lastMiningPos;
         case INSTANT:
            return this.miningPos;
         default:
            throw new IllegalStateException("unexpected");
      }
   }

   public ExtraBreakTarget getExtraBreakTarget() {
      return this.extraBreakTarget;
   }

   void setHazRenderProgress(BlockPos blockPos, float progress) {
      this.renderQueue.setProgress(blockPos, progress);
   }

   void removeHazRenderEntry(BlockPos blockPos) {
      if (blockPos != null) {
         this.renderQueue.remove(blockPos);
      }
   }

   private boolean isHazMode(Object ignored) {
      return this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ;
   }

   boolean isAirMineActive() {
      return this.isToggled() && this.airMineSetting.getValue();
   }

   boolean effectiveOnGround(boolean onGround) {
      return onGround || this.isAirMineActive();
   }

   private boolean hasAirMineTarget() {
      if (!this.isAirMineActive()) {
         return false;
      }
      if (this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ) {
         return this.hazMode != null && this.hazMode.hasActiveTarget();
      }
      return this.miningPos != null || this.extraBreakTarget != null;
   }

   private boolean hasAquaAffinity(ItemStack stack) {
      return !stack.isEmpty() && EnchantmentUtils.hasEnchantment(Enchantments.AQUA_AFFINITY, stack);
   }

   private boolean sameStack(ItemStack first, ItemStack second) {
      if (first.isEmpty() || second.isEmpty()) {
         return first.isEmpty() && second.isEmpty();
      }
      return ItemStack.matches(first, second);
   }

   private boolean isArmorClickScreenAllowed(Screen screen) {
      if (screen instanceof ClientScreen) {
         return true;
      }
      return screen instanceof AbstractContainerScreen ? screen instanceof InventoryScreen : true;
   }

   private boolean canSwapArmor() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().gameMode == null) {
         return false;
      }
      if (player.containerMenu != player.inventoryMenu) {
         return false;
      }
      if (!this.isArmorClickScreenAllowed(ClientAccess.mc().screen)) {
         return false;
      }
      if (!InventoryUtils.getCarriedStack().isEmpty()) {
         return false;
      }
      return !InventoryStateManager.wouldReachClickLimit(ClientContext.inventoryStateManager, 3);
   }

   private int findAquaHelmetSlot(LocalPlayer player) {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (stack.isEmpty() || !InventoryUtils.canEquip(EquipmentSlot.HEAD, stack)) {
            continue;
         }
         if (!this.hasAquaAffinity(stack)
            || EnchantmentUtils.hasEnchantment(Enchantments.BINDING_CURSE, stack)) {
            continue;
         }
         return slot;
      }
      return -1;
   }

   private void clearBorrowedHelmetState() {
      this.aquaHelmetBorrowed = false;
      this.aquaHelmetSourceSlot = -1;
      this.previousHelmet = ItemStack.EMPTY;
      this.borrowedHelmet = ItemStack.EMPTY;
   }

   private void updateAirMineHelmet() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().level == null) {
         this.airMineGroundClaimSent = false;
         this.clearBorrowedHelmetState();
         return;
      }

      if (this.hasAirMineTarget()) {
         if (!this.airMineGroundClaimSent) {
            this.airMineGroundClaimSent = true;
            if (!player.onGround()) {
               PacketSender.send(new StatusOnly(true, false));
            }
         }
      } else {
         this.airMineGroundClaimSent = false;
      }

      boolean wantsAqua = this.hasAirMineTarget()
         && this.aquaHelmetSetting.getValue()
         && !player.isCreative()
         && !player.isSpectator()
         && player.isEyeInFluid(FluidTags.WATER);

      if (this.aquaHelmetBorrowed) {
         if (!wantsAqua) {
            this.restoreBorrowedHelmet(player, false);
         } else if (autoArmorModule != null) {
            autoArmorModule.skipNextArmorUpdate();
         }
         if (this.aquaHelmetBorrowed && !this.hasAquaAffinity(player.getItemBySlot(EquipmentSlot.HEAD))) {
            this.clearBorrowedHelmetState();
         }
         return;
      }

      if (!wantsAqua || this.hasAquaAffinity(player.getItemBySlot(EquipmentSlot.HEAD))) {
         return;
      }
      if (!this.aquaHelmetRetryTimer.hasElapsed(250L) || !this.canSwapArmor()) {
         return;
      }
      ItemStack currentHelmet = player.getItemBySlot(EquipmentSlot.HEAD);
      if (EnchantmentUtils.hasEnchantment(Enchantments.BINDING_CURSE, currentHelmet)) {
         return;
      }

      int sourceSlot = this.findAquaHelmetSlot(player);
      if (sourceSlot < 0) {
         this.aquaHelmetRetryTimer.reset();
         return;
      }
      ItemStack oldHelmet = currentHelmet.copy();
      ItemStack aquaHelmet = player.getInventory().getItem(sourceSlot).copy();
      InventoryUtils.swapSlotsWithPickup(
         InventoryUtils.toMenuSlot(sourceSlot),
         ArmorSlot.HELMET.getContainerSlot()
      );
      if (this.hasAquaAffinity(player.getItemBySlot(EquipmentSlot.HEAD))) {
         this.aquaHelmetBorrowed = true;
         this.aquaHelmetSourceSlot = sourceSlot;
         this.previousHelmet = oldHelmet;
         this.borrowedHelmet = aquaHelmet;
         if (autoArmorModule != null) {
            autoArmorModule.skipNextArmorUpdate();
         }
      }
      this.aquaHelmetRetryTimer.reset();
   }

   private void restoreBorrowedHelmet(LocalPlayer player, boolean force) {
      if (!this.aquaHelmetBorrowed || player == null) {
         return;
      }
      if (!force && !this.aquaHelmetRetryTimer.hasElapsed(150L)) {
         return;
      }
      if (autoArmorModule != null) {
         autoArmorModule.skipNextArmorUpdate();
      }
      if (!this.canSwapArmor()) {
         return;
      }
      this.aquaHelmetRetryTimer.reset();
      int sourceSlot = this.aquaHelmetSourceSlot;
      ItemStack equipped = player.getItemBySlot(EquipmentSlot.HEAD);
      ItemStack atSource = sourceSlot >= 0 && sourceSlot < 36
         ? player.getInventory().getItem(sourceSlot)
         : ItemStack.EMPTY;
      if (this.sameStack(equipped, this.borrowedHelmet)
         && this.sameStack(atSource, this.previousHelmet)) {
         InventoryUtils.swapSlotsWithPickup(
            InventoryUtils.toMenuSlot(sourceSlot),
            ArmorSlot.HELMET.getContainerSlot()
         );
      }
      this.clearBorrowedHelmetState();
   }

   private boolean isMainHandMultitask() {
      InteractionHand hand = ClientAccess.mc().player.getUsedItemHand();
      return multiTaskModule.shouldPauseModule(this) && hand == InteractionHand.MAIN_HAND;
   }

   boolean isMainHandConsuming() {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || !player.isUsingItem() || player.getUsedItemHand() != InteractionHand.MAIN_HAND) {
         return false;
      }
      return player.getUseItem().has(DataComponents.CONSUMABLE);
   }

   public ElapsedTimer getBreakDelayTimer() {
      return this.breakDelayTimer;
   }

   public double getTickBreakProgress() {
      if (this.miningPos == null) {
         return 0.0;
      }

      BlockPos miningPosition = this.miningPos;
      BlockState miningBlockState = ClientAccess.mc().level.getBlockState(miningPosition);

      float progressScale = this.getProgressScale();
      Inventory inventory = ClientAccess.mc().player.getInventory();

      int toolSlot = this.getMiningToolSlot();
      ItemStack tool = inventory.getItem(toolSlot);
      boolean onGround = this.effectiveOnGround(ClientAccess.mc().player.onGround());
      return WorldUtils.getBreakProgress(tool, miningBlockState, onGround) * progressScale;
   }

   /**
    * Progress one client tick adds on top of the current estimate: the server
    * tick rate (only when TPSSync is on) divided by the timer multiplier,
    * because extra player ticks only simulate one server tick each. Shared by
    * the mining accumulator and the per-tick estimate other modules predict
    * with so both always agree.
    *
    * @return Positive scale factor for per-tick break progress
    */
   private float getProgressScale() {
      float tickRateScale = 1.0F;
      if (this.tpsSyncSetting.getValue()) {
         tickRateScale = ClientContext.serverStateManager.getTickRateScale();
         if (tickRateScale <= 0.0F) {
            tickRateScale = 1.0F;
         }
      }

      TickRateController tickRateController = ClientContext.tickRateController;
      float timerMultiplier = tickRateController.getMultiplier();
      if (timerMultiplier <= 0.0F) {
         timerMultiplier = 1.0F;
      }
      return tickRateScale / timerMultiplier;
   }

   private boolean restartForRebreak() {
      SpeedMineRebreakChoice rebreakMode = this.rebreakSetting.getValue();
      if (!rebreakMode.isInstant()) {
         return false;
      }

      if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NONE) {
         return false;
      }

      SpeedMineRebreakTracker tracker = this.rebreakTracker;

      tracker.validateTarget();
      tracker = this.rebreakTracker;

      boolean delayElapsed = tracker.hasRebreakDelayElapsed();
      BlockPos targetPosition = this.miningPos;
      if (delayElapsed) {
         this.renderQueue.remove(targetPosition);

         reset(this);
         restartPending.set(true);
         TaskScheduler scheduleRebreakRotationReceiver = ClientContext.taskScheduler;
         Runnable scheduleRebreakRotationTask = () -> {
               restartPending.set(false);
               Direction direction = Direction.UP;
               ClientAccess.mc().gameMode.startDestroyBlock(targetPosition, direction);
            };
         scheduleRebreakRotationReceiver.scheduleRotationTask(scheduleRebreakRotationTask, 1);
      }

      return delayElapsed;
   }

   public boolean isBreakDelayActive() {
      if (this.noBreakDelaySetting.getValue()) {
         return false;
      }

      ElapsedTimer timer = this.breakDelayTimer;
      long delayMillis = 250L;
      if (this.smartDelaySetting.getValue()) {
         ServerStateManager serverState = ClientContext.serverStateManager;
         // One-way latency plus the server's tick backlog: the next START must
         // not overtake the STOP the server is still working through.
         delayMillis += (long)Math.ceil(serverState.getLatencyMillis() * 0.5D);
         float tickRateScale = serverState.getTickRateScale();
         if (tickRateScale > 0.0F) {
            delayMillis = (long)(delayMillis / tickRateScale);
         }
      }
      return !timer.hasElapsed(delayMillis);
   }

   boolean isAlternativeAllowed() {
      if (RotationManager.is2b2tMode()) {
         MultiTaskModule multiTask = multiTaskModule;

         if (!multiTask.isItemUseRestricted()) {
            MultiTaskModule recentMultiTask = multiTaskModule;

            if (!recentMultiTask.isItemUseActiveOrRecent(150L)) {
               return false;
            }
         }
      }

      return this.alternativeSetting.getValue();
   }

   public float getRenderProgress() {
      float damage = (this.damageSetting.getValue()).floatValue();
      if (damage <= 0.0F) {
         return 1.0F;
      }
      return Mth.clamp(this.getMiningProgress() / damage, 0.0F, 1.0F);
   }

   public static void reset(SpeedMineModule owner) {
      // Abort the active server-side attempt before clearing the local progress.
      // When the block is also the primed double-mine target, keep its delayed
      // destroy alive: the server finishes it while the primary mines the next block.
      if (owner.miningPos != null) {
         boolean keepPrimedTarget = owner.extraBreakTarget != null
            && owner.extraBreakTarget.getPosition().equals(owner.miningPos);
         if (!owner.isWorldUnavailable() && !keepPrimedTarget) {
            Action abortAction = Action.ABORT_DESTROY_BLOCK;
            BlockPos abortPosition = owner.miningPos;
            BlockPos facePosition = owner.miningPos;

            Direction direction = selectDestroyFace(facePosition);
            PacketSender.sendPlayerAction(abortAction, abortPosition, direction);
            SwingAction swingAction = SwingAction.MINING;
            InteractionHand hand = InteractionHand.MAIN_HAND;
            ClientContext.swingManager.swingPacket(hand, swingAction);
            ((BlockBreakingState)ClientAccess.mc().gameMode).setBreakingBlock(false);
            ((BlockBreakingState)ClientAccess.mc().gameMode).setBreakingProgress(0.0F);
         }

      }
      owner.miningPos = null;
      owner.silentSwapProgress = owner.miningProgress = 0.0F;
      owner.bestToolSlot = -1;
      owner.pendingBreakPositions.clear();
      // The extra break is a second block the server is still finishing; it
      // must outlive the primary target, which is reset on every retarget.
      owner.waitingForRebreak = false;

      owner.retargetTimer.reset();
      owner.rebreakTracker.reset();
      if (owner.hazMode != null) {
         owner.hazMode.reset();
      }
   }

   @Override
   public String getInfo() {
      BlockPos miningPosition = this.miningPos;

      if (!WorldUtils.canMineBlock(miningPosition)) {
         return null;
      }

      Object[] arguments = new Object[1];

      float progress = this.getRenderProgress();
      arguments[0] = progress;
      return "%.2f".formatted(arguments);
   }

   @Override
   public void onEnable() {
      reset(this);
      this.clearExtraBreakTarget();
      this.clearBorrowedHelmetState();
      this.aquaHelmetRetryTimer.clear();
      this.airMineGroundClaimSent = false;
      this.lastMiningPos = null;
      // Swap bookkeeping belongs to one mining session: a stale previous slot
      // would be "restored" after the next break even though the player has
      // since changed the hotbar.
      this.previousSelectedSlot = -1;
      this.crystalAttackPending = false;
      swapPending.set(false);
      // The scheduled task that clears this flag is dropped on disconnect.
      restartPending.set(false);

      this.renderQueue.clear();
   }

   @Override
   public void onDisable() {
      if (this.aquaHelmetBorrowed) {
         this.aquaHelmetRetryTimer.clear();
         this.restoreBorrowedHelmet(ClientAccess.mc().player, true);
      }
      // Other modules read getMiningPos()/getRebreakPos(); leaving them set
      // after a disable made them treat a stale block as actively mined.
      reset(this);
      this.lastMiningPos = null;
      this.clearExtraBreakTarget();
      this.pendingBreakPositions.clear();
      this.renderQueue.clear();
      this.previousSelectedSlot = -1;
      this.crystalAttackPending = false;
      swapPending.set(false);
      restartPending.set(false);
      this.waitingForRebreak = false;
   }

   private static Direction selectDestroyFace(BlockPos blockPos) {
      List directions = BlockInteractionUtils.getStrictDirections(blockPos);
      return !directions.isEmpty() ? (Direction)directions.get(0) : Direction.UP;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.updateAirMineHelmet();
      if (this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ) {
         this.hazMode.tick();
         return;
      }
      float progressScale = this.getProgressScale();

      this.getExtraBreakTracker().pruneExpired();

      this.renderQueue.snapshotProgress();
      this.updateExtraBreakProgress(progressScale);
      this.updateMiningProgress(progressScale);
   }

   private void updateExtraBreakProgress(float progressScale) {
      if (this.extraBreakTarget == null) {
         return;
      }
      BlockPos extraPosition = this.extraBreakTarget.getPosition();
      ClientLevel extraLevel = ClientAccess.mc().level;
      LocalPlayer extraPlayer = ClientAccess.mc().player;
      if (extraLevel == null || extraPlayer == null
         || !this.isDoubleMiningActive()
         || extraLevel.isEmptyBlock(extraPosition)
         || !this.isBlockAllowed(extraPosition)
         || !this.isInMiningRange(extraPosition)) {
         this.clearExtraBreakTarget();
         return;
      }

      this.extraBreakTicks++;
      BlockState extraState = extraLevel.getBlockState(extraPosition);
      // Mirror the server's delayed-destroy estimate. It does not sum per-tick
      // deltas: every tick it recomputes progress * (ticks since START + 1)
      // with the item actually held. Estimate with the best tool, because the
      // finish swaps to it for the stop packet only.
      ItemStack extraTool = extraPlayer.getMainHandItem();
      if (this.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.NONE) {
         int extraToolSlot = InventoryUtils.findBestToolSlot(extraPosition, false);
         if (extraToolSlot != -1) {
            extraTool = extraPlayer.getInventory().getItem(extraToolSlot);
         }
      }
      double extraDelta = WorldUtils.getBreakProgress(
            extraTool, extraState, this.effectiveOnGround(extraPlayer.onGround()))
         * progressScale;
      float extraProgress = Mth.clamp(
         (float)(extraDelta * (this.extraBreakTicks + 1)), 0.0F, 1.0F);
      this.extraBreakTarget.setProgress(extraProgress);
      if (!extraPosition.equals(this.miningPos)) {
         float extraDamageThreshold = this.damageSetting.getValue();
         float extraRenderProgress = extraDamageThreshold > 0.0F
            ? extraProgress / extraDamageThreshold : 1.0F;
         this.renderQueue.setProgress(extraPosition, extraRenderProgress);
      }

      if (extraProgress > this.extraBreakLastProgress) {
         this.extraBreakLastProgress = extraProgress;
         this.extraBreakStallTicks = 0;
      } else if (++this.extraBreakStallTicks > EXTRA_BREAK_STALL_LIMIT_TICKS) {
         this.clearExtraBreakTarget();
      }
   }

   private void clearExtraBreakTarget() {
      this.extraBreakTarget = null;
      this.extraBreakTicks = 0;
      this.extraBreakStallTicks = 0;
      this.extraBreakLastProgress = 0.0F;
      this.extraBreakFinished = false;
      this.extraBreakTimer.reset();
   }

   private void finishExtraBreak() {
      BlockPos extraPosition = this.extraBreakTarget.getPosition();
      if (!WorldUtils.canMineBlock(extraPosition)) {
         this.clearExtraBreakTarget();
         return;
      }
      Direction extraFace = selectDestroyFace(extraPosition);
      this.extraBreakFinished = true;
      // The server recomputes the delayed-destroy progress with the held item
      // on the stop packet, so put the best tool in hand only for that packet.
      int heldSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      int extraToolSlot = -1;
      if (this.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.NONE) {
         extraToolSlot = InventoryUtils.findBestToolSlot(extraPosition, false);
      }
      boolean toolClicked = extraToolSlot != -1 && extraToolSlot != heldSlot;
      boolean silentSwap = toolClicked
         && this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT
         && this.isAlternativeAllowed();
      boolean normalSwap = toolClicked && !silentSwap;
      if (silentSwap) {
         InventoryUtils.swapIntoSelectedSlot(extraToolSlot);
      } else if (normalSwap) {
         InventoryUtils.selectHotbarSlotForPlacement(extraToolSlot);
      }
      ClientContext.swingManager.swing(InteractionHand.MAIN_HAND, SwingAction.MINING, true);
      // The STOP is a shortcut: the server would finish the block on its own,
      // and it only lands when this block is still the active destroy target.
      PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, extraPosition, extraFace);
      this.recordBreakAttempt(extraPosition);
      this.playBreakEffects(extraPosition);
      ClientContext.worldStateManager.markExtraBreak(extraPosition);
      autoMineModule.miningTracker.rememberPosition(extraPosition);
      if (silentSwap) {
         // The swap-back click goes right after the stop packet, in order.
         InventoryUtils.swapIntoSelectedSlot(extraToolSlot);
      } else if (normalSwap) {
         int restoreSlot = heldSlot;
         Runnable restoreTask = () -> InventoryUtils.selectHotbarSlotForPlacement(restoreSlot);
         ClientContext.taskScheduler.scheduleRotationTask(restoreTask, 1);
      }
   }

   private void updateMiningProgress(float progressScale) {
      if (this.lastMiningPos != null) {
         BlockPos lastPosition = this.lastMiningPos;
         if ((ClientAccess.mc().level.getBlockState(lastPosition).getBlock() instanceof ShulkerBoxBlock)) {
            WorldStateManager worldState = ClientContext.worldStateManager;
            BlockPos placedPosition = this.lastMiningPos;

            if ((worldState.hasKnownPlacement(placedPosition))) {
               this.lastMiningPos = null;
            }
         }
      }

      AtomicBoolean pendingRestart = restartPending;
      if (!(pendingRestart.get())) {
         if (this.miningPos == null) {
            if (this.lastMiningPos != null) {
               LocalPlayer player = ClientAccess.mc().player;
               if (!(player.isCreative())) {
                  BlockPos rebreakPosition = this.lastMiningPos;

                  if ((WorldUtils.canMineBlock(rebreakPosition))) {
                     if ((this.rebreakSetting.getValue()).isFast()) {
                        this.miningPos = this.lastMiningPos;
                     }
                  }
               }
            }
         } else {
            BlockPos currentPosition = this.miningPos;

            if (!(WorldUtils.canMineBlock(currentPosition))) {
               if ((this.rebreakSetting.getValue()).isInstant()) {
                  BlockPos airPosition = this.miningPos;
                  if ((WorldUtils.isAir(airPosition))) {
                     if (this.airSetting.getValue()) {
                        SpeedMineRenderQueue airRenderQueue = this.renderQueue;
                        BlockPos airRenderPosition = this.miningPos;
                        float airProgress = this.miningProgress;
                        Float airDamageThreshold = this.damageSetting.getValue();
                        float airRenderProgress = airDamageThreshold > 0.0F ? airProgress / airDamageThreshold : 1.0F;
                        airRenderQueue.setProgress(airRenderPosition, airRenderProgress);
                     }
                  }
               }

               if ((this.rebreakSetting.getValue()).isFast()) {
                  ArrayDeque<Boolean> pendingPositions = this.pendingBreakPositions;
                  boolean queuedOnGround = this.effectiveOnGround(ClientAccess.mc().player.onGround());
                  Boolean queuedGroundState = queuedOnGround;
                  pendingPositions.add(queuedGroundState);

                  if (this.pendingBreakPositions.size() > (200)) {
                     this.pendingBreakPositions.removeFirst();
                  }
               }
            } else {
               BlockPos miningPosition = this.miningPos;
               BlockState miningState = ClientAccess.mc().level.getBlockState(miningPosition);
               Inventory inventory = ClientAccess.mc().player.getInventory();

               int toolSlot = this.getMiningToolSlot();
               ItemStack toolStack = inventory.getItem(toolSlot);
               ItemStack unenchantedStack = new ItemStack(toolStack.getItem());

               int selectedToolSlot = this.getMiningToolSlot();
               Inventory selectionInventory = ClientAccess.mc().player.getInventory();
               if (selectedToolSlot != selectionInventory.getSelectedSlot()) {
                  if (this.value121Setting.getValue() == SpeedMineValue121Choice.SLOW) {
                     toolStack = unenchantedStack;
                  }
               }

               // Fast rebreak accumulates ticks while the old block is absent and replays them on return.
               boolean processedQueuedProgress = false;
               if ((this.rebreakSetting.getValue()).isFast()) {
                  while (true) {
                     if ((this.pendingBreakPositions.isEmpty())) {
                        break;
                     }

                     boolean queuedOnGround = this.pendingBreakPositions.poll();
                     this.miningProgress = this.miningProgress
                        + (float)(
                           WorldUtils.getBreakProgress(
                                 toolStack, miningState, queuedOnGround
                              )
                              * progressScale
                        );
                     processedQueuedProgress = true;
                     SpeedMineRenderQueue queuedRenderQueue = this.renderQueue;
                     BlockPos queuedPosition = this.miningPos;
                     float queuedProgress = this.miningProgress;
                     Float queuedDamageThreshold = this.damageSetting.getValue();
                     float queuedRenderProgress = queuedProgress / queuedDamageThreshold;
                     queuedRenderQueue.setProgressTwice(queuedPosition, queuedRenderProgress);
                  }
               }

               if (processedQueuedProgress) {
                  Block obsidian = Blocks.OBSIDIAN;
                  if ((miningState.is(obsidian))) {
                     float obsidianProgress = this.miningProgress;

                     float maximumObsidianProgress = 0.99F;
                     this.miningProgress = Mth.clamp(
                        obsidianProgress, 0.0F, maximumObsidianProgress
                     );
                     SpeedMineRenderQueue obsidianRenderQueue = this.renderQueue;
                     BlockPos obsidianPosition = this.miningPos;
                     float clampedObsidianProgress = this.miningProgress;
                     Float obsidianDamageThreshold = this.damageSetting.getValue();
                     float obsidianRenderProgress = clampedObsidianProgress / obsidianDamageThreshold;
                     obsidianRenderQueue.setProgressTwice(obsidianPosition, obsidianRenderProgress);
                     return;
                  }
               }

               // Track the unenchanted tool separately for the delayed silent-swap decision.
               float previousSilentProgress = this.silentSwapProgress;
               boolean silentOnGround = this.effectiveOnGround(ClientAccess.mc().player.onGround());
               this.silentSwapProgress = previousSilentProgress
                  + (float)(
                     WorldUtils.getBreakProgress(
                           unenchantedStack, miningState, silentOnGround
                        )
                        * progressScale
                  );
               float previousMiningProgress = this.miningProgress;
               boolean miningOnGround = this.effectiveOnGround(ClientAccess.mc().player.onGround());
               this.miningProgress = previousMiningProgress
                  + (float)(
                     WorldUtils.getBreakProgress(
                           toolStack, miningState, miningOnGround
                        )
                        * progressScale
                  );
               SpeedMineRenderQueue miningRenderQueue = this.renderQueue;
               BlockPos renderPosition = this.miningPos;
               float renderProgress = this.miningProgress;
               Float renderDamageThreshold = this.damageSetting.getValue();
               float renderFraction = renderProgress / renderDamageThreshold;
               miningRenderQueue.setProgress(renderPosition, renderFraction);
            }
         }
      }
   }

   private boolean canReplaceExtraBreakTarget(ExtraBreakTarget candidate, BlockPos blockPos) {
      ElapsedTimer timer = this.extraBreakTimer;

      if (!timer.hasElapsed(200L)) {
         return false;
      }

      if (candidate == null) {
         return true;
      }

      boolean samePosition = candidate.getPosition().equals(blockPos);

      BlockPos candidatePosition = candidate.getPosition();
      boolean invalidCandidate = !this.isBlockAllowed(candidatePosition);
      if (!samePosition && !invalidCandidate) {
         AtomicBoolean pendingSwap = swapPending;
         if (!pendingSwap.get()) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      reset(this);
      this.lastMiningPos = null;
      this.clearExtraBreakTarget();
      this.clearBorrowedHelmetState();
      // TaskScheduler drops the queued restart task on disconnect, so the
      // pending flag would otherwise stay set and block mining next session.
      restartPending.set(false);
      // Same for the delayed-break task that owns swapPending.
      swapPending.set(false);
   }

   @EventHandler(priority = -100)
   private void onPacketSend(PacketEvent.Send event) {
      if (!this.hasAirMineTarget()) {
         return;
      }
      if (event.getPacket() instanceof ServerboundMovePlayerPacket movement && !movement.isOnGround()) {
         ((ServerboundMovePlayerPacketAccessor) movement).setOnGround(true);
      }
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundRespawnPacket) {
         // PacketEvent.Receive is posted on the Netty thread. reset() sends a
         // packet and mutates MultiPlayerGameMode fields, the timers and the
         // target state, all of which belong to the client thread; defer it
         // like Blocker's block-update handling does.
         ClientAccess.mc().execute(() -> {
            reset(this);
            this.lastMiningPos = null;
            this.clearExtraBreakTarget();
         });
      }

      this.rebreakTracker.handleBlockUpdates(event);
   }

   public boolean hasCrystalDelayElapsed(long delayMillis) {
      return this.crystalDelayTimer.hasElapsed(delayMillis);
   }

   @EventHandler(priority = 100)
   private void onSelectedSlotChange(SelectedSlotChangeEvent event) {
      if (this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ) {
         this.hazMode.onSelectedSlotChange();
         return;
      }
      Boolean alternativeEnabled = this.alternativeSetting.getValue();
      if (!alternativeEnabled) {
         return;
      }
      if (this.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.SILENT) {
         return;
      }
      Boolean resetEnabled = this.swapResetSetting.getValue();
      if (!resetEnabled) {
         return;
      }
      // A selected-slot change restarts the attempt after rotation scheduling has caught up.
      restartPending.set(true);
      BlockPos currentPosition = this.miningPos;

      if (WorldUtils.canMineBlock(currentPosition)) {
         BlockPos renderPosition = this.miningPos;
         this.renderQueue.setProgressTwice(renderPosition, 0.0F);
      }

      this.silentSwapProgress = 0.0F;
      this.miningProgress = 0.0F;
      TaskScheduler scheduleStartDestroyRotationReceiver = ClientContext.taskScheduler;
      Runnable scheduleStartDestroyRotationTask = () -> {
            restartPending.set(false);
            BlockPos targetPosition = this.miningPos;
            if (targetPosition != null) {
               SwingAction swingAction = SwingAction.MINING;
               InteractionHand hand = InteractionHand.MAIN_HAND;
               ClientContext.swingManager.swing(hand, swingAction);

               if (WorldUtils.canMineBlock(targetPosition)) {
                  automatedMiningStart = true;
                  try {
                     reset(this);

                     MultiPlayerGameModeStartDestroyBlockEvent startEvent = new MultiPlayerGameModeStartDestroyBlockEvent(
                        targetPosition,
                        selectDestroyFace(targetPosition)
                     );
                     this.onMultiPlayerGameModeStartDestroyBlockEvent(startEvent);
                  } finally {
                     // A throw inside the handler must not leave the flag set:
                     // it bypasses the start-destroy retry guard forever.
                     automatedMiningStart = false;
                  }
               } else {
                  if ((this.rebreakSetting.getValue()).isFast()) {
                     Action startAction = Action.START_DESTROY_BLOCK;

                     Direction direction = selectDestroyFace(targetPosition);
                     PacketSender.sendPlayerAction(
                        startAction, targetPosition, direction
                     );
                     this.pendingBreakPositions.clear();
                  }
               }
            }
         };
      scheduleStartDestroyRotationReceiver.scheduleRotationTask(scheduleStartDestroyRotationTask, 1);
      return;

   }

   @EventHandler
   private void onClientLevelAddEntityEvent(ClientLevelAddEntityEvent event) {
      if (this.miningPos != null) {
         if ((this.rebreakSetting.getValue()).isInstant()) {
            if (!(event.getEntity() instanceof ItemEntity)) {
               return;
            }

            AABB miningBounds = new AABB(this.miningPos);
            Vec3 entityPosition = event.getEntity().position();
            if (miningBounds.contains(entityPosition)) {
               if (this.asyncSetting.getValue()) {
                  this.crystalDelayTimer.reset();
               }

               if (this.alternativeSetting.getValue()) {
                  this.itemSpawnTimer.clear();
               }
            }

            return;
         }
      }
   }

   @EventHandler
   private void onRenderWorld(WorldRenderEvent.Main event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.renderSetting.getValue()) {
         if (ClientAccess.mc().player.gameMode() == GameType.SURVIVAL) {
            this.renderQueue.render(event);
         }
      }
   }

   @EventHandler(priority = -100)
   private void onMultiPlayerGameModeStartDestroyBlockEvent(
      MultiPlayerGameModeStartDestroyBlockEvent event
   ) {
      BlockPos requestedPosition = event.getPos();
      if (event.isCancelled()) {
         return;
      }
      if (this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ) {
         this.hazMode.handleStartDestroy(event);
         return;
      }
      if (!this.isBlockAllowed(requestedPosition)) {
         this.lastMiningPos = null;

         reset(this);

         if (!WorldUtils.canMineBlock(requestedPosition)) {
            event.cancel();
         }
      } else {
         LocalPlayer spectatorCheckPlayer = ClientAccess.mc().player;
         if (!spectatorCheckPlayer.isSpectator()) {
            LocalPlayer creativeCheckPlayer = ClientAccess.mc().player;
            if (!creativeCheckPlayer.isCreative()) {
               event.cancel();
               ElapsedTimer timer = this.startDestroyRetryTimer;

               if (!timer.hasElapsed(100L)
                  && !automatedMiningStart) {
                  if (requestedPosition.equals(this.miningPos)) {
                     timer = this.startDestroyRetryTimer;

                     timer.reset();
                  }

                  return;
               }

               if (this.isDoubleMiningActive()) {
                  if (this.sneakExtendSetting.getValue()) {
                     KeyMapping sneakKey = ClientAccess.mc().options.keyShift;
                     if (KeyUtils.isPhysicallyDown(sneakKey)) {
                        ExtraBreakTarget currentExtraTarget = this.extraBreakTarget;
                        if (!this.canReplaceExtraBreakTarget(currentExtraTarget, requestedPosition)) {
                           return;
                        }

                        if (this.extraBreakTarget == null) {
                           float[] rotations = RotationManager.getRotationsToBlock(
                              requestedPosition);
                           float yaw = rotations[0];
                           float pitch = rotations[1];
                           Vec3 blockCenter = requestedPosition.getCenter();
                           Vec3 lookDirection = Vec3.directionFromRotation(pitch, yaw);
                           Position containingPosition = blockCenter.add(lookDirection);

                           BlockPos extendedPosition = BlockPos.containing(containingPosition);
                           if (this.isBlockAllowed(extendedPosition)) {
                              requestedPosition = extendedPosition;
                           }
                        }
                     }
                  }
               }

               if (!WorldUtils.canMineBlock(requestedPosition)
                  && !automatedMiningStart) {
                  return;
               }

                               if (this.isDoubleMiningActive() && this.extraBreakTarget != null) {
                  ExtraBreakTarget existingExtraTarget = this.extraBreakTarget;

                  if (requestedPosition.equals(existingExtraTarget.getPosition())) {
                     return;
                  }
               }

               if (this.isBreakDelayActive()) {
                  BlockPos currentTarget = this.miningPos;

                  if (!WorldUtils.canMineBlock(currentTarget)) {
                     reset(this);
                  }

                  return;
               }
               if (!this.isInMiningRange(requestedPosition)) {
                  return;
               }

               timer = this.startDestroyRetryTimer;

               timer.reset();
               boolean changedTarget = false;
               if (this.miningPos != null
                  && !this.miningPos.equals(requestedPosition)) {
                  SpeedMineRenderQueue oldRenderQueue = this.renderQueue;
                  BlockPos oldTarget = this.miningPos;
                  // A primed double-mine target keeps its render entry when it
                  // becomes the second block.
                  if (this.extraBreakTarget == null
                     || !this.extraBreakTarget.getPosition().equals(oldTarget)) {
                     oldRenderQueue.remove(oldTarget);
                  }

                  reset(this);
                  changedTarget = true;
               }

               if (!changedTarget
                  && this.miningPos != null
                  && this.miningPos.equals(requestedPosition)) {
                  timer = this.retargetTimer;

                  if (timer.hasElapsed(100L)) {
                     SpeedMineRenderQueue retargetRenderQueue = this.renderQueue;
                     BlockPos retargetPosition = this.miningPos;
                     retargetRenderQueue.remove(retargetPosition);
                     this.lastMiningPos = null;

                     reset(this);
                  }

                  return;
               }

               if (this.alternativeSetting.getValue()) {
                  if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
                     if (this.swapResetSetting.getValue()) {
                        if (this.crystalAttackPending) {
                           this.crystalAttackPending = false;

                           reset(this);
                           return;
                        }

                        if (autoExpModule.isToggled()) {
                           if (autoExpModule.modeSetting.getValue() == AutoExpModule.ModeChoice.SILENT
                              && !autoExpModule.stopped
                              )
                            {
                              reset(this);
                              return;
                           }
                        }
                     }
                  }
               }

               if (!automatedMiningStart) {
                  autoMineModule.setMiningActive(true);
               }

               this.miningPos = this.lastMiningPos = requestedPosition;
               BlockPos facePosition = this.miningPos;

               Direction destroyFace = selectDestroyFace(facePosition);
               SwingAction miningSwing = SwingAction.MINING;
               InteractionHand miningHand = InteractionHand.MAIN_HAND;
               ClientContext.swingManager.swing(miningHand, miningSwing);
               BlockPos instantBreakPosition = this.miningPos;

               SpeedMineModule.InstantBreakResult instantBreak = this.evaluateInstantBreak(instantBreakPosition);
               int toolSlot = instantBreak.toolSlot();
               int selectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
               BlockPos hardnessPosition = this.miningPos;

               float hardness = WorldUtils.getHardness(hardnessPosition);
               if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NORMAL) {
                  BlockPos toolSearchPosition = this.miningPos;

                  toolSlot = InventoryUtils.findBestToolSlot(
                     toolSearchPosition, false);
                  if (toolSlot != selectedSlot) {
                     if (this.swapBackSetting.getValue()) {
                        this.previousSelectedSlot = selectedSlot;
                     }
                  }
               }

               if (instantBreak.canInstantBreak()) {
                  if (this.isAlternativeAllowed()
                     && this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
                     InventoryUtils.swapIntoSelectedSlot(toolSlot);
                  } else if (selectedSlot != instantBreak.toolSlot()) {
                     InventoryUtils.selectHotbarSlotForPlacement(toolSlot);
                  }
               }

               // Priming an extra break: START then an early STOP hands the
               // block to the server's delayed destroy, which finishes it
               // while the primary target moves on to another block. Only one
               // delayed destroy exists per player, so never prime a second.
               boolean primedExtraBreak = false;
               if (this.isDoubleMiningActive()
                  && !instantBreak.breaksInOneTick()
                  && this.extraBreakTarget == null) {
                  BlockPos extraStartPosition = this.miningPos;
                  PacketSender.sendPlayerAction(Action.START_DESTROY_BLOCK, extraStartPosition, destroyFace);
                  this.sendGrimStartPacket(extraStartPosition, destroyFace);
                  PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, extraStartPosition, destroyFace);
                  timer = this.breakDelayTimer;
                  timer.reset();
                  this.extraBreakTarget = new ExtraBreakTarget(this.miningPos);
                  this.extraBreakTicks = 0;
                  this.extraBreakStallTicks = 0;
                  this.extraBreakLastProgress = 0.0F;
                  this.extraBreakFinished = false;
                  primedExtraBreak = true;
               }
               if (!primedExtraBreak) {
                  BlockPos startPosition = this.miningPos;
                  PacketSender.sendPlayerAction(Action.START_DESTROY_BLOCK, startPosition, destroyFace);
                  this.sendGrimStartPacket(startPosition, destroyFace);
                  if (instantBreak.canInstantBreak() && !instantBreak.breaksInOneTick()) {
                     BlockPos stopPosition = this.miningPos;
                     PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, stopPosition, destroyFace);
                     timer = this.breakDelayTimer;
                     timer.reset();
                  }
               }

               if (instantBreak.canInstantBreak() && toolSlot != -1) {
                  if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
                     // Mirror the swap-in above: it only ran when the alternative
                     // swap is allowed, so the swap-back must use the same test.
                     if (this.isAlternativeAllowed()) {
                        InventoryUtils.swapIntoSelectedSlot(toolSlot);
                     } else if (selectedSlot != toolSlot) {
                        InventoryUtils.selectHotbarSlotForPlacement(selectedSlot);
                     }
                  }

                  WorldStateManager worldState = ClientContext.worldStateManager;
                  BlockPos predictedPosition = this.miningPos;

                  worldState.destroyBlockPredicted(predictedPosition);
                  BlockPos attemptPosition = this.miningPos;
                  this.recordBreakAttempt(attemptPosition);
                  this.startDestroyRetryTimer.clear();
                  if (this.extraBreakTarget != null
                     && this.extraBreakTarget.getPosition().equals(this.miningPos)) {
                     this.clearExtraBreakTarget();
                  }
                  if ((this.rebreakSetting.getValue()).isInstant() && hardness == 0.0F) {
                     this.waitingForRebreak = true;
                  }

                  if ((this.rebreakSetting.getValue()).isNone()) {
                     this.miningPos = null;
                  }
               }

               timer = this.retargetTimer;

               timer.reset();
               return;
            }
         }
      }

   }

   @EventHandler(priority = 100)
   private void onMiningTick(RotationRequestEvent event) {
      if (this.mineModeSetting.getValue() == SpeedMineModeChoice.HAZ) {
         return;
      }
      if ((this.waitingForRebreak)) {
         BlockPos rebreakPosition = this.miningPos;

         if ((WorldUtils.canMineBlock(rebreakPosition))) {
            rebreakPosition = this.miningPos;

            if (WorldUtils.getHardness(rebreakPosition) > 0.0F) {
               this.waitingForRebreak = false;
               this.miningProgress = 0.0F;
            }
         }
      }

      BlockPos currentMiningPosition = this.miningPos;

      if ((WorldUtils.canMineBlock(currentMiningPosition))) {
         BlockPos toolSearchPosition = this.miningPos;
         boolean allowInventoryTools = this.isAlternativeAllowed();
         this.bestToolSlot = InventoryUtils.findBestToolSlot(
            toolSearchPosition, allowInventoryTools);
      } else {
         if ((this.rebreakSetting.getValue()).isNone()) {
            reset(this);
         }
      }

      int toolSlot = this.bestToolSlot;
      if (swapPending.get()) {
         return;
      }
      if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NONE) {
         ItemStack heldStack = ClientAccess.mc().player.getMainHandItem();

         if (!(ItemSaverModule.isSafeToUse(heldStack))) {
            if ((itemSaverModule.isToggled())) {
               return;
            }
         }
      }

      // The extra break runs in the background: the server owns its progress,
      // so only react once the estimate says it is done and the primary target
      // has moved on. The block update clears the target afterwards.
      if (this.extraBreakTarget != null
         && !this.extraBreakFinished
         && !this.extraBreakTarget.getPosition().equals(this.miningPos)
         && this.extraBreakTarget.getClampedProgress() >= 1.0F) {
         this.finishExtraBreak();
      }

      boolean lastBreakWasShulker = this.extraBreakTracker.getLastBlock() instanceof ShulkerBoxBlock;

      boolean blockedByContainer = RotationManager.is2b2tMode()
         && ClientAccess.mc().screen instanceof AbstractContainerScreen;
      currentMiningPosition = this.miningPos;

      boolean canContinueMining = WorldUtils.canMineBlock(currentMiningPosition);
      if (((this.asyncSetting.getValue())) && !blockedByContainer && !lastBreakWasShulker) {
         canContinueMining = true;
      }

      if (this.miningPos == null) {
         canContinueMining = false;
      }

      currentMiningPosition = this.miningPos;

      if (!(WorldUtils.canMineBlock(currentMiningPosition))) {
         BlockPos aboveCheckPosition = this.getMiningPos();

         if ((this.isPlayerAboveBlock(aboveCheckPosition))) {
            canContinueMining = false;
         }
      }

      // Normal auto-swap keeps the chosen tool until mining can no longer continue.
      if (this.previousSelectedSlot != -1 && !canContinueMining) {
         if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NORMAL) {
            if (this.swapBackSetting.getValue()) {
               int previousSlot = this.previousSelectedSlot;

               InventoryUtils.selectHotbarSlotForPlacement(previousSlot);
               this.previousSelectedSlot = -1;
               return;
            }
         }
      }

      if (!(this.restartForRebreak())) {
         if (this.miningPos != null) {
            AnchorAuraModule anchorAura = anchorAuraModule;
            BlockPos anchorPosition = this.miningPos;

            if ((anchorAura.isManagedAnchor(anchorPosition))) {
               return;
            }
         }

         LocalPlayer spectatorCheckPlayer = ClientAccess.mc().player;
         if (!(spectatorCheckPlayer.isSpectator())) {
            LocalPlayer creativeCheckPlayer = ClientAccess.mc().player;
            if (!(creativeCheckPlayer.isCreative()) && canContinueMining) {
               boolean rotate = true;
               if ((this.limitSetting.getValue()) != 1.0F) {
                  float progress = this.getMiningProgress();
                  Float damage = this.damageSetting.getValue();
                  float fraction = progress / damage;
                  Float limit = this.limitSetting.getValue();
                  if (!(fraction >= limit)) {
                     rotate = false;
                  } else if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NONE) {
                     if (this.holdingBestSetting.getValue()) {
                        Inventory inventory = ClientAccess.mc().player.getInventory();
                        if (toolSlot != inventory.getSelectedSlot()) {
                           rotate = false;
                        }
                     }
                  }
               }
               if (rotate) {
                  BlockPos rotationTarget = this.miningPos;
                  this.rotateToBlock(rotationTarget);
               }

               float progress = this.getMiningProgress();
               Float damageThreshold = this.damageSetting.getValue();
               if (progress < damageThreshold) {
                  return;
               }

               boolean alternativeAllowed = this.isAlternativeAllowed();
               float instantDelay = this.instantDelaySetting.getValue();
               if (alternativeAllowed) {
                  if ((RotationManager.is2b2tMode())) {
                     float minimumInstantDelay = 0.1F;
                     float configuredInstantDelay = instantDelay;
                     instantDelay = Math.max(configuredInstantDelay, minimumInstantDelay);
                  }
               }

               if ((this.rebreakSetting.getValue()).isInstant()) {
                  double instantDelaySeconds = instantDelay;
                  TimeUnit instantDelayUnit = TimeUnit.SECONDS;
                  ElapsedTimer instantDelayTimer = this.breakDelayTimer;
                  if (!(instantDelayTimer.hasElapsed(instantDelaySeconds, instantDelayUnit))) {
                     return;
                  }
               }

               if (!(this.isMainHandMultitask())
                  || alternativeAllowed) {
                  boolean holdingTool = toolSlot == InventoryUtils.getSelectedSlot();
                  if (((this.rebreakSetting.getValue()).isInstant())
                     && !holdingTool
                     && alternativeAllowed) {
                     ElapsedTimer itemSpawnDelay = this.itemSpawnTimer;

                     if (!(itemSpawnDelay.hasElapsed(150L))) {
                        return;
                     }
                  }

                  if (!(this.canBreakNearCrystal())) {
                     return;
                  }

                  int selectedSlot;
                  BlockState miningState;
                  Direction destroyFace;
                  boolean swappedTool = false;
                  {
                     selectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
                     BlockPos statePosition = this.miningPos;
                     miningState = ClientAccess.mc().level.getBlockState(statePosition);
                     BlockPos facePosition = this.miningPos;

                     destroyFace = selectDestroyFace(facePosition);
                     // On 2b2t the alternative silent swap replaces the main-hand
                     // item, which cancels an active eat/drink. Let the use finish.
                     if (alternativeAllowed
                        && this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT
                        && RotationManager.is2b2tMode()
                        && this.isMainHandConsuming()) {
                        return;
                     }
                     if (this.autoSwapModeSetting.getValue() != SpeedMineAutoSwapChoice.NONE && toolSlot != -1) {
                        if (ClientAccess.mc().player.getInventory().getSelectedSlot() != toolSlot) {
                           if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT && alternativeAllowed) {
                              InventoryUtils.swapIntoSelectedSlot(
                                 toolSlot);
                           } else {
                              this.previousSelectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();

                              InventoryUtils.selectHotbarSlotForPlacement(
                                 toolSlot);
                           }
                           swappedTool = true;
                        }
                     }

                     if (!swappedTool && selectedSlot != toolSlot) {
                        if ((this.rebreakSetting.getValue()).isInstant()) {
                           if (this.holdingBestSetting.getValue()) {
                              return;
                           }
                        }
                     }
                  }

                  {
                     this.breakDelayTimer.reset();

                     this.itemSpawnTimer.reset();
                     SwingAction finishSwingAction = SwingAction.MINING;
                     InteractionHand finishSwingHand = InteractionHand.MAIN_HAND;
                     ClientContext.swingManager.swingPacket(finishSwingHand, finishSwingAction);
                     currentMiningPosition = this.miningPos;

                     boolean recordAttempt = WorldUtils.canMineBlock(currentMiningPosition);
                     if (!recordAttempt) {
                        Boolean asyncEnabled = this.asyncSetting.getValue();
                        recordAttempt = asyncEnabled;
                     }

                     if (recordAttempt) {
                        BlockPos attemptedPosition = this.miningPos;
                        this.recordBreakAttempt(attemptedPosition);
                     }
                  }

                  currentMiningPosition = this.miningPos;

                  if ((WorldUtils.canMineBlock(currentMiningPosition))) {
                     if (this.sneakExtendSetting.getValue()) {
                        if ((ClientAccess.mc().player.isShiftKeyDown())) {
                           WorldStateManager predictedWorldState = ClientContext.worldStateManager;
                           BlockPos predictedPosition = this.miningPos;

                           predictedWorldState.destroyBlockPredicted(predictedPosition);
                        }
                     }
                  }

                  if (!(RotationManager.isMovementSyncEnabled())) {
                     SpeedMineRebreakChoice rebreakMode = this.rebreakSetting.getValue();
                     if (!(rebreakMode.isInstant())) {
                        double playerX = ClientAccess.mc().player.getX();
                        double playerY = ClientAccess.mc().player.getY();
                        double playerZ = ClientAccess.mc().player.getZ();
                        boolean packetOnGround = ClientAccess.mc().player.onGround();
                        PacketSender.sendPosition(
                           playerX, playerY, playerZ, packetOnGround
                        );
                     }
                  }

                  BlockPos brokenPosition = this.miningPos;
                  SpeedMineRebreakTracker tracker = this.rebreakTracker;
                  BlockPos trackedPosition = this.miningPos;

                  tracker.startTracking(trackedPosition);
                  if ((this.waitingForRebreak)) {
                     BlockPos restartPosition = this.miningPos;
                     Action restartAction = Action.START_DESTROY_BLOCK;
                     PacketSender.sendPlayerAction(
                        restartAction, restartPosition, destroyFace
                     );
                  }

                  if (!(miningState.isAir())) {
                     if ((this.stalledBreakTimer.hasElapsedAndReset(200L))) {
                        BlockPos effectPosition = this.miningPos;

                        this.playBreakEffects(effectPosition);
                     }
                  }

                  // Record the stop as unconfirmed until a block update arrives or the tracking window expires.
                  BlockPos stopPosition = this.miningPos;
                  Action stopAction = Action.STOP_DESTROY_BLOCK;
                  PacketSender.sendPlayerAction(stopAction, stopPosition, destroyFace);
                  WorldStateManager unconfirmedWorldState = ClientContext.worldStateManager;
                  BlockPos unconfirmedPosition = this.miningPos;

                  unconfirmedWorldState.markUnconfirmedBreak(unconfirmedPosition);
                  // The primary flow just handled this block; drop the extra
                  // slot only when it points at the same block.
                  if (this.extraBreakTarget != null
                     && this.extraBreakTarget.getPosition().equals(unconfirmedPosition)) {
                     this.clearExtraBreakTarget();
                  }
                  if ((this.rebreakSetting.getValue()).isFast()) {
                     BlockPos abortPosition = this.miningPos;
                     Action abortAction = Action.ABORT_DESTROY_BLOCK;
                     PacketSender.sendPlayerAction(
                        abortAction, abortPosition, destroyFace
                     );
                     BlockPos rebreakStopPosition = this.miningPos;
                     Action rebreakStopAction = Action.STOP_DESTROY_BLOCK;
                     PacketSender.sendPlayerAction(
                        rebreakStopAction, rebreakStopPosition, destroyFace
                     );
                     BlockPos rebreakStartPosition = this.miningPos;
                     Action rebreakStartAction = Action.START_DESTROY_BLOCK;
                     PacketSender.sendPlayerAction(
                        rebreakStartAction, rebreakStartPosition, destroyFace
                     );
                     this.miningPos = null;
                  }

                  // Silent swaps must be undone after the final stop, including the delayed 1.21 stop.
                  Setting<SpeedMineAutoSwapChoice> silentSwapSetting = this.autoSwapModeSetting;
                  if (silentSwapSetting.getValue() == SpeedMineAutoSwapChoice.SILENT && toolSlot != -1) {
                     boolean needsExtraTick = this.silentSwapProgress < 0.425F;

                     int slotToRestore = selectedSlot;
                     // The swap-in above only ran when the selected slot was not
                     // already the tool; restoring in the other case clicks the
                     // selected hotbar slot with its own swap button.
                     boolean toolWasSwapped = selectedSlot != toolSlot;

                     Runnable restoreSlotTask = () -> {
                        if (toolWasSwapped) {
                           if (alternativeAllowed && this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
                              InventoryUtils.swapIntoSelectedSlot(toolSlot);
                           } else if (slotToRestore != toolSlot || this.value121Setting.getValue() == SpeedMineValue121Choice.TICK) {
                              InventoryUtils.selectHotbarSlotForPlacement(slotToRestore);
                           }
                        }
                        autoCrystalModule.placementGate.set(false);
                     };
                     if (needsExtraTick && this.value121Setting.getValue() == SpeedMineValue121Choice.TICK
                        && WorldUtils.canMineBlock(brokenPosition)) {
                        swapPending.set(true);
                        TaskScheduler scheduler = ClientContext.taskScheduler;
                        Runnable delayedBreak = () -> {
                           PacketSender.sendPlayerAction(Action.STOP_DESTROY_BLOCK, brokenPosition, destroyFace);
                           WorldStateManager worldState = ClientContext.worldStateManager;
                           worldState.destroyBlockPredicted(brokenPosition);
                           swapPending.set(false);
                           restoreSlotTask.run();
                        };
                        scheduler.scheduleRotationTask(delayedBreak, 1);
                     } else {
                        restoreSlotTask.run();
                     }
                  }

                  boolean resetAfterBreak = true;
                  if ((this.rebreakSetting.getValue()).isInstant()) {
                     if (!(miningState.getBlock() instanceof ShulkerBoxBlock)) {
                        resetAfterBreak = false;
                     } else {
                        WorldStateManager worldState = ClientContext.worldStateManager;
                        BlockPos miningPosition = this.miningPos;
                        if (!worldState.hasKnownPlacement(miningPosition)) {
                           resetAfterBreak = false;
                        }
                     }
                  }
                  if (resetAfterBreak) {
                     reset(this);
                  }

                  if (this.rotateSetting.getValue()) {
                     if ((RotationManager.isSilentRotationMode())) {
                        if ((WorldUtils.canMineBlock(brokenPosition))) {
                           RotationManager rotationManager = ClientContext.rotationManager;
                           Vec3 blockCenter = brokenPosition.getCenter();

                           float[] rotations = RotationManager.getRotationsToPosition(
                              blockCenter);

                           rotationManager.requestRotation(rotations, 150);
                        }
                     }
                  }

                  return;
               }

               return;
            }
         }
      }

   }

   @EventHandler
   private void onLocalPlayerSendPositionEvent(LocalPlayerSendPositionEvent event) {
      if (event.getStage() == EventStage.Pre
         && this.miningPos != null) {
         BlockPos miningPosition = this.miningPos;
         if (!this.isInMiningRange(miningPosition)) {
            clearRebreakAndReset(this);
         }
      }
   }

   private void recordBreakAttempt(BlockPos blockPos) {
      if (WorldUtils.canMineBlock(blockPos)) {
         this.crystalDelayTimer.reset();
      }

      this.extraBreakTracker.trackBreak(blockPos);
   }

   private void sendGrimStartPacket(BlockPos blockPos, Direction direction) {
      if (this.grimSetting.getValue()) {
         Action startAction = Action.START_DESTROY_BLOCK;

         BlockPos offsetPosition = blockPos.above(1420);
         PacketSender.sendPlayerAction(startAction, offsetPosition, direction);
      }
   }

   public static void bindModules(ModuleRegistry moduleRegistry) {
      autoArmorModule = (AutoArmorModule)moduleRegistry.getModule(
         AutoArmorModule.class
      );
      autoExpModule = (AutoExpModule)moduleRegistry.getModule(
         AutoExpModule.class
      );
      autoCrystalModule = (AutoCrystalModule)moduleRegistry.getModule(
         AutoCrystalModule.class
      );
      autoMineModule = (AutoMineModule)moduleRegistry.getModule(
         AutoMineModule.class
      );
      noGlitchBlocksModule = (NoGlitchBlocksModule)moduleRegistry.getModule(
         NoGlitchBlocksModule.class
      );
      itemSaverModule = (ItemSaverModule)moduleRegistry.getModule(
         ItemSaverModule.class
      );
      logoutSpotsModule = (LogoutSpotsModule)moduleRegistry.getModule(
         LogoutSpotsModule.class
      );
      multiTaskModule = (MultiTaskModule)moduleRegistry.getModule(
         MultiTaskModule.class
      );
      anchorAuraModule = (AnchorAuraModule)moduleRegistry.getModule(
         AnchorAuraModule.class
      );
   }

   private SpeedMineModule.InstantBreakResult evaluateInstantBreak(BlockPos blockPos) {
      if (SpeedMineModule.noGlitchBlocksModule.isToggled()) {
         if (SpeedMineModule.noGlitchBlocksModule.breakSetting.getValue()) {
            return new SpeedMineModule.InstantBreakResult(false, -1, false);
         }
      }

      BlockPos miningPosition = this.miningPos;
      // selectHotbarSlotForPlacement only accepts 0-8; inventory slots may only
      // be reached through the silent swap path.
      boolean allowInventoryTools = this.isAlternativeAllowed()
         && this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT;

      int bestToolSlot = InventoryUtils.findBestToolSlot(miningPosition, allowInventoryTools);
      if (bestToolSlot < 0) {
         return new SpeedMineModule.InstantBreakResult(false, -1, false);
      }
      int selectedSlot = ClientAccess.mc().player.getInventory().getSelectedSlot();
      ItemStack tool = ClientAccess.mc().player.getInventory().getItem(bestToolSlot);
      BlockState state = ClientAccess.mc().level.getBlockState(blockPos);
      boolean onGround = this.effectiveOnGround(ClientAccess.mc().player.onGround());
      double breakProgress = WorldUtils.getBreakProgress(tool, state, onGround);
      boolean holdingBestTool = bestToolSlot == selectedSlot;
      if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NONE && !holdingBestTool) {
         return new SpeedMineModule.InstantBreakResult(false, -1, false);
      }

      if (this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT) {
         if (this.value121Setting.getValue() != SpeedMineValue121Choice.OFF && !holdingBestTool) {
            return new SpeedMineModule.InstantBreakResult(false, -1, false);
         }
      }

      Float damageThreshold = this.damageSetting.getValue();
      if (breakProgress < damageThreshold.floatValue()) {
         return new SpeedMineModule.InstantBreakResult(false, -1, false);
      } else {
         return new SpeedMineModule.InstantBreakResult(true, bestToolSlot, breakProgress >= 1.0D);
      }
   }

   public SpeedMineModule() {
      super("SpeedMine", "Mines blocks silently.", ModuleCategory.PLAYER, new String[0]);
      this.blocksSetting = this.add(new RegistrySetSetting<>("Blocks", BuiltInRegistries.BLOCK, Blocks.OBSIDIAN, Blocks.ENDER_CHEST));
      this.modeSetting = this.add(new EnumSetting<>("Mode", ListFilterMode.ANY));
      this.mineModeSetting = this.add(new EnumSetting<>("MineMode", SpeedMineModeChoice.NORMAL));
      this.airMineSetting = this.add(new BooleanSetting("AirMine", false));
      this.aquaHelmetSetting = this.add(new BooleanSetting("AquaHelmet", true).dependsOn(this.airMineSetting));
      this.hazThresholdSetting = this.add(new NumberSetting<>("HazThreshold", 0.7F, 0.1F, 1.0F, this::isHazMode));
      this.hazFudgeTicksSetting = this.add(new NumberSetting<>("HazFudgeTicks", 1, 0, 5, this::isHazMode));
      this.hazBreakDelaySetting = this.add(new NumberSetting<>("HazBreakDelay", 6, 0, 10, this::isHazMode));
      this.hazPauseOnEatSetting = this.add(new BooleanSetting("HazPauseOnEat", true, this::isHazMode));
      this.hazDecoySetting = this.add(new BooleanSetting("HazGrimDecoy", true, this::isHazMode));
      this.hazDoubleBreakSetting = this.add(new BooleanSetting("HazDoubleBreak", true, this::isHazMode));
      this.hazBreakAheadSetting = this.add(new BooleanSetting("HazBreakAhead", false, this::isHazMode));
      this.hazRebreakSetting = this.add(new BooleanSetting("HazRebreak", true, this::isHazMode));
      this.hazSwingSetting = this.add(new BooleanSetting("HazSwing", true, this::isHazMode));
      this.damageSetting = this.add(new NumberSetting<>("Damage", 1.0F, 0.6F, 1.0F));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 5.2F, 1.0F, 6.0F).withUnit("m"));
      this.grimSetting = this.add(new BooleanSetting("Grim", false));
      this.tpsSyncSetting = this.add(new BooleanSetting("TPSSync", true));
      this.noBreakDelaySetting = this.add(new BooleanSetting("NoBreakDelay", true));
      this.smartDelaySetting = this.add(new BooleanSetting("SmartDelay", true, ignored -> !this.noBreakDelaySetting.getValue()));
      this.extraBreakSetting = this.add(new BooleanSetting("ExtraBreak", false).markVisibilityDependency());
      this.doubleMineSetting = this.add(new BooleanSetting("DoubleMine", false).markVisibilityDependency());
      this.sneakExtendSetting = this.add(new BooleanSetting("SneakExtend", false).dependsOn(this.doubleMineSetting));
      this.rebreakEnabledSetting = this.add(new BooleanSetting("Rebreak", true).markAsGroup().markVisibilityDependency());
      this.rebreakSetting = this.add(new EnumSetting<>("Rebreak", SpeedMineRebreakChoice.NONE, this::isRebreakPageExpanded));
      this.asyncSetting = this.add(new BooleanSetting("Async", false, this::isInstantRebreak).dependsOn(this.rebreakEnabledSetting));
      this.instantDelaySetting = this.add(new NumberSetting<>("InstantDelay", 0.0F, 0.0F, 2.0F, this::isInstantRebreakPageExpanded).withUnit("s"));
      this.holdingBestSetting = this.add(new BooleanSetting("HoldingBest", false, this::isInstantRebreakPageExpanded));
      this.autoSwapSetting = this.add(new BooleanSetting("AutoSwap", true).markAsGroup().markVisibilityDependency());
      this.autoSwapModeSetting = this.add(new EnumSetting<>("AutoSwap", SpeedMineAutoSwapChoice.NONE, this::isAutoSwapPageExpanded));
      this.swapBackSetting = this.add(new BooleanSetting("SwapBack", false, this::isNormalSwap).dependsOn(this.autoSwapSetting));
      this.value121Setting = this.add(new EnumSetting<>("1.21", SpeedMineValue121Choice.OFF, this::isSilentSwapPageExpanded));
      this.alternativeSetting = this.add(new BooleanSetting("Alternative", false, this::isSilentSwapPageExpanded));
      this.swapResetSetting = this.add(new BooleanSetting("SwapReset", true, this::isSwapResetVisible));
      this.rotateSetting = this.add(new BooleanSetting("Rotate", false).markVisibilityDependency());
      this.limitSetting = this.add(new NumberSetting<>("Limit", 0.9F, 0.0F, 1.0F, this::isRotatePageExpanded)
         .setBoundaryLabel("Off", SettingLabelCondition.MAX));
      this.renderSetting = this.add(new BooleanSetting("Render", true).markVisibilityDependency());
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.0F, 5.0F, this::isRenderPageExpanded));
      this.renderModeSetting = this.add(new EnumSetting<>("RenderMode", SpeedMineRenderModeChoice.OUT, this::isRenderPageExpanded));
      this.airSetting = this.add(new BooleanSetting("Air", false, this::isAirVisible));
      this.fadeSetting = this.add(new BooleanSetting("Fade", false, this::isRenderPageExpanded));
      this.colorModeSetting = this.add(new EnumSetting<>("ColorMode", SpeedMineColorModeChoice.PROGRESS, this::isRenderPageExpanded));
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(280861183, true), this::isCustomColorVisible));
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(-1044538881, true), this::isCustomColorVisible));
      this.abortSetting = this.add(new BooleanSetting("Abort", false, ignored -> false));
      this.rebreakTracker = new SpeedMineRebreakTracker(this);
      this.renderQueue = new SpeedMineRenderQueue();
      this.hazMode = new SpeedMineHazMode(this);
      this.extraBreakTracker = new ExtraBreakTracker();
      this.pendingBreakPositions = new ArrayDeque<>();
      this.startDestroyRetryTimer = new ElapsedTimer();
      this.retargetTimer = new ElapsedTimer();
      this.breakDelayTimer = new ElapsedTimer();
      this.itemSpawnTimer = new ElapsedTimer();
      this.crystalDelayTimer = new ElapsedTimer();
      this.extraBreakTimer = new ElapsedTimer();
      this.stalledBreakTimer = new ElapsedTimer();
      this.aquaHelmetRetryTimer = new ElapsedTimer();
      this.bestToolSlot = -1;
      this.extraBreakTarget = null;
      this.crystalAttackPending = false;
      this.blocksSetting.addVisibilityPredicate(ignored -> (this.modeSetting.getValue()).isFiltering());
      this.rebreakEnabledSetting.setConfigName("RebreakPage");
      this.autoSwapSetting.setConfigName("SwapPage");
      this.abortSetting.setChangeCallback(() -> {
         if (!this.isWorldUnavailable() && this.abortSetting.getValue()) {
            reset(this);
            this.abortSetting.setValue(false);
         }
      });
   }

   private boolean isRebreakPageExpanded(Object ignored) {
      return this.rebreakEnabledSetting.isExpanded();
   }

   private boolean isInstantRebreak(Object ignored) {
      return (this.rebreakSetting.getValue()).isInstant();
   }

   private boolean isInstantRebreakPageExpanded(Object ignored) {
      return (this.rebreakSetting.getValue()).isInstant() && this.rebreakEnabledSetting.isExpanded();
   }

   private boolean isAutoSwapPageExpanded(Object ignored) {
      return this.autoSwapSetting.isExpanded();
   }

   private boolean isNormalSwap(Object ignored) {
      return this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.NORMAL;
   }

   private boolean isSilentSwapPageExpanded(Object ignored) {
      return this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT && this.autoSwapSetting.isExpanded();
   }

   private boolean isSwapResetVisible(Object ignored) {
      return this.autoSwapModeSetting.getValue() == SpeedMineAutoSwapChoice.SILENT && this.alternativeSetting.getValue() && this.autoSwapSetting.isExpanded();
   }

   private boolean isRotatePageExpanded(Object ignored) {
      return this.rotateSetting.isExpanded();
   }

   private boolean isRenderPageExpanded(Object ignored) {
      return this.renderSetting.isExpanded();
   }

   private boolean isAirVisible(Object ignored) {
      return this.renderSetting.isExpanded() && (this.rebreakSetting.getValue()).isInstant();
   }

   private boolean isCustomColorVisible(Object ignored) {
      if (this.renderSetting.isExpanded()) {
         return this.colorModeSetting.getValue() == SpeedMineColorModeChoice.CUSTOM;
      }
      return false;
   }

   record InstantBreakResult(
      boolean canInstantBreak,
      int toolSlot,
      boolean breaksInOneTick
   ) {
   }
}
