package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.RotationRequestEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.GameModeUseItemPacketEvent;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.combat.TargetSelector;
import dev.tealaxdev.china.client.utils.combat.BoundingBoxUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.inventory.PotionUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import java.util.function.Predicate;
import java.util.Comparator;
import java.util.Iterator;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BowAimModule extends Module {
   final Setting<Boolean> targetsSetting;
   final Setting<Boolean> playersSetting;
   private final Setting<Boolean> ignoreNakedsSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> neutralsSetting;
   private final Setting<Boolean> predictionSetting;
   private final Setting<Float> predictionTicksSetting;
   private final Setting<Boolean> onlyChargedSetting;
   private float[] cachedRotations;

   private Potion findArrowPotion() {
      int slot = 0;

      while (true) {
         Inventory sizeInventory = ClientAccess.mc().player.getInventory();
         if (slot >= sizeInventory.getContainerSize()) {
            return PotionUtils.MISSING_POTION;
         }

         ItemStack stack = ClientAccess.mc().player.getInventory().getItem(slot);
         if (stack.getItem() instanceof ArrowItem) {
            return PotionUtils.getPotion(stack);
         }

         slot++;
      }
   }

   private static float[] calculateBallisticRotations(Entity target, boolean predictMotion, float predictionTicks, boolean trident) {
      LocalPlayer player = ClientAccess.mc().player;
      Vec3 targetPosition = target.position().add(0.0D, target.getBbHeight() / 2.0F + 0.1F, 0.0D);
      Vec3 eyePosition = player.getEyePosition();
      if (predictMotion) {
         targetPosition = targetPosition.add(MathUtils.getPositionDelta(target).scale(predictionTicks));
         eyePosition = eyePosition.add(MathUtils.getPositionDelta(player).scale(predictionTicks));
      }
      Vec3 delta = targetPosition.subtract(eyePosition);
      double horizontalDistance = Math.hypot(delta.x, delta.z);
      float charge;
      if (player.isHolding(Items.CROSSBOW) || trident) {
         // A crossbow fires at full power and a trident leaves the hand at its
         // fixed speed once the charge completes; only bows scale with draw.
         charge = 1.0F;
      } else {
         charge = player.getTicksUsingItem() / 20.0F;
      }
      float launchPower = Math.min((charge * charge + 2.0F * charge) / 3.0F, 1.0F);
      // The solver normalizes the launch speed to 1.0. An arrow leaves a bow at
      // 3.0 b/t, a trident at 2.5 b/t, so the shared per-tick gravity (0.05)
      // must be scaled by 1/speed^2 to keep the drop curve correct.
      double gravity = trident ? 0.008D : 0.006D;
      float powerSquared = launchPower * launchPower;
      double discriminant = launchPower * launchPower * launchPower * launchPower
         - gravity * (gravity * (horizontalDistance * horizontalDistance) + 2.0D * delta.y * powerSquared);
      if (discriminant < 0.0D) {
         return null;
      }
      float yaw = (float)(Math.atan2(delta.z, delta.x) * 180.0D / MathConstants.PI) - MathConstants.NINETY_DEGREES;
      float pitch = (float)-Math.toDegrees(Math.atan((powerSquared - Math.sqrt(discriminant)) / (gravity * horizontalDistance)));
      return Float.isFinite(yaw) && Float.isFinite(pitch) ? new float[]{yaw, pitch} : null;
   }

   @EventHandler
   private void onUseItemPacket(GameModeUseItemPacketEvent event) {
      ServerboundUseItemPacket packet = event.getPacket();
      LocalPlayer playerSnapshot = ClientAccess.mc().player;
      InteractionHand packetHand = packet.getHand();

      ItemStack heldStack = playerSnapshot.getItemInHand(packetHand);
      Item crossbow = Items.CROSSBOW;

      if (heldStack.is(crossbow) && this.cachedRotations != null) {
         event.setRotations(this.cachedRotations);
      }
   }

   @EventHandler
   private void onPlayerUpdate(RotationRequestEvent event) {
      this.cachedRotations = null;
      if (this.isWorldUnavailable()) {
         return;
      }

      Item mainHandItem = ClientAccess.mc().player.getMainHandItem().getItem();
      boolean projectileWeapon = mainHandItem instanceof ProjectileWeaponItem;
      boolean tridentWeapon = mainHandItem instanceof TridentItem
         && !EnchantmentUtils.hasEnchantment(Enchantments.RIPTIDE, ClientAccess.mc().player.getMainHandItem());

      boolean activeUse = ClientAccess.mc().player.isUsingItem();

      if (CrossbowItem.isCharged(ClientAccess.mc().player.getMainHandItem())) {
         activeUse = true;
      }

      if ((!projectileWeapon && !tridentWeapon) || !activeUse) {
         return;
      }

      if (this.onlyChargedSetting.getValue()) {
         if (mainHandItem instanceof CrossbowItem) {
            if (!CrossbowItem.isCharged(ClientAccess.mc().player.getMainHandItem())) {
               return;
            }
         } else if (tridentWeapon) {
            // A trident cannot be thrown before its 10 tick charge completes.
            if (ClientAccess.mc().player.getTicksUsingItem() < 10) {
               return;
            }
         } else if (ClientAccess.mc().player.getTicksUsingItem() < 20) {
            return;
         }
      }

      Iterator<MobEffectInstance> effects = this.findArrowPotion().getEffects().iterator();

      while (effects.hasNext()) {
         MobEffectInstance effect = effects.next();

         Holder<MobEffect> effectHolder = effect.getEffect();
         MobEffect effectType = effectHolder.value();

         if (effectType.isBeneficial() && effectHolder != MobEffects.SLOW_FALLING && effectHolder != MobEffects.JUMP_BOOST) {
            return;
         }
      }

      TargetSelector selectionBuilder = new TargetSelector();

      selectionBuilder = selectionBuilder.withPlayers(this.playersSetting.getValue());

      selectionBuilder = selectionBuilder.withNeutrals(this.neutralsSetting.getValue());

      selectionBuilder = selectionBuilder.withAnimals(this.animalsSetting.getValue());

      selectionBuilder = selectionBuilder.withHostiles(this.hostilesSetting.getValue());

      TargetSelector sortBuilder = selectionBuilder.ignoreNakeds(this.ignoreNakedsSetting.getValue());
      Comparator<Entity> angularOrder = Comparator.comparing(BowAimModule::getAngularDistance);
      selectionBuilder = sortBuilder.sortBy(angularOrder);

      Entity target = selectionBuilder.visibleRange(128.0F).select();
      if (target == null || target instanceof EnderMan) {
         return;
      }

      AABB targetBounds = target.getBoundingBox();

      Vec3 targetCenter = targetBounds.getCenter();

      if (!RotationManager.isVisible(targetBounds)) {
         return;
      }

      if (!WorldUtils.canSeeFromEyes(targetCenter)) {
         return;
      }

      double targetDistance = target.position().distanceTo(ClientAccess.mc().player.getEyePosition());

      float distanceLeadTicks = (float)(targetDistance / 8.0D);

      boolean predictMotion = this.predictionSetting.getValue();
      float predictionTicks = predictMotion
         ? this.predictionTicksSetting.getValue() + distanceLeadTicks
         : 0.0F;
      float[] rotations = calculateBallisticRotations(target, predictMotion, predictionTicks, tridentWeapon);
      if (rotations == null) {
         return;
      }

      if (Float.isNaN(rotations[0])) {
         return;
      }

      if (Float.isNaN(rotations[1])) {
         return;
      }

      this.cachedRotations = rotations;

      ClientContext.rotationManager.requestRotation(rotations, 5, true);
   }

   private static float getAngularDistance(Entity target) {
      Vec3 pointSnapshot = ClientAccess.mc().player.getEyePosition();

      AABB targetBounds = target.getBoundingBox();

      pointSnapshot = BoundingBoxUtils.clampToBounds(pointSnapshot, targetBounds);

      return MathUtils.cameraRotationDifference(pointSnapshot);
   }

   public BowAimModule() {
      super("BowAim", "Helps aiming with bows.", ModuleCategory.COMBAT, new String[0]);
      this.targetsSetting = this.add(new BooleanSetting("Targets", true).markAsGroup());
      Predicate<Object> playersVisibility = unused -> this.targetsSetting.isExpanded();
      this.playersSetting = this.add(new BooleanSetting("Players", true, playersVisibility).markVisibilityDependency());
      Predicate<Object> nakedsVisibility = unused -> this.targetsSetting.isExpanded() && this.playersSetting.isExpanded();
      this.ignoreNakedsSetting = this.add(new BooleanSetting("IgnoreNakeds", false, nakedsVisibility));
      Predicate<Object> animalsVisibility = unused -> this.targetsSetting.isExpanded();
      this.animalsSetting = this.add(new BooleanSetting("Animals", false, animalsVisibility));
      Predicate<Object> hostilesVisibility = unused -> this.targetsSetting.isExpanded();
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", true, hostilesVisibility));
      this.neutralsSetting = this.add(new BooleanSetting("Neutrals", false).dependsOn(this.targetsSetting));
      this.predictionSetting = this.add(new BooleanSetting("Prediction", true));
      NumberSetting<Float> predictionTicks = new NumberSetting<>("PredictionTicks", 4.0F, 0.0F, 10.0F);
      this.predictionTicksSetting = this.add(predictionTicks.dependsOn(this.predictionSetting));
      this.onlyChargedSetting = this.add(new BooleanSetting("OnlyCharged", true));
   }
}
