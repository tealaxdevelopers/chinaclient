package dev.tealaxdev.china.client.modules.hud;

import java.util.Set;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.render.RenderTargetUtils;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.render.PostProcessShaderPass;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.RegistrySetSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.options.ListFilterMode;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class InventoryModule extends HudWidgetModule {
   private final Setting<ListFilterMode> selectionSetting;
   private final Setting<Set<Item>> itemsSetting;
   private final Setting<Boolean> hideEmptySetting;
   private final Setting<Integer> rowsSetting;
   private final Setting<Color> backgroundSetting;
   private final Setting<Color> outlineSetting;
   private boolean lastStackWasBlockItem;
   private final FloatAnimation visibilityAnimation;

   private Collection getDisplayedStacks() {
      Setting<ListFilterMode> selectionOption = this.selectionSetting;
      Collection stacks;
      if (selectionOption.getValue() == ListFilterMode.ANY) {

         stacks = this.getSlotStacks();
      } else {

         stacks = this.getSelectedItemTotals();
      }

      return stacks;
   }

   private Collection getSlotStacks() {
      ArrayList stacks = new ArrayList();
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return stacks;
      }
      Inventory inventory = player.getInventory();
      NonNullList inventorySlots = inventory.getNonEquipmentItems();
      int index = 0;

      while (true) {
         int slotCount = inventorySlots.size();

         if (index >= slotCount - 9) {
            return stacks;
         }

         int slotIndex = index + 9;
         stacks.add((ItemStack)inventorySlots.get(slotIndex));
         index++;
      }
   }

   private Collection getSelectedItemTotals() {
      HashMap itemStacks = new HashMap();
      LocalPlayer player = ClientAccess.mc().player;
      if (player == null) {
         return new ArrayList<>();
      }
      Iterator stacks = player.getInventory().iterator();

      while (stacks.hasNext()) {
         ItemStack stack = (ItemStack)stacks.next();
         if (!stack.isEmpty()) {
            Setting<ListFilterMode> selectionOption = this.selectionSetting;
            ListFilterMode selectionMode = selectionOption.getValue();
            Setting<Set<Item>> itemsOption = this.itemsSetting;
            if (ListFilterMode.matches(selectionMode, stack.getItem(), itemsOption)) {
               // Potions and tipped arrows share one item but differ by
               // components; keying them by item alone merged every variant
               // into the first one and rendered the wrong icon/color.
               Object key = usesVariantKey(stack) ? stack.copyWithCount(1) : stack.getItem();
               ItemStack total = (ItemStack)itemStacks.get(key);
               if (total == null) {
                  itemStacks.put(key, stack.copyWithCount(stack.getCount()));
               } else {
                  total.setCount(total.getCount() + stack.getCount());
               }
            }
         }
      }

      return itemStacks.values().stream().sorted(Comparator.comparing((Function<ItemStack, String>)stack -> {
         return stack.getItem().getDescriptionId();
      })).toList();
   }

   private static boolean usesVariantKey(ItemStack stack) {
      Item item = stack.getItem();
      return item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION
         || item == Items.TIPPED_ARROW;
   }

   private String formatStackCount(ItemStack stack) {
      int thresholdCount = stack.getCount();

      if (thresholdCount > (int)(9999L)) {
         return ">10k";
      } else {
         thresholdCount = stack.getCount();

         if (thresholdCount > 999) {

            Object[] formatArguments = new Object[1];
            float countAsFloat = stack.getCount();

            float countInThousands = countAsFloat / 1000.0F;
            formatArguments[0] = countInThousands;
            // Locale.ROOT: a comma decimal separator (tr_TR) rendered "1,5k".
            String countFormat = "%.1fk";
            return String.format(Locale.ROOT, countFormat, formatArguments);
         } else {
            int count = stack.getCount();
            return String.valueOf(count);
         }
      }
   }

   private boolean isEmpty() {

      Iterator stacks = this.getDisplayedStacks().iterator();

      while (stacks.hasNext()) {
         ItemStack stack = (ItemStack)stacks.next();
         if (!stack.isEmpty()) {
            Setting<ListFilterMode> selectionOption = this.selectionSetting;
            ListFilterMode selectionMode = selectionOption.getValue();
            Item item = stack.getItem();
            Setting<Set<Item>> itemsOption = this.itemsSetting;
            if (ListFilterMode.matches(selectionMode, item, itemsOption)) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public float[] calculateDimensions() {
      Setting<ListFilterMode> sizeSelectionOption = this.selectionSetting;
      float selectedSlotSize;
      if (sizeSelectionOption.getValue() == ListFilterMode.ANY) {

         selectedSlotSize = 18.0F;
      } else {

         selectedSlotSize = 20.0F;
      }

      float slotSize = selectedSlotSize;
      Setting<ListFilterMode> layoutSelectionOption = this.selectionSetting;
      if (layoutSelectionOption.getValue() != ListFilterMode.ANY) {
         Setting<Integer> rowsOption = this.rowsSetting;
         Integer configuredColumns = rowsOption.getValue();
         int maximumColumns = configuredColumns;

         int stackCount = this.getDisplayedStacks().size();

         byte minimumColumns = 1;
         float columnCount = Mth.clamp(stackCount, minimumColumns, maximumColumns);

         double fractionalRows = (float)stackCount / maximumColumns;
         double roundedRows = Math.ceil(fractionalRows);

         float rowCount = (float)Math.max(roundedRows, 1.0D);

         int dimensionCount = 2;
         float[] selectedDimensions = new float[dimensionCount];
         selectedDimensions[0] = slotSize * columnCount;
         selectedDimensions[1] = slotSize * rowCount;
         return selectedDimensions;
      } else {

         int dimensionCount = 2;
         float[] slotDimensions = new float[dimensionCount];
         slotDimensions[0] = slotSize * 9.0F;

         slotDimensions[1] = slotSize * 3.0F;
         return slotDimensions;
      }
   }

   @Override
   public void renderContent(PoseStack poses) {
      Setting<ListFilterMode> strideSelectionOption = this.selectionSetting;
      int slotStride;
      if (strideSelectionOption.getValue() == ListFilterMode.ANY) {

         slotStride = 18;
      } else {
         slotStride = 20;
      }
      Setting<ListFilterMode> paddingSelectionOption = this.selectionSetting;
      float selectedPadding;
      if (paddingSelectionOption.getValue() == ListFilterMode.ANY) {

         selectedPadding = 0.5F;
      } else {
         selectedPadding = 1.5F;
      }
      float contentPadding = selectedPadding;
      Setting<Integer> rowsOption = this.rowsSetting;
      Integer configuredColumns = rowsOption.getValue();
      int columns = configuredColumns;
      Setting<ListFilterMode> layoutSelectionOption = this.selectionSetting;
      if (layoutSelectionOption.getValue() == ListFilterMode.ANY) {

         columns = 9;
      }
      FloatAnimation animationForTarget = this.visibilityAnimation;

      boolean hasItems = !this.isEmpty();
      animationForTarget.setTarget(hasItems, 200L);
      FloatAnimation animationForOpacity = this.visibilityAnimation;

      float opacity = animationForOpacity.getValue();
      Setting<Boolean> hideEmptyOption = this.hideEmptySetting;
      Boolean hideEmpty = hideEmptyOption.getValue();
      if (!hideEmpty) {

         opacity = 1.0F;
      }

      Setting<Color> backgroundOption = this.backgroundSetting;
      Color background = backgroundOption.getValue();
      Setting<Color> backgroundAlphaOption = this.backgroundSetting;
      Color backgroundForAlpha = backgroundAlphaOption.getValue();
      float backgroundAlpha = backgroundForAlpha.getAlpha();

      Color backgroundColor = ColorUtils.withAlpha(
         background, backgroundAlpha / 255.0F * opacity
      );
      Setting<Color> outlineOption = this.outlineSetting;
      Color outline = outlineOption.getValue();
      Setting<Color> outlineAlphaOption = this.outlineSetting;
      Color outlineForAlpha = outlineAlphaOption.getValue();
      float outlineAlpha = outlineForAlpha.getAlpha();

      Color outlineColor = ColorUtils.withAlpha(
         outline, outlineAlpha / 255.0F * opacity
      );
      float[] dimensions = this.calculateDimensions();
      if (dimensions == null || dimensions.length < 2 || dimensions[0] <= 0.0F || dimensions[1] <= 0.0F) {
         return;
      }
      GuiDrawUtils.fillRect(
         poses, 0.0F, 0.0F, dimensions[0], dimensions[1], backgroundColor
      );

      float outlineX = -1.0F;

      GuiDrawUtils.drawRectOutline(
         poses, outlineX, -1.0F, dimensions[0], dimensions[1], outlineColor
      );
      GuiDrawUtils.flush();
      var postTarget = PostProcessShaderPass.POST_TARGET;
      if (postTarget == null || postTarget.width <= 0 || postTarget.height <= 0) {
         return;
      }
      RenderUtils.clearColor(
         PostProcessShaderPass.POST_TARGET, Color.black
      );
      RenderUtils.clearDepth(
         PostProcessShaderPass.POST_TARGET
      );
      try {
         RenderTargetUtils.overrideRenderTargets(
            PostProcessShaderPass.POST_TARGET
         );
         poses.pushPose();
         try {
            float contentDepth = 0.0F;
            poses.translate(contentPadding, contentPadding, contentDepth);
            int displayIndex = 0;

            for (Iterator stacks = this.getDisplayedStacks().iterator();
               stacks.hasNext();
               displayIndex++
            ) {
               ItemStack stack = (ItemStack)stacks.next();
               int x = displayIndex % columns * slotStride;
               int y = displayIndex / columns * slotStride;

               String countText = this.formatStackCount(stack);
               this.renderStack(poses, stack, countText, x, y);
            }
         } finally {
            poses.popPose();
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

   private void renderStack(
      PoseStack poses, ItemStack stack, String countText, int x, int y
   ) {
      boolean blockItem = stack.getItem() instanceof BlockItem;
      if (blockItem != this.lastStackWasBlockItem) {
         RenderUtils.INSTANCE
            .flushEntities();
      }

      this.lastStackWasBlockItem = blockItem;
      poses.pushPose();
      GuiDrawUtils.drawItem(poses, stack, x, y, 0.0F, false);
      Setting<ListFilterMode> selectionOption = this.selectionSetting;
      if (selectionOption.getValue() == ListFilterMode.ANY) {
         GuiDrawUtils.drawDurabilityBar(poses, stack, x, y);
      }
      if (stack.getCount() > 1) {
         FontRenderer textRenderer = FontRenderer.INSTANCE;

         float countX = x + 17
            - FontRenderer.INSTANCE
               .getWidth(countText);

         textRenderer.drawWithShadow(
            poses, countText, countX, y + 9, Color.white
         );
      }

      GuiDrawUtils.drawItemCooldown(poses, stack, x, y);
      poses.popPose();
   }

   public InventoryModule() {
      super("Inventory", new String[0]);

      this.selectionSetting = this.add(new EnumSetting<>("Selection", ListFilterMode.ANY));

      this.itemsSetting = this.add(new RegistrySetSetting<>("Items", BuiltInRegistries.ITEM));

      this.hideEmptySetting = this.add(new BooleanSetting("HideEmpty", true));

      this.rowsSetting = this.add(new NumberSetting<>(
         "Rows", 9, 1,
         9
      ));

      this.backgroundSetting = this.add(new ColorSetting("Background", new Color(
         10,
         10,
         10,
         50
      )));

      this.outlineSetting = this.add(new ColorSetting("Outline", new Color(
         10,
         10,
         10,
         100
      )));
      this.visibilityAnimation = new FloatAnimation();
      Setting<?> settingForVisibility = this.itemsSetting;
      Predicate showForFilteredSelection = setting -> {
         Setting<ListFilterMode> selectionForVisibility = this.selectionSetting;
         return selectionForVisibility.getValue() != ListFilterMode.ANY;
      };

      settingForVisibility.addVisibilityPredicate(showForFilteredSelection);
      settingForVisibility = this.rowsSetting;
      showForFilteredSelection = setting -> {
         Setting<ListFilterMode> selectionForVisibility = this.selectionSetting;
         return selectionForVisibility.getValue() != ListFilterMode.ANY;
      };

      settingForVisibility.addVisibilityPredicate(showForFilteredSelection);
      ResizableHudWidgetRenderer widget = new ResizableHudWidgetRenderer(this);
      widget.enableResizing(this);
      this.setRenderer(widget);
   }

}
