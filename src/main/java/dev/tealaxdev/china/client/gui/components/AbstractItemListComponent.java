package dev.tealaxdev.china.client.gui.components;

import dev.tealaxdev.china.client.gui.panels.Panel;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.gui.screens.ClientScreen;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.gui.components.AbstractComponent;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractItemListComponent<T> extends AbstractComponent {
   protected final List<T> entries;
   protected final Predicate<T> filter;
   private T selection = null;
   private int scrollOffset;

   public AbstractItemListComponent(Panel panel, Predicate<T> filter, int initialCapacity) {
      super(panel);
      this.entries = new ArrayList<>(initialCapacity);
      this.filter = filter;
   }

   public abstract String getEntryLabel(T entry);

   public abstract ItemStack getEntryIcon(T entry);

   @Override
   public void render(PoseStack stack, double mouseX, double mouseY) {
      super.render(stack, mouseX, mouseY);
      stack.pushPose();
      try {
         stack.translate(this.panel.getX() + 1, this.panel.getY() + this.yOffset, 0.0F);
         this.clampScrollOffset();
         GuiDrawUtils.flush();

         for (int row = 0; row < 8 && this.scrollOffset + row < this.entries.size(); row++) {
            T entry = this.entries.get(this.scrollOffset + row);
            Color textColor = Color.white;
            String label = this.getEntryLabel(entry);
            int hoverTextOffset = this.isRowHovered(mouseX, mouseY, row) ? 0 : 1;
            GuiDrawUtils.drawItem(stack, this.getEntryIcon(entry), 1.0F, 16 * row, 0.0F);
            FontRenderer.INSTANCE.drawWithShadow(
               stack,
               this.truncateLabel(label),
               20.0F,
               (16 - FontRenderer.INSTANCE.getHeight()) / 2.0F + hoverTextOffset + 16 * row,
               textColor
            );
         }
      } finally {
         stack.popPose();
      }
   }

   @Override
   public void mouseClicked(double mouseX, double mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      if (this.isMouseOver(mouseX, mouseY) && !this.entries.isEmpty()) {
         int relativeMouseY = (int)(mouseY - this.panel.getY() - this.yOffset);
         int clickedIndex = this.scrollOffset + Math.max(relativeMouseY, 0) / 16;
         if (clickedIndex < this.entries.size()) {
            this.selection = this.entries.get(clickedIndex);
         }
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollAmount) {
      if (!this.isMouseOver(mouseX, mouseY)) {
         return false;
      }

      this.clampScrollOffset();
      int previousOffset = this.scrollOffset;
      this.scrollOffset -= (int)Math.signum(scrollAmount);
      this.clampScrollOffset();
      // At either end the list lets the panel behind it take the wheel, like
      // scroll chaining in a browser.
      return this.scrollOffset != previousOffset;
   }

   private boolean isRowHovered(double mouseX, double mouseY, int row) {
      int relativeMouseY = (int)(mouseY - this.panel.getY() - this.yOffset);
      // Negative offsets (row scrolled under the panel header) truncate to 0
      // and highlighted the first row; keep them out of row 0.
      return this.isMouseOver(mouseX, mouseY) && Math.max(relativeMouseY, 0) / 16 == row;
   }

   private void clampScrollOffset() {
      this.scrollOffset = Mth.clamp(this.scrollOffset, 0, Math.max(this.entries.size() - 8, 0));
   }

   private String truncateLabel(String label) {
      if (FontRenderer.INSTANCE.getWidth(label) + 20.0F < this.getPanel().getWidth()) {
         return label;
      }

      for (int endIndex = 0; endIndex < label.length(); endIndex++) {
         FontRenderer font = FontRenderer.INSTANCE;
         String prefix = label.substring(0, endIndex).trim();
         if (font.getWidth(prefix + "...") + 20.0F >= this.getPanel().getWidth()) {
            return (label.substring(0, Math.max(endIndex - 1, 0)).trim()) + "...";
         }
      }

      return label;
   }

   public T getSelectedEntry() {
      // The list is rebuilt when the filter changes; a selection that is no
      // longer visible must not be applied by the caller.
      return this.selection != null && this.entries.contains(this.selection)
         ? this.selection
         : null;
   }

   @Override
   public int getBaseHeight() {
      return 128;
   }

}
