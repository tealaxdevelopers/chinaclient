//#if MC_1_21_8
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.events.AbstractContainerScreenEvent;
import dev.tealaxdev.china.client.events.AbstractContainerScreenRenderTooltipEvent;
import dev.tealaxdev.china.client.modules.misc.ChestSearchBarModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.ContainerTooltipComponent;
import dev.tealaxdev.china.client.access.TooltipComponentCapture;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.ChestSearchController;
import dev.tealaxdev.china.client.utils.world.MapDataCache;
import dev.tealaxdev.china.client.modules.player.InventoryTweaksModule;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
   private static final ChestSearchBarModule cnclient$chestSearchBar = ClientContext.getModule(ChestSearchBarModule.class);
   private static final TooltipsModule cnclient$tooltips = ClientContext.getModule(TooltipsModule.class);
   private static final InventoryTweaksModule cnclient$inventoryTweaks = ClientContext.getModule(InventoryTweaksModule.class);
   @Shadow
   @Nullable
   protected Slot hoveredSlot;
   @Unique
   private int cnclient$mouseX;
   @Unique
   private int cnclient$mouseY;
   @Unique
   private int cnclient$tooltipX;
   @Unique
   private int cnclient$tooltipY;
   @Unique
   private Slot cnclient$cachedHoveredSlot;
   @Unique
   private MapItemSavedData cnclient$slotMapData;
   @Unique
   private int cnclient$slotMapId;
   @Unique
   private final AbstractContainerScreenEvent cnclient$containerScreenEvent = new AbstractContainerScreenEvent(
      (AbstractContainerScreen)(Object)this
   );

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   public void cnclient$preventInventoryCloseDuringSearch(
      int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> callback
   ) {
      if (cnclient$chestSearchBar != null
         && cnclient$chestSearchBar.isToggled()
         && ChestSearchController.searchBox != null
         && ChestSearchController.searchBox.isFocused()
          && ClientAccess.mc().options.keyInventory.matches(keyCode, scanCode)) {
         callback.setReturnValue(true);
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void cnclient$runContainerTickCallback(CallbackInfo callback) {
      this.cnclient$containerScreenEvent
         .runTickCallback();
   }

   @Inject(method = "renderTooltip", at = @At("HEAD"))
   private void cnclient$postContainerScreenEvent(
      GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo callback
   ) {
      this.cnclient$containerScreenEvent
         .setGraphics(graphics);
      this.cnclient$containerScreenEvent
         .setMouseX(mouseX);
      this.cnclient$containerScreenEvent
         .setMouseY(mouseY);
      ClientAccess.eventBus.post(
         this.cnclient$containerScreenEvent
      );
   }

//#if MC_1_21_5
   // 1.21.5 has no renderContents(); render() is where the hovered slot and mouse are known.
   @Inject(method = "render", at = @At("HEAD"))
//#else
   @Inject(method = "renderContents", at = @At("HEAD"))
//#endif
   private void cnclient$captureHoveredSlotAndMouse(
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
   ) {
      if (!KeyUtils.isPhysicalKeyDown(342)) {
         this.cnclient$cachedHoveredSlot = this.hoveredSlot;
      }

      this.cnclient$mouseX = mouseX;
      this.cnclient$mouseY = mouseY;
   }

   @Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
   private void cnclient$useInspectedHoveredSlot(
      double mouseX, double mouseY, CallbackInfoReturnable<Slot> callback
   ) {
      if (this.cnclient$cachedHoveredSlot != null
         && cnclient$tooltips.shouldInspectContents(
            this.cnclient$cachedHoveredSlot.getItem()
         )) {
         callback.setReturnValue(this.cnclient$cachedHoveredSlot);
      }
   }

//#if MC_1_21_8
   @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasClickedOutside(DDIII)Z"))
//#else
   @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasClickedOutside(DDII)Z"))
//#endif
   public boolean cnclient$keepInspectedClickInside(boolean originalInside) {
      return (this.cnclient$cachedHoveredSlot == null
         || !cnclient$tooltips.shouldInspectContents(this.cnclient$cachedHoveredSlot.getItem()))
         && originalInside;
   }

   @ModifyArgs(
      method = "mouseClicked",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", ordinal = 1)
   )
   private void cnclient$useBundleInspectButton(Args arguments) {
      int mouseButton = arguments.<Integer>get(2);
      if (this.cnclient$cachedHoveredSlot != null
         && cnclient$tooltips.shouldInspectContents(
            this.cnclient$cachedHoveredSlot.getItem()
         )
         && mouseButton == 0
         && this.cnclient$cachedHoveredSlot
            .getItem()
            .is(ItemTags.BUNDLES)) {
         arguments.set(2, 1);
      }
   }

   @ModifyArgs(
      method = "mouseReleased",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", ordinal = 9)
   )
   private void cnclient$swapBundleReleaseButton(Args arguments) {
      Slot slot = arguments.get(0);
      int mouseButton = arguments.<Integer>get(2);
      if (cnclient$inventoryTweaks.isToggled()
         && cnclient$inventoryTweaks.shouldSwapBundleClickButton(
            slot, mouseButton
         )) {
         arguments.set(
            2,
            mouseButton == 0 ? 1 : 0
         );
      }
   }

   @WrapWithCondition(
      method = "renderTooltip",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphics;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V"
      )
   )
   private boolean cnclient$renderTooltipWithEvent(
      GuiGraphics graphics, Font font, List text, Optional image, int tooltipX, int tooltipY, Identifier background
   ) {
      if (this.cnclient$cachedHoveredSlot != null
         && cnclient$tooltips.shouldInspectContents(
            this.cnclient$cachedHoveredSlot.getItem()
         )) {
         tooltipX = this.cnclient$tooltipX;
         tooltipY = this.cnclient$tooltipY;
      } else {
         this.cnclient$tooltipX = tooltipX;
         this.cnclient$tooltipY = tooltipY;
      }

      List components = TooltipComponentCapture.captureComponents(graphics, text, image);
      AbstractContainerScreenRenderTooltipEvent event = new AbstractContainerScreenRenderTooltipEvent(
         (Screen)(Object)this,
         components,
         tooltipX,
         tooltipY,
         this.cnclient$mouseX,
         this.cnclient$mouseY
      );
      ClientAccess.eventBus
         .post(event);
      if (!event.isCancelled()) {
         ((GuiGraphicsAccessor)graphics)
            .drawTooltipsHook(
               font,
               event.getTooltipComponents(),
               tooltipX,
               tooltipY,
               DefaultTooltipPositioner.INSTANCE,
               null
            );
      }

      return false;
   }

   @Inject(method = "renderSlot", at = @At("HEAD"))
   private void cnclient$captureSlotMapData(
      GuiGraphics graphics, Slot slot, CallbackInfo callback
   ) {
      this.cnclient$slotMapData = null;
      ItemStack stack = slot.getItem();
      if (stack.is(Items.FILLED_MAP)) {
         int mapId = stack.getOrDefault(DataComponents.MAP_ID, MapDataCache.MISSING_MAP_ID).id();
         if (mapId != -1) {
            this.cnclient$slotMapId = mapId;
            this.cnclient$slotMapData = ClientContext.mapDataCache != null
               ? ClientContext.mapDataCache.getMapData(stack, mapId)
               : null;
         }
      }
   }

   @WrapWithCondition(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;III)V"))
   private boolean cnclient$shouldRenderSlotItem(
      GuiGraphics graphics, ItemStack stack, int itemX, int itemY, int seed
   ) {
      return !cnclient$tooltips.isToggled()
         || !cnclient$tooltips.mapOverlaySetting.getValue()
         || this.cnclient$slotMapData == null;
   }

   @WrapWithCondition(
      method = "renderSlot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
   )
   private boolean cnclient$renderMapOverlay(
      GuiGraphics graphics, Font font, ItemStack stack, int itemX, int itemY, String countText, @Local(argsOnly = true) Slot slot
   ) {
      if (!cnclient$tooltips.isToggled() || !cnclient$tooltips.mapOverlaySetting.getValue() || this.cnclient$slotMapData == null) {
         return true;
      }
      ContainerTooltipComponent.renderMapOverlay(
         graphics,
         this.cnclient$slotMapData,
         this.cnclient$slotMapId,
         itemX,
         itemY
      );
      if (!KeyUtils.isPhysicalKeyDown(342)) {
         graphics.renderItemDecorations(font, stack, itemX, itemY);
      }

      return false;
   }
}
//#else
package dev.tealaxdev.china.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tealaxdev.china.client.events.AbstractContainerScreenEvent;
import dev.tealaxdev.china.client.events.AbstractContainerScreenRenderTooltipEvent;
import dev.tealaxdev.china.client.modules.misc.ChestSearchBarModule;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.utils.inventory.ContainerTooltipComponent;
import dev.tealaxdev.china.client.access.TooltipComponentCapture;
import dev.tealaxdev.china.client.utils.KeyUtils;
import dev.tealaxdev.china.client.utils.inventory.ChestSearchController;
import dev.tealaxdev.china.client.utils.world.MapDataCache;
import dev.tealaxdev.china.client.modules.player.InventoryTweaksModule;
import dev.tealaxdev.china.client.modules.render.TooltipsModule;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
//#if MC_1_21_11
   private static final ChestSearchBarModule cnclient$chestSearchBar = ClientContext.getModule(ChestSearchBarModule.class);
   private static final TooltipsModule cnclient$tooltips = ClientContext.getModule(TooltipsModule.class);
   private static final InventoryTweaksModule cnclient$inventoryTweaks = ClientContext.getModule(InventoryTweaksModule.class);
