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
import me.itsmahir.traceware.api.utils.minecraft.PositionUtils;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

import java.awt.*;
import java.util.ArrayList;

public class PhaseESPComponent extends ESPComponent {

    public ModeSetting fill;
    public NumberSetting fillHeight;
    public ModeSetting outline;
    public NumberSetting outlineHeight;

    public BooleanSetting bedrock;
    public ColorSetting bedrockFillColor;
    public ColorSetting bedrockOutlineColor;
    public BooleanSetting obsidian;
    public ColorSetting obsidianFillColor;
    public ColorSetting obsidianOutlineColor;
    public BooleanSetting air;
    public ColorSetting airFillColor;
    public ColorSetting airOutlineColor;

    private ArrayList<PhaseBlock> phaseBlocks = new ArrayList<>();

    private enum PhaseType {
        BEDROCK, OBSIDIAN, AIR
    }

    public PhaseESPComponent(ESPModule module) {
        super(module, "Phase", "The category that contains the settings for the phase ESP component.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        fill = new ModeSetting("Phase Fill", "Fill", "The mode for the fill rendering on the phase blocks.", vis, "Normal", new String[]{"None", "Normal"});
        fillHeight = new NumberSetting("Phase Fill Height", "Height", "The height of the fill rendering on the phase blocks.", vis, 1.0, -2.0, 2.0);
        outline = new ModeSetting("Phase Outline", "Outline", "The mode for the outline rendering on the phase blocks.", vis, "Normal", new String[]{"None", "Normal"});
        outlineHeight = new NumberSetting("Phase Outline Height", "Height", "The height of the outline rendering on the phase blocks.", vis, 1.0, -2.0, 2.0);

        bedrock = new BooleanSetting("Phase Bedrock", "Bedrock", "Renders blocks which have a bedrock base.", vis, true);
        bedrockFillColor = new ColorSetting("Phase Bedrock Fill Color", "Fill", "The color for the fill rendering of bedrock base blocks.", vis, new ColorSetting.Color(new Color(0, 255, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        bedrockOutlineColor = new ColorSetting("Phase Bedrock Outline Color", "Outline", "The color for the outline rendering of bedrock base blocks.", vis, new ColorSetting.Color(new Color(0, 255, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        obsidian = new BooleanSetting("Phase Obsidian", "Obsidian", "Renders blocks which have an obsidian base.", vis, true);
        obsidianFillColor = new ColorSetting("Phase Obsidian Fill Color", "Fill", "The color for the fill rendering of obsidian base blocks.", vis, new ColorSetting.Color(new Color(255, 255, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        obsidianOutlineColor = new ColorSetting("Phase Obsidian Outline Color", "Outline", "The color for the outline rendering of obsidian base blocks.", vis, new ColorSetting.Color(new Color(255, 255, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        air = new BooleanSetting("Phase Air", "Air", "Renders blocks which have an air base.", vis, true);
        airFillColor = new ColorSetting("Phase Air Fill Color", "Fill", "The color for the fill rendering of air base blocks.", vis, new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
        airOutlineColor = new ColorSetting("Phase Air Outline Color", "Outline", "The color for the outline rendering of air base blocks.", vis, new ColorSetting.Color(new Color(255, 0, 0, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));

        module.addSetting(fill);
        module.addSetting(fillHeight);
        module.addSetting(outline);
        module.addSetting(outlineHeight);
        module.addSetting(bedrock);
        module.addSetting(bedrockFillColor);
        module.addSetting(bedrockOutlineColor);
        module.addSetting(obsidian);
        module.addSetting(obsidianFillColor);
        module.addSetting(obsidianOutlineColor);
        module.addSetting(air);
        module.addSetting(airFillColor);
        module.addSetting(airOutlineColor);
    }

    @Override
    public void onTick(TickEvent event) {
        if (getNull()) return;

        ArrayList<PhaseBlock> phaseBlocks = new ArrayList<>();
        BlockPos playerPos = PositionUtils.getFlooredPosition(mc.player);

        for (Direction direction : Direction.values()) {
            if (!direction.getAxis().isHorizontal()) continue;

            BlockPos offsetPos = playerPos.offset(direction);
            if (mc.world.getBlockState(offsetPos).getBlock() != Blocks.BEDROCK && mc.world.getBlockState(offsetPos).getBlock() != Blocks.OBSIDIAN)
                continue;

            PhaseType type = getPhaseType(offsetPos);
            if (type != null) {
                phaseBlocks.add(new PhaseBlock(new Box(offsetPos), type));
            }
        }

        this.phaseBlocks.clear();
        this.phaseBlocks.addAll(phaseBlocks);
    }

    @Override
    public void onRenderWorld(RenderWorldEvent event) {
        if (getNull() || phaseBlocks.isEmpty()) return;

        for (PhaseBlock phaseBlock : phaseBlocks) {
            Box filledBox = new Box(phaseBlock.box().minX, phaseBlock.box().minY, phaseBlock.box().minZ, phaseBlock.box().maxX, phaseBlock.box().minY + fillHeight.getValue().doubleValue(), phaseBlock.box().maxZ);
            Box outlinedBox = new Box(phaseBlock.box().minX, phaseBlock.box().minY, phaseBlock.box().minZ, phaseBlock.box().maxX, phaseBlock.box().minY + outlineHeight.getValue().doubleValue(), phaseBlock.box().maxZ);

            if (fill.getValue().equalsIgnoreCase("Normal"))
                Renderer3D.renderBox(event.getMatrices(), filledBox, getFillColor(phaseBlock.type()));

            if (outline.getValue().equalsIgnoreCase("Normal"))
                Renderer3D.renderBoxOutline(event.getMatrices(), outlinedBox, getOutlineColor(phaseBlock.type()));
        }
    }

    @Override
    public int getCount() {
        return phaseBlocks.size();
    }

    private Color getFillColor(PhaseType type) {
        return switch (type) {
            case BEDROCK -> bedrockFillColor.getColor();
            case OBSIDIAN -> obsidianFillColor.getColor();
            default -> airFillColor.getColor();
        };
    }

    private Color getOutlineColor(PhaseType type) {
        return switch (type) {
            case BEDROCK -> bedrockOutlineColor.getColor();
            case OBSIDIAN -> obsidianOutlineColor.getColor();
            default -> airOutlineColor.getColor();
        };
    }

    private PhaseType getPhaseType(BlockPos pos) {
        if (mc.world.getBlockState(pos.down()).getBlock() == Blocks.BEDROCK && bedrock.getValue()) return PhaseType.BEDROCK;
        if (mc.world.getBlockState(pos.down()).getBlock() == Blocks.OBSIDIAN && obsidian.getValue()) return PhaseType.OBSIDIAN;
        if (mc.world.getBlockState(pos.down()).getBlock() == Blocks.AIR && air.getValue()) return PhaseType.AIR;
        return null;
    }

    public record PhaseBlock(Box box, PhaseType type) {}
}