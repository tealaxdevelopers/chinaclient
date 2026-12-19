package dev.tealaxdev.china.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.ItemUtils;
import dev.tealaxdev.china.client.modules.combat.NoHitDelayModule;
import dev.tealaxdev.china.client.modules.misc.SwingModule;
import dev.tealaxdev.china.client.modules.render.ViewModelModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
//#if MC_1_21_8
import net.minecraft.client.renderer.MultiBufferSource;
//#else
import net.minecraft.client.renderer.SubmitNodeCollector;
//#endif
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = ItemInHandRenderer.class, priority = 9999)
public abstract class ItemInHandRendererMixin {
   @Unique
   private static final Vector3f blockingRotation = new Vector3f(
      120.0F, 15.0F, 100.0F
   );
   @Unique
   private static final Vector3f blockingTranslation = new Vector3f(
      0.15F, 0.05F, 0.0F
   );
   @Unique
   private final Vector3f itemRotation = new Vector3f(1.0F);
   @Shadow
   private ItemStack mainHandItem;
   @Shadow
   private float mainHandHeight;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private ItemStack offHandItem;
   @Shadow
   private float offHandHeight;

   @Inject(
//#if MC_26_2
      // 26.2 renamed the first-person hand pass to a submit-based API.
      method = "submitArmWithItem",
//#else
      method = "renderArmWithItem",
//#endif
      at = @At(
         value = "INVOKE",
         //#if MC_1_21_8
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
         //#else
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
         //#endif
      )
   )
   private void applyViewModelItemTransform(
      AbstractClientPlayer player,
      float partialTick,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack itemStack,
      float equipProgress,
      PoseStack pose,
      //#if MC_1_21_8
      MultiBufferSource submitNodes,
      //#else
      SubmitNodeCollector submitNodes,
      //#endif
      int light,
      CallbackInfo callback
   ) {
      boolean blockingOffsets = false;
      float offsetX = 0.0F;
      float offsetY = 0.0F;
      float offsetZ = 0.0F;
      this.itemRotation.set(0.0F);
      if (cnclient$ItemInHandRendererMixin$getNoHitDelayModule().isToggled()
         && cnclient$ItemInHandRendererMixin$getNoHitDelayModule().hasUseKeyDelayElapsed()
         && hand == InteractionHand.MAIN_HAND
         && (
            !ClientAccess.mc().player.isUsingItem()
               || !(
                  ClientAccess.mc()
                     .player
                     .getOffhandItem()
                     .getItem() instanceof ShieldItem
               )
         )
         && ItemUtils.isSword(ClientAccess.mc().player.getMainHandItem())) {
         if (ClientAccess.mc().player.getMainArm()
            == HumanoidArm.LEFT) {
            this.itemRotation
               .set(
                  this.mirrorBlockingRotationInPlace(
                     blockingRotation
                  )
               );
            offsetX += blockingTranslation.x;
         } else {
            this.itemRotation
               .set(blockingRotation);
            offsetX -= blockingTranslation.x;
         }

         offsetY += blockingTranslation.y;
         blockingOffsets = true;
      }

      if (cnclient$ItemInHandRendererMixin$getViewModel().isToggled()) {
         boolean consumable = itemStack.has(DataComponents.FOOD) || itemStack.getItem() instanceof PotionItem;
         boolean activeItemMatches = ClientAccess.mc()
               .player
               .getUseItem()
               .getItem()
            == itemStack.getItem();
         if (consumable
            && activeItemMatches
            && ClientAccess.mc().player.isUsingItem()
            && !cnclient$ItemInHandRendererMixin$getViewModel().eatingSetting.getValue()) {
            return;
         }

         if (hand == InteractionHand.MAIN_HAND) {
            offsetX += consumable && activeItemMatches
               ? 0.0F
               : -cnclient$ItemInHandRendererMixin$getViewModel().mainXSetting.getValue();
            offsetY += cnclient$ItemInHandRendererMixin$getViewModel().mainYSetting.getValue();
            offsetZ = consumable && activeItemMatches
               ? 0.0F
               : cnclient$ItemInHandRendererMixin$getViewModel().mainZSetting.getValue();
            if (!blockingOffsets) {
               this.itemRotation
                  .set(
                     cnclient$ItemInHandRendererMixin$getViewModel().mainRotateXSetting.getValue(),
                     cnclient$ItemInHandRendererMixin$getViewModel().mainRotateYSetting.getValue(),
                     cnclient$ItemInHandRendererMixin$getViewModel().mainRotateZSetting.getValue()
                  );
            }
         } else {
            offsetX += consumable && activeItemMatches
               ? 0.0F
               : cnclient$ItemInHandRendererMixin$getViewModel().offXSetting.getValue();
            offsetY = cnclient$ItemInHandRendererMixin$getViewModel().offYSetting.getValue();
            offsetZ = consumable && activeItemMatches
               ? 0.0F
               : cnclient$ItemInHandRendererMixin$getViewModel().offZSetting.getValue();
            this.itemRotation
               .set(
                  cnclient$ItemInHandRendererMixin$getViewModel().offRotateXSetting.getValue(),
                  cnclient$ItemInHandRendererMixin$getViewModel().offRotateYSetting.getValue(),
                  cnclient$ItemInHandRendererMixin$getViewModel().offRotateZSetting.getValue()
               );
         }

         Vector3f scale = cnclient$ItemInHandRendererMixin$getViewModel().getScale(hand);
         pose.scale(scale.x, scale.y, scale.z);
      }

      if (ClientAccess.mc().player.getMainArm()
         == HumanoidArm.LEFT) {
         offsetX = -offsetX;
      }

      pose.translate(offsetX, offsetY, offsetZ);
      pose.mulPose(
         Axis.XN.rotationDegrees(this.itemRotation.x)
      );
      pose.mulPose(
         Axis.YP.rotationDegrees(this.itemRotation.y)
      );
      pose.mulPose(
         Axis.ZP.rotationDegrees(this.itemRotation.z)
      );
   }

