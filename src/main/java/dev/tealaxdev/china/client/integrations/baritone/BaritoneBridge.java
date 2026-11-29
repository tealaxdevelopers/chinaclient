package dev.tealaxdev.china.client.integrations.baritone;

import dev.tealaxdev.china.client.NamedFeature;

//#if MC_1_21_11
//#else
import java.util.List;
//#endif
import net.minecraft.core.BlockPos;

public interface BaritoneBridge {
//#if MC_1_21_11
   void pathElytraTo(BlockPos position);
//#else
   boolean pathElytraTo(BlockPos position);

   void cancelElytraProcess();

   boolean isElytraActive();

   boolean isElytraReady();

   BlockPos getElytraDestination();

   List<? extends BlockPos> getElytraPath();

   boolean getElytraTightSpaces();

   void setElytraTightSpaces(boolean allowed);
//#endif

   void setGoal(BlockPos position);

   boolean isPathingOrCalculating();

//#if MC_1_21_11
//#else
   boolean hasGroundPath();

   boolean isGroundPathCalculating();

//#endif
   boolean isInSelection(BlockPos position);

   boolean isPauseRequested();

   BlockPos getGoalPosition();

   void pathTo(BlockPos position);

   void cancelPathing();

   boolean isAvailable();

   void requestPause(NamedFeature feature);

   void releasePause(NamedFeature feature);

   void pathForward();
}

