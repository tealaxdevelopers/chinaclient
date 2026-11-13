 














package grim.modules.client;

import grim.event.ChatEvent;
import grim.game.MinecraftClient;
import grim.modules.Category;
import grim.modules.Module;
import grim.settings.BoolSetting;
import grim.settings.SliderSetting;
import grim.settings.TextSetting;
import grim.util.Timer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class Spammer extends Module {
    
    private final BoolSetting disableOnLeave = new BoolSetting("Disable On Leave", true); 
    private final TextSetting message1 = new TextSetting("Message 1", "Hey"); 
    private final BoolSetting randomize = new BoolSetting("Randomize", false); 
    private final TextSetting message3 = new TextSetting("Message 3", ""); 
    private final SliderSetting delay = new SliderSetting("Delay", 1.0, 0.1, 60.0, 0.1); 
    private final BoolSetting autoSplitMessages = new BoolSetting("Auto Split Messages", false); 
    private final TextSetting message4 = new TextSetting("Message 4", ""); 
    private final SliderSetting splitDelay = new SliderSetting("Split Delay", 1.0, 0.0, 10.0, 0.1); 
    private final SliderSetting length = new SliderSetting("Length", 16.0, 1.0, 256.0, 1.0); 
    private final SliderSetting messageCount = new SliderSetting("Message Count", 1.0, 1.0, 5.0, 1.0); 
    private final BoolSetting includeUppercaseCharacters = new BoolSetting("Include Uppercase Characters", true); 
    private final BoolSetting bypassAntiSpam = new BoolSetting("Bypass Anti Spam", false); 
    private final SliderSetting splitLength = new SliderSetting("Split Length", 256.0, 1.0, 256.0, 1.0); 
    private final TextSetting message2 = new TextSetting("Message 2", ""); 
    private final BoolSetting disableOnDisconnect = new BoolSetting("Disable On Disconnect", true); 
    private final TextSetting message5 = new TextSetting("Message 5", ""); 

    private static final int CHAT_LIMIT = 256;
    private static final int MAX_QUEUE = 32;
    private static final String LOWER_ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final String MIXED_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final Timer sendTimer = new Timer();
    private final Timer splitTimer = new Timer();
    private final Deque<String> pending = new ArrayDeque<>();
    private final Random random = new Random();
    private int nextMessage;

    public Spammer() {
        super("Spammer", "Automatically sends configured chat messages", Category.CLIENT);
        registerSettings(disableOnLeave, message1, randomize, message3, delay, autoSplitMessages, message4, splitDelay, length, messageCount, includeUppercaseCharacters, bypassAntiSpam, splitLength, message2, disableOnDisconnect, message5);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        pending.clear();
        nextMessage = 0;
        sendTimer.reset();
        splitTimer.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        pending.clear();
        nextMessage = 0;
    }

    @Override
    public void onWorldLeave() {
        super.onWorldLeave();
        if (disableOnLeave.get()) {
            setEnabled(false);
        } else {
            pending.clear();
            sendTimer.reset();
            splitTimer.reset();
        }
    }

    @Override
    public void onChat(ChatEvent event) {
        if (!isEnabled() || !disableOnDisconnect.get() || event.getMessage() == null) {
            return;
        }
        String message = event.getMessage().toLowerCase(Locale.ROOT);
        boolean disconnected = message.contains("disconnected")
                || message.contains("connection lost")
                || message.contains("lost connection")
                || message.contains("kicked by")
                || message.contains("you are banned");
        if (disconnected) {
            setEnabled(false);
        }
    }

    @Override
    public void onTick() {
        if (!isEnabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getPlayer() == null) {
            return;
        }
        if (!pending.isEmpty()) {
            if (splitTimer.hasElapsed(splitDelayMillis())) {
                String part = pending.pollFirst();
                if (part != null && !part.isBlank()) {
                    client.sendChat(part);
                }
                splitTimer.reset();
                if (pending.isEmpty()) {
                    sendTimer.reset();
                }
            }
            return;
        }
        if (!sendTimer.hasElapsed(delayMillis())) {
            return;
        }
        String message = buildMessage();
        if (message.isEmpty()) {
            sendTimer.reset();
            return;
        }
        if (autoSplitMessages.get() && message.length() > Math.max(1, splitLength.getInt())) {
            pending.addAll(split(message, Math.max(1, splitLength.getInt())));
            splitTimer.reset();
            String first = pending.pollFirst();
            if (first != null && !first.isBlank()) {
                client.sendChat(first);
            }
            if (pending.isEmpty()) {
                sendTimer.reset();
            }
        } else {
            client.sendChat(message);
            sendTimer.reset();
        }
    }

    private String buildMessage() {
        List<String> pool = messagePool();
        if (pool.isEmpty()) {
            return "";
        }
        String base;
        if (randomize.get()) {
            base = pool.get(random.nextInt(pool.size()));
        } else {
            base = pool.get(nextMessage % pool.size());
            nextMessage = (nextMessage + 1) % pool.size();
        }
        StringBuilder builder = new StringBuilder(base == null ? "" : base.trim());
        if (bypassAntiSpam.get() && builder.length() < CHAT_LIMIT) {
            int padding = Math.max(1, Math.min(48, length.getInt()));
            padding = Math.min(padding, CHAT_LIMIT - builder.length() - 1);
            if (padding > 0) {
                builder.append(' ');
                String alphabet = includeUppercaseCharacters.get() ? MIXED_ALPHABET : LOWER_ALPHABET;
                for (int i = 0; i < padding; i++) {
                    builder.append(alphabet.charAt(random.nextInt(alphabet.length())));
                }
            }
        }
        return trimToChatLimit(builder.toString());
    }

    private List<String> messagePool() {
        TextSetting[] all = {message1, message2, message3, message4, message5};
        int count = Math.max(1, Math.min(all.length, messageCount.getInt()));
        List<String> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String message = all[i].get();
            if (message != null && !message.isBlank()) {
                result.add(message);
            }
        }
        return result;
    }

    private List<String> split(String message, int length) {
        String text = trimToChatLimit(message);
        List<String> parts = new ArrayList<>();
        for (int start = 0; start < text.length() && parts.size() < MAX_QUEUE; start += length) {
            parts.add(text.substring(start, Math.min(text.length(), start + length)));
        }
        return parts;
    }

    private String trimToChatLimit(String message) {
        return message.length() <= CHAT_LIMIT ? message : message.substring(0, CHAT_LIMIT);
    }

    private long delayMillis() {
        return Math.max(100L, Math.round(delay.get() * 1000.0));
    }

    private long splitDelayMillis() {
        return Math.max(0L, Math.round(splitDelay.get() * 1000.0));
    }

    public int getQueuedMessageCount() {
        return pending.size();
    }
}
