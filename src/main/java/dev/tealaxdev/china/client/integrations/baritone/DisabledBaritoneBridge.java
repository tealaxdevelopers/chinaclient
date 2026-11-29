package dev.tealaxdev.china.client.integrations.baritone;

import dev.tealaxdev.china.client.NamedFeature;
//#if MC_1_21_11
//#else
import java.util.List;
//#endif
import net.minecraft.core.BlockPos;

/**
 * Headless-safe bridge: never touches Baritone or AWT.
 */
public final class DisabledBaritoneBridge implements BaritoneBridge {
   @Override
//#if MC_1_21_11
   public void pathElytraTo(BlockPos position) {
//#else
   public boolean pathElytraTo(BlockPos position) {
      return false;
   }

   @Override
   public void cancelElytraProcess() {
   }

   @Override
   public boolean isElytraActive() {
      return false;
   }

   @Override
   public boolean isElytraReady() {
      return false;
   }

   @Override
   public BlockPos getElytraDestination() {
      return null;
   }

   @Override
   public List<? extends BlockPos> getElytraPath() {
      return List.of();
   }

   @Override
   public boolean getElytraTightSpaces() {
      return false;
   }

   @Override
   public void setElytraTightSpaces(boolean allowed) {
//#endif
   }

   @Override
   public void setGoal(BlockPos position) {
   }

   @Override
   public boolean isPathingOrCalculating() {
      return false;
   }

   @Override
//#if MC_1_21_11
//#else
   public boolean hasGroundPath() {
      return false;
   }

   @Override
   public boolean isGroundPathCalculating() {
      return false;
   }

   @Override
//#endif
   public boolean isInSelection(BlockPos position) {
      return false;
   }

   @Override
   public boolean isPauseRequested() {
      return false;
   }

   @Override
   public BlockPos getGoalPosition() {
      return null;
   }

   @Override
   public void pathTo(BlockPos position) {
   }

   @Override
   public void cancelPathing() {
   }

   @Override
   public boolean isAvailable() {
      return false;
   }

   @Override
   public void requestPause(NamedFeature feature) {
   }

   @Override
   public void releasePause(NamedFeature feature) {
   }

   @Override
   public void pathForward() {
   }
}

