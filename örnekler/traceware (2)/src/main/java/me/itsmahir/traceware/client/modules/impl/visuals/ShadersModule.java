package me.itsmahir.traceware.client.modules.impl.visuals;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderEntityEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderHandEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderShaderEvent;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.api.settings.impl.*;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;

import java.awt.*;

@RegisterModule(name = "Shaders", description = "Overlays specified entities with a customizable shader.", category = Module.Category.VISUALS)
public class ShadersModule extends Module {

    public CategorySetting targets = new CategorySetting("Targets", "The things that the shader rendering will be applied onto.");
    public BooleanSetting players = new BooleanSetting("Players", "Renders the shader effect on player entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Renders the shader effect on hostile entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting animals = new BooleanSetting("Animals", "Renders the shader effect on animal entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting ambient = new BooleanSetting("Ambient", "Renders the shader effect on ambient entities.", new CategorySetting.Visibility(targets), false);
    public BooleanSetting invisibles = new BooleanSetting("Invisibles", "Renders the shader effect on invisible entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting items = new BooleanSetting("Items", "Renders the shader effect on item entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting crystals = new BooleanSetting("Crystals", "Renders the shader effect on crystal entities.", new CategorySetting.Visibility(targets), true);
    public BooleanSetting others = new BooleanSetting("Others", "Renders the shader effect on miscellaneous entities.", new CategorySetting.Visibility(targets), false);
    public BooleanSetting hands = new BooleanSetting("Hands", "Renders the shader effect on your hands.", new CategorySetting.Visibility(targets), true);
    public ModeSetting shaderMode = new ModeSetting("ShaderMode", "The shader program to use.", "Outline", new String[]{"Outline", "Bloom"});

    public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the target block.", new ModeSetting.Visibility(shaderMode, "Outline"), "Both", new String[]{"Fill", "Outline", "Both"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "The color that will be used for the fill rendering.", ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "The color that will be used for the outline rendering.", new ModeSetting.Visibility(mode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());
    public NumberSetting outlineWidth = new NumberSetting("OutlineWidth", "The width of the outline effect.", new ModeSetting.Visibility(mode, "Outline", "Both"), 1.0, 0.1, 3.0);
    public ModeSetting friends = new ModeSetting("Friends",  "The color that will be applied to friended entities.", "Default", new String[]{"Default", "Custom", "Sync"});
    public ColorSetting friendColor = new ColorSetting("FriendColor", "The color that will be used for the shader effect on friends.", new ModeSetting.Visibility(friends, "Custom"), new ColorSetting.Color(new Color(85, 255, 255, ColorUtils.getDefaultFillColor().getColor().getAlpha()), false, false));

    public NumberSetting bloomOutlineWidth = new NumberSetting("BloomOutlineWidth", "The width of the outline.", new ModeSetting.Visibility(shaderMode, "Bloom"), 1.0, 0.0, 5.0);
    public NumberSetting outlineOpacity = new NumberSetting("OutlineOpacity", "Opacity for the outline.", new ModeSetting.Visibility(shaderMode, "Bloom"), 1.0, 0.0, 1.0);

    public BooleanSetting glowInside = new BooleanSetting("GlowInwards", "Glow inside the fill.", new ModeSetting.Visibility(shaderMode, "Bloom"), false);
    public NumberSetting glowFactor = new NumberSetting("GlowFactor", "Intensity multiplier for the glow.", new ModeSetting.Visibility(shaderMode, "Bloom"), 1.0, 0.0, 5.0);
    public NumberSetting glowQuality = new NumberSetting("GlowQuality", "Sampling quality for the glow blur.", new ModeSetting.Visibility(shaderMode, "Bloom"), 2, 1, 5);

    public ModeSetting fillMode = new ModeSetting("FillMode", "The fill effect applied to the target.", "Default", new String[]{"Default", "Gradient", "Rainbow"});
    public ColorSetting gradientColor = new ColorSetting("GradientColor", "Color for the gradient fill effect.", new ModeSetting.Visibility(fillMode, "Gradient"), new ColorSetting.Color(new Color(255, 0, 0, 255), false, false));
    public NumberSetting gradientFactor = new NumberSetting("GradientFactor", "Spread of the gradient effect.", new ModeSetting.Visibility(fillMode, "Gradient"), 200.0, 1.0, 500.0);

    private static final long startTime = System.currentTimeMillis();

    @SubscribeEvent
    public void onRenderShader(RenderShaderEvent event) {
        if (mc.player == null || mc.world == null) return;

        TraceWare.SHADER_MANAGER.prepare();
    }

    @SubscribeEvent
    public void onRenderEntity(RenderEntityEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!isValidEntity(event.getEntity())) return;

        Color color = (event.getEntity() instanceof PlayerEntity player && TraceWare.FRIEND_MANAGER.contains(player.getName().getString()) && !friends.getValue().equals("Sync")) ? (friends.getValue().equals("Default") ? TraceWare.FRIEND_MANAGER.getDefaultFriendColor(fillColor.getAlpha()) : friendColor.getColor()) : this.fillColor.getColor();
        event.setVertexConsumers(TraceWare.SHADER_MANAGER.create(event.getVertexConsumers(), color));
    }

    @SubscribeEvent
    public void onRenderEntity$POST(RenderEntityEvent.Post event) {
        if (mc.player == null || mc.world == null) return;

        if (players.getValue() || hostiles.getValue() || animals.getValue() || ambient.getValue() || invisibles.getValue() || items.getValue() || crystals.getValue() || others.getValue()) {
            TraceWare.SHADER_MANAGER.getVertexConsumerProvider().draw();
        }

        if (!hands.getValue()) renderShader();
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!hands.getValue()) return;

        event.setVertexConsumers(TraceWare.SHADER_MANAGER.create(event.getVertexConsumers(), fillColor.getColor()));
    }

