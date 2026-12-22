package dev.tealaxdev.china.client.utils.inventory;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.misc.ChestSearchBarModule;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.mixin.AbstractContainerScreenAccessor;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.awt.Color;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class ChestSearchController {
   private static final int SLOT_SIZE = 16;
   private static final int DIM_COLOR = 0xAA000000;
   private static final int BACKGROUND_COLOR = 0x4B000000;
   private static final int BORDER_COLOR = 0x71000000;
   private static final int NO_MATCH_TEXT_COLOR = 0xFFFF5555;
   private static final boolean replaymodLoaded;
   public static final ChestSearchController INSTANCE = new ChestSearchController();
   private static ChestSearchBarModule chestSearchBarModule = ClientContext.getModule(ChestSearchBarModule.class);
   public static EditBox searchBox;
   public static String text = "";
   public static int matchedSlotCount = 0;

   static {
      replaymodLoaded = FabricLoader.getInstance().isModLoaded("replaymod");
   }

   public void init() {
      searchBox = null;
      text = "";
      ScreenEvents.AFTER_INIT.register(new SearchScreenInitializer());
   }

   /**
    * Pure contents check: true when the shulker box is full and every contained
    * stack matches the query. Deliberately independent of the HighlightFull
    * visual setting - callers that only want the highlight must gate it
    * themselves, otherwise non-visual consumers (ChestStealer's OnlyFull, trade
    * filters, ...) silently see "not full" whenever the highlight is off.
    */
   public static boolean isFull(ItemStack stack, String query) {
      query = normalize(query);
      if (query == null || query.isEmpty() || stack.isEmpty()) return false;
      if (!stack.getItem().getDescriptionId().contains("shulker_box")) return false;
      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
//#if MC_1_21_11
      if (contents == null) return false;
      List<ItemStack> contentsList = contents.stream().toList();
      if (contentsList.size() != 27) return false;
      for (ItemStack containedStack : contentsList) {
//#else
      if (contents == null) return false;
      List<ItemStack> contentsList = contents.allItemsCopyStream().toList();
      if (contentsList.size() != 27) return false;
      for (ItemStack containedStack : contentsList) {
//#endif
         if (!namesMatch(containedStack, query)) return false;
      }
      return true;
   }

   public static boolean namesMatch(ItemStack stack, String query) {
      query = normalize(query);
      if (query == null || query.isEmpty()) return true;
      if (stack.isEmpty()) return false;
      Item item = stack.getItem();
      if (matchesContainerContents(stack, query)) return true;
      if (matchesBundleContents(stack, query)) return true;
      String hoverName = normalize(stack.getHoverName().getString());
      BiPredicate<String, String> predicate = String::contains;
      if (query.length() >= 3 && query.startsWith("\"") && query.endsWith("\"")) {
         query = query.substring(1, query.length() - 1);
         predicate = String::equals;
      }
      if (query.length() >= 3 && query.startsWith("/") && query.endsWith("/")) {
         query = query.substring(1, query.length() - 1);
         try {
            Pattern searchPattern = Pattern.compile(query);
            predicate = (candidate, expression) -> searchPattern.matcher(candidate).find();
         } catch (PatternSyntaxException invalidPattern) {
            // Half-typed or malformed regex must not throw on every slot during
            // render; degrade to a literal substring match until it parses.
            predicate = String::contains;
         }
      }
      ItemEnchantments storedEnchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
      if (storedEnchantments != null) {
         for (Entry<Holder<Enchantment>> entry : storedEnchantments.entrySet()) {
            if (matchesEnchantment(predicate, query, entry)) return true;
         }
      }
      if (stack.isEnchanted()) {
         for (Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            if (matchesEnchantment(predicate, query, entry)) return true;
         }
      }
      if (predicate.test(I18n.get(item.getDescriptionId()).toLowerCase(Locale.ROOT), query)) return true;
      PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
      if (potionContents != null) {
         for (MobEffectInstance effect : potionContents.getAllEffects()) {
            if (predicate.test(I18n.get(effect.getDescriptionId()).toLowerCase(Locale.ROOT), query)) return true;
         }
      }
      return predicate.test(hoverName, query);
   }

   private static String normalize(String value) {
      // Callers check the result for null right after normalizing, so a null
      // query must come back as null instead of throwing here first.
      if (value == null) return null;
      return ChatFormatting.stripFormatting(value.trim().toLowerCase(Locale.ROOT));
   }

   /** Visual-only gate: whether the green "full" highlight should be drawn. */
   private static boolean isHighlightFullEnabled() {
      return chestSearchBarModule != null
         && chestSearchBarModule.highlightFullSetting != null
         && chestSearchBarModule.highlightFullSetting.getValue();
   }

   private static boolean matchesContainerContents(ItemStack stack, String query) {
      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
      if (contents != null) {
//#if MC_1_21_11
         for (ItemStack containedStack : contents.nonEmptyItems()) {
//#else
         for (ItemStack containedStack : contents.nonEmptyItemCopyStream().toList()) {
//#endif
            if (namesMatch(containedStack, query)) return true;
         }
      }
      return false;
   }

   private static boolean matchesBundleContents(ItemStack stack, String query) {
      BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
      if (contents != null) {
//#if MC_1_21_11
         for (ItemStack containedStack : contents.itemsCopy()) {
//#else
         for (ItemStack containedStack : contents.itemCopyStream().toList()) {
//#endif
            if (namesMatch(containedStack, query)) return true;
         }
      }
      return false;
   }

   private static boolean matchesEnchantment(BiPredicate<String, String> predicate, String query, Entry<Holder<Enchantment>> entry) {
      if (entry == null) return false;
      MutableComponent name = (MutableComponent)Enchantment.getFullname(entry.getKey(), entry.getIntValue());
      // toString() is the debug form ("translatable{key=...}[style=...]"); the
      // localized display name is what the user searches for.
      String searchableName = name.getString().toLowerCase(Locale.ROOT).replaceAll("enchantment", "");
      return predicate.test(searchableName, query);
   }

//#if MC_1_21_11
   public void onDrawGui(GuiGraphics graphics, Screen screen, PoseStack poseStack, float mouseX, float mouseY, float partialTick) {
//#else
   public void onDrawGui(GuiGraphicsExtractor graphics, Screen screen, PoseStack poseStack, float mouseX, float mouseY, float partialTick) {
//#endif
      if (chestSearchBarModule == null || !chestSearchBarModule.isToggled() || searchBox == null) return;
      poseStack.pushPose();
      graphics.nextStratum();
      AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor)screen;
      if (!searchBox.getValue().isBlank() && screen instanceof AbstractContainerScreen containerScreen) {
         var menu = containerScreen.getMenu();
         int containerX = accessor.getX();
         int containerY = accessor.getY();
         matchedSlotCount = 0;
         for (Slot slot : menu.slots) {
            int slotX = containerX + slot.x;
            int slotY = containerY + slot.y;
            ItemStack stack = slot.getItem();
            if (!namesMatch(stack, searchBox.getValue())) {
               graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, DIM_COLOR);
            } else {
               matchedSlotCount++;
            }
            if (isHighlightFullEnabled() && isFull(stack, searchBox.getValue())) {
               int color = ColorUtils.toArgb(Color.green, 100);
               graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, color);
            }
         }
      }
      if (matchedSlotCount == 0 && !searchBox.getValue().isEmpty()) {
         searchBox.setTextColor(NO_MATCH_TEXT_COLOR);
      } else {
         searchBox.setTextColor(-1);
      }
      graphics.fill(searchBox.getX() + 2, searchBox.getY(), searchBox.getRight(), searchBox.getBottom(), BACKGROUND_COLOR);
//#if MC_1_21_11
      graphics.hLine(searchBox.getX() + 2, searchBox.getRight(), searchBox.getBottom(), -1);
      graphics.vLine(searchBox.getRight(), searchBox.getY(), searchBox.getBottom(), -1);
//#else
      graphics.horizontalLine(searchBox.getX() + 2, searchBox.getRight(), searchBox.getBottom(), -1);
      graphics.verticalLine(searchBox.getRight(), searchBox.getY(), searchBox.getBottom(), -1);
//#endif
      graphics.nextStratum();
//#if MC_1_21_11
      graphics.hLine(searchBox.getX() + 2, searchBox.getRight(), searchBox.getY(), BORDER_COLOR);
      graphics.vLine(searchBox.getX() + 2, searchBox.getY(), searchBox.getBottom() + 1, BORDER_COLOR);
      searchBox.render(graphics, (int)mouseX, (int)mouseY, partialTick);
//#else
      graphics.horizontalLine(searchBox.getX() + 2, searchBox.getRight(), searchBox.getY(), BORDER_COLOR);
      graphics.verticalLine(searchBox.getX() + 2, searchBox.getY(), searchBox.getBottom() + 1, BORDER_COLOR);
      searchBox.extractWidgetRenderState(graphics, (int)mouseX, (int)mouseY, partialTick);
//#endif
      poseStack.popPose();
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      chestSearchBarModule = (ChestSearchBarModule)registry.getModule(ChestSearchBarModule.class);
   }

   public static class SearchScreenInitializer implements AfterInit {
      private static final String REPLAYMOD_CONTAINER_PACKAGE = "com.replaymod.lib.de.johni0702.minecraft.gui.container";

      @Override
      public void afterInit(Minecraft minecraft, Screen screen, int scaledWidth, int scaledHeight) {
         if (chestSearchBarModule == null || !chestSearchBarModule.isToggled()) {
            searchBox = null;
            return;
         }
         if (replaymodLoaded && screen.getClass().getPackageName().startsWith(REPLAYMOD_CONTAINER_PACKAGE)) return;
         if (!(screen instanceof ContainerScreen) && !(screen instanceof ShulkerBoxScreen) && !(screen instanceof HopperScreen)) {
            searchBox = null;
            return;
         }
         Minecraft client = Minecraft.getInstance();
         AbstractContainerScreen containerScreen = (AbstractContainerScreen)screen;
         AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor)containerScreen;
         Font font = client.font;
         int boxX = accessor.getX() + 77;
         int boxY = accessor.getY() + 4;
         searchBox = new EditBox(font, boxX, boxY, 91, 10, Component.literal(""));
         searchBox.setValue(text);
         searchBox.setFocused(false);
         searchBox.setMaxLength(32);
         searchBox.setBordered(true);
         searchBox.setResponder(newText -> text = newText);
//#if MC_1_21_11
         Screens.getButtons(screen).add(searchBox);
//#else
         Screens.getWidgets(screen).add(searchBox);
//#endif
      }
   }
}

