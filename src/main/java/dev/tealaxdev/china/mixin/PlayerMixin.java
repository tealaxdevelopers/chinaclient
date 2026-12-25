package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.authlib.GameProfile;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.modules.misc.SocialEntry;
import dev.tealaxdev.china.client.managers.PlayerTickExecutor;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.world.BlockInteractionUtils;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.commands.FakeplayerCommand;
import dev.tealaxdev.china.client.modules.movement.NoPushModule;
import dev.tealaxdev.china.client.events.PlayerAttackEvent;
import dev.tealaxdev.china.client.events.PlayerIsStayingOnGroundSurfaceEvent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.scaffoldModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.sprintModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.reachModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.noSlowModule;
import static dev.tealaxdev.china.client.bootstrap.MixinModuleBindings.speedMineModule;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements PlayerState {
   @Unique
   private long lastCrawlingTime;
   @Unique
   private long lastEatingTime;
   @Unique
   private SocialRole socialRole;
   @Unique
   private boolean nextToWall;
   @Unique
   private int lastAttackedTicksServer;
   @Unique
   private FloatAnimation healthAnimation;

   @Shadow
   public abstract Abilities getAbilities();

   protected PlayerMixin(EntityType entityType, Level level) {
      super(entityType, level);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
//#if MC_1_21_5
   private void initializePlayerState(
      Level level, net.minecraft.core.BlockPos pos, float yRot, GameProfile profile, CallbackInfo callback
   ) {
//#else
   private void initializePlayerState(
      Level level, GameProfile profile, CallbackInfo callback
   ) {
//#endif
      this.healthAnimation = new FloatAnimation();
      this.healthAnimation
         .setValue(
            EntityUtils.getHealthFraction(this)
         );

      if (ClientContext.socialRegistry != null) {
         for (Object entry : (List)ClientContext.socialRegistry.getRegistry()) {
            SocialEntry socialEntry = (SocialEntry)entry;
            if (profile.name().equalsIgnoreCase(socialEntry.getName())) {
               this.cnclient$setRole(socialEntry.role());
               break;
            }
         }
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void updatePlayerState(CallbackInfo callback) {
      this.healthAnimation
         .setTarget(
            EntityUtils.getHealthFraction(this), 100L
         );
      if (this.getBoundingBox().getYsize() < 1.0) {
         this.lastCrawlingTime = System.currentTimeMillis();
      }

      this.nextToWall = !this.level()
         .noCollision(this.getBoundingBox().inflate(1.0E-4, 0.0, 1.0E-4));
      if (!this.isUsingItem()
         || this.getItemUseProgress(this.getUseItem(), this) > 1.0F) {
         this.lastEatingTime = System.currentTimeMillis();
      }
   }

   @Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
   private void onIsStayingOnGroundSurface(CallbackInfoReturnable<Boolean> callback) {
      // Entity.move() runs this for every player entity. Without the local
      // player guard a SafeWalk/Scaffold cancellation would also rewrite the
      // client-side edge simulation of other players and desync them.
      if (ClientAccess.isLocalPlayer(this)) {
         PlayerIsStayingOnGroundSurfaceEvent event = new PlayerIsStayingOnGroundSurfaceEvent();
         ClientAccess.eventBus
            .post(event);
         if (event.isCancelled()) {
            callback.setReturnValue(true);
         }
      }
   }

   @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasEffect(Lnet/minecraft/core/Holder;)Z"))
   private boolean cnclient$airMineIgnoreMiningFatigue(boolean original) {
      return this.cnclient$isAirMineActive() ? false : original;
   }

   @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
   private boolean cnclient$airMineIgnoreUnderwater(boolean original) {
      return this.cnclient$isAirMineActive() ? false : original;
   }

   @ModifyExpressionValue(method = "getDestroySpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
   private boolean cnclient$airMineIgnoreAirborne(boolean original) {
      return this.cnclient$isAirMineActive() ? true : original;
   }

   @Unique
   private boolean cnclient$isAirMineActive() {
      return speedMineModule != null && speedMineModule.isAirMineGroundClaimed();
   }

   @ModifyExpressionValue(method = "maybeBackOffFromEdge", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;maxUpStep()F"))
   private float modifySafeWalkStepHeight(float originalHeight) {
      if (ClientAccess.mc().player == null) {
         return originalHeight;
      }

      if (!scaffoldModule.isToggled() || !scaffoldModule.safeWalkSetting.getValue()) {
         return originalHeight;
      }
      Item heldItem = ClientAccess.mc().player.getItemInHand(InteractionHand.MAIN_HAND).getItem();
      if (!(heldItem instanceof BlockItem blockItem)) {
         return originalHeight;
      }
      VoxelShape collisionShape = blockItem.getBlock().defaultBlockState().getCollisionShape(
         ClientAccess.mc().level, BlockPos.ZERO
      );
      return collisionShape != null && !collisionShape.isEmpty() ? (float)collisionShape.bounds().getYsize() : originalHeight;
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   public void onAttackPre(Entity target, CallbackInfo callback) {
      PlayerAttackEvent event = new PlayerAttackEvent(EventStage.Pre, target);
      ClientAccess.eventBus
         .post(event);
      if (event.isCancelled()) {
         callback.cancel();
      }
   }

   @Inject(method = "attack", at = @At("TAIL"))
   private void onAttackPost(Entity attackedEntity, CallbackInfo callback) {
      PlayerAttackEvent event = new PlayerAttackEvent(EventStage.Post, attackedEntity);
      ClientAccess.eventBus
         .post(event);
   }

//#if MC_1_21_8
   @WrapWithCondition(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
//#else
   @WrapWithCondition(method = "causeExtraKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
//#endif
   private boolean allowAttackMovementSlowdown(Player player, Vec3 movement) {
      return !sprintModule.isToggled()
         || !sprintModule.keepSetting.getValue();
   }

//#if MC_1_21_8
   @WrapWithCondition(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V"))
//#else
   @WrapWithCondition(method = "causeExtraKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V"))
//#endif
   private boolean allowAttackSprintReset(Player player, boolean sprinting) {
      return !sprintModule.isToggled()
         || !sprintModule.keepSetting.getValue();
   }

//#if MC_1_21_8
   @WrapWithCondition(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V", ordinal = 0))
//#else
   @WrapWithCondition(method = "causeExtraKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"))
//#endif
   private boolean allowSimulatedPlayerKnockback(
      LivingEntity entity, double strength, double directionX, double directionZ
   ) {
      return !((Object)this instanceof FakeplayerCommand.SimulatedPlayer)
         || entity != ClientAccess.mc().player;
   }

   @Inject(method = "entityInteractionRange", at = @At("HEAD"), cancellable = true)
   private void overrideEntityInteractionRange(CallbackInfoReturnable<Double> callback) {
      if (reachModule.isToggled()) {
         callback.setReturnValue(
            (reachModule.modifierSetting.getValue())
               .doubleValue()
         );
      }
   }

   @Inject(method = "blockInteractionRange", at = @At("HEAD"), cancellable = true)
   private void overrideBlockInteractionRange(CallbackInfoReturnable<Double> callback) {
      if (reachModule.isToggled()) {
         callback.setReturnValue(
            (reachModule.modifierSetting.getValue())
               .doubleValue()
         );
      }
   }

   @Inject(method = "isSecondaryUseActive", at = @At("HEAD"), cancellable = true)
   private void forceSecondaryUseWhilePlacing(CallbackInfoReturnable<Boolean> callback) {
      if (BlockInteractionUtils.isPlacingBlock) {
         callback.setReturnValue(true);
      }
   }

   @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
   private void cancelLiquidPush(CallbackInfoReturnable<Boolean> callback) {
      if (!ClientAccess.isLocalPlayer(this)) {
         return;
      }
      NoPushModule noPush = ClientContext.getModule(NoPushModule.class);
      if (noPush != null && noPush.isToggled() && noPush.liquidPushSetting.getValue()) {
         callback.setReturnValue(false);
      }
   }

//#if MC_1_21_8
   @Inject(method = "resetAttackStrengthTicker", at = @At("HEAD"))
//#else
   @Inject(method = "resetOnlyAttackStrengthTicker", at = @At("HEAD"))
//#endif
   private void resetServerAttackTicks(CallbackInfo callback) {
      this.cnclient$resetLastAttackedServer();
   }

   @Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;attackStrengthTicker:I", ordinal = 0, opcode = 180))
   private void incrementServerAttackTicks(CallbackInfo callback) {
      if (!PlayerTickExecutor.isRunningExtraTick()) {
         this.lastAttackedTicksServer++;
      }
   }

   @ModifyReturnValue(method = "getSpeed", at = @At("RETURN"))
   private float applyNoSlowWalkingSpeed(float originalSpeed) {
      if (!this.level().isClientSide()) {
         return originalSpeed;
      }

      // NoSlow only manages the local player's movement. Boosting the speed
      // of every simulated remote player also rewrites their client-side
      // movement, which desyncs them from the server (same rule as
      // SlimeBlockMixin/WebBlockMixin).
      if (!ClientAccess.isLocalPlayer(this)) {
         return originalSpeed;
      }

      if (!noSlowModule.isToggled() || !noSlowModule.slownessSetting.getValue()) {
         return originalSpeed;
      }
      float walkingSpeed = this.getAbilities().getWalkingSpeed();
      if (originalSpeed >= walkingSpeed) {
         return originalSpeed;
      }
      return this.isSprinting() ? walkingSpeed * 1.3000001F : walkingSpeed;
   }

   @Override
   public long cnclient$getLastEatingTime() {
      return this.lastEatingTime;
   }

   @Override
   public SocialRole cnclient$getRole() {
      return this.socialRole;
   }

   @Override
   public void cnclient$setRole(SocialRole role) {
      this.socialRole = role;
   }

   @Override
   public float cnclient$getHealthFactor() {
      return this.healthAnimation
         .getValue();
   }

   @Override
   public boolean cnclient$isNextToWall() {
      return this.nextToWall;
   }

   @Override
   public boolean cnclient$wasCrawling() {
      return System.currentTimeMillis() - this.lastCrawlingTime <= 150L;
   }

   @Override
   public int cnclient$getLastAttackedTicksServer() {
      return this.lastAttackedTicksServer;
   }

   @Override
   public void cnclient$resetLastAttackedServer() {
      this.lastAttackedTicksServer = 0;
   }

}
