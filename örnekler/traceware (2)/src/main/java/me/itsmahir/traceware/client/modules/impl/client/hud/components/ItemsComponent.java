package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.GameMode;

import java.awt.*;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class ItemsComponent implements IHudComponent {

    @Override
    public void onTick(HUDModule hud) {}

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null) return;
        MatrixStack matrices = event.getMatrices();

        if (hud.armor.getValue()) {
            int offset = 0;
            for (ItemStack stack : mc.player.getArmorItems()) {
                if (stack.isEmpty()) continue;
                int wateroffset = (mc.player.isSubmergedInWater() || mc.player.getAir() < mc.player.getMaxAir()) ? 10 : 0;
                int x = mc.getWindow().getScaledWidth() / 2 + 69 - (18 * offset);
                int y = mc.getWindow().getScaledHeight() - 55 - wateroffset;

                event.getContext().drawItem(stack, x, y);
                event.getContext().drawStackOverlay(mc.textRenderer, stack, x, y);

                int damage = stack.getDamage();
                int maxDamage = stack.getMaxDamage();

                if (hud.armorDurability.getValue().equalsIgnoreCase("Percentage") || hud.armorDurability.getValue().equalsIgnoreCase("Both") && maxDamage > 0) {
                    String durabilityMode = hud.armorDurability.getValue();
                    int percent = ((maxDamage - damage) * 100) / maxDamage;
                    Color color = new Color(1.0f - ((maxDamage - damage) / (float) maxDamage), (maxDamage - damage) / (float) maxDamage, 0);

                    if (durabilityMode.equalsIgnoreCase("Percentage")) {
                        int textX = mc.getWindow().getScaledWidth() / 2 + 70 - (18 * offset);
                        int textY = mc.getWindow().getScaledHeight() - 58 - wateroffset - 5;
                        hud.drawText(event.getContext(), String.valueOf(percent), textX, textY, false, color);
                    } else {
                        matrices.push();
                        matrices.scale(0.625f, 0.625f, 0.625f);
                        int scaledX = (int) (((mc.getWindow().getScaledWidth() >> 1) + 70 - (18 * offset)) * 1.6F);
                        int scaledY = (int) ((mc.getWindow().getScaledHeight() - 58 - wateroffset) * 1.6F - 5);
                        hud.drawText(event.getContext(), percent + "%", scaledX, scaledY, false, color);
                        matrices.pop();
                    }
                }
                offset++;
            }
        }

        if (hud.totemCounter.getValue()) {
            int totems = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
            if (totems > 0) {
                ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
                int x = (mc.getWindow().getScaledWidth() / 2) - 9;
                int y = mc.getWindow().getScaledHeight() - 55 - ((mc.player.isSubmergedInWater() && mc.interactionManager.getCurrentGameMode() != GameMode.CREATIVE) ? 10 : 0);
                event.getContext().drawItem(stack, x, y);
                event.getContext().drawStackOverlay(mc.textRenderer, stack, x, y, String.valueOf(totems));
            }
        }

        boolean renderedXpCounter = false;
        if (hud.xpCounter.getValue()) {
            int experienceBottles = mc.player.getInventory().count(Items.EXPERIENCE_BOTTLE);
            if (experienceBottles > 0) {
                ItemStack stack = new ItemStack(Items.EXPERIENCE_BOTTLE);
                float x = (mc.getWindow().getScaledWidth() / 2) + 106;
                float y = mc.getWindow().getScaledHeight() - 20 - (hud.counterChatOffset.getValue() ? hud.chatOffset : 0);
                matrices.push();
                matrices.translate(x, y, 0);
                event.getContext().drawItem(stack, 0, 0);
                event.getContext().drawStackOverlay(mc.textRenderer, stack, 0, 0, String.valueOf(experienceBottles));
                matrices.pop();
                renderedXpCounter = true;
            }
        }

        if (hud.crystalCounter.getValue()) {
            int crystals = mc.player.getInventory().count(Items.END_CRYSTAL);
            if (crystals > 0) {
                ItemStack stack = new ItemStack(Items.END_CRYSTAL);
                float x = (mc.getWindow().getScaledWidth() / 2) + 106;
                float y = mc.getWindow().getScaledHeight() - (renderedXpCounter ? 40 : 20) - (hud.counterChatOffset.getValue() ? hud.chatOffset : 0);
                matrices.push();
                matrices.translate(x, y, 0);
                event.getContext().drawItem(stack, 0, 0);
                event.getContext().drawStackOverlay(mc.textRenderer, stack, 0, 0, String.valueOf(crystals));
                matrices.pop();
            }
        }
    }
}