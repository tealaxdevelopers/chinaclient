package me.itsmahir.traceware.client.modules.impl.client.manager.components;

import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.impl.input.MouseInputEvent;
import me.itsmahir.traceware.api.events.impl.misc.SettingChangeEvent;
import me.itsmahir.traceware.api.settings.impl.BooleanSetting;
import me.itsmahir.traceware.api.settings.impl.CategorySetting;
import me.itsmahir.traceware.api.settings.impl.StringSetting;
import me.itsmahir.traceware.api.utils.chat.ChatUtils;
import me.itsmahir.traceware.client.modules.impl.client.manager.ManagerModule;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;

import static me.itsmahir.traceware.api.utils.IMinecraft.mc;

public class FriendComponent extends ManagerComponent {

    public BooleanSetting middleClick;
    public BooleanSetting friendlyFire;
    public BooleanSetting friendMessage;
    public StringSetting content;

    public FriendComponent(ManagerModule module) {
        super(module, "Friend", "The category containing all settings related to friends.");

        CategorySetting.Visibility vis = new CategorySetting.Visibility(category);

        middleClick = new BooleanSetting("Friend Middle Click", "MiddleClick", "Adds whichever entity you middle click to your friends list.", vis, true);
        friendlyFire = new BooleanSetting("Friend Friendly Fire", "FriendlyFire", "Disables the friend system and allows the attacking of friends.", vis, false);
        friendMessage = new BooleanSetting("Friend Message", "FriendMessage", "Sends a message to a player whenever you add them to your friends list.", vis, false);
        content = new StringSetting("Friend Content", "Content", "The message that will be sent to the people you add. $player is placeholder for their name.", new BooleanSetting.Visibility(friendMessage, true), "/msg $player I have just added you to my friends list!");

        module.addSetting(middleClick);
        module.addSetting(friendlyFire);
        module.addSetting(friendMessage);
        module.addSetting(content);
    }

    public void sendFriendMessage(String name) {
        if (mc.world == null || mc.player == null) return;
        if (!friendMessage.getValue()) return;

        if (mc.getNetworkHandler().getPlayerList().stream().noneMatch(player -> player.getProfile().getName().equalsIgnoreCase(name))) return;

        if (content.getValue().startsWith("/")) {
            mc.getNetworkHandler().sendChatCommand(content.getValue().substring(1).replace("$player", name));
        } else {
            mc.getNetworkHandler().sendChatMessage(content.getValue().replace("$player", name));
        }
    }

    @Override
    public void onSettingChange(SettingChangeEvent event) {
        if (event.getSetting().equals(friendlyFire)) {
            TraceWare.CHAT_MANAGER.warn(ChatUtils.getPrimary() + "Friendly fire" + ChatUtils.getSecondary() + " has been turned " + (friendlyFire.getValue() ? Formatting.GREEN + "on" + Formatting.RESET + ". Friends will now be attacked." : Formatting.RED + "off" + Formatting.RESET + ". Friends will now no longer be attacked."));
        }
    }

    @Override
    public void onMouseInput(MouseInputEvent event) {
        if (!middleClick.getValue()) return;
        if (event.getButton() != 2) return;
        if (mc.targetedEntity == null) return;
        if (!(mc.targetedEntity instanceof PlayerEntity player)) return;

        String name = player.getGameProfile().getName();

        if (TraceWare.FRIEND_MANAGER.contains(name)) {
            TraceWare.FRIEND_MANAGER.remove(name);
            TraceWare.CHAT_MANAGER.tagged("Successfully removed " + ChatUtils.getPrimary() + name + ChatUtils.getSecondary() + " from your friends list.", "MCF", "Friend");
        } else {
            TraceWare.FRIEND_MANAGER.add(name);
            TraceWare.CHAT_MANAGER.tagged("Successfully added " + ChatUtils.getPrimary() + name + ChatUtils.getSecondary() + " to your friends list.", "MCF", "Friend");
        }
    }
}