 
















package net.minecraft.client.player;

import a.BJ;
import a.Dr;
import a.ER;
import a.Ji;
import a.Jp;
import a.Li;
import a.P2;
import a.TU;
import a.V3;
import a.YE;
import a._P;
import a.su;
import a.uC;
import a.uD;
import a.uM;
import a.zr;
import b.b;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.api.networking.v1.context.PacketContextProvider;
import net.fabricmc.fabric.impl.content.registry.fluid.EntityFluidInteractionRegistryImpl;
import net.fabricmc.fabric.impl.content.registry.fluid.InternalEntityFluidExtension;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.JigsawBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.MinecartCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.gui.screens.inventory.StructureBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.TestBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.TestInstanceBlockEditScreen;
import net.minecraft.client.gui.screens.options.HasGamemasterPermissionReaction;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.chat.ChatAbilities;
import net.minecraft.client.resources.sounds.AmbientSoundHandler;
import net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler;
import net.minecraft.client.resources.sounds.BubbleColumnAmbientSoundHandler;
import net.minecraft.client.resources.sounds.ElytraOnPlayerSoundInstance;
import net.minecraft.client.resources.sounds.RidingEntitySoundInstance;
import net.minecraft.client.resources.sounds.RidingMinecartSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.UnderwaterAmbientSoundHandler;
import net.minecraft.client.resources.sounds.UnderwaterAmbientSoundInstances;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.StatsCounter;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.TickThrottler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

