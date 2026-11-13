package me.itsmahir.traceware.client.modules.impl.player;

import me.itsmahir.traceware.api.events.SubscribeEvent;

import me.itsmahir.traceware.api.events.impl.input.*;
import me.itsmahir.traceware.api.events.impl.misc.*;
import me.itsmahir.traceware.api.events.impl.network.*;
import me.itsmahir.traceware.api.events.impl.render.*;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.api.settings.impl.BindSetting;
import me.itsmahir.traceware.api.settings.impl.ColorSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.utils.color.ColorUtils;
import me.itsmahir.traceware.api.utils.graphics.Renderer3D;
import me.itsmahir.traceware.client.modules.RegisterModule;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

@RegisterModule(name = "ChorusControl", description = "Allows you to control the position that you will be teleported to when chorusing.", category = Module.Category.PLAYER)
public class ChorusControlModule extends Module {

    public BindSetting confirm = new BindSetting("Confirm", "The key that will be used to confirm the teleportation.", GLFW.GLFW_KEY_LEFT_SHIFT);

    public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the target block.", "Both", new String[]{"None", "Fill", "Outline", "Both"});
    public ColorSetting fillColor = new ColorSetting("FillColor", "The color that will be used for the fill rendering.", new ModeSetting.Visibility(mode, "Fill", "Both"), ColorUtils.getDefaultFillColor());
    public ColorSetting outlineColor = new ColorSetting("OutlineColor", "The color that will be used for the outline rendering.", new ModeSetting.Visibility(mode, "Outline", "Both"), ColorUtils.getDefaultOutlineColor());

    private PlayerPositionLookS2CPacket packet;
    private boolean cancel = false;
    private int confirmTicks = 0;

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (!cancel && mc.player.isUsingItem()) {
            ItemStack stack = mc.player.getStackInHand(mc.player.getActiveHand());
            if (stack.getItem() == Items.CHORUS_FRUIT && stack.getMaxUseTime(mc.player) - mc.player.getItemUseTime() <= 1) {
                cancel = true;
                confirmTicks = 0;
            }
        } else if (cancel && packet == null) {
            confirmTicks++;
            if (confirmTicks > 20) {
                cancel = false;
            }
        }
    }

    @SubscribeEvent
    public void onKeyInput(KeyInputEvent event) {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;
        if (packet == null) return;

        if (event.getKey() != confirm.getValue()) return;

        cancel = false;
        packet.apply(mc.getNetworkHandler());
        packet = null;
    }

    @SubscribeEvent
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!cancel) return;

        if (event.getPacket() instanceof PlayerMoveC2SPacket) {
            event.setCancelled(true);
        }

        if (event.getPacket() instanceof TeleportConfirmC2SPacket) {
            event.setCancelled(true);
        }
    }

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (event.getPacket() instanceof PlayerPositionLookS2CPacket packet && cancel) {
            event.setCancelled(true);
            this.packet = packet;
            this.confirmTicks = 0;
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (packet == null) return;

        Vec3d vec3d = packet.change().position();
        Box box = PlayerEntity.STANDING_DIMENSIONS.getBoxAt(vec3d);

        if (mode.getValue().equalsIgnoreCase("Fill") || mode.getValue().equalsIgnoreCase("Both")) Renderer3D.renderBox(event.getMatrices(), box, fillColor.getColor());
        if (mode.getValue().equalsIgnoreCase("Outline") || mode.getValue().equalsIgnoreCase("Both")) Renderer3D.renderBoxOutline(event.getMatrices(), box, outlineColor.getColor());
    }

    @Override
    public void onDisable() {
        if (mc.getNetworkHandler() != null && packet != null) {
            cancel = false;
            packet.apply(mc.getNetworkHandler());
        }
        packet = null;
        cancel = false;
    }
}