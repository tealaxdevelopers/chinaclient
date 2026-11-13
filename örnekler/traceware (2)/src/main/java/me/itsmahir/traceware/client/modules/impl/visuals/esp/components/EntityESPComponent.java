package me.itsmahir.traceware.client.modules.impl.visuals.esp.components;

import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class EntityESPComponent extends ESPComponent {

    public BooleanSetting players;
    public BooleanSetting hostiles;
    public BooleanSetting animals;
    public BooleanSetting ambient;
    public BooleanSetting invisibles;
    public BooleanSetting items;
    public BooleanSetting others;

    public ModeSetting mode;
    public ColorSetting fillColor;
    public ColorSetting outlineColor;

    private List<Entity> targetEntities = new ArrayList<>();

    public EntityESPComponent(ESPModule module) {
        super(module, "Entity", "The category that contains the settings for the entity ESP component.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        players = new BooleanSetting("Entity Players", "Players", "Renders the box ESP on player entities.", vis, true);
        hostiles = new BooleanSetting("Entity Hostiles", "Hostiles", "Renders the box ESP on hostile entities.", vis, true);
        animals = new BooleanSetting("Entity Animals", "Animals", "Renders the box ESP on animal entities.", vis, true);
        ambient = new BooleanSetting("Entity Ambient", "Ambient", "Renders the box ESP on ambient entities.", vis, false);
        invisibles = new BooleanSetting("Entity Invisibles", "Invisibles", "Renders the box ESP on invisible entities.", vis, true);
        items = new BooleanSetting("Entity Items", "Items", "Renders the box ESP on item entities.", vis, true);
        others = new BooleanSetting("Entity Others", "Others", "Renders the box ESP on miscellaneous entities.", vis, false);

        mode = new ModeSetting("Entity Mode", "Mode", "The rendering that will be applied to the target entities.", vis, "Both", new String[]{"None", "Fill", "Outline", "Both"});
        fillColor = new ColorSetting("Entity Fill Color", "Fill", "The color that will be used for the fill rendering.", new ModeSetting.Visibility(mode, "Fill", "Both"), ColorUtils.getDefaultFillColor());
        outlineColor = new ColorSetting("Entity Outline Color", "Outline", "The color that will be used for the outline rendering.", new ModeSetting.Visibility(mode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());

        module.addSetting(players);
        module.addSetting(hostiles);
        module.addSetting(animals);
        module.addSetting(ambient);
        module.addSetting(invisibles);
        module.addSetting(items);
        module.addSetting(others);
        module.addSetting(mode);
        module.addSetting(fillColor);
        module.addSetting(outlineColor);
    }

    @Override
    public void onTick(TickEvent event) {
        if (mc.world == null) return;

        List<Entity> targetEntities = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;
            if (!isValidEntity(entity)) continue;

            targetEntities.add(entity);
        }

        this.targetEntities = targetEntities;
    }

    @Override
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;
        if (targetEntities.isEmpty()) return;

        for (Entity entity : targetEntities) {
            Vec3d pos = EntityUtils.getRenderPos(entity, event.getTickDelta());
            Box box = new Box(
                    pos.x - entity.getBoundingBox().getLengthX() / 2, pos.y, pos.z - entity.getBoundingBox().getLengthZ() / 2,
                    pos.x + entity.getBoundingBox().getLengthX() / 2, pos.y + entity.getBoundingBox().getLengthY(), pos.z + entity.getBoundingBox().getLengthZ() / 2
            );

            if (mode.getValue().equalsIgnoreCase("Fill") || mode.getValue().equalsIgnoreCase("Both"))
                Renderer3D.renderBox(event.getMatrices(), box, fillColor.getColor());
            if (mode.getValue().equalsIgnoreCase("Outline") || mode.getValue().equalsIgnoreCase("Both"))
                Renderer3D.renderBoxOutline(event.getMatrices(), box, outlineColor.getColor());
        }
    }

    @Override
    public int getCount() {
        return targetEntities.size();
    }

    private boolean isValidEntity(Entity entity) {
        if (players.getValue() && entity.getType() == EntityType.PLAYER) return true;
        if (hostiles.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.MONSTER) return true;
        if (animals.getValue() && (entity.getType().getSpawnGroup() == SpawnGroup.CREATURE
                || entity.getType().getSpawnGroup() == SpawnGroup.WATER_CREATURE
                || entity.getType().getSpawnGroup() == SpawnGroup.WATER_AMBIENT
                || entity.getType().getSpawnGroup() == SpawnGroup.UNDERGROUND_WATER_CREATURE
                || entity.getType().getSpawnGroup() == SpawnGroup.AXOLOTLS))
            return true;
        if (ambient.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.AMBIENT) return true;
        if (invisibles.getValue() && entity.isInvisible()) return true;
        if (items.getValue() && (entity.getType() == EntityType.ITEM || entity.getType() == EntityType.EXPERIENCE_BOTTLE)) return true;
        return others.getValue();
    }
}