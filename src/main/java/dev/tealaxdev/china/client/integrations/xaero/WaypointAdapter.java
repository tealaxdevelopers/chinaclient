package dev.tealaxdev.china.client.integrations.xaero;

import net.minecraft.core.BlockPos;

public interface WaypointAdapter {
   void removeWaypoints(String name);

   boolean isAvailable();

   void addWaypoint(String name, BlockPos position);
}
