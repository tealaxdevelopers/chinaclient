package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.utils.math.MathConstants;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
//#if MC_1_21_11
//#else
import dev.tealaxdev.china.client.render.GuiDeferredDraws;
//#endif
import dev.tealaxdev.china.client.utils.combat.DamageUtils;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.PostProcessShaderPass;
import dev.tealaxdev.china.client.utils.inventory.EquipmentUtils;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.modules.client.ColorsModule;
import dev.tealaxdev.china.client.modules.client.FontsModule;
import dev.tealaxdev.china.client.modules.client.HUDModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ColorsSchemeChoice;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
//#else
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
//#endif
import java.awt.Color;
import java.util.List;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ArmorModule extends HudWidgetModule {
//#if MC_1_21_11
   private static final HUDModule hudModule;
//#else
   private static HUDModule hudModule;
//#endif
   private static ColorsModule colorsModule;
//#if MC_1_21_11
//#else
   private static HUDModule getHud() {
      if (hudModule == null) hudModule = ClientContext.getModule(HUDModule.class);
      return hudModule;
   }
   private static ColorsModule getColors() {
      if (colorsModule == null) colorsModule = ClientContext.getModule(ColorsModule.class);
      return colorsModule;
   }
//#endif
   private final Setting<Boolean> barSetting;
   private final Setting<Boolean> durabilitySetting;
   private final Setting<Boolean> percentageSetting;
   private final Setting<Boolean> barColorSetting;
   private final Setting<Boolean> animationSetting;
   private final FloatAnimation[] durabilityAnimations = {
      new FloatAnimation(), new FloatAnimation(), new FloatAnimation(), new FloatAnimation()
   };
   private final boolean[] durabilityInitialized = new boolean[4];

//#if MC_1_21_11
   static {
      hudModule = ClientContext.getModule(HUDModule.class);
      colorsModule = ClientContext.getModule(ColorsModule.class);
   }

//#else
//#endif
   private int getArmorBottomOffset() {
      int bottomOffset;
      offsetSelection: {
         airBarCheck: {
            LocalPlayer playerForSubmersion = ClientAccess.mc().player;
            if (!playerForSubmersion.isUnderWater()) {
               int currentAir = ClientAccess.mc().player.getAirSupply();
               LocalPlayer playerForMaximumAir = ClientAccess.mc().player;
               if (currentAir == playerForMaximumAir.getMaxAirSupply()) {
                  break airBarCheck;
               }
            }

            LocalPlayer playerForUnderwaterCreative = ClientAccess.mc().player;
            if (!playerForUnderwaterCreative.isCreative()) {

//#if MC_1_21_11
               bottomOffset = 65;
//#else
               bottomOffset = 68;
//#endif
               break offsetSelection;
            }
         }

         LocalPlayer playerForPassenger = ClientAccess.mc().player;
         if (playerForPassenger.isPassenger()) {
            LocalPlayer playerForVehicle = ClientAccess.mc().player;
            if (playerForVehicle.getVehicle() instanceof LivingEntity mount) {
               double mountOffsetBase = MathConstants.FORTY_FIVE_DEGREES;
               float adjustedMaximumHealth = mount.getMaxHealth();

               adjustedMaximumHealth -= 1.0F;

               double healthRows = adjustedMaximumHealth / 20.0F;
               double mountHealthRows = Math.ceil(healthRows);

//#if MC_1_21_11
               bottomOffset = (int)(mountOffsetBase + mountHealthRows * 10.0D);
//#else
               bottomOffset = (int)(mountOffsetBase + mountHealthRows * 10.0D) + 3;
//#endif
               break offsetSelection;
            }
         }

         LocalPlayer playerForCreativeOffset = ClientAccess.mc().player;
         int creativeOffset;
         if (playerForCreativeOffset.isCreative()) {

            creativeOffset = 17;
         } else {
            creativeOffset = 0;
         }

//#if MC_1_21_11
         bottomOffset = 55 - creativeOffset;
//#else
         bottomOffset = 58 - creativeOffset;
//#endif
      }

      return bottomOffset;
   }

   @Override
   public float[] calculateDimensions() {
      float[] dimensions = new float[2];
      dimensions[0] = 0.0F;
      dimensions[1] = 0.0F;
      return dimensions;
   }

   @EventHandler(priority = 1)
   private void onHudRender(HudRenderEvent event) {
      if (ClientAccess.mc().player == null) {
         java.util.Arrays.fill(this.durabilityInitialized, false);
         return;
      }
//#if MC_1_21_11
      HUDModule hudForEnabledCheck = hudModule;
      if ((hudForEnabledCheck != null && hudForEnabledCheck.isToggled()) || this.isInHudEditor()) {
         GuiGraphics graphicsForWidth = event.getGuiGraphics();
//#else
      HUDModule hudForEnabledCheck = getHud();
      if ((hudForEnabledCheck != null && hudForEnabledCheck.isToggled()) || this.isInHudEditor()) {
         GuiGraphicsExtractor graphicsForWidth = event.getGuiGraphics();
//#endif
         int screenWidth = graphicsForWidth.guiWidth();
//#if MC_1_21_11
         GuiGraphics graphicsForHeight = event.getGuiGraphics();
//#else
         GuiGraphicsExtractor graphicsForHeight = event.getGuiGraphics();
//#endif
         int screenHeight = graphicsForHeight.guiHeight();
         if (screenWidth <= 0 || screenHeight <= 0) {
            return;
         }
         var postTarget = PostProcessShaderPass.POST_TARGET;
         if (postTarget == null || postTarget.width <= 0 || postTarget.height <= 0) {
            return;
         }

         int xOffset = 15;
         RenderUtils.clearColor(
            PostProcessShaderPass.POST_TARGET
         );
         RenderUtils.clearDepth(
            PostProcessShaderPass.POST_TARGET
         );
         try {
           RenderTargetUtils.overrideRenderTargets(
            PostProcessShaderPass.POST_TARGET
         );
         LocalPlayer playerForArmor = ClientAccess.mc().player;
         List<ItemStack> armorStacks = EquipmentUtils.getArmorStacks(playerForArmor);

         for (int armorIndex = 3; armorIndex >= 0; armorIndex--) {
            ItemStack stack = armorStacks.get(armorIndex);
            if (!stack.isEmpty()) {

               int bottomOffset = this.getArmorBottomOffset();
               PoseStack itemPoses = event.getPoseStack();

               int itemXPosition = screenWidth / 2 + xOffset;
               int itemY = screenHeight - bottomOffset;
               int itemX = itemXPosition;
               this.renderArmorItem(itemPoses, stack, itemX, itemY);
               if (stack.isDamageableItem()) {
                  Setting<Boolean> durabilityOption = this.durabilitySetting;
                  Boolean showDurability = durabilityOption.getValue();
                  if (showDurability) {

                     Object[] durabilityFormatArguments = new Object[2];
                     int durabilityPercent = DamageUtils.getDurabilityPercent(stack);
                     durabilityFormatArguments[0] = this.getDisplayedDurability(armorIndex, durabilityPercent);
                     durabilityFormatArguments[1] = "%";
                     String durabilityFormat = "%d%s";
                     String durabilityText = String.format(durabilityFormat, durabilityFormatArguments);
                     FontsModule fontsForEnabledCheck = FontsModule.INSTANCE;
                     float percentageTextScale;
                     if (fontsForEnabledCheck.isToggled()) {

                        percentageTextScale = 0.7F;
                     } else {

                        percentageTextScale = 0.65F;
                     }

                     float textScale = percentageTextScale;
                     Setting<Boolean> percentageOptionForText = this.percentageSetting;
                     Boolean showPercentageForText = percentageOptionForText.getValue();
                     if (!showPercentageForText) {
                        int substringEnd = durabilityText.length() - 1;
                        byte substringStart = 0;
                        String textForSubstring = durabilityText;
                        durabilityText = textForSubstring.substring(substringStart, substringEnd);

                        textScale = 1.0F;
                     }

//#if MC_1_21_11
                     Setting<ColorsSchemeChoice> colorSchemeOption = colorsModule != null ? colorsModule.schemeSetting : null;
                     ColorsSchemeChoice colorScheme = colorSchemeOption != null ? colorSchemeOption.getValue() : ColorsSchemeChoice.NORMAL;
//#else
                     ColorsModule colors = getColors();
                     Setting<ColorsSchemeChoice> colorSchemeOption = colors != null ? colors.schemeSetting : null;
                     ColorsSchemeChoice colorScheme = colorSchemeOption != null ? colorSchemeOption.getValue() : ColorsSchemeChoice.NORMAL;
//#endif
                     Color itemBarColor = new Color(stack.getBarColor(), false);
                     Color durabilityColor = colorScheme.transform(itemBarColor);
                     float itemTop = screenHeight - bottomOffset;
//#if MC_1_21_11

                     float textYBeforePercentageOffset = itemTop - 3.8F;
                     Setting<Boolean> percentageOptionForPosition = this.percentageSetting;
                     Boolean showPercentageForPosition = percentageOptionForPosition.getValue();
                     int plainTextYOffset;
                     if (showPercentageForPosition) {
                        plainTextYOffset = 0;
                     } else {

                        plainTextYOffset = 2;
                     }

                     float textY = textYBeforePercentageOffset - plainTextYOffset;
//#else
//#endif
                     FontRenderer textRenderer = FontRenderer.INSTANCE;
//#if MC_1_21_11
//#else
                     // Keep the durability text fully above the armor icon; the old
                     // fixed -3.8/-5.8 offsets let it overlap the icon's top edge.
                     float textY = itemTop - textRenderer.getHeight() * textScale - 1.0F;
//#endif
                     PoseStack textPoses = event.getPoseStack();
                     float screenWidthForText = screenWidth;

                     float centeredItemX = screenWidthForText / 2.0F + xOffset;

//#if MC_1_21_11
                     float textCenterX = centeredItemX + 9.0F;
//#else
//#endif
                     float textWidth = FontRenderer.INSTANCE
                        .getWidth(durabilityText);

//#if MC_1_21_11
                     float textX = textCenterX - textWidth * 0.5F * textScale - textScale;
//#else
                     // 26.1.2: alineacion pedida por el usuario (%/icono/barra
                     // en la misma columna). El baseline centraba con
                     // +9 - textWidth*0.5*scale - scale; el termino -scale
                     // (offset de sombra del font vanilla) desplazaba el
                     // centro a itemX+9-scale, no al centro real del icono
                     // (itemX+8). Centrar exacto sobre la columna del icono
                     // de 16px; la barra durability (x+2..x+15) ya queda
                     // centrada por diseno, asi que los tres elementos
                     // comparten eje vertical.
                     float textX = itemX + 8.0F - textWidth * 0.5F * textScale;
//#endif
                     Setting<Boolean> barColorOption = this.barColorSetting;
                     Boolean useBarColor = barColorOption.getValue();
                     textRenderer.drawWithShadow(
                        textPoses,
                        durabilityText,
                        textX,
                        textY,
                        textScale,
                        useBarColor ? durabilityColor : this.getHudColor(textY)
                     );
                  }
               }

            } else {
               this.durabilityInitialized[armorIndex] = false;
            }
            // Every armor slot keeps its column even when empty: the icons must
            // not slide left when a piece breaks (the durability animations are
            // keyed by slot index and would follow the wrong icon).
            xOffset += 18;
         }

         RenderUtils.INSTANCE
            .flushEntities();
         } finally {
            RenderTargetUtils.restoreRenderTargets();
         }
         RenderUtils.clearDepth(
            PostProcessShaderPass.POST_TARGET
         );
         RenderUtils.blitToMain(
            PostProcessShaderPass.POST_TARGET
         );
      }
   }

   private void renderArmorItem(
      PoseStack poses, ItemStack stack, int x, int y
   ) {
//#if MC_1_21_11
//#else
      // 26.1.2: icono via ruta vanilla GuiItemRenderState (GuiDrawUtils.drawItem:
      // bake en GuiItemAtlas + blit exacto (x, y, x+16, y+16) en el endFrame) y
      // barra via ColoredRectangleRenderState (GuiDrawUtils.drawDurabilityBar):
      // los estratos de GuiRenderState pintan la barra DESPUES del icono.
      // El estado capturado previo (pose translate(x+8,y+8,150)+scale(16,-16)
      // congelada + submit en task del dren) dejaba la tinta del icono corrida
      // ~+4px dentro de la celda y el shade oscuro: la matematica del bake de
      // items cambio en 26.1.2. El historial git conserva ese bloque.
//#endif
      GuiDrawUtils.drawItem(poses, stack, x, y, 0.0F, false);
//#if MC_1_21_11
      Setting<Boolean> barOption = this.barSetting;
      Boolean showBar = barOption.getValue();
      if (showBar) {
         GuiDrawUtils.drawDurabilityBar(poses, stack, x, y);
//#else
      if (this.barSetting.getValue() && stack.isBarVisible()) {
         // Keep the durability bar exactly at the armor icon's bottom edge
         // (no gap, no overlap). The elytra icon is chestplate-shaped, so the
         // vanilla in-icon bar looked embedded inside it.
         GuiDrawUtils.drawDurabilityBar(poses, stack, x, y + 3.0F);
//#endif
      }
   }

   private int getDisplayedDurability(int slot, int percentage) {
      FloatAnimation animation = this.durabilityAnimations[slot];
      if (!this.animationSetting.getValue() || !this.durabilityInitialized[slot]) {
         animation.setValue(percentage);
         this.durabilityInitialized[slot] = true;
         return percentage;
      }
      animation.setTarget(percentage, 150L);
      return Math.round(animation.getValue());
   }

   public ArmorModule() {
      super("Armor", new String[0]);

      this.barSetting = this.add(new BooleanSetting("Bar", true));
      this.durabilitySetting = this.add(new BooleanSetting("Durability", true).markVisibilityDependency());
      this.animationSetting = this.add(new BooleanSetting("Animation", false).dependsOn(this.durabilitySetting));
      this.percentageSetting = this.add(new BooleanSetting("Percentage", true).dependsOn(new Setting<?>[]{this.durabilitySetting}));
      this.barColorSetting = this.add(new BooleanSetting("BarColor", true).dependsOn(new Setting<?>[]{this.durabilitySetting}));
      this.setRenderer(new ResizableHudWidgetRenderer(this) {
         @Override
         public boolean isEnabled() {
            return false;
         }
      });
   }

}

