package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.utils.animations.Animation;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.awt.Color;
import java.util.*;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class ArmorWarnerComponent implements IHudComponent {

    private final Map<Integer, WarningEntry> warnings = new LinkedHashMap<>();

    private static class WarningEntry {
        public final int slot;
        public String text;
        public boolean active;
        public Animation yAnim;
        public Animation slideAnim;
        public boolean soundPlayed;

        public WarningEntry(int slot) {
            this.slot = slot;
            this.yAnim = new Animation(0.0f, 0.0f, 250, Easing.Method.EASE_OUT_CUBIC);
            this.slideAnim = new Animation(0.0f, 0.0f, 300, Easing.Method.EASE_OUT_CUBIC);
            this.active = true;
            this.soundPlayed = false;
        }
    }

    @Override
    public void onTick(HUDModule hud) {
        if (mc.player == null || mc.world == null) return;
        if (!hud.armorWarner.getValue()) {
            warnings.clear();
            return;
        }

        int threshold = hud.armorWarnerThreshold.getValue().intValue();
        Set<Integer> currentLowSlots = new HashSet<>();

        int slot = 0;
        for (ItemStack stack : mc.player.getArmorItems()) {
            if (!stack.isEmpty() && stack.isDamageable()) {
                int max = stack.getMaxDamage();
                int damage = stack.getDamage();
                float percent = ((float)(max - damage) / max) * 100f;
                if (percent <= threshold) {
                    currentLowSlots.add(slot);
                    WarningEntry entry = warnings.computeIfAbsent(slot, k -> new WarningEntry(k));
                    entry.text = stack.getName().getString() + " is at " + (int) percent + "%";
                    if (!entry.active) {
                        entry.active = true;
                        entry.soundPlayed = false;
                    }
                    if (!entry.soundPlayed && hud.armorWarnerSound.getValue()) {
                        mc.world.playSound(mc.player, mc.player.getBlockPos(),
                                SoundEvents.ENTITY_ARROW_HIT_PLAYER, SoundCategory.PLAYERS, 1.0F, 1.0F);
                        entry.soundPlayed = true;
                    }
                }
            }
            slot++;
        }

        for (WarningEntry entry : warnings.values()) {
            if (!currentLowSlots.contains(entry.slot)) {
                entry.active = false;
                entry.soundPlayed = false;
            }
            entry.slideAnim.get(entry.active ? 1.0f : 0.0f);
        }

        int index = 0;
        for (WarningEntry entry : warnings.values()) {
            if (entry.active) {
                float targetY = index * (TraceWare.FONT_MANAGER.getHeight() + 2);
                entry.yAnim.get(targetY);
                index++;
            }
        }
    }

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!hud.armorWarner.getValue()) return;

        List<WarningEntry> renderList = new ArrayList<>();
        for (WarningEntry entry : warnings.values()) {
            if (entry.slideAnim.get() > 0.001f || entry.active) {
                renderList.add(entry);
            }
        }
        if (renderList.isEmpty()) return;

        renderList.sort(Comparator.comparingDouble(e -> e.yAnim.get()));

        float baseY = 6 + TraceWare.FONT_MANAGER.getHeight() + 2;
        final float slideDistance = 30f;

        for (WarningEntry entry : renderList) {
            float stackY = baseY + entry.yAnim.get();
            float slideProgress = entry.slideAnim.get();
            float y = stackY + (1f - slideProgress) * (-slideDistance);

            float textWidth = TraceWare.FONT_MANAGER.getWidth(entry.text);
            float x = mc.getWindow().getScaledWidth() / 2f - textWidth / 2f;

            hud.drawText(event.getContext(), entry.text, x, y, false, Color.RED);
        }
    }
}