    @SubscribeEvent
    public void onRenderHand$POST(RenderHandEvent.Post event) {
        if (mc.player == null || mc.world == null) return;
        if (!hands.getValue()) return;

        TraceWare.SHADER_MANAGER.getVertexConsumerProvider().draw();
    }

    @SubscribeEvent
    public void onRenderShader$POST(RenderShaderEvent.Post event) {
        if (mc.player == null || mc.world == null) return;
        if (!hands.getValue()) return;

        renderShader();
    }

    private void renderShader() {
        int fillModeValue = getFillModeValue();
        Color gradCol = gradientColor.getColor();
        TraceWare.SHADER_MANAGER.setFillSettings(fillModeValue,
                gradCol.getRed() / 255.0f, gradCol.getGreen() / 255.0f, gradCol.getBlue() / 255.0f, gradCol.getAlpha() / 255.0f,
                gradientFactor.getValue().floatValue());

        if (shaderMode.getValue().equals("Bloom")) {
            float shaderTime = (float) (System.currentTimeMillis() - startTime);

            TraceWare.SHADER_MANAGER.render(
                    "bloom",
                    mode.getValue().equalsIgnoreCase("Fill") ? 0 : mode.getValue().equalsIgnoreCase("Outline") ? 1 : 2,
                    fillColor.getAlpha() / 255.0f,
                    glowInside.getValue() ? 1 : 0,
                    glowQuality.getValue().intValue(),
                    glowFactor.getValue().floatValue(),
                    bloomOutlineWidth.getValue().floatValue(),
                    outlineOpacity.getValue().floatValue(),
                    shaderTime);
        } else {
            int renderMode = mode.getValue().equalsIgnoreCase("Fill") ? 0 : mode.getValue().equalsIgnoreCase("Outline") ? 1 : 2;
            Color friendCol = getFriendColor();
            TraceWare.SHADER_MANAGER.render(renderMode, fillColor.getAlpha() / 255.0f, outlineColor.getColor(), outlineWidth.getValue().floatValue(), friendCol);
        }
    }

    private int getFillModeValue() {
        String val = fillMode.getValue();
        if (val.equals("Gradient")) return 1;
        if (val.equals("Rainbow")) return 4;
        return 0;
    }

    private Color getFriendColor() {
        if (!friends.getValue().equals("Sync")) {
            if (friends.getValue().equals("Default")) {
                return TraceWare.FRIEND_MANAGER.getDefaultFriendColor(fillColor.getAlpha());
            } else if (friends.getValue().equals("Custom")) {
                return friendColor.getColor();
            }
        }
        return null;
    }

    public boolean isValidEntity(Entity entity) {
        if (players.getValue() && entity.getType() == EntityType.PLAYER) return true;
        if (hostiles.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.MONSTER) return true;
        if (animals.getValue() && (entity.getType().getSpawnGroup() == SpawnGroup.CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.WATER_CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.WATER_AMBIENT || entity.getType().getSpawnGroup() == SpawnGroup.UNDERGROUND_WATER_CREATURE || entity.getType().getSpawnGroup() == SpawnGroup.AXOLOTLS))
            return true;
        if (ambient.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.AMBIENT) return true;
        if (invisibles.getValue() && entity.isInvisible()) return true;
        if (items.getValue() && (entity.getType() == EntityType.ITEM || entity.getType() == EntityType.EXPERIENCE_BOTTLE)) return true;
        if (crystals.getValue() && entity.getType() == EntityType.END_CRYSTAL) return true;
        return others.getValue();
    }
}