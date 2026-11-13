 
















package net.minecraft.client.renderer.entity;

import a.Dr;
import a.Li;
import a._P;
import a.uK;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Objects;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> {
    private static final float SHADOW_POWER_FALLOFF_Y = 0.5f;
    private static final float MAX_SHADOW_RADIUS = 32.0f;
    public static final float NAMETAG_SCALE = 0.025f;
    protected final EntityRenderDispatcher entityRenderDispatcher;
    private final Font font;
    protected float shadowRadius;
    protected float shadowStrength = 1.0f;

    protected EntityRenderer(EntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
        this.font = context.getFont();
    }

    public void submit(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        if (((EntityRenderState)s).leashStates != null) {
            for (EntityRenderState.LeashState leashState : ((EntityRenderState)s).leashStates) {
                submitNodeCollector.submitLeash(poseStack, leashState);
            }
        }
        Object local12_7 = null;
        CameraRenderState cameraRenderState2 = cameraRenderState;
        SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
        PoseStack poseStack2 = poseStack;
        S s2 = s;
        EntityRenderer entityRenderer = this;
        SubmitNodeCollector submitNodeCollector3 = Li.z(s2, poseStack2, submitNodeCollector2);
        if (submitNodeCollector3 != null) {
            Object[] objectArray = new Object[]{entityRenderer, s2, poseStack2, submitNodeCollector3, cameraRenderState2};
            ((EntityRenderer)objectArray[0]).submitNameDisplay((EntityRenderState)objectArray[1], (PoseStack)objectArray[2], (SubmitNodeCollector)objectArray[3], (CameraRenderState)objectArray[4]);
        }
    }

    protected float getShadowStrength(S s) {
        return this.shadowStrength;
    }

    protected AABB getBoundingBoxForCulling(T t) {
        return ((Entity)t).getBoundingBox();
    }

    protected boolean affectedByCulling(T t) {
        return true;
    }

    protected float getShadowRadius(S s) {
        return this.shadowRadius;
    }

    protected Component getNameTag(T t) {
        return ((Entity)t).getDisplayName();
    }

    protected void extractNameTags(T t, S s, float f) {
        this.extractNameTags(t, s, f, 64.0, 10.0);
    }

    protected final void extractNameTags(T t, S s, float f, double d, double d2) {
        if (this.entityRenderDispatcher.camera != null) {
            boolean bl;
            ((EntityRenderState)s).distanceToCameraSq = this.entityRenderDispatcher.distanceToSqr(t);
            boolean bl2 = bl = ((EntityRenderState)s).distanceToCameraSq < Mth.square((double)d) && this.shouldShowName(t, ((EntityRenderState)s).distanceToCameraSq);
            if (bl) {
                ((EntityRenderState)s).nameTag = this.getNameTag(t);
                ((EntityRenderState)s).nameTagAttachment = ((Entity)t).getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, ((Entity)t).getYRot(f));
            } else {
                ((EntityRenderState)s).nameTag = null;
            }
            ((EntityRenderState)s).scoreText = ((EntityRenderState)s).distanceToCameraSq < Mth.square((double)d2) ? ((Entity)t).belowNameDisplay() : null;
        }
    }

    protected int getBlockLightLevel(T t, BlockPos blockPos) {
        if (((Entity)t).isOnFire()) {
            return 15;
        }
        return ((Entity)t).level().getBrightness(LightLayer.BLOCK, blockPos);
    }

    protected int getSkyLightLevel(T t, BlockPos blockPos) {
        return ((Entity)t).level().getBrightness(LightLayer.SKY, blockPos);
    }

    protected void finalizeRenderState(T t, S s) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = ((Entity)t).level();
        this.extractShadow(s, minecraft, level);
    }

    public Font getFont() {
        return this.font;
    }

    public boolean shouldRender(T t, Frustum frustum, double d, double d2, double d3) {
        Leashable leashable;
        Entity entity;
        AABB aABB;
        Frustum frustum2;
        if (!((Entity)t).shouldRender(d, d2, d3)) {
            return false;
        }
        if (!this.affectedByCulling(t)) {
            return true;
        }
        AABB aABB2 = this.getBoundingBoxForCulling(t).inflate(0.5);
        if (aABB2.hasNaN() || aABB2.getSize() == 0.0) {
            aABB2 = new AABB(((Entity)t).getX() - 2.0, ((Entity)t).getY() - 2.0, ((Entity)t).getZ() - 2.0, ((Entity)t).getX() + 2.0, ((Entity)t).getY() + 2.0, ((Entity)t).getZ() + 2.0);
        }
        if (this.wrapOperation$bgg000$sodium$preShouldRender(frustum2 = frustum, aABB = aABB2, objectArray -> {
            WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.client.renderer.culling.Frustum, net.minecraft.world.phys.AABB]");
            return ((Frustum)objectArray[0]).isVisible((AABB)objectArray[1]);
        }, (Entity)t)) {
            return true;
        }
        if (t instanceof Leashable && (entity = (leashable = (Leashable)t).getLeashHolder()) != null) {
            AABB aABB3 = this.entityRenderDispatcher.getRenderer(entity).getBoundingBoxForCulling(entity);
            return frustum.isVisible(aABB3) || frustum.isVisible(aABB2.minmax(aABB3));
        }
        return false;
    }

    protected boolean shouldShowName(T t, double d) {
        return ((Entity)t).shouldShowName() || ((Entity)t).hasCustomName() && t == this.entityRenderDispatcher.crosshairPickEntity;
    }

    public void extractRenderState(T object, S object2, float f) {
        Object object3;
        AbstractMinecart abstractMinecart;
        Entity entity;
        ((EntityRenderState)object2).entityType = ((Entity)object).getType();
        ((EntityRenderState)object2).x = Mth.lerp((double)f, (double)((Entity)object).xOld, (double)((Entity)object).getX());
        ((EntityRenderState)object2).y = Mth.lerp((double)f, (double)((Entity)object).yOld, (double)((Entity)object).getY());
        ((EntityRenderState)object2).z = Mth.lerp((double)f, (double)((Entity)object).zOld, (double)((Entity)object).getZ());
        ((EntityRenderState)object2).isInvisible = ((Entity)object).isInvisible();
        ((EntityRenderState)object2).ageInTicks = (float)((Entity)object).tickCount + f;
        ((EntityRenderState)object2).boundingBoxWidth = ((Entity)object).getBbWidth();
        ((EntityRenderState)object2).boundingBoxHeight = ((Entity)object).getBbHeight();
        ((EntityRenderState)object2).eyeHeight = ((Entity)object).getEyeHeight();
        if (((Entity)object).isPassenger() && (entity = ((Entity)object).getVehicle()) instanceof AbstractMinecart && (entity = (abstractMinecart = (AbstractMinecart)entity).getBehavior()) instanceof NewMinecartBehavior && (object3 = (NewMinecartBehavior)entity).cartHasPosRotLerp()) {
            double d = Mth.lerp((double)f, (double)abstractMinecart.xOld, (double)abstractMinecart.getX());
            double d2 = Mth.lerp((double)f, (double)abstractMinecart.yOld, (double)abstractMinecart.getY());
            double d3 = Mth.lerp((double)f, (double)abstractMinecart.zOld, (double)abstractMinecart.getZ());
            ((EntityRenderState)object2).passengerOffset = object3.getCartLerpPosition(f).subtract(new Vec3(d, d2, d3));
        } else {
            ((EntityRenderState)object2).passengerOffset = null;
        }
        this.extractNameTags(object, object2, f);
        ((EntityRenderState)object2).isDiscrete = ((Entity)object).isDiscrete();
        abstractMinecart = ((Entity)object).level();
        if (object instanceof Leashable && (object3 = (Leashable)object).getLeashHolder() != null) {
            int n;
            Entity entity2 = object3.getLeashHolder();
            float f2 = ((Entity)object).getPreciseBodyRotation(f) * ((float)Math.PI / 180);
            Vec3 vec3 = object3.getLeashOffset(f);
            BlockPos blockPos = BlockPos.containing((Position)((Entity)object).getEyePosition(f));
            BlockPos blockPos2 = BlockPos.containing((Position)entity2.getEyePosition(f));
            int n2 = this.getBlockLightLevel(object, blockPos);
            int n3 = this.entityRenderDispatcher.getRenderer(entity2).getBlockLightLevel(entity2, blockPos2);
            int n4 = abstractMinecart.getBrightness(LightLayer.SKY, blockPos);
            int n5 = abstractMinecart.getBrightness(LightLayer.SKY, blockPos2);
            boolean bl = entity2.supportQuadLeashAsHolder() && object3.supportQuadLeash();
            int n6 = n = bl ? 4 : 1;
            if (((EntityRenderState)object2).leashStates == null || ((EntityRenderState)object2).leashStates.size() != n) {
                ((EntityRenderState)object2).leashStates = new ArrayList(n);
                for (int i = 0; i < n; ++i) {
                    ((EntityRenderState)object2).leashStates.add(new EntityRenderState.LeashState());
                }
            }
            if (bl) {
                float f3 = entity2.getPreciseBodyRotation(f) * ((float)Math.PI / 180);
                Vec3 vec32 = entity2.getPosition(f);
                Vec3[] vec3Array = object3.getQuadLeashOffsets();
                Vec3[] vec3Array2 = entity2.getQuadLeashHolderOffsets();
                for (int i = 0; i < n; ++i) {
                    EntityRenderState.LeashState leashState = (EntityRenderState.LeashState)((EntityRenderState)object2).leashStates.get(i);
                    leashState.offset = vec3Array[i].yRot(-f2);
                    leashState.start = ((Entity)object).getPosition(f).add(leashState.offset);
                    leashState.end = vec32.add(vec3Array2[i].yRot(-f3));
                    leashState.startBlockLight = n2;
                    leashState.endBlockLight = n3;
                    leashState.startSkyLight = n4;
                    leashState.endSkyLight = n5;
                    leashState.slack = false;
                }
            } else {
                Vec3 vec33 = vec3.yRot(-f2);
                EntityRenderState.LeashState leashState = (EntityRenderState.LeashState)((EntityRenderState)object2).leashStates.getFirst();
                leashState.offset = vec33;
                leashState.start = ((Entity)object).getPosition(f).add(vec33);
                leashState.end = entity2.getRopeHoldPosition(f);
                leashState.startBlockLight = n2;
                leashState.endBlockLight = n3;
                leashState.startSkyLight = n4;
                leashState.endSkyLight = n5;
            }
        } else {
            ((EntityRenderState)object2).leashStates = null;
        }
        ((EntityRenderState)object2).displayFireAnimation = ((Entity)object).displayFireAnimation();
        object3 = Minecraft.getInstance();
        boolean bl = ((Minecraft)((Object)object3)).shouldEntityAppearGlowing((Entity)object);
        ((EntityRenderState)object2).outlineColor = bl ? ARGB.opaque((int)((Entity)object).getTeamColor()) : 0;
        ((EntityRenderState)object2).lightCoords = this.getPackedLightCoords(object, f);
        b b2 = new b(false);
        object = (Entity)object;
        object2 = (EntityRenderState)object2;
        Dr.M(object2, object);
        if (b2.a()) {
            return;
        }
    }

    public final S createRenderState(T t, float f) {
        S s = this.createRenderState();
        this.extractRenderState(t, s, f);
        this.finalizeRenderState(t, s);
        return s;
    }

    public abstract S createRenderState();

    
    private boolean wrapOperation$bgg000$sodium$preShouldRender(Frustum frustum, AABB aABB, Operation operation, Entity entity) {
        SodiumWorldRenderer sodiumWorldRenderer = SodiumWorldRenderer.instanceNullable();
        if (sodiumWorldRenderer == null) {
            return (Boolean)operation.call(new Object[]{frustum, aABB});
        }
        return sodiumWorldRenderer.isEntityVisible(this, entity) && (Boolean)operation.call(new Object[]{frustum, aABB}) != false;
    }

    protected void submitNameDisplay(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        this.submitNameDisplay(s, poseStack, submitNodeCollector, cameraRenderState, 0);
    }

    protected final <S extends EntityRenderState> void submitNameDisplay(S s, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, int n) {
        poseStack.pushPose();
        if (s.scoreText != null) {
            submitNodeCollector.submitNameTag(poseStack, s.nameTagAttachment, n, s.scoreText, !s.isDiscrete, s.lightCoords, cameraRenderState);
            Objects.requireNonNull(this.getFont());
            poseStack.translate(0.0f, 9.0f * 1.15f * 0.025f, 0.0f);
        }
        if (s.nameTag != null) {
            submitNodeCollector.submitNameTag(poseStack, s.nameTagAttachment, n, s.nameTag, !s.isDiscrete, s.lightCoords, cameraRenderState);
        }
        poseStack.popPose();
    }

    public final int getPackedLightCoords(T t, float f) {
        int n;
        BlockPos blockPos = BlockPos.containing((Position)((Entity)t).getLightProbePosition(f));
        int n2 = LightCoordsUtil.pack(this.getBlockLightLevel(t, blockPos), this.getSkyLightLevel(t, blockPos));
        uK uK2 = (uK)_P.H(uK.class);
        if (uK2 == null || !uK2.L()) {
            n = n2;
        } else {
            BlockPos blockPos2 = BlockPos.containing((Position)((Entity)t).getLightProbePosition(f));
            n = Li.u(uK2, blockPos2, n2);
        }
        return n;
    }

    public Vec3 getRenderOffset(S s) {
        if (((EntityRenderState)s).passengerOffset != null) {
            return ((EntityRenderState)s).passengerOffset;
        }
        return Vec3.ZERO;
    }

    public AABB sodium$getBoundingBoxForCulling(Entity entity) {
        return this.getBoundingBoxForCulling(entity);
    }

    private void extractShadowPiece(S s, Level level, float f, BlockPos.MutableBlockPos mutableBlockPos, ChunkAccess chunkAccess) {
        float f2 = f - (float)(((EntityRenderState)s).y - (double)mutableBlockPos.getY()) * 0.5f;
        BlockPos blockPos = mutableBlockPos.below();
        BlockState blockState = chunkAccess.getBlockState(blockPos);
        if (blockState.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        int n = level.getMaxLocalRawBrightness((BlockPos)mutableBlockPos);
        if (n <= 3) {
            return;
        }
        if (!blockState.isCollisionShapeFullBlock((BlockGetter)chunkAccess, blockPos)) {
            return;
        }
        VoxelShape voxelShape = blockState.getShape((BlockGetter)chunkAccess, blockPos);
        if (voxelShape.isEmpty()) {
            return;
        }
        float f3 = Mth.clamp((float)(f2 * 0.5f * Lightmap.getBrightness(level.dimensionType(), n)), (float)0.0f, (float)1.0f);
        float f4 = (float)((double)mutableBlockPos.getX() - ((EntityRenderState)s).x);
        float f5 = (float)((double)mutableBlockPos.getY() - ((EntityRenderState)s).y);
        float f6 = (float)((double)mutableBlockPos.getZ() - ((EntityRenderState)s).z);
        ((EntityRenderState)s).shadowPieces.add(new EntityRenderState.ShadowPiece(f4, f5, f6, voxelShape, f3));
    }

    private void extractShadow(S s, Minecraft minecraft, Level level) {
        ((EntityRenderState)s).shadowPieces.clear();
        if (((Boolean)minecraft.options.entityShadows().get()).booleanValue() && !((EntityRenderState)s).isInvisible) {
            double d;
            float f;
            float f2;
            ((EntityRenderState)s).shadowRadius = f2 = Math.min(this.getShadowRadius(s), 32.0f);
            if (f2 > 0.0f && (f = (float)((1.0 - (d = ((EntityRenderState)s).distanceToCameraSq) / 256.0) * (double)this.getShadowStrength(s))) > 0.0f) {
                int n = Mth.floor((double)(((EntityRenderState)s).x - (double)f2));
                int n2 = Mth.floor((double)(((EntityRenderState)s).x + (double)f2));
                int n3 = Mth.floor((double)(((EntityRenderState)s).z - (double)f2));
                int n4 = Mth.floor((double)(((EntityRenderState)s).z + (double)f2));
                float f3 = Math.min(f / 0.5f - 1.0f, f2);
                int n5 = Mth.floor((double)(((EntityRenderState)s).y - (double)f3));
                int n6 = Mth.floor((double)((EntityRenderState)s).y);
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                for (int i = n3; i <= n4; ++i) {
                    for (int j = n; j <= n2; ++j) {
                        mutableBlockPos.set(j, 0, i);
                        ChunkAccess chunkAccess = level.getChunk((BlockPos)mutableBlockPos);
                        for (int k = n5; k <= n6; ++k) {
                            mutableBlockPos.setY(k);
                            this.extractShadowPiece(s, level, f, mutableBlockPos, chunkAccess);
                        }
                    }
                }
            }
        } else {
            ((EntityRenderState)s).shadowRadius = 0.0f;
        }
    }

    private static Entity getServerSideEntity(Entity entity) {
        ServerLevel serverLevel;
        IntegratedServer integratedServer = Minecraft.getInstance().getSingleplayerServer();
        if (integratedServer != null && (serverLevel = integratedServer.getLevel(entity.level().dimension())) != null) {
            return serverLevel.getEntity(entity.getId());
        }
        return null;
    }
}