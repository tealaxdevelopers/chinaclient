package dev.tealaxdev.china.client.integrations.baritone;

import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.NamedFeature;
import dev.tealaxdev.china.client.events.bus.EventBus;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.pathing.calc.IPathingControlManager;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.IElytraProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.selection.ISelection;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.interfaces.IGoalRenderPos;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.List;
//#if MC_1_21_11
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
//#if MC_1_21_11
//#else
import net.minecraft.core.NonNullList;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
//#if MC_1_21_11
//#else
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//#endif
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BaritoneAdapter implements ClientAccess, BaritoneBridge {
   private final ObjectSet<NamedFeature> pauseRequests = ObjectSets.synchronize(new ObjectOpenHashSet<>());

   @Override
//#if MC_1_21_11
   public void pathElytraTo(BlockPos position) {
//#else
   public boolean pathElytraTo(BlockPos position) {
      IElytraProcess process = BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess();
      try {
         process.pathTo(position);
         return process.isActive();
      } catch (RuntimeException failure) {
         return false;
      }
   }

   @Override
   public void cancelElytraProcess() {
//#endif
      IElytraProcess process = BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess();
//#if MC_1_21_11
      process.pathTo(position);
//#else
      if (process.isActive()) {
         // resetState() in Baritone restarts the previous elytra goal instead of
         // stopping it, so cancel through the process lifecycle hook.
         process.onLostControl();
      }
   }

   @Override
   public boolean isElytraActive() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess().isActive();
   }

   /**
    * Mirrors Baritone's own emergency-landing checks so the follower never
    * starts an elytra path that Baritone would immediately abort with an
    * "almost out of elytra durability or fireworks" message.
    */
   @Override
   public boolean isElytraReady() {
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null) {
         return false;
      }
      ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
      if (!chest.is(Items.ELYTRA)) {
         return false;
      }
      int minimumDurability = BaritoneAPI.getSettings().elytraMinimumDurability.value;
      if (chest.getMaxDamage() - chest.getDamageValue() < minimumDurability) {
         return false;
      }
      int minimumFireworks = BaritoneAPI.getSettings().elytraMinFireworksBeforeLanding.value;
      NonNullList<ItemStack> items = player.getInventory().getNonEquipmentItems();
      int fireworks = 0;
      for (int slot = 0; slot < Math.min(items.size(), 36); slot++) {
         ItemStack stack = items.get(slot);
         if (stack.is(Items.FIREWORK_ROCKET)) {
            fireworks += stack.getCount();
         }
      }
      return fireworks > minimumFireworks;
   }

   @Override
   public BlockPos getElytraDestination() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess().currentDestination();
   }

   @Override
   public List<? extends BlockPos> getElytraPath() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess().getPath();
   }

   @Override
   public boolean getElytraTightSpaces() {
      return BaritoneAPI.getSettings().elytraAllowTightSpaces.value;
   }

   @Override
   public void setElytraTightSpaces(boolean allowed) {
      BaritoneAPI.getSettings().elytraAllowTightSpaces.value = allowed;
//#endif
   }

   @Override
   public void setGoal(BlockPos position) {
      GoalBlock goal = new GoalBlock(position);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoal(goal);
   }

   @Override
   public boolean isPathingOrCalculating() {
      IPathingBehavior pathing = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior();
//#if MC_1_21_11
      return pathing.isPathing() || pathing.getInProgress().isPresent();
//#else
      return pathing.isPathing() || pathing.getInProgress().isPresent()
         || BaritoneAPI.getProvider().getPrimaryBaritone().getElytraProcess().isActive();
   }

   @Override
   public boolean hasGroundPath() {
      IPathingBehavior pathing = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior();
      return pathing.hasPath() || pathing.isPathing();
   }

   @Override
   public boolean isGroundPathCalculating() {
      return BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().getInProgress().isPresent();
//#endif
   }

   @Override
   public boolean isInSelection(BlockPos position) {
      IBaritone baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
      if (baritone.getSelectionManager().getLastSelection() == null) {
         return false;
      }

      ISelection[] selections = baritone.getSelectionManager().getSelections();
      for (ISelection selection : selections) {
         BetterBlockPos minimum = selection.min();
         BetterBlockPos maximum = selection.max();
         AABB bounds = AABB.encapsulatingFullBlocks(minimum, maximum);
         Vec3 center = position.getCenter();
         if (bounds.contains(center)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isPauseRequested() {
      return !this.pauseRequests.isEmpty();
   }

   @Override
   public BlockPos getGoalPosition() {
      Goal goal = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().getGoal();
      if (goal instanceof IGoalRenderPos renderGoal) {
         return renderGoal.getGoalPos();
      } else if (goal instanceof GoalXZ horizontalGoal) {
//#if MC_1_21_11
//#else
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return null;
         }
//#endif
         double x = horizontalGoal.getX();
//#if MC_1_21_11
         LocalPlayer player = ClientAccess.cnclientMinecraft.player;
         if (player == null) {
            return null;
         }
//#else
//#endif
         double y = player.getY();
         double z = horizontalGoal.getZ();
         return BlockPos.containing(x, y, z);
      } else {
         return null;
      }
   }

   @Override
   public void pathTo(BlockPos position) {
      GoalBlock goal = new GoalBlock(position);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goal);
   }

   @Override
   public void cancelPathing() {
      IPathingBehavior pathing = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior();
      pathing.cancelEverything();
      pathing.forceCancel();
   }

   @Override
   public boolean isAvailable() {
      return true;
   }

   public BaritoneAdapter() {
      EventBus eventBus = ClientAccess.eventBus;
      eventBus.subscribe(this);
      IPathingControlManager controlManager = BaritoneAPI.getProvider().getPrimaryBaritone().getPathingControlManager();
      controlManager.registerProcess(new BaritoneAdapter.PauseProcess());
      baritone.api.Settings.Setting messageTagSetting = BaritoneAPI.getSettings().useMessageTag;
      messageTagSetting.value = false;
      BaritoneAPI.getSettings().logger.value = message -> {
         // Baritone logs from its path-calculation worker as well as the game
         // thread; chat queue mutation must happen on the client thread.
         if (ClientAccess.cnclientMinecraft == null || ClientAccess.cnclientMinecraft.gui == null) {
            return;
         }
         MutableComponent copiedMessage = message.copy();
         List<Component> siblings = copiedMessage.getSiblings();
         siblings.addFirst(Component.literal(" "));
         siblings.addFirst(ChatUtils.createPrefix());
         ChatComponent chat = ClientAccess.cnclientMinecraft.gui.getChat();
         GuiMessageTag tag = ChatUtils.MESSAGE_TAG;
//#if MC_1_21_11
         ClientAccess.cnclientMinecraft.execute(() -> chat.addMessage(copiedMessage, null, tag));
//#else
         ClientAccess.cnclientMinecraft.execute(() -> chat.addPlayerMessage(copiedMessage, null, tag));
//#endif
      };
   }

   @Override
   public void requestPause(NamedFeature feature) {
      if (!this.pauseRequests.contains(feature)) {
         this.pauseRequests.add(feature);
      }
   }

   @Override
   public void releasePause(NamedFeature feature) {
      if (this.pauseRequests.contains(feature)) {
         this.pauseRequests.remove(feature);
      }
   }

   @Override
   public void pathForward() {
//#if MC_1_21_11
      Vec3 playerPosition = ClientAccess.cnclientMinecraft.player.position();
      float playerYaw = ClientAccess.cnclientMinecraft.player.getYRot();
//#else
      LocalPlayer player = ClientAccess.cnclientMinecraft.player;
      if (player == null) {
         return;
      }
      Vec3 playerPosition = player.position();
      float playerYaw = player.getYRot();
//#endif
      GoalXZ goal = GoalXZ.fromDirection(playerPosition, playerYaw, 5.0D);
      BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(goal);
   }

   private class PauseProcess implements IBaritoneProcess {
      private static final String displayName;

      static {
         displayName = "cnclient pause service";
      }

      @Override
      public double priority() {
         return 999.0D;
      }

      @Override
      public boolean isActive() {
         return !BaritoneAdapter.this.pauseRequests.isEmpty();
      }

      @Override
      public boolean isTemporary() {
         return true;
      }

      @Override
      public void onLostControl() {
      }

      @Override
      public String displayName0() {
         return displayName;
      }

      @Override
      public PathingCommand onTick(boolean calculationFailed, boolean safeToCancel) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      }
   }
}

