package dev.tealaxdev.china.client.utils.world;

import dev.tealaxdev.china.client.managers.ServerStateManager;
import dev.tealaxdev.china.client.managers.WorldStateManager;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;

import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.bus.EventBus;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.SpeedMineRebreakChoice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockBreakTracker implements ClientAccess {
   private static SpeedMineModule speedMine;
   private static ItemStack miningPickaxe;
   private final List<BlockBreakEntry> entries = Collections.synchronizedList(new ArrayList<>());

   private static SpeedMineModule getSpeedMine() {
      if (speedMine == null) {
         speedMine = ClientContext.getModule(SpeedMineModule.class);
      }
      return speedMine;
   }

   private static ItemStack getMiningPickaxe() {
      if (miningPickaxe == null) {
         miningPickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
         ItemStack pickaxe = miningPickaxe;
         ResourceKey efficiency = Enchantments.EFFICIENCY;
         Holder enchantment = EnchantmentUtils.getHolder(efficiency);
         if (enchantment != null) {
            pickaxe.enchant(enchantment, 5);
         }
      }

      return miningPickaxe;
   }

   public List<BlockBreakEntry> getEntries() {
      return this.entries;
   }

   private void onBlockRemoved(BlockPos position) {
      // ClientboundSectionBlocksUpdatePacket#runUpdates reuses one MutableBlockPos
      // for every entry. This task runs later on the client thread, so capturing
      // the live cursor would make every queued task compare against the last
      // position of the section update instead of its own. Capture a copy now.
      BlockPos removedPosition = position.immutable();
      ClientAccess.mc().execute(() -> {
         Iterator<BlockBreakEntry> iterator = this.entries.iterator();

         while (iterator.hasNext()) {
            BlockBreakEntry entry = iterator.next();

            if (removedPosition.equals(entry.getPosition())) {
               SpeedMineModule sm = getSpeedMine();
               if (sm != null && sm.rebreakSetting != null) {
                  Setting<SpeedMineRebreakChoice> rebreakSetting = sm.rebreakSetting;
                  if (rebreakSetting.getValue() != SpeedMineRebreakChoice.INSTANT) {
                     entry.setProgress(0.0F);
                     entry.setAirTicks(0);
                  }
               }

               entry.markBroken();

               ElapsedTimer progressTimer = entry.getProgressTimer();

               progressTimer.reset();
            }
         }
      });
   }

   public BlockBreakTracker() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      this.entries.removeIf(BlockBreakEntry::isExpired);
      Iterator<BlockBreakEntry> iterator = this.entries.iterator();

      while (iterator.hasNext()) {
         BlockBreakEntry entry = iterator.next();
         ClientLevel levelSnapshot = ClientAccess.mc().level;

         BlockPos statePosition = entry.getPosition();

         BlockState blockState = levelSnapshot.getBlockState(statePosition);

         ItemStack pickaxeSnapshot = getMiningPickaxe();
         float baseProgress = (float)WorldUtils.getBreakProgress(pickaxeSnapshot, blockState, true);
         ServerStateManager serverStateSnapshot = ClientContext.serverStateManager;

         float progressDelta = baseProgress * serverStateSnapshot.getTickRateScale();
         SpeedMineModule speedMineSnapshot = speedMine;
         if (speedMineSnapshot != null && speedMineSnapshot.isToggled() && !entry.isExtraBreak()) {
            Setting<Float> damageSetting = speedMineSnapshot.damageSetting;
            Float damageScale = damageSetting != null ? damageSetting.getValue() : null;
            if (damageScale != null && damageScale > 0.0F) {
               progressDelta /= damageScale;
            }
         }

         BlockPos miningPositionSnapshot = entry.getPosition();

         if (WorldUtils.canMineBlock(miningPositionSnapshot)) {
            int airTicksSnapshot = entry.getAirTicks();
            progressDelta *= Math.max(airTicksSnapshot, 1);
            entry.setAirTicks(0);
         } else {
            progressDelta = 0.0F;

            int nextAirTicks = entry.getAirTicks() + 1;

            entry.setAirTicks(nextAirTicks);

            entry.resetInactivityTimer();
         }

         float previousProgress = entry.getProgress();
         float nextProgress = previousProgress + progressDelta;

         entry.setProgress(nextProgress);
         if (Math.min((double)nextProgress, 1.0D) > previousProgress) {
            ElapsedTimer progressTimerSnapshot = entry.getProgressTimer();

            progressTimerSnapshot.reset();
         }

         if (!(nextProgress >= 0.8D)) {
            continue;
         }
         if (entry.isBroken()) {
            continue;
         }
         ElapsedTimer rollbackTimerSnapshot = entry.getProgressTimer();

         if (rollbackTimerSnapshot.hasElapsed(150L)) {
            continue;
         }
         WorldStateManager worldStateSnapshot = ClientContext.worldStateManager;

         BlockPos rollbackPositionSnapshot = entry.getPosition();

         worldStateSnapshot.saveBlockForRollback(rollbackPositionSnapshot);
      }
   }

   private void trackBlockBreaking(BlockPos position, int entityId) {
      boolean alreadyTracked = false;
      boolean hasExtraBreak = false;
      Iterator<BlockBreakEntry> iterator = this.entries.iterator();

      while (iterator.hasNext()) {
         BlockBreakEntry entry = iterator.next();

         if (entry.getEntityId() == entityId) {
            if (entry.getPosition().equals(position)) {
               alreadyTracked = true;
            }

            if (entry.isExtraBreak()) {
               hasExtraBreak = true;
            }
         }
      }

      if (alreadyTracked) {
         return;
      }
      boolean extraBreak = false;
      if (!hasExtraBreak && speedMine != null) {
         Setting<Boolean> extraBreakSetting = speedMine.extraBreakSetting;
         Boolean extraBreakEnabled = extraBreakSetting != null ? extraBreakSetting.getValue() : false;
         extraBreak = extraBreakEnabled;
      }

      this.entries.removeIf(existingEntry -> {
         if (existingEntry.isExtraBreak()) {
            return false;
         }
         return existingEntry.getPosition().equals(position) || existingEntry.getEntityId() == entityId;
      });

      if (WorldUtils.canMineBlock(position)) {
         this.entries.add(new BlockBreakEntry(entityId, position, extraBreak));
      }
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      this.entries.clear();
   }

   @EventHandler
   private void onPacketReceive(
      PacketEvent.Receive event
   ) {
      if (event.getPacket() instanceof ClientboundBlockDestructionPacket destructionPacket) {
         ClientAccess.mc().execute(() -> {
            if (destructionPacket.getProgress() >= 0) {
               int breakStage = destructionPacket.getProgress();

               if (breakStage <= 10) {
                  BlockPos positionSnapshot = destructionPacket.getPos();
                  int breakerId = destructionPacket.getId();
                  this.trackBlockBreaking(positionSnapshot, breakerId);
               }
            }
         });
      }

      if (event.getPacket() instanceof ClientboundBlockUpdatePacket updatePacket) {
         BlockState updatedState = updatePacket.getBlockState();
         if (updatedState.isAir()) {
            BlockPos removedPosition = updatePacket.getPos();
            this.onBlockRemoved(removedPosition);
         }
      }

      if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionPacket) {
         sectionPacket.runUpdates((position, updatedState) -> {
            if (updatedState.isAir()) {
               this.onBlockRemoved(position);
            }
         });
      }
   }

   public float getBreakProgress(BlockPos position) {
      if (!WorldUtils.canMineBlock(position)) {
         return 0.0F;
      }

      return this.entries.stream()
         .filter(entry -> {
            return entry.getPosition().equals(position);
         })
         .map(BlockBreakEntry::getProgress)
         .findAny().orElse(0.0F);
   }

   /**
    * True while a tracked breaker is still working on this position. Unlike
    * getBreakProgress this does not require the block to still be minable, so
    * the very first destroy packet already counts as an active break.
    */
   public boolean isBreaking(BlockPos position) {
      return this.entries.stream().anyMatch(entry ->
         entry.getPosition().equals(position) && !entry.isBroken()
      );
   }

   public static void bindModules(ModuleRegistry modules) {
      speedMine = (SpeedMineModule)modules.getModule(
         SpeedMineModule.class
      );
   }
}
