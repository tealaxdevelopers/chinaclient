 

















package grim.mixins;

import a.CNB;
import a.GX;
import a.Pg;
import a.Y7;
import a.YS;
import a.Yp;
import a.jE;
import a.tj;
import a.zd;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import grim.mixin.Mixin;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(target = "net.minecraft.client.renderer.ItemInHandRenderer")
public abstract class ItemInHandRendererMixin {
    
    
    
    private void onModifyProgressAnimation(CallbackInfo callbackInfo) {
        ItemStack itemStack = this.minecraft.player.getMainHandItem();
        if (this.mainHandItem.getItem() == itemStack.getItem() && !this.mainHandItem.getItem().allowComponentsUpdateAnimation(this.minecraft.player, InteractionHand.MAIN_HAND, this.mainHandItem, itemStack)) {
            this.mainHandItem = itemStack;
        }
        ItemStack itemStack2 = this.minecraft.player.getOffhandItem();
        if (this.offHandItem.getItem() == itemStack2.getItem() && !this.offHandItem.getItem().allowComponentsUpdateAnimation(this.minecraft.player, InteractionHand.OFF_HAND, this.offHandItem, itemStack2)) {
            this.offHandItem = itemStack2;
        }
    }

    
    
    public void tick() {
        LocalPlayer localPlayer;
        this.onModifyProgressAnimation(null);
        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;
        LocalPlayer localPlayer2 = localPlayer = this.minecraft.player;
        ItemStack itemStack = HookBridge.K(localPlayer2.getInventory());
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
        CancellableEvent event = new CancellableEvent(false);
        jE jE2 = GrimBridge.P();
        if (jE2 != null) {
            if (jE2.D()) {
                this.mainHandHeight = 1.0f;
                this.oMainHandHeight = 1.0f;
            } else if (!jE2.d()) {
                this.mainHandHeight = 1.0f;
                this.oMainHandHeight = 1.0f;
            }
        }
        if (event.isCancelled()) {
            return;
        }
    }

    
    public void itemUsed(InteractionHand interactionHand) {
        jE jE2;
        CancellableEvent event = new CancellableEvent(true);
        if (interactionHand == InteractionHand.MAIN_HAND && (jE2 = GrimBridge.P()) != null) {
            if (jE2.D()) {
                event.setCancelled(true);
            } else if (!jE2.d()) {
                event.setCancelled(true);
            }
        }
        if (event.isCancelled()) {
            return;
        }
        if (interactionHand == InteractionHand.MAIN_HAND) {
            this.mainHandHeight = 0.0f;
        } else {
            this.offHandHeight = 0.0f;
        }
    }

    
    private void submitArmWithItem(AbstractClientPlayer abstractClientPlayer, float f, float f2, InteractionHand interactionHand, float f3, ItemStack itemStack, float f4, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
        CancellableEvent event = new CancellableEvent(true);
        poseStack.pushPose();
        if (!abstractClientPlayer.isScoping()) {
            boolean bl = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm = bl ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
            boolean bl2 = humanoidArm == HumanoidArm.RIGHT;
            Yp yp = new Yp(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack));
            yp.R();
            if (yp.w()) {
                event.setCancelled(true);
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
        if (event.isCancelled()) {
            return;
        }
        if (abstractClientPlayer.isScoping()) {
            CancellableEvent event2 = new CancellableEvent(false);
            poseStack.popPose();
            if (event2.isCancelled()) {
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
            CancellableEvent event3 = new CancellableEvent(false);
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
                switch ($SwitchMap$net$minecraft$world$item$ItemUseAnimation[itemUseAnimation.ordinal()]) {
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
                switch ($SwitchMap$net$minecraft$world$item$SwingAnimationType[itemStack.getSwingAnimation().type().ordinal()]) {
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
            CancellableEvent event4 = new CancellableEvent(false);
            boolean bl7 = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidArm3 = bl7 ? abstractClientPlayer.getMainArm() : abstractClientPlayer.getMainArm().getOpposite();
            new Y7(tj.J((InteractionHand)interactionHand), tj.g((HumanoidArm)humanoidArm3), f3, (Pg)new zd(itemStack), f4, (CNB)new GX(poseStack)).R();
            this.renderItem((LivingEntity)((Object)abstractClientPlayer3), itemStack3, itemDisplayContext, poseStack3, submitNodeCollector3, n);
        }
        poseStack.popPose();
        CancellableEvent event5 = new CancellableEvent(false);
        poseStack.popPose();
        if (event5.isCancelled()) {
            return;
        }
    }

    
    private void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, float f, float f2, HumanoidArm humanoidArm) {
        CancellableEvent event = new CancellableEvent(false);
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
        HookBridge.b(poseStack2, (Quaternionfc)quaternionf);
        quaternionf = Axis.YP.rotationDegrees((localPlayer.getViewYRot(f) - f7) * 0.1f);
        poseStack2 = poseStack;
        HookBridge.b(poseStack2, (Quaternionfc)quaternionf);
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

}
