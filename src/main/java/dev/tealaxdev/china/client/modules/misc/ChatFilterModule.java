package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientPacketListenerSendChatEvent;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

//#if MC_1_21_11
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.network.chat.Component;

public class ChatFilterModule extends Module {
    private static final long SELF_MESSAGE_WINDOW_MILLIS = 5000L;
    public final Setting<Boolean> caseSensitiveSetting;
    private final Setting<Boolean> ignoreSelfSetting;
    private final Setting<Boolean> ignorePrivateMessagesSetting;
    private final ElapsedTimer lastSentTimer = new ElapsedTimer();
    private String lastSentMessage;

    public ChatFilterModule() {
        super("ChatFilter", "Filters chat messages based on your filters.", ModuleCategory.MISC, new String[0]);
        caseSensitiveSetting = add(new BooleanSetting("CaseSensitive", false));
        ignoreSelfSetting = add(new BooleanSetting("IgnoreSelf", true));
        Boolean ignorePrivateMessages = Boolean.valueOf(false);
        ignorePrivateMessagesSetting = add(new BooleanSetting("IgnorePM", ignorePrivateMessages));
        lastSentMessage = null;
    }

    @Override
    public void onEnable() {
        if (!isWorldUnavailable() && ClientContext.chatFilterRegistry.isEmpty()) {
            String notice = "You don't have any chat filters set. Use the \"%schatfilter add <id> <filter>\" command to add new filters."
                    .formatted(CommandRegistry.getPrefix());
            ChatUtils.printChat(
                    Component.nullToEmpty(notice),
                    ChatUtils.moduleSignature(this),
                    ChatUtils.MessagePriority.LOW);
        }
        lastSentMessage = null;
    }

    @EventHandler(priority = 200)
    private void onIncomingChat(ChatMessageEvent event) {
        if (event.getStage() != EventStage.Pre
                || event.getMessage() == null) {
            return;
        }
        GuiMessageTag tag = event.getTag();
        if (tag != null && tag != GuiMessageTag.system() && tag != GuiMessageTag.systemSinglePlayer() && tag != GuiMessageTag.chatNotSecure()) {
            return;
        }
        String text = event.getMessage().getString();
        if (text == null) {
            return;
        }
        if (ignoreSelfSetting.getValue() && lastSentMessage != null) {
            if (lastSentTimer.hasElapsed(SELF_MESSAGE_WINDOW_MILLIS)) {
                // The echo never arrived: do not keep suppressing unrelated
                // messages that happen to contain the stale text.
                lastSentMessage = null;
            } else if (text.contains(lastSentMessage)) {
                lastSentMessage = null;
                return;
            }
        }
        if (ignorePrivateMessagesSetting.getValue() && ChatUtils.isIncomingWhisper(text)) {
            return;
        }
        if (!ClientContext.chatFilterRegistry.isEmpty()
                && ClientContext.chatFilterRegistry.matchesMessage(text)) {
            event.cancel();
        }
    }

    @EventHandler
    private void onOutgoingChat(ClientPacketListenerSendChatEvent event) {
        if (!event.isCancelled()
                && event.getMessage() != null
                && ignoreSelfSetting.getValue()) {
            lastSentMessage = event.getMessage();
            lastSentTimer.reset();
        }
    }

}

