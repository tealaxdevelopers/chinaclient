package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.AutoMineProviderBase;
import dev.tealaxdev.china.client.utils.inventory.AutoMineCandidates;
import dev.tealaxdev.china.client.settings.Setting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.phys.Vec3;

public final class AutoMineEnderChestProvider extends AutoMineProviderBase {
   public AutoMineEnderChestProvider(AutoMineModule module) {
      super(module);
   }

   @Override
   public void collectCandidates(AutoMineCandidates candidates) {
      BlockPos selectedPosition = null;

      // The block entity list is rebuilt from the level's chunk storage, whose
      // iteration order changes as chunks load and unload. Sort a snapshot so
      // the chosen chest does not flip between ticks with the same contents.
      List<BlockEntity> blockEntities = new ArrayList<>(ClientContext.worldStateManager.getBlockEntities());
      blockEntities.sort(Comparator
         .comparingInt((BlockEntity blockEntity) -> blockEntity.getBlockPos().getX())
         .thenComparingInt(blockEntity -> blockEntity.getBlockPos().getY())
         .thenComparingInt(blockEntity -> blockEntity.getBlockPos().getZ()));

      Iterator<BlockEntity> blockEntityIterator = blockEntities.iterator();

      while (blockEntityIterator.hasNext()) {
         BlockEntity blockEntity = blockEntityIterator.next();

         Vec3 eyeSnapshot = ClientAccess.mc().player.getEyePosition();

         BlockPos blockPosition = blockEntity.getBlockPos();
         Vec3 blockCenter = blockPosition.getCenter();
         double distance = eyeSnapshot.distanceTo(blockCenter);
         Setting<Float> rangeSetting = this.autoMine.rangeSetting;

         Float range = rangeSetting.getValue();
         if (!(distance > range.floatValue()) && blockEntity instanceof EnderChestBlockEntity) {
            BlockPos validityPosition = blockEntity.getBlockPos();

            if (this.canMinePosition(validityPosition)) {
               if (selectedPosition != null) {
                  BlockPos miningPositionSnapshot = blockEntity.getBlockPos();
                  if (!this.isAlreadyMining(miningPositionSnapshot)) {
                     continue;
                  }
               }

               selectedPosition = blockEntity.getBlockPos();
            }
         }
      }

      BlockPos selectedSnapshot = selectedPosition;
      if (selectedSnapshot != null) {
         Consumer<AutoMineCandidates> update = output -> output.setPrimaryPosition(selectedSnapshot);
         candidates.offer(5, update);
      }
   }

   @Override
   public boolean isEnabled() {
      Setting<Boolean> enabledSetting = this.autoMine.enderChestsSetting;

      return enabledSetting.getValue();
   }
}
