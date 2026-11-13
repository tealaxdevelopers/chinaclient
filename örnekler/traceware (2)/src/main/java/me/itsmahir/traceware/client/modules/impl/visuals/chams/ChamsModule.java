package me.itsmahir.traceware.client.modules.impl.visuals.chams;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.ModelRenderer;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import net.minecraft.entity.*;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;

@RegisterModule(name = "Chams", description = "Adds a customizable render on top of the default Minecraft rendering.", category = Module.Category.VISUALS)
public class ChamsModule extends Module {

    public CategorySetting generalCategory = new CategorySetting("General", "Settings that affect all cham types.");
    public BooleanSetting shine = new BooleanSetting("Shine", "Adds a shine effect to the chams.", new CategorySetting.Visibility(generalCategory), false);
    public BooleanSetting glint = new BooleanSetting("Glint", "Adds a scrolling texture overlay to the chams.", new CategorySetting.Visibility(generalCategory), false);
    public ColorSetting glintColor = new ColorSetting("GlintColor", "Color tint for the glint overlay.", new BooleanSetting.Visibility(glint, true), new ColorSetting.Color(new Color(255, 255, 255, 180), false, false));
    public NumberSetting glintSpeedU = new NumberSetting("GlintSpeedU", "Horizontal scroll speed of the glint texture.", new BooleanSetting.Visibility(glint, true), 0.25f, -5.0f, 5.0f);
    public NumberSetting glintSpeedV = new NumberSetting("GlintSpeedV", "Vertical scroll speed of the glint texture.", new BooleanSetting.Visibility(glint, true), 0.10f, -5.0f, 5.0f);
    public NumberSetting glintScale = new NumberSetting("GlintScale", "Scale of the glint texture on the model.", new BooleanSetting.Visibility(glint, true), 1.0f, 0.1f, 5.0f);
    public ModeSetting glintDirection = new ModeSetting("GlintDirection", "Projection mode for the glint UV coordinates.", new BooleanSetting.Visibility(glint, true), "Diagonal", new String[]{"Diagonal", "Horizontal", "Vertical"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "Fill color for all chams (entities & crystals).", new CategorySetting.Visibility(generalCategory), ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "Outline color for all chams (entities & crystals).", new CategorySetting.Visibility(generalCategory), ColorUtils.getDefaultOutlineColor());

    public CategorySetting entitiesCategory = new CategorySetting("Entities", "Settings for entity chams.");
    public BooleanSetting players = new BooleanSetting("Players", "Renders chams on player entities.", new CategorySetting.Visibility(entitiesCategory), true);
    public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Renders chams on hostile entities.", new CategorySetting.Visibility(entitiesCategory), false);
    public BooleanSetting passives = new BooleanSetting("Passives", "Renders chams on passive entities.", new CategorySetting.Visibility(entitiesCategory), false);
    public BooleanSetting entityPulse = new BooleanSetting("EntityPulse", "Pulse", "Adds a pulsing effect to entity cham opacity.", new CategorySetting.Visibility(entitiesCategory), false);
    public BooleanSetting entityXqz = new BooleanSetting("EntityXQZ", "XQZ", "Renders entities through walls.", new CategorySetting.Visibility(entitiesCategory), false);
    public NumberSetting entityXqzOpacity = new NumberSetting("EntityXQZOpacity", "Opacity", "Controls XQZ opacity.", new BooleanSetting.Visibility(entityXqz, true), 1.0f, 0.0f, 1.0f);
    public ModeSetting entityMode = new ModeSetting("EntityMode", "Mode", "Rendering type for living entities.", new CategorySetting.Visibility(entitiesCategory), "Both", new String[]{"Fill", "Outline", "Both"});
    public ModeSetting friendMode = new ModeSetting("FriendMode", "Friend color mode.", new ModeSetting.Visibility(entityMode, "Fill", "Both"), "Default", new String[]{"Default", "Custom", "Sync"});
    public ColorSetting friendFillColor = new ColorSetting("FriendFillColor", "Friend fill color.", new ModeSetting.Visibility(entityMode, "Fill", "Both"), new ColorSetting.Color(new Color(85, 255, 255, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));
    public ColorSetting friendOutlineColor = new ColorSetting("FriendOutlineColor", "Friend outline color.", new ModeSetting.Visibility(entityMode, "Outline", "Both"), new ColorSetting.Color(new Color(85, 255, 255, ColorUtils.getDefaultOutlineColor().getColor().getAlpha()), false, false));
    public BooleanSetting damageModify = new BooleanSetting("DamageModify", "Changes color when damaged.", new ModeSetting.Visibility(entityMode, "Fill", "Both"), false);
    public ColorSetting damageColor = new ColorSetting("DamageColor", "Damage color.", new BooleanSetting.Visibility(damageModify, true), new ColorSetting.Color(new Color(255, 0, 0), false, false));

    public CategorySetting crystalsCategory = new CategorySetting("Crystals", "Settings for crystal chams.");
    public BooleanSetting crystals = new BooleanSetting("Crystals", "Enabled", "Renders chams on crystals.", new CategorySetting.Visibility(crystalsCategory), true);
    public BooleanSetting crystalPulse = new BooleanSetting("CrystalPulse", "Pulse", "Adds a pulsing effect to crystal cham opacity.", new CategorySetting.Visibility(crystalsCategory), false);
    public BooleanSetting crystalXqz = new BooleanSetting("CrystalXQZ", "XQZ", "Renders crystals through walls.", new CategorySetting.Visibility(crystalsCategory), false);
    public NumberSetting crystalXqzOpacity = new NumberSetting("CrystalXQZOpacity", "Opacity", "Controls XQZ opacity.", new BooleanSetting.Visibility(crystalXqz, true), 1.0f, 0.0f, 1.0f);
    public ModeSetting crystalMode = new ModeSetting("CrystalMode", "Mode", "Rendering type for crystals.", new CategorySetting.Visibility(crystalsCategory), "Both", new String[]{"Fill", "Outline", "Both"});

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.world == null) return;

        Glint.speedU = glintSpeedU.getValue().floatValue();
        Glint.speedV = glintSpeedV.getValue().floatValue();
        Glint.scale = glintScale.getValue().floatValue();
        Glint.direction = glintDirection.getValue();
        Glint.tick();

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player && mc.options.getPerspective().isFirstPerson()) continue;
            if (!Renderer3D.isFrustumVisible(entity.getBoundingBox())) continue;

