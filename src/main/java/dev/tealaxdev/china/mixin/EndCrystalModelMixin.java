package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.modules.render.AnimationsModule;
import dev.tealaxdev.china.client.settings.options.AutoCrystalInstantChoice;
import dev.tealaxdev.china.client.modules.combat.AutoCrystalModule;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.combat.EndCrystalState;
import dev.tealaxdev.china.client.render.EntityRenderStateAccess;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.EndCrystalModel;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndCrystalModel.class)
public class EndCrystalModelMixin {
   @Shadow
   @Final
   public ModelPart base;
   @Shadow
   @Final
   public ModelPart innerGlass;
   @Shadow
   @Final
   public ModelPart outerGlass;
   @Shadow
   @Final
   public ModelPart cube;

   @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;ageInTicks:F", ordinal = 0), require = 0)
   private float applyCrystalRotationSpeed(
      float originalRotation, @Local(argsOnly = true) EndCrystalRenderState renderState
   ) {
      return originalRotation * this.updateCrystalAnimationAndGetSpeed(renderState);
   }

   @Unique
   private float updateCrystalAnimationAndGetSpeed(EndCrystalRenderState renderState) {
      Entity entity = EntityRenderStateAccess.getEntity(renderState);
      if (!(entity instanceof EndCrystal crystalEntity)) {
         // Render state without a bound entity: keep the vanilla speed.
         return 1.0F;
      }
      float speedMultiplier = 1.0F;
      if (crystalEntity.tickCount < 10
         && cnclient$EndCrystalModelMixin$getAutoCrystalModule().isToggled()
         && (cnclient$EndCrystalModelMixin$getAutoCrystalModule().instantSetting
               .getValue())
            .isEnabled()
         && ((EndCrystalState)crystalEntity).isClientAttacked()) {
         speedMultiplier *= 1.5F;
      }

      if (cnclient$EndCrystalModelMixin$getAnimationsModule().isToggled()
         && cnclient$EndCrystalModelMixin$getAnimationsModule().crystalsSetting.getValue()) {
         speedMultiplier *= cnclient$EndCrystalModelMixin$getAnimationsModule().rotationSpeedSetting.getValue();
      }
      // Always write the visibility flags: writing them only while the feature
      // was on left every crystal part hidden after the setting was disabled
      // (shouldHideCrystalPart returns false when the module is off).
      this.base.skipDraw = cnclient$EndCrystalModelMixin$getAnimationsModule().shouldHideCrystalPart(0);
      this.outerGlass.skipDraw = cnclient$EndCrystalModelMixin$getAnimationsModule().shouldHideCrystalPart(1);
      this.innerGlass.skipDraw = cnclient$EndCrystalModelMixin$getAnimationsModule().shouldHideCrystalPart(2);
      this.cube.skipDraw = cnclient$EndCrystalModelMixin$getAnimationsModule().shouldHideCrystalPart(3);
      return speedMultiplier;
   }
   @Unique
   private static AutoCrystalModule cnclient$EndCrystalModelMixin$getAutoCrystalModule() {
      return ClientContext.getModule(AutoCrystalModule.class);
   }
   @Unique
   private static AnimationsModule cnclient$EndCrystalModelMixin$getAnimationsModule() {
      return ClientContext.getModule(AnimationsModule.class);
   }
}
