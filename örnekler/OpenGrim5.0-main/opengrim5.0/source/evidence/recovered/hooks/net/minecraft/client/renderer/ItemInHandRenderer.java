 
















package net.minecraft.client.renderer;

import a.CNB;
import a.GX;
import a.Li;
import a.Pg;
import a.Y7;
import a.YS;
import a.Yp;
import a._P;
import a.jE;
import a.tj;
import a.zd;
import b.b;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ItemInHandRenderer {
    private static final RenderType MAP_BACKGROUND = RenderTypes.text((Identifier)Identifier.withDefaultNamespace((String)"textures/map/map_background.png"));
    private static final RenderType MAP_BACKGROUND_CHECKERBOARD = RenderTypes.text((Identifier)Identifier.withDefaultNamespace((String)"textures/map/map_background_checkerboard.png"));
    private static final float ITEM_SWING_X_POS_SCALE = -0.4f;
    private static final float ITEM_SWING_Y_POS_SCALE = 0.2f;
    private static final float ITEM_SWING_Z_POS_SCALE = -0.2f;
    private static final float ITEM_HEIGHT_SCALE = -0.6f;
    private static final float ITEM_POS_X = 0.56f;
    private static final float ITEM_POS_Y = -0.52f;
    private static final float ITEM_POS_Z = -0.72f;
    private static final float ITEM_PRESWING_ROT_Y = 45.0f;
    private static final float ITEM_SWING_X_ROT_AMOUNT = -80.0f;
    private static final float ITEM_SWING_Y_ROT_AMOUNT = -20.0f;
    private static final float ITEM_SWING_Z_ROT_AMOUNT = -20.0f;
    private static final float EAT_JIGGLE_X_ROT_AMOUNT = 10.0f;
    private static final float EAT_JIGGLE_Y_ROT_AMOUNT = 90.0f;
    private static final float EAT_JIGGLE_Z_ROT_AMOUNT = 30.0f;
    private static final float EAT_JIGGLE_X_POS_SCALE = 0.6f;
    private static final float EAT_JIGGLE_Y_POS_SCALE = -0.5f;
    private static final float EAT_JIGGLE_Z_POS_SCALE = 0.0f;
    private static final double EAT_JIGGLE_EXPONENT = 27.0;
    private static final float EAT_EXTRA_JIGGLE_CUTOFF = 0.8f;
    private static final float EAT_EXTRA_JIGGLE_SCALE = 0.1f;
    private static final float ARM_SWING_X_POS_SCALE = -0.3f;
    private static final float ARM_SWING_Y_POS_SCALE = 0.4f;
    private static final float ARM_SWING_Z_POS_SCALE = -0.4f;
    private static final float ARM_SWING_Y_ROT_AMOUNT = 70.0f;
    private static final float ARM_SWING_Z_ROT_AMOUNT = -20.0f;
    private static final float ARM_HEIGHT_SCALE = -0.6f;
    private static final float ARM_POS_SCALE = 0.8f;
    private static final float ARM_POS_X = 0.8f;
    private static final float ARM_POS_Y = -0.75f;
    private static final float ARM_POS_Z = -0.9f;
    private static final float ARM_PRESWING_ROT_Y = 45.0f;
    private static final float ARM_PREROTATION_X_OFFSET = -1.0f;
    private static final float ARM_PREROTATION_Y_OFFSET = 3.6f;
    private static final float ARM_PREROTATION_Z_OFFSET = 3.5f;
    private static final float ARM_POSTROTATION_X_OFFSET = 5.6f;
    private static final int ARM_ROT_X = 200;
    private static final int ARM_ROT_Y = -135;
    private static final int ARM_ROT_Z = 120;
    private static final float MAP_SWING_X_POS_SCALE = -0.4f;
    private static final float MAP_SWING_Z_POS_SCALE = -0.2f;
    private static final float MAP_HANDS_POS_X = 0.0f;
    private static final float MAP_HANDS_POS_Y = 0.04f;
    private static final float MAP_HANDS_POS_Z = -0.72f;
    private static final float MAP_HANDS_HEIGHT_SCALE = -1.2f;
    private static final float MAP_HANDS_TILT_SCALE = -0.5f;
    private static final float MAP_PLAYER_PITCH_SCALE = 45.0f;
    private static final float MAP_HANDS_Z_ROT_AMOUNT = -85.0f;
    private static final float MAPHAND_X_ROT_AMOUNT = 45.0f;
    private static final float MAPHAND_Y_ROT_AMOUNT = 92.0f;
    private static final float MAPHAND_Z_ROT_AMOUNT = -41.0f;
    private static final float MAP_HAND_X_POS = 0.3f;
    private static final float MAP_HAND_Y_POS = -1.1f;
    private static final float MAP_HAND_Z_POS = 0.45f;
    private static final float MAP_SWING_X_ROT_AMOUNT = 20.0f;
    private static final float MAP_PRE_ROT_SCALE = 0.38f;
    private static final float MAP_GLOBAL_X_POS = -0.5f;
    private static final float MAP_GLOBAL_Y_POS = -0.5f;
    private static final float MAP_GLOBAL_Z_POS = 0.0f;
    private static final float MAP_FINAL_SCALE = 0.0078125f;
    private static final int MAP_BORDER = 7;
    private static final int MAP_HEIGHT = 128;
    private static final int MAP_WIDTH = 128;
    private static final float BOW_CHARGE_X_POS_SCALE = 0.0f;
    private static final float BOW_CHARGE_Y_POS_SCALE = 0.0f;
    private static final float BOW_CHARGE_Z_POS_SCALE = 0.04f;
    private static final float BOW_CHARGE_SHAKE_X_SCALE = 0.0f;
    private static final float BOW_CHARGE_SHAKE_Y_SCALE = 0.004f;
    private static final float BOW_CHARGE_SHAKE_Z_SCALE = 0.0f;
    private static final float BOW_CHARGE_Z_SCALE = 0.2f;
    private static final float BOW_MIN_SHAKE_CHARGE = 0.1f;
    private final Minecraft minecraft;
    private final MapRenderState mapRenderState = new MapRenderState();
    public ItemStack mainHandItem = ItemStack.EMPTY;
    public ItemStack offHandItem = ItemStack.EMPTY;
    public float mainHandHeight;
    private float oMainHandHeight;
    public float offHandHeight;
    private float oOffHandHeight;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final ItemModelResolver itemModelResolver;

    public ItemInHandRenderer(Minecraft minecraft, EntityRenderDispatcher entityRenderDispatcher, ItemModelResolver itemModelResolver) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.itemModelResolver = itemModelResolver;
    }

    public void tick() {
        LocalPlayer localPlayer;
        this.handler$zhh000$fabric-item-api-v1$modifyProgressAnimation(null);
        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;
        LocalPlayer localPlayer2 = localPlayer = this.minecraft.player;
        ItemStack itemStack = Li.K(localPlayer2.getInventory());
        ItemStack itemStack2 = localPlayer.getOffhandItem();
        if (this.shouldInstantlyReplaceVisibleItem(this.mainHandItem, itemStack)) {
            this.mainHandItem = itemStack;
        }
        if (this.shouldInstantlyReplaceVisibleItem(this.offHandItem, itemStack2)) {
            this.offHandItem = itemStack2;
        }
        if (localPlayer.isHandsBusy()) {
            this.mainHandHeight = Mth.clamp((float)(this.mainHandHeight - 0.4f), (float)0.0f, (float)1.0f);
            this.offHandHeight = Mth.clamp((float)(this.offHandHeight - 0.4f), (float)0.0f, (float)1.0f);
        } else {
            float f = localPlayer.getItemSwapScale(1.0f);
            float f2 = this.mainHandItem != itemStack ? 0.0f : f * f * f;
            float f3 = this.offHandItem != itemStack2 ? 0.0f : 1.0f;
            this.mainHandHeight += Mth.clamp((float)(f2 - this.mainHandHeight), (float)-0.4f, (float)0.4f);
            this.offHandHeight += Mth.clamp((float)(f3 - this.offHandHeight), (float)-0.4f, (float)0.4f);
        }
        if (this.mainHandHeight < 0.1f) {
            this.mainHandItem = itemStack;
        }
        if (this.offHandHeight < 0.1f) {
            this.offHandItem = itemStack2;
        }
        b b2 = new b(false);
        jE jE2 = _P.P();
        if (jE2 != null) {
            if (jE2.D()) {
                this.mainHandHeight = 1.0f;
                this.oMainHandHeight = 1.0f;
            } else if (!jE2.d()) {
                this.mainHandHeight = 1.0f;
                this.oMainHandHeight = 1.0f;
            }
        }
        if (b2.a()) {
            return;
        }
    }

    public void renderItem(LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        if (itemStack.isEmpty()) {
            return;
        }
        ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
        this.itemModelResolver.updateForTopItem(itemStackRenderState, itemStack, itemDisplayContext, livingEntity.level(), (ItemOwner)livingEntity, livingEntity.getId() + itemDisplayContext.ordinal());
        itemStackRenderState.submit(poseStack, submitNodeCollector, n, OverlayTexture.NO_OVERLAY, 0);
    }

    private void renderMap(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, ItemStack itemStack) {
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(180.0f));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(180.0f));
        poseStack.scale(0.38f, 0.38f, 0.38f);
        poseStack.translate(-0.5f, -0.5f, 0.0f);
        poseStack.scale(0.0078125f, 0.0078125f, 0.0078125f);
        MapId mapId = (MapId)itemStack.get(DataComponents.MAP_ID);
        MapItemSavedData mapItemSavedData = MapItem.getSavedData((MapId)mapId, (Level)this.minecraft.level);
        RenderType renderType = mapItemSavedData == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD;
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            vertexConsumer.addVertex(pose, -7.0f, 135.0f, 0.0f).setColor(-1).setUv(0.0f, 1.0f).setLight(n);
            vertexConsumer.addVertex(pose, 135.0f, 135.0f, 0.0f).setColor(-1).setUv(1.0f, 1.0f).setLight(n);
            vertexConsumer.addVertex(pose, 135.0f, -7.0f, 0.0f).setColor(-1).setUv(1.0f, 0.0f).setLight(n);
            vertexConsumer.addVertex(pose, -7.0f, -7.0f, 0.0f).setColor(-1).setUv(0.0f, 0.0f).setLight(n);
        });
        if (mapItemSavedData != null) {
            MapRenderer mapRenderer = this.minecraft.getMapRenderer();
            mapRenderer.extractRenderState(mapId, mapItemSavedData, this.mapRenderState);
            mapRenderer.render(this.mapRenderState, poseStack, submitNodeCollector, false, n);
        }
    }

    public void itemUsed(InteractionHand interactionHand) {
        jE jE2;
        b b2 = new b(true);
        if (interactionHand == InteractionHand.MAIN_HAND && (jE2 = _P.P()) != null) {
            if (jE2.D()) {
                b2.c(true);
            } else if (!jE2.d()) {
                b2.c(true);
            }
        }
        if (b2.a()) {
            return;
        }
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.mainHandHeight = 0.0f;
        } else {
            this.offHandHeight = 0.0f;
        }
    }

    private void renderTwoHandedMap(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, float f, float f2, float f3) {
        float f4 = Mth.sqrt((float)f3);
        float f5 = -0.2f * Mth.sin((double)(f3 * (float)Math.PI));
        float f6 = -0.4f * Mth.sin((double)(f4 * (float)Math.PI));
        poseStack.translate(0.0f, -f5 / 2.0f, f6);
        float f7 = this.calculateMapTilt(f);
        poseStack.translate(0.0f, 0.04f + f2 * -1.2f + f7 * -0.5f, -0.72f);
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f7 * -85.0f));
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(90.0f));
            this.renderMapHand(poseStack, submitNodeCollector, n, HumanoidArm.RIGHT);
            this.renderMapHand(poseStack, submitNodeCollector, n, HumanoidArm.LEFT);
            poseStack.popPose();
        }
        float f8 = Mth.sin((double)(f4 * (float)Math.PI));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f8 * 20.0f));
        poseStack.scale(2.0f, 2.0f, 2.0f);
        this.renderMap(poseStack, submitNodeCollector, n, this.mainHandItem);
    }

    private void applyBrushTransform(PoseStack poseStack, float f, HumanoidArm humanoidArm, Player player) {
        float f2 = player.getUseItemRemainingTicks() % 10;
        float f3 = f2 - f + 1.0f;
        float f4 = 1.0f - f3 / 10.0f;
        float f5 = -90.0f;
        float f6 = 60.0f;
        float f7 = 150.0f;
        float f8 = -15.0f;
        int n = 2;
        float f9 = -15.0f + 75.0f * Mth.cos((double)(f4 * 2.0f * (float)Math.PI));
        if (humanoidArm != HumanoidArm.RIGHT) {
            poseStack.translate(0.1, 0.83, 0.35);
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-80.0f));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(-90.0f));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f9));
            poseStack.translate(-0.3, 0.22, 0.35);
        } else {
            poseStack.translate(-0.25, 0.22, 0.35);
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-80.0f));
            poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(90.0f));
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(0.0f));
            poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f9));
        }
    }

    @VisibleForTesting
    static HandRenderSelection evaluateWhichHandsToRender(LocalPlayer localPlayer) {
        boolean bl;
        ItemStack itemStack = localPlayer.getMainHandItem();
        ItemStack itemStack2 = localPlayer.getOffhandItem();
        boolean bl2 = itemStack.is(Items.BOW) || itemStack2.is(Items.BOW);
        boolean bl3 = bl = itemStack.is(Items.CROSSBOW) || itemStack2.is(Items.CROSSBOW);
        if (!bl2 && !bl) {
            return HandRenderSelection.RENDER_BOTH_HANDS;
        }
        if (localPlayer.isUsingItem()) {
            return ItemInHandRenderer.selectionUsingItemWhileHoldingBowLike(localPlayer);
        }
        if (ItemInHandRenderer.isChargedCrossbow(itemStack)) {
            return HandRenderSelection.RENDER_MAIN_HAND_ONLY;
        }
        return HandRenderSelection.RENDER_BOTH_HANDS;
    }

    private void renderMapHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, HumanoidArm humanoidArm) {
        AvatarRenderer avatarRenderer = this.entityRenderDispatcher.getPlayerRenderer((AbstractClientPlayer)this.minecraft.player);
        poseStack.pushPose();
        float f = humanoidArm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(92.0f));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(45.0f));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f * -41.0f));
        poseStack.translate(f * 0.3f, -1.1f, 0.45f);
        Identifier identifier = this.minecraft.player.getSkin().body().texturePath();
        if (humanoidArm == HumanoidArm.RIGHT) {
            avatarRenderer.renderRightHand(poseStack, submitNodeCollector, n, identifier, this.minecraft.player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            avatarRenderer.renderLeftHand(poseStack, submitNodeCollector, n, identifier, this.minecraft.player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        }
        poseStack.popPose();
    }

    private void applyItemArmTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int n = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate((float)n * 0.56f, -0.52f + f * -0.6f, -0.72f);
    }

    private float calculateMapTilt(float f) {
        float f2 = 1.0f - f / 45.0f + 0.1f;
        f2 = Mth.clamp((float)f2, (float)0.0f, (float)1.0f);
        f2 = -Mth.cos((double)(f2 * (float)Math.PI)) * 0.5f + 0.5f;
        return f2;
    }

    private static boolean isChargedCrossbow(ItemStack itemStack) {
        return itemStack.is(Items.CROSSBOW) && CrossbowItem.isCharged((ItemStack)itemStack);
    }

    private void applyEatTransform(PoseStack poseStack, float f, HumanoidArm humanoidArm, ItemStack itemStack, Player player) {
        float f2;
        float f3 = (float)player.getUseItemRemainingTicks() - f + 1.0f;
        float f4 = f3 / (float)itemStack.getUseDuration((LivingEntity)((Object)player));
        if (f4 < 0.8f) {
            f2 = Mth.abs((float)(Mth.cos((double)(f3 / 4.0f * (float)Math.PI)) * 0.1f));
            poseStack.translate(0.0f, f2, 0.0f);
        }
        f2 = 1.0f - (float)Math.pow(f4, 27.0);
        int n = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(f2 * 0.6f * (float)n, f2 * -0.5f, f2 * 0.0f);
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n * f2 * 90.0f));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f2 * 10.0f));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n * f2 * 30.0f));
    }

    private void submitArmWithItem(AbstractClientPlayer abstractClientPlayer, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        b b2 = new b(true);
        poseStack.pushPose();
        if (!abstractClientPlayer.isScoping()) {
            boolean bl = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm = bl ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
            boolean bl2 = humanoidArm == HumanoidArm.RIGHT;
            Yp yp = new Yp(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack));
            yp.R();
            if (yp.w()) {
                b2.c(true);
                int n2 = bl2 ? 1 : -1;
                float f5 = -0.4f * Mth.sin((double)(Mth.sqrt((float)0.0f) * (float)Math.PI));
                float f6 = 0.2f * Mth.sin((double)(Mth.sqrt((float)0.0f) * ((float)Math.PI * 2)));
                float f7 = -0.2f * Mth.sin((double)0.0);
                poseStack.translate((float)n2 * f5, f6, f7);
                poseStack.translate((float)n2 * 0.56f, -0.52f, -0.72f);
                if (!itemStack.isEmpty()) {
                    new Y7(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack)).R();
                    this.renderItem((LivingEntity)((Object)abstractClientPlayer), itemStack, bl2 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, poseStack, submitNodeCollector, n);
                }
                poseStack.popPose();
            }
        }
        if (b2.a()) {
            return;
        }
        if (abstractClientPlayer.isScoping()) {
            b b3 = new b(false);
            poseStack.popPose();
            if (b3.a()) {
                return;
            }
            return;
        }
        boolean bl = interactionHand == InteractionHand.MAIN_HAND;
        HumanoidArm humanoidArm = bl ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
        poseStack.pushPose();
        if (itemStack.isEmpty()) {
            if (bl && !abstractClientPlayer.isInvisible()) {
                this.renderPlayerArm(poseStack, submitNodeCollector, n, f4, f3, humanoidArm);
            }
        } else if (itemStack.has(DataComponents.MAP_ID)) {
            if (bl && this.offHandItem.isEmpty()) {
                this.renderTwoHandedMap(poseStack, submitNodeCollector, n, f2, f4, f3);
            } else {
                this.renderOneHandedMap(poseStack, submitNodeCollector, n, f4, humanoidArm, f3, itemStack);
            }
        } else if (itemStack.is(Items.CROSSBOW)) {
            int n3;
            this.applyItemArmTransform(poseStack, humanoidArm, f4);
            boolean bl3 = CrossbowItem.isCharged((ItemStack)itemStack);
            boolean bl4 = humanoidArm == HumanoidArm.RIGHT;
            int n4 = n3 = bl4 ? 1 : -1;
            if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getUseItemRemainingTicks() > 0 && abstractClientPlayer.getUsedItemHand() == interactionHand && !bl3) {
                poseStack.translate((float)n3 * -0.4785682f, -0.094387f, 0.05731531f);
                poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-11.935f));
                poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n3 * 65.3f));
                poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n3 * -9.785f));
                float f8 = (float)itemStack.getUseDuration((LivingEntity)((Object)abstractClientPlayer)) - ((float)abstractClientPlayer.getUseItemRemainingTicks() - f + 1.0f);
                float f9 = f8 / (float)CrossbowItem.getChargeDuration((ItemStack)itemStack, (LivingEntity)((Object)abstractClientPlayer));
                if (f9 > 1.0f) {
                    f9 = 1.0f;
                }
                if (f9 > 0.1f) {
                    float f10 = Mth.sin((double)((f8 - 0.1f) * 1.3f));
                    float f11 = f9 - 0.1f;
                    float f12 = f10 * f11;
                    poseStack.translate(f12 * 0.0f, f12 * 0.004f, f12 * 0.0f);
                }
                poseStack.translate(f9 * 0.0f, f9 * 0.0f, f9 * 0.04f);
                poseStack.scale(1.0f, 1.0f, 1.0f + f9 * 0.2f);
                poseStack.mulPose((Quaternionfc)Axis.YN.rotationDegrees((float)n3 * 45.0f));
            } else {
                this.swingArm(f3, poseStack, n3, humanoidArm);
                if (bl3 && f3 < 0.001f && bl) {
                    poseStack.translate((float)n3 * -0.641864f, 0.0f, 0.0f);
                    poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n3 * 10.0f));
                }
            }
            AbstractClientPlayer abstractClientPlayer2 = abstractClientPlayer;
            ItemStack itemStack2 = itemStack;
            ItemDisplayContext itemDisplayContext = bl4 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            PoseStack poseStack2 = poseStack;
            SubmitNodeCollector submitNodeCollector2 = submitNodeCollector;
            b b4 = new b(false);
            boolean bl5 = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm2 = bl5 ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
            new Y7(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm2), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack)).R();
            this.renderItem((LivingEntity)((Object)abstractClientPlayer2), itemStack2, itemDisplayContext, poseStack2, submitNodeCollector2, n);
        } else {
            int n5;
            boolean bl6 = humanoidArm == HumanoidArm.RIGHT;
            int n6 = n5 = bl6 ? 1 : -1;
            if (abstractClientPlayer.isUsingItem() && abstractClientPlayer.getUseItemRemainingTicks() > 0 && abstractClientPlayer.getUsedItemHand() == interactionHand) {
                ItemUseAnimation itemUseAnimation = itemStack.getUseAnimation();
                if (!itemUseAnimation.hasCustomArmTransform()) {
                    this.applyItemArmTransform(poseStack, humanoidArm, f4);
                }
                switch (1.$SwitchMap$net$minecraft$world$item$ItemUseAnimation[itemUseAnimation.ordinal()]) {
                    case 1: {
                        break;
                    }
                    case 2:
                    case 3: {
                        this.applyEatTransform(poseStack, f, humanoidArm, itemStack, abstractClientPlayer);
                        this.applyItemArmTransform(poseStack, humanoidArm, f4);
                        break;
                    }
                    case 4: {
                        if (itemStack.getItem() instanceof ShieldItem) break;
                        poseStack.translate((float)n5 * -0.14142136f, 0.08f, 0.14142136f);
                        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-102.25f));
                        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n5 * 13.365f));
                        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n5 * 78.05f));
                        break;
                    }
                    case 5: {
                        poseStack.translate((float)n5 * -0.2785682f, 0.18344387f, 0.15731531f);
                        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-13.935f));
                        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n5 * 35.3f));
                        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n5 * -9.785f));
                        float f13 = (float)itemStack.getUseDuration((LivingEntity)((Object)abstractClientPlayer)) - ((float)abstractClientPlayer.getUseItemRemainingTicks() - f + 1.0f);
                        float f14 = f13 / 20.0f;
                        f14 = (f14 * f14 + f14 * 2.0f) / 3.0f;
                        if (f14 > 1.0f) {
                            f14 = 1.0f;
                        }
                        if (f14 > 0.1f) {
                            float f15 = Mth.sin((double)((f13 - 0.1f) * 1.3f));
                            float f16 = f14 - 0.1f;
                            float f17 = f15 * f16;
                            poseStack.translate(f17 * 0.0f, f17 * 0.004f, f17 * 0.0f);
                        }
                        poseStack.translate(f14 * 0.0f, f14 * 0.0f, f14 * 0.04f);
                        poseStack.scale(1.0f, 1.0f, 1.0f + f14 * 0.2f);
                        poseStack.mulPose((Quaternionfc)Axis.YN.rotationDegrees((float)n5 * 45.0f));
                        break;
                    }
                    case 6: {
                        poseStack.translate((float)n5 * -0.5f, 0.7f, 0.1f);
                        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(-55.0f));
                        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n5 * 35.3f));
                        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n5 * -9.785f));
                        float f18 = (float)itemStack.getUseDuration((LivingEntity)((Object)abstractClientPlayer)) - ((float)abstractClientPlayer.getUseItemRemainingTicks() - f + 1.0f);
                        float f19 = f18 / 10.0f;
                        if (f19 > 1.0f) {
                            f19 = 1.0f;
                        }
                        if (f19 > 0.1f) {
                            float f20 = Mth.sin((double)((f18 - 0.1f) * 1.3f));
                            float f21 = f19 - 0.1f;
                            float f22 = f20 * f21;
                            poseStack.translate(f22 * 0.0f, f22 * 0.004f, f22 * 0.0f);
                        }
                        poseStack.translate(0.0f, 0.0f, f19 * 0.2f);
                        poseStack.scale(1.0f, 1.0f, 1.0f + f19 * 0.2f);
                        poseStack.mulPose((Quaternionfc)Axis.YN.rotationDegrees((float)n5 * 45.0f));
                        break;
                    }
                    case 7: {
                        this.applyBrushTransform(poseStack, f, humanoidArm, abstractClientPlayer);
                        break;
                    }
                    case 8: {
                        this.swingArm(f3, poseStack, n5, humanoidArm);
                        break;
                    }
                    case 9: {
                        poseStack.translate((float)n5 * 0.56f, -0.52f, -0.72f);
                        float f23 = (float)itemStack.getUseDuration((LivingEntity)((Object)abstractClientPlayer)) - ((float)abstractClientPlayer.getUseItemRemainingTicks() - f + 1.0f);
                        SpearAnimations.firstPersonUse((float)abstractClientPlayer.getTicksSinceLastKineticHitFeedback(f), (PoseStack)poseStack, (float)f23, (HumanoidArm)humanoidArm, (ItemStack)itemStack);
                    }
                }
            } else if (abstractClientPlayer.isAutoSpinAttack()) {
                this.applyItemArmTransform(poseStack, humanoidArm, f4);
                poseStack.translate((float)n5 * -0.4f, 0.8f, 0.3f);
                poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n5 * 65.0f));
                poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n5 * -85.0f));
            } else {
                this.applyItemArmTransform(poseStack, humanoidArm, f4);
                switch (1.$SwitchMap$net$minecraft$world$item$SwingAnimationType[itemStack.getSwingAnimation().type().ordinal()]) {
                    case 1: {
                        break;
                    }
                    case 2: {
                        this.swingArm(f3, poseStack, n5, humanoidArm);
                        break;
                    }
                    case 3: {
                        SpearAnimations.firstPersonAttack((float)f3, (PoseStack)poseStack, (int)n5, (HumanoidArm)humanoidArm);
                    }
                }
            }
            AbstractClientPlayer abstractClientPlayer3 = abstractClientPlayer;
            ItemStack itemStack3 = itemStack;
            ItemDisplayContext itemDisplayContext = bl6 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            PoseStack poseStack3 = poseStack;
            SubmitNodeCollector submitNodeCollector3 = submitNodeCollector;
            b b5 = new b(false);
            boolean bl7 = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm3 = bl7 ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
            new Y7(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm3), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack)).R();
            this.renderItem((LivingEntity)((Object)abstractClientPlayer3), itemStack3, itemDisplayContext, poseStack3, submitNodeCollector3, n);
        }
        poseStack.popPose();
        b b6 = new b(false);
        poseStack.popPose();
        if (b6.a()) {
            return;
        }
    }

    private void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, float f, float f2, HumanoidArm humanoidArm) {
        b b2 = new b(false);
        new YS((CNB)new GX(poseStack)).R();
        boolean bl = humanoidArm != HumanoidArm.LEFT;
        float f3 = bl ? 1.0f : -1.0f;
        float f4 = Mth.sqrt((float)f2);
        float f5 = -0.3f * Mth.sin((double)(f4 * (float)Math.PI));
        float f6 = 0.4f * Mth.sin((double)(f4 * ((float)Math.PI * 2)));
        float f7 = -0.4f * Mth.sin((double)(f2 * (float)Math.PI));
        poseStack.translate(f3 * (f5 + 0.64000005f), f6 + -0.6f + f * -0.6f, f7 + -0.71999997f);
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f3 * 45.0f));
        float f8 = Mth.sin((double)(f2 * f2 * (float)Math.PI));
        float f9 = Mth.sin((double)(f4 * (float)Math.PI));
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f3 * f9 * 70.0f));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f3 * f8 * -20.0f));
        LocalPlayer localPlayer = this.minecraft.player;
        poseStack.translate(f3 * -1.0f, 3.6f, 3.5f);
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f3 * 120.0f));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(200.0f));
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f3 * -135.0f));
        poseStack.translate(f3 * 5.6f, 0.0f, 0.0f);
        AvatarRenderer avatarRenderer = this.entityRenderDispatcher.getPlayerRenderer((AbstractClientPlayer)localPlayer);
        Identifier identifier = localPlayer.getSkin().body().texturePath();
        if (bl) {
            avatarRenderer.renderRightHand(poseStack, submitNodeCollector, n, identifier, localPlayer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            avatarRenderer.renderLeftHand(poseStack, submitNodeCollector, n, identifier, localPlayer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        }
    }

    private void renderOneHandedMap(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, float f, HumanoidArm humanoidArm, float f2, ItemStack itemStack) {
        float f3 = humanoidArm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.translate(f3 * 0.125f, -0.125f, 0.0f);
        if (!this.minecraft.player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees(f3 * 10.0f));
            this.renderPlayerArm(poseStack, submitNodeCollector, n, f, f2, humanoidArm);
            poseStack.popPose();
        }
        poseStack.pushPose();
        poseStack.translate(f3 * 0.51f, -0.08f + f * -1.2f, -0.75f);
        float f4 = Mth.sqrt((float)f2);
        float f5 = Mth.sin((double)(f4 * (float)Math.PI));
        float f6 = -0.5f * f5;
        float f7 = 0.4f * Mth.sin((double)(f4 * ((float)Math.PI * 2)));
        float f8 = -0.3f * Mth.sin((double)(f2 * (float)Math.PI));
        poseStack.translate(f3 * f6, f7 - 0.3f * f5, f8);
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f5 * -45.0f));
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees(f3 * f5 * -30.0f));
        this.renderMap(poseStack, submitNodeCollector, n, itemStack);
        poseStack.popPose();
    }

    public void submitHandsWithItems(float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LocalPlayer localPlayer, int n) {
        float f2;
        float f3;
        float f4 = localPlayer.getAttackAnim(f);
        InteractionHand interactionHand = (InteractionHand)MoreObjects.firstNonNull((Object)localPlayer.swingingArm, (Object)InteractionHand.MAIN_HAND);
        float f5 = localPlayer.getXRot(f);
        HandRenderSelection handRenderSelection = ItemInHandRenderer.evaluateWhichHandsToRender(localPlayer);
        float f6 = Mth.lerp((float)f, (float)localPlayer.xBobO, (float)localPlayer.xBob);
        float f7 = Mth.lerp((float)f, (float)localPlayer.yBobO, (float)localPlayer.yBob);
        Quaternionf quaternionf = Axis.XP.rotationDegrees((localPlayer.getViewXRot(f) - f6) * 0.1f);
        PoseStack poseStack2 = poseStack;
        Li.b(poseStack2, (Quaternionfc)quaternionf);
        quaternionf = Axis.YP.rotationDegrees((localPlayer.getViewYRot(f) - f7) * 0.1f);
        poseStack2 = poseStack;
        Li.b(poseStack2, (Quaternionfc)quaternionf);
        if (handRenderSelection.renderMainHand) {
            f3 = interactionHand == InteractionHand.MAIN_HAND ? f4 : 0.0f;
            f2 = this.itemModelResolver.swapAnimationScale(this.mainHandItem) * (1.0f - Mth.lerp((float)f, (float)this.oMainHandHeight, (float)this.mainHandHeight));
            this.submitArmWithItem(localPlayer, f, f5, InteractionHand.MAIN_HAND, f3, this.mainHandItem, f2, poseStack, submitNodeCollector, n);
        }
        if (handRenderSelection.renderOffHand) {
            f3 = interactionHand == InteractionHand.OFF_HAND ? f4 : 0.0f;
            f2 = this.itemModelResolver.swapAnimationScale(this.offHandItem) * (1.0f - Mth.lerp((float)f, (float)this.oOffHandHeight, (float)this.offHandHeight));
            this.submitArmWithItem(localPlayer, f, f5, InteractionHand.OFF_HAND, f3, this.offHandItem, f2, poseStack, submitNodeCollector, n);
        }
    }

    private boolean shouldInstantlyReplaceVisibleItem(ItemStack itemStack, ItemStack itemStack2) {
        if (ItemStack.matchesIgnoringComponents(itemStack, itemStack2, DataComponentType::ignoreSwapAnimation)) {
            return true;
        }
        return !this.itemModelResolver.shouldPlaySwapAnimation(itemStack2);
    }

    private static HandRenderSelection selectionUsingItemWhileHoldingBowLike(LocalPlayer localPlayer) {
        ItemStack itemStack = localPlayer.getUseItem();
        InteractionHand interactionHand = localPlayer.getUsedItemHand();
        if (itemStack.is(Items.BOW) || itemStack.is(Items.CROSSBOW)) {
            return HandRenderSelection.onlyForHand((InteractionHand)interactionHand);
        }
        return interactionHand == InteractionHand.MAIN_HAND && ItemInHandRenderer.isChargedCrossbow(localPlayer.getOffhandItem()) ? HandRenderSelection.RENDER_MAIN_HAND_ONLY : HandRenderSelection.RENDER_BOTH_HANDS;
    }

    private void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm humanoidArm, float f) {
        int n = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        float f2 = Mth.sin((double)(f * f * (float)Math.PI));
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n * (45.0f + f2 * -20.0f)));
        float f3 = Mth.sin((double)(Mth.sqrt((float)f) * (float)Math.PI));
        poseStack.mulPose((Quaternionfc)Axis.ZP.rotationDegrees((float)n * f3 * -20.0f));
        poseStack.mulPose((Quaternionfc)Axis.XP.rotationDegrees(f3 * -80.0f));
        poseStack.mulPose((Quaternionfc)Axis.YP.rotationDegrees((float)n * -45.0f));
    }

    
    private void handler$zhh000$fabric-item-api-v1$modifyProgressAnimation(CallbackInfo callbackInfo) {
        ItemStack itemStack = this.minecraft.player.getMainHandItem();
        if (this.mainHandItem.getItem() == itemStack.getItem() && !this.mainHandItem.getItem().allowComponentsUpdateAnimation(this.minecraft.player, InteractionHand.MAIN_HAND, this.mainHandItem, itemStack)) {
            this.mainHandItem = itemStack;
        }
        ItemStack itemStack2 = this.minecraft.player.getOffhandItem();
        if (this.offHandItem.getItem() == itemStack2.getItem() && !this.offHandItem.getItem().allowComponentsUpdateAnimation(this.minecraft.player, InteractionHand.OFF_HAND, this.offHandItem, itemStack2)) {
            this.offHandItem = itemStack2;
        }
    }

    private void swingArm(float f, PoseStack poseStack, int n, HumanoidArm humanoidArm) {
        float f2 = -0.4f * Mth.sin((double)(Mth.sqrt((float)f) * (float)Math.PI));
        float f3 = 0.2f * Mth.sin((double)(Mth.sqrt((float)f) * ((float)Math.PI * 2)));
        float f4 = -0.2f * Mth.sin((double)(f * (float)Math.PI));
        poseStack.translate((float)n * f2, f3, f4);
        this.applyItemArmAttackTransform(poseStack, humanoidArm, f);
    }
}
