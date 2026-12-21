package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class CrawlTrapModule extends PlacementModule {
   // How long a just-placed trapdoor is remembered while waiting for the
   // server to confirm it. Opening it forces the target into the crawling
   // pose, so this is the actual trap, not an optional extra.
   private static final long PENDING_OPEN_TIMEOUT_MILLIS = 1000L;
   private final Setting<Float> targetRangeSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Integer> extrapolationSetting;
   // The placement packet does not change the client level state; the
   // trapdoor only becomes visible when the server confirms it. Track
   // positions here and toggle the trapdoor on a later tick.
   private final Map<BlockPos, Long> pendingOpenTrapdoors = new HashMap<>();

   public CrawlTrapModule() {
      super(
         "CrawlTrap",
         "Places a trapdoor above enemies to force them into a crawling position.",
         ModuleCategory.COMBAT,
         new String[0]
      );
      this.targetRangeSetting = this.add(new NumberSetting<>("TargetRange", 5.0F, 1.0F, 8.0F).withUnit("m"));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.extrapolationSetting = this.add(new NumberSetting<>("Extrapolation", 0, 0, 5).withUnit("t"));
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

   private BlockPos getTrapBase(Player target) {
      int ticks = this.extrapolationSetting.getValue();
      if (ticks <= 0) {
         return target.blockPosition();
      }
      // Place above where the target will be: a trapdoor above the current
      // block is useless once they have moved out.
      AABB predictedBounds = ClientContext.movementPredictionManager.getPredictedBoundingBox(target, ticks);
      return BlockPos.containing(
         predictedBounds.getCenter().x, predictedBounds.minY, predictedBounds.getCenter().z
      );
   }

   @Override
   public List<BlockPos> getPlacementPositions() {
      List<BlockPos> positions = new ArrayList<>();
      LocalPlayer localPlayer = ClientAccess.mc().player;

      for (Player target : ClientAccess.mc().level.players()) {
         if (target == localPlayer
            || !target.isAlive()
            || ClientContext.socialRegistry.isFriendPlayer(target)
            || target.distanceTo(localPlayer) > this.targetRangeSetting.getValue()) {
            continue;
         }
         if (this.ignoreNakedsSetting.getValue() && !PlayerStateUtils.hasArmor(target)) {
            continue;
         }

         BlockPos targetPosition = this.getTrapBase(target);
         if (!ClientAccess.mc().level.getBlockState(targetPosition).canBeReplaced()) {
            continue;
         }
         BlockPos abovePosition = targetPosition.above();
         if (!ClientAccess.mc().level.getBlockState(abovePosition).canBeReplaced()) {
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

      // The trapdoor is not in the client level yet: the placement packet was
      // just sent. Remember it and open it once the server confirms it.
      this.pendingOpenTrapdoors.put(blockPos.immutable(), System.currentTimeMillis());
   }

   @Override
   public void onToggle() {
      this.pendingOpenTrapdoors.clear();
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.pendingOpenTrapdoors.isEmpty() || this.isWorldUnavailable()) {
         return;
      }

      long now = System.currentTimeMillis();
      Iterator<Map.Entry<BlockPos, Long>> pending = this.pendingOpenTrapdoors.entrySet().iterator();
      while (pending.hasNext()) {
         Map.Entry<BlockPos, Long> entry = pending.next();
         BlockPos position = entry.getKey();
         BlockState state = ClientAccess.mc().level.getBlockState(position);
         if (state.getBlock() instanceof TrapDoorBlock) {
            pending.remove();
            if (!state.getValue(TrapDoorBlock.OPEN)) {
               this.toggleTrapdoor(position);
            }
         } else if (!state.canBeReplaced() || now - entry.getValue() > PENDING_OPEN_TIMEOUT_MILLIS) {
            // The placement was rejected or something else appeared there;
            // never click blindly.
            pending.remove();
         }
      }
   }

   private void toggleTrapdoor(BlockPos position) {
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().gameMode == null) {
         return;
      }
      if (player.containerMenu != player.inventoryMenu) {
         return;
      }

      int previousSlot = player.getInventory().getSelectedSlot();
      boolean restoreSlot = false;
      if (!player.getMainHandItem().isEmpty()) {
         // A usable item in hand (block, bucket, flint and steel, ...) would
         // perform its own use on the click instead of toggling the trapdoor.
         // An empty hotbar slot toggles it cleanly; without one, do nothing.
         int emptySlot = -1;
         for (int slot = 0; slot < 9; slot++) {
            if (player.getInventory().getItem(slot).isEmpty()) {
               emptySlot = slot;
               break;
            }
         }
         if (emptySlot == -1) {
            return;
         }
         InventoryUtils.selectHotbarSlotForPlacement(emptySlot);
         restoreSlot = true;
      }

      try {
         BlockHitResult hitResult = new BlockHitResult(position.getCenter(), Direction.UP, position, false);
         ClientAccess.mc().gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hitResult);
      } finally {
         if (restoreSlot) {
            InventoryUtils.selectHotbarSlotForPlacement(previousSlot);
         }
      }
   }
}