   @Inject(method = "renderPlayerArm", at = @At("HEAD"))
   private void applyViewModelArmTransform(
      //#if MC_1_21_8
      PoseStack pose, MultiBufferSource submitNodes, int light, float equipProgress, float swingProgress, HumanoidArm arm, CallbackInfo callback
      //#else
      PoseStack pose, SubmitNodeCollector submitNodes, int light, float equipProgress, float swingProgress, HumanoidArm arm, CallbackInfo callback
      //#endif
   ) {
      if (cnclient$ItemInHandRendererMixin$getViewModel().isToggled()
         && cnclient$ItemInHandRendererMixin$getViewModel().armSetting.getValue()) {
         float offsetX = -cnclient$ItemInHandRendererMixin$getViewModel().mainXSetting.getValue();
         if (ClientAccess.mc().player.getMainArm()
            == HumanoidArm.LEFT) {
            offsetX = -offsetX;
         }

         pose.translate(
            offsetX,
            cnclient$ItemInHandRendererMixin$getViewModel().mainYSetting.getValue(),
            cnclient$ItemInHandRendererMixin$getViewModel().mainZSetting.getValue()
         );
         pose.scale(
            cnclient$ItemInHandRendererMixin$getViewModel().mainScaleXSetting.getValue(),
            cnclient$ItemInHandRendererMixin$getViewModel().mainScaleYSetting.getValue(),
            cnclient$ItemInHandRendererMixin$getViewModel().mainScaleZSetting.getValue()
         );
      }
   }

   @ModifyArgs(
//#if MC_26_2
      method = "submitHandsWithItems",
//#else
      method = "renderHandsWithItems",
//#endif
      at = @At(
         value = "INVOKE",
         //#if MC_1_21_8
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
         //#else
//#if MC_26_2
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
//#else
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
//#endif
         //#endif
      ),
      require = 0
   )
   private void overrideSwingProgress(Args arguments) {
      InteractionHand hand = arguments.get(3);
      float originalProgress = arguments.<Float>get(4);
      arguments.set(
         4,
         cnclient$ItemInHandRendererMixin$getViewModel().applySwingProgressOverride(
            hand, originalProgress
         )
      );
   }

//#if MC_26_2
   @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
//#else
   @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
//#endif
   private void hideOffhandShieldForNoHitDelay(
      AbstractClientPlayer player,
      float partialTick,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack stack,
      float equipProgress,
      PoseStack poses,
      //#if MC_1_21_8
      MultiBufferSource collector,
      //#else
      SubmitNodeCollector collector,
      //#endif
      int packedLight,
      CallbackInfo callback
   ) {
      if (cnclient$ItemInHandRendererMixin$getNoHitDelayModule().isToggled()
         && hand == InteractionHand.OFF_HAND
         && stack.is(Items.SHIELD)) {
         callback.cancel();
      }
   }

//#if MC_26_2
   @WrapWithCondition(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
//#else
   @WrapWithCondition(method = "renderHandsWithItems", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V"))
//#endif
   private boolean shouldApplyHandSway(PoseStack pose, Quaternionfc rotation) {
      return !cnclient$ItemInHandRendererMixin$getViewModel().isToggled()
         || !cnclient$ItemInHandRendererMixin$getViewModel().noSwaySetting.getValue();
   }

   @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 2))
   private float overrideMainHandEquipStep(float originalStep) {
      if (cnclient$ItemInHandRendererMixin$getSwing().isToggled()
         && cnclient$ItemInHandRendererMixin$getSwing().typeSetting.getValue()
            != SwingModule.TypeChoice.VANILLA) {
         boolean legacySwing = cnclient$ItemInHandRendererMixin$getSwing().typeSetting.getValue()
            == SwingModule.TypeChoice.ONE_EIGHT;
         float attackStrength = this.minecraft.player.getAttackStrengthScale(1.0F);
         if (legacySwing) {
            attackStrength = 1.0F;
         }

         boolean itemChanged = !ItemStack.isSameItemSameComponents(
            this.mainHandItem,
            ClientAccess.mc().player.getMainHandItem()
         );
         float minimumStep = legacySwing ? -0.6F : -0.4F;
         return Mth.clamp((itemChanged ? 0.0F : attackStrength * attackStrength * attackStrength) - this.mainHandHeight, minimumStep, 0.4F);
      } else {
         return originalStep;
      }
   }

