package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.AbstractContainerScreenEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.ChestSearchController;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.ItemStack;

public class ChestSearchBarModule extends Module {
   public final Setting<Boolean> highlightFullSetting;
   private final Setting<Boolean> chestStealerSetting;
   private final Setting<Boolean> onlyFullSetting;

   public boolean match(ItemStack stack, boolean requireFull) {
      if (ChestSearchController.searchBox == null) {
         return true;
      }

      EditBox searchBox = ChestSearchController.searchBox;
      String query = searchBox.getValue();
      if (query.isEmpty()) {
         return true;
      }

      if (requireFull && !isFullContainer(stack, query)) {
         return false;
      }

      return ChestSearchController.namesMatch(stack, query);
   }

   /**
    * Fullness check that does not depend on the HighlightFull visual setting.
    *
    * <p>{@link ChestSearchController#isFull} returns false whenever
    * HighlightFull is off, but OnlyFull is an independent ChestStealer filter;
    * routing it through that helper made the stealer skip every stack with the
    * default settings. The contents check mirrors isFull exactly.</p>
    */
   private static boolean isFullContainer(ItemStack stack, String query) {
      if (stack.isEmpty() || query == null || query.isEmpty()) {
         return false;
      }
      if (!stack.getItem().getDescriptionId().contains("shulker_box")) {
         return false;
      }
      ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
      if (contents == null) {
         return false;
      }
//#if MC_1_21_11
      List<ItemStack> contentsList = contents.stream().toList();
//#else
      List<ItemStack> contentsList = contents.allItemsCopyStream().toList();
//#endif
      if (contentsList.size() != 27) {
         return false;
      }
      for (ItemStack containedStack : contentsList) {
         if (!ChestSearchController.namesMatch(containedStack, query)) {
            return false;
         }
      }
      return true;
   }

   public boolean shouldSkip(ItemStack stack) {
      if (!this.isToggled()) {
         return false;
      }
      Setting<Boolean> chestStealerSettingSnapshot = this.chestStealerSetting;
      Boolean filterChestStealer = chestStealerSettingSnapshot.getValue();
      if (!filterChestStealer) {
         return false;
      }
      Setting<Boolean> onlyFullSettingSnapshot = this.onlyFullSetting;
      boolean requireFullSnapshot = onlyFullSettingSnapshot.getValue();

      return !this.match(stack, requireFullSnapshot);
   }

   @EventHandler
   private void onRender(AbstractContainerScreenEvent event) {
      ChestSearchController searchControllerSnapshot = ChestSearchController.INSTANCE;
//#if MC_1_21_11
      GuiGraphics graphicsSnapshot = event.getGraphics();
//#else
      GuiGraphicsExtractor graphicsSnapshot = event.getGraphics();
//#endif
      Screen screenSnapshot = event.getScreen();
      PoseStack poseSnapshot = event.getPoseStack();
      float mouseXSnapshot = event.getMouseX();
      float mouseYSnapshot = event.getMouseY();
      float renderValueSnapshot = RenderUtils.getPartialTick();

      searchControllerSnapshot.onDrawGui(graphicsSnapshot, screenSnapshot, poseSnapshot, mouseXSnapshot, mouseYSnapshot, renderValueSnapshot);
      if (ChestSearchController.searchBox != null) {

         if (KeyUtils.isPhysicalKeyDown(70)) {

            if (KeyUtils.isControlDown()) {
               Screen focusScreen = ClientAccess.mc().screen;
               EditBox focusTarget = ChestSearchController.searchBox;
               focusScreen.setFocused(focusTarget);
            }
         }

         if (KeyUtils.isPhysicalKeyDown(257)) {
            Screen focusScreen = ClientAccess.mc().screen;
            focusScreen.setFocused(null);
         }
      }
   }

   public ChestSearchBarModule() {
      super("ChestSearchBar", "Highlights items in chests and shulker boxes.", ModuleCategory.RENDER, new String[0]);
      Boolean highlightFullDefault = false;
      this.highlightFullSetting = this.add(new BooleanSetting(("HighlightFull"), highlightFullDefault));
      Boolean chestStealerDefault = false;
      BooleanSetting chestStealerOption = new BooleanSetting(("ChestStealer"), chestStealerDefault);
      chestStealerOption.markVisibilityDependency();
      this.chestStealerSetting = this.add(chestStealerOption);
      Boolean onlyFullDefault = false;
      BooleanSetting onlyFullOption = new BooleanSetting(("OnlyFull"), onlyFullDefault);
      this.onlyFullSetting = this.add(onlyFullOption.dependsOn(this.chestStealerSetting));
      ChestSearchController searchController = ChestSearchController.INSTANCE;
      searchController.init();

      this.setDrawn(false);
   }

}

