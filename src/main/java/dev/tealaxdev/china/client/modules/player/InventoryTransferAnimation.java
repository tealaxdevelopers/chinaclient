package dev.tealaxdev.china.client.modules.player;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.utils.collections.IntPair;
import dev.tealaxdev.china.client.render.RenderUtils;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import java.util.Objects;
import net.minecraft.client.gui.Font;
//#if MC_1_21_11
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class InventoryTransferAnimation implements ClientAccess {
   private final ClampedInterpolatedFloat progress;
   private final ItemStack stack;
   private final IntPair destination;
   private final IntPair source;

   public InventoryTransferAnimation(ItemStack stack, IntPair source, IntPair destination) {
      this.progress = new ClampedInterpolatedFloat(2.0F);
      this.stack = stack.copy();
      this.destination = destination;
      this.source = source;
      this.progress.setValue(0.0F);
   }

//#if MC_1_21_11
   public void render(GuiGraphics graphics) {
//#else
   public void extractRenderState(GuiGraphicsExtractor graphics) {
//#endif
      this.progress.setTarget(true);
      float fraction = this.progress.updateAndGet();
      float startX = this.source.first();
      int endX = this.destination.first();
      int drawX = (int)(startX + (endX - this.source.first()) * fraction);
      float startY = this.source.second();
      int endY = this.destination.second();
      int drawY = (int)(startY + (endY - this.source.second()) * fraction);
      if ((double)fraction > 0.8D) {
         float red = 1.0F;
         float green = 1.0F;
         float blue = 1.0F;
         float alpha = 1.0F;
         float fade = fraction - 0.8F;
         RenderUtils.setRenderColor(
            red, green, blue,
            alpha - fade / 0.2F
         );
      }

      ItemStack renderedStack = this.stack;
//#if MC_1_21_11
      graphics.renderItem(renderedStack, drawX, drawY);
//#else
      graphics.item(renderedStack, drawX, drawY);
//#endif
      ItemStack decoratedStack = this.stack;
      Font font = ClientAccess.cnclientMinecraft.font;
//#if MC_1_21_11
      graphics.renderItemDecorations(font, decoratedStack, drawX, drawY);
//#else
      graphics.itemDecorations(font, decoratedStack, drawX, drawY);
//#endif
      if ((double)fraction > 0.8D) {
         float red = 1.0F;
         float green = 1.0F;
         float blue = 1.0F;
         RenderUtils.setRenderColor(
            red, green, blue,
            1.0F
         );
      }
   }

   public boolean isFinished() {
      return this.progress.getValue() == 1.0F;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (other == null || this.getClass() != other.getClass()) {
         return false;
      }
      InventoryTransferAnimation animation = (InventoryTransferAnimation)other;
      Item item = this.stack.getItem();
      ItemStack otherStack = animation.stack;
      return Objects.equals(item, otherStack.getItem()) && Objects.equals(this.destination, animation.destination);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.stack.getItem(), this.destination);
   }

}

