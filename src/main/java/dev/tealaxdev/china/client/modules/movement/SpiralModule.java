package dev.tealaxdev.china.client.modules.movement;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.render.LineMeshRenderer;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class SpiralModule extends Module {
   private static final double WAYPOINT_REACHED_DISTANCE = 3.0D;
   private static final int WAYPOINT_TIMEOUT_TICKS = 200;
   private static final double RENDER_DISTANCE_SQUARED = 256.0D * 256.0D;
   private static final int LEG_SPACING_BLOCKS = 3;
   private static final int[][] SPIRAL_DIRECTIONS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

   private final Setting<Integer> sizeSetting;
   private final Setting<Float> lineWidthSetting;
   private final Setting<Color> colorSetting;
   private final List<Vec3> waypoints;
   private int waypointIndex;
   private int waypointTicks;

   public SpiralModule() {
      super("Spiral", "Walks an expanding square spiral around where you enabled it.", ModuleCategory.MOVEMENT);
      this.sizeSetting = this.add(new NumberSetting<>("Size", 5, 1, 20));
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.5F, 0.5F, 4.0F));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(90, 200, 255, 200)));
      this.waypoints = new ArrayList<>();
   }

   @Override
   public void onEnable() {
      this.waypointIndex = 0;
      this.waypointTicks = 0;
      this.waypoints.clear();
      LocalPlayer player = ClientAccess.mc().player;
      if (player != null) {
         this.buildWaypoints(player.position());
      }
   }

   @Override
   public void onDisable() {
      this.waypointIndex = 0;
      this.waypointTicks = 0;
      this.waypoints.clear();
      // The forward override requested on the last tick may still be pending
      // and would be applied once after the module is already off.
      ClientContext.inputOverrides.requestReset();
   }

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      // Waypoints are world coordinates captured where the module was enabled.
      // Keeping them across a world switch made the player walk toward the old
      // server's positions (each skipped only after its 200-tick timeout); the
      // tick handler rebuilds the spiral around the new position when empty.
      this.waypointIndex = 0;
      this.waypointTicks = 0;
      this.waypoints.clear();
   }

   private void buildWaypoints(Vec3 origin) {
      this.waypoints.add(origin);
      int legs = this.sizeSetting.getValue() * 4;
      int legLength = 1;
      double offsetX = 0.0D;
      double offsetZ = 0.0D;

      for (int leg = 0; leg < legs; leg++) {
         int[] direction = SPIRAL_DIRECTIONS[leg % SPIRAL_DIRECTIONS.length];
         for (int step = 0; step < legLength; step++) {
            offsetX += direction[0] * LEG_SPACING_BLOCKS;
            offsetZ += direction[1] * LEG_SPACING_BLOCKS;
            this.waypoints.add(new Vec3(origin.x + offsetX, origin.y, origin.z + offsetZ));
         }

         if (leg % 2 == 1) {
            legLength++;
         }
      }
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (this.waypoints.size() < 2 || ClientAccess.mc().options.hideGui) {
         return;
      }

      Vec3 camera = ClientAccess.mc().gameRenderer.getMainCamera().position();
      int color = this.colorSetting.getValue().getRGB();
      LineMeshRenderer.begin(event, this.lineWidthSetting.getValue());

      for (int index = 1; index < this.waypoints.size(); index++) {
         Vec3 from = this.waypoints.get(index - 1);
         Vec3 to = this.waypoints.get(index);
         if (from.distanceToSqr(camera) > RENDER_DISTANCE_SQUARED && to.distanceToSqr(camera) > RENDER_DISTANCE_SQUARED) {
            continue;
         }
         LineMeshRenderer.addLine(from, to, color);
      }

      LineMeshRenderer.draw();
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }

      LocalPlayer player = ClientAccess.mc().player;
      if (this.waypoints.isEmpty()) {
         this.buildWaypoints(player.position());
         this.waypointIndex = 0;
         this.waypointTicks = 0;
      }
      if (this.waypointIndex >= this.waypoints.size()) {
         return;
      }

      Vec3 waypoint = this.waypoints.get(this.waypointIndex);
      float[] rotations = RotationManager.getRotationsToPosition(waypoint);
      player.setYRot(rotations[0]);
      ClientContext.inputOverrides.requestForwardMovement(1.0F);
      ClientContext.inputOverrides.requestForward(true);
      if (Vec3Utils.horizontalDistance(player.position(), waypoint) < WAYPOINT_REACHED_DISTANCE) {
         this.waypointIndex++;
         this.waypointTicks = 0;
      } else if (++this.waypointTicks >= WAYPOINT_TIMEOUT_TICKS) {
         // A waypoint inside a wall or behind an obstacle is unreachable;
         // skip it instead of stalling the spiral forever.
         this.waypointIndex++;
         this.waypointTicks = 0;
      }
   }
}
