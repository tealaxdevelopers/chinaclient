package me.itsmahir.traceware.client.modules.impl.visuals.esp.components;

import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VoidESPComponent extends ESPComponent {

    public NumberSetting range;
    public BooleanSetting asynchronous;

    public ModeSetting fill;
    public NumberSetting fillHeight;
    public ColorSetting fillColor;

    public ModeSetting outline;
    public NumberSetting outlineHeight;
    public ColorSetting outlineColor;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<BlockPos> positions = Collections.synchronizedList(new ArrayList<>());

    public VoidESPComponent(ESPModule module) {
        super(module, "Void", "The category that contains the settings for the void ESP component.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        range = new NumberSetting("Void Range", "Range", "The maximum range at which void blocks will be rendered.", vis, 10.0, 1.0, 50.0);
        asynchronous = new BooleanSetting("Void Asynchronous", "Asynchronous", "Performs calculations on separate threads.", vis, true);

        fill = new ModeSetting("Void Fill", "Fill", "The mode for the fill rendering on the void blocks.", vis, "Normal", new String[]{"None", "Normal", "Gradient"});
        fillHeight = new NumberSetting("Void Fill Height", "Height", "The height of the fill rendering on the void blocks.", vis, 1.0, 0.0, 2.0);
        fillColor = new ColorSetting("Void Fill Color", "Color", "The color for the fill rendering on the void blocks.", vis, new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));

        outline = new ModeSetting("Void Outline", "Outline", "The mode for the outline rendering on the void blocks.", vis, "Normal", new String[]{"None", "Normal", "Gradient"});
        outlineHeight = new NumberSetting("Void Outline Height", "Height", "The height of the outline rendering on the void blocks.", vis, 1.0, 0.0, 2.0);
        outlineColor = new ColorSetting("Void Outline Color", "Color", "The color for the outline rendering on the void blocks.", vis, new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        module.addSetting(range);
        module.addSetting(asynchronous);
        module.addSetting(fill);
        module.addSetting(fillHeight);
        module.addSetting(fillColor);
        module.addSetting(outline);
        module.addSetting(outlineHeight);
        module.addSetting(outlineColor);
    }

    @Override
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        Runnable runnable = () -> {
            List<BlockPos> positions = new ArrayList<>();
            for (int x = (int) (mc.player.getX() - range.getValue().intValue()); x < mc.player.getX() + range.getValue().intValue(); x++) {
                for (int z = (int) (mc.player.getZ() - range.getValue().intValue()); z < mc.player.getZ() + range.getValue().intValue(); z++) {
                    BlockPos position = BlockPos.ofFloored(x, mc.world.getBottomY(), z);
                    if (mc.world.getBlockState(position).getBlock() == Blocks.BEDROCK) continue;
                    if (!mc.world.getWorldBorder().contains(position)) continue;

                    positions.add(position);
                }
            }

            synchronized (this.positions) {
                this.positions.clear();
                this.positions.addAll(positions);
            }
        };

        if (asynchronous.getValue()) executor.submit(runnable);
        else runnable.run();
    }

    @Override
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;

        synchronized (positions) {
            if (positions.isEmpty()) return;

            for (BlockPos position : positions) {
                Box box = new Box(position);

                Box filledBox = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + fillHeight.getValue().doubleValue(), box.maxZ);
                Box outlinedBox = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + outlineHeight.getValue().doubleValue(), box.maxZ);

                if (fill.getValue().equalsIgnoreCase("Normal"))
                    Renderer3D.renderBox(event.getMatrices(), filledBox, fillColor.getColor());
                if (fill.getValue().equalsIgnoreCase("Gradient"))
                    Renderer3D.renderGradientBox(event.getMatrices(), filledBox, fillHeight.getValue().floatValue() < 0.0f ? fillColor.getColor() : new Color(0, 0, 0, 0), fillHeight.getValue().floatValue() < 0.0f ? new Color(0, 0, 0, 0) : fillColor.getColor());

                if (outline.getValue().equalsIgnoreCase("Normal"))
                    Renderer3D.renderBoxOutline(event.getMatrices(), outlinedBox, outlineColor.getColor());
                if (outline.getValue().equalsIgnoreCase("Gradient"))
                    Renderer3D.renderGradientBoxOutline(event.getMatrices(), outlinedBox, outlineHeight.getValue().floatValue() < 0.0f ? outlineColor.getColor() : new Color(0, 0, 0, 0), outlineHeight.getValue().floatValue() < 0.0f ? new Color(0, 0, 0, 0) : outlineColor.getColor());
            }
        }
    }

    @Override
    public int getCount() {
        return positions.size();
    }
}