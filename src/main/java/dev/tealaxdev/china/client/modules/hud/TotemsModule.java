package dev.tealaxdev.china.client.modules.hud;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.render.GuiDrawUtils;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.utils.inventory.InventoryUtils;
import dev.tealaxdev.china.client.render.ResizableHudWidgetRenderer;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.awt.Color;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemsModule extends HudWidgetModule {
   private static final float ICON_SIZE = 16.0F;
   // Keeps the count above the icon and clear of its shadow.
   private static final float TEXT_GAP = 2.0F;
   private ItemStack totemStack;
   private final Setting<Boolean> whiteSetting;
   private final Setting<Boolean> lockSetting;

   private String getCountText() {
      if (this.totemStack == null || this.totemStack.getCount() <= 1) {
         return "";
      }
      return String.valueOf(this.totemStack.getCount());
   }

   @Override
   public float[] calculateDimensions() {
      FontRenderer font = FontRenderer.INSTANCE;
      // Reserve the text strip so the HUD layout, editor preview and mouse
      // bounds all match what renderContent actually draws.
      float textWidth = font.getWidth(this.getCountText());
      float[] dimensions = new float[2];
      dimensions[0] = Math.max(ICON_SIZE, textWidth);
      dimensions[1] = font.getHeight() + TEXT_GAP + ICON_SIZE;
      return dimensions;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      // Lock freezes the displayed count until it is unlocked again.
      if (this.lockSetting.getValue() && this.totemStack != null) {
         return;
      }
      LocalPlayer localPlayer = ClientAccess.mc().player;
      // The tick event can still arrive while the player is being torn down
      // (disconnect/world switch); never let it throw an NPE.
      if (localPlayer == null) {
         return;
      }
      if (!localPlayer.isSpectator()) {
         this.totemStack = new ItemStack(
            Items.TOTEM_OF_UNDYING,
            InventoryUtils.countItems((Predicate<ItemStack>)candidateStack -> {
               Item totemItemForMatch = Items.TOTEM_OF_UNDYING;
               return candidateStack.is(totemItemForMatch);
            })
         );
      }
   }

   @Override
   public void renderContent(PoseStack poses) {
      if (this.totemStack == null || this.totemStack.getCount() == 0) {
         return;
      }
      FontRenderer font = FontRenderer.INSTANCE;
      float textHeight = font.getHeight();
      float contentWidth = Math.max(
         ICON_SIZE, font.getWidth(this.getCountText())
      );
      // The icon sits below the reserved text strip; both are centered in the
      // widget box so multi-digit counts never overlap the icon.
      float iconX = (contentWidth - ICON_SIZE) / 2.0F;
      float iconY = textHeight + TEXT_GAP;

      GuiDrawUtils.drawItem(
         poses, this.totemStack, iconX, iconY, -150.0F, true
      );
      if (this.totemStack.getCount() > 1) {
         String countText = String.valueOf(this.totemStack.getCount());
         poses.pushPose();
         try {
            double textDepth = 0.1D;
            poses.translate(0.0, 0.0, textDepth);

            float textX = (contentWidth - font.getWidth(countText)) / 2.0F;
            float textY = 0.0F;
            Color textColor = this.whiteSetting.getValue()
               ? Color.white
               : this.getHudColor(textY);

            font.drawWithShadow(poses, countText, textX, textY, textColor);
         } finally {
            poses.popPose();
         }
      }
   }

   public TotemsModule() {
      super("Totems", new String[0]);

      this.whiteSetting = this.add(new BooleanSetting("White", false));
      this.lockSetting = this.add(new BooleanSetting("Lock", false));
      this.setRenderer(new ResizableHudWidgetRenderer(this));
   }

}
