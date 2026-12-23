package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.gui.CloseState;
import dev.tealaxdev.china.client.gui.components.StringSettingComponent;
import dev.tealaxdev.china.client.settings.StringSetting;

import com.mojang.blaze3d.vertex.PoseStack;

public abstract class TradeSelectorPanel<T> extends Panel implements ClientAccess {
   protected final TradeItemsComponent tradeItems;
   protected final StringSettingComponent searchInput;
   private final boolean fromSide;
   private boolean removalScheduled;

   public TradeSelectorPanel(TradeItemsComponent tradeItems, boolean fromSide) {
      super(fromSide ? "From" : "To");
      StringSetting searchSetting = new StringSetting("Search", "");
      this.fromSide = fromSide;
      this.tradeItems = tradeItems;
      this.searchInput = new StringSettingComponent(
         this, CloseState.ALWAYS_OPEN, searchSetting
      );
      this.children
         .add(this.searchInput);
      this.disableHeightLimit();
   }

   protected abstract void applySelection(T selection);

   protected abstract T getSelection();

   @Override
   public void render(PoseStack poseStack, double mouseX, double mouseY) {
      super.render(poseStack, mouseX, mouseY);
      if (!(ClientAccess.mc().screen instanceof ClientScreen screen)) {
         return;
      }
      if (!this.tradeItems
         .isSelectorOpen()
         && !this.removalScheduled) {
         // Schedule once: this renders every frame until the task runs, and
         // the task queue grows unboundedly when rotation events are delayed
         // (for example outside a world).
         this.removalScheduled = true;
         ClientContext.taskScheduler
            .scheduleRotationTask(
               () -> this.removeFromScreen(screen),
               0
            );
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      T selection = this.getSelection();
      if (selection != null) {
         if (!(ClientAccess.mc().screen instanceof ClientScreen screen)) {
            return;
         }
         ClientContext.taskScheduler
            .scheduleRotationTask(
               () -> {
                  this.removeFromScreen(screen);
                  this.applySelection(selection);
                  this.tradeItems
                     .closeSelector();
               },
               0
            );
      }
   }

   private void removeFromScreen(ClientScreen screen) {
      // The search field can still be the screen-wide editor when the
      // selector closes; a discarded editor keeps suppressing preset paste
      // and the secret sequence.
      if (ClientContext.clickGui != null
         && ClientContext.clickGui.getEditingSetting() == this.searchInput) {
         ClientContext.clickGui.setEditingSetting(null);
      }
      screen.getPanels()
         .remove(this);
   }

   public boolean isFromSide() {
      return this.fromSide;
   }

}
