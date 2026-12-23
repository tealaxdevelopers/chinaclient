package dev.tealaxdev.china.client.gui.screens;

import dev.tealaxdev.china.client.gui.components.TradeActionsPanel;
import dev.tealaxdev.china.client.gui.components.TradeListPanel;
import dev.tealaxdev.china.client.gui.components.CreateTradePanel;
import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.render.TradePanelMode;
import dev.tealaxdev.china.client.render.TradePanelRequest;

import com.mojang.blaze3d.vertex.PoseStack;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

public final class TradeManagerScreen extends ClientScreen {
   private final TradeListPanel tradeListPanel = new TradeListPanel(this);
   private Panel actionPanel = new CreateTradePanel(this);
   private TradePanelRequest pendingPanelRequest;

   public TradeManagerScreen() {
      this.tradeListPanel
         .updateLayout();
      this.actionPanel
         .updateLayout();
      this.getPanels()
         .add(this.tradeListPanel);
      this.getPanels()
         .add(this.actionPanel);
   }

   @Override
   public void renderContents(
//#if MC_1_21_11
      GuiGraphics graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#else
      GuiGraphicsExtractor graphics, PoseStack poseStack, int mouseX, int mouseY, float partialTick
//#endif
   ) {
      if (this.pendingPanelRequest != null) {
         this.tradeListPanel
            .refreshTrades();
         this.getPanels()
            .remove(this.actionPanel);
         // The discarded panel may still own the screen-wide editor pointer
         // (a text field mid-edit): a dead editor keeps suppressing preset
         // paste and the secret unlock sequence until the ClickGui reopens.
         ClickGuiScreen clickGui = ClientContext.getClickGui();
         if (clickGui.getEditingSetting() != null
            && this.actionPanel
               .getChildren()
               .contains(clickGui.getEditingSetting())) {
            clickGui.setEditingSetting(null);
         }
         if (this.pendingPanelRequest
               .mode()
            == TradePanelMode.CREATE) {
            this.actionPanel = new CreateTradePanel(this);
         } else {
            this.actionPanel = new TradeActionsPanel(
               this,
               this.pendingPanelRequest
                  .trade()
            );
         }

         this.getPanels()
            .add(this.actionPanel);
         // Added after the screen init pass: initialise it here or its
         // children keep constructor offsets and the panel stays 0 high
         // until its first render calls updateLayout.
         this.actionPanel
            .init();
         this.actionPanel
            .updateLayout();
         this.pendingPanelRequest = null;
      }
   }

   public void requestPanelChange(TradePanelRequest request) {
      this.pendingPanelRequest = request;
   }

}

