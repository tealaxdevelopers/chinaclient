/*
 * IgnoreModule — client-side chat ignore.
 *
 * Filters public chat messages and private messages (/msg, whispers) coming
 * from players on the ignored list. The ignored list is edited in the module
 * settings (right-click the module in the ClickGUI).
 */
package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetSetting;

import java.util.Locale;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;

public class IgnoreModule extends Module {
    public final BooleanSetting messagesSetting;
    public final BooleanSetting msgSetting;
    public final StringSetSetting ignoredSetting;

    public IgnoreModule() {
        super("Ignore", "Client-side ignore for chat messages and private messages.", ModuleCategory.MISC);
        messagesSetting = (BooleanSetting) add(new BooleanSetting("Messages", true));
        msgSetting = (BooleanSetting) add(new BooleanSetting("Msg", true));
        ignoredSetting = (StringSetSetting) add(new StringSetSetting("Ignored"));
        setDrawn(false);
    }

    @Override
    public void onToggle() {
        // nothing to clear; ignored list persists in config
    }

    @EventHandler
    private void onDisconnect(MinecraftDisconnectEvent event) {
        // keep the list; only clear transient state if any
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (!(event.getPacket() instanceof ClientboundPlayerChatPacket packet)) {
            return;
        }
        if (!messagesSetting.getValue()) {
            return;
        }
        Set<String> ignored = ignoredSetting.getValue();
        if (ignored == null || ignored.isEmpty()) {
            return;
        }
        // Packet handlers run on the Netty thread while the ClickGUI edits the
        // live setting set: iterate over a snapshot instead.
        Set<String> ignoredSnapshot = new HashSet<>(ignored);
        UUID senderUuid = packet.sender();
        String senderName = null;
        ClientPacketListener connection = ClientAccess.mc().getConnection();
        if (connection != null && senderUuid != null) {
            var info = connection.getPlayerInfo(senderUuid);
            if (info != null && info.getProfile() != null) {
                senderName = info.getProfile().name();
            }
        }
        if (senderName == null) {
            return;
        }
        // StringSetSetting.parseEntry() lowercases values added through the
        // GUI, but fromJson() loads config entries verbatim. Normalize here
        // too, otherwise a name saved as "Tealax" never matches the packet's
        // lowercase sender name.
        String lowerSender = senderName.toLowerCase(Locale.ROOT);
        for (String ignoredName : ignoredSnapshot) {
            if (ignoredName != null
                && ignoredName.toLowerCase(Locale.ROOT).trim().equals(lowerSender)) {
                event.cancel();
                return;
            }
        }
    }

    @EventHandler(priority = 200)
    private void onChatLine(ChatMessageEvent event) {
        if (event.getStage() != EventStage.Pre || event.getMessage() == null) {
            return;
        }
        String text = event.getMessage().getString();
        if (text == null || text.isEmpty()) {
            return;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        Set<String> ignored = ignoredSetting.getValue();
        if (ignored == null || ignored.isEmpty()) {
            return;
        }

        // Use the shared whisper matcher instead of scanning for the word
        // "whispers" anywhere in the text: that flagged ordinary public chat
        // mentioning whispers as a DM and routed it through the wrong setting.
        boolean isWhisper = ChatUtils.isIncomingWhisper(text);
        boolean ignoreMessages = messagesSetting.getValue();
        boolean ignoreMsg = msgSetting.getValue();

        for (String name : ignored) {
            String n = name.toLowerCase(Locale.ROOT).trim();
            if (n.isEmpty()) {
                continue;
            }
            if (isWhisper) {
                if (ignoreMsg && lower.contains(n)) {
                    event.cancel();
                    return;
                }
            } else {
                if (ignoreMessages && isSender(n, lower)) {
                    event.cancel();
                    return;
                }
            }
        }
    }

    private boolean isSender(String name, String message) {
        // Extract the leading sender token from common chat formats:
        //   "Name: message", "Name > message", "Name » message", "[rank] Name: message"
        int end = message.length();
        for (int i = 0; i < message.length(); i++) {
            char c = message.charAt(i);
            if (c == ':' || c == '>' || c == '\u00bb' || c == '\u203a') {
                end = i;
                break;
            }
        }
        String sender = message.substring(0, end).trim();
        // strip leading rank brackets like "[VIP] "
        int bracket = sender.lastIndexOf(']');
        if (bracket >= 0 && bracket + 1 < sender.length()) {
            sender = sender.substring(bracket + 1).trim();
        }
        // vanilla signed chat renders as "<Name> message": the '>' delimiter
        // leaves a leading '<' on the sender token, so strip it before comparing.
        if (sender.startsWith("<")) {
            sender = sender.substring(1).trim();
        }
        return sender.equals(name);
    }
}