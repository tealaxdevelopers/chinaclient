package me.itsmahir.traceware.client.modules.impl.visuals.esp.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.HoleUtils;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HoleESPComponent extends ESPComponent {

    public NumberSetting range;
    public BooleanSetting asynchronous;
    public BooleanSetting doubleHoles;
    public BooleanSetting quadHoles;
    public BooleanSetting fade;

    public ModeSetting fill;
    public NumberSetting fillHeight;
    public ModeSetting outline;
    public NumberSetting outlineHeight;
    public ModeSetting decorator;

    public CategorySetting bedrockColorsCategory;
    public ColorSetting bedrockFillColor;
    public ColorSetting bedrockOutlineColor;

    public CategorySetting mixedColorsCategory;
    public ColorSetting mixedFillColor;
    public ColorSetting mixedOutlineColor;

    public CategorySetting obsidianColorsCategory;
    public ColorSetting obsidianFillColor;
    public ColorSetting obsidianOutlineColor;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<HoleUtils.Hole> holes = Collections.synchronizedList(new ArrayList<>());

    public HoleESPComponent(ESPModule module) {
        super(module, "Hole", "The category that contains the settings for the hole ESP component.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        range = new NumberSetting("Hole Range", "Range", "The maximum range at which holes will be rendered.", vis, 10.0, 1.0, 50.0);
        asynchronous = new BooleanSetting("Hole Asynchronous", "Asynchronous", "Performs calculations on separate threads.", vis, true);
        doubleHoles = new BooleanSetting("Hole Double Holes", "DoubleHoles", "Whether or not to render the ESP on double holes.", vis, true);
        quadHoles = new BooleanSetting("Hole Quad Holes", "QuadHoles", "Whether or not to render the ESP on quad holes.", vis, true);
        fade = new BooleanSetting("Hole Fade", "Fade", "Fades the holes in and out based on your distance to them.", vis, false);

        fill = new ModeSetting("Hole Fill", "Fill", "The mode for the fill rendering on the hole boxes.", vis, "Normal", new String[]{"None", "Normal", "Gradient"});
        fillHeight = new NumberSetting("Hole Fill Height", "Height", "The height of the fill rendering on the holes.", vis, 1.0, -2.0, 2.0);
        outline = new ModeSetting("Hole Outline", "Outline", "The mode for the outline rendering on the hole boxes.", vis, "Normal", new String[]{"None", "Normal", "Gradient"});
        outlineHeight = new NumberSetting("Hole Outline Height", "Height", "The height of the outline rendering on the holes.", vis, 1.0, -2.0, 2.0);
        decorator = new ModeSetting("Hole Decorator", "Decorator", "The decoration mode for holes.", vis, "None", new String[]{"None", "Cross"});

        bedrockColorsCategory = new CategorySetting("Bedrock", "Bedrock", "The category that contains the settings for coloring of bedrock holes.", vis);
        bedrockFillColor = new ColorSetting("Hole Bedrock Fill Color", "Fill", "The color for the fill rendering on bedrock holes.", new CategorySetting.Visibility(bedrockColorsCategory), new ColorSetting.Color(new Color(0, 255, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        bedrockOutlineColor = new ColorSetting("Hole Bedrock Outline Color", "Outline", "The color for the outline rendering on bedrock holes.", new CategorySetting.Visibility(bedrockColorsCategory), new ColorSetting.Color(new Color(0, 255, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        mixedColorsCategory = new CategorySetting("Mixed", "Mixed", "The category that contains the settings for coloring of mixed holes.", vis);
        mixedFillColor = new ColorSetting("Hole Mixed Fill Color", "Fill", "The color for the fill rendering on mixed holes.", new CategorySetting.Visibility(mixedColorsCategory), new ColorSetting.Color(new Color(255, 255, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        mixedOutlineColor = new ColorSetting("Hole Mixed Outline Color", "Outline", "The color for the outline rendering on mixed holes.", new CategorySetting.Visibility(mixedColorsCategory), new ColorSetting.Color(new Color(255, 255, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        obsidianColorsCategory = new CategorySetting("Obsidian", "Obsidian", "The category that contains the settings for coloring of obsidian holes.", vis);
        obsidianFillColor = new ColorSetting("Hole Obsidian Fill Color", "Fill", "The color for the fill rendering on obsidian holes.", new CategorySetting.Visibility(obsidianColorsCategory), new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        obsidianOutlineColor = new ColorSetting("Hole Obsidian Outline Color", "Outline", "The color for the outline rendering on obsidian holes.", new CategorySetting.Visibility(obsidianColorsCategory), new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        module.addSetting(range);
        module.addSetting(asynchronous);
        module.addSetting(doubleHoles);
        module.addSetting(quadHoles);
        module.addSetting(fade);
        module.addSetting(fill);
        module.addSetting(fillHeight);
        module.addSetting(outline);
        module.addSetting(outlineHeight);
        module.addSetting(decorator);

        module.addSetting(bedrockColorsCategory);
        module.addSetting(bedrockFillColor);
        module.addSetting(bedrockOutlineColor);

        module.addSetting(mixedColorsCategory);
        module.addSetting(mixedFillColor);
        module.addSetting(mixedOutlineColor);

        module.addSetting(obsidianColorsCategory);
        module.addSetting(obsidianFillColor);
        module.addSetting(obsidianOutlineColor);
    }

    @Override
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        List<BlockPos> sphere = new ArrayList<>();
        for (int i = 0; i < TraceWare.WORLD_MANAGER.getRadius(range.getValue().doubleValue()); i++) {
            sphere.add(mc.player.getBlockPos().add(TraceWare.WORLD_MANAGER.getOffset(i)));
        }

        Runnable runnable = () -> {
            List<HoleUtils.Hole> holes = new ArrayList<>();
            for (BlockPos position : sphere) {
                HoleUtils.Hole singleHole = HoleUtils.getSingleHole(position, 0);
                if (singleHole != null) {
                    holes.add(singleHole);
                    continue;
                }

                if (doubleHoles.getValue()) {
                    HoleUtils.Hole doubleHole = HoleUtils.getDoubleHole(position, 0);
                    if (doubleHole != null) {
                        holes.add(doubleHole);
                        continue;
                    }
                }

                if (quadHoles.getValue()) {
                    HoleUtils.Hole quadHole = HoleUtils.getQuadHole(position, 0);
                    if (quadHole != null) {
                        holes.add(quadHole);
                    }
                }
            }

            synchronized (this.holes) {
                this.holes.clear();
                this.holes.addAll(holes);
            }
        };

        if (asynchronous.getValue()) executor.submit(runnable);
        else runnable.run();
    }

    @Override
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;

        synchronized (holes) {
            if (holes.isEmpty()) return;

            for (HoleUtils.Hole hole : holes) {
                Box filledBox = new Box(hole.box().minX, hole.box().minY, hole.box().minZ, hole.box().maxX, hole.box().minY + fillHeight.getValue().doubleValue(), hole.box().maxZ);
                Box outlinedBox = new Box(hole.box().minX, hole.box().minY, hole.box().minZ, hole.box().maxX, hole.box().minY + outlineHeight.getValue().doubleValue(), hole.box().maxZ);

                if (fill.getValue().equalsIgnoreCase("Normal"))
                    Renderer3D.renderBox(event.getMatrices(), filledBox, getFillColor(hole));
                if (fill.getValue().equalsIgnoreCase("Gradient"))
                    Renderer3D.renderGradientBox(event.getMatrices(), filledBox, fillHeight.getValue().floatValue() < 0.0f ? getFillColor(hole) : new Color(0, 0, 0, 0), fillHeight.getValue().floatValue() < 0.0f ? new Color(0, 0, 0, 0) : getFillColor(hole));

                if (outline.getValue().equalsIgnoreCase("Normal"))
                    Renderer3D.renderBoxOutline(event.getMatrices(), outlinedBox, getOutlineColor(hole));
                if (outline.getValue().equalsIgnoreCase("Gradient"))
                    Renderer3D.renderGradientBoxOutline(event.getMatrices(), outlinedBox, outlineHeight.getValue().floatValue() < 0.0f ? getOutlineColor(hole) : new Color(0, 0, 0, 0), outlineHeight.getValue().floatValue() < 0.0f ? new Color(0, 0, 0, 0) : getOutlineColor(hole));

                // Render cross decorator
                if (decorator.getValue().equalsIgnoreCase("Cross")) {
                    renderCross(event, hole);
                }
            }
        }
    }

    private void renderCross(RenderWorldEvent event, HoleUtils.Hole hole) {
        Color crossColor = getOutlineColor(hole);
        double y = hole.box().minY + 0.01; // Slightly above ground to prevent z-fighting
        
        // Calculate how many 1x1 sections the hole has
        int width = (int) (hole.box().maxX - hole.box().minX);
        int length = (int) (hole.box().maxZ - hole.box().minZ);
        
        // Render a cross for each 1x1 section
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                double minX = hole.box().minX + x;
                double minZ = hole.box().minZ + z;
                double maxX = minX + 1.0;
                double maxZ = minZ + 1.0;
                
                // Draw X from corner to corner
                // Line 1: Bottom-left to top-right
                Renderer3D.renderLine(event.getMatrices(), 
                    new net.minecraft.util.math.Vec3d(minX, y, minZ), 
                    new net.minecraft.util.math.Vec3d(maxX, y, maxZ), 
                    crossColor);
                
                // Line 2: Bottom-right to top-left
                Renderer3D.renderLine(event.getMatrices(), 
                    new net.minecraft.util.math.Vec3d(maxX, y, minZ), 
                    new net.minecraft.util.math.Vec3d(minX, y, maxZ), 
                    crossColor);
            }
        }
    }

    @Override
    public int getCount() {
        return holes.size();
    }

    private Color getFillColor(HoleUtils.Hole hole) {
        Color color = switch (hole.safety()) {
            case BEDROCK -> bedrockFillColor.getColor();
            case MIXED -> mixedFillColor.getColor();
            default -> obsidianFillColor.getColor();
        };
        if (!fade.getValue()) return color;

        return ColorUtils.getColor(color, (int) (color.getAlpha() * getEasing(hole)));
    }

    private Color getOutlineColor(HoleUtils.Hole hole) {
        Color color = switch (hole.safety()) {
            case BEDROCK -> bedrockOutlineColor.getColor();
            case MIXED -> mixedOutlineColor.getColor();
            default -> obsidianOutlineColor.getColor();
        };
        if (!fade.getValue()) return color;

        return ColorUtils.getColor(color, (int) (color.getAlpha() * getEasing(hole)));
    }

    private float getEasing(HoleUtils.Hole hole) {
        float scale = (float) (1.0f - MathHelper.clamp(Math.sqrt(mc.player.squaredDistanceTo(hole.box().getCenter())) / range.getValue().doubleValue(), 0.0f, 1.0f));
        return Easing.ease(scale, Easing.Method.EASE_OUT_CUBIC);
    }
}