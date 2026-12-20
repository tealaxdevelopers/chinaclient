package dev.tealaxdev.china.client.modules.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ConnectScreenConnectEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.MeshBuffer;
import dev.tealaxdev.china.client.render.MeshDrawContext;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.WorldBoxRenderer;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class TrajectoriesModule extends Module {
   private static final int MAX_SIMULATION_TICKS = 400;
   private static final int MAX_TRACKED_PROJECTILES = 256;
   private final ProjectileTrajectorySimulator simulator = new ProjectileTrajectorySimulator();
   private final Setting<Float> lineWidthSetting;
   private final Setting<Shape> shapeSetting;
   private final Setting<Boolean> onlyOwnSetting;
   private final Setting<Boolean> predictSetting;
   private final Setting<Boolean> airborneSetting;
   private final Setting<Boolean> trailSetting;
   private final Setting<Integer> trailLengthSetting;
   private final Setting<Color> colorSetting;
   protected final Setting<Boolean> bowSetting;
   protected final Setting<Boolean> crossbowSetting;
   protected final Setting<Boolean> tridentSetting;
   protected final Setting<Boolean> pearlsSetting;
   protected final Setting<Boolean> expSetting;
   protected final Setting<Boolean> othersSetting;
   private final Map<Integer, List<Vec3>> trailsByEntityId = new LinkedHashMap<>();
   private final ElapsedTimer trailSampleTimer = new ElapsedTimer();
   private ClientLevel trailLevel;
   private Vec3 previousPlayerVelocity = Vec3.ZERO;
   private float previousBowPower;

   public TrajectoriesModule() {
      super("Trajectories", "Draws trajectories for projectiles and bows.", ModuleCategory.RENDER, new String[0]);
      this.lineWidthSetting = this.add(new NumberSetting<>("LineWidth", 1.0F, 0.1F, 5.0F));
      this.shapeSetting = this.add(new EnumSetting<>("Shape", Shape.LINE));
      this.onlyOwnSetting = this.add(new BooleanSetting("OnlyOwn", true));
      this.predictSetting = this.add(new BooleanSetting("Predict", true));
      this.airborneSetting = this.add(new BooleanSetting("Airborne", false).markVisibilityDependency());
      this.trailSetting = this.add(new BooleanSetting("Trail", true).dependsOn(this.airborneSetting));
      this.trailLengthSetting = this.add(new NumberSetting<>("TrailLength", 100, 5, 400)
         .dependsOn(this.airborneSetting, this.trailSetting));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-1312974337, true)));
      Setting<Boolean> targets = this.add(new BooleanSetting("Targets", false).markAsGroup().markVisibilityDependency());
      this.bowSetting = this.add(new BooleanSetting("Bow", true).dependsOn(targets));
      this.crossbowSetting = this.add(new BooleanSetting("Crossbow", true).dependsOn(targets));
      this.tridentSetting = this.add(new BooleanSetting("Trident", true).dependsOn(targets));
      this.pearlsSetting = this.add(new BooleanSetting("Pearls", true).dependsOn(targets));
      this.expSetting = this.add(new BooleanSetting("Exp", true).dependsOn(targets));
      this.othersSetting = this.add(new BooleanSetting("Others", true).dependsOn(targets));
      this.trailSetting.setChangeCallback(this.trailsByEntityId::clear);
      this.trailLengthSetting.setChangeCallback(this.trailsByEntityId::clear);
      this.airborneSetting.setChangeCallback(this.trailsByEntityId::clear);
      this.setDrawn(false);
   }

   private boolean shouldTraceEntity(Entity entity) {
      Player localPlayer = ClientAccess.mc().player;
      if (entity instanceof Player) {
         return this.predictSetting.getValue()
            && (entity == localPlayer || !this.onlyOwnSetting.getValue());
      }
      if (!(entity instanceof Projectile projectile) || entity instanceof WitherSkull
         || !this.airborneSetting.getValue()) return false;
      if (this.onlyOwnSetting.getValue() && projectile.getOwner() != localPlayer) return false;
      if (entity instanceof ThrownEnderpearl) return this.pearlsSetting.getValue();
      if (entity instanceof ThrownExperienceBottle) return this.expSetting.getValue();
      if (entity instanceof ThrownTrident) return this.tridentSetting.getValue();
      if (entity instanceof AbstractArrow) return this.bowSetting.getValue() || this.crossbowSetting.getValue();
      return this.othersSetting.getValue();
   }

   private InteractionHand getLaunchHand(Player player) {
      // The item actually in use decides the hand: an enabled projectile in
      // the other hand must not override a bow/trident that is being drawn.
      if (player.isUsingItem()) {
         return player.getUsedItemHand();
      }
      if (this.simulator.isEnabledProjectileItem(player.getMainHandItem().getItem())) {
         return InteractionHand.MAIN_HAND;
      }
      if (this.simulator.isEnabledProjectileItem(player.getOffhandItem().getItem())) {
         return InteractionHand.OFF_HAND;
      }
      return null;
   }

   @EventHandler
   private void onWorldRender(WorldRenderEvent.Main event) {
      if (this.isWorldUnavailable()) return;
      ClientLevel level = ClientAccess.mc().level;
      this.refreshTrailLevel(level);
      boolean sampleTrail = this.trailSampleTimer.hasElapsedAndReset(25L);
      List<TrajectoryPath> paths = new ArrayList<>();
      for (Entity entity : level.entitiesForRendering()) {
         if (!this.shouldTraceEntity(entity)) continue;
         boolean predicted = entity instanceof Player;
         if (entity instanceof Projectile projectile) {
            if (!this.simulator.initializeFromProjectile(projectile, event.getPartialTick())) continue;
         } else if (entity instanceof Player player) {
            InteractionHand launchHand = this.getLaunchHand(player);
            if (launchHand == null) continue;
            ItemStack stack = player.getItemInHand(launchHand);
            if (!this.simulator.initializeFromItem(player, stack, 0.0D, true, event.getPartialTick())) continue;
         }
         TrajectoryPath path = new TrajectoryPath(entity, predicted);
         path.simulate();
         if (!predicted && this.trailSetting.getValue()) {
            path.trail = this.sampleTrail(entity, sampleTrail, event.getPartialTick());
         }
         paths.add(path);
      }
      if (paths.isEmpty()) return;
      Color color = this.colorSetting.getValue();
      float lineWidth = this.lineWidthSetting.getValue();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH);
      RenderType previousRenderType = MeshDrawContext.getRenderType();
      try {
         for (TrajectoryPath path : paths) path.render(event, buffer, color, lineWidth);
      } finally {
         try {
            MeshDrawContext.setRenderType(ClientRenderTypes.worldLines());
            MeshBuffer.draw(buffer);
         } finally {
            MeshDrawContext.setRenderType(previousRenderType);
         }
      }
   }

   private List<Vec3> sampleTrail(Entity entity, boolean sample, float partialTick) {
      int id = entity.getId();
      List<Vec3> trail = this.trailsByEntityId.get(id);
      if (trail == null) {
         if (this.trailsByEntityId.size() >= MAX_TRACKED_PROJECTILES) {
            this.trailsByEntityId.remove(this.trailsByEntityId.keySet().iterator().next());
         }
         trail = new ArrayList<>();
         this.trailsByEntityId.put(id, trail);
      }
      if (sample) trail.add(entity.getPosition(partialTick));
      int limit = Math.max(5, Math.min(400, this.trailLengthSetting.getValue()));
      while (trail.size() > limit) trail.removeFirst();
      return trail;
   }

   private void refreshTrailLevel(ClientLevel level) {
      if (this.trailLevel != level) {
         this.trailsByEntityId.clear();
         this.trailLevel = level;
      }
      this.trailsByEntityId.keySet().removeIf(id -> level.getEntity(id) == null);
   }

   @Override
   public void onDisable() {
      this.trailsByEntityId.clear();
      this.trailLevel = null;
      this.previousPlayerVelocity = Vec3.ZERO;
      this.previousBowPower = 0.0F;
   }

   @EventHandler
   private void onConnectScreenConnectEvent(ConnectScreenConnectEvent event) {
      this.onDisable();
   }

   @EventHandler
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      if (this.isWorldUnavailable()) return;
      Player player = ClientAccess.mc().player;
      this.previousPlayerVelocity = player.getDeltaMovement();
      this.previousBowPower = player.isUsingItem() && player.getUseItem().getItem() instanceof BowItem
         ? BowItem.getPowerForTime(player.getTicksUsingItem()) : 0.0F;
      this.refreshTrailLevel(ClientAccess.mc().level);
   }

   public Vec3 getPreviousPlayerVelocity() {
      return this.previousPlayerVelocity;
   }

   public float getPreviousBowPower() {
      return this.previousBowPower;
   }

   private final class TrajectoryPath {
      private final List<Vec3> points = new ArrayList<>();
      private final Entity source;
      private final boolean predicted;
      private List<Vec3> trail = Collections.emptyList();
      private AABB blockHitBounds;
      private Entity hitEntity;

      private TrajectoryPath(Entity source, boolean predicted) {
         this.source = source;
         this.predicted = predicted;
      }

      private void simulate() {
         this.appendPosition();
         for (int tick = 0; tick < MAX_SIMULATION_TICKS; tick++) {
            HitResult hit = TrajectoriesModule.this.simulator.step();
            if (hit != null) {
               if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
                  this.blockHitBounds = new AABB(hit.getLocation(), hit.getLocation());
                  Direction.Axis axis = blockHit.getDirection().getAxis();
                  this.blockHitBounds = this.blockHitBounds.inflate(axis == Direction.Axis.X ? 0.0D : 0.25D,
                     axis == Direction.Axis.Y ? 0.0D : 0.25D, axis == Direction.Axis.Z ? 0.0D : 0.25D);
                  this.points.add(hit.getLocation());
               } else if (hit instanceof EntityHitResult entityHit) {
                  this.hitEntity = entityHit.getEntity();
                  this.points.add(hit.getLocation());
               }
               break;
            }
            this.appendPosition();
         }
      }

      private void appendPosition() {
         this.points.add(new Vec3(TrajectoriesModule.this.simulator.position.x,
            TrajectoriesModule.this.simulator.position.y, TrajectoriesModule.this.simulator.position.z));
      }

      private void render(WorldRenderEvent.Main event, BufferBuilder buffer, Color color, float lineWidth) {
         PoseStack poses = event.getPoseStack();
         if (this.predicted && this.source == ClientAccess.mc().player
            && ClientAccess.mc().options.getCameraType() == CameraType.FIRST_PERSON) {
            poses = new PoseStack();
            RenderUtils.applyInverseViewBobbing(poses, event.getPartialTick());
            RenderUtils.applyCameraRotation(poses);
         }
         Vec3 last = this.drawPolyline(poses, buffer, this.trail, null, color.getRGB(), lineWidth, Shape.LINE);
         this.drawPolyline(poses, buffer, this.points, last, color.getRGB(), lineWidth,
            TrajectoriesModule.this.shapeSetting.getValue());
         if (this.blockHitBounds != null) {
            WorldBoxRenderer.fillBox(poses, this.blockHitBounds, ColorUtils.withAlpha(color, 60));
            WorldBoxRenderer.outlineBox(poses, this.blockHitBounds, color, lineWidth);
         }
         if (this.hitEntity != null && this.source == ClientAccess.mc().player) {
            AABB bounds = BoundingBoxUtils.getRenderBounds(this.hitEntity, event.getPartialTick());
            WorldBoxRenderer.fillBox(poses, bounds, ColorUtils.withAlpha(color, 60));
         }
      }

      private Vec3 drawPolyline(PoseStack poses, BufferBuilder buffer, List<Vec3> path, Vec3 previous, int color, float lineWidth, Shape shape) {
         int index = 0;
         for (Vec3 point : path) {
            if (previous != null) {
               switch (shape) {
                  case LINE -> RenderUtils.INSTANCE.addWorldLine(poses, buffer, previous, point, lineWidth, color, color);
                  case DOTS -> {
                     if (index % 4 == 0) this.drawDot(poses, buffer, point, lineWidth, color);
                  }
                  case ARROWS -> {
                     RenderUtils.INSTANCE.addWorldLine(poses, buffer, previous, point, lineWidth, color, color);
                     if (index % 6 == 0) this.drawArrowHead(poses, buffer, previous, point, lineWidth, color);
                  }
               }
            }
            previous = point;
            index++;
         }
         return previous;
      }

      private void drawDot(PoseStack poses, BufferBuilder buffer, Vec3 point, float lineWidth, int color) {
         double size = 0.06D;
         RenderUtils.INSTANCE.addWorldLine(poses, buffer, point.add(-size, 0.0D, 0.0D), point.add(size, 0.0D, 0.0D), lineWidth, color, color);
         RenderUtils.INSTANCE.addWorldLine(poses, buffer, point.add(0.0D, -size, 0.0D), point.add(0.0D, size, 0.0D), lineWidth, color, color);
      }

      private void drawArrowHead(PoseStack poses, BufferBuilder buffer, Vec3 from, Vec3 to, float lineWidth, int color) {
         Vec3 direction = to.subtract(from);
         if (direction.lengthSqr() < 1.0E-6D) return;
         direction = direction.normalize();
         Vec3 side = direction.cross(new Vec3(0.0D, 1.0D, 0.0D));
         if (side.lengthSqr() < 1.0E-6D) {
            side = direction.cross(new Vec3(1.0D, 0.0D, 0.0D));
         }
         side = side.normalize().scale(0.12D);
         Vec3 back = to.subtract(direction.scale(0.18D));
         RenderUtils.INSTANCE.addWorldLine(poses, buffer, to, back.add(side), lineWidth, color, color);
         RenderUtils.INSTANCE.addWorldLine(poses, buffer, to, back.subtract(side), lineWidth, color, color);
      }
   }

   public enum Shape implements NamedEntry {
      LINE("Line"), DOTS("Dots"), ARROWS("Arrows");

      private final String name;

      Shape(String name) {
         this.name = name;
      }

      @Override
      public String getName() {
         return this.name;
      }
   }
}
