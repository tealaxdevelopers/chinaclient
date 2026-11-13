package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CrawlTrapModule extends PlacementModule {
   private final Setting<Float> targetRangeSetting;
   private final Setting<Boolean> ignoreNakedsSetting;

   public CrawlTrapModule() {
      super(
         "CrawlTrap",
         "Places a trapdoor above enemies to force them into a crawling position.",
         ModuleCategory.COMBAT,
         new String[0]
      );
      this.targetRangeSetting = this.add(new NumberSetting<>("TargetRange", 5.0F, 1.0F, 8.0F).withUnit("m"));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.placementJumpSetting.setDefaultValue(false);
      this.placementRotateSetting.setDefaultValue(true);
      this.placementAttackSetting.setDefaultValue(false);
      this.ignoreMissingPlacementBlocks();
      this.setDisableOnRespawn(true);
   }

   @Override
   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      return InventoryUtils.findSwapSlot(Items.OAK_TRAPDOOR, false);
   }

   @Override
   public List<BlockPos> getPlacementPositions() {
      List<BlockPos> positions = new ArrayList<>();
      LocalPlayer localPlayer = ClientAccess.cnclientMinecraft.player;

      for (Player target : ClientAccess.cnclientMinecraft.level.players()) {
         if (target == localPlayer
            || !target.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(target)
            || target.distanceTo(localPlayer) > this.targetRangeSetting.getValue()) {
            continue;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(target)) {
            continue;
         }

         BlockPos targetPosition = target.blockPosition();
         if (!ClientAccess.cnclientMinecraft.level.getBlockState(targetPosition).canBeReplaced()) {
            continue;
         }
         BlockPos abovePosition = targetPosition.above();
         if (!ClientAccess.cnclientMinecraft.level.getBlockState(abovePosition).canBeReplaced()) {
            continue;
         }
         positions.add(abovePosition);
      }

      return positions;
   }

   @Override
   protected void onPlacementAttempt(BlockPos blockPos, boolean placementFailed) {
      if (placementFailed || this.isWorldUnavailable()) {
         return;
      }

      BlockState state = ClientAccess.cnclientMinecraft.level.getBlockState(blockPos);
      if (!(state.getBlock() instanceof TrapDoorBlock) || state.getValue(TrapDoorBlock.OPEN)) {
         return;
      }

      BlockHitResult hitResult = new BlockHitResult(blockPos.getCenter(), Direction.UP, blockPos, false);
      ClientAccess.cnclientMinecraft.gameMode.useItemOn(
         ClientAccess.cnclientMinecraft.player, InteractionHand.MAIN_HAND, hitResult
      );
   }
}