//#else
//#endif
   @Shadow
   @Nullable
   protected Slot hoveredSlot;
   @Unique
   private int cnclient$mouseX;
   @Unique
   private int cnclient$mouseY;
   @Unique
   private int cnclient$tooltipX;
   @Unique
   private int cnclient$tooltipY;
   @Unique
   private Slot cnclient$cachedHoveredSlot;
   @Unique
   private MapItemSavedData cnclient$slotMapData;
   @Unique
   private int cnclient$slotMapId;
   @Unique
   private final AbstractContainerScreenEvent cnclient$containerScreenEvent = new AbstractContainerScreenEvent(
      (AbstractContainerScreen)(Object)this
   );

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   public void cnclient$preventInventoryCloseDuringSearch(
      KeyEvent keyEvent, CallbackInfoReturnable<Boolean> callback
   ) {
//#if MC_1_21_11
      if (cnclient$chestSearchBar != null
         && cnclient$chestSearchBar.isToggled()
//#else
      if (cnclient$AbstractContainerScreenMixin$getCnclient$chestSearchBar() != null
         && cnclient$AbstractContainerScreenMixin$getCnclient$chestSearchBar().isToggled()
//#endif
         && ChestSearchController.searchBox != null
         && ChestSearchController.searchBox.isFocused()
         && ClientAccess.mc().options.keyInventory.matches(keyEvent)) {
         callback.setReturnValue(true);
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void cnclient$runContainerTickCallback(CallbackInfo callback) {
      this.cnclient$containerScreenEvent
         .runTickCallback();
   }

//#if MC_1_21_11
   @Inject(method = "renderTooltip", at = @At("HEAD"))
//#else
   @Inject(method = "extractTooltip", at = @At("HEAD"))
//#endif
   private void cnclient$postContainerScreenEvent(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo callback
//#endif
   ) {
      this.cnclient$containerScreenEvent
         .setGraphics(graphics);
      this.cnclient$containerScreenEvent
         .setMouseX(mouseX);
      this.cnclient$containerScreenEvent
         .setMouseY(mouseY);
      ClientAccess.eventBus.post(
         this.cnclient$containerScreenEvent
      );
   }

//#if MC_1_21_11
   @Inject(method = "renderContents", at = @At("HEAD"))
//#else
   @Inject(method = "extractContents", at = @At("HEAD"))
//#endif
   private void cnclient$captureHoveredSlotAndMouse(
//#if MC_1_21_11
      GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback
//#endif
   ) {
      if (!KeyUtils.isPhysicalKeyDown(342)) {
         this.cnclient$cachedHoveredSlot = this.hoveredSlot;
      }

      this.cnclient$mouseX = mouseX;
      this.cnclient$mouseY = mouseY;
   }

   @Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
   private void cnclient$useInspectedHoveredSlot(
      double mouseX, double mouseY, CallbackInfoReturnable<Slot> callback
   ) {
      if (this.cnclient$cachedHoveredSlot != null
//#if MC_1_21_11
         && cnclient$tooltips.shouldInspectContents(
//#else
         && cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().shouldInspectContents(
//#endif
            this.cnclient$cachedHoveredSlot.getItem()
         )) {
         callback.setReturnValue(this.cnclient$cachedHoveredSlot);
      }
   }

//#if MC_1_21_8
   @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasClickedOutside(DDIII)Z"))
//#else
   @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hasClickedOutside(DDII)Z"))
//#endif
   public boolean cnclient$keepInspectedClickInside(boolean originalInside) {
      return (this.cnclient$cachedHoveredSlot == null
//#if MC_1_21_11
         || !cnclient$tooltips.shouldInspectContents(this.cnclient$cachedHoveredSlot.getItem()))
//#else
         || !cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().shouldInspectContents(this.cnclient$cachedHoveredSlot.getItem()))
//#endif
         && originalInside;
   }

   @ModifyArgs(
      method = "mouseClicked",
//#if MC_1_21_11
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", ordinal = 1)
//#else
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", ordinal = 1)
//#endif
   )
   private void cnclient$useBundleInspectButton(Args arguments) {
      int mouseButton = arguments.<Integer>get(2);
      if (this.cnclient$cachedHoveredSlot != null
//#if MC_1_21_11
         && cnclient$tooltips.shouldInspectContents(
//#else
         && cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().shouldInspectContents(
//#endif
            this.cnclient$cachedHoveredSlot.getItem()
         )
         && mouseButton == 0
         && this.cnclient$cachedHoveredSlot
            .getItem()
            .is(ItemTags.BUNDLES)) {
         arguments.set(2, 1);
      }
   }

   @ModifyArgs(
      method = "mouseReleased",
//#if MC_1_21_11
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ClickType;)V", ordinal = 9)
//#else
      // 26.1.2: mouseReleased has 7 slotClicked calls (ordinals 0-6); ordinal 6 is
      // the final PICKUP/QUICK_MOVE call, the one a normal click release reaches.
//#if MC_26_2
      // 26.2: four slotClicked calls; ordinal 3 is the final PICKUP/QUICK_MOVE one.
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", ordinal = 3)
//#else
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", ordinal = 6)
//#endif
//#endif
   )
   private void cnclient$swapBundleReleaseButton(Args arguments) {
      Slot slot = arguments.get(0);
      int mouseButton = arguments.<Integer>get(2);
//#if MC_1_21_11
      if (cnclient$inventoryTweaks.isToggled()
         && cnclient$inventoryTweaks.shouldSwapBundleClickButton(
//#else
      if (cnclient$AbstractContainerScreenMixin$getCnclient$inventoryTweaks().isToggled()
         && cnclient$AbstractContainerScreenMixin$getCnclient$inventoryTweaks().shouldSwapBundleClickButton(
//#endif
            slot, mouseButton
         )) {
         arguments.set(
            2,
            mouseButton == 0 ? 1 : 0
         );
      }
   }

   @WrapWithCondition(
//#if MC_1_21_11
      method = "renderTooltip",
//#else
      method = "extractTooltip",
//#endif
      at = @At(
         value = "INVOKE",
//#if MC_1_21_11
         target = "Lnet/minecraft/client/gui/GuiGraphics;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V"
//#else
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V"
//#endif
      )
   )
   private boolean cnclient$renderTooltipWithEvent(
//#if MC_1_21_11
      GuiGraphics graphics, Font font, List text, Optional image, int tooltipX, int tooltipY, Identifier background
//#else
      GuiGraphicsExtractor graphics, Font font, List text, Optional image, int tooltipX, int tooltipY, Identifier background
//#endif
   ) {
//#if MC_1_21_11
      if (this.cnclient$cachedHoveredSlot != null
         && cnclient$tooltips.shouldInspectContents(
            this.cnclient$cachedHoveredSlot.getItem()
         )) {
         tooltipX = this.cnclient$tooltipX;
         tooltipY = this.cnclient$tooltipY;
      } else {
         this.cnclient$tooltipX = tooltipX;
         this.cnclient$tooltipY = tooltipY;
      }
//#else
      // Keep the cached tooltip coordinates in sync with the current mouse
      // every frame so an inspected container does not freeze its preview on
      // the first hovered position (which could sit at the screen edge and
      // make the wide preview overflow off-screen).
      this.cnclient$tooltipX = tooltipX;
      this.cnclient$tooltipY = tooltipY;
//#endif

//#if MC_1_21_11
      List components = TooltipComponentCapture.captureComponents(graphics, text, image);
//#else
      List components = TooltipComponentCapture.captureComponents(text, image);
//#endif
      AbstractContainerScreenRenderTooltipEvent event = new AbstractContainerScreenRenderTooltipEvent(
         (Screen)(Object)this,
         components,
         tooltipX,
         tooltipY,
         this.cnclient$mouseX,
         this.cnclient$mouseY
      );
      ClientAccess.eventBus
         .post(event);
      if (!event.isCancelled()) {
         ((GuiGraphicsAccessor)graphics)
            .drawTooltipsHook(
               font,
               event.getTooltipComponents(),
               tooltipX,
               tooltipY,
               DefaultTooltipPositioner.INSTANCE,
               null
            );
      }

      return false;
   }

//#if MC_1_21_11
   @Inject(method = "renderSlot", at = @At("HEAD"))
//#else
   @Inject(method = "extractSlot", at = @At("HEAD"))
//#endif
   private void cnclient$captureSlotMapData(
//#if MC_1_21_11
      GuiGraphics graphics, Slot slot, int mouseX, int mouseY, CallbackInfo callback
//#else
      GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo callback
//#endif
   ) {
      this.cnclient$slotMapData = null;
      ItemStack stack = slot.getItem();
      if (stack.is(Items.FILLED_MAP)) {
         int mapId = stack.getOrDefault(DataComponents.MAP_ID, MapDataCache.MISSING_MAP_ID).id();
         if (mapId != -1) {
            this.cnclient$slotMapId = mapId;
            this.cnclient$slotMapData = ClientContext.mapDataCache != null
               ? ClientContext.mapDataCache.getMapData(stack, mapId)
               : null;
         }
      }
   }

//#if MC_1_21_11
   @WrapWithCondition(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;III)V"))
//#else
   @WrapWithCondition(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
//#endif
   private boolean cnclient$shouldRenderSlotItem(
//#if MC_1_21_11
      GuiGraphics graphics, ItemStack stack, int itemX, int itemY, int seed
//#else
      GuiGraphicsExtractor graphics, ItemStack stack, int itemX, int itemY, int seed
//#endif
   ) {
//#if MC_1_21_11
      return !cnclient$tooltips.isToggled()
         || !cnclient$tooltips.mapOverlaySetting.getValue()
//#else
      return !cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().isToggled()
         || !cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().mapOverlaySetting.getValue()
//#endif
         || this.cnclient$slotMapData == null;
   }

   @WrapWithCondition(
//#if MC_1_21_11
      method = "renderSlot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
//#else
      method = "extractSlot",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
//#endif
   )
   private boolean cnclient$renderMapOverlay(
//#if MC_1_21_11
      GuiGraphics graphics, Font font, ItemStack stack, int itemX, int itemY, String countText, @Local(argsOnly = true) Slot slot
//#else
      GuiGraphicsExtractor graphics, Font font, ItemStack stack, int itemX, int itemY, String countText, @Local(argsOnly = true) Slot slot
//#endif
   ) {
//#if MC_1_21_11
      if (!cnclient$tooltips.isToggled() || !cnclient$tooltips.mapOverlaySetting.getValue() || this.cnclient$slotMapData == null) {
//#else
      if (!cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().isToggled() || !cnclient$AbstractContainerScreenMixin$getCnclient$tooltips().mapOverlaySetting.getValue() || this.cnclient$slotMapData == null) {
//#endif
         return true;
      }
      ContainerTooltipComponent.renderMapOverlay(
         graphics,
         this.cnclient$slotMapData,
         this.cnclient$slotMapId,
         itemX,
         itemY
      );
      if (!KeyUtils.isPhysicalKeyDown(342)) {
//#if MC_1_21_11
         graphics.renderItemDecorations(font, stack, itemX, itemY);
//#else
         graphics.itemDecorations(font, stack, itemX, itemY);
//#endif
      }

      return false;
   }
//#if MC_1_21_11
//#else
   @Unique
   private static ChestSearchBarModule cnclient$AbstractContainerScreenMixin$getCnclient$chestSearchBar() {
      return ClientContext.getModule(ChestSearchBarModule.class);
   }
   @Unique
   private static TooltipsModule cnclient$AbstractContainerScreenMixin$getCnclient$tooltips() {
      return ClientContext.getModule(TooltipsModule.class);
   }
   @Unique
   private static InventoryTweaksModule cnclient$AbstractContainerScreenMixin$getCnclient$inventoryTweaks() {
      return ClientContext.getModule(InventoryTweaksModule.class);
   }
//#endif
}
//#endif
