package dev.tealaxdev.china.client.modules.exploit;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Removes the block under the crosshair on this client only. The server (and
 * every other player) keeps the real block, so no block update is sent and
 * surrounding/trap modules do not react.
 *
 * <p>The 1.21.11 WorldStateManager has no ghost-block API, so the hidden state
 * is tracked locally in this module instead.
 */
public class GhostBlockModule extends Module {
   private final Setting<Integer> rangeSetting;
   private final Map<BlockPos, BlockState> ghostBlocks = new HashMap<>();
   private BlockPos ghostPosition;
   private ClientLevel ghostLevel;
   private boolean armed;

   public GhostBlockModule() {
      super(
         "GhostBlock",
         "Hides the block under your crosshair on your client while the server keeps it.",
         ModuleCategory.EXPLOIT,
         "ghostblock", "ghost"
      );
      this.rangeSetting = this.add(new NumberSetting<>("Range", 6, 1, 6).withUnit("m"));
   }

   @Override
   public void onEnable() {
      Minecraft minecraft = ClientAccess.cnclientMinecraft;
      if (minecraft.player == null || minecraft.level == null) {
         this.disable();
         return;
      }
      // Toggling from the ClickGUI leaves a stale hit result. Arm the module
      // and only hide the block the player actually looks at once the screen
      // is closed.
      this.armed = true;
      this.tryGhostTarget(minecraft);
   }

   @EventHandler
   private void onLocalPlayerTick(LocalPlayerTickEvent event) {
      if (this.armed) {
         this.tryGhostTarget(ClientAccess.cnclientMinecraft);
      }
   }

   private void tryGhostTarget(Minecraft minecraft) {
      if (minecraft.player == null
         || minecraft.level == null
         || minecraft.screen != null
         || !(minecraft.hitResult instanceof BlockHitResult hitResult)) {
         return;
      }

      BlockPos position = hitResult.getBlockPos();
      double range = this.rangeSetting.getValue();
      if (!minecraft.level.isLoaded(position)
         || minecraft.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(position)) > range * range) {
         return;
      }

      BlockState state = minecraft.level.getBlockState(position);
      if (state.isAir() || state.hasBlockEntity() || !state.isSolidRender()) {
         return;
      }

      this.ghostBlocks.put(position.immutable(), state);
      this.ghostPosition = position.immutable();
      this.ghostLevel = minecraft.level;
      this.armed = false;
      minecraft.level.setBlockAndUpdate(position, Blocks.AIR.defaultBlockState());
   }

   @Override
   public void onDisable() {
      this.armed = false;
      BlockPos position = this.ghostPosition;
      ClientLevel level = this.ghostLevel;
      this.ghostPosition = null;
      this.ghostLevel = null;
      if (position == null) {
         this.ghostBlocks.clear();
         return;
      }

      BlockState state = this.ghostBlocks.remove(position);
      this.ghostBlocks.clear();
      Minecraft minecraft = ClientAccess.cnclientMinecraft;
      if (state != null
         && minecraft.level != null
         && minecraft.level == level
         && minecraft.level.isLoaded(position)) {
         BlockState clientState = minecraft.level.getBlockState(position);
         if (clientState.isAir() || clientState.equals(state)) {
            minecraft.level.setBlockAndUpdate(position, state);
         }
      }
   }
}
