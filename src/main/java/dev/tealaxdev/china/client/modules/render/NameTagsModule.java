//#if MC_1_21_8
package dev.tealaxdev.china.client.modules.render;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.commands.FakeplayerCommand;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.NameTagRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.combat.TotemPopTracker;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.render.MeshBuffer;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.NameTagItemRenderer;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.inventory.EquipmentUtils;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ColorsSchemeChoice;
import dev.tealaxdev.china.client.utils.math.MathUtils;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.awt.Color;
import java.util.function.Predicate;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
public class NameTagsModule extends Module {
   public static final Supplier NAME_TAG_RENDER_TARGET;
   private static final Identifier ICON_TEXTURE;
   private static AnimationsModule animationsModule;
   private static FreecamModule freecamModule;
   private static FontsModule fontsModule;
   private static ShaderModule shader;
   private static ColorsModule colorsModule;
   private final Setting<Integer> rangeSetting;
   private final Setting<Boolean> fadeSetting;
   private final Setting<Float> scaleSetting;
   final Setting<Boolean> infoSetting;
   private final Setting<Boolean> nameSetting;
   private final Setting<Boolean> pingSetting;
   private final Setting<Boolean> colorSetting;
   final Setting<Boolean> healthSetting;
   private final Setting<Boolean> decimalsSetting;
   private final Setting<Boolean> gamemodeSetting;
   private final Setting<Boolean> totemPopsSetting;
   private final Setting<Boolean> itemSetting;
   private final Setting<Boolean> armorSetting;
   private final Setting<DurabilityChoice> durabilitySetting;
   private final Setting<Boolean> itemsSetting;
   private final Setting<Boolean> showEatingSetting;
   private final Setting<Boolean> enchantsSetting;
   private final Setting<Boolean> hideMaxSetting;
   private final Setting<Boolean> itemNameSetting;
   private final Setting<Boolean> amountSetting;
   private final Setting<Boolean> targetsSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> deadSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Boolean> botsSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> neutralsSetting;
   final Setting<Boolean> colorsSetting;
   private final Setting<Boolean> friendSetting;
   private final Setting<Boolean> enemySetting;
   private final Setting<Color> fillSetting;
   private final Setting<Color> outlineSetting;
   private final Setting<Boolean> smartSetting;
   private final Setting<Color> phaseSetting;
   private final Setting<Color> holeSetting;
   private final Setting<Color> textSetting;
   private final Setting<Color> invisiblesSetting;
   private final Setting<Color> sneakSetting;
   private final Setting<Color> eatingSetting;
   private final MeshBuffer overlayMesh;
   private final Color itemOverlayColor;
   private final List<Entity> visibleEntities;
   private final List<ItemStack> equipmentItems;
   private final ElapsedTimer entityRefreshTimer;
   private boolean hasEquipmentItem;
   private boolean hasDurabilityText;
   private void collectEquipment(Player player) {
      this.equipmentItems.clear();
      Setting<Boolean> itemsOption = this.itemsSetting;
      if (itemsOption.getValue()) {
         ItemStack offhandCheck = player.getOffhandItem();
         if (!offhandCheck.isEmpty()) {
            this.equipmentItems.add(player.getOffhandItem());
         }
      }
      for (ItemStack armorStack : EquipmentUtils.getArmorStacks(player)) {
         if (!armorStack.isEmpty()) {
            Setting<Boolean> armorOption = this.armorSetting;
            if (armorOption.getValue()) {
               this.equipmentItems.add(armorStack);
            }
         }
      }
      Setting<Boolean> items2Option = this.itemsSetting;
      if (items2Option.getValue()) {
         ItemStack mainHandCheck = player.getMainHandItem();
         if (!mainHandCheck.isEmpty()) {
            this.equipmentItems.add(player.getMainHandItem());
         }
      }
   }
   private boolean shouldRenderSelf() {
      FreecamModule freecam = freecamModule;
      if (freecam.isToggled()) {
         return true;
      }
      Setting<Boolean> selfOption = this.selfSetting;
      if (selfOption.getValue()) {
         Options options = ClientAccess.mc().options;
         if (options.getCameraType() != CameraType.FIRST_PERSON) {
            return true;
         }
      }
      return false;
   }
   private float getBackgroundPadding() {
      Color configuredOutline = this.outlineSetting.getValue();
      if (configuredOutline.getAlpha() == 0) {
         Color configuredFill = this.fillSetting.getValue();
         if (configuredFill.getAlpha() == 0) {
            return 0.54F;
         } else {
            return 0.58F;
         }
      } else {
         return 0.6F;
      }
   }
   static {
      NAME_TAG_RENDER_TARGET = RenderTargetRegistry.createLazyRenderTarget("nametags_temp");
      ICON_TEXTURE = Identifier.fromNamespaceAndPath("cnclient", "textures/cnclient.png");
      animationsModule = (AnimationsModule)ClientContext.getModule(AnimationsModule.class);
      freecamModule = (FreecamModule)ClientContext.getModule(FreecamModule.class);
      fontsModule = (FontsModule)ClientContext.getModule(FontsModule.class);
      shader = (ShaderModule)ClientContext.getModule(ShaderModule.class);
      colorsModule = (ColorsModule)ClientContext.getModule(ColorsModule.class);
   }
   private Component buildTagText(LivingEntity entity) {
      MutableComponent label = Component.empty();
      String entityName = entity.getName().getString();
      if (entity instanceof Player namedPlayer) {
         GameProfile profile = namedPlayer.getGameProfile();
         entityName = profile.name();
      }
      Setting<Boolean> nameOption = this.nameSetting;
      if (nameOption.getValue()) {
         AliasRegistry aliasesSnapshot = ClientContext.aliasRegistry;
         String alias = aliasesSnapshot.getPlayerAlias(entityName);
         label.append(alias);
      }
      if (entity instanceof Player infoPlayer) {
         Setting<Boolean> gamemodeOption = this.gamemodeSetting;
         if (gamemodeOption.getValue()) {
            label.append(" [");
            ClientPacketListener gameModeConnectionSnapshot = ClientAccess.mc().player.connection;
            GameProfile gameModeProfile = infoPlayer.getGameProfile();
            UUID gameModeUuid = gameModeProfile.id();
            PlayerInfo gameModePlayerInfo = gameModeConnectionSnapshot.getPlayerInfo(gameModeUuid);
            String gameModeLabel;
            if (gameModePlayerInfo == null) {
               gameModeLabel = "S";
            } else {
               GameType playerGameMode = gameModePlayerInfo.getGameMode();
               gameModeLabel = this.getGameModeLabel(playerGameMode);
            }
            label.append(gameModeLabel);
            label.append("]");
         }
         Setting<Boolean> pingOption = this.pingSetting;
         if (pingOption.getValue()) {
            int ping = ClientContext.serverStateManager.getPlayerLatencyMillis(infoPlayer);
            if (ping > 0) {
               label.append(" ");
               int latencyArgb = (ColorUtils.getLatencyColor(ping)).hashCode();
               Setting<Boolean> colorOption = this.colorSetting;
               if (colorOption.getValue()) {
                  String coloredPingText = "%dms".formatted(ping);
                  MutableComponent coloredPingComponent = Component.literal(coloredPingText);
                  label.append(coloredPingComponent.withColor(latencyArgb));
               } else {
                  String plainPingText = "%dms".formatted(ping);
                  label.append(Component.nullToEmpty(plainPingText));
               }
            }
         }
      }
      Setting<Boolean> healthOption = this.healthSetting;
      if (healthOption.getValue()) {
         float health = EntityUtils.getHealthWithAbsorption(entity);
         double healthRatioSnapshot = EntityUtils.getHealthFraction(entity);
         int healthColor = ColorUtils.getHealthColor(healthRatioSnapshot);
         ColorsSchemeChoice colorScheme = colorsModule.schemeSetting.getValue();
         healthColor = colorScheme.transform(healthColor);
         boolean configuredDecimals = this.decimalsSetting.getValue();
         String healthFormat;
         if (configuredDecimals) {
            healthFormat = "%.1f";
         } else {
            healthFormat = "%.0f";
         }
         String healthText = String.format(healthFormat, health);
         MutableComponent healthLabelSnapshot = Component.literal(healthText);
         MutableComponent healthComponent = healthLabelSnapshot.withColor(healthColor);
         label.append(" ");
         label.append(healthComponent);
      }
      Setting<Boolean> totemPopsOption = this.totemPopsSetting;
      if (totemPopsOption.getValue() && entity instanceof Player popsPlayer) {
         TotemPopTracker popTrackerSnapshot = ClientContext.totemPopTracker;
         int pops = popTrackerSnapshot.getPopCount(popsPlayer);
         if (pops > 0) {
            int popColor = getTotemPopColor(pops);
            String popText = " -" + pops;
            MutableComponent popComponentSnapshot = Component.literal(popText);
            label.append(popComponentSnapshot.withColor(popColor));
         }
      }
      return label;
   }
   private void renderEquipmentItem(
      Player player, PoseStack poses, ItemStack stack, float x, float y, float scale
   ) {
      int durabilityPercent = DamageUtils.getDurabilityPercent(stack);
      Setting<Boolean> itemsOption = this.itemsSetting;
      if (itemsOption.getValue()) {
         Setting<Boolean> showEatingOption = this.showEatingSetting;
         if (showEatingOption.getValue()) {
            if (player.isUsingItem()) {
               InteractionHand usedHand = player.getUsedItemHand();
               if (player.getItemInHand(usedHand) == stack && stack.has(DataComponents.FOOD)) {

                  float eatingBottomBaseY = y * scale;
                  float eatingBottom = eatingBottomBaseY + 7.55F;
                  float eatingTopBaseY = y * scale;
                  float eatingTop = eatingTopBaseY - 7.55F;
                  long elapsedUseMillis = System.currentTimeMillis() - ((PlayerState)player).cnclient$getLastEatingTime();
                  float elapsedUseMillisAsFloat = (float)elapsedUseMillis;
                  float useDurationTicks = stack.getUseDuration(player);
                  float scaledUseDuration = useDurationTicks * 5e+01F;
                  float useProgress = elapsedUseMillisAsFloat / (scaledUseDuration + 5e+01F);
                  float eatingProgressWidth = 0.9F * Mth.clamp(useProgress, 0.0F, 1.0F);
                  float eatingLeft = (x - 0.45F) * scale;
                  float eatingRight = (x - 0.45F + eatingProgressWidth) * scale;
                  Color configuredEating = this.eatingSetting.getValue();
                  GuiDrawUtils.fillRect(
                     poses,
                     eatingLeft,
                     eatingTop,
                     eatingRight,
                     eatingBottom,
                     ColorUtils.toArgb(
                        configuredEating,0.2F)
                  );
               }
            }
         }
      }
      boolean showItemDetails = this.durabilitySetting.getValue() != NameTagsModule.DurabilityChoice.ONLY
         || (!stack.has(DataComponents.EQUIPPABLE) && !stack.is(Items.ELYTRA));
      if (showItemDetails) {

         boolean blockItem = stack.getItem() instanceof BlockItem;
         float itemPoseScaleZ;
         if (blockItem) {
            itemPoseScaleZ = 0.1F;
         } else {
            itemPoseScaleZ = 0.5F;
         }
         float itemPoseScaleX = blockItem ? -scale : scale;
         ItemDisplayContext itemDisplayContext = blockItem ? ItemDisplayContext.FIXED : ItemDisplayContext.GUI;
         this.hasEquipmentItem = true;
         poses.pushPose();
         try {
            float itemPoseX = x * scale;
            float itemPoseY = y * scale;
            poses.translate(itemPoseX, itemPoseY, 0.0F);
            poses.scale(itemPoseScaleX, -scale, itemPoseScaleZ);
            ItemStackRenderState itemRenderState = new ItemStackRenderState();
            ClientAccess.mc().getItemModelResolver().updateForTopItem(
               itemRenderState, stack, itemDisplayContext, ClientAccess.mc().level, null, 0
            );
            itemRenderState.render(
               poses, NameTagItemRenderer.getBuffers(), 15728880, OverlayTexture.NO_OVERLAY
            );
         } finally {
            poses.popPose();
         }
      }
      Setting<Boolean> amountOption = this.amountSetting;
      if (amountOption.getValue()) {
         if (stack.getCount() > 1) {
            int itemCount = stack.getCount();
            String countText = String.valueOf(itemCount);
            float countX = (x + 0.5F) * scale;
            float countBaseY = y * scale;
            float countY = countBaseY + 1.5F;
            double countScaleAsDouble = scale;
            double countTextScale = countScaleAsDouble * 2.25D;
            NameTagsModule.TextAlignment countAlignment = NameTagsModule.TextAlignment.RIGHT;
            Color countColor = Color.white;
            this.drawText(
               poses, countText, countX, countY, countTextScale, countColor, false, countAlignment
            );
         }
      }
      if (stack.isBarVisible() && showItemDetails) {
         float barBaseY = y * scale;
         float barY = barBaseY + 5.5F;
         float barBackgroundLeft = (x - 0.45F) * scale;
         float barBackgroundTop = barY - 0.05F;
         float barBackgroundRight = (x + 0.45F) * scale;
         float barBackgroundBottom = barY + 2.0F;
         GuiDrawUtils.fillRect(
            poses, barBackgroundLeft, barBackgroundTop, barBackgroundRight, barBackgroundBottom, -16777216
         );
         float barFillLeft = (x - 0.45F) * scale;
         float barFillTop = barY - 0.05F;
         float vanillaBarWidth = stack.getBarWidth();
         float barProgress = vanillaBarWidth / 13.0F;
         float barFillRight = (x + Mth.lerp(barProgress, -0.45F, 0.45F)) * scale;
         float barFillBottom = barY + 1.05F;
         GuiDrawUtils.fillRect(
            poses, barFillLeft, barFillTop, barFillRight, barFillBottom, -16777216 | stack.getBarColor()
         );
      }
      ItemEnchantments enchantmentComponents = stack.getEnchantments();
      Set enchantments = enchantmentComponents.entrySet();

      float enchantRowOffset = -1.2F;
      Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
      if (stack.is(enchantedGoldenApple) && showItemDetails) {
         float goldenAppleLabelX = x * scale;
         float goldenAppleLabelY = y * scale;
         goldenAppleLabelY -= 1.0F;
         goldenAppleLabelY += (float)FontRenderer.INSTANCE.getHeight() * 0.6F * enchantRowOffset;
         double goldenAppleTextScale = scale * 1.3F;
         NameTagsModule.TextAlignment goldenAppleAlignment = NameTagsModule.TextAlignment.RIGHT;
         Color goldenAppleColor = this.itemOverlayColor;
         this.drawText(
            poses, "God", goldenAppleLabelX, goldenAppleLabelY, goldenAppleTextScale, goldenAppleColor, false, goldenAppleAlignment
         );
      } else {
         if (showItemDetails) {
            Setting<Boolean> enchantsOption = this.enchantsSetting;
            if (enchantsOption.getValue()) {
               boolean hideMaxEnchantments = this.hideMaxSetting.getValue()
                  && EquipmentUtils.hasRequiredEnchantments(stack);
               if (hideMaxEnchantments) {
                  float maxLabelX = (x - 0.5F) * scale;
                  float maxLabelBaseY = y * scale;
                  float maxLabelPaddedY = maxLabelBaseY - 2.0F;
                  float maxLabelLineHeight = (float)FontRenderer.INSTANCE.getHeight() * 0.6F;
                  float maxLabelY = maxLabelPaddedY + maxLabelLineHeight / 1.2F * enchantRowOffset;
                  double maxLabelTextScale = scale * 1.3F;
                  NameTagsModule.TextAlignment maxLabelAlignment = NameTagsModule.TextAlignment.LEFT;
                  Color maxLabelColor = Color.RED;
                  this.drawText(
                     poses, "Max", maxLabelX, maxLabelY, maxLabelTextScale, maxLabelColor, false, maxLabelAlignment
                  );
               }
               Iterator enchantmentEntries = enchantments.iterator();
               while (enchantmentEntries.hasNext()) {
                  Entry enchantmentEntry = (Entry)enchantmentEntries.next();
                  if (hideMaxEnchantments) {
                     break;
                  }
                  Enchantment enchantment = (Enchantment)((Holder)enchantmentEntry.getKey()).value();
                  boolean singleLevelEnchantment = enchantment.getMaxLevel() == 1;
                  String enchantmentName = Enchantment.getFullname((Holder)enchantmentEntry.getKey(), enchantmentEntry.getIntValue()).getString();
                  int enchantmentPrefixLimit;
                  if (singleLevelEnchantment) {
                     enchantmentPrefixLimit = 3;
                  } else {
                     enchantmentPrefixLimit = 2;
                  }
                  int enchantmentNameLength = enchantmentName.length();
                  int enchantmentPrefixLength = Math.min(enchantmentPrefixLimit, enchantmentNameLength);
                  enchantmentName = enchantmentName.substring(0, enchantmentPrefixLength);
                  if (!enchantmentName.equalsIgnoreCase("Cu")) {
                     if (!singleLevelEnchantment) {
                        String enchantmentLevel = String.valueOf(enchantmentEntry.getIntValue());

                        enchantmentName = "\u0001\u0001"
                           .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(enchantmentName)))
                           .replaceFirst("\u0001", Matcher.quoteReplacement(enchantmentLevel));
                     }
                     float enchantmentX = (x - 0.5F) * scale;
                     float enchantmentBaseY = y * scale;
                     float enchantmentPaddedY = enchantmentBaseY - 2.0F;
                     float enchantmentLineHeight = (float)FontRenderer.INSTANCE.getHeight() * 0.6F;
                     float enchantmentY = enchantmentPaddedY + enchantmentLineHeight / 1.2F * enchantRowOffset;
                     double enchantmentTextScale = scale * 1.3F;
                     NameTagsModule.TextAlignment enchantmentAlignment = NameTagsModule.TextAlignment.LEFT;
                     Color enchantmentColor = Color.WHITE;
                     this.drawText(
                        poses, enchantmentName, enchantmentX, enchantmentY, enchantmentTextScale, enchantmentColor, false, enchantmentAlignment
                     );
                     enchantRowOffset += 1.0F;
                  }
               }
            }
         }
         if (stack.isDamageableItem() && this.durabilitySetting.getValue() != DurabilityChoice.HIDE) {
            float durabilityY = (showItemDetails ? y * scale - 4.0F : y) - FontRenderer.INSTANCE.getHeight();
            Color durabilityColor = colorsModule.schemeSetting.getValue().transform(new Color(stack.getBarColor(), false));
            this.hasDurabilityText = true;
            this.drawText(
               poses, durabilityPercent + "%", x * scale, durabilityY, scale * 1.5F, durabilityColor, false, TextAlignment.CENTER
            );
         }
      }
   }

   private void renderEquipment(PoseStack poses, Player player) {
      int maximumEnchantRows = -3;
      for (ItemStack stack : this.equipmentItems) {
         int enchantRows = EnchantmentUtils.getLevels(stack).size();
         Setting<Boolean> hideMaxOption = this.hideMaxSetting;
         if (hideMaxOption.getValue()) {
            if (EquipmentUtils.hasRequiredEnchantments(stack)) {
               enchantRows = 0;
            }
         }
         if (enchantRows > maximumEnchantRows) {
            maximumEnchantRows = enchantRows;
         }
      }
      int rowsBeforeClamp = maximumEnchantRows;
      maximumEnchantRows = Math.max(rowsBeforeClamp, 0);
      Setting<DurabilityChoice> durabilityOption = this.durabilitySetting;
      if (durabilityOption.getValue() == NameTagsModule.DurabilityChoice.ONLY) {
         maximumEnchantRows = 0;
      } else {
         Setting<Boolean> enchantsOption = this.enchantsSetting;
         if (!enchantsOption.getValue()) {
            maximumEnchantRows = 0;
         }
      }

      float enchantRowCount = maximumEnchantRows;
      float enchantFontHeight = enchantRowCount * (float)FontRenderer.INSTANCE.getHeight();
      float scaledEnchantHeight = enchantFontHeight * 0.5F;
      float dividedEnchantHeight = scaledEnchantHeight / 1.2F;
      float enchantBlockHeight = dividedEnchantHeight / 17.25F;
      float backgroundPadding = this.getBackgroundPadding();
      float equipmentY = -Math.max(enchantBlockHeight, backgroundPadding);

      for (int itemIndex = 0;
         itemIndex < this.equipmentItems.size();
         itemIndex++
      ) {
         ItemStack equipmentStack = this.equipmentItems.get(this.equipmentItems.size() - 1 - itemIndex);
         float equipmentX = itemIndex;
         equipmentX += 0.5F;
         float itemCountForCentering = this.equipmentItems.size();
         equipmentX -= itemCountForCentering * 0.5F;
         this.renderEquipmentItem(player, poses, equipmentStack, equipmentX, equipmentY, 17.25F);
      }
      ItemStack mainHandForCheck = player.getMainHandItem();
      if (!mainHandForCheck.isEmpty()) {
         Setting<Boolean> itemNameOption = this.itemNameSetting;
         if (itemNameOption.getValue()) {

            float itemNameY;
            float scaledItemNameY = equipmentY * 17.25F;
            float paddedItemNameY = scaledItemNameY - 4.0F;
            itemNameY = paddedItemNameY - (float)FontRenderer.INSTANCE.getHeight();
            Setting<Boolean> armorOption = this.armorSetting;
            boolean hasItemRow;
            if (armorOption.getValue()) {
               hasItemRow = this.hasEquipmentItem
                  && this.durabilitySetting.getValue() != NameTagsModule.DurabilityChoice.ONLY;
            } else {
               hasItemRow = this.hasEquipmentItem;
            }
            if (!hasItemRow) {
               itemNameY = -(float)FontRenderer.INSTANCE.getHeight();
            }
            if (this.hasDurabilityText) {
               float durabilityFontHeight = (float)FontRenderer.INSTANCE.getHeight();
               itemNameY -= durabilityFontHeight * 0.5F;
               if (!hasItemRow) {
                  itemNameY -= 1.0F;
               }
            }
            ItemStack namedItem = player.getMainHandItem();
            String formattedItemName = namedItem.getHoverName().getString();
            String plainItemName = ChatFormatting.stripFormatting(formattedItemName);
            Rarity itemRarity = namedItem.getRarity();
            ChatFormatting rarityFormatting = itemRarity.color();
            Integer nullableRarityRgb = rarityFormatting.getColor();
            int rarityRgb;
            if (nullableRarityRgb == null) {
               rarityRgb = -1;
            } else {
               rarityRgb = nullableRarityRgb;
            }
            Color itemNameColor = new Color(rarityRgb);
            NameTagsModule.TextAlignment itemNameAlignment = NameTagsModule.TextAlignment.CENTER;
            this.drawText(
               poses, plainItemName, 0.0F, itemNameY, 22.424999177455902D, itemNameColor, false, itemNameAlignment
            );
            return;
         }
      }
   }
   private String getGameModeLabel(GameType gameMode) {
      return switch (gameMode) {
         case SURVIVAL -> "S";
         case CREATIVE -> "C";
         case ADVENTURE -> "A";
         case SPECTATOR -> "SP";
      };
   }
   @EventHandler(priority = -1100)
   private void onWorldRender(WorldRenderEvent.Overlay event) {
      RenderTarget renderTarget = (RenderTarget)NAME_TAG_RENDER_TARGET.get();
      (RenderUtils.getEntityBuffers()).endBatch();
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      for (Entity entity : this.visibleEntities) {
         float partialTick = RenderUtils.getPartialTick();
         double interpolationPartialTick = partialTick;
         double previousXSnapshot = entity.xo;
         double currentX = entity.getX();
         double relativeX = Mth.lerp(interpolationPartialTick, previousXSnapshot, currentX) - cameraPosition.x;
         interpolationPartialTick = partialTick;
         double previousYSnapshot = entity.yo;
         double currentY = entity.getY();
         double relativeY = Mth.lerp(interpolationPartialTick, previousYSnapshot, currentY) - cameraPosition.y;
         interpolationPartialTick = partialTick;
         double previousZSnapshot = entity.zo;
         double currentZ = entity.getZ();
         double relativeZ = Mth.lerp(interpolationPartialTick, previousZSnapshot, currentZ) - cameraPosition.z;
         EntityRenderDispatcher entityDispatcherSnapshot = ClientAccess.mc().getEntityRenderDispatcher();
         EntityRenderer entityRenderer = entityDispatcherSnapshot.getRenderer(entity);
         EntityRenderState renderState = entityRenderer.createRenderState(entity, partialTick);
         Vec3 renderOffset = entityRenderer.getRenderOffset(renderState);
         (event.getPoseStack()).pushPose();
         try {
            PoseStack translatePosesSnapshot = event.getPoseStack();
            double translatedXSnapshot = relativeX + renderOffset.x();
            double translatedYSnapshot = relativeY + renderOffset.y();
            double translatedZ = relativeZ + renderOffset.z();
            translatePosesSnapshot.translate(translatedXSnapshot, translatedYSnapshot, translatedZ);
            PoseStack tagPosesSnapshot = event.getPoseStack();
            LivingEntity tagEntity = (LivingEntity)entity;
            this.renderTag(tagPosesSnapshot, tagEntity);
         } finally {
            (event.getPoseStack()).popPose();
         }
      }
      OptionInstance glintOptionSnapshot = ClientAccess.mc().options.glintStrength();
      double originalGlint = (Double)glintOptionSnapshot.get();
      glintOptionSnapshot.set(originalGlint * 0.5D);
      try {
      if (this.overlayMesh
         .isBuilding()) {
         RenderType overlayRenderTypeSnapshot = ClientRenderTypes.image(
            ICON_TEXTURE
         );
         MeshData overlayMeshData = this.overlayMesh
            .build();
         //#if MC_26_2
         dev.tealaxdev.china.client.render.MeshDrawContext.draw(overlayRenderTypeSnapshot, overlayMeshData);
         //#else
         overlayRenderTypeSnapshot.draw(overlayMeshData);
         //#endif
      }
//#if MC_1_21_5
      Lighting.setupForFlatItems();
//#else
      Lighting lightingSnapshot = ClientAccess.mc().gameRenderer.getLighting();
      com.mojang.blaze3d.platform.Lighting.Entry flatLightingEntry = com.mojang.blaze3d.platform.Lighting.Entry.ITEMS_FLAT;
      lightingSnapshot.setupFor(flatLightingEntry);
//#endif
      ShaderModule shaderSnapshot = shader;
      if (shaderSnapshot != null && shaderSnapshot.includesNameTags() && renderTarget != null) {
         RenderTargetUtils.overrideRenderTargets(renderTarget);
         try {
            RenderUtils.clearColor(renderTarget);
            RenderUtils.clearDepth(renderTarget);
            NameTagItemRenderer.flush();
         } finally {
            // A throwing item flush must not leave the name-tag target bound
            // as the main framebuffer for the rest of the frame.
            RenderTargetUtils.restoreRenderTargets();
         }
      } else {
         NameTagItemRenderer.flush();
      }
//#if MC_1_21_5
      Lighting.setupLevel();
//#else
      lightingSnapshot = ClientAccess.mc().gameRenderer.getLighting();
      com.mojang.blaze3d.platform.Lighting.Entry levelLightingEntry = com.mojang.blaze3d.platform.Lighting.Entry.LEVEL;
      lightingSnapshot.setupFor(levelLightingEntry);
//#endif
      GuiDrawUtils.flush(ClientRenderTypes.worldTagQuads(), true);
      } finally {
         // Restore the exact value captured before the override. Re-reading
         // and doubling the live option compounds any change made during the
         // flush and leaks the reduced strength if a draw throws.
         glintOptionSnapshot.set(originalGlint);
      }
   }
   @EventHandler
   private void refreshVisibleEntities(MinecraftRunTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      ElapsedTimer refreshTimerSnapshot = this.entityRefreshTimer;
      if (!isEntityRefreshDue(refreshTimerSnapshot)) {
         return;
      }
      this.visibleEntities.clear();
      ClientLevel level = ClientAccess.mc().level;
      for (Entity entity : level.entitiesForRendering()) {
         if (!this.shouldRenderEntity(entity)) {
            continue;
         }
         GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
         Vec3 cameraPositionSnapshot = (gameRenderer.getMainCamera()).position();
         Vec3 entityPositionSnapshot = entity.position();
         float distance = Vec3Utils.horizontalDistance(cameraPositionSnapshot, entityPositionSnapshot);
         Integer maximumRange = this.rangeSetting.getValue();
         if (distance > maximumRange.intValue()) {
            continue;
         }
         AABB boundsSnapshot = entity.getBoundingBox();
         if (RotationManager.isVisible(boundsSnapshot)) {
            this.visibleEntities.add(entity);
         }
      }
      // Resolve the camera once; the comparator runs O(n log n) times.
      Vec3 sortCameraPositionSnapshot = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      this.visibleEntities.sort(Comparator.comparingDouble(sortedEntity ->
         -sortCameraPositionSnapshot.distanceToSqr(sortedEntity.position())));
   }
   private static boolean isEntityRefreshDue(ElapsedTimer timer) {
      return timer.hasElapsedAndReset(50L);
   }

   @EventHandler
   private void onNameTagCheck(NameTagRenderEvent event) {
      Entity entitySnapshot = event.getEntity();
      if (entitySnapshot != null && this.shouldSuppressVanillaTag(entitySnapshot)) {
         event.cancel();
      }
   }

   /**
    * Whether the custom tag for this entity will actually be drawn.
    *
    * <p>Vanilla may only be cancelled when the custom tag takes its place:
    * refreshVisibleEntities drops entities beyond Range and renderTag skips
    * fully faded tags, so cancelling outside those gates left the entity with
    * no tag at all (it vanished at distance).
    */
   private boolean shouldSuppressVanillaTag(Entity entity) {
      if (!this.shouldRenderEntity(entity)) {
         return false;
      }
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer.getMainCamera().position();
      Vec3 entityPosition = entity.position();
      Integer maximumRange = this.rangeSetting.getValue();
      if (Vec3Utils.horizontalDistance(cameraPosition, entityPosition) > maximumRange.intValue()) {
         return false;
      }
      Vec3 interpolatedPosition = entity.getPosition(RenderUtils.getPartialTick());
      return this.computeFadeOpacity(cameraPosition, interpolatedPosition) > 0.01F;
   }

   private float computeFadeOpacity(Vec3 cameraPosition, Vec3 interpolatedPosition) {
      if (!this.fadeSetting.getValue()) {
         return 1.0F;
      }
      int maximumRange = this.rangeSetting.getValue();
      double distance = cameraPosition.distanceTo(interpolatedPosition);
      float fadeStart = maximumRange * 0.6F;
      if (maximumRange > 0 && distance > fadeStart) {
         return Mth.clamp(
            1.0F - (float)((distance - fadeStart) / Math.max(1.0F, maximumRange - fadeStart)),
            0.0F, 1.0F
         );
      }
      return 1.0F;
   }
   private void drawText(
      PoseStack poses, String text, float x, float y, double scale, Color color, boolean vanillaFont, NameTagsModule.TextAlignment alignment
   ) {
      poses.pushPose();
      try {
         poses.translate(x, y, 0.0F);

      float textScaleX = 0.025F * (float)scale;
      float textScaleY = 0.025F * (float)scale;
      poses.scale(textScaleX, textScaleY, 1.0F);

      float alignmentOffset = alignment.getOffset(text, vanillaFont);
      if (vanillaFont) {
         int vanillaOffset = (int)alignmentOffset;
         GuiDrawUtils.drawText(
            poses, text, vanillaOffset, 0, color.hashCode(), true
         );
      } else {
         FontRenderer.INSTANCE
            .drawWithShadow(poses, text, alignmentOffset, 0.0F, color, Font.DisplayMode.SEE_THROUGH);
      }
      } finally {
         poses.popPose();
      }
   }
   /**
    * Outline color for a tag. With Smart enabled, a player embedded in blocks
    * the server cannot see him in gets the Phase color, and any entity inside
    * a hole gets the Hole color.
    */
   private Color getSmartOutline(LivingEntity entity) {
      Color outline = this.outlineSetting.getValue();
      if (!this.smartSetting.getValue()) {
         return outline;
      }
      if (entity instanceof Player player
         && !player.isFallFlying()
         && WallsVelocityHandler.hasCollisionAtHeight(player, player.getY() + 0.1D)) {
         return this.phaseSetting.getValue();
      }
      HoleManager holes = ClientContext.holeManager;
      if (holes != null && holes.intersectsHole(entity.blockPosition())) {
         return this.holeSetting.getValue();
      }
      return outline;
   }

   private void renderTag(PoseStack poses, LivingEntity entity) {
      this.hasDurabilityText = this.hasEquipmentItem = false;
      AnimationsModule animationsSnapshot = animationsModule;
      boolean animated = animationsSnapshot.isPlayerScalingEnabled()
         && entity != ClientAccess.mc().player;
      float entityHeight = entity.getBbHeight();
      float modelHeightScale;
      if (animated) {
         modelHeightScale = animationsModule.playerScaleSetting.getValue();
      } else {
         modelHeightScale = 1.0F;
      }

      float scaledEntityHeight = entityHeight * modelHeightScale;
      float anchorHeight = scaledEntityHeight + 0.5F;
      float configuredTagScale = this.scaleSetting.getValue();
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      float renderPartialTick = RenderUtils.getPartialTick();
      Vec3 interpolatedPosition = entity.getPosition(renderPartialTick);
      double scaleAsDouble = configuredTagScale;
      float tagScale = (float)MathUtils.getDistanceScale(
         cameraPosition, interpolatedPosition, scaleAsDouble
      );
      float fadeOpacity = this.computeFadeOpacity(cameraPosition, interpolatedPosition);
      if (fadeOpacity <= 0.01F) {
         return;
      }
      poses.pushPose();
      try {
         float scaleAboveOrigin = tagScale - 1.0F;
         float scaleHeightOffset = scaleAboveOrigin * 0.25F;
         float tagAnchorY = anchorHeight + scaleHeightOffset;
         poses.translate(0.0F, tagAnchorY, 0.0F);
      Camera dispatcherCamera = ClientAccess.mc().getEntityRenderDispatcher().camera;
      poses.mulPose(dispatcherCamera.rotation());
      float poseScaleX = tagScale * 0.025F;
      float negativeScaleY = -tagScale;
      float poseScaleY = negativeScaleY * 0.025F;
      float negativeScaleZ = -tagScale;
      float poseScaleZ = negativeScaleZ * 0.025F;
      poses.scale(poseScaleX, poseScaleY, poseScaleZ);
      Component label = this.buildTagText(entity);
      String plainLabel = label.getString();
      float textX = -FontRenderer.INSTANCE.getWidth(plainLabel);
      textX *= 0.5F;

      Color outline = ColorUtils.multiplyAlpha(this.getSmartOutline(entity), fadeOpacity);
      float fillLeft = textX - 1.0F;
      float textFillWidth = textX * -1.0F;
      float fillWidth = textFillWidth + 1.0F;
      float fillFontHeight = (float)FontRenderer.INSTANCE.getHeight();
      float fillHeight = fillFontHeight + 1.0F;
      Setting<Color> fillOption = this.fillSetting;
      GuiDrawUtils.fillRect(
         poses, fillLeft, -1.0F, fillWidth, fillHeight,
         ColorUtils.multiplyAlpha(fillOption.getValue(), fadeOpacity)
      );
      float outlineLeft = textX - 2.5F + 1.5F;
      float textOutlineWidth = textX * -1.0F;
      float outlineWidth = textOutlineWidth + 1.0F;
      float outlineFontHeight = (float)FontRenderer.INSTANCE.getHeight();
      GuiDrawUtils.drawLineRect(
         poses, outlineLeft, -1.0F, outlineWidth, outlineFontHeight + 1.0F, outline
      );

      Color textColor = this.textSetting.getValue();
      if (entity.isShiftKeyDown()) {
         textColor = this.sneakSetting.getValue();
      }
      if (entity.isInvisible()) {
         Color invisibleColor = this.invisiblesSetting.getValue();
         textColor = invisibleColor.getAlpha() > 0 ? invisibleColor : this.textSetting.getValue();
      }
      SocialRegistry friendCheckManager = ClientContext.socialRegistry;
      if (friendCheckManager.isFriendEntity(entity)) {
         Setting<Boolean> friendOption = this.friendSetting;
         if (friendOption.getValue()) {
            SocialRegistry friendColorManager = ClientContext.socialRegistry;
            textColor = friendColorManager.getFriendColor();
         }
      }
      SocialRegistry enemyCheckManager = ClientContext.socialRegistry;
      if (enemyCheckManager.isEnemyEntity(entity)) {
         Setting<Boolean> enemyOption = this.enemySetting;
         if (enemyOption.getValue()) {
            SocialRegistry enemyColorManager = ClientContext.socialRegistry;
            textColor = enemyColorManager.getEnemyColor();
         }
      }

         FontRenderer.INSTANCE
            .drawWithShadow(poses, label, textX, 1.0F,
               ColorUtils.multiplyAlpha(textColor, fadeOpacity), Font.DisplayMode.SEE_THROUGH);
      if (entity instanceof Player equipmentPlayer) {
         this.collectEquipment(equipmentPlayer);
         this.renderEquipment(poses, equipmentPlayer);
      }
      } finally {
         poses.popPose();
      }
   }
   public static int getTotemPopColor(int pops) {
      float fraction = Mth.clamp(pops / 10.0F, 0.0F, 1.0F);
      return ColorUtils.blend(Color.yellow, Color.red, fraction).getRGB();
   }
   private boolean isBot(Player player) {
      if (player instanceof FakeplayerCommand.SimulatedPlayer) {
         return false;
      }
      ClientPacketListener connectionSnapshot = ClientAccess.mc().player.connection;
      GameProfile profile = player.getGameProfile();
      UUID uuid = profile.id();
      PlayerInfo playerInfo = connectionSnapshot.getPlayerInfo(uuid);
      ClientPacketListener onlineConnection = ClientAccess.mc().player.connection;
      if (playerInfo == null || !onlineConnection.getOnlinePlayers().contains(playerInfo)) {
         return true;
      }
      return playerInfo.getProfile() == null && player.hasCustomName();
   }
   private boolean shouldRenderEntity(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      }
      if (entity instanceof Player player) {
         if (player == ClientAccess.mc().player) {
            if (!this.shouldRenderSelf()) {
               return false;
            }
         }
         if (player.isDeadOrDying()) {
            Setting<Boolean> deadOption = this.deadSetting;
            if (!(deadOption.getValue())) {
               return false;
            }
         }
         Setting<Boolean> botsOption = this.botsSetting;
         if (!(botsOption.getValue())) {
            if (this.isBot(player)) {
               return false;
            }
         }
         return this.playersSetting.getValue();
      } else {
         if (entity instanceof AgeableMob || entity instanceof AbstractFish || entity instanceof Squid) {
            Setting<Boolean> animalsOption = this.animalsSetting;
            if (animalsOption.getValue()) {
               return true;
            }
         }
         if (entity instanceof Enemy) {
            Setting<Boolean> hostilesOption = this.hostilesSetting;
            if (hostilesOption.getValue()) {
               return true;
            }
         }
         if (entity instanceof NeutralMob) {
            Setting<Boolean> neutralsOption = this.neutralsSetting;
            if (neutralsOption.getValue()) {
               return true;
            }
         }
         return false;
      }
   }
   public static void bindReferencedModules(ModuleRegistry modules) {
      animationsModule = (AnimationsModule)modules.getModule(
         AnimationsModule.class
      );
      freecamModule = (FreecamModule)modules.getModule(
         FreecamModule.class
      );
      fontsModule = (FontsModule)modules.getModule(
         FontsModule.class
      );
      shader = (ShaderModule)modules.getModule(ShaderModule.class);
      colorsModule = (ColorsModule)modules.getModule(
         ColorsModule.class
      );
   }
   @Override
   public void onDisable() {
      this.visibleEntities.clear();
      this.equipmentItems.clear();
   }

   public NameTagsModule() {
      super("NameTags", "Draws advanced nametags for living entities.", ModuleCategory.RENDER, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 60, 1, 300).withUnit("m"));
      this.fadeSetting = this.add(new BooleanSetting("Fade", false));
      this.scaleSetting = this.add(new NumberSetting<>("Scale", 1.2F, 0.1F, 3.0F));
      this.infoSetting = this.add(new BooleanSetting("Info", true).markAsGroup());
      this.nameSetting = this.add(new BooleanSetting("Name", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.pingSetting = this.add(new BooleanSetting("Ping", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).markVisibilityDependency());
      this.colorSetting = this.add(new BooleanSetting("Color", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).dependsOn(this.pingSetting));
      this.healthSetting = this.add(new BooleanSetting("Health", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).markVisibilityDependency());
      this.decimalsSetting = this.add(new BooleanSetting("Decimals", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded() && this.healthSetting.isExpanded();
      }));
      this.gamemodeSetting = this.add(new BooleanSetting("Gamemode", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.totemPopsSetting = this.add(new BooleanSetting("TotemPops", false, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.itemSetting = this.add(new BooleanSetting("Item", false).markAsGroup());
      this.armorSetting = this.add(new BooleanSetting("Armor", true).markVisibilityDependency().dependsOn(this.itemSetting));
      this.durabilitySetting = this.add(new EnumSetting<>("Durability", NameTagsModule.DurabilityChoice.SHOW).dependsOn(this.itemSetting, this.armorSetting));
      this.itemsSetting = this.add(new BooleanSetting("Items", true).dependsOn(this.itemSetting));
      this.showEatingSetting = this.add(new BooleanSetting("ShowEating", false).dependsOn(this.itemSetting, this.itemsSetting));
      this.enchantsSetting = this.add(new BooleanSetting("Enchants", true).dependsOn(this.itemSetting));
      this.hideMaxSetting = this.add(new BooleanSetting("HideMax", false).dependsOn(this.itemSetting, this.enchantsSetting));
      this.itemNameSetting = this.add(new BooleanSetting("Name", true).dependsOn(this.itemSetting));
      this.amountSetting = this.add(new BooleanSetting("Amount", true).dependsOn(this.itemSetting));
      this.targetsSetting = this.add(new BooleanSetting("Targets", true).markAsGroup());
      this.playersSetting = this.add(new BooleanSetting("Players", true).markVisibilityDependency().dependsOn(this.targetsSetting));
      this.deadSetting = this.add(new BooleanSetting("Dead", true).dependsOn(this.playersSetting, this.targetsSetting));
      this.selfSetting = this.add(new BooleanSetting("Self", false).dependsOn(this.playersSetting, this.targetsSetting));
      this.botsSetting = this.add(new BooleanSetting("Bots", true).dependsOn(this.playersSetting, this.targetsSetting));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false).dependsOn(this.targetsSetting));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false).dependsOn(this.targetsSetting));
      this.neutralsSetting = this.add(new BooleanSetting("Neutrals", false).dependsOn(this.targetsSetting));
      this.colorsSetting = this.add(new BooleanSetting("Colors", true).markAsGroup());
      this.friendSetting = this.add(new BooleanSetting("Friend", true).dependsOn(this.colorsSetting));
      this.enemySetting = this.add(new BooleanSetting("Enemy", true).dependsOn(this.colorsSetting));
      Predicate<Object> fillVisibility = ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      };
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(657930, true), fillVisibility));
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(12425727, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.smartSetting = this.add(new BooleanSetting("Smart", false).dependsOn(this.colorsSetting));
      Predicate<Object> smartColorVisibility = ignored -> this.smartSetting.getValue();
      this.phaseSetting = this.add(new ColorSetting("Phase", new Color(-65536, true), smartColorVisibility));
      this.holeSetting = this.add(new ColorSetting("Hole", new Color(-16711936, true), smartColorVisibility));
      this.textSetting = this.add(new ColorSetting("Text", new Color(-1, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.invisiblesSetting = this.add(new ColorSetting("Invisibles", new Color(-65536, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.sneakSetting = this.add(new ColorSetting("Sneak", new Color(-28416, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.eatingSetting = this.add(new ColorSetting("Eating", new Color(-16711936, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.overlayMesh = MeshBuffer.create()
         .setFormat(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      this.itemOverlayColor = new Color(153,69,58);
      this.visibleEntities = new ObjectArrayList<>();
      this.equipmentItems = new ObjectArrayList<>(6);
      this.entityRefreshTimer = new ElapsedTimer();
      Setting<Boolean> identitySetting = this.itemNameSetting;
      identitySetting.setConfigName("ItemName");
      identitySetting = this.amountSetting;
      identitySetting.setConfigName("ItemAmount");
      identitySetting = this.colorSetting;
      identitySetting.setConfigName("PingColor");
   }
   public enum DurabilityChoice implements NamedEntry {
      SHOW("Show"),
      ONLY("Only"),
      HIDE("Hide");
      private final String displayName;
      @Override
      public String getName() {
         return this.displayName;
      }
      DurabilityChoice(String displayName) {
         this.displayName = displayName;
      }
   }
   enum TextAlignment {
      CENTER, LEFT, RIGHT;

      public float getOffset(String text, boolean vanillaFont) {
         float width;
         if (vanillaFont) {
            Font font = ClientAccess.mc().font;
            width = font.width(text);
         } else {
            width = FontRenderer.INSTANCE.getWidth(text);
         }
         return switch (this) {
            case CENTER -> -width * 0.5F;
            case LEFT -> 0.0F;
            case RIGHT -> -width;
         };
      }
   }

}
//#else
package dev.tealaxdev.china.client.modules.render;


import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.commands.FakeplayerCommand;
import dev.tealaxdev.china.client.events.WorldRenderEvent;
import dev.tealaxdev.china.client.events.NameTagRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftRunTickEvent;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.math.Vec3Utils;
import dev.tealaxdev.china.client.utils.combat.TotemPopTracker;
import dev.tealaxdev.china.client.utils.movement.WallsVelocityHandler;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.utils.math.MathConstants;
//#endif
import dev.tealaxdev.china.client.managers.HoleManager;
import dev.tealaxdev.china.client.managers.RotationManager;
import dev.tealaxdev.china.client.render.MeshBuffer;
import dev.tealaxdev.china.client.managers.AliasRegistry;
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.managers.RenderTargetRegistry;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.NameTagItemRenderer;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.utils.entity.PlayerState;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.entity.EntityUtils;
import dev.tealaxdev.china.client.utils.inventory.EnchantmentUtils;
import dev.tealaxdev.china.client.utils.inventory.EquipmentUtils;
import dev.tealaxdev.china.client.render.ClientRenderTypes;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.mixin.GameRendererAccessor;
//#endif
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.player.FreecamModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ColorsSchemeChoice;
import dev.tealaxdev.china.client.utils.math.MathUtils;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.pipeline.RenderTarget;
//#if MC_1_21_11
//#else
import com.mojang.blaze3d.buffers.GpuBufferSlice;
//#endif
import com.mojang.blaze3d.platform.Lighting;
//#if MC_1_21_11
//#else
import com.mojang.blaze3d.systems.RenderSystem;
//#endif
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.awt.Color;
import java.util.function.Predicate;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.GameRenderer;
//#if MC_1_21_11
//#else
import net.minecraft.client.renderer.fog.FogRenderer;
//#endif
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
public class NameTagsModule extends Module {
   public static final Supplier NAME_TAG_RENDER_TARGET;
   private static final Identifier ICON_TEXTURE;
//#if MC_1_21_11
//#else
   private static final StringBuilder textScratch;
//#endif
   private static AnimationsModule animationsModule;
   private static FreecamModule freecamModule;
   private static FontsModule fontsModule;
   private static ShaderModule shader;
   private static ColorsModule colorsModule;
   private final Setting<Integer> rangeSetting;
   private final Setting<Boolean> fadeSetting;
   private final Setting<Float> scaleSetting;
   final Setting<Boolean> infoSetting;
   private final Setting<Boolean> nameSetting;
   private final Setting<Boolean> pingSetting;
   private final Setting<Boolean> colorSetting;
   final Setting<Boolean> healthSetting;
   private final Setting<Boolean> decimalsSetting;
   private final Setting<Boolean> gamemodeSetting;
   private final Setting<Boolean> totemPopsSetting;
   private final Setting<Boolean> itemSetting;
   private final Setting<Boolean> armorSetting;
   private final Setting<DurabilityChoice> durabilitySetting;
   private final Setting<Boolean> itemsSetting;
   private final Setting<Boolean> showEatingSetting;
   private final Setting<Boolean> enchantsSetting;
   private final Setting<Boolean> hideMaxSetting;
   private final Setting<Boolean> itemNameSetting;
   private final Setting<Boolean> amountSetting;
   private final Setting<Boolean> targetsSetting;
   private final Setting<Boolean> playersSetting;
   private final Setting<Boolean> deadSetting;
   private final Setting<Boolean> selfSetting;
   private final Setting<Boolean> botsSetting;
   private final Setting<Boolean> animalsSetting;
   private final Setting<Boolean> hostilesSetting;
   private final Setting<Boolean> neutralsSetting;
   final Setting<Boolean> colorsSetting;
   private final Setting<Boolean> friendSetting;
   private final Setting<Boolean> enemySetting;
   private final Setting<Color> fillSetting;
   private final Setting<Color> outlineSetting;
   private final Setting<Boolean> smartSetting;
   private final Setting<Color> phaseSetting;
   private final Setting<Color> holeSetting;
   private final Setting<Color> textSetting;
   private final Setting<Color> invisiblesSetting;
   private final Setting<Color> sneakSetting;
   private final Setting<Color> eatingSetting;
   private final MeshBuffer overlayMesh;
   private final Color itemOverlayColor;
   private final List<Entity> visibleEntities;
   private final List<ItemStack> equipmentItems;
   private final ElapsedTimer entityRefreshTimer;
   private boolean hasEquipmentItem;
   private boolean hasDurabilityText;
   private void collectEquipment(Player player) {
      this.equipmentItems.clear();
      Setting<Boolean> itemsOption = this.itemsSetting;
      if (itemsOption.getValue()) {
         ItemStack offhandCheck = player.getOffhandItem();
         if (!offhandCheck.isEmpty()) {
            this.equipmentItems.add(player.getOffhandItem());
         }
      }
      for (ItemStack armorStack : EquipmentUtils.getArmorStacks(player)) {
         if (!armorStack.isEmpty()) {
            Setting<Boolean> armorOption = this.armorSetting;
            if (armorOption.getValue()) {
               this.equipmentItems.add(armorStack);
            }
         }
      }
      Setting<Boolean> items2Option = this.itemsSetting;
      if (items2Option.getValue()) {
         ItemStack mainHandCheck = player.getMainHandItem();
         if (!mainHandCheck.isEmpty()) {
            this.equipmentItems.add(player.getMainHandItem());
         }
      }
   }
   private boolean shouldRenderSelf() {
      FreecamModule freecam = freecamModule;
      if (freecam.isToggled()) {
         return true;
      }
      Setting<Boolean> selfOption = this.selfSetting;
      if (selfOption.getValue()) {
         Options options = ClientAccess.mc().options;
         if (options.getCameraType() != CameraType.FIRST_PERSON) {
            return true;
         }
      }
      return false;
   }
   private float getBackgroundPadding() {
      Color configuredOutline = this.outlineSetting.getValue();
      if (configuredOutline.getAlpha() == 0) {
         Color configuredFill = this.fillSetting.getValue();
         if (configuredFill.getAlpha() == 0) {
            return 0.54F;
         } else {
            return 0.58F;
         }
      } else {
         return 0.6F;
      }
   }
//#if MC_1_21_11
//#else

//#endif
   static {
      NAME_TAG_RENDER_TARGET = RenderTargetRegistry.createLazyRenderTarget("nametags_temp");
      ICON_TEXTURE = Identifier.fromNamespaceAndPath("cnclient", "textures/cnclient.png");
//#if MC_1_21_11
      animationsModule = (AnimationsModule)ClientContext.getModule(AnimationsModule.class);
      freecamModule = (FreecamModule)ClientContext.getModule(FreecamModule.class);
      fontsModule = (FontsModule)ClientContext.getModule(FontsModule.class);
      shader = (ShaderModule)ClientContext.getModule(ShaderModule.class);
      colorsModule = (ColorsModule)ClientContext.getModule(ColorsModule.class);
//#else
      textScratch = new StringBuilder();
//#endif
   }
//#if MC_1_21_11
//#else

//#endif
   private Component buildTagText(LivingEntity entity) {
      MutableComponent label = Component.empty();
      String entityName = entity.getName().getString();
      if (entity instanceof Player namedPlayer) {
         GameProfile profile = namedPlayer.getGameProfile();
         entityName = profile.name();
      }
      Setting<Boolean> nameOption = this.nameSetting;
      if (nameOption.getValue()) {
         AliasRegistry aliasesSnapshot = ClientContext.aliasRegistry;
         String alias = aliasesSnapshot.getPlayerAlias(entityName);
         label.append(alias);
      }
      if (entity instanceof Player infoPlayer) {
         Setting<Boolean> gamemodeOption = this.gamemodeSetting;
         if (gamemodeOption.getValue()) {
            label.append(" [");
            ClientPacketListener gameModeConnectionSnapshot = ClientAccess.mc().player.connection;
            GameProfile gameModeProfile = infoPlayer.getGameProfile();
            UUID gameModeUuid = gameModeProfile.id();
            PlayerInfo gameModePlayerInfo = gameModeConnectionSnapshot.getPlayerInfo(gameModeUuid);
            String gameModeLabel;
            if (gameModePlayerInfo == null) {
               gameModeLabel = "S";
            } else {
               GameType playerGameMode = gameModePlayerInfo.getGameMode();
               gameModeLabel = this.getGameModeLabel(playerGameMode);
            }
            label.append(gameModeLabel);
            label.append("]");
         }
         Setting<Boolean> pingOption = this.pingSetting;
         if (pingOption.getValue()) {
            int ping = ClientContext.serverStateManager.getPlayerLatencyMillis(infoPlayer);
            if (ping > 0) {
               label.append(" ");
               int latencyArgb = (ColorUtils.getLatencyColor(ping)).hashCode();
               Setting<Boolean> colorOption = this.colorSetting;
               if (colorOption.getValue()) {
                  String coloredPingText = "%dms".formatted(ping);
                  MutableComponent coloredPingComponent = Component.literal(coloredPingText);
                  label.append(coloredPingComponent.withColor(latencyArgb));
               } else {
                  String plainPingText = "%dms".formatted(ping);
                  label.append(Component.nullToEmpty(plainPingText));
               }
            }
         }
      }
      Setting<Boolean> healthOption = this.healthSetting;
      if (healthOption.getValue()) {
         float health = EntityUtils.getHealthWithAbsorption(entity);
         double healthRatioSnapshot = EntityUtils.getHealthFraction(entity);
         int healthColor = ColorUtils.getHealthColor(healthRatioSnapshot);
         ColorsSchemeChoice colorScheme = colorsModule.schemeSetting.getValue();
         healthColor = colorScheme.transform(healthColor);
         boolean configuredDecimals = this.decimalsSetting.getValue();
         String healthFormat;
         if (configuredDecimals) {
            healthFormat = "%.1f";
         } else {
            healthFormat = "%.0f";
         }
         String healthText = String.format(healthFormat, health);
         MutableComponent healthLabelSnapshot = Component.literal(healthText);
         MutableComponent healthComponent = healthLabelSnapshot.withColor(healthColor);
         label.append(" ");
         label.append(healthComponent);
      }
      Setting<Boolean> totemPopsOption = this.totemPopsSetting;
      if (totemPopsOption.getValue() && entity instanceof Player popsPlayer) {
         TotemPopTracker popTrackerSnapshot = ClientContext.totemPopTracker;
         int pops = popTrackerSnapshot.getPopCount(popsPlayer);
         if (pops > 0) {
            int popColor = getTotemPopColor(pops);
            String popText = " -" + pops;
            MutableComponent popComponentSnapshot = Component.literal(popText);
            label.append(popComponentSnapshot.withColor(popColor));
         }
      }
      return label;
   }
   private void renderEquipmentItem(
      Player player, PoseStack poses, ItemStack stack, float x, float y, float scale
   ) {
      int durabilityPercent = DamageUtils.getDurabilityPercent(stack);
      Setting<Boolean> itemsOption = this.itemsSetting;
      if (itemsOption.getValue()) {
         Setting<Boolean> showEatingOption = this.showEatingSetting;
         if (showEatingOption.getValue()) {
            if (player.isUsingItem()) {
               InteractionHand usedHand = player.getUsedItemHand();
               if (player.getItemInHand(usedHand) == stack && stack.has(DataComponents.FOOD)) {

                  float eatingBottomBaseY = y * scale;
                  float eatingBottom = eatingBottomBaseY + 7.55F;
                  float eatingTopBaseY = y * scale;
                  float eatingTop = eatingTopBaseY - 7.55F;
                  long elapsedUseMillis = System.currentTimeMillis() - ((PlayerState)player).cnclient$getLastEatingTime();
                  float elapsedUseMillisAsFloat = (float)elapsedUseMillis;
                  float useDurationTicks = stack.getUseDuration(player);
                  float scaledUseDuration = useDurationTicks * 5e+01F;
                  float useProgress = elapsedUseMillisAsFloat / (scaledUseDuration + 5e+01F);
                  float eatingProgressWidth = 0.9F * Mth.clamp(useProgress, 0.0F, 1.0F);
                  float eatingLeft = (x - 0.45F) * scale;
                  float eatingRight = (x - 0.45F + eatingProgressWidth) * scale;
                  Color configuredEating = this.eatingSetting.getValue();
                  GuiDrawUtils.fillRect(
                     poses,
                     eatingLeft,
                     eatingTop,
                     eatingRight,
                     eatingBottom,
                     ColorUtils.toArgb(
                        configuredEating,0.2F)
                  );
               }
            }
         }
      }
      boolean showItemDetails = this.durabilitySetting.getValue() != NameTagsModule.DurabilityChoice.ONLY
         || (!stack.has(DataComponents.EQUIPPABLE) && !stack.is(Items.ELYTRA));
      if (showItemDetails) {

         boolean blockItem = stack.getItem() instanceof BlockItem;
         float itemPoseScaleZ;
         if (blockItem) {
            itemPoseScaleZ = 0.1F;
         } else {
            itemPoseScaleZ = 0.5F;
         }
         float itemPoseScaleX = blockItem ? -scale : scale;
         ItemDisplayContext itemDisplayContext = blockItem ? ItemDisplayContext.FIXED : ItemDisplayContext.GUI;
         this.hasEquipmentItem = true;
         poses.pushPose();
//#if MC_1_21_11
         try {
            float itemPoseX = x * scale;
            float itemPoseY = y * scale;
            poses.translate(itemPoseX, itemPoseY, 0.0F);
            float itemPoseScaleY = -scale;
            poses.scale(itemPoseScaleX, itemPoseScaleY, itemPoseScaleZ);
            ItemStackRenderState itemRenderState = new ItemStackRenderState();
            SubmitNodeStorage itemBuffers = NameTagItemRenderer.getSubmitNodes();
            ClientAccess.mc().getItemModelResolver().updateForTopItem(itemRenderState, stack, itemDisplayContext, ClientAccess.mc().level, null, 0);
            itemRenderState.submit(poses, itemBuffers, 15728880, OverlayTexture.NO_OVERLAY, 0);
         } finally {
            poses.popPose();
         }
//#else
         try {
            float itemPoseX = x * scale;
            float itemPoseY = y * scale;
            poses.translate(itemPoseX, itemPoseY, 0.0F);
            float itemPoseScaleY = -scale;
            poses.scale(itemPoseScaleX, itemPoseScaleY, itemPoseScaleZ);
            ItemStackRenderState itemRenderState = new ItemStackRenderState();
            SubmitNodeStorage itemBuffers = NameTagItemRenderer.getSubmitNodes();
            ClientAccess.mc().getItemModelResolver().updateForTopItem(itemRenderState, stack, itemDisplayContext, ClientAccess.mc().level, null, 0);
            itemRenderState.submit(poses, itemBuffers, 15728880, OverlayTexture.NO_OVERLAY, 0);
         } finally {
            poses.popPose();
         }
//#endif
      }
      Setting<Boolean> amountOption = this.amountSetting;
      if (amountOption.getValue()) {
         if (stack.getCount() > 1) {
            int itemCount = stack.getCount();
            String countText = String.valueOf(itemCount);
            float countX = (x + 0.5F) * scale;
            float countBaseY = y * scale;
            float countY = countBaseY + 1.5F;
            double countScaleAsDouble = scale;
            double countTextScale = countScaleAsDouble * 2.25D;
            NameTagsModule.TextAlignment countAlignment = NameTagsModule.TextAlignment.RIGHT;
            Color countColor = Color.white;
            this.drawText(
               poses, countText, countX, countY, countTextScale, countColor, false, countAlignment
            );
         }
      }
      if (stack.isBarVisible() && showItemDetails) {
         float barBaseY = y * scale;
         float barY = barBaseY + 5.5F;
         float barBackgroundLeft = (x - 0.45F) * scale;
         float barBackgroundTop = barY - 0.05F;
         float barBackgroundRight = (x + 0.45F) * scale;
         float barBackgroundBottom = barY + 2.0F;
         GuiDrawUtils.fillRect(
            poses, barBackgroundLeft, barBackgroundTop, barBackgroundRight, barBackgroundBottom, -16777216
         );
         float barFillLeft = (x - 0.45F) * scale;
         float barFillTop = barY - 0.05F;
         float vanillaBarWidth = stack.getBarWidth();
         float barProgress = vanillaBarWidth / 13.0F;
         float barFillRight = (x + Mth.lerp(barProgress, -0.45F, 0.45F)) * scale;
         float barFillBottom = barY + 1.05F;
         GuiDrawUtils.fillRect(
            poses, barFillLeft, barFillTop, barFillRight, barFillBottom, -16777216 | stack.getBarColor()
         );
      }
      ItemEnchantments enchantmentComponents = stack.getEnchantments();
      Set enchantments = enchantmentComponents.entrySet();

      float enchantRowOffset = -1.2F;
      Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
      if (stack.is(enchantedGoldenApple) && showItemDetails) {
         float goldenAppleLabelX = x * scale;
         float goldenAppleLabelY = y * scale;
         goldenAppleLabelY -= 1.0F;
         goldenAppleLabelY += (float)FontRenderer.INSTANCE.getHeight() * 0.6F * enchantRowOffset;
         double goldenAppleTextScale = scale * 1.3F;
         NameTagsModule.TextAlignment goldenAppleAlignment = NameTagsModule.TextAlignment.RIGHT;
         Color goldenAppleColor = this.itemOverlayColor;
         this.drawText(
            poses, "God", goldenAppleLabelX, goldenAppleLabelY, goldenAppleTextScale, goldenAppleColor, false, goldenAppleAlignment
         );
      } else {
         if (showItemDetails) {
            Setting<Boolean> enchantsOption = this.enchantsSetting;
            if (enchantsOption.getValue()) {
               boolean hideMaxEnchantments = this.hideMaxSetting.getValue()
                  && EquipmentUtils.hasRequiredEnchantments(stack);
               if (hideMaxEnchantments) {
                  float maxLabelX = (x - 0.5F) * scale;
                  float maxLabelBaseY = y * scale;
                  float maxLabelPaddedY = maxLabelBaseY - 2.0F;
                  float maxLabelLineHeight = (float)FontRenderer.INSTANCE.getHeight() * 0.6F;
                  float maxLabelY = maxLabelPaddedY + maxLabelLineHeight / 1.2F * enchantRowOffset;
                  double maxLabelTextScale = scale * 1.3F;
                  NameTagsModule.TextAlignment maxLabelAlignment = NameTagsModule.TextAlignment.LEFT;
                  Color maxLabelColor = Color.RED;
                  this.drawText(
                     poses, "Max", maxLabelX, maxLabelY, maxLabelTextScale, maxLabelColor, false, maxLabelAlignment
                  );
               }
               Iterator enchantmentEntries = enchantments.iterator();
               while (enchantmentEntries.hasNext()) {
                  Entry enchantmentEntry = (Entry)enchantmentEntries.next();
                  if (hideMaxEnchantments) {
                     break;
                  }
                  Enchantment enchantment = (Enchantment)((Holder)enchantmentEntry.getKey()).value();
                  boolean singleLevelEnchantment = enchantment.getMaxLevel() == 1;
                  String enchantmentName = Enchantment.getFullname((Holder)enchantmentEntry.getKey(), enchantmentEntry.getIntValue()).getString();
                  int enchantmentPrefixLimit;
                  if (singleLevelEnchantment) {
                     enchantmentPrefixLimit = 3;
                  } else {
                     enchantmentPrefixLimit = 2;
                  }
                  int enchantmentNameLength = enchantmentName.length();
                  int enchantmentPrefixLength = Math.min(enchantmentPrefixLimit, enchantmentNameLength);
                  enchantmentName = enchantmentName.substring(0, enchantmentPrefixLength);
                  if (!enchantmentName.equalsIgnoreCase("Cu")) {
                     if (!singleLevelEnchantment) {
                        String enchantmentLevel = String.valueOf(enchantmentEntry.getIntValue());

                        enchantmentName = "\u0001\u0001"
                           .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(enchantmentName)))
                           .replaceFirst("\u0001", Matcher.quoteReplacement(enchantmentLevel));
                     }
                     float enchantmentX = (x - 0.5F) * scale;
                     float enchantmentBaseY = y * scale;
                     float enchantmentPaddedY = enchantmentBaseY - 2.0F;
                     float enchantmentLineHeight = (float)FontRenderer.INSTANCE.getHeight() * 0.6F;
                     float enchantmentY = enchantmentPaddedY + enchantmentLineHeight / 1.2F * enchantRowOffset;
                     double enchantmentTextScale = scale * 1.3F;
                     NameTagsModule.TextAlignment enchantmentAlignment = NameTagsModule.TextAlignment.LEFT;
                     Color enchantmentColor = Color.WHITE;
                     this.drawText(
                        poses, enchantmentName, enchantmentX, enchantmentY, enchantmentTextScale, enchantmentColor, false, enchantmentAlignment
                     );
                     enchantRowOffset += 1.0F;
                  }
               }
            }
         }
//#if MC_1_21_11
         if (stack.isDamageableItem() && this.durabilitySetting.getValue() != DurabilityChoice.HIDE) {
            float durabilityY = (showItemDetails ? y * scale - 4.0F : y) - FontRenderer.INSTANCE.getHeight();
            Color durabilityColor = colorsModule.schemeSetting.getValue().transform(new Color(stack.getBarColor(), false));
            this.hasDurabilityText = true;
            this.drawText(
               poses, durabilityPercent + "%", x * scale, durabilityY, scale * 1.5F, durabilityColor, false, TextAlignment.CENTER
            );
//#else
         if (stack.isDamageableItem()) {
            Setting<DurabilityChoice> durability2Option = this.durabilitySetting;
            if (durability2Option.getValue() != NameTagsModule.DurabilityChoice.HIDE) {
               float durabilityBaseY = y * scale;
               float durabilityPaddedY = durabilityBaseY - 4.0F;
               float durabilityY = durabilityPaddedY - (float)FontRenderer.INSTANCE.getHeight();
               if (!showItemDetails) {
                  durabilityY = y - (float)FontRenderer.INSTANCE.getHeight();
               }
               byte emptyTextLength = 0;
               StringBuilder clearTextBuilder = textScratch;
               clearTextBuilder.setLength(emptyTextLength);
               StringBuilder percentValueBuilder = textScratch;
               percentValueBuilder.append(durabilityPercent);
               StringBuilder percentSuffixBuilder = textScratch;
               percentSuffixBuilder.append("%");
               ColorsSchemeChoice durabilityColorScheme = colorsModule.schemeSetting.getValue();
               Color vanillaDurabilityColor = new Color(stack.getBarColor(), false);
               Color durabilityColor = durabilityColorScheme.transform(vanillaDurabilityColor);
               this.hasDurabilityText = true;
               StringBuilder durabilityTextBuilder = textScratch;
               String durabilityText = durabilityTextBuilder.toString();
               float durabilityBaseX = x * scale;
               float durabilityX = durabilityBaseX;
               double durabilityTextScale = scale * 1.5F;
               NameTagsModule.TextAlignment durabilityAlignment = NameTagsModule.TextAlignment.CENTER;
               this.drawText(
                  poses, durabilityText, durabilityX, durabilityY, durabilityTextScale, durabilityColor, false, durabilityAlignment
               );
               return;
            }
//#endif
         }
      }
   }
//#if MC_1_21_11

//#else
//#endif
   private void renderEquipment(PoseStack poses, Player player) {
      int maximumEnchantRows = -3;
      for (ItemStack stack : this.equipmentItems) {
         int enchantRows = EnchantmentUtils.getLevels(stack).size();
         Setting<Boolean> hideMaxOption = this.hideMaxSetting;
         if (hideMaxOption.getValue()) {
            if (EquipmentUtils.hasRequiredEnchantments(stack)) {
               enchantRows = 0;
            }
         }
         if (enchantRows > maximumEnchantRows) {
            maximumEnchantRows = enchantRows;
         }
      }
      int rowsBeforeClamp = maximumEnchantRows;
      maximumEnchantRows = Math.max(rowsBeforeClamp, 0);
      Setting<DurabilityChoice> durabilityOption = this.durabilitySetting;
      if (durabilityOption.getValue() == NameTagsModule.DurabilityChoice.ONLY) {
         maximumEnchantRows = 0;
      } else {
         Setting<Boolean> enchantsOption = this.enchantsSetting;
         if (!enchantsOption.getValue()) {
            maximumEnchantRows = 0;
         }
      }

      float enchantRowCount = maximumEnchantRows;
      float enchantFontHeight = enchantRowCount * (float)FontRenderer.INSTANCE.getHeight();
      float scaledEnchantHeight = enchantFontHeight * 0.5F;
      float dividedEnchantHeight = scaledEnchantHeight / 1.2F;
      float enchantBlockHeight = dividedEnchantHeight / 17.25F;
      float backgroundPadding = this.getBackgroundPadding();
      float equipmentY = -Math.max(enchantBlockHeight, backgroundPadding);

      for (int itemIndex = 0;
         itemIndex < this.equipmentItems.size();
         itemIndex++
      ) {
         ItemStack equipmentStack = this.equipmentItems.get(this.equipmentItems.size() - 1 - itemIndex);
         float equipmentX = itemIndex;
         equipmentX += 0.5F;
         float itemCountForCentering = this.equipmentItems.size();
         equipmentX -= itemCountForCentering * 0.5F;
         this.renderEquipmentItem(player, poses, equipmentStack, equipmentX, equipmentY, 17.25F);
      }
      ItemStack mainHandForCheck = player.getMainHandItem();
      if (!mainHandForCheck.isEmpty()) {
         Setting<Boolean> itemNameOption = this.itemNameSetting;
         if (itemNameOption.getValue()) {

            float itemNameY;
            float scaledItemNameY = equipmentY * 17.25F;
            float paddedItemNameY = scaledItemNameY - 4.0F;
            itemNameY = paddedItemNameY - (float)FontRenderer.INSTANCE.getHeight();
            Setting<Boolean> armorOption = this.armorSetting;
            boolean hasItemRow;
            if (armorOption.getValue()) {
               hasItemRow = this.hasEquipmentItem
                  && this.durabilitySetting.getValue() != NameTagsModule.DurabilityChoice.ONLY;
            } else {
               hasItemRow = this.hasEquipmentItem;
            }
            if (!hasItemRow) {
               itemNameY = -(float)FontRenderer.INSTANCE.getHeight();
            }
            if (this.hasDurabilityText) {
               float durabilityFontHeight = (float)FontRenderer.INSTANCE.getHeight();
//#if MC_1_21_11
               itemNameY -= durabilityFontHeight * 0.5F;
//#else
               itemNameY -= durabilityFontHeight * 0.625F;
//#endif
               if (!hasItemRow) {
                  itemNameY -= 1.0F;
               }
            }
            ItemStack namedItem = player.getMainHandItem();
            String formattedItemName = namedItem.getHoverName().getString();
            String plainItemName = ChatFormatting.stripFormatting(formattedItemName);
            Rarity itemRarity = namedItem.getRarity();
            ChatFormatting rarityFormatting = itemRarity.color();
            Integer nullableRarityRgb = rarityFormatting.getColor();
            int rarityRgb;
            if (nullableRarityRgb == null) {
               rarityRgb = -1;
            } else {
               rarityRgb = nullableRarityRgb;
            }
            Color itemNameColor = new Color(rarityRgb);
            NameTagsModule.TextAlignment itemNameAlignment = NameTagsModule.TextAlignment.CENTER;
            this.drawText(
               poses, plainItemName, 0.0F, itemNameY, 22.424999177455902D, itemNameColor, false, itemNameAlignment
            );
            return;
         }
      }
   }
   private String getGameModeLabel(GameType gameMode) {
      return switch (gameMode) {
         case SURVIVAL -> "S";
         case CREATIVE -> "C";
         case ADVENTURE -> "A";
         case SPECTATOR -> "SP";
      };
   }
   @EventHandler(priority = -1100)
   private void onWorldRender(WorldRenderEvent.Overlay event) {
      RenderTarget renderTarget = (RenderTarget)NAME_TAG_RENDER_TARGET.get();
      (RenderUtils.getEntityBuffers()).endBatch();
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      for (Entity entity : this.visibleEntities) {
         float partialTick = RenderUtils.getPartialTick();
         double interpolationPartialTick = partialTick;
         double previousXSnapshot = entity.xo;
         double currentX = entity.getX();
         double relativeX = Mth.lerp(interpolationPartialTick, previousXSnapshot, currentX) - cameraPosition.x;
         interpolationPartialTick = partialTick;
         double previousYSnapshot = entity.yo;
         double currentY = entity.getY();
         double relativeY = Mth.lerp(interpolationPartialTick, previousYSnapshot, currentY) - cameraPosition.y;
         interpolationPartialTick = partialTick;
         double previousZSnapshot = entity.zo;
         double currentZ = entity.getZ();
         double relativeZ = Mth.lerp(interpolationPartialTick, previousZSnapshot, currentZ) - cameraPosition.z;
         EntityRenderDispatcher entityDispatcherSnapshot = ClientAccess.mc().getEntityRenderDispatcher();
         EntityRenderer entityRenderer = entityDispatcherSnapshot.getRenderer(entity);
         EntityRenderState renderState = entityRenderer.createRenderState(entity, partialTick);
//#if MC_1_21_11
//#else
         renderState.isInvisible = false;
//#endif
         Vec3 renderOffset = entityRenderer.getRenderOffset(renderState);
         (event.getPoseStack()).pushPose();
//#if MC_1_21_11
         try {
            PoseStack translatePosesSnapshot = event.getPoseStack();
            double translatedXSnapshot = relativeX + renderOffset.x();
            double translatedYSnapshot = relativeY + renderOffset.y();
            double translatedZ = relativeZ + renderOffset.z();
            translatePosesSnapshot.translate(translatedXSnapshot, translatedYSnapshot, translatedZ);
            PoseStack tagPosesSnapshot = event.getPoseStack();
            LivingEntity tagEntity = (LivingEntity)entity;
            this.renderTag(tagPosesSnapshot, tagEntity);
         } finally {
            (event.getPoseStack()).popPose();
         }
//#else
         try {
            PoseStack translatePosesSnapshot = event.getPoseStack();
            double translatedXSnapshot = relativeX + renderOffset.x();
            double translatedYSnapshot = relativeY + renderOffset.y();
            double translatedZ = relativeZ + renderOffset.z();
            translatePosesSnapshot.translate(translatedXSnapshot, translatedYSnapshot, translatedZ);
            PoseStack tagPosesSnapshot = event.getPoseStack();
            LivingEntity tagEntity = (LivingEntity)entity;
            this.renderTag(tagPosesSnapshot, tagEntity);
         } finally {
            (event.getPoseStack()).popPose();
         }
//#endif
      }
      OptionInstance glintOptionSnapshot = ClientAccess.mc().options.glintStrength();
      double originalGlint = (Double)glintOptionSnapshot.get();
      glintOptionSnapshot.set(originalGlint * 0.5D);
      try {
      if (this.overlayMesh
         .isBuilding()) {
         RenderType overlayRenderTypeSnapshot = ClientRenderTypes.image(
            ICON_TEXTURE
         );
         MeshData overlayMeshData = this.overlayMesh
            .build();
         //#if MC_26_2
         dev.tealaxdev.china.client.render.MeshDrawContext.draw(overlayRenderTypeSnapshot, overlayMeshData);
         //#else
         overlayRenderTypeSnapshot.draw(overlayMeshData);
         //#endif
      }
      Lighting lightingSnapshot = ClientAccess.mc().gameRenderer.getLighting();
      com.mojang.blaze3d.platform.Lighting.Entry flatLightingEntry = com.mojang.blaze3d.platform.Lighting.Entry.ITEMS_FLAT;
      lightingSnapshot.setupFor(flatLightingEntry);
      ShaderModule shaderSnapshot = shader;
//#if MC_1_21_11
//#else
      GpuBufferSlice fogSliceSnapshot = RenderSystem.getShaderFog();
      try {
      RenderSystem.setShaderFog(
         ((GameRendererAccessor)ClientAccess.mc().gameRenderer)
            .getFogRenderer()
            .getBuffer(FogRenderer.FogMode.NONE)
      );
//#endif
      if (shaderSnapshot != null && shaderSnapshot.includesNameTags() && renderTarget != null) {
         RenderTargetUtils.overrideRenderTargets(renderTarget);
         try {
            RenderUtils.clearColor(renderTarget);
            RenderUtils.clearDepth(renderTarget);
            NameTagItemRenderer.flush();
         } finally {
            // A throwing item flush must not leave the name-tag target bound
            // as the main framebuffer for the rest of the frame.
            RenderTargetUtils.restoreRenderTargets();
         }
      } else {
         NameTagItemRenderer.flush();
      }
      lightingSnapshot = ClientAccess.mc().gameRenderer.getLighting();
      com.mojang.blaze3d.platform.Lighting.Entry levelLightingEntry = com.mojang.blaze3d.platform.Lighting.Entry.LEVEL;
      lightingSnapshot.setupFor(levelLightingEntry);
      GuiDrawUtils.flush(ClientRenderTypes.worldTagQuads(), true);
//#if MC_1_21_11
//#else
      } finally {
         // Restore the fog override even when the item flush above throws.
         RenderSystem.setShaderFog(fogSliceSnapshot);
         // The level lighting is switched back before the tag flush on the
         // normal path; a throwing flush skipped that, leaving ITEMS_FLAT
         // lighting active for everything drawn later in the frame.
//#if MC_1_21_5
         Lighting.setupLevel();
//#else
         ClientAccess.mc().gameRenderer.getLighting().setupFor(com.mojang.blaze3d.platform.Lighting.Entry.LEVEL);
//#endif
      }
//#endif
      } finally {
         // Restore the exact value captured before the override. Re-reading
         // and doubling the live option compounds any change made during the
         // flush and leaks the reduced strength if a draw throws.
         glintOptionSnapshot.set(originalGlint);
      }
   }
   @EventHandler
   private void refreshVisibleEntities(MinecraftRunTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      ElapsedTimer refreshTimerSnapshot = this.entityRefreshTimer;
      if (!isEntityRefreshDue(refreshTimerSnapshot)) {
         return;
      }
      this.visibleEntities.clear();
      ClientLevel level = ClientAccess.mc().level;
      for (Entity entity : level.entitiesForRendering()) {
         if (!this.shouldRenderEntity(entity)) {
            continue;
         }
         GameRenderer gameRenderer = ClientAccess.mc().gameRenderer;
         Vec3 cameraPositionSnapshot = (gameRenderer.getMainCamera()).position();
         Vec3 entityPositionSnapshot = entity.position();
         float distance = Vec3Utils.horizontalDistance(cameraPositionSnapshot, entityPositionSnapshot);
         Integer maximumRange = this.rangeSetting.getValue();
         if (distance > maximumRange.intValue()) {
            continue;
         }
         AABB boundsSnapshot = entity.getBoundingBox();
//#if MC_1_21_11
         if (RotationManager.isVisible(boundsSnapshot)) {
//#else
         // Invisible entities still get their nametag drawn (renderState.isInvisible
         // is forced false below), so they must be frustum-culled like any other
         // entity instead of always being queued.
         if (RotationManager.isVisible(boundsSnapshot)) {
//#endif
            this.visibleEntities.add(entity);
         }
      }
      // Resolve the camera once; the comparator runs O(n log n) times.
      Vec3 sortCameraPositionSnapshot = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      this.visibleEntities.sort(Comparator.comparingDouble(sortedEntity ->
         -sortCameraPositionSnapshot.distanceToSqr(sortedEntity.position())));
   }
   private static boolean isEntityRefreshDue(ElapsedTimer timer) {
      return timer.hasElapsedAndReset(50L);
   }

   @EventHandler
   private void onNameTagCheck(NameTagRenderEvent event) {
      Entity entitySnapshot = event.getEntity();
      if (entitySnapshot != null && this.shouldSuppressVanillaTag(entitySnapshot)) {
         event.cancel();
      }
   }

   /**
    * Whether the custom tag for this entity will actually be drawn.
    *
    * <p>Vanilla may only be cancelled when the custom tag takes its place:
    * refreshVisibleEntities drops entities beyond Range and renderTag skips
    * fully faded tags, so cancelling outside those gates left the entity with
    * no tag at all (it vanished at distance).
    */
   private boolean shouldSuppressVanillaTag(Entity entity) {
      if (!this.shouldRenderEntity(entity)) {
         return false;
      }
      Vec3 cameraPosition = ClientAccess.mc().gameRenderer.getMainCamera().position();
      Vec3 entityPosition = entity.position();
      Integer maximumRange = this.rangeSetting.getValue();
      if (Vec3Utils.horizontalDistance(cameraPosition, entityPosition) > maximumRange.intValue()) {
         return false;
      }
      Vec3 interpolatedPosition = entity.getPosition(RenderUtils.getPartialTick());
      return this.computeFadeOpacity(cameraPosition, interpolatedPosition) > 0.01F;
   }

   private float computeFadeOpacity(Vec3 cameraPosition, Vec3 interpolatedPosition) {
      if (!this.fadeSetting.getValue()) {
         return 1.0F;
      }
      int maximumRange = this.rangeSetting.getValue();
      double distance = cameraPosition.distanceTo(interpolatedPosition);
      float fadeStart = maximumRange * 0.6F;
      if (maximumRange > 0 && distance > fadeStart) {
         return Mth.clamp(
            1.0F - (float)((distance - fadeStart) / Math.max(1.0F, maximumRange - fadeStart)),
            0.0F, 1.0F
         );
      }
      return 1.0F;
   }
   private void drawText(
      PoseStack poses, String text, float x, float y, double scale, Color color, boolean vanillaFont, NameTagsModule.TextAlignment alignment
   ) {
      poses.pushPose();
//#if MC_1_21_11
      try {
         poses.translate(x, y, 0.0F);
//#else
      try {
         poses.translate(x, y, 0.0F);
//#endif

//#if MC_1_21_11
      float textScaleX = 0.025F * (float)scale;
      float textScaleY = 0.025F * (float)scale;
      poses.scale(textScaleX, textScaleY, 1.0F);
//#else
         float textScaleX = 0.025F * (float)scale;
         float textScaleY = 0.025F * (float)scale;
         poses.scale(textScaleX, textScaleY, 1.0F);
//#endif

//#if MC_1_21_11
      float alignmentOffset = alignment.getOffset(text, vanillaFont);
      if (vanillaFont) {
         int vanillaOffset = (int)alignmentOffset;
         GuiDrawUtils.drawText(
            poses, text, vanillaOffset, 0, color.hashCode(), true
         );
      } else {
         FontRenderer.INSTANCE
            .drawWithShadow(poses, text, alignmentOffset, 0.0F, color, Font.DisplayMode.SEE_THROUGH);
//#else
         float alignmentOffset = alignment.getOffset(text, vanillaFont);
         if (vanillaFont) {
            int vanillaOffset = (int)alignmentOffset;
            GuiDrawUtils.drawText(
               poses, text, vanillaOffset, 0, color.hashCode(), true
            );
         } else {
            FontRenderer.INSTANCE
               .drawWithShadow(poses, text, alignmentOffset, 0.0F, color, Font.DisplayMode.SEE_THROUGH);
         }
      } finally {
         poses.popPose();
//#endif
      }
//#if MC_1_21_11
      } finally {
         poses.popPose();
      }
//#else
//#endif
   }
   /**
    * Outline color for a tag. With Smart enabled, a player embedded in blocks
    * the server cannot see him in gets the Phase color, and any entity inside
    * a hole gets the Hole color.
    */
   private Color getSmartOutline(LivingEntity entity) {
      Color outline = this.outlineSetting.getValue();
      if (!this.smartSetting.getValue()) {
         return outline;
      }
      if (entity instanceof Player player
         && !player.isFallFlying()
         && WallsVelocityHandler.hasCollisionAtHeight(player, player.getY() + 0.1D)) {
         return this.phaseSetting.getValue();
      }
      HoleManager holes = ClientContext.holeManager;
      if (holes != null && holes.intersectsHole(entity.blockPosition())) {
         return this.holeSetting.getValue();
      }
      return outline;
   }

   private void renderTag(PoseStack poses, LivingEntity entity) {
      this.hasDurabilityText = this.hasEquipmentItem = false;
      AnimationsModule animationsSnapshot = animationsModule;
      boolean animated = animationsSnapshot.isPlayerScalingEnabled()
         && entity != ClientAccess.mc().player;
      float entityHeight = entity.getBbHeight();
      float modelHeightScale;
      if (animated) {
         modelHeightScale = animationsModule.playerScaleSetting.getValue();
      } else {
         modelHeightScale = 1.0F;
      }

      float scaledEntityHeight = entityHeight * modelHeightScale;
      float anchorHeight = scaledEntityHeight + 0.5F;
      float configuredTagScale = this.scaleSetting.getValue();
      Vec3 cameraPosition = (ClientAccess.mc().gameRenderer.getMainCamera()).position();
      float renderPartialTick = RenderUtils.getPartialTick();
      Vec3 interpolatedPosition = entity.getPosition(renderPartialTick);
      double scaleAsDouble = configuredTagScale;
      float tagScale = (float)MathUtils.getDistanceScale(
         cameraPosition, interpolatedPosition, scaleAsDouble
      );
      float fadeOpacity = this.computeFadeOpacity(cameraPosition, interpolatedPosition);
      if (fadeOpacity <= 0.01F) {
         return;
      }
      poses.pushPose();
//#if MC_1_21_11
      try {
         float scaleAboveOrigin = tagScale - 1.0F;
         float scaleHeightOffset = scaleAboveOrigin * 0.25F;
         float tagAnchorY = anchorHeight + scaleHeightOffset;
         poses.translate(0.0F, tagAnchorY, 0.0F);
      Camera dispatcherCamera = ClientAccess.mc().getEntityRenderDispatcher().camera;
      poses.mulPose(dispatcherCamera.rotation());
      float poseScaleX = tagScale * 0.025F;
      float negativeScaleY = -tagScale;
      float poseScaleY = negativeScaleY * 0.025F;
      float negativeScaleZ = -tagScale;
      float poseScaleZ = negativeScaleZ * 0.025F;
      poses.scale(poseScaleX, poseScaleY, poseScaleZ);
      Component label = this.buildTagText(entity);
      String plainLabel = label.getString();
      float textX = -FontRenderer.INSTANCE.getWidth(plainLabel);
      textX *= 0.5F;
//#else
      try {
         float scaleAboveOrigin = tagScale - 1.0F;
         float scaleHeightOffset = scaleAboveOrigin * 0.25F;
         float tagAnchorY = anchorHeight + scaleHeightOffset;
         poses.translate(0.0F, tagAnchorY, 0.0F);
         Camera dispatcherCamera = ClientAccess.mc().getEntityRenderDispatcher().camera;
         poses.mulPose(dispatcherCamera.rotation());
         float poseScaleX = tagScale * 0.025F;
         float negativeScaleY = -tagScale;
         float poseScaleY = negativeScaleY * 0.025F;
         float negativeScaleZ = -tagScale;
         float poseScaleZ = negativeScaleZ * 0.025F;
         poses.scale(poseScaleX, poseScaleY, poseScaleZ);
         Component label = this.buildTagText(entity);
         String plainLabel = label.getString();
         float textX = -FontRenderer.INSTANCE.getWidth(plainLabel);
         textX *= 0.5F;
//#endif

//#if MC_1_21_11
      Color outline = ColorUtils.multiplyAlpha(this.getSmartOutline(entity), fadeOpacity);
      float fillLeft = textX - 1.0F;
      float textFillWidth = textX * -1.0F;
      float fillWidth = textFillWidth + 1.0F;
      float fillFontHeight = (float)FontRenderer.INSTANCE.getHeight();
      float fillHeight = fillFontHeight + 1.0F;
      Setting<Color> fillOption = this.fillSetting;
      GuiDrawUtils.fillRect(
         poses, fillLeft, -1.0F, fillWidth, fillHeight,
         ColorUtils.multiplyAlpha(fillOption.getValue(), fadeOpacity)
      );
      float outlineLeft = textX - 2.5F + 1.5F;
      float textOutlineWidth = textX * -1.0F;
      float outlineWidth = textOutlineWidth + 1.0F;
      float outlineFontHeight = (float)FontRenderer.INSTANCE.getHeight();
      GuiDrawUtils.drawLineRect(
         poses, outlineLeft, -1.0F, outlineWidth, outlineFontHeight + 1.0F, outline
      );
//#else
         Color outline = ColorUtils.multiplyAlpha(this.getSmartOutline(entity), fadeOpacity);
         float fillLeft = textX - 1.0F;
         float textFillWidth = textX * -1.0F;
         float fillWidth = textFillWidth + 1.0F;
         float fillFontHeight = (float)FontRenderer.INSTANCE.getHeight();
         float fillHeight = fillFontHeight + 1.0F;
         Setting<Color> fillOption = this.fillSetting;
         GuiDrawUtils.fillRect(
            poses, fillLeft, -1.0F, fillWidth, fillHeight,
            ColorUtils.multiplyAlpha(fillOption.getValue(), fadeOpacity)
         );
         float outlineLeft = textX - 2.5F + 1.5F;
         float textOutlineWidth = textX * -1.0F;
         float outlineWidth = textOutlineWidth + 1.0F;
         float outlineFontHeight = (float)FontRenderer.INSTANCE.getHeight();
         GuiDrawUtils.drawLineRect(
            poses, outlineLeft, -1.0F, outlineWidth, outlineFontHeight + 1.0F, outline
         );
//#endif

//#if MC_1_21_11
      Color textColor = this.textSetting.getValue();
      if (entity.isShiftKeyDown()) {
         textColor = this.sneakSetting.getValue();
      }
      if (entity.isInvisible()) {
         Color invisibleColor = this.invisiblesSetting.getValue();
         textColor = invisibleColor.getAlpha() > 0 ? invisibleColor : this.textSetting.getValue();
      }
      SocialRegistry friendCheckManager = ClientContext.socialRegistry;
      if (friendCheckManager.isFriendEntity(entity)) {
         Setting<Boolean> friendOption = this.friendSetting;
         if (friendOption.getValue()) {
            SocialRegistry friendColorManager = ClientContext.socialRegistry;
            textColor = friendColorManager.getFriendColor();
//#else
         Color textColor = this.textSetting.getValue();
         if (entity.isShiftKeyDown()) {
            textColor = this.sneakSetting.getValue();
         }
         if (entity.isInvisible()) {
            Color invisibleColor = this.invisiblesSetting.getValue();
            textColor = invisibleColor.getAlpha() > 0 ? invisibleColor : this.textSetting.getValue();
         }
         SocialRegistry friendCheckManager = ClientContext.socialRegistry;
         if (friendCheckManager.isFriendEntity(entity)) {
            Setting<Boolean> friendOption = this.friendSetting;
            if (friendOption.getValue()) {
               SocialRegistry friendColorManager = ClientContext.socialRegistry;
               textColor = friendColorManager.getFriendColor();
            }
//#endif
         }
//#if MC_1_21_11
      }
      SocialRegistry enemyCheckManager = ClientContext.socialRegistry;
      if (enemyCheckManager.isEnemyEntity(entity)) {
         Setting<Boolean> enemyOption = this.enemySetting;
         if (enemyOption.getValue()) {
            SocialRegistry enemyColorManager = ClientContext.socialRegistry;
            textColor = enemyColorManager.getEnemyColor();
//#else
         SocialRegistry enemyCheckManager = ClientContext.socialRegistry;
         if (enemyCheckManager.isEnemyEntity(entity)) {
            Setting<Boolean> enemyOption = this.enemySetting;
            if (enemyOption.getValue()) {
               SocialRegistry enemyColorManager = ClientContext.socialRegistry;
               textColor = enemyColorManager.getEnemyColor();
            }
//#endif
         }
//#if MC_1_21_11
      }
//#else
//#endif

//#if MC_1_21_11
         FontRenderer.INSTANCE
            .drawWithShadow(poses, label, textX, 1.0F,
               ColorUtils.multiplyAlpha(textColor, fadeOpacity), Font.DisplayMode.SEE_THROUGH);
      if (entity instanceof Player equipmentPlayer) {
         this.collectEquipment(equipmentPlayer);
         this.renderEquipment(poses, equipmentPlayer);
//#else
            FontRenderer.INSTANCE
               .drawWithShadow(poses, label, textX, 1.0F,
               ColorUtils.multiplyAlpha(textColor, fadeOpacity), Font.DisplayMode.SEE_THROUGH);
         if (entity instanceof Player equipmentPlayer) {
            this.collectEquipment(equipmentPlayer);
            this.renderEquipment(poses, equipmentPlayer);
         }
      } finally {
         poses.popPose();
//#endif
      }
//#if MC_1_21_11
      } finally {
         poses.popPose();
      }
//#else
//#endif
   }
   public static int getTotemPopColor(int pops) {
      float fraction = Mth.clamp(pops / 10.0F, 0.0F, 1.0F);
      return ColorUtils.blend(Color.yellow, Color.red, fraction).getRGB();
   }
   private boolean isBot(Player player) {
      if (player instanceof FakeplayerCommand.SimulatedPlayer) {
         return false;
      }
      ClientPacketListener connectionSnapshot = ClientAccess.mc().player.connection;
      GameProfile profile = player.getGameProfile();
      UUID uuid = profile.id();
      PlayerInfo playerInfo = connectionSnapshot.getPlayerInfo(uuid);
      ClientPacketListener onlineConnection = ClientAccess.mc().player.connection;
      if (playerInfo == null || !onlineConnection.getOnlinePlayers().contains(playerInfo)) {
         return true;
      }
      return playerInfo.getProfile() == null && player.hasCustomName();
   }
   private boolean shouldRenderEntity(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      }
      if (entity instanceof Player player) {
         if (player == ClientAccess.mc().player) {
            if (!this.shouldRenderSelf()) {
               return false;
            }
         }
         if (player.isDeadOrDying()) {
            Setting<Boolean> deadOption = this.deadSetting;
            if (!(deadOption.getValue())) {
               return false;
            }
         }
         Setting<Boolean> botsOption = this.botsSetting;
         if (!(botsOption.getValue())) {
            if (this.isBot(player)) {
               return false;
            }
         }
         return this.playersSetting.getValue();
      } else {
         if (entity instanceof AgeableMob || entity instanceof AbstractFish || entity instanceof Squid) {
            Setting<Boolean> animalsOption = this.animalsSetting;
            if (animalsOption.getValue()) {
               return true;
            }
         }
         if (entity instanceof Enemy) {
            Setting<Boolean> hostilesOption = this.hostilesSetting;
            if (hostilesOption.getValue()) {
               return true;
            }
         }
         if (entity instanceof NeutralMob) {
            Setting<Boolean> neutralsOption = this.neutralsSetting;
            if (neutralsOption.getValue()) {
               return true;
            }
         }
         return false;
      }
   }
   public static void bindReferencedModules(ModuleRegistry modules) {
      animationsModule = (AnimationsModule)modules.getModule(
         AnimationsModule.class
      );
      freecamModule = (FreecamModule)modules.getModule(
         FreecamModule.class
      );
      fontsModule = (FontsModule)modules.getModule(
         FontsModule.class
      );
      shader = (ShaderModule)modules.getModule(ShaderModule.class);
      colorsModule = (ColorsModule)modules.getModule(
         ColorsModule.class
      );
   }
//#if MC_1_21_11
   @Override
   public void onDisable() {
      this.visibleEntities.clear();
      this.equipmentItems.clear();
   }

//#else
   @Override
   public void onDisable() {
      this.visibleEntities.clear();
      this.equipmentItems.clear();
   }

//#endif
   public NameTagsModule() {
      super("NameTags", "Draws advanced nametags for living entities.", ModuleCategory.RENDER, new String[0]);
      this.rangeSetting = this.add(new NumberSetting<>("Range", 60, 1, 300).withUnit("m"));
      this.fadeSetting = this.add(new BooleanSetting("Fade", false));
      this.scaleSetting = this.add(new NumberSetting<>("Scale", 1.2F, 0.1F, 3.0F));
      this.infoSetting = this.add(new BooleanSetting("Info", true).markAsGroup());
      this.nameSetting = this.add(new BooleanSetting("Name", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.pingSetting = this.add(new BooleanSetting("Ping", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).markVisibilityDependency());
      this.colorSetting = this.add(new BooleanSetting("Color", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).dependsOn(this.pingSetting));
      this.healthSetting = this.add(new BooleanSetting("Health", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }).markVisibilityDependency());
      this.decimalsSetting = this.add(new BooleanSetting("Decimals", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded() && this.healthSetting.isExpanded();
      }));
      this.gamemodeSetting = this.add(new BooleanSetting("Gamemode", true, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.totemPopsSetting = this.add(new BooleanSetting("TotemPops", false, ignored -> {
         Setting<Boolean> option = this.infoSetting;
         return option.isExpanded();
      }));
      this.itemSetting = this.add(new BooleanSetting("Item", false).markAsGroup());
      this.armorSetting = this.add(new BooleanSetting("Armor", true).markVisibilityDependency().dependsOn(this.itemSetting));
      this.durabilitySetting = this.add(new EnumSetting<>("Durability", NameTagsModule.DurabilityChoice.SHOW).dependsOn(this.itemSetting, this.armorSetting));
      this.itemsSetting = this.add(new BooleanSetting("Items", true).dependsOn(this.itemSetting));
      this.showEatingSetting = this.add(new BooleanSetting("ShowEating", false).dependsOn(this.itemSetting, this.itemsSetting));
      this.enchantsSetting = this.add(new BooleanSetting("Enchants", true).dependsOn(this.itemSetting));
      this.hideMaxSetting = this.add(new BooleanSetting("HideMax", false).dependsOn(this.itemSetting, this.enchantsSetting));
      this.itemNameSetting = this.add(new BooleanSetting("Name", true).dependsOn(this.itemSetting));
      this.amountSetting = this.add(new BooleanSetting("Amount", true).dependsOn(this.itemSetting));
      this.targetsSetting = this.add(new BooleanSetting("Targets", true).markAsGroup());
      this.playersSetting = this.add(new BooleanSetting("Players", true).markVisibilityDependency().dependsOn(this.targetsSetting));
      this.deadSetting = this.add(new BooleanSetting("Dead", true).dependsOn(this.playersSetting, this.targetsSetting));
      this.selfSetting = this.add(new BooleanSetting("Self", false).dependsOn(this.playersSetting, this.targetsSetting));
      this.botsSetting = this.add(new BooleanSetting("Bots", true).dependsOn(this.playersSetting, this.targetsSetting));
      this.animalsSetting = this.add(new BooleanSetting("Animals", false).dependsOn(this.targetsSetting));
      this.hostilesSetting = this.add(new BooleanSetting("Hostiles", false).dependsOn(this.targetsSetting));
      this.neutralsSetting = this.add(new BooleanSetting("Neutrals", false).dependsOn(this.targetsSetting));
      this.colorsSetting = this.add(new BooleanSetting("Colors", true).markAsGroup());
      this.friendSetting = this.add(new BooleanSetting("Friend", true).dependsOn(this.colorsSetting));
      this.enemySetting = this.add(new BooleanSetting("Enemy", true).dependsOn(this.colorsSetting));
      Predicate<Object> fillVisibility = ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      };
      this.fillSetting = this.add(new ColorSetting("Fill", new Color(657930, true), fillVisibility));
      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(12425727, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.smartSetting = this.add(new BooleanSetting("Smart", false).dependsOn(this.colorsSetting));
      Predicate<Object> smartColorVisibility = ignored -> this.smartSetting.getValue();
      this.phaseSetting = this.add(new ColorSetting("Phase", new Color(-65536, true), smartColorVisibility));
      this.holeSetting = this.add(new ColorSetting("Hole", new Color(-16711936, true), smartColorVisibility));
      this.textSetting = this.add(new ColorSetting("Text", new Color(-1, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.invisiblesSetting = this.add(new ColorSetting("Invisibles", new Color(-65536, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.sneakSetting = this.add(new ColorSetting("Sneak", new Color(-28416, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.eatingSetting = this.add(new ColorSetting("Eating", new Color(-16711936, true), ignored -> {
         Setting<Boolean> option = this.colorsSetting;
         return option.isExpanded();
      }));
      this.overlayMesh = MeshBuffer.create()
         .setFormat(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      this.itemOverlayColor = new Color(153,69,58);
      this.visibleEntities = new ObjectArrayList<>();
      this.equipmentItems = new ObjectArrayList<>(6);
      this.entityRefreshTimer = new ElapsedTimer();
      Setting<Boolean> identitySetting = this.itemNameSetting;
      identitySetting.setConfigName("ItemName");
      identitySetting = this.amountSetting;
      identitySetting.setConfigName("ItemAmount");
      identitySetting = this.colorSetting;
      identitySetting.setConfigName("PingColor");
   }
   public enum DurabilityChoice implements NamedEntry {
      SHOW("Show"),
      ONLY("Only"),
      HIDE("Hide");
      private final String displayName;
      @Override
      public String getName() {
         return this.displayName;
      }
      DurabilityChoice(String displayName) {
         this.displayName = displayName;
      }
   }
   enum TextAlignment {
      CENTER, LEFT, RIGHT;

      public float getOffset(String text, boolean vanillaFont) {
         float width;
         if (vanillaFont) {
            Font font = ClientAccess.mc().font;
            width = font.width(text);
         } else {
            width = FontRenderer.INSTANCE.getWidth(text);
         }
         return switch (this) {
            case CENTER -> -width * 0.5F;
            case LEFT -> 0.0F;
            case RIGHT -> -width;
         };
      }
   }

}
//#endif
