/*
 * ─────────────────────────────────────────────
 * Licensed under the MIT License.
 *
 * cnclient is not affiliated with or endorsed by Mio.
 * Provided "as is", without warranty of any kind.
 * ─────────────────────────────────────────────
 */

package dev.tealaxdev.china.client.integrations.baritone;

import dev.tealaxdev.china.client.NamedFeature;

import java.util.List;
import net.minecraft.core.BlockPos;

public interface BaritoneBridge {
   boolean pathElytraTo(BlockPos position);

   void cancelElytraProcess();

   boolean isElytraActive();

   boolean isElytraReady();

   BlockPos getElytraDestination();

   List<? extends BlockPos> getElytraPath();

   boolean getElytraTightSpaces();

   void setElytraTightSpaces(boolean allowed);

   void setGoal(BlockPos position);

   boolean isPathingOrCalculating();

   boolean hasGroundPath();

   boolean isGroundPathCalculating();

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
