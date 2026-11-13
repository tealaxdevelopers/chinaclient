 
















package net.minecraft.client;

import a.V3;
import a._P;
import a.mz;
import a.pi;
import a.po;
import a.ro;
import a.u9;
import a.uI;
import a.uf;
import b.b;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.List;
import net.caffeinemc.mods.sodium.mixin.core.render.frustum.GameRendererAccessor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class Camera
implements TrackedWaypoint.Camera {
    public static final float PROJECTION_Z_NEAR = 0.05f;
    private static final float DEFAULT_CAMERA_DISTANCE = 4.0f;
    private static final Vector3fc FORWARDS = new Vector3f(0.0f, 0.0f, -1.0f);
    private static final Vector3fc UP = new Vector3f(0.0f, 1.0f, 0.0f);
    private static final Vector3fc LEFT = new Vector3f(-1.0f, 0.0f, 0.0f);
    public static final float BASE_HUD_FOV = 70.0f;
    private boolean initialized;
    private Level level;
    private Entity entity;
    private Vec3 position = Vec3.ZERO;
    private final BlockPos.MutableBlockPos blockPosition = new BlockPos.MutableBlockPos();
    private final Vector3f forwards = new Vector3f(FORWARDS);
    private final Vector3f panoramicForwards = new Vector3f(FORWARDS);
    private final Vector3f up = new Vector3f(UP);
    private final Vector3f left = new Vector3f(LEFT);
    private float xRot;
    private float yRot;
    private final Quaternionf rotation = new Quaternionf();
    private boolean detached;
    private float eyeHeight;
    private float eyeHeightOld;
    private final Projection projection = new Projection();
    private Frustum cullFrustum = new Frustum((Matrix4fc)new Matrix4f(), new Matrix4f());
    private Frustum capturedFrustum;
    private boolean captureFrustum;
    private final Matrix4f cachedViewRotMatrix = new Matrix4f();
    private final Matrix4f cachedViewRotProjMatrix = new Matrix4f();
    private long lastProjectionVersion = -1L;
    private int matrixPropertiesDirty = -1;
    private static final int DIRTY_VIEW_ROT = 1;
    private static final int DIRTY_VIEW_ROT_PROJ = 2;
    private float fovModifier;
    private float oldFovModifier;
    private float fov;
    private float hudFov;
    private float depthFar;
    private boolean isPanoramicMode;
    private final EnvironmentAttributeProbe attributeProbe = new EnvironmentAttributeProbe();
    private final Minecraft minecraft = Minecraft.getInstance();

    public void reset() {
        this.level = null;
        this.entity = null;
        this.attributeProbe.reset();
        this.initialized = false;
    }

    public void update(DeltaTracker deltaTracker) {
        boolean bl;
        uf uf2;
        po po2;
        float f = this.minecraft.options.getEffectiveRenderDistance() * 16;
        this.depthFar = Math.max(f * 4.0f, (float)((Integer)this.minecraft.options.cloudRange().get() * 16));
        LocalPlayer localPlayer = this.minecraft.player;
        if (localPlayer == null || this.level == null) {
            return;
        }
        if (this.entity == null) {
            this.setEntity((Entity)((Object)localPlayer));
        }
        float f2 = this.getCameraEntityPartialTicks(deltaTracker);
        this.alignWithEntity(f2);
        this.fov = this.calculateFov(f2);
        this.hudFov = this.calculateHudFov(f2);
        this.prepareCullFrustum((Matrix4fc)this.getViewRotationMatrix(this.cachedViewRotMatrix), this.createProjectionMatrixForCulling(), this.position);
        float f3 = this.minecraft.getWindow().getWidth();
        float f4 = this.minecraft.getWindow().getHeight();
        this.setupPerspective(0.05f, this.depthFar, this.fov, f3, f4);
        this.initialized = true;
        b b2 = new b(false);
        float f5 = this.getCameraEntityPartialTicks(deltaTracker);
        u9 u92 = (u9)_P.H(u9.class);
        boolean bl2 = false;
        if (u92 != null && u92.L()) {
            po2 = u92.g(f5);
            this.setPosition(pi.m((mz)u92.L(f5)));
            this.setRotation(po2.b(), po2.i());
            bl2 = true;
        }
        if ((po2 = _P.U()) != null) {
            po2.p(f5);
            uf2 = po2.h();
            if (!bl2 && uf2.u()) {
                this.setPosition(pi.m((mz)uf2.m(f5)));
                this.setRotation(uf2.m(f5), uf2.H(f5));
                bl2 = true;
            }
        }
        boolean bl3 = bl = (uf2 = (uf)_P.H(uf.class)) != null && uf2.L();
        if ((bl2 || bl) && this.capturedFrustum == null) {
            float f6 = bl ? uf2.q() : (float)V3.p.getWindow().getWidth() / (float)V3.p.getWindow().getHeight();
            float f7 = Math.max(this.getFov(), ((Integer)V3.p.options.fov().get()).floatValue());
            float f8 = this.depthFar > 0.0f ? this.depthFar : Math.max((float)V3.p.options.getEffectiveRenderDistance() * 4.0f, 4.0f);
            Matrix4f matrix4f = new Matrix4f();
            Matrix4f matrix4f2 = ro.Q((float)f7, (float)f6, (float)f8);
            Vec3 vec3 = V3.p.gameRenderer.mainCamera().position();
            this.cullFrustum = new Frustum((Matrix4fc)this.getViewRotationMatrix(matrix4f), matrix4f2);
            this.cullFrustum.prepare(vec3.x, vec3.y, vec3.z);
        }
        if (b2.a()) {
            return;
        }
    }

    public Vec3 position() {
        return this.position;
    }

    protected void move(float f, float f2, float f3) {
        Vector3f vector3f = new Vector3f(f3, f2, -f).rotate((Quaternionfc)this.rotation);
        this.setPosition(new Vec3(this.position.x + (double)vector3f.x, this.position.y + (double)vector3f.y, this.position.z + (double)vector3f.z));
    }

    public void tick() {
        if (this.level != null && this.entity != null) {
            this.eyeHeightOld = this.eyeHeight;
            this.eyeHeight += (this.entity.getEyeHeight() - this.eyeHeight) * 0.5f;
            this.attributeProbe.tick(this.level, this.position);
        }
        this.tickFov();
    }

    public void setLevel(ClientLevel clientLevel) {
        this.level = clientLevel;
    }

    public Entity entity() {
        return this.entity;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    protected void setRotation(float f, float f2) {
        this.xRot = f2;
        this.yRot = f;
        this.rotation.rotationYXZ((float)Math.PI - f * ((float)Math.PI / 180), -f2 * ((float)Math.PI / 180), 0.0f);
        FORWARDS.rotate((Quaternionfc)this.rotation, this.forwards);
        UP.rotate((Quaternionfc)this.rotation, this.up);
        LEFT.rotate((Quaternionfc)this.rotation, this.left);
        this.matrixPropertiesDirty |= 3;
    }

    public float yaw() {
        return Mth.wrapDegrees((float)this.yRot());
    }

    public Quaternionf rotation() {
        return this.rotation;
    }

    public BlockPos blockPosition() {
        return this.blockPosition;
    }

    public EnvironmentAttributeProbe attributeProbe() {
        return this.attributeProbe;
    }

    public void disablePanoramicMode() {
        this.isPanoramicMode = false;
    }

    public void enablePanoramicMode() {
        this.isPanoramicMode = true;
        this.panoramicForwards.set((Vector3fc)this.forwards);
    }

    public void extractRenderState(CameraRenderState cameraRenderState, float f) {
        Object object;
        cameraRenderState.initialized = this.isInitialized();
        cameraRenderState.isPanoramicMode = this.isPanoramicMode;
        cameraRenderState.isFrustumCaptured = this.capturedFrustum != null;
        cameraRenderState.smartCull = this.minecraft.smartCull;
        boolean bl = this.minecraft.player.isSpectator();
        po po2 = _P.U();
        if ((_P.e(u9.class) || po2 != null && po2.h().u() || bl) && this.level.getBlockState((BlockPos)this.blockPosition).isSolidRender()) {
            cameraRenderState.smartCull = false;
        }
        cameraRenderState.pos = this.position();
        cameraRenderState.xRot = this.xRot;
        cameraRenderState.yRot = this.yRot;
        cameraRenderState.blockPos = this.blockPosition();
        cameraRenderState.orientation.set((Quaternionfc)this.rotation());
        cameraRenderState.cullFrustum.set(this.cullFrustum);
        cameraRenderState.depthFar = this.depthFar;
        this.projection.getMatrix(cameraRenderState.projectionMatrix);
        this.getViewRotationMatrix(cameraRenderState.viewRotationMatrix);
        Entity entity = this.entity;
        if (entity instanceof LivingEntity) {
            object = (LivingEntity)entity;
            cameraRenderState.entityRenderState.isLiving = true;
            cameraRenderState.entityRenderState.isSleeping = ((LivingEntity)object).isSleeping();
            Object object2 = object;
            Holder holder = MobEffects.BLINDNESS;
            cameraRenderState.entityRenderState.doesMobEffectBlockSky = this.wrapOperation$bgo000$sodium$preRenderSky((LivingEntity)object2, holder, objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.entity.LivingEntity, net.minecraft.core.Holder]");
                return ((LivingEntity)objectArray[0]).hasEffect((Holder<MobEffect>)((Holder)objectArray[1]));
            }) || ((LivingEntity)object).hasEffect((Holder<MobEffect>)MobEffects.DARKNESS);
            cameraRenderState.entityRenderState.isDeadOrDying = ((LivingEntity)object).isDeadOrDying();
            cameraRenderState.entityRenderState.hurtDir = ((LivingEntity)object).getHurtDir();
            cameraRenderState.entityRenderState.hurtTime = (float)((LivingEntity)object).hurtTime - f;
            cameraRenderState.entityRenderState.deathTime = (float)((LivingEntity)object).deathTime + f;
            cameraRenderState.entityRenderState.hurtDuration = ((LivingEntity)object).hurtDuration;
        } else {
            cameraRenderState.entityRenderState.isLiving = false;
            cameraRenderState.entityRenderState.isSleeping = false;
            cameraRenderState.entityRenderState.doesMobEffectBlockSky = false;
        }
        entity = this.entity;
        if (entity instanceof AbstractClientPlayer) {
            object = (AbstractClientPlayer)((Object)entity);
            cameraRenderState.entityRenderState.isPlayer = true;
            entity = ((AbstractClientPlayer)((Object)object)).avatarState();
            cameraRenderState.entityRenderState.backwardsInterpolatedWalkDistance = entity.getBackwardsInterpolatedWalkDistance(f);
            cameraRenderState.entityRenderState.bob = entity.getInterpolatedBob(f);
        } else {
            cameraRenderState.entityRenderState.isPlayer = false;
        }
        cameraRenderState.hudFov = this.hudFov;
    }

    public Vector3fc forwardVector() {
        return this.forwards;
    }

    public void captureFrustum() {
        this.captureFrustum = true;
    }

    public void killFrustum() {
        this.capturedFrustum = null;
    }

    private void setupPerspective(float f, float f2, float f3, float f4, float f5) {
        this.projection.setupPerspective(f, f2, f3, f4, f5);
    }

    public float yRot() {
        return this.yRot;
    }

    public float xRot() {
        return this.xRot;
    }

    public Vector3fc upVector() {
        return this.up;
    }

    public boolean isPanoramicMode() {
        return this.isPanoramicMode;
    }

    public FogType getFluidInCamera() {
        if (!this.initialized) {
            return FogType.NONE;
        }
        FluidState fluidState = this.level.getFluidState((BlockPos)this.blockPosition);
        if (fluidState.is(FluidTags.WATER) && this.position.y < (double)((float)this.blockPosition.getY() + fluidState.getHeight((BlockGetter)this.level, (BlockPos)this.blockPosition))) {
            return FogType.WATER;
        }
        NearPlane nearPlane = this.getNearPlane(((Integer)this.minecraft.options.fov().get()).intValue());
        List<Vec3> list = Arrays.asList(nearPlane.forward, nearPlane.getTopLeft(), nearPlane.getTopRight(), nearPlane.getBottomLeft(), nearPlane.getBottomRight());
        for (Vec3 vec3 : list) {
            Vec3 vec32 = this.position.add(vec3);
            BlockPos blockPos = BlockPos.containing((Position)vec32);
            FluidState fluidState2 = this.level.getFluidState(blockPos);
            if (fluidState2.is(FluidTags.LAVA)) {
                if (!(vec32.y <= (double)(fluidState2.getHeight((BlockGetter)this.level, blockPos) + (float)blockPos.getY()))) continue;
                return FogType.LAVA;
            }
            BlockState blockState = this.level.getBlockState(blockPos);
            if (!blockState.is((Object)Blocks.POWDER_SNOW)) continue;
            return FogType.POWDER_SNOW;
        }
        return FogType.NONE;
    }

    public void setEntity(Entity entity) {
        this.entity = entity;
    }

    public float getCameraEntityPartialTicks(DeltaTracker deltaTracker) {
        return this.level.tickRateManager().isEntityFrozen(this.entity) ? 1.0f : deltaTracker.getGameTimeDeltaPartialTick(true);
    }

    public Matrix4f getViewRotationProjectionMatrix(Matrix4f matrix4f) {
        long l = this.projection.getMatrixVersion();
        if ((this.matrixPropertiesDirty & 2) != 0 || this.lastProjectionVersion != this.projection.getMatrixVersion()) {
            this.getViewRotationMatrix(this.cachedViewRotMatrix);
            this.projection.getMatrix(this.cachedViewRotProjMatrix);
            this.cachedViewRotProjMatrix.mul((Matrix4fc)this.cachedViewRotMatrix);
            this.matrixPropertiesDirty &= 0xFFFFFFFD;
            this.lastProjectionVersion = l;
        }
        return matrix4f.set((Matrix4fc)this.cachedViewRotProjMatrix);
    }

    
    private boolean wrapOperation$bgo000$sodium$preRenderSky(LivingEntity livingEntity, Holder holder, Operation operation) {
        if (Minecraft.getInstance().gameRenderer.mainCamera().getFluidInCamera() != FogType.NONE) {
            return true;
        }
        return (Boolean)operation.call(new Object[]{livingEntity, holder});
    }

    
    private void handler$beo000$sodium$editMatrix(CallbackInfoReturnable callbackInfoReturnable) {
        float f;
        Matrix4f matrix4f = (Matrix4f)callbackInfoReturnable.getReturnValue();
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        GameRendererAccessor gameRendererAccessor = Minecraft.getInstance().gameRenderer;
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        float f2 = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float f3 = gameRenderer.gameRenderState().optionsRenderState.screenEffectScale;
        float f4 = Mth.lerp((float)f2, (float)localPlayer.oPortalEffectIntensity, (float)localPlayer.portalEffectIntensity);
        float f5 = Math.max(f4, f = localPlayer.getEffectBlendFactor(MobEffects.NAUSEA, f2)) * f3 * f3;
        if (f5 > 0.0f) {
            float f6 = 5.0f / (f5 * f5 + 5.0f) - f5 * 0.04f;
            f6 *= f6;
            Vector3f vector3f = new Vector3f(0.0f, Mth.SQRT_OF_TWO / 2.0f, Mth.SQRT_OF_TWO / 2.0f);
            float f7 = (gameRendererAccessor.getSpinningEffectTime() + f2 * gameRendererAccessor.getSpinningEffectSpeed()) * ((float)Math.PI / 180);
            matrix4f.rotate(f7, (Vector3fc)vector3f);
            matrix4f.scale(1.0f / f6, 1.0f, 1.0f);
            matrix4f.rotate(-f7, (Vector3fc)vector3f);
            callbackInfoReturnable.setReturnValue((Object)matrix4f);
        }
    }

    private float modifyFovBasedOnDeathOrFluid(float f, float f2) {
        LivingEntity livingEntity;
        Entity entity = this.entity;
        if (entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).isDeadOrDying()) {
            float f3 = Math.min((float)livingEntity.deathTime + f, 20.0f);
            f2 /= (1.0f - 500.0f / (f3 + 500.0f)) * 2.0f + 1.0f;
        }
        if ((livingEntity = this.getFluidInCamera()) == FogType.LAVA || livingEntity == FogType.WATER) {
            float f4 = ((Double)this.minecraft.options.fovEffectScale().get()).floatValue();
            f2 *= Mth.lerp((float)f4, (float)1.0f, (float)0.85714287f);
        }
        return f2;
    }

    private Matrix4f createProjectionMatrixForCulling() {
        float f = Math.max(this.fov, (float)((Integer)this.minecraft.options.fov().get()).intValue());
        Matrix4f matrix4f = new Matrix4f();
        Matrix4f matrix4f2 = matrix4f.perspective(f * ((float)Math.PI / 180), (float)this.minecraft.getWindow().getWidth() / (float)this.minecraft.getWindow().getHeight(), 0.05f, this.depthFar, RenderSystem.getDevice().getDeviceInfo().isZZeroToOne());
        Matrix4f matrix4f3 = matrix4f2;
        matrix4f3 = new CallbackInfoReturnable("createProjectionMatrixForCulling", true, (Object)matrix4f3);
        this.handler$beo000$sodium$editMatrix((CallbackInfoReturnable)matrix4f3);
        if (matrix4f3.isCancelled()) {
            return (Matrix4f)matrix4f3.getReturnValue();
        }
        return matrix4f2;
    }

    private void setupOrtho(float f, float f2, float f3, float f4, boolean bl) {
        this.projection.setupOrtho(f, f2, f3, f4, bl);
    }

    public Vector3fc panoramicForwards() {
        return this.panoramicForwards;
    }

    private void prepareCullFrustum(Matrix4fc matrix4fc, Matrix4f matrix4f, Vec3 vec3) {
        if (this.capturedFrustum != null && !this.captureFrustum) {
            this.cullFrustum = this.capturedFrustum;
        } else {
            this.cullFrustum = new Frustum(matrix4fc, matrix4f);
            this.cullFrustum.prepare(vec3.x(), vec3.y(), vec3.z());
        }
        if (this.captureFrustum) {
            this.capturedFrustum = this.cullFrustum;
            this.captureFrustum = false;
        }
    }

    public Frustum getCullFrustum() {
        return this.cullFrustum;
    }

    public Frustum getCapturedFrustum() {
        return this.capturedFrustum;
    }

    protected void setPosition(Vec3 vec3) {
        this.position = vec3;
        this.blockPosition.set(vec3.x, vec3.y, vec3.z);
    }

    protected void setPosition(double d, double d2, double d3) {
        this.setPosition(new Vec3(d, d2, d3));
    }

    public Matrix4f getViewRotationMatrix(Matrix4f matrix4f) {
        if ((this.matrixPropertiesDirty & 1) != 0) {
            Quaternionf quaternionf = this.rotation().conjugate(new Quaternionf());
            this.cachedViewRotMatrix.rotation((Quaternionfc)quaternionf);
            this.matrixPropertiesDirty &= 0xFFFFFFFE;
        }
        return matrix4f.set((Matrix4fc)this.cachedViewRotMatrix);
    }

    private void alignWithEntity(float f) {
        NewMinecartBehavior newMinecartBehavior;
        Object object;
        Entity entity;
        if (this.entity.isPassenger() && (entity = this.entity.getVehicle()) instanceof Minecart && (entity = (object = (Minecart)entity).getBehavior()) instanceof NewMinecartBehavior && (newMinecartBehavior = (NewMinecartBehavior)entity).cartHasPosRotLerp()) {
            entity = object.getPassengerRidingPosition(this.entity).subtract(object.position()).subtract(this.entity.getVehicleAttachmentPoint((Entity)object)).add(new Vec3(0.0, (double)Mth.lerp((float)f, (float)this.eyeHeightOld, (float)this.eyeHeight), 0.0));
            this.setRotation(this.entity.getViewYRot(f), this.entity.getViewXRot(f));
            this.setPosition(newMinecartBehavior.getCartLerpPosition(f).add((Vec3)entity));
        } else {
            this.setRotation(this.entity.getViewYRot(f), this.entity.getViewXRot(f));
            this.setPosition(Mth.lerp((double)f, (double)this.entity.xo, (double)this.entity.getX()), Mth.lerp((double)f, (double)this.entity.yo, (double)this.entity.getY()) + (double)Mth.lerp((float)f, (float)this.eyeHeightOld, (float)this.eyeHeight), Mth.lerp((double)f, (double)this.entity.zo, (double)this.entity.getZ()));
        }
        boolean bl = this.detached = !this.minecraft.options.getCameraType().isFirstPerson();
        if (this.detached) {
            Entity entity2;
            if (this.minecraft.options.getCameraType().isMirrored()) {
                this.setRotation(this.yRot + 180.0f, -this.xRot);
            }
            float f2 = 4.0f;
            float f3 = 1.0f;
            Entity entity3 = this.entity;
            if (entity3 instanceof LivingEntity) {
                entity = (LivingEntity)entity3;
                f3 = ((LivingEntity)entity).getScale();
                f2 = (float)((LivingEntity)entity).getAttributeValue((Holder<Attribute>)Attributes.CAMERA_DISTANCE);
            }
            float f4 = f3;
            float f5 = f2;
            if (this.entity.isPassenger() && (entity2 = this.entity.getVehicle()) instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)entity2;
                f4 = livingEntity.getScale();
                f5 = (float)livingEntity.getAttributeValue((Holder<Attribute>)Attributes.CAMERA_DISTANCE);
            }
            float f6 = Math.max(f3 * f2, f4 * f5);
            uI uI2 = (uI)_P.H(uI.class);
            this.move(-this.getMaxZoom(uI2 != null && uI2.L() ? uI2.F().O() : f6), 0.0f, 0.0f);
        } else if (this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isSleeping()) {
            object = ((LivingEntity)this.entity).getBedOrientation();
            this.setRotation(object != null ? object.toYRot() - 180.0f : 0.0f, 0.0f);
            this.move(0.0f, 0.15f, 0.0f);
        }
    }

    private float calculateHudFov(float f) {
        return this.modifyFovBasedOnDeathOrFluid(f, 70.0f);
    }

    private float calculateFov(float f) {
        if (this.isPanoramicMode) {
            return 90.0f;
        }
        float f2 = (float)((Integer)this.minecraft.options.fov().get()).intValue() * Mth.lerp((float)f, (float)this.oldFovModifier, (float)this.fovModifier);
        return this.modifyFovBasedOnDeathOrFluid(f, f2);
    }

    public NearPlane getNearPlane(float f) {
        double d = (double)this.projection.width() / (double)this.projection.height();
        double d2 = Math.tan((double)(f * ((float)Math.PI / 180)) / 2.0) * (double)this.projection.zNear();
        double d3 = d2 * d;
        Vec3 vec3 = new Vec3((Vector3fc)this.forwards).scale((double)this.projection.zNear());
        Vec3 vec32 = new Vec3((Vector3fc)this.left).scale(d3);
        Vec3 vec33 = new Vec3((Vector3fc)this.up).scale(d2);
        return new NearPlane(vec3, vec32, vec33);
    }

    public float getFov() {
        return this.fov;
    }

    private void tickFov() {
        float f;
        Entity entity = this.minecraft.getCameraEntity();
        if (entity instanceof AbstractClientPlayer) {
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)((Object)entity);
            entity = this.minecraft.options;
            boolean bl = entity.getCameraType().isFirstPerson();
            float f2 = ((Double)entity.fovEffectScale().get()).floatValue();
            f = abstractClientPlayer.getFieldOfViewModifier(bl, f2);
        } else {
            f = 1.0f;
        }
        this.oldFovModifier = this.fovModifier;
        this.fovModifier += (f - this.fovModifier) * 0.5f;
        this.fovModifier = Mth.clamp((float)this.fovModifier, (float)0.1f, (float)1.5f);
    }

    public boolean isDetached() {
        return this.detached;
    }

    public Vector3fc leftVector() {
        return this.left;
    }

    private float getMaxZoom(float f) {
        b b2 = new b(true);
        uI uI2 = (uI)_P.H(uI.class);
        if (uI2 != null && uI2.L() && ((Boolean)uI2.u().f()).booleanValue()) {
            b2.d((Object)Float.valueOf(f));
        }
        if (b2.a()) {
            return ((Float)b2.b()).floatValue();
        }
        float f2 = 0.1f;
        for (int i = 0; i < 8; ++i) {
            float f3;
            Vec3 vec3;
            float f4 = (i & 1) * 2 - 1;
            float f5 = (i >> 1 & 1) * 2 - 1;
            float f6 = (i >> 2 & 1) * 2 - 1;
            Vec3 vec32 = this.position.add((double)(f4 * 0.1f), (double)(f5 * 0.1f), (double)(f6 * 0.1f));
            BlockHitResult blockHitResult = this.level.clip(new ClipContext(vec32, vec3 = vec32.add(new Vec3((Vector3fc)this.forwards).scale((double)(-f))), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity));
            if (blockHitResult.getType() == HitResult.Type.MISS || !((f3 = (float)blockHitResult.getLocation().distanceToSqr(this.position)) < Mth.square((float)f))) continue;
            f = Mth.sqrt((float)f3);
        }
        return f;
    }
}
