package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.access.VisibleChatLinesAccess;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.Setting;

//#if MC_1_21_11
import java.util.HashMap;
//#else
import java.util.LinkedHashMap;
//#endif
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
//#if MC_1_21_11
import net.minecraft.client.GuiMessage.Line;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
//#endif
import net.minecraft.network.chat.Component;

public class AntiSpamModule extends Module {
    // Explicit protocol/www links, dotted hosts ending in a known TLD, and
    // IPv4 addresses. The old pattern matched any "word.word" (a normal
    // sentence like "Hello.World" was treated as a link) and its nested
    // quantifiers could backtrack catastrophically on long chat messages.
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)(?:https?://|www\\.)\\S+"
                    + "|\\b(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.){1,10}(?:com|net|org|io|gg|me|tv|co|uk|de|ru|cn|jp|kr|br|au|ca|us|xyz|top|site|online|shop|club|info|biz|dev|app|link|vip|cc|to|ly|in|id|fr|nl|pl|se|no|fi|dk|cz|tr|ir|kz|ua|by|ch|at|es|it|be|eu|edu|gov|mil|int)\\b(?:[/:?#]\\S*)?"
                    + "|\\b(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{1,5})?(?:/\\S*)?"
    );
    // "gg/..." only as its own token; the old pattern also matched the tail
    // of words such as "egg/".
    private static final Pattern INVITE_PATTERN = Pattern.compile("\\bgg/[a-zA-Z0-9]+");
//#if MC_1_21_11
    private final Map<String, MessageStack> messageStacks = new HashMap<>();
//#else
    private final Map<String, MessageStack> messageStacks = new LinkedHashMap<>(256, 0.75F, false) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, MessageStack> eldest) {
            return size() > 512;
        }
    };
//#endif
    public final Setting<Boolean> indicatorSetting;
    private final Setting<Boolean> linksSetting;
    private String pendingMessage;

    public AntiSpamModule() {
        super("AntiSpam", "Stacks similar chat messages with each other.", ModuleCategory.MISC);
        indicatorSetting = add(new BooleanSetting("Indicator", true));
        linksSetting = add(new BooleanSetting("Links", false));
        setDrawn(false);
    }

    @Override
    public void onToggle() {
        messageStacks.clear();
        pendingMessage = null;
    }

    @EventHandler
    private void onDisconnect(MinecraftDisconnectEvent event) {
        messageStacks.clear();
        pendingMessage = null;
    }

    @EventHandler(priority = 200)
    private void onChatLine(ChatMessageEvent event) {
        if (event.getStage() == EventStage.Pre) {
            if (event.getSignature() != null && event.getSignature().asByteBuffer().getInt() < 0) {
                return;
            }
            if (event.getTag()
                    == ChatUtils.MESSAGE_TAG) {
                return;
            }
            pendingMessage = event.getMessage().getString().toLowerCase(Locale.ROOT);
            if (linksSetting.getValue() && containsLink(pendingMessage)) {
                event.cancel();
                return;
            }
            if (indicatorSetting.getValue()) {
                messageStacks.computeIfPresent(pendingMessage, (message, stack) -> {
                    ((VisibleChatLinesAccess) ClientAccess.cnclientMinecraft.gui.getChat()).getVisible().remove(stack.line());
                    return stack;
                });
                messageStacks.putIfAbsent(pendingMessage, new MessageStack(1L, event.getLine()));
                long count = messageStacks.get(pendingMessage).count();
                if (count > 1L) {
                    event.setMessage(Component.empty()
                            .append(event.getMessage())
                            .append(Component.literal(" [x" + count + "]")));
                }
            }
        } else if (pendingMessage != null && indicatorSetting.getValue()) {
            messageStacks.computeIfPresent(pendingMessage, (message, stack) -> new MessageStack(stack.count() + 1L,
                    event.getLine()));
        }
    }

    private boolean containsLink(String message) {
        return URL_PATTERN.matcher(message).find() || INVITE_PATTERN.matcher(message).find();
    }

    private record MessageStack(long count, Line line) {}
}

