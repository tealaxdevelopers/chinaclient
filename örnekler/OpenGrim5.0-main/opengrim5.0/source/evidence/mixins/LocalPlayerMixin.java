 

















package grim.mixins;

import a.BJ;
import a.Dr;
import a.ER;
import a.Ji;
import a.Jp;
import a.P2;
import a.TU;
import a.YE;
import a.su;
import a.zr;
import grim.mixin.Mixin;
import grim.modules.movement.NoSlow;
import grim.modules.movement.Sprint;
import grim.modules.player.NoSwing;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.resources.sounds.AmbientSoundHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

@Mixin(target = "net.minecraft.client.player.LocalPlayer")
public abstract class LocalPlayerMixin {
    
    
    
    private boolean modifyHandleCustomSwimming(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (!EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSwimInFluid(tagKey, (Entity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    
    
    private boolean modifyHandleCustomDownSwimmableFluids(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (!EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canMoveDownInFluid(tagKey, (Entity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    
    
    private boolean modifyPreventSprintingInFluid(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSprintInFluid(tagKey, (LivingEntity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    
    
    private static HitResult pick(Entity entity, double d, double d2, float f) {
        double d3 = Math.max(d, d2);
        double d4 = Mth.square((double)d3);
        Vec3 vec3 = entity.getEyePosition(f);
        boolean bl = false;
        float f2 = f;
        double d5 = d3;
        Entity entity2 = entity;
        HitResult hitResult = P2.Z((Entity)entity2, (double)d5, (float)f2, (boolean)bl);
        double d6 = hitResult.getLocation().distanceToSqr(vec3);
        if (hitResult.getType() != HitResult.Type.MISS) {
            d4 = d6;
            d3 = Math.sqrt(d4);
        }
        float f3 = f;
        Entity entity3 = entity;
        Vec3 vec32 = P2.c((Entity)entity3, (float)f3);
        Vec3 vec33 = vec3.add(vec32.x * d3, vec32.y * d3, vec32.z * d3);
        float f4 = 1.0f;
        AABB aABB = entity.getBoundingBox().expandTowards(vec32.scale(d3)).inflate(1.0, 1.0, 1.0);
        EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(entity, vec3, vec33, aABB, EntitySelector.CAN_BE_PICKED, d4);
        if (entityHitResult != null && entityHitResult.getLocation().distanceToSqr(vec3) < d6) {
            return LocalPlayer.filterHitResult((HitResult)entityHitResult, vec3, d2);
        }
        return LocalPlayer.filterHitResult(hitResult, vec3, d);
    }

    
    public void move(MoverType moverType, Vec3 vec3) {
        double d = this.getX();
        double d2 = this.getZ();
        super.move(moverType, vec3);
        float f = (float)(this.getX() - d);
        float f2 = (float)(this.getZ() - d2);
        this.updateAutoJump(f, f2);
        this.addWalkedDistance(Mth.length((float)f, (float)f2) * 0.6f);
        CancellableEvent event = new CancellableEvent(false);
        Dr.h((Object)((Object)this), (boolean)this.onGround());
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void tick() {
        CancellableEvent event = new CancellableEvent(true);
        if (this == Minecraft.getInstance().player) {
            YE yE = new YE();
            yE.R();
            if (yE.w()) {
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return;
        }
        if (!this.connection.hasClientLoaded()) {
            return;
        }
        this.dropSpamThrottler.tick();
        super.tick();
        if (!this.lastSentInput.equals((Object)this.input.keyPresses)) {
            this.connection.send((Packet<?>)new ServerboundPlayerInputPacket(this.input.keyPresses));
            this.lastSentInput = this.input.keyPresses;
        }
        if (this.isPassenger()) {
            TU tU;
            ER eR;
            TU tU2;
            ER eR2;
            float f = this.getYRot();
            float f2 = this.getXRot();
            this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Rot(this != Minecraft.getInstance().player ? f : ((eR2 = GrimBridge.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b())), this != Minecraft.getInstance().player ? f2 : ((eR = GrimBridge.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
            Entity entity = this.getRootVehicle();
            if (entity != this && entity.isLocalInstanceAuthoritative()) {
                this.connection.send((Packet<?>)ServerboundMoveVehiclePacket.fromEntity((Entity)entity));
                this.sendIsSprintingIfNeeded();
            }
        } else {
            this.sendPosition();
        }
        for (AmbientSoundHandler ambientSoundHandler : this.ambientSoundHandlers) {
            ambientSoundHandler.tick();
        }
    }

    
    private boolean canStartSprinting() {
        boolean bl;
        if (this.isSprinting()) return false;
        boolean bl2 = this.input.hasForwardImpulse();
        if (!Dr.a((boolean)false, (BJ)BJ.r)) {
            bl = bl2;
        } else {
            float f = this.input.getMoveVector().y;
            float f2 = this.input.getMoveVector().x;
            boolean bl3 = Math.abs(f) > 1.0E-5f || Math.abs(f2) > 1.0E-5f;
            boolean bl4 = Math.abs(f) >= 0.8f || Math.abs(f2) >= 0.8f;
            bl = this.isUnderWater() ? bl3 : bl4;
        }
        if (!bl) return false;
        if (!this.isSprintingPossible(this.getAbilities().flying)) return false;
        if (this.isSlowDueToUsingItem()) return false;
        if (this.isFallFlying()) {
            if (!this.isUnderWater()) return false;
        }
        if (!this.isMovingSlowly()) return true;
        if (!this.isUnderWater()) return false;
        return true;
    }

    
    private boolean shouldStopSwimSprinting() {
        return !this.isSprintingPossible(true) || !this.modifyHandleCustomSwimming(this.isInWater()) || !this.input.hasForwardImpulse() && !this.onGround() && !this.input.keyPresses.shift();
    }

    
    public boolean isMovingSlowly() {
        CancellableEvent event = new CancellableEvent(true);
        NoSlow uM2 = (NoSlow)GrimBridge.H(NoSlow.class);
        if (uM2 != null && uM2.L()) {
            if (this.isVisuallyCrawling()) {
                if (uM2.L().P()) {
                    event.setReturnValue((Object)false);
                }
            } else if (uM2.D().P()) {
                event.setReturnValue((Object)false);
            }
        }
        if (event.isCancelled()) {
            return (Boolean)event.getReturnValue();
        }
        return this.isCrouching() || this.isVisuallyCrawling();
    }

    
    private boolean isSprintingPossible(boolean bl) {
        if (this.isMobilityRestricted()) return false;
        if (this.isPassenger()) {
            if (!this.vehicleCanSprint(this.getVehicle())) return false;
        } else {
            boolean bl2 = this.hasEnoughFoodToDoExhaustiveManoeuvres();
            Sprint uD2 = (Sprint)GrimBridge.H(Sprint.class);
            if (!(uD2 != null && uD2.e() ? true : bl2)) return false;
        }
        if (bl) return true;
        if (this.modifyPreventSprintingInFluid(this.isInShallowWater())) return false;
        return true;
    }

    
    private void sendIsSprintingIfNeeded() {
        boolean bl = this.isSprinting();
        boolean bl2 = Dr.a((boolean)bl, (BJ)BJ.I);
        if (bl2 != this.wasSprinting) {
            ServerboundPlayerCommandPacket.Action action = bl2 ? ServerboundPlayerCommandPacket.Action.START_SPRINTING : ServerboundPlayerCommandPacket.Action.STOP_SPRINTING;
            this.connection.send((Packet<?>)new ServerboundPlayerCommandPacket((Entity)((Object)this), action));
            this.wasSprinting = bl2;
        }
    }

    
    public final void sendPosition() {
        this.sendIsSprintingIfNeeded();
        if (this.isControlledCamera()) {
            boolean bl;
            TU tU;
            ER eR;
            TU tU2;
            ER eR2;
            double d = this.getX() - this.xLast;
            double d2 = this.getY() - this.yLast;
            double d3 = this.getZ() - this.zLast;
            float f = this.getYRot();
            double d4 = (this != Minecraft.getInstance().player ? f : ((eR2 = GrimBridge.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()))) - this.yRotLast;
            float f2 = this.getXRot();
            double d5 = (this != Minecraft.getInstance().player ? f2 : ((eR = GrimBridge.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i()))) - this.xRotLast;
            ++this.positionReminder;
            boolean bl2 = Mth.lengthSquared((double)d, (double)d2, (double)d3) > Mth.square((double)2.0E-4) || this.positionReminder >= 20;
            boolean bl3 = bl = d4 != 0.0 || d5 != 0.0;
            if (bl2 && bl) {
                f = this.getYRot();
                float f3 = this != Minecraft.getInstance().player ? f : ((eR2 = GrimBridge.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.PosRot(this.position(), f3, this != Minecraft.getInstance().player ? f2 : ((eR = GrimBridge.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
            } else if (bl2) {
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Pos(this.position(), this.onGround(), this.horizontalCollision));
            } else if (bl) {
                f = this.getYRot();
                float f4 = this != Minecraft.getInstance().player ? f : ((eR2 = GrimBridge.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Rot(f4, this != Minecraft.getInstance().player ? f2 : ((eR = GrimBridge.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
            } else if (this.lastOnGround != this.onGround() || this.lastHorizontalCollision != this.horizontalCollision) {
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.StatusOnly(this.onGround(), this.horizontalCollision));
            }
            if (bl2) {
                this.xLast = this.getX();
                this.yLast = this.getY();
                this.zLast = this.getZ();
                this.positionReminder = 0;
            }
            if (bl) {
                f = this.getYRot();
                this.yRotLast = this != Minecraft.getInstance().player ? f : ((eR2 = GrimBridge.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.xRotLast = this != Minecraft.getInstance().player ? f2 : ((eR = GrimBridge.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i()));
            }
            this.lastOnGround = this.onGround();
            this.lastHorizontalCollision = this.horizontalCollision;
            this.autoJumpEnabled = (Boolean)this.minecraft.options.autoJump().get();
        }
    }

    
    private Vec2 modifyInput(Vec2 vec2) {
        if (vec2.lengthSquared() == 0.0f) {
            return vec2;
        }
        Vec2 vec22 = vec2.scale(0.98f);
        LocalPlayer localPlayer = this;
        if (HookBridge.m(localPlayer) && !this.isPassenger()) {
            vec22 = vec22.scale(this.itemUseSpeedMultiplier());
        }
        if (this.isMovingSlowly()) {
            float f = (float)this.getAttributeValue(Attributes.SNEAKING_SPEED);
            vec22 = vec22.scale(f);
        }
        return LocalPlayer.modifyInputSpeedForSquareMovement(vec22);
    }

    
    private boolean shouldStopRunSprinting() {
        if (!this.isSprintingPossible(this.getAbilities().flying)) return true;
        if (!this.input.hasForwardImpulse()) return true;
        boolean bl = this.horizontalCollision;
        Sprint uD2 = (Sprint)GrimBridge.H(Sprint.class);
        if ((uD2 != null && uD2.m() ? false : bl) && !this.minorHorizontalCollision) {
            return true;
        }
        boolean bl2 = false;
        boolean bl3 = bl2;
        if (bl3) return true;
        if (Dr.a((boolean)true, (BJ)BJ.r)) return false;
        return true;
    }

    
    private void moveTowardsClosestSpace(double d, double d2) {
        Vec3 vec3;
        BlockPos blockPos = BlockPos.containing((double)d, (double)this.getY(), (double)d2);
        if (!this.suffocatesAt(blockPos)) {
            return;
        }
        double d3 = d - (double)blockPos.getX();
        double d4 = d2 - (double)blockPos.getZ();
        Direction direction = null;
        double d5 = Double.MAX_VALUE;
        for (Direction direction2 : vec3 = new Vec3[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH}) {
            double d6;
            double d7 = direction2.getAxis().choose(d3, 0.0, d4);
            double d8 = d6 = direction2.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0 - d7 : d7;
            if (!(d6 < d5) || this.suffocatesAt(blockPos.relative(direction2))) continue;
            d5 = d6;
            direction = direction2;
        }
        if (direction != null) {
            Vec3 vec32 = this.getDeltaMovement();
            if (direction.getAxis() == Direction.Axis.X) {
                Object local42_15 = null;
                double d9 = vec32.z;
                double d10 = vec32.y;
                double d11 = 0.1 * (double)direction.getStepX();
                LocalPlayer localPlayer = this;
                Jp jp = new Jp();
                jp.R();
                double d12 = jp.b();
                Vec3 vec33 = localPlayer.getDeltaMovement();
                Object[] objectArray = new Object[]{localPlayer, Mth.lerp((double)d12, (double)vec33.x, (double)d11), Mth.lerp((double)d12, (double)vec33.y, (double)d10), Mth.lerp((double)d12, (double)vec33.z, (double)d9)};
                ((LocalPlayer)((Object)objectArray[0])).setDeltaMovement((Double)objectArray[1], (Double)objectArray[2], (Double)objectArray[3]);
            } else {
                Object local29_24 = null;
                double d13 = 0.1 * (double)direction.getStepZ();
                double d14 = vec32.y;
                double d15 = vec32.x;
                LocalPlayer localPlayer = this;
                Jp jp = new Jp();
                jp.R();
                double d16 = jp.b();
                Vec3 vec34 = localPlayer.getDeltaMovement();
                Object[] objectArray = new Object[]{localPlayer, Mth.lerp((double)d16, (double)vec34.x, (double)d15), Mth.lerp((double)d16, (double)vec34.y, (double)d14), Mth.lerp((double)d16, (double)vec34.z, (double)d13)};
                ((LocalPlayer)((Object)objectArray[0])).setDeltaMovement((Double)objectArray[1], (Double)objectArray[2], (Double)objectArray[3]);
            }
        }
    }

    
    public void swing(InteractionHand interactionHand) {
        CancellableEvent event = new CancellableEvent(true);
        NoSwing uC2 = (NoSwing)GrimBridge.H(NoSwing.class);
        if (uC2 != null && uC2.L()) {
            if (((Boolean)uC2.Q().f()).booleanValue()) {
                this.connection.send((Packet<?>)new ServerboundSwingPacket(interactionHand));
                event.setCancelled(true);
            }
            if (((Boolean)uC2.Z().f()).booleanValue()) {
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return;
        }
        super.swing(interactionHand);
        this.connection.send((Packet<?>)new ServerboundSwingPacket(interactionHand));
    }

    
    public void aiStep() {
        PlayerRideableJumping playerRideableJumping;
        int n;
        LocalPlayer localPlayer;
        boolean bl;
        boolean bl2;
        boolean bl3;
        Abilities abilities;
        boolean bl4;
        boolean bl5;
        block49: {
            block48: {
                boolean bl6;
                if (this.sprintTriggerTime > 0) {
                    --this.sprintTriggerTime;
                }
                if (!(this.minecraft.gui.screen() instanceof LevelLoadingScreen)) {
                    this.handlePortalTransitionEffect(this.getActivePortalLocalTransition() == Portal.Transition.CONFUSION);
                    this.processPortalCooldown();
                }
                bl5 = this.input.keyPresses.jump();
                boolean bl7 = this.input.keyPresses.shift();
                bl4 = this.input.hasForwardImpulse();
                abilities = this.getAbilities();
                this.crouching = !abilities.flying && !this.isSwimming() && !this.isPassenger() && this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING) && (this.isShiftKeyDown() || !this.isSleeping() && !this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.STANDING));
                this.input.tick();
                this.minecraft.getTutorial().onInput(this.input);
                bl3 = false;
                if (this.autoJumpTime > 0) {
                    --this.autoJumpTime;
                    bl3 = true;
                    this.input.makeJump();
                }
                if (!this.noPhysics) {
                    this.moveTowardsClosestSpace(this.getX() - (double)this.getBbWidth() * 0.35, this.getZ() + (double)this.getBbWidth() * 0.35);
                    this.moveTowardsClosestSpace(this.getX() - (double)this.getBbWidth() * 0.35, this.getZ() - (double)this.getBbWidth() * 0.35);
                    this.moveTowardsClosestSpace(this.getX() + (double)this.getBbWidth() * 0.35, this.getZ() - (double)this.getBbWidth() * 0.35);
                    this.moveTowardsClosestSpace(this.getX() + (double)this.getBbWidth() * 0.35, this.getZ() + (double)this.getBbWidth() * 0.35);
                }
                if (bl7) break block48;
                Object local14_6 = null;
                LocalPlayer localPlayer2 = this;
                NoSlow uM2 = (NoSlow)GrimBridge.H(NoSlow.class);
                if (uM2 != null && uM2.L() && uM2.S()) {
                    bl6 = false;
                } else {
                    Object[] objectArray = new Object[]{localPlayer2};
                    bl6 = ((LocalPlayer)((Object)objectArray[0])).isSlowDueToUsingItem();
                }
                if ((!bl6 || this.isPassenger()) && !this.input.keyPresses.backward()) break block49;
            }
            this.sprintTriggerTime = 0;
        }
        if (Dr.a((boolean)(bl2 = this.canStartSprinting()), (BJ)BJ.r)) {
            boolean bl8;
            if (!bl4) {
                if (this.sprintTriggerTime > 0) {
                    bl = true;
                    localPlayer = this;
                    HookBridge.g(localPlayer, bl);
                } else {
                    this.sprintTriggerTime = (Integer)this.minecraft.options.sprintWindow().get();
                }
            }
            if (Dr.a((boolean)(bl8 = this.input.keyPresses.sprint()), (BJ)BJ.r)) {
                bl = true;
                localPlayer = this;
                HookBridge.g(localPlayer, bl);
            }
        }
        if (this.isSprinting()) {
            if (this.isSwimming()) {
                if (this.shouldStopSwimSprinting()) {
                    bl = false;
                    localPlayer = this;
                    HookBridge.g(localPlayer, bl);
                }
            } else {
                boolean bl9 = this.shouldStopRunSprinting();
                if (bl9 || !Dr.a((boolean)true, (BJ)BJ.r)) {
                    bl = false;
                    localPlayer = this;
                    HookBridge.g(localPlayer, bl);
                }
            }
        }
        boolean bl10 = false;
        if (abilities.mayfly) {
            if (this.minecraft.gameMode.isSpectator()) {
                if (!abilities.flying) {
                    abilities.flying = true;
                    bl10 = true;
                    this.onUpdateAbilities();
                }
            } else if (!bl5 && this.input.keyPresses.jump() && !bl3) {
                if (this.jumpTriggerTime == 0) {
                    this.jumpTriggerTime = 7;
                } else if (!(this.isSwimming() || this.getVehicle() != null && this.jumpableVehicle() == null)) {
                    boolean bl11 = abilities.flying = !abilities.flying;
                    if (abilities.flying && this.onGround()) {
                        this.jumpFromGround();
                    }
                    bl10 = true;
                    this.onUpdateAbilities();
                    this.jumpTriggerTime = 0;
                }
            }
        }
        if (this.input.keyPresses.jump() && !bl10 && !bl5 && !this.onClimbable() && this.tryToStartFallFlying()) {
            this.connection.send((Packet<?>)new ServerboundPlayerCommandPacket((Entity)((Object)this), ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
        this.wasFallFlying = this.isFallFlying();
        if (this.modifyHandleCustomDownSwimmableFluids(this.isInWater()) && this.input.keyPresses.shift() && this.isAffectedByFluids()) {
            this.goDownInWater();
        }
        if (this.isEyeInFluid(FluidTags.WATER)) {
            n = this.isSpectator() ? 10 : 1;
            this.waterVisionTime = Mth.clamp((int)(this.waterVisionTime + n), (int)0, (int)600);
        } else if (this.waterVisionTime > 0) {
            this.isEyeInFluid(FluidTags.WATER);
            this.waterVisionTime = Mth.clamp((int)(this.waterVisionTime - 10), (int)0, (int)600);
        }
        if (abilities.flying && this.isControlledCamera()) {
            n = 0;
            if (this.input.keyPresses.shift()) {
                --n;
            }
            if (this.input.keyPresses.jump()) {
                ++n;
            }
            if (n != 0) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, (double)((float)n * abilities.getFlyingSpeed() * 3.0f), 0.0));
            }
        }
        if ((playerRideableJumping = this.jumpableVehicle()) != null && playerRideableJumping.getJumpCooldown() == 0) {
            if (this.jumpRidingTicks < 0) {
                ++this.jumpRidingTicks;
                if (this.jumpRidingTicks == 0) {
                    this.jumpRidingScale = 0.0f;
                }
            }
            if (bl5 && !this.input.keyPresses.jump()) {
                this.jumpRidingTicks = -10;
                playerRideableJumping.onPlayerJump(Mth.floor((float)(this.getJumpRidingScale() * 100.0f)));
                this.sendRidingJump();
            } else if (!bl5 && this.input.keyPresses.jump()) {
                this.jumpRidingTicks = 0;
                this.jumpRidingScale = 0.0f;
            } else if (bl5) {
                ++this.jumpRidingTicks;
                this.jumpRidingScale = this.jumpRidingTicks < 10 ? (float)this.jumpRidingTicks * 0.1f : 0.8f + 2.0f / (float)(this.jumpRidingTicks - 9) * 0.1f;
            }
        } else {
            this.jumpRidingScale = 0.0f;
        }
        super.aiStep();
        if (this.onGround() && abilities.flying && !this.minecraft.gameMode.isSpectator()) {
            abilities.flying = false;
            this.onUpdateAbilities();
        }
    }

    
    public void hurtTo(float f) {
        CancellableEvent event = new CancellableEvent(false);
        Ji ji = new Ji((zr)su.K((Player)this), f);
        ji.R();
        if (this.flashOnSetHealth) {
            float f2 = this.getHealth() - f;
            if (f2 <= 0.0f) {
                this.setHealth(f);
                if (f2 < 0.0f) {
                    this.invulnerableTime = 10;
                }
            } else {
                this.lastHurt = f2;
                this.invulnerableTime = 20;
                this.setHealth(f);
                this.hurtTime = this.hurtDuration = 10;
            }
        } else {
            this.setHealth(f);
            this.flashOnSetHealth = true;
        }
    }

}