   @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 3))
   private float overrideOffHandEquipStep(float originalStep) {
      if (cnclient$ItemInHandRendererMixin$getSwing().isToggled()
         && cnclient$ItemInHandRendererMixin$getSwing().typeSetting.getValue()
            != SwingModule.TypeChoice.VANILLA) {
         boolean itemChanged = !ItemStack.isSameItemSameComponents(
            this.offHandItem,
            ClientAccess.mc().player.getOffhandItem()
         );
         if (cnclient$ItemInHandRendererMixin$getSwing().typeSetting.getValue()
               == SwingModule.TypeChoice.ONE_TWELVE
            && cnclient$ItemInHandRendererMixin$getSwing().shakeSetting.getValue()
            && cnclient$ItemInHandRendererMixin$getSwing().consumeShakeTick()) {
            itemChanged = true;
         }

         return Mth.clamp((itemChanged ? 0 : 1) - this.offHandHeight, -0.4F, 0.4F);
      } else {
         return originalStep;
      }
   }

//#if MC_26_2
   @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isAutoSpinAttack()Z"))
//#else
   @ModifyExpressionValue(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isAutoSpinAttack()Z"))
//#endif
   private boolean overrideTridentAnimation(boolean originalSpinAttack) {
      return cnclient$ItemInHandRendererMixin$getViewModel().isToggled()
            && cnclient$ItemInHandRendererMixin$getViewModel().noTridentAnimSetting.getValue()
         ? false
         : originalSpinAttack;
   }

   @ModifyArgs(method = "applyItemArmTransform", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
   private void overrideInstantSwapOffset(
      Args arguments, @Local(argsOnly = true) HumanoidArm arm
   ) {
      if (cnclient$ItemInHandRendererMixin$getViewModel().isToggled()
         && cnclient$ItemInHandRendererMixin$getViewModel().instantSwapSetting.getValue()
         && !ClientAccess.mc()
            .player
            .getItemHeldByArm(arm)
            .is(Items.SHIELD)) {
         arguments.set(1, -0.52F);
      }
   }

   @ModifyArgs(method = "applyEatTransform", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
   private void scaleEatingOffset(Args arguments) {
      if (cnclient$ItemInHandRendererMixin$getViewModel().isToggled()) {
         arguments.set(
            1,
            arguments.<Float>get(1)
               * cnclient$ItemInHandRendererMixin$getViewModel().eatMultiplierSetting.getValue()
         );
      }
   }

   @Unique
   private Vector3f mirrorBlockingRotationInPlace(Vector3f rotation) {
      // Never mutate the shared static: flipping its sign in place made the
      // left-hand blocking rotation alternate between two values every frame.
      return new Vector3f(rotation.x, -rotation.y, -rotation.z);
   }
   @Unique
   private static ViewModelModule cnclient$ItemInHandRendererMixin$getViewModel() {
      return ClientContext.getModule(ViewModelModule.class);
   }
   @Unique
   private static SwingModule cnclient$ItemInHandRendererMixin$getSwing() {
      return ClientContext.getModule(SwingModule.class);
   }
   @Unique
   private static NoHitDelayModule cnclient$ItemInHandRendererMixin$getNoHitDelayModule() {
      return ClientContext.getModule(NoHitDelayModule.class);
   }
}
