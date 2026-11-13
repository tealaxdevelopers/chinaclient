package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.utils.animations.AnimatedText;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.text.Text;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class InformationComponent implements IHudComponent {

    private List<PotionEntry> potionEntries = new ArrayList<>();
    private final Map<String, AnimatedText> infoAnims = new HashMap<>();

    private record PotionEntry(String text, Sprite sprite, Color color) {}
    private record InfoEntry(String key, String text) {}

    @Override
    public void onTick(HUDModule hud) {
        if (mc.player == null || mc.world == null) return;
        potionEntries.clear();

        if (hud.potions.getValue()) {
            Comparator<StatusEffectInstance> widthComparator = Comparator.comparingInt(e -> -TraceWare.FONT_MANAGER.getWidth(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)));
            Comparator<StatusEffectInstance> alphabeticalComparator = Comparator.comparing(e -> e.getEffectType().value().getName().getString());

            List<StatusEffectInstance> effects = mc.player.getStatusEffects().stream()
                    .sorted(hud.potionSorting.getValue().equalsIgnoreCase("Width") ? widthComparator : alphabeticalComparator)
                    .toList();

            for (StatusEffectInstance effect : effects) {
                String text = effect.getEffectType().value().getName().getString() + " " + (effect.getAmplifier() + 1) + " " + net.minecraft.util.Formatting.WHITE + StatusEffectUtil.getDurationText(effect, 1.0F, mc.world.getTickManager().getTickRate()).getString().replace(Text.translatable("effect.duration.infinite").getString(), "**:**");
                Sprite sprite = hud.potionIcons.getValue() ? mc.getStatusEffectSpriteManager().getSprite(effect.getEffectType()) : null;
                Color color = hud.potionColor.getValue().equalsIgnoreCase("Vanilla") ? new Color(effect.getEffectType().value().getColor()) : hud.potionColor.getValue().equalsIgnoreCase("Enhanced") ? (EntityUtils.POTION_COLORS.containsKey(effect.getEffectType().value()) ? EntityUtils.POTION_COLORS.get(effect.getEffectType().value()) : new Color(effect.getEffectType().value().getColor())) : null;
                potionEntries.add(new PotionEntry(text, sprite, color));
            }
        }
    }

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null) return;
        MatrixStack matrices = event.getMatrices();
        int offset = 0;
        float chatOffset = hud.informationChatOffset.getValue() ? hud.chatOffset : 0;

        if (hud.health.getValue()) {
            String text = ColorUtils.getHealthColor(mc.player.getHealth() + mc.player.getAbsorptionAmount()) + new DecimalFormat("0").format(mc.player.getHealth() + mc.player.getAbsorptionAmount());
            TraceWare.FONT_MANAGER.drawTextWithOutline(event.getContext(), text, mc.getWindow().getScaledWidth() / 2 - TraceWare.FONT_MANAGER.getWidth(text) / 2, mc.getWindow().getScaledHeight() / 2 + 16, Color.WHITE, Color.BLACK);
        }

        for (PotionEntry entry : potionEntries) {
            if (entry.sprite() != null) {
                matrices.push();
                matrices.translate(mc.getWindow().getScaledWidth() - 2 - TraceWare.FONT_MANAGER.getWidth(entry.text()) - TraceWare.FONT_MANAGER.getHeight() - 2, mc.getWindow().getScaledHeight() - chatOffset - 2 - TraceWare.FONT_MANAGER.getHeight() - (TraceWare.FONT_MANAGER.getHeight() * offset) - 1, 0);
                event.getContext().drawSpriteStretched(RenderLayer::getGuiTextured, entry.sprite(), 0, 0, TraceWare.FONT_MANAGER.getHeight(), TraceWare.FONT_MANAGER.getHeight());
                matrices.pop();
            }
            hud.drawText(event.getContext(), entry.text(), mc.getWindow().getScaledWidth() - 2 - TraceWare.FONT_MANAGER.getWidth(entry.text()), mc.getWindow().getScaledHeight() - chatOffset - 2 - TraceWare.FONT_MANAGER.getHeight() - (TraceWare.FONT_MANAGER.getHeight() * offset), hud.potionColor.getValue().equals("Client") && hud.colorMode.getValue().equals("Rainbow") && hud.rainbowMode.getValue().equals("Horizontal"), entry.color());
            offset++;
        }

        List<InfoEntry> entries = new ArrayList<>();
        if (hud.ping.getValue()) entries.add(new InfoEntry("ping", hud.getPrimary() + "Ping " + hud.getSecondary() + TraceWare.SERVER_MANAGER.getPing() + "ms"));
        if (hud.fps.getValue()) entries.add(new InfoEntry("fps", hud.getPrimary() + "FPS " + hud.getSecondary() + TraceWare.RENDER_MANAGER.getFps()));
        if (hud.durability.getValue() && mc.player.getMainHandStack().isDamageable()) {
            int maxDamage = mc.player.getMainHandStack().getMaxDamage(), damage = mc.player.getMainHandStack().getDamage();
            entries.add(new InfoEntry("durability", hud.getPrimary() + "Durability " + hud.getSecondary() + (maxDamage - damage)));
        }
        if (!hud.speed.getValue().equalsIgnoreCase("None"))
            entries.add(new InfoEntry("speed", hud.getPrimary() + "Speed " + hud.getSecondary() + new DecimalFormat("0.00").format(EntityUtils.getSpeed(mc.player, hud.speed.getValue().equalsIgnoreCase("Meters") ? EntityUtils.SpeedUnit.METERS : EntityUtils.SpeedUnit.KILOMETERS)) + (hud.speed.getValue().equalsIgnoreCase("Meters") ? "m/s" : "km/h")));
        if (hud.serverBrand.getValue()) entries.add(new InfoEntry("serverBrand", hud.getPrimary() + "Brand " + hud.getSecondary() + TraceWare.SERVER_MANAGER.getServerBrand()));
        float tickRate = TraceWare.SERVER_MANAGER.getTickRate();
        if (hud.tps.getValue()) entries.add(new InfoEntry("tps", hud.getPrimary() + "TPS " + hud.getSecondary() + (tickRate > 19.79 ? "20.00" : new DecimalFormat("00.00").format(tickRate))));

        Set<String> visibleKeys = new HashSet<>();
        for (InfoEntry e : entries) visibleKeys.add(e.key());

        for (String key : visibleKeys) {
            AnimatedText anim = infoAnims.computeIfAbsent(key, k -> new AnimatedText(300, Easing.Method.EASE_OUT_CUBIC));
            String text = entries.stream().filter(e -> e.key().equals(key)).findFirst().map(InfoEntry::text).orElse("");
            float width = TraceWare.FONT_MANAGER.getWidth(text);
            anim.update(text, true, width);
        }

        List<AnimatedText> renderList = new ArrayList<>();
        Iterator<Map.Entry<String, AnimatedText>> it = infoAnims.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, AnimatedText> entry = it.next();
            String key = entry.getKey();
            AnimatedText anim = entry.getValue();
            if (!visibleKeys.contains(key)) {
                anim.update(anim.getLastText(), false, TraceWare.FONT_MANAGER.getWidth(anim.getLastText()));
                if (!anim.shouldRender()) {
                    it.remove();
                    continue;
                }
            }
            renderList.add(anim);
        }

        renderList.sort(Comparator.comparingInt(a -> -TraceWare.FONT_MANAGER.getWidth(a.getLastText())));

        for (AnimatedText anim : renderList) {
            float textWidth = TraceWare.FONT_MANAGER.getWidth(anim.getLastText());
            float animOffset = anim.getRightOffset(textWidth);
            float x = mc.getWindow().getScaledWidth() - 2 - animOffset;
            float y = mc.getWindow().getScaledHeight() - chatOffset - 2 - TraceWare.FONT_MANAGER.getHeight() + (offset * -TraceWare.FONT_MANAGER.getHeight());

            if (anim.getLastText().startsWith("Durability") && anim.isVisible()) {
                int maxDamage = mc.player.getMainHandStack().getMaxDamage(), damage = mc.player.getMainHandStack().getDamage();
                String label = hud.getPrimary() + "Durability ";
                String value = String.valueOf(maxDamage - damage);
                hud.drawText(event.getContext(), label, x, y, hud.informationSync.getValue() ? null : new Color(170, 170, 170));
                hud.drawText(event.getContext(), value, x + TraceWare.FONT_MANAGER.getWidth(label), y, false, new Color(1.0f - ((maxDamage - damage) / (float) maxDamage), (maxDamage - damage) / (float) maxDamage, 0));
            } else {
                hud.drawText(event.getContext(), anim.getLastText(), x, y, hud.informationSync.getValue() ? null : new Color(170, 170, 170));
            }
            offset++;
        }
    }
}