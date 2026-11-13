 
















package net.minecraft.client.renderer.entity;

import a.Dr;
import a.Li;
import a.SI;
import a.TU;
import a.UD;
import a.Yi;
import a.su;
import b.b;
import com.google.common.collect.Lists;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperationRuntime;
import com.llamalad7.mixinextras.sugar.impl.ref.generated.LocalRefImpl;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.impl.client.rendering.ArmorRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.joml.Quaternionfc;

public abstract class LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
extends EntityRenderer<T, S>
implements RenderLayerParent<S, M> {
    private static final float EYE_BED_OFFSET = 0.1f;
    protected M model;
    protected final ItemModelResolver itemModelResolver;
    protected final List<RenderLayer<S, M>> layers = Lists.newArrayList();

    public LivingEntityRenderer(EntityRendererProvider.Context context, M m, float f) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
        this.model = m;
        this.shadowRadius = f;
    }

    public void scale(S s, PoseStack poseStack) {
    }

    @Override
    public void submit(S object, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        Direction direction;
        b b2 = new b(true);
        object = (LivingEntityRenderState)object;
        LivingEntity livingEntity = (LivingEntity)Dr.H(object);
        Yi yi = new Yi(su.P((LivingEntity)livingEntity), ((LivingEntityRenderState)object).lightCoords == 0xF000F0);
        yi.R();
        if (yi.w()) {
            b2.c(true);
        }
        if (b2.a() && UD.b((SI)su.P((LivingEntity)livingEntity))) {
            super.submit(object, poseStack, submitNodeCollector, cameraRenderState);
        }
        if (b2.a()) {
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
            Li.c(submitNodeCollector2, m, object2, poseStack2, renderType2, n7, n6, n5, textureAtlasSprite, n4, crumblingOverlay);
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
                Li.l(renderLayer2, poseStack3, submitNodeCollector3, n, object3, f3, f2);
            }
        }
        poseStack.popPose();
        super.submit(object, poseStack, submitNodeCollector, cameraRenderState);
    }

    protected RenderType getRenderType(S s, boolean bl, boolean bl2, boolean bl3) {
        Identifier identifier = this.getTextureLocation(s);
        if (bl2) {
            return RenderTypes.entityTranslucentCullItemTarget((Identifier)identifier);
        }
        if (bl) {
            return this.model.renderType(identifier);
        }
        if (bl3) {
            return RenderTypes.outline((Identifier)identifier);
        }
        return null;
    }

    @Override
    protected AABB getBoundingBoxForCulling(T t) {
        AABB aABB = super.getBoundingBoxForCulling(t);
        if (((LivingEntity)t).getItemBySlot(EquipmentSlot.HEAD).is(Items.DRAGON_HEAD)) {
            float f = 0.5f;
            return aABB.inflate(0.5, 0.5, 0.5);
        }
        return aABB;
    }

    @Override
    protected float getShadowRadius(S s) {
        return super.getShadowRadius(s) * ((LivingEntityRenderState)s).scale;
    }

    protected final boolean addLayer(RenderLayer<S, M> renderLayer) {
        return this.layers.add(renderLayer);
    }

    protected boolean isBodyVisible(S s) {
        return !((LivingEntityRenderState)s).isInvisible;
    }

    protected int getModelTint(S s) {
        return -1;
    }

    protected boolean shouldRenderLayers(S s) {
        return true;
    }

    public static int getOverlayCoords(LivingEntityRenderState livingEntityRenderState, float f) {
        return OverlayTexture.pack((int)OverlayTexture.u((float)f), (int)OverlayTexture.v((boolean)livingEntityRenderState.hasRedOverlay));
    }

    protected float getWhiteOverlayProgress(S s) {
        return 0.0f;
    }

    public void setupRotations(S s, PoseStack poseStack, float f, float f2) {
        if (this.isShaking(s)) {
            f += (float)(Math.cos((float)Mth.floor((float)((LivingEntityRenderState)s).ageInTicks) * 3.25f) * Math.PI * (double)0.4f);
        }
        if (!s.hasPose(Pose.SLEEPING)) {
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(180.0f - f));
        }
        if (((LivingEntityRenderState)s).deathTime > 0.0f) {
            float f3 = (((LivingEntityRenderState)s).deathTime - 1.0f) / 20.0f * 1.6f;
            if ((f3 = Mth.sqrt((float)f3)) > 1.0f) {
                f3 = 1.0f;
            }
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f3 * this.getFlipDegrees()));
        } else if (((LivingEntityRenderState)s).isAutoSpinAttack) {
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-90.0f - ((LivingEntityRenderState)s).xRot));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(((LivingEntityRenderState)s).ageInTicks * -75.0f));
        } else if (s.hasPose(Pose.SLEEPING)) {
            Direction direction = ((LivingEntityRenderState)s).bedOrientation;
            float f4 = direction != null ? LivingEntityRenderer.sleepDirectionToRotation(direction) : f;
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f4));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(this.getFlipDegrees()));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(270.0f));
        } else if (((LivingEntityRenderState)s).isUpsideDown) {
            poseStack.translate(0.0f, (((LivingEntityRenderState)s).boundingBoxHeight + 0.1f) / f2, 0.0f);
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(180.0f));
        }
    }

    private static float sleepDirectionToRotation(Direction direction) {
        return switch (1.$SwitchMap$net$minecraft$core$Direction[direction.ordinal()]) {
            case 1 -> 90.0f;
            case 2 -> 0.0f;
            case 3 -> 270.0f;
            case 4 -> 180.0f;
            default -> 0.0f;
        };
    }

    protected float getFlipDegrees() {
        return 90.0f;
    }

    private static float solveBodyRot(LivingEntity livingEntity, float f, float f2) {
        Entity entity = livingEntity.getVehicle();
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity2 = (LivingEntity)entity;
            float f3 = Mth.rotLerp((float)f2, (float)livingEntity2.yBodyRotO, (float)livingEntity2.yBodyRot);
            float f4 = 85.0f;
            float f5 = Mth.clamp((float)Mth.wrapDegrees((float)(f - f3)), (float)-85.0f, (float)85.0f);
            f3 = f - f5;
            if (Math.abs(f5) > 50.0f) {
                f3 += f5 * 0.2f;
            }
            return f3;
        }
        return Mth.rotLerp((float)f2, (float)livingEntity.yBodyRotO, (float)livingEntity.yBodyRot);
    }

    public boolean isEntityUpsideDown(T t) {
        Component component = ((Entity)t).getCustomName();
        return component != null && LivingEntityRenderer.isUpsideDownName(component.getString());
    }

    protected static boolean isUpsideDownName(String string) {
        return "Dinnerbone".equals(string) || "Grumm".equals(string);
    }

    public boolean callAddLayer(RenderLayer renderLayer) {
        return this.addLayer(renderLayer);
    }

    @Override
    protected void extractNameTags(T t, S s, float f) {
        double d = ((LivingEntity)t).getAttribute((Holder<Attribute>)Attributes.NAME_TAG_DISTANCE).getValue();
        double d2 = ((LivingEntity)t).getAttribute((Holder<Attribute>)Attributes.BELOW_NAME_DISTANCE).getValue();
        super.extractNameTags(t, s, f, d, d2);
    }

    public M getModel() {
        return this.model;
    }

    @Override
    protected boolean shouldShowName(T t, double d) {
        boolean bl;
        if (((Entity)t).isDiscrete()) {
            float f = 32.0f;
            if (d >= 1024.0) {
                return false;
            }
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        boolean bl2 = bl = !((Entity)t).isInvisibleTo(localPlayer);
        if (t != localPlayer) {
            PlayerTeam playerTeam = ((Entity)t).getTeam();
            PlayerTeam playerTeam2 = localPlayer.getTeam();
            if (playerTeam != null) {
                Team.Visibility visibility = playerTeam.getNameTagVisibility();
                return switch (1.$SwitchMap$net$minecraft$world$scores$Team$Visibility[visibility.ordinal()]) {
                    default -> throw new MatchException(null, null);
                    case 1 -> bl;
                    case 2 -> false;
                    case 3 -> {
                        if (playerTeam2 == null) {
                            yield bl;
                        }
                        if (playerTeam.isAlliedTo((Team)playerTeam2) && (playerTeam.canSeeFriendlyInvisibles() || bl)) {
                            yield true;
                        }
                        yield false;
                    }
                    case 4 -> playerTeam2 == null ? bl : !playerTeam.isAlliedTo((Team)playerTeam2) && bl;
                };
            }
        }
        return !Minecraft.getInstance().gui.hud.isHidden() && t != minecraft.getCameraEntity() && bl && !((Entity)t).isVehicle();
    }

    @Override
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
            if (!this.wrapOperation$baa000$fabric-rendering-v1$toggleDefaultHeadItem$mixinextras$bridge$31((ItemStack)object6, equipmentSlot, operation, (LocalRef)localRefImpl)) {
                this.itemModelResolver.updateForLiving(((LivingEntityRenderState)object2).headItem, (ItemStack)object3, ItemDisplayContext.HEAD, object);
            } else {
                ((LivingEntityRenderState)object2).headItem.clear();
            }
        }
        ((LivingEntityRenderState)object2).deathTime = ((LivingEntity)object).deathTime > 0 ? (float)((LivingEntity)object).deathTime + f : 0.0f;
        object4 = Minecraft.getInstance();
        ((LivingEntityRenderState)object2).isInvisibleToPlayer = ((LivingEntityRenderState)object2).isInvisible && ((Entity)object).isInvisibleTo(((Minecraft)((Object)object4)).player);
        b b2 = new b(false);
        object = (LivingEntity)object;
        object2 = (LivingEntityRenderState)object2;
        Dr.M(object2, (Entity)object);
        if (b2.a()) {
            return;
        }
    }

    public abstract Identifier getTextureLocation(S var1);

    protected boolean isShaking(S s) {
        return ((LivingEntityRenderState)s).isFullyFrozen;
    }

    private boolean wrapOperation$baa000$fabric-rendering-v1$toggleDefaultHeadItem$mixinextras$bridge$31(ItemStack itemStack, EquipmentSlot equipmentSlot, Operation operation, LocalRef localRef) {
        return this.wrapOperation$baa000$fabric-rendering-v1$toggleDefaultHeadItem(itemStack, equipmentSlot, operation, (LivingEntity)localRef.get());
    }

    
    private boolean wrapOperation$baa000$fabric-rendering-v1$toggleDefaultHeadItem(ItemStack itemStack, EquipmentSlot equipmentSlot, Operation operation, LivingEntity livingEntity) {
        if (((Boolean)operation.call(new Object[]{itemStack, equipmentSlot})).booleanValue()) {
            return true;
        }
        ArmorRenderer armorRenderer = ArmorRendererRegistryImpl.get((Item)itemStack.getItem());
        return armorRenderer != null && !armorRenderer.shouldRenderDefaultHeadItem(livingEntity, itemStack);
    }
}
