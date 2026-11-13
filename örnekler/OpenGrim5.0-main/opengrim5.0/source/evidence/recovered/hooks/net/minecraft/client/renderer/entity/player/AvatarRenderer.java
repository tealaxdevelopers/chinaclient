 
















package net.minecraft.client.renderer.entity.player;

import a.D6;
import a.Dr;
import a.a_;
import a.su;
import a.zr;
import b.b;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;

public class AvatarRenderer<AvatarlikeEntity extends Avatar>
extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    public AvatarRenderer(EntityRendererProvider.Context context, boolean bl) {
        super(context, new PlayerModel(context.bakeLayer(bl ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), bl), 0.5f);
        this.addLayer(new HumanoidArmorLayer((RenderLayerParent)this, ArmorModelSet.bake((ArmorModelSet)(bl ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR), (EntityModelSet)context.getModelSet(), modelPart -> new PlayerModel((ModelPart)modelPart, bl)), context.getEquipmentRenderer()));
        this.addLayer(new PlayerItemInHandLayer<AvatarRenderState, PlayerModel>(this));
        this.addLayer(new ArrowLayer((LivingEntityRenderer)this, context));
        this.addLayer(new Deadmau5EarsLayer((RenderLayerParent)this, context.getModelSet()));
        this.addLayer(new CapeLayer(this, context.getModelSet(), context.getEquipmentAssets()));
        this.addLayer(new CustomHeadLayer((RenderLayerParent)this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new WingsLayer<AvatarRenderState, PlayerModel>(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new ParrotOnShoulderLayer((RenderLayerParent)this, context.getModelSet()));
        this.addLayer(new SpinAttackEffectLayer((RenderLayerParent)this, context.getModelSet()));
        this.addLayer(new BeeStingerLayer((LivingEntityRenderer)this, context));
    }

    @Override
    protected void scale(AvatarRenderState avatarRenderState, PoseStack poseStack) {
        float f = 0.9375f;
        poseStack.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    protected boolean shouldRenderLayers(AvatarRenderState avatarRenderState) {
        return !avatarRenderState.isSpectator;
    }

    @Override
    protected void setupRotations(AvatarRenderState avatarRenderState, PoseStack poseStack, float f, float f2) {
        float f3 = avatarRenderState.swimAmount;
        float f4 = avatarRenderState.xRot;
        if (avatarRenderState.isFallFlying) {
            super.setupRotations(avatarRenderState, poseStack, f, f2);
            float f5 = avatarRenderState.fallFlyingScale();
            if (!avatarRenderState.isAutoSpinAttack) {
                poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f5 * (-90.0f - f4)));
            }
            if (avatarRenderState.shouldApplyFlyingYRot) {
                poseStack.mulPose((Quaternionfc)Axis.YP.rotation(avatarRenderState.flyingYRot));
            }
        } else if (f3 > 0.0f) {
            super.setupRotations(avatarRenderState, poseStack, f, f2);
            float f6 = avatarRenderState.isInWater ? -90.0f - f4 : -90.0f;
            float f7 = Mth.lerp((float)f3, (float)0.0f, (float)f6);
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f7));
            if (avatarRenderState.isVisuallySwimming) {
                poseStack.translate(0.0f, -1.0f, 0.3f);
            }
        } else {
            super.setupRotations(avatarRenderState, poseStack, f, f2);
        }
    }

    @Override
    public boolean isEntityUpsideDown(AvatarlikeEntity AvatarlikeEntity) {
        if (AvatarlikeEntity.isModelPartShown(PlayerModelPart.CAPE)) {
            if (AvatarlikeEntity instanceof Player) {
                Player player = (Player)((Object)AvatarlikeEntity);
                return AvatarRenderer.isPlayerUpsideDown(player);
            }
            return super.isEntityUpsideDown(AvatarlikeEntity);
        }
        return false;
    }

    @Override
    protected boolean shouldShowName(AvatarlikeEntity AvatarlikeEntity, double d) {
        return super.shouldShowName(AvatarlikeEntity, d) && (AvatarlikeEntity.shouldShowName() || AvatarlikeEntity.hasCustomName() && AvatarlikeEntity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    public void extractRenderState(AvatarlikeEntity object, AvatarRenderState avatarRenderState, float f) {
        ItemStack itemStack;
        super.extractRenderState(object, avatarRenderState, f);
        HumanoidMobRenderer.extractHumanoidRenderState(object, (HumanoidRenderState)avatarRenderState, (float)f, (ItemModelResolver)this.itemModelResolver);
        avatarRenderState.leftArmPose = AvatarRenderer.getArmPose(object, HumanoidArm.LEFT);
        avatarRenderState.rightArmPose = AvatarRenderer.getArmPose(object, HumanoidArm.RIGHT);
        avatarRenderState.skin = ((ClientAvatarEntity)object).getSkin();
        avatarRenderState.arrowCount = object.getArrowCount();
        avatarRenderState.stingerCount = object.getStingerCount();
        avatarRenderState.isSpectator = object.isSpectator();
        avatarRenderState.showHat = object.isModelPartShown(PlayerModelPart.HAT);
        avatarRenderState.showJacket = object.isModelPartShown(PlayerModelPart.JACKET);
        avatarRenderState.showLeftPants = object.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        avatarRenderState.showRightPants = object.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        avatarRenderState.showLeftSleeve = object.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        avatarRenderState.showRightSleeve = object.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        avatarRenderState.showCape = object.isModelPartShown(PlayerModelPart.CAPE);
        this.extractFlightData(object, avatarRenderState, f);
        this.extractCapeState(object, avatarRenderState, f);
        avatarRenderState.parrotOnLeftShoulder = ((ClientAvatarEntity)object).getParrotVariantOnShoulder(true);
        avatarRenderState.parrotOnRightShoulder = ((ClientAvatarEntity)object).getParrotVariantOnShoulder(false);
        avatarRenderState.id = object.getId();
        avatarRenderState.showExtraEars = ((ClientAvatarEntity)object).showExtraEars();
        avatarRenderState.heldOnHead.clear();
        if (avatarRenderState.isUsingItem && (itemStack = object.getItemInHand(avatarRenderState.useItemHand)).is(Items.SPYGLASS)) {
            this.itemModelResolver.updateForLiving(avatarRenderState.heldOnHead, itemStack, ItemDisplayContext.HEAD, object);
        }
        b b2 = new b(false);
        object = (Avatar)object;
        a_ a_2 = D6.M((zr)su.P(object));
        Dr.J((Object)avatarRenderState, (a_)a_2);
        if (b2.a()) {
            return;
        }
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState avatarRenderState) {
        return avatarRenderState.skin.body().texturePath();
    }

    private void renderHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, Identifier identifier, ModelPart modelPart, boolean bl) {
        PlayerModel playerModel = (PlayerModel)((Object)this.getModel());
        modelPart.resetPose();
        modelPart.visible = true;
        playerModel.leftSleeve.visible = bl;
        playerModel.rightSleeve.visible = bl;
        playerModel.leftArm.zRot = -0.1f;
        playerModel.rightArm.zRot = 0.1f;
        submitNodeCollector.submitModelPart(modelPart, poseStack, RenderTypes.entityTranslucent((Identifier)identifier), n, OverlayTexture.NO_OVERLAY, null);
    }

    private static HumanoidModel.ArmPose getArmPose(Avatar avatar, HumanoidArm humanoidArm) {
        ItemStack itemStack = avatar.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack itemStack2 = avatar.getItemInHand(InteractionHand.OFF_HAND);
        HumanoidModel.ArmPose armPose = AvatarRenderer.getArmPose(avatar, itemStack, InteractionHand.MAIN_HAND);
        HumanoidModel.ArmPose armPose2 = AvatarRenderer.getArmPose(avatar, itemStack2, InteractionHand.OFF_HAND);
        if (armPose.isTwoHanded()) {
            HumanoidModel.ArmPose armPose3 = armPose2 = itemStack2.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        }
        if (avatar.getMainArm() == humanoidArm) {
            return armPose;
        }
        return armPose2;
    }

    private static HumanoidModel.ArmPose getArmPose(Avatar avatar, ItemStack itemStack, InteractionHand interactionHand) {
        SwingAnimation swingAnimation;
        if (itemStack.isEmpty()) {
            return HumanoidModel.ArmPose.EMPTY;
        }
        if (!avatar.swinging && itemStack.is(Items.CROSSBOW) && CrossbowItem.isCharged((ItemStack)itemStack)) {
            return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
        if (avatar.getUsedItemHand() == interactionHand && avatar.getUseItemRemainingTicks() > 0) {
            swingAnimation = itemStack.getUseAnimation();
            if (swingAnimation == ItemUseAnimation.BLOCK) {
                return HumanoidModel.ArmPose.BLOCK;
            }
            if (swingAnimation == ItemUseAnimation.BOW) {
                return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
            if (swingAnimation == ItemUseAnimation.TRIDENT) {
                return HumanoidModel.ArmPose.THROW_TRIDENT;
            }
            if (swingAnimation == ItemUseAnimation.CROSSBOW) {
                return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            }
            if (swingAnimation == ItemUseAnimation.SPYGLASS) {
                return HumanoidModel.ArmPose.SPYGLASS;
            }
            if (swingAnimation == ItemUseAnimation.TOOT_HORN) {
                return HumanoidModel.ArmPose.TOOT_HORN;
            }
            if (swingAnimation == ItemUseAnimation.BRUSH) {
                return HumanoidModel.ArmPose.BRUSH;
            }
            if (swingAnimation == ItemUseAnimation.SPEAR) {
                return HumanoidModel.ArmPose.SPEAR;
            }
        }
        if ((swingAnimation = (SwingAnimation)itemStack.get(DataComponents.SWING_ANIMATION)) != null && swingAnimation.type() == SwingAnimationType.STAB && avatar.swinging) {
            return HumanoidModel.ArmPose.SPEAR;
        }
        if (itemStack.is(ItemTags.SPEARS)) {
            return HumanoidModel.ArmPose.SPEAR;
        }
        return HumanoidModel.ArmPose.ITEM;
    }

    @Override
    protected void submitNameDisplay(AvatarRenderState avatarRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        int n = avatarRenderState.showExtraEars ? -10 : 0;
        this.submitNameDisplay(avatarRenderState, poseStack, submitNodeCollector, cameraRenderState, n);
        poseStack.popPose();
    }

    @Override
    public Vec3 getRenderOffset(AvatarRenderState avatarRenderState) {
        Vec3 vec3 = super.getRenderOffset(avatarRenderState);
        if (avatarRenderState.isCrouching) {
            return vec3.add(0.0, (double)(avatarRenderState.scale * -2.0f) / 16.0, 0.0);
        }
        return vec3;
    }

    public void renderRightHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, Identifier identifier, boolean bl) {
        this.renderHand(poseStack, submitNodeCollector, n, identifier, ((PlayerModel)this.model).rightArm, bl);
    }

    public void renderLeftHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, Identifier identifier, boolean bl) {
        this.renderHand(poseStack, submitNodeCollector, n, identifier, ((PlayerModel)this.model).leftArm, bl);
    }

    private void extractCapeState(AvatarlikeEntity AvatarlikeEntity, AvatarRenderState avatarRenderState, float f) {
        ClientAvatarState clientAvatarState = ((ClientAvatarEntity)AvatarlikeEntity).avatarState();
        double d = clientAvatarState.getInterpolatedCloakX(f) - Mth.lerp((double)f, (double)((Avatar)AvatarlikeEntity).xo, (double)AvatarlikeEntity.getX());
        double d2 = clientAvatarState.getInterpolatedCloakY(f) - Mth.lerp((double)f, (double)((Avatar)AvatarlikeEntity).yo, (double)AvatarlikeEntity.getY());
        double d3 = clientAvatarState.getInterpolatedCloakZ(f) - Mth.lerp((double)f, (double)((Avatar)AvatarlikeEntity).zo, (double)AvatarlikeEntity.getZ());
        float f2 = Mth.rotLerp((float)f, (float)((Avatar)AvatarlikeEntity).yBodyRotO, (float)((Avatar)AvatarlikeEntity).yBodyRot);
        double d4 = Mth.sin((double)(f2 * ((float)Math.PI / 180)));
        double d5 = -Mth.cos((double)(f2 * ((float)Math.PI / 180)));
        avatarRenderState.capeFlap = (float)d2 * 10.0f;
        avatarRenderState.capeFlap = Mth.clamp((float)avatarRenderState.capeFlap, (float)-6.0f, (float)32.0f);
        avatarRenderState.capeLean = (float)(d * d4 + d3 * d5) * 100.0f;
        avatarRenderState.capeLean *= 1.0f - avatarRenderState.fallFlyingScale();
        avatarRenderState.capeLean = Mth.clamp((float)avatarRenderState.capeLean, (float)0.0f, (float)150.0f);
        avatarRenderState.capeLean2 = (float)(d * d5 - d3 * d4) * 100.0f;
        avatarRenderState.capeLean2 = Mth.clamp((float)avatarRenderState.capeLean2, (float)-20.0f, (float)20.0f);
        float f3 = clientAvatarState.getInterpolatedBob(f);
        float f4 = clientAvatarState.getInterpolatedWalkDistance(f);
        avatarRenderState.capeFlap += Mth.sin((double)(f4 * 6.0f)) * 32.0f * f3;
    }

    private void extractFlightData(AvatarlikeEntity AvatarlikeEntity, AvatarRenderState avatarRenderState, float f) {
        avatarRenderState.fallFlyingTimeInTicks = (float)AvatarlikeEntity.getFallFlyingTicks() + f;
        Vec3 vec3 = AvatarlikeEntity.getViewVector(f);
        Vec3 vec32 = ((ClientAvatarEntity)AvatarlikeEntity).avatarState().deltaMovementOnPreviousTick().lerp(AvatarlikeEntity.getDeltaMovement(), (double)f);
        if (vec32.horizontalDistanceSqr() > (double)1.0E-5f && vec3.horizontalDistanceSqr() > (double)1.0E-5f) {
            avatarRenderState.shouldApplyFlyingYRot = true;
            double d = vec32.horizontal().normalize().dot(vec3.horizontal().normalize());
            double d2 = vec32.x * vec3.z - vec32.z * vec3.x;
            avatarRenderState.flyingYRot = (float)(Math.signum(d2) * Math.acos(Math.min(1.0, Math.abs(d))));
        } else {
            avatarRenderState.shouldApplyFlyingYRot = false;
            avatarRenderState.flyingYRot = 0.0f;
        }
    }

    public static boolean isPlayerUpsideDown(Player player) {
        return AvatarRenderer.isUpsideDownName(player.getGameProfile().name());
    }
}
