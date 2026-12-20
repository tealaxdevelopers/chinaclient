package dev.tealaxdev.china.client.modules.misc;


import dev.tealaxdev.china.client.events.ClientPacketListenerSendChatEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.render.FontRenderer;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;

import dev.tealaxdev.china.mixin.ServerboundChatCommandPacketAccessor;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;

public class AntiCyrillicModule extends Module {
    private static final Map<Character, String> TRANSLITERATIONS = createTransliterations();
    private static final int MESSAGE_LENGTH_LIMIT = 256;
    private final Setting<ModeChoice> modeSetting;

    public AntiCyrillicModule() {
        super("AntiCyrillic", "Replaces cyrillic letters in your messages with latin equivalents.", ModuleCategory.MISC);
        modeSetting = add(new EnumSetting<>("Mode", ModeChoice.CHAT));
    }

    @Override
    public String getInfo() {
        try {
            return FontRenderer.capitalize(modeSetting.getValue());
        } catch (Exception ignored) {
            return null;
        }
    }

    @EventHandler
    private void onCommandPacket(PacketEvent.Send event) {
        if (event.getPacket() instanceof ServerboundChatCommandPacket packet
                && modeSetting.getValue() != ModeChoice.CHAT) {
            ((ServerboundChatCommandPacketAccessor) (Object) packet).setCommand(normalizeCommand(packet.command()));
        }
    }

    @EventHandler
    private void onChatMessage(ClientPacketListenerSendChatEvent event) {
        if (modeSetting.getValue() != ModeChoice.COMMANDS) {
            String message = event.getMessage();
            event.setMessage(normalizeMessage(message));
        }
    }

    private String normalizeCommand(String command) {
        // Command packets carry no leading slash, so normalizeMessage() treated the
        // command name as an argument and transliterated it too. Keep the command
        // name intact and only rewrite the arguments.
        int separator = command.indexOf(' ');
        String normalized = separator < 0
                ? command
                : command.substring(0, separator + 1) + transliterate(command.substring(separator + 1));
        return limitLength(normalized);
    }

    private static String limitLength(String message) {
        if (message.length() <= MESSAGE_LENGTH_LIMIT) {
            return message;
        }
        int end = MESSAGE_LENGTH_LIMIT;
        // Never cut between the two halves of a surrogate pair (emoji etc.).
        if (Character.isHighSurrogate(message.charAt(end - 1))) {
            end--;
        }
        return message.substring(0, end);
    }

    private String normalizeMessage(String message) {
        String normalized = message;
        if (!normalized.startsWith("/")) {
            normalized = transliterate(normalized);
        } else {
            String[] words = normalized.split(" ");
            if (words.length > 1) {
                // Word 0 is the command name and must stay untouched; only
                // arguments are transliterated. Join with a separator BETWEEN
                // words: the old insert(0, word + " ") form appended a trailing
                // space to the last argument and changed the sent command.
                StringBuilder command = new StringBuilder(words[0]);
                for (int index = 1; index < words.length; index++) {
                    command.append(' ').append(transliterate(words[index]));
                }
                normalized = command.toString();
            }
        }
        return limitLength(normalized);
    }

    private String transliterate(String message) {
        String translated = message;
        for (int index = translated.length() - 1; index >= 0; index--) {
            char character = translated.charAt(index);
            if (TRANSLITERATIONS.containsKey(character)) {
                String prefix = translated.substring(0, index);
                String replacement = TRANSLITERATIONS.get(character);
                String suffix = translated.substring(index + 1);
                translated = joinTransliterationParts(prefix, replacement, suffix);
            }
        }
        return translated;
    }

    private static String joinTransliterationParts(String prefix, String replacement, String suffix) {
        String recipe = "\u0001\u0001\u0001";
        for (String part : new String[]{prefix, replacement, suffix}) {
            recipe = recipe.replaceFirst("\u0001", Matcher.quoteReplacement(part));
        }
        return recipe;
    }

    private static Map<Character, String> createTransliterations() {
        Map<Character, String> replacements = new HashMap<>();
        replacements.put('\u0401', "E");
        replacements.put('\u0410', "A");
        replacements.put('\u0411', "6");
        replacements.put('\u0412', "B");
        replacements.put('\u0413', "r");
        replacements.put('\u0414', "D");
        replacements.put('\u0415', "E");
        replacements.put('\u0416', ")I(");
        replacements.put('\u0417', "3");
        replacements.put('\u0418', "U");
        replacements.put('\u0419', "u'");
        replacements.put('\u041a', "K");
        replacements.put('\u041b', "JI");
        replacements.put('\u041c', "M");
        replacements.put('\u041d', "H");
        replacements.put('\u041e', "O");
        replacements.put('\u041f', "II");
        replacements.put('\u0420', "P");
        replacements.put('\u0421', "C");
        replacements.put('\u0422', "T");
        replacements.put('\u0423', "y");
        replacements.put('\u0424', "qp");
        replacements.put('\u0425', "X");
        replacements.put('\u0426', "U,");
        replacements.put('\u0427', "4");
        replacements.put('\u0428', "LLI");
        replacements.put('\u0429', "LLI,");
        replacements.put('\u042a', "'b");
        replacements.put('\u042b', "bI");
        replacements.put('\u042c', "b");
        replacements.put('\u042d', "3");
        replacements.put('\u042e', "IO");
        replacements.put('\u042f', "9I");
        replacements.put('\u0430', "a");
        replacements.put('\u0431', "6");
        replacements.put('\u0432', "B");
        replacements.put('\u0433', "r");
        replacements.put('\u0434', "D");
        replacements.put('\u0435', "e");
        replacements.put('\u0436', ")I(");
        replacements.put('\u0437', "3");
        replacements.put('\u0438', "u");
        replacements.put('\u0439', "u'");
        replacements.put('\u043a', "K");
        replacements.put('\u043b', "JI");
        replacements.put('\u043c', "M");
        replacements.put('\u043d', "H");
        replacements.put('\u043e', "o");
        replacements.put('\u043f', "n");
        replacements.put('\u0440', "p");
        replacements.put('\u0441', "c");
        replacements.put('\u0442', "T");
        replacements.put('\u0443', "y");
        replacements.put('\u0444', "qp");
        replacements.put('\u0445', "X");
        replacements.put('\u0446', "u,");
        replacements.put('\u0447', "4");
        replacements.put('\u0448', "LLI");
        replacements.put('\u0449', "LLI,");
        replacements.put('\u044a', "'b");
        replacements.put('\u044b', "bI");
        replacements.put('\u044c', "b");
        replacements.put('\u044d', "3");
        replacements.put('\u044e', "IO");
        replacements.put('\u044f', "9I");
        replacements.put('\u0451', "E");
        return replacements;
    }

    public enum ModeChoice implements NamedEntry {
        CHAT("Chat"), COMMANDS("Commands"), BOTH("Both");

        private final String displayName;

        ModeChoice(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String getName() {
            return displayName;
        }
    }
}
