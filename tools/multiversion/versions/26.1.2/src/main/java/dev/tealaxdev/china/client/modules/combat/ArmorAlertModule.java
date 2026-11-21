package dev.tealaxdev.china.client.modules.combat;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.MinecraftTickEvent;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import java.awt.Color;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorAlertModule extends Module {
   private static final EquipmentSlot[] ARMOR_SLOTS = {
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private final Setting<Integer> percentSetting;
   private final Setting<Boolean> chatSetting;
   private final Setting<Boolean> hudSetting;
   private final Setting<Integer> offsetSetting;
   private final Setting<Color> colorSetting;
   private final boolean[] alerted = new boolean[4];
   private int lowestPercent = 100;

   public ArmorAlertModule() {
      super("ArmorAlert", "Warns you when a piece of armor is about to break.", ModuleCategory.COMBAT, new String[0]);
      this.percentSetting = this.add(new NumberSetting<>("Percent", 20, 1, 100).withUnit("%"));
      this.chatSetting = this.add(new BooleanSetting("Chat", true));
      this.hudSetting = this.add(new BooleanSetting("HUD", true));
      this.offsetSetting = this.add(new NumberSetting<>("Offset", 0, -200, 200));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(0xFFFF5555, true)));
   }

   @EventHandler
   private void onTick(MinecraftTickEvent event) {
      if (this.isWorldUnavailable()) {
         return;
      }
      this.lowestPercent = 100;
      for (int index = 0; index < ARMOR_SLOTS.length; index++) {
         ItemStack stack = ClientAccess.cnclientMinecraft.player.getItemBySlot(ARMOR_SLOTS[index]);
         if (stack.isEmpty() || !stack.isDamageableItem()) {
            this.alerted[index] = false;
            continue;
         }

         int maxDamage = stack.getMaxDamage();
         if (maxDamage <= 0) {
            this.alerted[index] = false;
            continue;
         }
         int percent = (int)((maxDamage - stack.getDamageValue()) / (double)maxDamage * 100.0D);
         if (percent >= this.percentSetting.getValue()) {
            this.alerted[index] = false;
            continue;
         }

         this.lowestPercent = Math.min(this.lowestPercent, percent);
         if (this.chatSetting.getValue() && !this.alerted[index]) {
            String slotName = ARMOR_SLOTS[index].getName();
            ChatUtils.printChat(
               Component.literal("Your " + slotName + " is at " + percent + "%!"),
               ChatUtils.DEFAULT_SIGNATURE
            );
            this.alerted[index] = true;
         }
      }
   }

   @EventHandler
   private void onHudRender(HudRenderEvent.Unconditional event) {
      if (ClientAccess.cnclientMinecraft.screen != null) {
         return;
      }
      if (!this.hudSetting.getValue() || this.lowestPercent >= this.percentSetting.getValue()) {
         return;
      }
      String text = "Low durability (" + this.lowestPercent + "%)";
      float x = (ClientAccess.cnclientMinecraft.getWindow().getGuiScaledWidth() - FontRenderer.INSTANCE.getWidth(text)) / 2.0F;
      float y = ClientAccess.cnclientMinecraft.getWindow().getGuiScaledHeight() / 2.0F + this.offsetSetting.getValue();
      FontRenderer.INSTANCE.drawWithShadow(event.getPoseStack(), Component.literal(text), x, y, this.colorSetting.getValue().getRGB());
   }
}
