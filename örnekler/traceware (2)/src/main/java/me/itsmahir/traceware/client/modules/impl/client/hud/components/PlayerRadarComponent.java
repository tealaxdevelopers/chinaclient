package me.itsmahir.traceware.client.modules.impl.client.hud.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.utils.animations.Animation;
import me.itsmahir.traceware.api.utils.animations.Easing;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.client.modules.impl.client.hud.HUDModule;
import me.itsmahir.traceware.client.modules.impl.client.hud.IHudComponent;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.text.DecimalFormat;
import java.util.*;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class PlayerRadarComponent implements IHudComponent {

    private final Map<UUID, RadarEntry> entries = new HashMap<>();

    private static class RadarEntry {
        public UUID uuid;
        public String text;
        public Identifier headTexture;
        public boolean friend;
        public Animation xAnim;
        public Animation yAnim;
        public int targetIndex;
        public float currentY;
        public boolean markedForRemoval;
        public long removalTime;

        public RadarEntry(UUID uuid, float startY, int duration, Easing.Method easing) {
            this.uuid = uuid;
            this.yAnim = new Animation(startY, startY, duration, easing);
            this.xAnim = new Animation(200, 0, duration, easing); // starts off-screen left
        }
    }

    @Override
    public void onTick(HUDModule hud) {
        if (mc.player == null || mc.world == null) return;

        if (!hud.playerRadar.getValue()) {
            for (RadarEntry entry : entries.values()) {
                if (!entry.markedForRemoval) {
                    entry.markedForRemoval = true;
                    entry.removalTime = System.currentTimeMillis();
                }
            }
            return;
        }

        Comparator<AbstractClientPlayerEntity> distanceComparator = Comparator.comparingDouble(p -> mc.player.distanceTo(p));
        Comparator<AbstractClientPlayerEntity> alphabeticalComparator = Comparator.comparing(p -> p.getName().getString());

        List<AbstractClientPlayerEntity> players = mc.world.getPlayers().stream()
                .filter(p -> p != mc.player)
                .filter(p -> !hud.playerRadarAntiBot.getValue() || !EntityUtils.isBot(p))
                .sorted(hud.playerRadarSorting.getValue().equalsIgnoreCase("Distance") ? distanceComparator : alphabeticalComparator)
                .limit(hud.playerRadarLimit.getValue().longValue())
                .toList();

        Set<UUID> seen = new HashSet<>();
        int index = 0;
        for (PlayerEntity player : players) {
            seen.add(player.getUuid());
            float startY = index * (TraceWare.FONT_MANAGER.getHeight() + 1);
            RadarEntry entry = entries.computeIfAbsent(player.getUuid(), k -> new RadarEntry(k, startY, 300, Easing.Method.EASE_OUT_CUBIC));

            Identifier headTexture = null;
            if (hud.playerIcons.getValue() && mc.getNetworkHandler() != null) {
                PlayerListEntry listEntry = mc.getNetworkHandler().getPlayerListEntry(player.getName().getString());
                if (listEntry != null) headTexture = listEntry.getSkinTextures().texture();
            }

            String text = player.getName().getString();
            if (hud.playerRadarDistance.getValue()) text += Formatting.WHITE + " " + new DecimalFormat("0.0").format(mc.player.distanceTo(player));
            if (hud.playerRadarEntityID.getValue()) text += Formatting.WHITE + " " + player.getId();
            if (hud.playerRadarGameMode.getValue()) text += Formatting.WHITE + " [" + EntityUtils.getGameModeName(EntityUtils.getGameMode(player)) + "]";
            if (hud.playerRadarPing.getValue()) text += Formatting.WHITE + " " + EntityUtils.getLatency(player) + "ms";
            if (hud.playerRadarHealth.getValue()) text += ColorUtils.getHealthColor(player.getHealth() + player.getAbsorptionAmount()) + " " + new DecimalFormat("0.0").format(player.getHealth() + player.getAbsorptionAmount()) + Formatting.RESET;

            int pops = TraceWare.WORLD_MANAGER.getPoppedTotems().getOrDefault(player.getUuid(), 0);
            if (hud.playerRadarTotems.getValue() && pops > 0) text += ColorUtils.getTotemColor(pops) + " -" + pops + Formatting.RESET;

            entry.text = text;
            entry.headTexture = headTexture;
            entry.friend = TraceWare.FRIEND_MANAGER.contains(player.getName().getString());
            entry.markedForRemoval = false;
            entry.removalTime = 0;
            entry.targetIndex = index;
            index++;
        }

        for (RadarEntry entry : entries.values()) {
            if (!seen.contains(entry.uuid) && !entry.markedForRemoval) {
                entry.markedForRemoval = true;
                entry.removalTime = System.currentTimeMillis();
            }
        }
    }

    @Override
    public void onRender(HUDModule hud, RenderOverlayEvent event) {
        if (mc.player == null) return;

        List<RadarEntry> renderList = new ArrayList<>();
        for (RadarEntry entry : entries.values()) {
            if (entry.markedForRemoval && System.currentTimeMillis() - entry.removalTime > 300) continue;
            float targetY = entry.targetIndex * (TraceWare.FONT_MANAGER.getHeight() + 1);
            entry.currentY = entry.yAnim.get(targetY);
            renderList.add(entry);
        }

        renderList.sort(Comparator.comparingDouble(e -> e.currentY));

        for (RadarEntry entry : renderList) {
            float targetX = entry.markedForRemoval ? 200 : 0;
            float slideOffset = entry.xAnim.get(targetX);
            float x = 2 - slideOffset;
            float y = 2 + (TraceWare.FONT_MANAGER.getHeight() * 2) + entry.currentY;

            if (entry.headTexture != null && !entry.markedForRemoval) {
                PlayerSkinDrawer.draw(event.getContext(), entry.headTexture, (int) x, (int) y, TraceWare.FONT_MANAGER.getHeight(), true, false, java.awt.Color.WHITE.getRGB());
            }

            hud.drawText(event.getContext(), entry.text, x + (entry.headTexture != null ? TraceWare.FONT_MANAGER.getHeight() + 2 : 0), y, entry.friend ? TraceWare.FRIEND_MANAGER.getDefaultFriendColor() : null);
        }
    }
}