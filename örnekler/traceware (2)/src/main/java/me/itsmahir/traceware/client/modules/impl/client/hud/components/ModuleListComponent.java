package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.utils.animations.Animation;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class ModuleListComponent implements IHudComponent {

    private List<HUDModule.ModuleEntry> moduleEntries = new ArrayList<>();
    private final Animation potionsAnimation = new Animation(300, Easing.Method.EASE_OUT_CUBIC);

    @Override
    public void onTick(HUDModule hud) {
        if (mc.player == null || mc.world == null) return;
        if (!hud.moduleList.getValue()) return;

        Comparator<Module> widthComparator = Comparator.comparingInt(m -> -TraceWare.FONT_MANAGER.getWidth(hud.getModuleText(m)));
        Comparator<Module> alphabeticalComparator = Comparator.comparing(Module::getName);

        List<HUDModule.ModuleEntry> entries = new ArrayList<>();
        List<Module> modules = TraceWare.MODULE_MANAGER.getModules().stream()
                .filter(module -> module.isToggled() || module.getAnimationOffset().get() > 0)
                .filter(module -> module.drawn.getValue())
                .sorted(hud.moduleListSorting.getValue().equalsIgnoreCase("Width") ? widthComparator : alphabeticalComparator)
                .toList();

        for (Module module : modules) {
            entries.add(new HUDModule.ModuleEntry(module, hud.getModuleText(module)));
        }
        moduleEntries = entries;
    }

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!hud.moduleList.getValue()) return;

        float potionOffset = potionsAnimation.get(!hud.vanillaPotions.getValue().equalsIgnoreCase("Move") || mc.player.getStatusEffects().isEmpty() ? 0 : (EntityUtils.hasNegativeEffects(mc.player) ? 51 : 25));

        int index = 0;
        for (HUDModule.ModuleEntry entry : moduleEntries) {
            float textWidth = TraceWare.FONT_MANAGER.getWidth(entry.text());
            float x = mc.getWindow().getScaledWidth() - (entry.module().getAnimationOffset().get(entry.module().isToggled() ? textWidth + 2 : 0));
            float y = 2 + potionOffset + (index * TraceWare.FONT_MANAGER.getHeight());

            float rightEdge  = mc.getWindow().getScaledWidth();
            float leftEdge = x - 1;

            float topEdge = index == 0 ? 0 : y;

            float bottomEdge = y + TraceWare.FONT_MANAGER.getHeight();

            if (hud.background.getValue()) {
                event.getContext().fill((int) leftEdge, (int) topEdge, (int) rightEdge, (int) bottomEdge, 0x60000000);
            }

            if (hud.line.getValue()) {
                Color lineColorObj = hud.getModuleColor(entry.module(), y);
                int lineColor = lineColorObj.getRGB();
                event.getContext().fill((int) rightEdge - 1, (int) topEdge, (int) rightEdge, (int) bottomEdge, lineColor);
            }

            hud.drawModuleText(entry.module(), event.getContext(), entry.text(), x, y);
            index++;
        }
    }
}