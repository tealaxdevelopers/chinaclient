 

















package grim.mixins;

import a.mz;
import a.pi;
import a.po;
import a.ro;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.mojang.blaze3d.systems.RenderSystem;
import grim.mixin.Mixin;
import grim.modules.player.CustomCameraDistance;
import grim.modules.player.Freecam;
import grim.modules.visuals.AspectRatio;
import net.caffeinemc.mods.sodium.mixin.core.render.frustum.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(target = "net.minecraft.client.Camera")
public abstract class CameraMixin {
    
    
    
    private boolean wrapPreRenderSky(LivingEntity livingEntity, Holder holder, Operation operation) {
        if (Minecraft.getInstance().gameRenderer.mainCamera().getFluidInCamera() != FogType.NONE) {
            return true;
        }
        return (Boolean)operation.call(new Object[]{livingEntity, holder});
    }

    
    
    private void onEditMatrix(CallbackInfoReturnable callbackInfoReturnable) {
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

    
    
    public void update(DeltaTracker deltaTracker) {
        boolean bl;
        AspectRatio uf2;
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
        CancellableEvent event = new CancellableEvent(false);
        float f5 = this.getCameraEntityPartialTicks(deltaTracker);
        Freecam u92 = (Freecam)GrimBridge.H(Freecam.class);
        boolean bl2 = false;
        if (u92 != null && u92.L()) {
            po2 = u92.g(f5);
            this.setPosition(pi.m((mz)u92.L(f5)));
            this.setRotation(po2.b(), po2.i());
            bl2 = true;
        }
        if ((po2 = GrimBridge.U()) != null) {
            po2.p(f5);
            uf2 = po2.h();
            if (!bl2 && uf2.u()) {
                this.setPosition(pi.m((mz)uf2.m(f5)));
                this.setRotation(uf2.m(f5), uf2.H(f5));
                bl2 = true;
            }
        }
        boolean bl3 = bl = (uf2 = (AspectRatio)GrimBridge.H(AspectRatio.class)) != null && uf2.L();
        if ((bl2 || bl) && this.capturedFrustum == null) {
            float f6 = bl ? uf2.q() : (float)Minecraft.getInstance().getWindow().getWidth() / (float)Minecraft.getInstance().getWindow().getHeight();
            float f7 = Math.max(this.getFov(), ((Integer)Minecraft.getInstance().options.fov().get()).floatValue());
            float f8 = this.depthFar > 0.0f ? this.depthFar : Math.max((float)Minecraft.getInstance().options.getEffectiveRenderDistance() * 4.0f, 4.0f);
            Matrix4f matrix4f = new Matrix4f();
            Matrix4f matrix4f2 = ro.Q((float)f7, (float)f6, (float)f8);
            Vec3 vec3 = Minecraft.getInstance().gameRenderer.mainCamera().position();
            this.cullFrustum = new Frustum((Matrix4fc)this.getViewRotationMatrix(matrix4f), matrix4f2);
            this.cullFrustum.prepare(vec3.x, vec3.y, vec3.z);
        }
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void extractRenderState(CameraRenderState cameraRenderState, float f) {
        Object object;
        cameraRenderState.initialized = this.isInitialized();
        cameraRenderState.isPanoramicMode = this.isPanoramicMode;
        cameraRenderState.isFrustumCaptured = this.capturedFrustum != null;
        cameraRenderState.smartCull = this.minecraft.smartCull;
        boolean bl = this.minecraft.player.isSpectator();
        po po2 = GrimBridge.U();
        if ((GrimBridge.e(Freecam.class) || po2 != null && po2.h().u() || bl) && this.level.getBlockState((BlockPos)this.blockPosition).isSolidRender()) {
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
            cameraRenderState.entityRenderState.doesMobEffectBlockSky = this.wrapPreRenderSky((LivingEntity)object2, holder, objectArray -> {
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

    
    private Matrix4f createProjectionMatrixForCulling() {
        float f = Math.max(this.fov, (float)((Integer)this.minecraft.options.fov().get()).intValue());
        Matrix4f matrix4f = new Matrix4f();
        Matrix4f matrix4f2 = matrix4f.perspective(f * ((float)Math.PI / 180), (float)this.minecraft.getWindow().getWidth() / (float)this.minecraft.getWindow().getHeight(), 0.05f, this.depthFar, RenderSystem.getDevice().getDeviceInfo().isZZeroToOne());
        Matrix4f matrix4f3 = matrix4f2;
        matrix4f3 = new CallbackInfoReturnable("createProjectionMatrixForCulling", true, (Object)matrix4f3);
        this.onEditMatrix((CallbackInfoReturnable)matrix4f3);
        if (matrix4f3.isCancelled()) {
            return (Matrix4f)matrix4f3.getReturnValue();
        }
        return matrix4f2;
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
            CustomCameraDistance uI2 = (CustomCameraDistance)GrimBridge.H(CustomCameraDistance.class);
            this.move(-this.getMaxZoom(uI2 != null && uI2.L() ? uI2.F().O() : f6), 0.0f, 0.0f);
        } else if (this.entity instanceof LivingEntity && ((LivingEntity)this.entity).isSleeping()) {
            object = ((LivingEntity)this.entity).getBedOrientation();
            this.setRotation(object != null ? object.toYRot() - 180.0f : 0.0f, 0.0f);
            this.move(0.0f, 0.15f, 0.0f);
        }
    }

    
    private float getMaxZoom(float f) {
        CancellableEvent event = new CancellableEvent(true);
        CustomCameraDistance uI2 = (CustomCameraDistance)GrimBridge.H(CustomCameraDistance.class);
        if (uI2 != null && uI2.L() && ((Boolean)uI2.u().f()).booleanValue()) {
            event.setReturnValue((Object)Float.valueOf(f));
        }
        if (event.isCancelled()) {
            return ((Float)event.getReturnValue()).floatValue();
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
