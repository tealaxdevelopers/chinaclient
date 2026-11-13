package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.misc.TickEvent;
import me.itsmahir.traceware.api.events.impl.network.ClientConnectEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerDeathEvent;
import me.itsmahir.traceware.api.events.impl.player.PlayerPopEvent;
import me.itsmahir.traceware.api.events.impl.render.RenderOverlayEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.utils.chat.ChatUtils;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.api.utils.system.MathUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;

@RegisterModule(name = "Announcer", description = "Notifies you in chat whenever something significant happens.", category = Module.Category.MISCELLANEOUS)
public class AnnouncerModule extends Module {

    public BooleanSetting modules = new BooleanSetting("Modules", "Notifies you in chat whenever a module gets toggled on or off.", true);
    public BooleanSetting totemPops = new BooleanSetting("TotemPops", "Notifies you in chat whenever a player pops a totem.", true);
    public BooleanSetting visualRange = new BooleanSetting("VisualRange", "Notifies you in chat whenever a player enters your render distance.", false);
    public BooleanSetting pearlThrows = new BooleanSetting("PearlThrows", "Notifies you in chat whenever a player throws a pearl.", true);

    public BooleanSetting server = new BooleanSetting("Server", "Notifies you when the server stops responding.", true);
    public BooleanSetting lagback = new BooleanSetting("Lagback", "Notifies you when you lagback.", true);
    public ColorSetting color = new ColorSetting("Color", "The color of the notification text.", ColorUtils.getDefaultOutlineColor());

    private final ArrayList<PlayerEntity> loadedPlayers = new ArrayList<>();
    private final ArrayList<Integer> thrownPearls = new ArrayList<>();
    private Vec3d lagPos = null;
    private double lagDistance;
    private long lagTime = System.currentTimeMillis();

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (getNull()) return;

        if (visualRange.getValue()) {
            for (Entity entity : mc.world.getEntities()) {
                if (!(entity instanceof PlayerEntity player) || entity == mc.player) continue;

                if (!loadedPlayers.contains(player)) {
                    loadedPlayers.add(player);
                    TraceWare.CHAT_MANAGER.message(
                            "" + Formatting.WHITE + Formatting.BOLD + player.getName().getString() + Formatting.RESET
                                    + ChatUtils.getSecondary() + " has entered your visual range.",
                            "visual-range-" + player.getName().getString()
                    );
                }
            }

            if (!loadedPlayers.isEmpty()) {
                for (PlayerEntity player : new ArrayList<>(loadedPlayers)) {
                    if (!mc.world.getPlayers().contains(player)) {
                        loadedPlayers.remove(player);
                        TraceWare.CHAT_MANAGER.message(
                                "" + Formatting.WHITE + Formatting.BOLD + player.getName().getString() + Formatting.RESET
                                        + ChatUtils.getSecondary() + " has left your visual range.",
                                "visual-range-" + player.getName().getString()
                        );
                    }
                }
            }
        }

        if (pearlThrows.getValue()) {
            for(Entity e : mc.world.getEntities()) {
                if(!(e instanceof EnderPearlEntity pearl)) continue;
                if(pearl.getOwner() == null || thrownPearls.contains(pearl.getId())) continue;

                String name = pearl.getOwner().getName().getString();
                String direction = EntityUtils.getPearlDirection(pearl).toString();

                TraceWare.CHAT_MANAGER.message(
                        "" + Formatting.WHITE + Formatting.BOLD + name + Formatting.RESET
                                + ChatUtils.getSecondary() + " threw a pearl towards "
                                + Formatting.WHITE + Formatting.BOLD + direction + Formatting.RESET
                                + ChatUtils.getSecondary() + ".",
                        "pearl-throws-" + name
                );

                thrownPearls.add(pearl.getId());
            }

            thrownPearls.removeIf(id -> !(mc.world.getEntityById(id) instanceof EnderPearlEntity));
        }
    }

    @SubscribeEvent
    public void onClientConnect(ClientConnectEvent event) {
        loadedPlayers.clear();
    }

    @SubscribeEvent
    public void onPlayerPop(PlayerPopEvent event) {
        if (totemPops.getValue()) {
            TraceWare.CHAT_MANAGER.message(
                    "" + Formatting.WHITE + Formatting.BOLD + event.getPlayer().getName().getString() + Formatting.RESET
                            + ChatUtils.getSecondary() + " has popped "
                            + Formatting.WHITE + Formatting.BOLD + event.getPops() + Formatting.RESET
                            + ChatUtils.getSecondary() + " totem" + (event.getPops() > 1 ? "s" : "") + ".",
                    "totem-pop-" + event.getPlayer().getName().getString()
            );
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(PlayerDeathEvent event) {
        int pops = TraceWare.WORLD_MANAGER.getPoppedTotems().getOrDefault(event.getPlayer().getUuid(), 0);
        if (totemPops.getValue() && pops > 0) {
            TraceWare.CHAT_MANAGER.message(
                    "" + Formatting.WHITE + Formatting.BOLD + event.getPlayer().getName().getString() + Formatting.RESET
                            + ChatUtils.getSecondary() + " has died after popping "
                            + Formatting.WHITE + Formatting.BOLD + pops + Formatting.RESET
                            + ChatUtils.getSecondary() + " totem" + (pops > 1 ? "s" : "") + ".",
                    "totem-pop-" + event.getPlayer().getName().getString()
            );
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if(getNull()) return;

        if(event.getPacket() instanceof PlayerPositionLookS2CPacket packet) {
            lagPos = new Vec3d(packet.change().position().getX(), packet.change().position().getY(), packet.change().position().getZ());
            lagDistance = mc.player.getPos().distanceTo(lagPos);
            lagTime = System.currentTimeMillis();
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderOverlayEvent event) {
        if(getNull()) return;

        int width = mc.getWindow().getScaledWidth() / 2, height = mc.getWindow().getScaledHeight() / 4;
        boolean flag = false;

        if(server.getValue() && TraceWare.SERVER_MANAGER.getResponseTimer().hasTimeElapsed(1000)) {
            String text = "Detected server not responding for " + MathUtils.round(TraceWare.SERVER_MANAGER.getResponseTimer().timeElapsed()/1000f, 1) + "s.";
            TraceWare.FONT_MANAGER.drawTextWithShadow(event.getContext(),text, width - TraceWare.FONT_MANAGER.getWidth(text) / 2, height - TraceWare.FONT_MANAGER.getHeight(), color.getColor());
            flag = true;
        }

        if(lagback.getValue() && System.currentTimeMillis() - lagTime < 3000) {
            String text = "Detected lagback of " + MathUtils.round(lagDistance, 1) + " blocks " + MathUtils.round((System.currentTimeMillis() - lagTime) / 1000f, 1) + "s.";
            TraceWare.FONT_MANAGER.drawTextWithShadow(event.getContext(),text, width - TraceWare.FONT_MANAGER.getWidth(text) / 2, height - TraceWare.FONT_MANAGER.getHeight() + (flag ? TraceWare.FONT_MANAGER.getHeight() : 0), color.getColor());
        }
    }
}