package dev.tealaxdev.china.client.integrations.xaero;

import dev.tealaxdev.china.client.ClientAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.module.MinimapSession;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.hud.minimap.waypoint.set.WaypointSet;
import xaero.hud.minimap.world.MinimapWorld;
import xaero.hud.minimap.world.MinimapWorldManager;
import xaero.hud.module.HudModule;

public final class XaeroWaypointAdapter implements WaypointAdapter {
   private static final String WAYPOINT_SET_NAME = "cnclient Waypoints";
   // Xaero's classes are compile-only and their members resolve lazily on
   // first use: a mismatched Xaero version fails here, long after the guarded
   // construction in ClientInitializer. One failure disables the bridge for
   // the rest of the session instead of crashing the game.
   private static volatile boolean unavailable;

   @Override
   public void addWaypoint(String name, BlockPos position) {
      if (unavailable) {
         return;
      }
      try {
         WaypointSet waypointSet = getCurrentWaypointSet();
         if (waypointSet != null) {
            Waypoint waypoint = new Waypoint(
               position.getX(), position.getY(), position.getZ(), name, getWaypointSymbol(name), WaypointColor.getRandom()
            );
            waypointSet.add(waypoint);
         }
      } catch (LinkageError failure) {
         disable(failure);
      }
   }

   @Override
   public void removeWaypoints(String name) {
      if (unavailable) {
         return;
      }
      try {
         WaypointSet waypointSet = getCurrentWaypointSet();
         if (waypointSet == null) {
            return;
         }
         List<Waypoint> matchingWaypoints = new ArrayList<>();
         for (Waypoint waypoint : waypointSet.getWaypoints()) {
            if (waypoint.getName().equals(name)) {
               matchingWaypoints.add(waypoint);
            }
         }
         waypointSet.removeAll(matchingWaypoints);
      } catch (LinkageError failure) {
         disable(failure);
      }
   }

   @Override
   public boolean isAvailable() {
      return !unavailable;
   }

   private static String getWaypointSymbol(String name) {
      return name.isEmpty() ? "" : name.substring(0, 1);
   }

   private static WaypointSet getCurrentWaypointSet() {

      MinimapWorld world = getCurrentWorld();
      if (world == null) {
         return null;
      }

      String setName = WAYPOINT_SET_NAME;
      return getOrCreateWaypointSet(world, setName);
   }

   private static MinimapWorld getCurrentWorld() {
      HudModule minimapModule = BuiltInHudModules.MINIMAP;
      MinimapSession session = (MinimapSession)minimapModule.getCurrentSession();
      if (session == null) {
         return null;
      }

      MinimapWorldManager worldManager = session.getWorldManager();
      if (worldManager == null) {
         return null;
      }
      return worldManager.getCurrentWorld();
   }

   private static WaypointSet getOrCreateWaypointSet(
      MinimapWorld world, String name
   ) {
      WaypointSet waypointSet = world.getWaypointSet(name);
      if (waypointSet == null) {
         world.addWaypointSet(name);
         waypointSet = world.getWaypointSet(name);
      }

      return waypointSet;
   }

   private static void disable(LinkageError failure) {
      unavailable = true;
      ClientAccess.logger.warn(
         "Xaero's Minimap waypoint integration failed at runtime; waypoints stay disabled.", failure
      );
   }

}
