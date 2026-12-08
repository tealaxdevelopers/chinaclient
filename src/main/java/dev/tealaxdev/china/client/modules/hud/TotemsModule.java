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
   private ItemStack totemStack;
   private final Setting<Boolean> whiteSetting;
   private final Setting<Boolean> lockSetting;

   @Override
   public float[] calculateDimensions() {
      float[] dimensions = new float[2];
      dimensions[0] = 16.0F;
      dimensions[1] = 16.0F;
      return dimensions;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      // Lock freezes the displayed count until it is unlocked again.
      if (this.lockSetting.getValue() && this.totemStack != null) {
         return;
      }
      LocalPlayer localPlayer = ClientAccess.cnclientMinecraft.player;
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
      if (this.totemStack != null) {
         ItemStack stackForEmptyCheck = this.totemStack;
         if (stackForEmptyCheck.getCount() != 0) {
            ItemStack stackToRender = this.totemStack;

            GuiDrawUtils.drawItem(
               poses, stackToRender, 0.0F, 0.0F, -150.0F, true
            );
            ItemStack stackForOverlayCheck = this.totemStack;
            if (stackForOverlayCheck.getCount() > 1) {
               int totemCount = this.totemStack.getCount();
               String countText = String.valueOf(totemCount);
               poses.pushPose();

               double textDepth = 0.1D;
               double textTranslateY = 0.0;
               double textTranslateX = 0.0;
               poses.translate(textTranslateX, textTranslateY, textDepth);
               FontRenderer font = FontRenderer.INSTANCE;

               float textX = 17.0F
                  - FontRenderer.INSTANCE.getWidth(countText);
               float textY = 9.0F;
               Setting<Boolean> whiteOption = this.whiteSetting;
               Boolean useWhite = whiteOption.getValue();
               Color textColor;
               if (useWhite) {
                  textColor = Color.white;
               } else {

                  textColor = this.getHudColor(9.0F);
               }

               font.drawWithShadow(poses, countText, textX, textY, textColor);
               poses.popPose();
            }

            return;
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
