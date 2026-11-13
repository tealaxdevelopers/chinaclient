package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class PenetrateModule extends PlacementModule {
   private final Setting<BlockChoice> blockSetting;
   private final Setting<Float> targetRangeSetting;
   private final Setting<Boolean> groundOnlySetting;
   private final Setting<Boolean> pauseOnFlyingSetting;
   private final Setting<Boolean> pauseInFluidSetting;

   public PenetrateModule() {
      super(
         "Penetrate",
         "Places glass, ice or anchors around enemies to push crystal damage through blocks.",
         ModuleCategory.COMBAT,
         new String[0]
      );
      this.blockSetting = this.add(new EnumSetting<>("Block", BlockChoice.GLASS));
      this.targetRangeSetting = this.add(new NumberSetting<>("TargetRange", 6.0F, 1.0F, 12.0F).withUnit("m"));
      this.groundOnlySetting = this.add(new BooleanSetting("GroundOnly", false));
      this.pauseOnFlyingSetting = this.add(new BooleanSetting("PauseOnFlying", false));
      this.pauseInFluidSetting = this.add(new BooleanSetting("PauseInFluid", false));
      this.placementJumpSetting.setDefaultValue(false);
      this.placementRotateSetting.setDefaultValue(true);
      this.ignoreMissingPlacementBlocks();
      this.setDisableOnRespawn(true);
   }

   @Override
   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      Item blockItem = switch (this.blockSetting.getValue()) {
         case GLASS -> Items.GLASS;
         case ICE -> Items.BLUE_ICE;
         case LEAF -> Items.OAK_LEAVES;
         case ANCHOR -> Items.RESPAWN_ANCHOR;
      };
      InventoryUtils.SwapSlot slot = InventoryUtils.findSwapSlot(blockItem, false);
      return slot.isFound() ? slot : super.findPlacementSwapSlot();
   }

   @Override
   public List<BlockPos> getPlacementPositions() {
      List<BlockPos> positions = new ArrayList<>();
      LocalPlayer localPlayer = ClientAccess.cnclientMinecraft.player;

      if (this.groundOnlySetting.getValue() && !localPlayer.onGround()) {
         return positions;
      }
      if (this.pauseOnFlyingSetting.getValue() && localPlayer.isFallFlying()) {
         return positions;
      }
      if (this.pauseInFluidSetting.getValue() && (localPlayer.isInWater() || localPlayer.isInLava())) {
         return positions;
      }

      for (Player target : ClientAccess.cnclientMinecraft.level.players()) {
         if (target == localPlayer
            || !target.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(target)
            || target.distanceTo(localPlayer) > this.targetRangeSetting.getValue()) {
            continue;
         }

         for (BlockPos occupied : PlayerStateUtils.getOccupiedBlockPositions(target)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
               BlockPos sidePosition = occupied.relative(direction);
               BlockState sideState = ClientAccess.cnclientMinecraft.level.getBlockState(sidePosition);
               if (!sideState.canBeReplaced()) {
                  continue;
               }

               BlockState supportState = ClientAccess.cnclientMinecraft.level.getBlockState(sidePosition.below());
               if (!supportState.is(Blocks.OBSIDIAN) && !supportState.is(Blocks.BEDROCK)) {
                  continue;
               }

               positions.add(sidePosition);
            }
         }
      }

      return positions;
   }

   private enum BlockChoice implements NamedEntry {
      GLASS("Glass"),
      ICE("Ice"),
      LEAF("Leaf"),
      ANCHOR("Anchor");

      private final String displayName;

      BlockChoice(String displayName) {
         this.displayName = displayName;
      }

      @Override
      public String getName() {
         return this.displayName;
      }
   }
}
