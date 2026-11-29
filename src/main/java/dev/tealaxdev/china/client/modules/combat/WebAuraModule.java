package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.modules.PlacementModule;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.managers.MovementPredictionManager;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.movement.LandingPredictor;
//#endif
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.exploit.MultiTaskModule;
import dev.tealaxdev.china.client.modules.player.SpeedMineModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WebAuraModule extends PlacementModule {
   private static MultiTaskModule multiTask;
   private static SpeedMineModule speedMine;
//#if MC_1_21_11
//#else

   private static MultiTaskModule getMultiTask() {
      if (multiTask == null) {
         multiTask = ClientContext.getModule(MultiTaskModule.class);
      }
      return multiTask;
   }

   private static SpeedMineModule getSpeedMine() {
      if (speedMine == null) {
         speedMine = ClientContext.getModule(SpeedMineModule.class);
      }
      return speedMine;
   }
//#endif
   private final Setting<Float> rangeSetting;
   private final Setting<Boolean> alternativeSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Boolean> ignoreHoleSetting;
   private final Setting<Boolean> onlyFishSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Boolean> selfSafetySetting;
   private final Setting<Boolean> extrapolationSetting;
   private final Setting<Integer> ticksSetting;
//#if MC_1_21_11
//#else
   private final Setting<Boolean> landingSetting;
//#endif
   private final Setting<Boolean> positionsSetting;
   private final Setting<Boolean> headSetting;
   private final Setting<Boolean> legsSetting;
   private Player target;

   @Override
   protected boolean disableForJumpOrSleep() {
      return false;
   }

   private Vec3 getTargetPoint(Player target) {
      AABB bounds = target.getBoundingBox();

      if (this.extrapolationSetting.getValue()) {
         MovementPredictionManager extrapolatorSnapshot = ClientContext.movementPredictionManager;

         int extrapolationTicks = BoundingBoxUtils.getPredictionTicks(this.ticksSetting);

         bounds = extrapolatorSnapshot.getPredictedBoundingBox(target, extrapolationTicks);
      }

      return BoundingBoxUtils.getBottomCenter(bounds);
   }

   @Override

   protected InventoryUtils.SwapSlot findPlacementSwapSlot() {
      return InventoryUtils.findSwapSlot(Items.COBWEB, this.alternativeSetting.getValue());
   }

//#if MC_1_21_11
   static {
      multiTask = (MultiTaskModule)ClientContext.getModule(MultiTaskModule.class);
      speedMine = (SpeedMineModule)ClientContext.getModule(SpeedMineModule.class);
   }

//#else
//#endif
   @Override
   public String getInfo() {
      if (this.target != null) {
         return this.target.getGameProfile().name();
      } else {
         return null;
      }
   }

   private boolean isSafeForSelf(BlockPos position) {
//#if MC_1_21_11
//#else
      // Self off: never place into a position that intersects our own player,
      // even when the legacy SelfSafety extrapolation check is disabled.
//#endif
      AABB placementBounds = new AABB(position);
      if (!this.selfSetting.getValue()) {
         return !ClientAccess.cnclientMinecraft.player.getBoundingBox().intersects(placementBounds);
      }

      if (!this.selfSafetySetting.getValue()) {
         return true;
      }

      AABB boundsSnapshot = ClientAccess.cnclientMinecraft.player.getBoundingBox();
      boolean intersectsSelf = boundsSnapshot.intersects(placementBounds);

      if (this.extrapolationSetting.getValue()) {
         Integer ticks = this.ticksSetting.getValue();

         for (int remainingTicks = ticks; remainingTicks >= 0; remainingTicks--) {
            MovementPredictionManager extrapolatorSnapshot = ClientContext.movementPredictionManager;
            LocalPlayer playerSnapshot = ClientAccess.cnclientMinecraft.player;
            boundsSnapshot = extrapolatorSnapshot.getPredictedBoundingBox(playerSnapshot, remainingTicks);
            if (boundsSnapshot.intersects(placementBounds)) {
               intersectsSelf = true;
               break;
            }
         }
      }

      return !intersectsSelf;
   }

   @Override
//#if MC_1_21_11

//#else
//#endif
   protected void onPlacementAttempt(BlockPos position, boolean ignoredResult) {
//#if MC_1_21_11
      if (speedMine != null && position != null && position.equals(speedMine.getRebreakPos())) {
         SpeedMineModule.clearRebreakAndReset(speedMine);
//#else
      SpeedMineModule sm = getSpeedMine();
      if (sm != null && position != null && position.equals(sm.getRebreakPos())) {
         SpeedMineModule.clearRebreakAndReset(sm);
//#endif
      }
   }


   protected Player findNearestTarget() {
      Optional<AbstractClientPlayer> selectedSnapshot = ClientAccess.cnclientMinecraft.level.players().stream().filter(
            (Predicate<AbstractClientPlayer>)candidate -> {
               if (this.ignoreHoleSetting.getValue()) {
                  HoleManager holeTrackerSnapshot = ClientContext.holeManager;

                  BlockPos holePositionSnapshot = PlayerStateUtils.getRoundedBlockPosition(
                     (net.minecraft.world.entity.LivingEntity)(candidate));

                  if (holeTrackerSnapshot.intersectsHole(holePositionSnapshot)) {
                     return false;
                  }
               }

               if (this.onlyFishSetting.getValue()) {
                  if (!candidate.isVisuallySwimming()) {
                     return false;
                  }
               }
               if (candidate == ClientAccess.cnclientMinecraft.player) {
                  return false;
               }

               String candidateName = candidate.getName().getString();

               GameProfile profile = ClientAccess.cnclientMinecraft.player.getGameProfile();
               if (Objects.equals(candidateName, profile.name())) {
                  return false;
               }

               SocialRegistry friendManagerSnapshot = ClientContext.socialRegistry;
               String friendNameSnapshot = candidate.getName().getString();

               if (friendManagerSnapshot.isFriendName(friendNameSnapshot)) {
                  return false;
               }
               if (!candidate.isAlive()) {
                  return false;
               }
               if (candidate.isDeadOrDying()) {
                  return false;
               }

               if (this.ignoreNakedsSetting.getValue()) {
                  if (!PlayerStateUtils.hasArmor(candidate)) {
                     return false;
                  }
               }

               double distance = this.getTargetPoint(candidate).distanceTo(ClientAccess.cnclientMinecraft.player.getEyePosition());

               Float range = this.rangeSetting.getValue();
               return distance <= range.floatValue();
            }
      ).min(
         Comparator.comparing((Function<AbstractClientPlayer, Double>)candidate -> {
            LocalPlayer distancePlayer = ClientAccess.cnclientMinecraft.player;

            double squaredDistance = candidate.distanceToSqr(distancePlayer);
            return squaredDistance;
         })
      );
      return selectedSnapshot.orElse(null);
   }

   @Override
//#if MC_1_21_11

//#else
//#endif
   public List getPlacementPositions() {
//#if MC_1_21_11
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.player == null) {
         return Collections.emptyList();
      }
//#else
      if (this.isWorldUnavailable() || ClientAccess.cnclientMinecraft.player == null) {
         return Collections.emptyList();
      }
//#endif
      this.target = this.findNearestTarget();
      if (this.target != null) {
//#if MC_1_21_11
         if (multiTask == null || !multiTask.shouldPauseModule(this)) {
            ArrayList positions = new ArrayList();
//#else
         MultiTaskModule mt = getMultiTask();
         if (mt != null && mt.shouldPauseModule(this)) {
            return Collections.emptyList();
         }
         ArrayList positions = new ArrayList();
//#endif

            AABB bounds = this.target.getBoundingBox();

            if (this.extrapolationSetting.getValue()) {
               MovementPredictionManager extrapolatorSnapshot = ClientContext.movementPredictionManager;
               Player targetSnapshot = this.target;
               Setting<Integer> ticksSettingSnapshot = this.ticksSetting;

               int extrapolationTicks = BoundingBoxUtils.getPredictionTicks(ticksSettingSnapshot);

               bounds = extrapolatorSnapshot.getPredictedBoundingBox(targetSnapshot, extrapolationTicks);
            }

//#if MC_1_21_11
            BlockPos basePosition = BlockPos.containing(
               BoundingBoxUtils.getBottomCenter(bounds)
            );
//#else
            BlockPos landingPosition = null;
            if (this.landingSetting.getValue() && (!this.target.onGround() || this.target.isFallFlying())) {
               landingPosition = LandingPredictor.predictFeetBlock(this.target);
            }
            BlockPos basePosition = landingPosition != null
               ? landingPosition
               : BlockPos.containing(BoundingBoxUtils.getBottomCenter(bounds));
//#endif

            if (this.legsSetting.getValue()) {
//#if MC_1_21_11
               double minimumY = bounds.minY;
               if (minimumY - basePosition.getY()
                  <= MathConstants.ONE_HALF) {
                  positions.add(basePosition.below());
//#else
               if (landingPosition != null) {
//#endif
                  positions.add(basePosition);
//#if MC_1_21_11
//#else
               } else {
                  double minimumY = bounds.minY;
                  if (minimumY - basePosition.getY() <= MathConstants.ONE_HALF) {
                     positions.add(basePosition.below());
                     positions.add(basePosition);
                  }
//#endif
               }
            }

            if (this.headSetting.getValue()) {
               positions.add(basePosition.above());
            }

            positions.removeIf((Predicate<BlockPos>)candidatePosition -> {
               if (!WorldUtils.isPlacementOccupied(candidatePosition)) {
                  FluidState fluid = ClientAccess.cnclientMinecraft.level.getFluidState(candidatePosition);
                  if (fluid.isEmpty()) {
                     if (this.isSafeForSelf(candidatePosition)) {
                        return false;
                     }
                  }
               }

               return true;
            });
//#if MC_1_21_11
//#else
            Vec3 eyePosition = ClientAccess.cnclientMinecraft.player.getEyePosition();
            positions.removeIf((Predicate<BlockPos>)candidatePosition ->
               !WorldUtils.canSee(eyePosition, candidatePosition.getCenter())
            );
//#endif
            return positions;
         }
//#if MC_1_21_11
//#else

         return Collections.emptyList();
//#endif
      }

//#if MC_1_21_11
      return Collections.emptyList();
   }

//#else
//#endif
   public static void bindModules(ModuleRegistry modules) {
      multiTask = (MultiTaskModule)modules.getModule(
         MultiTaskModule.class
      );
      speedMine = (SpeedMineModule)modules.getModule(
         SpeedMineModule.class
      );
   }

   public WebAuraModule() {
      super("WebAura", "Traps your enemies with cobwebs.", ModuleCategory.COMBAT, new String[]{"autoweb"});
      this.alternativeSetting = this.add(new BooleanSetting("Alternative", false));
      this.rangeSetting = this.add(new NumberSetting<>("Range", 5.0F, 0.0F, 6.0F).withUnit("m"));
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false));
      this.ignoreHoleSetting = this.add(new BooleanSetting("IgnoreHole", false));
      this.onlyFishSetting = this.add(new BooleanSetting("OnlyFish", false));
      this.selfSetting = this.add(new BooleanSetting("Self", false));
      this.selfSafetySetting = this.add(new BooleanSetting("SelfSafety", false));
      this.extrapolationSetting = this.add(new BooleanSetting("Extrapolation", true).markVisibilityDependency());
      this.ticksSetting = this.add(new NumberSetting<>("Ticks", 4, 0, 8)
         .setBoundaryLabel("Auto", SettingLabelCondition.MIN).dependsOn(this.extrapolationSetting));
//#if MC_1_21_11
//#else
      this.landingSetting = this.add(new BooleanSetting("Landing", true));
//#endif
      this.positionsSetting = this.add(new BooleanSetting("Positions", false).markAsGroup());
      this.headSetting = this.add(new BooleanSetting("Head", false).dependsOn(this.positionsSetting));
      this.legsSetting = this.add(new BooleanSetting("Legs", true).dependsOn(this.positionsSetting));
      this.placementJumpSetting.setValue(false);
      this.placementAttackSetting.setValue(false);
      this.unregister(this.placementAutoDisableSetting);
      this.unregister(this.placementJumpSetting);
      this.unregister(this.placementChorusSetting);
      this.unregister(this.placementPearlSetting);
      this.unregister(this.placementAttackSetting);
   }
}