            if (entity instanceof LivingEntity livingEntity) {
                if (!isValidEntity(livingEntity)) continue;

                boolean damaged = damageModify.getValue() && livingEntity.hurtTime > 0;
                Color friendFill = damaged ? ColorUtils.getColor(damageColor.getColor(), friendFillColor.getColor().getAlpha()) : (friendMode.getValue().equals("Default") ? TraceWare.FRIEND_MANAGER.getDefaultFriendColor(friendFillColor.getColor().getAlpha()) : friendFillColor.getColor());
                Color friendOutline = damaged ? ColorUtils.getColor(damageColor.getColor(), friendOutlineColor.getColor().getAlpha()) : (friendMode.getValue().equals("Default") ? TraceWare.FRIEND_MANAGER.getDefaultFriendColor(friendOutlineColor.getColor().getAlpha()) : friendOutlineColor.getColor());

                Color fill = (livingEntity instanceof PlayerEntity player && TraceWare.FRIEND_MANAGER.contains(player.getName().getString()) && !friendMode.getValue().equals("Sync")) ? friendFill : damaged ? ColorUtils.getColor(damageColor.getColor(), fillColor.getColor().getAlpha()) : fillColor.getColor();
                Color outline = (livingEntity instanceof PlayerEntity player && TraceWare.FRIEND_MANAGER.contains(player.getName().getString()) && !friendMode.getValue().equals("Sync")) ? friendOutline : damaged ? ColorUtils.getColor(damageColor.getColor(), outlineColor.getColor().getAlpha()) : outlineColor.getColor();

                ModelRenderer.renderModel(livingEntity, 1.0f, event.getTickDelta(),
                        new ModelRenderer.Render(
                                entityMode.getValue().equals("Fill") || entityMode.getValue().equals("Both"),
                                entityPulse.getValue() ? ColorUtils.getPulse(fill) : fill,
                                entityMode.getValue().equals("Outline") || entityMode.getValue().equals("Both"),
                                entityPulse.getValue() ? ColorUtils.getPulse(outline) : outline,
                                shine.getValue(),
                                glint.getValue(),
                                glintColor.getColor()
                        )
                );
            }

            if (crystals.getValue() && entity instanceof EndCrystalEntity crystal) {
                Color fill = crystalPulse.getValue() ? ColorUtils.getPulse(fillColor.getColor()) : fillColor.getColor();
                Color outline = crystalPulse.getValue() ? ColorUtils.getPulse(outlineColor.getColor()) : outlineColor.getColor();

                ModelRenderer.renderModel(crystal, 1.0f, event.getTickDelta(),
                        new ModelRenderer.Render(
                                crystalMode.getValue().equals("Fill") || crystalMode.getValue().equals("Both"),
                                fill,
                                crystalMode.getValue().equals("Outline") || crystalMode.getValue().equals("Both"),
                                outline,
                                shine.getValue(),
                                glint.getValue(),
                                glintColor.getColor()
                        )
                );
            }
        }
    }

    public boolean isValidEntity(Entity entity) {
        if (players.getValue() && entity.getType() == EntityType.PLAYER) return true;
        if (hostiles.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.MONSTER) return true;
        if (crystals.getValue() && entity instanceof EndCrystalEntity) return true;
        return passives.getValue() && (entity.getType().getSpawnGroup() == SpawnGroup.CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.WATER_CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.WATER_AMBIENT || entity.getType().getSpawnGroup() == SpawnGroup.UNDERGROUND_WATER_CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.AXOLOTLS);
    }
}