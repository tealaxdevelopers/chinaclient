package me.itsmahir.traceware.client.modules.impl.visuals.esp.components;

import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderWorldEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.client.modules.impl.visuals.esp.ESPModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.awt.*;
import java.util.ArrayList;

public class TextESPComponent extends ESPComponent {

    public BooleanSetting items;
    public BooleanSetting pearls;
    public BooleanSetting chorus;

    public NumberSetting scale;
    public ColorSetting color;

    private final ArrayList<Chorus> chorusList = new ArrayList<>();

    public TextESPComponent(ESPModule module) {
        super(module, "Text", "The category that contains the settings for the text ESP component.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        items = new BooleanSetting("Text Items", "Items", "Renders text ESP on item entities.", vis, true);
        pearls = new BooleanSetting("Text Pearls", "Pearls", "Renders text ESP on pearl entities.", vis, true);
        chorus = new BooleanSetting("Text Chorus", "Chorus", "Renders text ESP on chorus sounds.", vis, true);

        scale = new NumberSetting("Text Scale", "Scale", "The scaling that will be applied to the text ESP rendering.", vis, 30.0, 10.0, 100.0);
        color = new ColorSetting("Text Color", "Color", "The color that will be used for the text ESP rendering.", vis, new ColorSetting.Color(Color.WHITE, false, false));

        module.addSetting(items);
        module.addSetting(pearls);
        module.addSetting(chorus);
        module.addSetting(scale);
        module.addSetting(color);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        if (getNull()) return;

        synchronized (chorusList) {
            if (event.getPacket() instanceof PlaySoundS2CPacket packet) {
                SoundEvent sound = packet.getSound().value();

                if (sound == SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT || sound == SoundEvents.ENTITY_ENDERMAN_TELEPORT) {
                    chorusList.add(new Chorus(mc.getSoundManager().get(sound.id()).getSubtitle().getString(), new Vec3d(packet.getX(), packet.getY(), packet.getZ())));
                }
            }
        }
    }

    @Override
    public void onRenderWorld(RenderWorldEvent event) {
        if (getNull()) return;

        for (Entity e : mc.world.getEntities()) {
            if (!Renderer3D.isFrustumVisible(e.getBoundingBox())) continue;

            if (e instanceof ItemEntity item && items.getValue()) {
                Vec3d pos = EntityUtils.getRenderPos(item, event.getTickDelta());
                String s = item.getName().getString() + (item.getStack().getCount() > 1 ? " x" + item.getStack().getCount() : "");
                Renderer3D.renderScaledText(event.getMatrices(), s, pos.x, pos.y, pos.z, scale.getValue().intValue(), false, color.getColor());
            } else if (e instanceof EnderPearlEntity pearl && pearl.getOwner() != null && pearls.getValue()) {
                Vec3d pos = EntityUtils.getRenderPos(pearl, event.getTickDelta());
                Renderer3D.renderScaledText(event.getMatrices(), pearl.getOwner().getName().getString(), pos.x, pos.y, pos.z, scale.getValue().intValue(), false, color.getColor());
            }
        }

        if (chorus.getValue()) {
            synchronized (chorusList) {
                chorusList.removeIf(c -> System.currentTimeMillis() - c.time >= 1500);

                for (Chorus c : chorusList) {
                    Renderer3D.renderScaledText(event.getMatrices(), c.subtitle, c.pos.x, c.pos.y, c.pos.z, scale.getValue().intValue(), false, color.getColor());
                }
            }
        }
    }

    private static class Chorus {
        private final String subtitle;
        private final Vec3d pos;
        private final long time;

        public Chorus(String subtitle, Vec3d pos) {
            this.subtitle = subtitle;
            this.pos = pos;
            this.time = System.currentTimeMillis();
        }
    }
}