public class LocalPlayer
extends AbstractClientPlayer
implements PacketContextProvider {
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final int POSITION_REMINDER_INTERVAL = 20;
    private static final int WATER_VISION_MAX_TIME = 600;
    private static final int WATER_VISION_QUICK_TIME = 100;
    private static final float WATER_VISION_QUICK_PERCENT = 0.6f;
    private static final double SUFFOCATING_COLLISION_CHECK_SCALE = 0.35;
    private static final double MINOR_COLLISION_ANGLE_THRESHOLD_RADIAN = 0.13962633907794952;
    public final ClientPacketListener connection;
    private final StatsCounter stats;
    private final ClientRecipeBook recipeBook;
    private final TickThrottler dropSpamThrottler = new TickThrottler(20, 1280);
    private final List<AmbientSoundHandler> ambientSoundHandlers = Lists.newArrayList();
    private PermissionSet permissions = PermissionSet.NO_PERMISSIONS;
    private ChatAbilities chatAbilities;
    private double xLast;
    private double yLast;
    private double zLast;
    public float yRotLast;
    public float xRotLast;
    private boolean lastOnGround;
    private boolean lastHorizontalCollision;
    private boolean crouching;
    public boolean wasSprinting;
    public int positionReminder;
    private boolean flashOnSetHealth;
    public ClientInput input = new ClientInput();
    private Input lastSentInput;
    protected final Minecraft minecraft;
    protected int sprintTriggerTime;
    private static final int EXPERIENCE_DISPLAY_UNREADY_TO_SET = Integer.MIN_VALUE;
    private static final int EXPERIENCE_DISPLAY_READY_TO_SET = -2147483647;
    public int experienceDisplayStartTick = Integer.MIN_VALUE;
    public float yBob;
    public float xBob;
    public float yBobO;
    public float xBobO;
    private int jumpRidingTicks;
    private float jumpRidingScale;
    public float portalEffectIntensity;
    public float oPortalEffectIntensity;
    private boolean startedUsingItem;
    private InteractionHand usingItemHand;
    private boolean handsBusy;
    private boolean autoJumpEnabled = true;
    private int autoJumpTime;
    private boolean wasFallFlying;
    private int waterVisionTime;
    private boolean showDeathScreen = true;
    private boolean doLimitedCrafting = false;

    public LocalPlayer(Minecraft minecraft, ClientLevel clientLevel, ClientPacketListener clientPacketListener, StatsCounter statsCounter, ClientRecipeBook clientRecipeBook, Input input, boolean bl, ChatAbilities chatAbilities) {
        super(clientLevel, clientPacketListener.getLocalGameProfile());
        this.minecraft = minecraft;
        this.connection = clientPacketListener;
        this.stats = statsCounter;
        this.recipeBook = clientRecipeBook;
        this.lastSentInput = input;
        this.wasSprinting = bl;
        this.ambientSoundHandlers.add((AmbientSoundHandler)new UnderwaterAmbientSoundHandler(this, minecraft.getSoundManager()));
        this.ambientSoundHandlers.add((AmbientSoundHandler)new BubbleColumnAmbientSoundHandler(this));
        this.ambientSoundHandlers.add((AmbientSoundHandler)new BiomeAmbientSoundsHandler(this, minecraft.getSoundManager()));
        this.chatAbilities = chatAbilities;
    }

    @Override
    public PermissionSet permissions() {
        return this.permissions;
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
        b b2 = new b(false);
        Dr.h((Object)((Object)this), (boolean)this.onGround());
        if (b2.a()) {
            return;
        }
    }

    public void setPermissions(PermissionSet permissionSet) {
        Screen screen;
        boolean bl = this.permissions.hasPermission(Permissions.COMMANDS_GAMEMASTER);
        boolean bl2 = permissionSet.hasPermission(Permissions.COMMANDS_GAMEMASTER);
        this.permissions = permissionSet;
        if (bl != bl2 && (screen = this.minecraft.gui.screen()) instanceof HasGamemasterPermissionReaction) {
            HasGamemasterPermissionReaction hasGamemasterPermissionReaction = (HasGamemasterPermissionReaction)screen;
            hasGamemasterPermissionReaction.onGamemasterPermissionChanged(bl2);
        }
    }

    @Override
    public void tick() {
        b b2 = new b(true);
        if (this == V3.p.player) {
            YE yE = new YE();
            yE.R();
            if (yE.w()) {
                b2.c(true);
            }
        }
        if (b2.a()) {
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
            this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Rot(this != V3.p.player ? f : ((eR2 = _P.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b())), this != V3.p.player ? f2 : ((eR = _P.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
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

    
    private boolean modifyExpressionValue$zcf000$fabric-content-registries-v0$handleCustomSwimming(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (!EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSwimInFluid(tagKey, (Entity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    
    private boolean modifyExpressionValue$zcf000$fabric-content-registries-v0$handleCustomDownSwimmableFluids(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (!EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canMoveDownInFluid(tagKey, (Entity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    
    private boolean modifyExpressionValue$zcf000$fabric-content-registries-v0$preventSprintingInFluid(boolean bl) {
        if (bl) {
            return true;
        }
        for (TagKey tagKey : ((InternalEntityFluidExtension)this).fabric_api$getTouchedCustomFluids()) {
            if (EntityFluidInteractionRegistryImpl.getFluidBehavior((TagKey)tagKey).canSprintInFluid(tagKey, (LivingEntity)((Object)this))) continue;
            return true;
        }
        return false;
    }

    public boolean drop(boolean bl) {
        ServerboundPlayerActionPacket.Action action = bl ? ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS : ServerboundPlayerActionPacket.Action.DROP_ITEM;
        ItemStack itemStack = this.getInventory().removeFromSelected(bl);
        this.connection.send((Packet<?>)new ServerboundPlayerActionPacket(action, BlockPos.ZERO, Direction.DOWN));
        return !itemStack.isEmpty();
    }

    private static Vec2 modifyInputSpeedForSquareMovement(Vec2 vec2) {
        float f = vec2.length();
        if (f <= 0.0f) {
            return vec2;
        }
        Vec2 vec22 = vec2.scale(1.0f / f);
        float f2 = LocalPlayer.distanceToUnitSquare(vec22);
        float f3 = Math.min(f * f2, 1.0f);
        return vec22.scale(f3);
    }

    private void setExperienceDisplayStartTickToTickCount() {
        this.experienceDisplayStartTick = this.experienceDisplayStartTick == Integer.MIN_VALUE ? -2147483647 : this.tickCount;
    }

    private void handlePortalTransitionEffect(boolean bl) {
        this.oPortalEffectIntensity = this.portalEffectIntensity;
        float f = 0.0f;
        if (bl && this.portalProcess != null && this.portalProcess.isInsidePortalThisTick()) {
            if (this.minecraft.gui.screen() != null && !this.minecraft.gui.screen().isAllowedInPortal()) {
                if (this.minecraft.gui.screen() instanceof AbstractContainerScreen) {
                    this.closeContainer();
                }
                this.minecraft.gui.setScreen(null);
            }
            if (this.portalEffectIntensity == 0.0f) {
                this.minecraft.getSoundManager().play((SoundInstance)SimpleSoundInstance.forLocalAmbience((SoundEvent)SoundEvents.PORTAL_TRIGGER, (float)(this.random.nextFloat() * 0.4f + 0.8f), (float)0.25f));
            }
            f = 0.0125f;
            this.portalProcess.setAsInsidePortalThisTick(false);
        } else if (this.portalEffectIntensity > 0.0f) {
            f = -0.05f;
        }
        this.portalEffectIntensity = Mth.clamp((float)(this.portalEffectIntensity + f), (float)0.0f, (float)1.0f);
    }

    public Portal.Transition getActivePortalLocalTransition() {
        return this.portalProcess == null ? Portal.Transition.NONE : this.portalProcess.getPortalLocalTransition();
    }

    @Override
    public void openCommandBlock(CommandBlockEntity commandBlockEntity) {
        this.minecraft.gui.setScreen((Screen)new CommandBlockEditScreen(commandBlockEntity));
    }

    @Override
    public void sendOverlayMessage(Component component) {
        this.minecraft.gui.chatListener().handleOverlay(component);
    }

    @Override
    public void openMinecartCommandBlock(MinecartCommandBlock minecartCommandBlock) {
        this.minecraft.gui.setScreen((Screen)new MinecartCommandBlockEditScreen(minecartCommandBlock));
    }

    public TickThrottler getDropSpamThrottler() {
        return this.dropSpamThrottler;
    }

    private boolean suffocatesAt(BlockPos blockPos) {
        AABB aABB = this.getBoundingBox();
        AABB aABB2 = new AABB((double)blockPos.getX(), aABB.minY, (double)blockPos.getZ(), (double)blockPos.getX() + 1.0, aABB.maxY, (double)blockPos.getZ() + 1.0).deflate(1.0E-7);
        return this.level().collidesWithSuffocatingBlock((Entity)((Object)this), aABB2);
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

    private boolean isSlowDueToUsingItem() {
        return this.isUsingItem() && !((UseEffects)this.useItem.getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).canSprint();
    }

    private boolean shouldStopSwimSprinting() {
        return !this.isSprintingPossible(true) || !this.modifyExpressionValue$zcf000$fabric-content-registries-v0$handleCustomSwimming(this.isInWater()) || !this.input.hasForwardImpulse() && !this.onGround() && !this.input.keyPresses.shift();
    }

    public boolean isMovingSlowly() {
        b b2 = new b(true);
        uM uM2 = (uM)_P.H(uM.class);
        if (uM2 != null && uM2.L()) {
            if (this.isVisuallyCrawling()) {
                if (uM2.L().P()) {
                    b2.d((Object)false);
                }
            } else if (uM2.D().P()) {
                b2.d((Object)false);
            }
        }
        if (b2.a()) {
            return (Boolean)b2.b();
        }
        return this.isCrouching() || this.isVisuallyCrawling();
    }

    private boolean isSprintingPossible(boolean bl) {
        if (this.isMobilityRestricted()) return false;
        if (this.isPassenger()) {
            if (!this.vehicleCanSprint(this.getVehicle())) return false;
        } else {
            boolean bl2 = this.hasEnoughFoodToDoExhaustiveManoeuvres();
            uD uD2 = (uD)_P.H(uD.class);
            if (!(uD2 != null && uD2.e() ? true : bl2)) return false;
        }
        if (bl) return true;
        if (this.modifyExpressionValue$zcf000$fabric-content-registries-v0$preventSprintingInFluid(this.isInShallowWater())) return false;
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

    public boolean getDoLimitedCrafting() {
        return this.doLimitedCrafting;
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
            double d4 = (this != V3.p.player ? f : ((eR2 = _P.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()))) - this.yRotLast;
            float f2 = this.getXRot();
            double d5 = (this != V3.p.player ? f2 : ((eR = _P.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i()))) - this.xRotLast;
            ++this.positionReminder;
            boolean bl2 = Mth.lengthSquared((double)d, (double)d2, (double)d3) > Mth.square((double)2.0E-4) || this.positionReminder >= 20;
            boolean bl3 = bl = d4 != 0.0 || d5 != 0.0;
            if (bl2 && bl) {
                f = this.getYRot();
                float f3 = this != V3.p.player ? f : ((eR2 = _P.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.PosRot(this.position(), f3, this != V3.p.player ? f2 : ((eR = _P.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
            } else if (bl2) {
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Pos(this.position(), this.onGround(), this.horizontalCollision));
            } else if (bl) {
                f = this.getYRot();
                float f4 = this != V3.p.player ? f : ((eR2 = _P.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.connection.send((Packet<?>)new ServerboundMovePlayerPacket.Rot(f4, this != V3.p.player ? f2 : ((eR = _P.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i())), this.onGround(), this.horizontalCollision));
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
                this.yRotLast = this != V3.p.player ? f : ((eR2 = _P.n()) == null ? f : ((tU2 = eR2.Y()) == null ? f : tU2.b()));
                f2 = this.getXRot();
                this.xRotLast = this != V3.p.player ? f2 : ((eR = _P.n()) == null ? f2 : ((tU = eR.Y()) == null ? f2 : tU.i()));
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
        if (Li.m(localPlayer) && !this.isPassenger()) {
            vec22 = vec22.scale(this.itemUseSpeedMultiplier());
        }
        if (this.isMovingSlowly()) {
            float f = (float)this.getAttributeValue(Attributes.SNEAKING_SPEED);
            vec22 = vec22.scale(f);
        }
        return LocalPlayer.modifyInputSpeedForSquareMovement(vec22);
    }

    public void removeRecipeHighlight(RecipeDisplayId recipeDisplayId) {
        if (this.recipeBook.willHighlight(recipeDisplayId)) {
            this.recipeBook.removeHighlight(recipeDisplayId);
            this.connection.send((Packet<?>)new ServerboundRecipeBookSeenRecipePacket(recipeDisplayId));
        }
    }

    private static float distanceToUnitSquare(Vec2 vec2) {
        float f = Math.abs(vec2.x);
        float f2 = Math.abs(vec2.y);
        float f3 = f2 > f ? f / f2 : f2 / f;
        return Mth.sqrt((float)(1.0f + Mth.square((float)f3)));
    }

    protected boolean isControlledCamera() {
        return this.minecraft.getCameraEntity() == this;
    }

    private boolean shouldStopRunSprinting() {
        if (!this.isSprintingPossible(this.getAbilities().flying)) return true;
        if (!this.input.hasForwardImpulse()) return true;
        boolean bl = this.horizontalCollision;
        uD uD2 = (uD)_P.H(uD.class);
        if ((uD2 != null && uD2.m() ? false : bl) && !this.minorHorizontalCollision) {
            return true;
        }
        boolean bl2 = false;
        boolean bl3 = bl2;
        if (bl3) return true;
        if (Dr.a((boolean)true, (BJ)BJ.r)) return false;
        return true;
    }

    private float itemUseSpeedMultiplier() {
        return ((UseEffects)this.useItem.getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).speedMultiplier();
    }

    protected void sendRidingJump() {
        this.connection.send((Packet<?>)new ServerboundPlayerCommandPacket((Entity)((Object)this), ServerboundPlayerCommandPacket.Action.START_RIDING_JUMP, Mth.floor((float)(this.getJumpRidingScale() * 100.0f))));
    }

    protected void updateAutoJump(float f, float f2) {
        float f3;
        if (!this.canAutoJump()) {
            return;
        }
        Vec3 vec3 = this.position();
        Vec3 vec32 = vec3.add((double)f, 0.0, (double)f2);
        Vec3 vec33 = new Vec3((double)f, 0.0, (double)f2);
        float f4 = this.getSpeed();
        float f5 = (float)vec33.lengthSqr();
        if (f5 <= 0.001f) {
            Vec2 vec2 = this.input.getMoveVector();
            float f6 = f4 * vec2.x;
            float f7 = f4 * vec2.y;
            f3 = Mth.sin((double)(this.getYRot() * ((float)Math.PI / 180)));
            float f8 = Mth.cos((double)(this.getYRot() * ((float)Math.PI / 180)));
            vec33 = new Vec3((double)(f6 * f8 - f7 * f3), vec33.y, (double)(f7 * f8 + f6 * f3));
            f5 = (float)vec33.lengthSqr();
            if (f5 <= 0.001f) {
                return;
            }
        }
        float f9 = Mth.invSqrt((float)f5);
        Vec3 vec34 = vec33.scale((double)f9);
        Vec3 vec35 = this.getForward();
        f3 = (float)(vec35.x * vec34.x + vec35.z * vec34.z);
        if (f3 < -0.15f) {
            return;
        }
        CollisionContext collisionContext = CollisionContext.of((Entity)((Object)this));
        BlockPos blockPos = BlockPos.containing((double)this.getX(), (double)this.getBoundingBox().maxY, (double)this.getZ());
        BlockState blockState = this.level().getBlockState(blockPos);
        if (!blockState.getCollisionShape((BlockGetter)this.level(), blockPos, collisionContext).isEmpty()) {
            return;
        }
        blockPos = blockPos.above();
        BlockState blockState2 = this.level().getBlockState(blockPos);
        if (!blockState2.getCollisionShape((BlockGetter)this.level(), blockPos, collisionContext).isEmpty()) {
            return;
        }
        float f10 = 7.0f;
        float f11 = 1.2f;
        if (this.hasEffect(MobEffects.JUMP_BOOST)) {
            f11 += (float)(this.getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1) * 0.75f;
        }
        float f12 = Math.max(f4 * 7.0f, 1.0f / f9);
        Vec3 vec36 = vec3;
        Vec3 vec37 = vec32.add(vec34.scale((double)f12));
        float f13 = this.getBbWidth();
        float f14 = this.getBbHeight();
        AABB aABB = new AABB(vec36, vec37.add(0.0, (double)f14, 0.0)).inflate((double)f13, 0.0, (double)f13);
        vec36 = vec36.add(0.0, (double)0.51f, 0.0);
        vec37 = vec37.add(0.0, (double)0.51f, 0.0);
        Vec3 vec38 = vec34.cross(new Vec3(0.0, 1.0, 0.0));
        Vec3 vec39 = vec38.scale((double)(f13 * 0.5f));
        Vec3 vec310 = vec36.subtract(vec39);
        Vec3 vec311 = vec37.subtract(vec39);
        Vec3 vec312 = vec36.add(vec39);
        Vec3 vec313 = vec37.add(vec39);
        Iterable iterable = this.level().getCollisions((Entity)((Object)this), aABB);
        Iterator iterator = StreamSupport.stream(iterable.spliterator(), false).flatMap(voxelShape -> voxelShape.toAabbs().stream()).iterator();
        float f15 = Float.MIN_VALUE;
        while (iterator.hasNext()) {
            AABB aABB2 = (AABB)iterator.next();
            if (!aABB2.intersects(vec310, vec311) && !aABB2.intersects(vec312, vec313)) continue;
            f15 = (float)aABB2.maxY;
            Vec3 vec314 = aABB2.getCenter();
            BlockPos blockPos2 = BlockPos.containing((Position)vec314);
            int n = 1;
            while ((float)n < f11) {
                BlockPos blockPos3 = blockPos2.above(n);
                BlockState blockState3 = this.level().getBlockState(blockPos3);
                VoxelShape voxelShape2 = blockState3.getCollisionShape((BlockGetter)this.level(), blockPos3, collisionContext);
                if (!voxelShape2.isEmpty() && (double)(f15 = (float)voxelShape2.max(Direction.Axis.Y) + (float)blockPos3.getY()) - this.getY() > (double)f11) {
                    return;
                }
                if (n > 1) {
                    blockPos = blockPos.above();
                    BlockState blockState4 = this.level().getBlockState(blockPos);
                    if (!blockState4.getCollisionShape((BlockGetter)this.level(), blockPos, collisionContext).isEmpty()) {
                        return;
                    }
                }
                ++n;
            }
            break block0;
        }
        if (f15 == Float.MIN_VALUE) {
            return;
        }
        float f16 = (float)((double)f15 - this.getY());
        if (f16 <= 0.5f || f16 > f11) {
            return;
        }
        this.autoJumpTime = 1;
    }

    private static HitResult filterHitResult(HitResult hitResult, Vec3 vec3, double d) {
        Vec3 vec32 = hitResult.getLocation();
        if (!vec32.closerThan((Position)vec3, d)) {
            Vec3 vec33 = hitResult.getLocation();
            Direction direction = Direction.getApproximateNearest(vec33.x - vec3.x, vec33.y - vec3.y, vec33.z - vec3.z);
            return BlockHitResult.miss((Vec3)vec33, (Direction)direction, (BlockPos)BlockPos.containing((Position)vec33));
        }
        return hitResult;
    }

    public boolean isAutoJumpEnabled() {
        return this.autoJumpEnabled;
    }

    private boolean canAutoJump() {
        return this.isAutoJumpEnabled() && this.autoJumpTime <= 0 && this.onGround() && !this.isStayingOnGroundSurface() && !this.isPassenger() && this.isMoving() && (double)this.getBlockJumpFactor() >= 1.0;
    }

    private boolean vehicleCanSprint(Entity entity) {
        return entity.canSprint() && entity.isLocalInstanceAuthoritative();
    }

    @Override
    public boolean shouldRotateWithMinecart() {
        return (Boolean)this.minecraft.options.rotateWithMinecart().get();
    }

    public void respawn() {
        this.connection.send((Packet<?>)new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
        KeyMapping.resetToggleKeys();
    }

    public float getVisualRotationYInDegrees() {
        return this.getYRot();
    }

    public void refreshChatAbilities() {
        this.chatAbilities = this.minecraft.computeChatAbilities();
        this.minecraft.gui.hud.getChat().setVisibleMessageFilter(this.chatAbilities.visibleMessagesFilter());
    }

    public void heal(float f) {
    }

    public float getViewYRot(float f) {
        if (this.isPassenger()) {
            return super.getViewYRot(f);
        }
        return this.getYRot();
    }

    public float getViewXRot(float f) {
        return this.getXRot();
    }

    public boolean canSpawnSprintParticle() {
        return !this.getAbilities().flying && super.canSpawnSprintParticle();
    }

    protected boolean isHorizontalCollisionMinor(Vec3 vec3) {
        float f = this.getYRot() * ((float)Math.PI / 180);
        double d = Mth.sin((double)f);
        double d2 = Mth.cos((double)f);
        double d3 = (double)this.xxa * d2 - (double)this.zza * d;
        double d4 = (double)this.zza * d2 + (double)this.xxa * d;
        double d5 = Mth.square((double)d3) + Mth.square((double)d4);
        double d6 = Mth.square((double)vec3.x) + Mth.square((double)vec3.z);
        if (d5 < (double)1.0E-5f || d6 < (double)1.0E-5f) {
            return false;
        }
        double d7 = d3 * vec3.x + d4 * vec3.z;
        double d8 = Math.acos(d7 / Math.sqrt(d5 * d6));
        return d8 < 0.13962633907794952;
    }

    public boolean isCrouching() {
        return this.crouching;
    }

    public boolean isUnderWater() {
        return this.wasUnderwater;
    }

    public boolean startRiding(Entity entity, boolean bl, boolean bl2) {
        if (!super.startRiding(entity, bl, bl2)) {
            return false;
        }
        if (entity instanceof AbstractMinecart) {
            AbstractMinecart abstractMinecart = (AbstractMinecart)entity;
            this.minecraft.getSoundManager().play((SoundInstance)new RidingMinecartSoundInstance((Player)this, abstractMinecart, true, SoundEvents.MINECART_INSIDE_UNDERWATER, 0.0f, 0.75f, 1.0f));
            this.minecraft.getSoundManager().play((SoundInstance)new RidingMinecartSoundInstance((Player)this, abstractMinecart, false, SoundEvents.MINECART_INSIDE, 0.0f, 0.75f, 1.0f));
        } else if (entity instanceof HappyGhast) {
            HappyGhast happyGhast = (HappyGhast)entity;
            this.minecraft.getSoundManager().play((SoundInstance)new RidingEntitySoundInstance((Player)this, (Entity)happyGhast, false, SoundEvents.HAPPY_GHAST_RIDING, happyGhast.getSoundSource(), 0.0f, 1.0f, 5.0f));
        } else if (entity instanceof AbstractNautilus) {
            AbstractNautilus abstractNautilus = (AbstractNautilus)entity;
            this.minecraft.getSoundManager().play((SoundInstance)new RidingEntitySoundInstance((Player)this, (Entity)abstractNautilus, true, SoundEvents.NAUTILUS_RIDING, abstractNautilus.getSoundSource(), 0.0f, 1.0f, 5.0f));
        }
        return true;
    }

    @Override
    public void handleEntityEvent(byte by) {
        switch (by) {
            case 24: {
                this.setPermissions(PermissionSet.NO_PERMISSIONS);
                break;
            }
            case 25: {
                this.setPermissions((PermissionSet)LevelBasedPermissionSet.MODERATOR);
                break;
            }
            case 26: {
                this.setPermissions((PermissionSet)LevelBasedPermissionSet.GAMEMASTER);
                break;
            }
            case 27: {
                this.setPermissions((PermissionSet)LevelBasedPermissionSet.ADMIN);
                break;
            }
            case 28: {
                this.setPermissions((PermissionSet)LevelBasedPermissionSet.OWNER);
                break;
            }
            default: {
                super.handleEntityEvent(by);
            }
        }
    }

    @Override
    public void removeVehicle() {
        super.removeVehicle();
        this.handsBusy = false;
    }

    public boolean isShiftKeyDown() {
        return this.input.keyPresses.shift();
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

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (DATA_LIVING_ENTITY_FLAGS.equals(entityDataAccessor)) {
            InteractionHand interactionHand;
            boolean bl = ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 1) > 0;
            InteractionHand interactionHand2 = interactionHand = ((Byte)this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (bl && !this.startedUsingItem) {
                this.startUsingItem(interactionHand);
            } else if (!bl && this.startedUsingItem) {
                this.stopUsingItem();
            }
        }
        if (DATA_SHARED_FLAGS_ID.equals(entityDataAccessor) && this.isFallFlying() && !this.wasFallFlying) {
            this.minecraft.getSoundManager().play((SoundInstance)new ElytraOnPlayerSoundInstance(this));
        }
    }

    @Override
    public Vec3 getRopeHoldPosition(float f) {
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            float f2 = Mth.lerp((float)(f * 0.5f), (float)this.getYRot(), (float)this.yRotO) * ((float)Math.PI / 180);
            float f3 = Mth.lerp((float)(f * 0.5f), (float)this.getXRot(), (float)this.xRotO) * ((float)Math.PI / 180);
            double d = this.getMainArm() == HumanoidArm.RIGHT ? -1.0 : 1.0;
            Vec3 vec3 = new Vec3(0.39 * d, -0.6, 0.3);
            return vec3.xRot(-f3).yRot(-f2).add(this.getEyePosition(f));
        }
        return super.getRopeHoldPosition(f);
    }

    @Override
    public void openTextEdit(SignBlockEntity signBlockEntity, boolean bl) {
        if (signBlockEntity instanceof HangingSignBlockEntity) {
            HangingSignBlockEntity hangingSignBlockEntity = (HangingSignBlockEntity)signBlockEntity;
            this.minecraft.gui.setScreen((Screen)new HangingSignEditScreen((SignBlockEntity)hangingSignBlockEntity, bl, this.minecraft.isTextFilteringEnabled()));
        } else {
            this.minecraft.gui.setScreen((Screen)new SignEditScreen(signBlockEntity, bl, this.minecraft.isTextFilteringEnabled()));
        }
    }

    @Override
    public boolean isTextFilteringEnabled() {
        return this.minecraft.isTextFilteringEnabled();
    }

    private boolean isMoving() {
        return this.input.getMoveVector().lengthSquared() > 0.0f;
    }

    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public void swing(InteractionHand interactionHand) {
        b b2 = new b(true);
        uC uC2 = (uC)_P.H(uC.class);
        if (uC2 != null && uC2.L()) {
            if (((Boolean)uC2.Q().f()).booleanValue()) {
                this.connection.send((Packet<?>)new ServerboundSwingPacket(interactionHand));
                b2.c(true);
            }
            if (((Boolean)uC2.Z().f()).booleanValue()) {
                b2.c(true);
            }
        }
        if (b2.a()) {
            return;
        }
        super.swing(interactionHand);
        this.connection.send((Packet<?>)new ServerboundSwingPacket(interactionHand));
    }

    public void applyInput() {
        if (this.isControlledCamera()) {
            Vec2 vec2 = this.modifyInput(this.input.getMoveVector());
            this.xxa = vec2.x;
            this.zza = vec2.y;
            this.jumping = this.input.keyPresses.jump();
            this.yBobO = this.yBob;
            this.xBobO = this.xBob;
            this.xBob += (this.getXRot() - this.xBob) * 0.5f;
            this.yBob += (this.getYRot() - this.yBob) * 0.5f;
        } else {
            super.applyInput();
        }
    }

    @Override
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
                uM uM2 = (uM)_P.H(uM.class);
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
                    Li.g(localPlayer, bl);
                } else {
                    this.sprintTriggerTime = (Integer)this.minecraft.options.sprintWindow().get();
                }
            }
            if (Dr.a((boolean)(bl8 = this.input.keyPresses.sprint()), (BJ)BJ.r)) {
                bl = true;
                localPlayer = this;
                Li.g(localPlayer, bl);
            }
        }
        if (this.isSprinting()) {
            if (this.isSwimming()) {
                if (this.shouldStopSwimSprinting()) {
                    bl = false;
                    localPlayer = this;
                    Li.g(localPlayer, bl);
                }
            } else {
                boolean bl9 = this.shouldStopRunSprinting();
                if (bl9 || !Dr.a((boolean)true, (BJ)BJ.r)) {
                    bl = false;
                    localPlayer = this;
                    Li.g(localPlayer, bl);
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
        if (this.modifyExpressionValue$zcf000$fabric-content-registries-v0$handleCustomDownSwimmableFluids(this.isInWater()) && this.input.keyPresses.shift() && this.isAffectedByFluids()) {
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

    public HitResult raycastHitResult(float f, Entity entity) {
        ItemStack itemStack = this.getActiveItem();
        AttackRange attackRange = (AttackRange)itemStack.get(DataComponents.ATTACK_RANGE);
        double d = this.blockInteractionRange();
        HitResult hitResult = null;
        if (attackRange != null && (hitResult = attackRange.getClosesetHit(entity, f, EntitySelector.CAN_BE_PICKED)) instanceof BlockHitResult) {
            hitResult = LocalPlayer.filterHitResult(hitResult, entity.getEyePosition(f), d);
        }
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            double d2 = this.entityInteractionRange();
            hitResult = LocalPlayer.pick(entity, d, d2, f);
        }
        return hitResult;
    }

    public boolean isHandsBusy() {
        return this.handsBusy;
    }

    public void sendOpenInventory() {
        this.connection.send((Packet<?>)new ServerboundPlayerCommandPacket((Entity)((Object)this), ServerboundPlayerCommandPacket.Action.OPEN_INVENTORY));
    }

    @Override
    public void openTestBlock(TestBlockEntity testBlockEntity) {
        this.minecraft.gui.setScreen((Screen)new TestBlockEditScreen(testBlockEntity));
    }

    @Override
    public void openTestInstanceBlock(TestInstanceBlockEntity testInstanceBlockEntity) {
        this.minecraft.gui.setScreen((Screen)new TestInstanceBlockEditScreen(testInstanceBlockEntity));
    }

    @Override
    public void openJigsawBlock(JigsawBlockEntity jigsawBlockEntity) {
        this.minecraft.gui.setScreen((Screen)new JigsawBlockEditScreen(jigsawBlockEntity));
    }

    public boolean isUsingItem() {
        return this.startedUsingItem;
    }

    public void startUsingItem(InteractionHand interactionHand) {
        ItemStack itemStack = this.getItemInHand(interactionHand);
        if (itemStack.isEmpty() || this.isUsingItem()) {
            return;
        }
        super.startUsingItem(interactionHand);
        this.startedUsingItem = true;
        this.usingItemHand = interactionHand;
    }

    public void stopUsingItem() {
        super.stopUsingItem();
        this.startedUsingItem = false;
    }

    @Override
    public void sendSystemMessage(Component component) {
        this.minecraft.gui.chatListener().handleSystemMessage(component, true);
    }

    @Override
    public void playSound(SoundEvent soundEvent, float f, float f2) {
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundEvent, this.getSoundSource(), f, f2, false);
    }

    @Override
    public void rideTick() {
        super.rideTick();
        this.handsBusy = false;
        Entity entity = this.getControlledVehicle();
        if (entity instanceof AbstractBoat) {
            AbstractBoat abstractBoat = (AbstractBoat)entity;
            abstractBoat.setInput(this.input.keyPresses.left(), this.input.keyPresses.right(), this.input.keyPresses.forward(), this.input.keyPresses.backward());
            this.handsBusy |= this.input.keyPresses.left() || this.input.keyPresses.right() || this.input.keyPresses.forward() || this.input.keyPresses.backward();
        }
    }

    @Override
    public void magicCrit(Entity entity) {
        this.minecraft.particleEngine.createTrackingEmitter(entity, (ParticleOptions)ParticleTypes.ENCHANTED_HIT);
    }

    @Override
    public void openDialog(Holder<Dialog> holder) {
        this.connection.showDialog(holder, this.minecraft.gui.screen());
    }

    public ClientRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    public PacketContext getPacketContext() {
        return this.connection.getPacketContext();
    }

    @Override
    public void crit(Entity entity) {
        this.minecraft.particleEngine.createTrackingEmitter(entity, (ParticleOptions)ParticleTypes.CRIT);
    }

    public void hurtTo(float f) {
        b b2 = new b(false);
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

    public void resetPos() {
        this.setPose(Pose.STANDING);
        if (this.level() != null) {
            for (double d = this.getY(); d > (double)this.level().getMinY() && d <= (double)this.level().getMaxY(); d += 1.0) {
                this.setPos(this.getX(), d, this.getZ());
                if (this.level().noCollision((Entity)((Object)this))) break;
            }
            this.setDeltaMovement(Vec3.ZERO);
            this.setXRot(0.0f);
        }
        this.setHealth(this.getMaxHealth());
        this.deathTime = 0;
    }

    public float getWaterVision() {
        if (!this.isEyeInFluid(FluidTags.WATER)) {
            return 0.0f;
        }
        float f = 600.0f;
        float f2 = 100.0f;
        if ((float)this.waterVisionTime >= 600.0f) {
            return 1.0f;
        }
        float f3 = Mth.clamp((float)((float)this.waterVisionTime / 100.0f), (float)0.0f, (float)1.0f);
        float f4 = (float)this.waterVisionTime < 100.0f ? 0.0f : Mth.clamp((float)(((float)this.waterVisionTime - 100.0f) / 500.0f), (float)0.0f, (float)1.0f);
        return f3 * 0.6f + f4 * 0.39999998f;
    }

    public ChatAbilities chatAbilities() {
        return this.chatAbilities;
    }

    public void setShowDeathScreen(boolean bl) {
        this.showDeathScreen = bl;
    }

    public void setDoLimitedCrafting(boolean bl) {
        this.doLimitedCrafting = bl;
    }

    public Input getLastSentInput() {
        return this.lastSentInput;
    }

    public boolean shouldShowDeathScreen() {
        return this.showDeathScreen;
    }

    public void setExperienceValues(float f, int n, int n2) {
        if (f != this.experienceProgress) {
            this.setExperienceDisplayStartTickToTickCount();
        }
        this.experienceProgress = f;
        this.totalExperience = n;
        this.experienceLevel = n2;
    }

    public void clientSideCloseContainer() {
        super.closeContainer();
        this.minecraft.gui.setScreen(null);
    }

    public void onGameModeChanged(GameType gameType) {
        if (gameType == GameType.SPECTATOR) {
            this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, 0.0));
        }
    }

    @Override
    public void onUpdateAbilities() {
        this.connection.send((Packet<?>)new ServerboundPlayerAbilitiesPacket(this.getAbilities()));
    }

    @Override
    public boolean isLocalPlayer() {
        return true;
    }

    @Override
    public void openItemGui(ItemStack itemStack, InteractionHand interactionHand) {
        WritableBookContent writableBookContent = (WritableBookContent)itemStack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (writableBookContent != null) {
            this.minecraft.gui.setScreen((Screen)new BookEditScreen((Player)this, itemStack, interactionHand, writableBookContent));
        }
    }

    @Override
    public void setReducedDebugInfo(boolean bl) {
        super.setReducedDebugInfo(bl);
        this.minecraft.debugEntries.rebuildCurrentList();
    }

    @Override
    public void closeContainer() {
        this.connection.send((Packet<?>)new ServerboundContainerClosePacket(this.containerMenu.containerId));
        this.clientSideCloseContainer();
    }

    @Override
    protected boolean updateIsUnderwater() {
        boolean bl = this.wasUnderwater;
        boolean bl2 = super.updateIsUnderwater();
        if (this.isSpectator()) {
            return this.wasUnderwater;
        }
        if (!bl && bl2) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.AMBIENT, 1.0f, 1.0f, false);
            this.minecraft.getSoundManager().play((SoundInstance)new UnderwaterAmbientSoundInstances.UnderwaterAmbientSoundInstance(this));
        }
        if (bl && !bl2) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0f, 1.0f, false);
        }
        return this.wasUnderwater;
    }

    @Override
    public void handleCreativeModeItemDrop(ItemStack itemStack) {
        this.minecraft.gameMode.handleCreativeModeItemDrop(itemStack);
    }

    @Override
    public boolean canDropItems() {
        return this.dropSpamThrottler.isUnderThreshold();
    }

    @Override
    public void openStructureBlock(StructureBlockEntity structureBlockEntity) {
        this.minecraft.gui.setScreen((Screen)new StructureBlockEditScreen(structureBlockEntity));
    }

    public InteractionHand getUsedItemHand() {
        return Objects.requireNonNullElse(this.usingItemHand, InteractionHand.MAIN_HAND);
    }

    public StatsCounter getStats() {
        return this.stats;
    }

    public boolean isSuppressingSlidingDownLadder() {
        return !this.getAbilities().flying && super.isSuppressingSlidingDownLadder();
    }

    @Override
    public void updateTutorialInventoryAction(ItemStack itemStack, ItemStack itemStack2, ClickAction clickAction) {
        this.minecraft.getTutorial().onInventoryAction(itemStack, itemStack2, clickAction);
    }

    public float getCurrentMood() {
        for (AmbientSoundHandler ambientSoundHandler : this.ambientSoundHandlers) {
            if (!(ambientSoundHandler instanceof BiomeAmbientSoundsHandler)) continue;
            BiomeAmbientSoundsHandler biomeAmbientSoundsHandler = (BiomeAmbientSoundsHandler)ambientSoundHandler;
            return biomeAmbientSoundsHandler.getMoodiness();
        }
        return 0.0f;
    }

    public PlayerRideableJumping jumpableVehicle() {
        PlayerRideableJumping playerRideableJumping;
        Entity entity = this.getControlledVehicle();
        return entity instanceof PlayerRideableJumping && (playerRideableJumping = (PlayerRideableJumping)entity).canJump() ? playerRideableJumping : null;
    }

    public float getJumpRidingScale() {
        return this.jumpRidingScale;
    }
}