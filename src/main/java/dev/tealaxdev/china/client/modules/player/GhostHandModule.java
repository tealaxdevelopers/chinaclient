package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.BypassProfileChoice;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.combat.BlockRaycastContext;
import dev.tealaxdev.china.client.utils.combat.RaycastUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GhostHandModule extends Module {
   private final Setting<Double> rangeSetting;
   private final Setting<Integer> delaySetting;
   private final Setting<Boolean> throughWallsSetting;
   private final Setting<Boolean> requireSneakSetting;
   private final Setting<Boolean> chestsSetting;
   private final Setting<Boolean> barrelsSetting;
   private final Setting<Boolean> shulkersSetting;
   private final Setting<Boolean> hoppersSetting;
   private final Setting<Boolean> furnacesSetting;
   private final Setting<Boolean> othersSetting;
   private final Setting<BypassProfileChoice> profileSetting;
   private final ElapsedTimer useTimer;

   public GhostHandModule() {
      super("GhostHand", "Opens containers even when a wall blocks them.", ModuleCategory.PLAYER, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 4.5D, 1.0D, 6.0D).withUnit("m"));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 250, 0, 1000).withUnit("ms"));
      this.throughWallsSetting = this.add(new BooleanSetting("ThroughWalls", true));
      this.requireSneakSetting = this.add(new BooleanSetting("RequireSneak", false));
      Setting<Boolean> containers = this.add(
         new BooleanSetting("Containers", true).markAsGroup().markVisibilityDependency()
      );
      this.chestsSetting = this.add(new BooleanSetting("Chests", true).dependsOn(containers));
      this.barrelsSetting = this.add(new BooleanSetting("Barrels", true).dependsOn(containers));
      this.shulkersSetting = this.add(new BooleanSetting("Shulkers", true).dependsOn(containers));
      this.hoppersSetting = this.add(new BooleanSetting("Hoppers", true).dependsOn(containers));
      this.furnacesSetting = this.add(new BooleanSetting("Furnaces", true).dependsOn(containers));
      this.othersSetting = this.add(new BooleanSetting("Others", true).dependsOn(containers));
      this.profileSetting = this.add(new EnumSetting<>("Profile", BypassProfileChoice.VANILLA));
      this.useTimer = new ElapsedTimer();
   }

   @EventHandler
   private void onTick(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable() || ClientAccess.mc().screen != null || ClientAccess.mc().level == null) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null || ClientAccess.mc().gameMode == null) {
         return;
      }
      if (!ClientAccess.mc().options.keyUse.isDown()) {
         return;
      }
      if (this.requireSneakSetting.getValue() && !player.isShiftKeyDown()) {
         return;
      }
      long delay = this.delaySetting.getValue() + this.profileSetting.getValue().extraDelayMillis();
      if (!this.useTimer.hasElapsed(delay)) {
         return;
      }
      BlockPos target = this.findTarget(player);
      if (target == null) {
         return;
      }
      this.useTimer.reset();
      Vec3 center = Vec3.atCenterOf(target);
      Direction side = this.facingSide(player, center);
      BlockHitResult hit = new BlockHitResult(center, side, target, false);
      ClientAccess.mc().gameMode.useItemOn(player, InteractionHand.MAIN_HAND, hit);
      player.swing(InteractionHand.MAIN_HAND);
   }

   private BlockPos findTarget(LocalPlayer player) {
      double range = this.rangeSetting.getValue();
      int radius = (int)Math.ceil(range);
      BlockPos origin = player.blockPosition();
      Vec3 eye = player.getEyePosition();
      Vec3 look = player.getViewVector(1.0F);
      BlockPos best = null;
      double bestScore = Double.MAX_VALUE;
      for (BlockPos pos : BlockPos.betweenClosed(
         origin.getX() - radius, origin.getY() - radius, origin.getZ() - radius,
         origin.getX() + radius, origin.getY() + radius, origin.getZ() + radius
      )) {
         BlockPos candidate = pos.immutable();
         BlockState state = ClientAccess.mc().level.getBlockState(candidate);
         if (!this.isSelectedContainer(state)) {
            continue;
         }
         Vec3 center = Vec3.atCenterOf(candidate);
         Vec3 toCenter = center.subtract(eye);
         double distance = toCenter.length();
         if (distance < 0.1D || distance > range) {
            continue;
         }
         double dot = toCenter.normalize().dot(look);
         if (dot < 0.7D) {
            continue;
         }
         boolean blocked = this.isBlocked(player, candidate, center);
         if (this.throughWallsSetting.getValue() != blocked) {
            continue;
         }
         double score = distance + (1.0D - dot) * 4.0D;
         if (score < bestScore) {
            bestScore = score;
            best = candidate;
         }
      }
      return best;
   }

   private boolean isBlocked(LocalPlayer player, BlockPos target, Vec3 center) {
      Vec3 eye = player.getEyePosition();
      BlockRaycastContext context = new BlockRaycastContext.Builder(eye, center).build();
      BlockHitResult hit = RaycastUtils.raycast(context);
      if (hit.getType() == HitResult.Type.MISS) {
         return false;
      }
      return !hit.getBlockPos().equals(target);
   }

   private boolean isSelectedContainer(BlockState state) {
      if (state.isAir()) {
         return false;
      }
      Identifier key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      String path = key.getPath();
      if (path.equals("chest") || path.equals("trapped_chest") || path.equals("ender_chest")) {
         return this.chestsSetting.getValue();
      }
      if (path.equals("barrel")) {
         return this.barrelsSetting.getValue();
      }
      if (path.endsWith("shulker_box")) {
         return this.shulkersSetting.getValue();
      }
      if (path.equals("hopper")) {
         return this.hoppersSetting.getValue();
      }
      if (path.equals("furnace") || path.equals("blast_furnace") || path.equals("smoker")) {
         return this.furnacesSetting.getValue();
      }
      if (path.equals("dispenser") || path.equals("dropper") || path.equals("brewing_stand")
         || path.equals("enchanting_table") || path.contains("anvil") || path.equals("beacon")
         || path.equals("crafting_table") || path.equals("cartography_table")
         || path.equals("fletching_table") || path.equals("grindstone") || path.equals("loom")
         || path.equals("smithing_table") || path.equals("stonecutter") || path.equals("lectern")) {
         return this.othersSetting.getValue();
      }
      return false;
   }

   private Direction facingSide(LocalPlayer player, Vec3 center) {
      double deltaX = player.getX() - center.x;
      double deltaY = player.getEyeY() - center.y;
      double deltaZ = player.getZ() - center.z;
      double absX = Math.abs(deltaX);
      double absY = Math.abs(deltaY);
      double absZ = Math.abs(deltaZ);
      if (absX >= absY && absX >= absZ) {
         return deltaX > 0.0D ? Direction.EAST : Direction.WEST;
      }
      if (absZ >= absX && absZ >= absY) {
         return deltaZ > 0.0D ? Direction.SOUTH : Direction.NORTH;
      }
      return deltaY > 0.0D ? Direction.UP : Direction.DOWN;
   }

   @Override
   public void onEnable() {
      this.useTimer.clear();
   }

   @Override
   public void onDisable() {
      this.useTimer.clear();
   }
}
