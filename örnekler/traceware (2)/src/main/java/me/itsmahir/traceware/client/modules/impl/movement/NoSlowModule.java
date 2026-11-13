package me.itsmahir.traceware.client.modules.impl.movement;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;

import me.itsmahir.traceware.api.events.impl.misc.*;
import me.itsmahir.traceware.api.events.impl.network.*;
import me.itsmahir.traceware.api.events.impl.player.*;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import me.itsmahir.traceware.api.settings.impl.NumberSetting;
import me.itsmahir.traceware.api.utils.minecraft.EntityUtils;
import me.itsmahir.traceware.api.utils.minecraft.NetworkUtils;
import net.minecraft.block.CobwebBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

@RegisterModule(name = "NoSlow", description = "Removes the slowness effect that you receive when doing certain actions.", category = Module.Category.MOVEMENT)
public class NoSlowModule extends Module {

    public BooleanSetting items = new BooleanSetting("Items", "Removes the slowness effect from eating or using items.", true);
    public BooleanSetting soulSand = new BooleanSetting("SoulSand", "Removes the slowness effect from walking on soul sand.", false);
    public BooleanSetting slimeBlocks = new BooleanSetting("SlimeBlocks", "Removes the slowness effect from walking on slime blocks.", false);
    public BooleanSetting honeyBlocks = new BooleanSetting("HoneyBlocks", "Removes the slowness effect from walking on honey blocks.", false);

    public BooleanSetting ncpStrict = new BooleanSetting("NCPStrict", "Makes use of ground bypasses for the NoCheatPlus anticheat.", false);
    public BooleanSetting airStrict = new BooleanSetting("AirStrict", "Makes use of air bypasses for the NoCheatPlus anticheat.", false);
    public BooleanSetting grimStrict = new BooleanSetting("GrimStrict", "Makes use of bypasses for the Grim anticheat.", false);

    public ModeSetting webMode = new ModeSetting("WebMode", "The method that will be used to speed you through webs.", "Normal", new String[]{"Normal", "Ignore", "Strong"});
    public NumberSetting webSpeed = new NumberSetting("WebSpeed", "The speed at which you will fall through webs.", new ModeSetting.Visibility(webMode, "Normal"), 3.0, 0.1, 10.0);
    public NumberSetting webHorizontal = new NumberSetting("WebHorizontal", "The speed at which you will move horizontally.", new ModeSetting.Visibility(webMode, "Strong"), 2.5, 0.1, 5.0);
    public NumberSetting webVertical = new NumberSetting("WebVertical", "The speed at which you will move vertically.", new ModeSetting.Visibility(webMode, "Strong"), 2.5, 0.1, 5.00);
    public BooleanSetting webSneak = new BooleanSetting("WebSneak", "Only bypasses web slowdown when sneaking.", new ModeSetting.Visibility(webMode, "Normal"), false);
    public BooleanSetting webGrim = new BooleanSetting("WebGrim", "Includes bypasses for the Grim anticheat.", false);

    private boolean sneaking = false;

    @SubscribeEvent
    public void onTick(TickEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (airStrict.getValue() && sneaking && !mc.player.isUsingItem()) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
            sneaking = false;
        }
    }

    @SubscribeEvent
    public void onUpdateMovement(UpdateMovementEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!grimStrict.getValue()) return;
        if (!mc.player.isUsingItem() || mc.player.isRiding() || mc.player.isGliding()) return;

        if (mc.player.getActiveHand() == Hand.OFF_HAND) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 8 + 1));
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot % 7 + 2));
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
        } else {
            NetworkUtils.sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, mc.player.getYaw(), mc.player.getPitch()));
        }
    }

    @SubscribeEvent
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (ncpStrict.getValue()) {
            if (event.getPacket() instanceof PlayerMoveC2SPacket.Full || event.getPacket() instanceof PlayerMoveC2SPacket.PositionAndOnGround || event.getPacket() instanceof PlayerMoveC2SPacket.LookAndOnGround || event.getPacket() instanceof PlayerMoveC2SPacket.OnGroundOnly) {
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
            }

            if (event.getPacket() instanceof ClickSlotC2SPacket) {
                if (mc.player.isUsingItem()) mc.player.stopUsingItem();
                if (mc.player.isSprinting()) mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                if (mc.player.isSneaking()) mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
            }
        }
    }

    @SubscribeEvent
    public void onChangeHand(ChangeHandEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (airStrict.getValue() && !sneaking && (!mc.player.isRiding() && !mc.player.isSneaking() && (mc.player.isUsingItem() && items.getValue() && !grimStrict.getValue()))) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
            sneaking = true;
        }
    }

    @Override
    public void onDisable() {
        TraceWare.WORLD_MANAGER.setTimerMultiplier(1.0f);

        if (mc.player == null) return;

        if (airStrict.getValue() && sneaking) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        }

        sneaking = false;
    }

    public boolean shouldSlow() {
        return grimStrict.getValue() && mc.player.getActiveHand() == Hand.MAIN_HAND && (mc.player.getOffHandStack().getComponents().contains(DataComponentTypes.FOOD) || mc.player.getOffHandStack().getItem() == Items.SHIELD);
    }

    @SubscribeEvent
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (mc.options.sneakKey.isPressed() || !webSneak.getValue()) {
            if (webMode.getValue().equals("Normal") && !mc.player.isOnGround() && EntityUtils.isInWeb(mc.player)) {
                mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y - webSpeed.getValue().doubleValue(), mc.player.getVelocity().z);
            }

            if (webGrim.getValue()) {
                for (BlockPos position : getWebs()) {
                    mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK, position, Direction.DOWN));
                    mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, position, Direction.DOWN));
                }
            }
        }
    }

    @Override
    public String getMetaData() {
        return webMode.getValue();
    }

    public List<BlockPos> getWebs() {
        final List<BlockPos> blocks = new ArrayList<>();
        for (int x = 2; x > -2; --x) {
            for (int y = 2; y > -2; --y) {
                for (int z = 2; z > -2; --z) {
                    BlockPos position = mc.player.getBlockPos().add(x, y, z);
                    if (mc.world.getBlockState(position).getBlock() instanceof CobwebBlock) {
                        blocks.add(position);
                    }
                }
            }
        }
        return blocks;
    }
}