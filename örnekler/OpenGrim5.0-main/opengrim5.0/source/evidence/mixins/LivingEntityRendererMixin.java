 

















package grim.mixins;

import a.Dr;
import a.SI;
import a.TU;
import a.Yi;
import a.su;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import grim.mixin.Mixin;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.impl.client.rendering.ArmorRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;

@Mixin(target = "net.minecraft.client.renderer.entity.LivingEntityRenderer")
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
extends EntityRenderer<T, S>
implements RenderLayerParent<S, M> {
    
    
    
    private boolean wrapToggleDefaultHeadItem(ItemStack itemStack, EquipmentSlot equipmentSlot, Operation operation, LivingEntity livingEntity) {
        if (((Boolean)operation.call(new Object[]{itemStack, equipmentSlot})).booleanValue()) {
            return true;
        }
        ArmorRenderer armorRenderer = ArmorRendererRegistryImpl.get((Item)itemStack.getItem());
        return armorRenderer != null && !armorRenderer.shouldRenderDefaultHeadItem(livingEntity, itemStack);
    }

    
    
    private boolean bridge31(ItemStack itemStack, EquipmentSlot equipmentSlot, Operation operation, LocalRef localRef) {
        return this.wrapToggleDefaultHeadItem(itemStack, equipmentSlot, operation, (LivingEntity)localRef.get());
    }

    
    
    public void submit(S object, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        Direction direction;
        CancellableEvent event = new CancellableEvent(true);
        object = (LivingEntityRenderState)object;
        LivingEntity livingEntity = (LivingEntity)Dr.H(object);
        Yi yi = new Yi(su.P((LivingEntity)livingEntity), ((LivingEntityRenderState)object).lightCoords == 0xF000F0);
        yi.R();
        if (yi.w()) {
            event.setCancelled(true);
        }
        if (event.isCancelled() && UD.b((SI)su.P((LivingEntity)livingEntity))) {
            super.submit(object, poseStack, submitNodeCollector, cameraRenderState);
        }
        if (event.isCancelled()) {
            return;
        }
        poseStack.pushPose();
        if (object.hasPose(Pose.SLEEPING) && (direction = ((LivingEntityRenderState)object).bedOrientation) != null) {
            float f = ((LivingEntityRenderState)object).eyeHeight - 0.1f;
            poseStack.translate((float)(-direction.getStepX()) * f, 0.0f, (float)(-direction.getStepZ()) * f);
        }
        float f = ((LivingEntityRenderState)object).scale;
        poseStack.scale(f, f, f);
        this.setupRotations(object, poseStack, ((LivingEntityRenderState)object).bodyRot, f);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        this.scale(object, poseStack);
        poseStack.translate(0.0f, -1.501f, 0.0f);
        boolean bl = this.isBodyVisible(object);
        boolean bl2 = !bl && !((LivingEntityRenderState)object).isInvisibleToPlayer;
        RenderType renderType = this.getRenderType(object, bl, bl2, object.appearsGlowing());
        if (renderType != null) {
            int n = LivingEntityRenderer.getOverlayCoords(object, this.getWhiteOverlayProgress(object));
            int n2 = bl2 ? 0x26FFFFFF : -1;
            int n3 = ARGB.multiply((int)n2, (int)this.getModelTint(object));
            ModelFeatureRenderer.CrumblingOverlay crumblingOverlay = null;
            int n4 = ((LivingEntityRenderState)object).outlineColor;
            TextureAtlasSprite textureAtlasSprite = null;
            int n5 = n3;
            int n6 = n;
            int n7 = ((LivingEntityRenderState)object).lightCoords;
            RenderType renderType2 = renderType;
            PoseStack poseStack2 = poseStack;
            Object object2 = object;
            M m = this.model;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            HookBridge.c(submitNodeCollector2, m, object2, poseStack2, renderType2, n7, n6, n5, textureAtlasSprite, n4, crumblingOverlay);
        }
        if (this.shouldRenderLayers(object) && !this.layers.isEmpty()) {
            this.model.setupAnim(object);
            for (RenderLayer<S, M> renderLayer : this.layers) {
                float f2 = ((LivingEntityRenderState)object).xRot;
                float f3 = ((LivingEntityRenderState)object).yRot;
                Object object3 = object;
                int n = ((LivingEntityRenderState)object).lightCoords;
                SubmitNodeCollector submitNodeCollector3 = submitNodeCollector;
                PoseStack poseStack3 = poseStack;
                RenderLayer<S, M> renderLayer2 = renderLayer;
                HookBridge.l(renderLayer2, poseStack3, submitNodeCollector3, n, object3, f3, f2);
            }
        }
        poseStack.popPose();
        super.submit(object, poseStack, submitNodeCollector, cameraRenderState);
    }

    
    public void extractRenderState(T object, S object2, float f) {
        Object object3;
        super.extractRenderState(object, object2, f);
        float f2 = Mth.rotLerp((float)f, (float)((LivingEntity)object).yHeadRotO, (float)((LivingEntity)object).yHeadRot);
        TU tU = Dr.P(object, (float)f);
        float f3 = tU != null ? tU.b() : f2;
        ((LivingEntityRenderState)object2).bodyRot = LivingEntityRenderer.solveBodyRot(object, f3, f);
        ((LivingEntityRenderState)object2).yRot = Mth.wrapDegrees((float)(f3 - ((LivingEntityRenderState)object2).bodyRot));
        float f4 = ((Entity)object).getXRot(f);
        TU tU2 = Dr.P(object, (float)f);
        ((LivingEntityRenderState)object2).xRot = tU2 != null ? tU2.i() : f4;
        ((LivingEntityRenderState)object2).isUpsideDown = this.isEntityUpsideDown(object);
        if (((LivingEntityRenderState)object2).isUpsideDown) {
            ((LivingEntityRenderState)object2).xRot *= -1.0f;
            ((LivingEntityRenderState)object2).yRot *= -1.0f;
        }
        if (!((Entity)object).isPassenger() && ((LivingEntity)object).isAlive()) {
            ((LivingEntityRenderState)object2).walkAnimationPos = ((LivingEntity)object).walkAnimation.position(f);
            ((LivingEntityRenderState)object2).walkAnimationSpeed = ((LivingEntity)object).walkAnimation.speed(f);
        } else {
            ((LivingEntityRenderState)object2).walkAnimationPos = 0.0f;
            ((LivingEntityRenderState)object2).walkAnimationSpeed = 0.0f;
        }
        Object object4 = ((Entity)object).getVehicle();
        if (object4 instanceof LivingEntity) {
            object3 = (LivingEntity)object4;
            ((LivingEntityRenderState)object2).wornHeadAnimationPos = ((LivingEntity)object3).walkAnimation.position(f);
        } else {
            ((LivingEntityRenderState)object2).wornHeadAnimationPos = ((LivingEntityRenderState)object2).walkAnimationPos;
        }
        ((LivingEntityRenderState)object2).scale = ((LivingEntity)object).getScale();
        ((LivingEntityRenderState)object2).ageScale = ((LivingEntity)object).getAgeScale();
        ((LivingEntityRenderState)object2).pose = ((Entity)object).getPose();
        ((LivingEntityRenderState)object2).bedOrientation = ((LivingEntity)object).getBedOrientation();
        if (((LivingEntityRenderState)object2).bedOrientation != null) {
            ((LivingEntityRenderState)object2).eyeHeight = ((Entity)object).getEyeHeight(Pose.STANDING);
        }
        ((LivingEntityRenderState)object2).isFullyFrozen = ((Entity)object).isFullyFrozen();
        ((LivingEntityRenderState)object2).isBaby = ((LivingEntity)object).isBaby();
        ((LivingEntityRenderState)object2).isInWater = ((Entity)object).isInWater();
        ((LivingEntityRenderState)object2).isAutoSpinAttack = ((LivingEntity)object).isAutoSpinAttack();
        ((LivingEntityRenderState)object2).ticksSinceKineticHitFeedback = ((LivingEntity)object).getTicksSinceLastKineticHitFeedback(f);
        ((LivingEntityRenderState)object2).hasRedOverlay = ((LivingEntity)object).hurtTime > 0 || ((LivingEntity)object).deathTime > 0;
        object3 = ((LivingEntity)object).getItemBySlot(EquipmentSlot.HEAD);
        Object object5 = ((ItemStack)object3).getItem();
        if (object5 instanceof BlockItem && (object5 = (object4 = (BlockItem)object5).getBlock()) instanceof AbstractSkullBlock) {
            AbstractSkullBlock abstractSkullBlock = (AbstractSkullBlock)object5;
            ((LivingEntityRenderState)object2).wornHeadType = abstractSkullBlock.getType();
            ((LivingEntityRenderState)object2).wornHeadProfile = (ResolvableProfile)object3.get(DataComponents.PROFILE);
            ((LivingEntityRenderState)object2).headItem.clear();
        } else {
            ((LivingEntityRenderState)object2).wornHeadType = null;
            ((LivingEntityRenderState)object2).wornHeadProfile = null;
            EquipmentSlot equipmentSlot = EquipmentSlot.HEAD;
            Object object6 = object3;
            Operation operation = objectArray -> {
                WrapOperationRuntime.checkArgumentCount((Object[])objectArray, (int)2, (String)"[net.minecraft.world.item.ItemStack, net.minecraft.world.entity.EquipmentSlot]");
                return HumanoidArmorLayer.shouldRender((ItemStack)((ItemStack)objectArray[0]), (EquipmentSlot)((EquipmentSlot)objectArray[1]));
            };
            LocalRefImpl localRefImpl = new LocalRefImpl();
            localRefImpl.init(object);
            object = (LivingEntity)localRefImpl.dispose();
            if (!this.bridge31((ItemStack)object6, equipmentSlot, operation, (LocalRef)localRefImpl)) {
                this.itemModelResolver.updateForLiving(((LivingEntityRenderState)object2).headItem, (ItemStack)object3, ItemDisplayContext.HEAD, object);
            } else {
                ((LivingEntityRenderState)object2).headItem.clear();
            }
        }
        ((LivingEntityRenderState)object2).deathTime = ((LivingEntity)object).deathTime > 0 ? (float)((LivingEntity)object).deathTime + f : 0.0f;
        object4 = Minecraft.getInstance();
        ((LivingEntityRenderState)object2).isInvisibleToPlayer = ((LivingEntityRenderState)object2).isInvisible && ((Entity)object).isInvisibleTo(((Minecraft)((Object)object4)).player);
        CancellableEvent event = new CancellableEvent(false);
        object = (LivingEntity)object;
        object2 = (LivingEntityRenderState)object2;
        Dr.M(object2, (Entity)object);
        if (event.isCancelled()) {
            return;
        }
    }

}
