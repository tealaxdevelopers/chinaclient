package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule.InfDurabilityChoice;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule.ModeChoice;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ScreenChangeEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerPreTickEvent;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.utils.inventory.ArmorSlot;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.managers.InventoryStateManager;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.network.PacketSender;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.utils.movement.NewGrimElytraFlyHandler;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.utils.entity.PlayerStateUtils;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.utils.world.WorldUtils;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.movement.ElytraFlyModule;
import dev.tealaxdev.china.client.modules.movement.NoSlowModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.AutoArmorBlastChoice;
import dev.tealaxdev.china.client.settings.options.AutoArmorHelmetChoice;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
//#if MC_1_21_11
//#else
import net.minecraft.core.registries.BuiltInRegistries;
//#endif
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
//#if MC_1_21_11
import net.minecraft.world.inventory.ClickType;
//#else
import net.minecraft.world.inventory.ContainerInput;
//#endif
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AutoArmorModule extends Module {
   private static final double SCORE_EPSILON = 1.0E-6D;
   private static ElytraFlyModule elytraFlyModule;
   private static NoSlowModule noSlowModule;

   private static ElytraFlyModule getElytraFly() {
      if (elytraFlyModule == null) {
         elytraFlyModule = ClientContext.getModule(ElytraFlyModule.class);
      }
      return elytraFlyModule;
   }

   private static NoSlowModule getNoSlow() {
      if (noSlowModule == null) {
         noSlowModule = ClientContext.getModule(NoSlowModule.class);
      }
      return noSlowModule;
   }
   private final Setting<Integer> frequencySetting;
   private final Setting<Integer> delaySetting;
   public final Setting<Boolean> alternativeSetting;
   final Setting<Boolean> safeSetting;
   private final Setting<Integer> safeAmountSetting;
   final Setting<Boolean> inRangeSetting;
   private final Setting<Float> rangeSetting;
   private final Setting<Boolean> allowFriendsSetting;
   private final Setting<Boolean> preferencesSetting;
   final Setting<AutoArmorHelmetChoice> helmetSetting;
   private final Setting<Boolean> goldenBootsSetting;
   private final Setting<Float> piglinRangeSetting;
   private final Setting<Boolean> onlySafeSetting;
   private final Setting<AutoArmorBlastChoice> blastSetting;
   private final Setting<Boolean> bindingCurseSetting;
   private final Setting<Boolean> thornsSetting;
   public final Setting<Boolean> elytraSetting;
   private final Setting<Boolean> onlyAirSetting;
   private final Setting<Boolean> blastBootsSetting;
   private final ElapsedTimer swapDelayTimer;
   private final ElapsedTimer lastGlideTimer;
   private final ElapsedTimer safetyPredicateChangeTimer;
   private final ElapsedTimer heightPredicateChangeTimer;
   private final ElapsedTimer jumpToggleTimer;
   private boolean jumpToggleActive;
   private boolean previousJumpDown;
   private boolean previousSafetyPredicate;
   private boolean previousHeightPredicate;
   private boolean skipNextArmorUpdate;
   private final ElapsedTimer elytraEquipTimer;
   private boolean updatingArmor;
//#if MC_1_21_11
//#else
   private boolean followFlightActive;
   private boolean followElytraRequested;
//#endif
   private double nearestAdultPiglinDistance;

//#if MC_1_21_11
//#else
   /**
    * While ElytraTarget is active it lets AutoArmor decide between elytra and
    * chestplate instead of clicking slots itself.
    */
   public void setFollowFlightActive(boolean active) {
      this.followFlightActive = active;
   }

   public void requestElytra(boolean requested) {
      this.followElytraRequested = requested;
   }

//#endif
   private boolean shouldPreferGoldenHelmet() {
      return (this.helmetSetting.getValue()).isGold() && this.isPiglinWithinRange();
   }

   private boolean shouldPreferElytraForCurrentFlight() {
//#if MC_1_21_11
      ElytraFlyModule ef = getElytraFly();
      if (ef != null && ef.isToggled()) {
         Setting<ModeChoice> modeOption = ef.modeSetting;
         if (modeOption != null && modeOption.getValue() == ElytraFlyModule.ModeChoice.BOUNCE) {
            Setting<InfDurabilityChoice> durabilityOption = ef.infDurabilitySetting;
            if (durabilityOption != null) {
               return (durabilityOption.getValue()).isDisabled();
            }
//#else
      if (this.followElytraRequested) {
         return true;
      }
      ElytraFlyModule ef = getElytraFly();
      if (ef != null && ef.isToggled()) {
         Setting<ModeChoice> modeOption = ef.modeSetting;
         if (modeOption != null && modeOption.getValue() == ElytraFlyModule.ModeChoice.BOUNCE) {
            Setting<InfDurabilityChoice> durabilityOption = ef.infDurabilitySetting;
            if (durabilityOption != null) {
               return (durabilityOption.getValue()).isDisabled();
            }
//#endif
         }
      }

      if (EntityUtils.hasCollisionBelow(ClientAccess.mc().player)) {
         return false;
      }

      if (PlayerStateUtils.isInLiquid(ClientAccess.mc().player)) {
         if (!PlayerStateUtils.isFallFlying()) {
            if (ClientAccess.mc().player.isInLava()) {
               if (!this.jumpToggleTimer.hasElapsed(200L)) {
                  return true;
               }
            }

            return false;
         }
      }

//#if MC_1_21_11
//#else
      if (this.followFlightActive) {
         return true;
      }

//#endif
      return this.jumpToggleActive;
   }

   private void updateNearestAdultPiglinDistance() {
      Vec3 eyePosition = ClientAccess.mc().player.getEyePosition();

      double nearestDistance = Double.MAX_VALUE;

      Iterator entities = ClientAccess.mc().level.entitiesForRendering().iterator();

      while (entities.hasNext()) {
         Entity entity = (Entity)entities.next();
         if (entity instanceof Piglin piglin) {
            if (!piglin.isBaby()) {
               AABB bounds = entity.getBoundingBox();

               double piglinDistance = WorldUtils.distanceToBounds(eyePosition, bounds);

               nearestDistance = Math.min(nearestDistance, piglinDistance);
            }
         }
      }

      this.nearestAdultPiglinDistance = nearestDistance;
   }


   private static boolean isGoldenBootsEnabled(AutoArmorModule owner) {
      return owner.goldenBootsSetting.getValue() && owner.goldenBootsSetting.isVisible();
   }

   private boolean shouldRemoveHelmet() {
      if (!(this.helmetSetting.getValue()).isNone()) return false;

      return !this.onlySafeSetting.getValue() || this.previousSafetyPredicate && this.safetyPredicateChangeTimer.hasElapsed(500L);
   }

   private void updateArmorSafetyState() {
      if (ClientAccess.mc().player.isFallFlying()) {
         this.lastGlideTimer.reset();
      }

      double height = ClientAccess.mc().player.getY();
      boolean heightPredicate = WallsVelocityHandler.hasPlayerCollisionAtHeight(height);
      boolean previousSafety = this.previousSafetyPredicate;
      HoleManager holeManager = ClientContext.holeManager;
      if (previousSafety != holeManager.isInHole()) {
         this.safetyPredicateChangeTimer.reset();
      }
      if (this.previousHeightPredicate != heightPredicate) {
         this.heightPredicateChangeTimer.reset();
      }
      this.previousHeightPredicate = heightPredicate;
      HoleManager updatedHoleManager = ClientContext.holeManager;
      this.previousSafetyPredicate = updatedHoleManager.isInHole();
   }

   private boolean isPiglinWithinRange() {
      if (this.piglinRangeSetting.isAtMaximum()) {
         return true;
      }

      double piglinDistance = this.nearestAdultPiglinDistance;

      Float range = this.piglinRangeSetting.getValue();
      return piglinDistance <= range.floatValue();
   }

   private boolean hasRelevantPlayerInRange() {
      ClientLevel level = ClientAccess.mc().level;
      for (AbstractClientPlayer player : level.players()) {
         if (player != ClientAccess.mc().player) {
            // Ölü/seyirci oyuncular PvP tehdidi sayılmaz.
            if (!player.isAlive() || player.isSpectator()) continue;
            float distance = player.distanceTo(ClientAccess.mc().player);
            Float range = this.rangeSetting.getValue();
            if (distance <= range) {
               SocialRegistry socialRegistry = ClientContext.socialRegistry;
               GameProfile profile = player.getGameProfile();
               String playerName = profile.name();
               if (socialRegistry.isFriendName(playerName)) {
                  // A friend must not stop the scan for an actual enemy nearby.
                  if (this.allowFriendsSetting.getValue()) {
                     return true;
                  }
                  continue;
               }
               return true;
            }
         }
      }
      return false;
   }

   private static void updateJumpToggle(AutoArmorModule owner) {
      KeyMapping jumpKey = ClientAccess.mc().options.keyJump;
      boolean jumpDown = jumpKey.isDown() && ClientAccess.mc().screen == null;

      if (ClientContext.playerStateTracker.getGroundedTicks() > 1) {
         owner.jumpToggleActive = false;
      } else if (jumpDown && !owner.previousJumpDown) {
         if (owner.jumpToggleActive) {
            owner.jumpToggleTimer.reset();
         }
         owner.jumpToggleActive = true;

         owner.lastGlideTimer.reset();
      }
      owner.previousJumpDown = jumpDown;
   }

   public void skipNextArmorUpdate() {
      this.skipNextArmorUpdate = true;
   }

   private void performArmorUpdates() {
      if (this.skipNextArmorUpdate) {
         this.skipNextArmorUpdate = false;
         return;
      }
      if (this.isWorldUnavailable()) {
         return;
      }
      if (this.updatingArmor) {
         return;
      }
      LocalPlayer player = ClientAccess.mc().player;
      if (!player.isAlive() || player.isSpectator()) {
         return;
      }
      this.updatingArmor = true;
      try {
         this.updateArmorSafetyState();
         Screen currentScreen = ClientAccess.mc().screen;

         if (!this.isArmorScreenAllowed(currentScreen)) return;
         // Tüm slot indeksleri inventoryMenu'ye göre hesaplanır (kask 5, göğüs 6,
         // pantolon 7, botlar 8; hotbar 36..44). Başka bir menü açıkken (ör. bir
         // ClientScreen arkasında kalan sandık) tıklamak yanlış slotlara gider,
         // bu yüzden eşya taşımadan önce menünün bizim menümüz olduğunu doğrula.
         if (player.containerMenu != player.inventoryMenu) return;
         if (this.helmetSetting.getValue().isGold() || isGoldenBootsEnabled(this)) {
            this.updateNearestAdultPiglinDistance();
         }
         ElapsedTimer delayTimer = this.swapDelayTimer;

         long delayMillis = (this.delaySetting.getValue()).intValue();
         if (!delayTimer.hasElapsed(delayMillis)) return;

         if (this.inRangeSetting.getValue()) {
            if (!this.hasRelevantPlayerInRange()) return;
         }
         List<ArmorSwapAction> armorChanges = this.collectArmorChanges();
         if (armorChanges.isEmpty()) {
            this.swapDelayTimer.reset();
            return;
         }

         NoSlowModule ns = getNoSlow();
         if (ns != null) {
            ns.prepareForInventoryAction();
         }

         // Tüm swap dizisi tek bir batching penceresinde çalışır: her aksiyonun
         // kendi penceresini açıp kapatması Frequency > 1 + sessiz modda arada
         // close() paketi gönderilmesine yol açıyordu.
         ClientContext.inventoryStateManager.setClickBatching(true);
         try {
            // Her tıklama istemci menüsünü anında günceller. Kalan değişiklikleri
            // ilk anlık görüntüden değil, her seferinde yeniden hesaplayarak uygula:
            // aksi hâlde bayat kaynak slotlara tıklanabiliyordu.
            boolean hadElytra = PlayerStateUtils.isWearingElytra(player);
            int budget = (this.frequencySetting.getValue()).intValue();
            int appliedChanges = 0;
            while (!armorChanges.isEmpty() && appliedChanges < budget) {
               armorChanges.get(0).execute();
               appliedChanges++;
               armorChanges = appliedChanges < budget ? this.collectArmorChanges() : List.of();
            }
            if (!hadElytra && PlayerStateUtils.isWearingElytra(player)) {
               this.elytraEquipTimer.reset();
            }
         } finally {
            ClientContext.inventoryStateManager.setClickBatching(false);
         }
         this.swapDelayTimer.reset();
      } finally {
         this.updatingArmor = false;
      }
   }

   private List<ArmorSwapAction> collectArmorChanges() {
      List<ArmorSwapAction> armorChanges = new ArrayList<>();
      for (ArmorSlot armorKind : ArmorSlot.values()) {
         // Helmet=None + OnlySafe: kask güvenle çıkarılamıyorsa kaska hiç dokunma.
         if (armorKind == ArmorSlot.HELMET
            && (this.helmetSetting.getValue()).isNone()
            && !this.shouldRemoveHelmet()) {
            continue;
         }
         Inventory equippedInventory = ClientAccess.mc().player.getInventory();
         int equippedSlot = armorKind.getInventoryIndex();
         ItemStack equippedStack = equippedInventory.getItem(equippedSlot);
         ResourceKey bindingCurse = Enchantments.BINDING_CURSE;
         if (EnchantmentUtils.hasEnchantment(bindingCurse, equippedStack)) continue;
         double bestScore = this.scoreArmor(equippedStack, armorKind);
         float bestDurability = this.durabilityOf(equippedStack);
         int bestSlot = equippedSlot;
         for (int candidateSlot = 0; candidateSlot < 36; candidateSlot++) {
            ItemStack candidateStack = ClientAccess.mc().player.getInventory().getItem(candidateSlot);
            double candidateScore = this.scoreArmor(candidateStack, armorKind);
            float candidateDurability = this.durabilityOf(candidateStack);
            // Eşit puanda daha sağlam olan tercih edilir; kesin > karşılaştırması
            // iki eşya arasında gidip gelmeyi (flip-flop) engeller.
            boolean higherScore = candidateScore > bestScore + SCORE_EPSILON;
            // Sadece yedekler arasında: giyili parça, aynı puanlı bir yedek daha
            // sağlam diye değiştirilirse savaşta her hasarda zırh swap'lanır.
            boolean sameScoreButFresher = bestSlot != equippedSlot
               && Math.abs(candidateScore - bestScore) <= SCORE_EPSILON
               && candidateDurability > bestDurability;
            if (higherScore || sameScoreButFresher) {
               bestScore = candidateScore;
               bestDurability = candidateDurability;
               bestSlot = candidateSlot;
            }
         }
         if (bestSlot != equippedSlot && bestScore != -1.0D) {
            ArmorSwapAction change = new ArmorSwapAction(armorKind, bestSlot);
            change.setAlternative(this.alternativeSetting.getValue());
            armorChanges.add(change);
         }
      }
      if (this.shouldRemoveHelmet() && armorChanges.isEmpty()) {
         Inventory helmetInventory = ClientAccess.mc().player.getInventory();
         ArmorSlot helmetKind = ArmorSlot.HELMET;
         int helmetSlot = helmetKind.getInventoryIndex();
         ItemStack helmetStack = helmetInventory.getItem(helmetSlot);
         if (!helmetStack.isEmpty()) {
            ResourceKey bindingCurse = Enchantments.BINDING_CURSE;
            if (!EnchantmentUtils.hasEnchantment(bindingCurse, helmetStack)) {
               if (!InventoryUtils.isInventoryFull()) {
                  ArmorSwapAction removal = new ArmorSwapAction(ArmorSlot.HELMET, -1);
                  removal.setQuickMove(true);
                  armorChanges.add(removal);
               }
            }
         }
      }
      return armorChanges;
   }

   private boolean shouldUseBlastProtection(ArmorSlot armorKind) {
      if (this.elytraSetting.getValue()) {
         if (this.blastBootsSetting.getValue() && armorKind == ArmorSlot.BOOTS) return true;
      }
      boolean heightPredicateSettled = false;
      if (!this.previousHeightPredicate) {
         if (this.heightPredicateChangeTimer.hasElapsed(150L)) heightPredicateSettled = true;
      }

      AutoArmorBlastChoice blastChoice = this.blastSetting.getValue();
      return switch (blastChoice) {
         case NONE -> false;
         case ALL -> true;
         case LEGS -> armorKind == ArmorSlot.LEGGINGS;
         case SMART -> armorKind == ArmorSlot.LEGGINGS || armorKind == ArmorSlot.BOOTS && heightPredicateSettled;
      };
   }

   private double scoreArmor(ItemStack stack, ArmorSlot armorKind) {
      // hasarsız eşyalar damageable değildir; getDurabilityPercent bölerken 0/0 üretmesin
      float durability = this.durabilityOf(stack);

      // Tamamen bitmiş eşya hiçbir koşulda giyilmemeli (Safe kapalıyken de).
      if (stack.isDamageableItem() && durability <= 0.0F) {
         return -1.0D;
      }

      if (this.safeSetting.getValue()) {
         Integer minimumDurability = this.safeAmountSetting.getValue();
         if (durability < minimumDurability.intValue()) {
            return -1.0D;
         }
      }
      Item shieldItem = Items.SHIELD;
      if (stack.is(shieldItem)) {
         return -1.0D;
      }

      if (!this.bindingCurseSetting.getValue()) {
         ResourceKey bindingCurse = Enchantments.BINDING_CURSE;
         if (EnchantmentUtils.hasEnchantment(bindingCurse, stack)) {
            return -1.0D;
         }
      }
      Item elytraItem = Items.ELYTRA;
      if (stack.is(elytraItem) && armorKind == ArmorSlot.CHESTPLATE) {
         // Elytra modülü kapalıyken elytra asla giyilmemeli; aksi hâlde
         // AutoArmor boş göğüslüğe bile elytra takıyordu.
//#if MC_1_21_11
         if (!this.elytraSetting.getValue()) {
//#else
         if (!this.elytraSetting.getValue() && !this.followFlightActive && !this.followElytraRequested) {
//#endif
            return -1.0D;
         }
         if (durability <= 1.0F) {
            return -1.0D;
         }
         double elytraScore = 1.0D;

         // Label eskiden if'in üzerindeydi ve break yalnızca if gövdesinden
         // çıkıyordu; yani OnlyAir elytra tercihini hiçbir zaman kısamıyordu.
//#if MC_1_21_11
         boolean preferElytra = !this.onlyAirSetting.getValue()
            || this.shouldPreferElytraForCurrentFlight();
//#else
         boolean preferElytra = (!this.onlyAirSetting.getValue() && !this.followFlightActive)
            || this.shouldPreferElytraForCurrentFlight();
//#endif
         if (preferElytra) {
            elytraScore *= 9999.0D;
            // Aynı elytradan birden fazla varsa daha sağlam olan seçilsin; mending ağırlığı hâlâ baskın.
            elytraScore += durability * 0.01D;
            if (stack.isEnchanted()) {
               ResourceKey unbreaking = Enchantments.UNBREAKING;
               elytraScore += EnchantmentUtils.getLevel(unbreaking, stack);
               ResourceKey mending = Enchantments.MENDING;
               elytraScore += EnchantmentUtils.getLevel(mending, stack);
            }
         }

         ElytraFlyModule ef = getElytraFly();
         if (ef != null && ef.getActiveMode() instanceof NewGrimElytraFlyHandler flightMode) {
            if (flightMode.shouldFallWithChestplate()) {
               return -1.0D;
            }
         }
         return elytraScore;
      }
      DataComponentType<Equippable> equippableType = DataComponents.EQUIPPABLE;
      Object equippableComponent = stack.get(equippableType);
      if (equippableComponent instanceof Equippable equippable) {
         EntityType playerType = EntityType.PLAYER;
//#if MC_1_21_11
         if (equippable.canBeEquippedBy(playerType)) {
//#else
         if (equippable.canBeEquippedBy(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(playerType))) {
//#endif
            if (!(stack.getItem() instanceof BlockItem)) {
               EquipmentSlot equipmentSlot = equippable.slot();
               int equipmentIndex = equipmentSlot.getIndex();
               if (equipmentIndex == armorKind.getArmorIndex()) {
                  double armorScore = 0.0;
                  boolean hasArmorAttribute = false;
                  if (this.shouldRemoveHelmet()) {
                     if (equippable.slot() == EquipmentSlot.HEAD) {
                        return -1.0D;
                     }
                  }

                  if ((this.helmetSetting.getValue()).isTurtle()) {
                     Item turtleHelmet = Items.TURTLE_HELMET;
                     if (stack.is(turtleHelmet)) {
                        armorScore = 9999.0D;
                     }
                  }
                  if (this.shouldPreferGoldenHelmet()) {
                     Item goldenHelmet = Items.GOLDEN_HELMET;
                     if (stack.is(goldenHelmet)) {
                        armorScore = 9999.0D;
                     }
                  }
                  if (isGoldenBootsEnabled(this)) {
                     if (this.isPiglinWithinRange()) {
                        Item goldenBoots = Items.GOLDEN_BOOTS;
                        if (stack.is(goldenBoots)) {
                           armorScore = 9999.0D;
                        }
                     }
                  }
                  DataComponentType<ItemAttributeModifiers> modifiersType = DataComponents.ATTRIBUTE_MODIFIERS;
                  Object modifiersComponent = stack.get(modifiersType);
                  if (modifiersComponent instanceof ItemAttributeModifiers modifiers) {
                     Iterator modifierEntries = modifiers.modifiers().iterator();
                     while (modifierEntries.hasNext()) {
                        net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry = (net.minecraft.world.item.component.ItemAttributeModifiers.Entry)modifierEntries.next();
                        if (entry.attribute() != Attributes.ARMOR_TOUGHNESS) {
                           if (entry.attribute() != Attributes.ARMOR) continue;
                        }
                        AttributeModifier modifier = entry.modifier();
                        double amount = modifier.amount();
                        armorScore += amount * 10.0D;
                        hasArmorAttribute = true;
                     }
                  }
                  // Kask yerine balkabağı/kafa gibi zırh puanı olmayan equippable eşyalar giyilmesin.
                  if (!hasArmorAttribute) {
                     return -1.0D;
                  }
                  if (stack.isEnchanted()) {
                     ResourceKey preferredProtection = this.shouldUseBlastProtection(armorKind) ? Enchantments.BLAST_PROTECTION : Enchantments.PROTECTION;
                     ItemEnchantments enchantments = stack.getEnchantments();
                     Iterator enchantmentEntries = enchantments.entrySet().iterator();
                     while (enchantmentEntries.hasNext()) {
                        Entry entry = (Entry)enchantmentEntries.next();
                        int level = entry.getIntValue();
                        Holder enchantmentHolder = (Holder)entry.getKey();
                        TagKey curseTag = EnchantmentTags.CURSE;
                        if (enchantmentHolder.is(curseTag)) continue;
                        if (enchantmentHolder.is(preferredProtection)) {
                           armorScore += level * 3;
                        } else if (enchantmentHolder.is(Enchantments.THORNS)) {
                           // Thorns açıkken küçük bir artı, kapalıyken ceza.
                           armorScore += this.thornsSetting.getValue() ? level * 0.2D : -1.0D;
                        } else if (enchantmentHolder.is(Enchantments.MENDING)) {
                           armorScore += level * 0.5D;
                        } else if (enchantmentHolder.is(Enchantments.UNBREAKING)) {
                           armorScore += level * 0.2D;
                        } else {
                           armorScore += level * 0.1D;
                        }
                     }
                  }
                  return armorScore;
               }
            }
         }
      }
      return -1.0D;
   }

   private float durabilityOf(ItemStack stack) {
      return stack.isDamageableItem() ? InventoryUtils.getDurabilityPercent(stack) : 100.0F;
   }

   @EventHandler(priority = 100)
   private void onLocalPlayerPreTick(LocalPlayerPreTickEvent event) {
      this.performArmorUpdates();

      if (PlayerStateUtils.isWearingElytra(ClientAccess.mc().player)) {
         if (!ClientAccess.mc().player.isFallFlying()) {
            if (!EntityUtils.hasCollisionBelow(ClientAccess.mc().player)) {
               // Yalnızca AutoArmor'un az önce elytra giydirdiği durumda otomatik süzülme başlat;
               // başka bir zırh değişimi (ör. bot) uçuşu zorla başlatmamalı.
               if (!this.elytraEquipTimer.hasElapsed(300L) && this.lastGlideTimer.hasElapsed(500L)) {
                  PacketSender.sendStartFallFlying();
                  ClientAccess.mc().player.startFallFlying();
                  this.lastGlideTimer.reset();
               }
            }
         }
      }
   }

   @EventHandler
   private void onMinecraftSetScreenEvent(
      ScreenChangeEvent.Before event
   ) {
      if (!((ClientAccess)this).isWorldUnavailable()) {
         if (event.getNewScreen() == null) {
            if (RotationManager.is2b2tMode()) {
               if (!InventoryStateManager.isClickRateLimited(ClientContext.inventoryStateManager)) {
                  if (event.getPreviousScreen() instanceof AbstractContainerScreen previousContainer) {
                     AbstractContainerMenu previousMenu = previousContainer.getMenu();
                     if (previousMenu == ClientAccess.mc().player.inventoryMenu) {
                        return;
                     }
                  }

                  ClientContext.taskScheduler.scheduleRotationTask(() -> {
//#if MC_1_21_11
                     InventoryUtils.clickSlot(0, 0, ClickType.PICKUP);
                     InventoryUtils.clickSlot(0, 0, ClickType.PICKUP);
//#else
                     InventoryUtils.clickSlot(0, 0, ContainerInput.PICKUP);
                     InventoryUtils.clickSlot(0, 0, ContainerInput.PICKUP);
//#endif
                  }, 0);
               }
            }
         }
      }
   }

   @EventHandler
   private void onMinecraftTick(MinecraftTickEvent event) {
      if (!((ClientAccess)this).isWorldUnavailable()) {
         updateJumpToggle(this);
      }
   }

   private boolean isArmorScreenAllowed(Screen screen) {
      if (screen instanceof ClientScreen) return true;
      return screen instanceof AbstractContainerScreen ? screen instanceof InventoryScreen : true;
   }

   public static void bindModuleRegistry(ModuleRegistry registry) {
      elytraFlyModule = (ElytraFlyModule)registry.getModule(
         ElytraFlyModule.class
      );
      noSlowModule = (NoSlowModule)registry.getModule(NoSlowModule.class);
   }

   public AutoArmorModule() {
      super("AutoArmor", "Equips the best armor in your inventory for you.", ModuleCategory.COMBAT, new String[0]);
      this.frequencySetting = this.add(new NumberSetting<>("Frequency", 1, 1, 4));
      this.delaySetting = this.add(new NumberSetting<>("Delay", 50, 0, 500).withUnit("ms"));
      this.alternativeSetting = this.add(new BooleanSetting("Alternative", false));
      this.safeSetting = this.add(new BooleanSetting("Safe", false).markVisibilityDependency());
      Predicate<Object> safeAmountVisibility = unused -> {
         Setting<Boolean> setting = this.safeSetting;
         return setting.isExpanded();
      };
      this.safeAmountSetting = this.add(new NumberSetting<>("SafeAmount", 5, 1, 100, safeAmountVisibility).withUnit("%"));
      this.inRangeSetting = this.add(new BooleanSetting("InRange", false).markVisibilityDependency());
      Predicate<Object> rangeVisibility = unused -> {
         Setting<Boolean> setting = this.inRangeSetting;
         return setting.isExpanded();
      };
      this.rangeSetting = this.add(new NumberSetting<>("Range", 8.0F, 1.0F, 16.0F, rangeVisibility).withUnit("m"));
      Predicate<Object> friendsVisibility = unused -> {
         Setting<Boolean> setting = this.inRangeSetting;
         return setting.isExpanded();
      };
      this.allowFriendsSetting = this.add(new BooleanSetting("AllowFriends", true, friendsVisibility));
      this.preferencesSetting = this.add(new BooleanSetting("Preferences", false).markAsGroup().markVisibilityDependency());
      this.helmetSetting = this.add(new EnumSetting<>("Helmet", AutoArmorHelmetChoice.BEST).dependsOn(this.preferencesSetting));
      Predicate<Object> goldenBootsVisibility = unused -> {
         Setting<AutoArmorHelmetChoice> helmetOption = this.helmetSetting;
         return helmetOption.getValue() != AutoArmorHelmetChoice.GOLD;
      };
      this.goldenBootsSetting = this.add(new BooleanSetting("GoldenBoots", false, goldenBootsVisibility).dependsOn(this.preferencesSetting));
      this.piglinRangeSetting = this.add(new NumberSetting<>("PiglinRange", 8.0F, 1.0F, 16.0F).withUnit("m").dependsOn(this.preferencesSetting));
      this.onlySafeSetting = this.add(new BooleanSetting("OnlySafe", false).dependsOn(this.preferencesSetting));
      this.blastSetting = this.add(new EnumSetting<>("Blast", AutoArmorBlastChoice.LEGS).dependsOn(this.preferencesSetting));
      this.bindingCurseSetting = this.add(new BooleanSetting("BindingCurse", false).dependsOn(this.preferencesSetting));
      this.thornsSetting = this.add(new BooleanSetting("Thorns", false).dependsOn(this.preferencesSetting));
      this.elytraSetting = this.add(new BooleanSetting("Elytra", false).markVisibilityDependency().dependsOn(this.preferencesSetting));
      this.onlyAirSetting = this.add(new BooleanSetting("OnlyAir", false).dependsOn(this.elytraSetting, this.preferencesSetting));
      this.blastBootsSetting = this.add(new BooleanSetting("BlastBoots", false).dependsOn(this.elytraSetting, this.preferencesSetting));
      this.swapDelayTimer = new ElapsedTimer();
      this.lastGlideTimer = new ElapsedTimer();
      this.safetyPredicateChangeTimer = new ElapsedTimer();
      this.heightPredicateChangeTimer = new ElapsedTimer();
      this.jumpToggleTimer = new ElapsedTimer();
      this.elytraEquipTimer = new ElapsedTimer();
      Setting<Float> piglinRange = this.piglinRangeSetting;
      SettingLabelCondition maximumBoundary = SettingLabelCondition.MAX;
      piglinRange.setBoundaryLabel("None", maximumBoundary);
      this.piglinRangeSetting.addVisibilityPredicate( unused -> {
         Setting<AutoArmorHelmetChoice> helmetOption = this.helmetSetting;
         return (helmetOption.getValue()).isGold() || isGoldenBootsEnabled(this);
      });
      this.onlySafeSetting.addVisibilityPredicate( unused -> {
         Setting<AutoArmorHelmetChoice> helmetOption = this.helmetSetting;
         return (helmetOption.getValue()).isNone();
      });
      this.blastSetting.setChangeCallback(this.swapDelayTimer::clear);
      this.elytraSetting.setChangeCallback(() -> {
         this.swapDelayTimer.clear();

         this.lastGlideTimer.reset();
      });
      this.helmetSetting.setChangeCallback(this.swapDelayTimer::clear);
   }
}

