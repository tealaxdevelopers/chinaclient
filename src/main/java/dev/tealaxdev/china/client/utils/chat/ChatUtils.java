package dev.tealaxdev.china.client.utils.chat;

import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.render.DynamicColorStyle;

import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.managers.CommandRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.client.NotificationsModule;
import dev.tealaxdev.china.client.modules.hud.WatermarkModule;

import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
//#if MC_1_21_11
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public final class ChatUtils implements ClientAccess {
   private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
   public static final MessageSignature DEFAULT_SIGNATURE;
   private static final NotificationsModule NOTIFICATIONS;
   public static final GuiMessageTag MESSAGE_TAG;
   private static final Pattern ARROW_WHISPER_PATTERN;
   public static final List<Pattern> INCOMING_WHISPER_PATTERNS;
   public static final List<Pattern> OUTGOING_WHISPER_PATTERNS;

   /**
    * Legacy RGB colour of a chat formatting code, or null for style-only codes.
    * 26.2 removed ChatFormatting#getColor; the colour lives in TextColor there.
    *
    * @param formatting chat formatting code
    * @return 24-bit RGB colour or null
    */
   public static Integer formattingColor(ChatFormatting formatting) {
      //#if MC_26_2
      TextColor color = TextColor.fromLegacyFormat(formatting);
      return color == null ? null : color.getValue();
      //#else
      return formatting.getColor();
      //#endif
   }

   public static boolean isIncomingWhisper(String message) {
      if (message == null) {
         return false;
      }
      String username = ClientAccess.mc().getUser().getName().toLowerCase(Locale.ROOT);
      // Only skip when the name is a whole token: "catlover whispers: hi"
      // starts with "cat" but is a whisper addressed to us, not sent by us.
      if (startsWithNameToken(message, username)) return false;
      if (message.contains(" шепчет: ") || message.contains(" шепчет тебе: ")) return true;
      for (Pattern pattern : INCOMING_WHISPER_PATTERNS) {
         if (pattern == ARROW_WHISPER_PATTERN) {
            // "Sender -> Receiver: text" is a whisper to us only when we are
            // the receiver; matching every arrow line also flagged public
            // chat between two other players as a direct message.
            var matcher = ARROW_WHISPER_PATTERN.matcher(message);
            if (matcher.find()) {
               String receiver = matcher.group(2);
               if (receiver.equalsIgnoreCase(username) || receiver.equalsIgnoreCase("me")) return true;
            }
            continue;
         }
         if (pattern.matcher(message).find()) return true;
      }
      return false;
   }

   /** True when the message starts with the name followed by a non-word character. */
   private static boolean startsWithNameToken(String message, String lowerCaseName) {
      String lowerMessage = message.toLowerCase(Locale.ROOT);
      if (!lowerMessage.startsWith(lowerCaseName)) {
         return false;
      }
      if (lowerMessage.length() == lowerCaseName.length()) {
         return true;
      }
      char next = lowerMessage.charAt(lowerCaseName.length());
      return !Character.isLetterOrDigit(next) && next != '_';
   }

   public static ClickEvent suggestCommand(String command) {
      return new SuggestCommand(CommandRegistry.getPrefix() + command);
   }

   public static Component createPrefix() {
      WatermarkModule watermark = ClientContext.getModule(WatermarkModule.class);
      String clientName = watermark != null ? watermark.getClientName() : CNClient.NAME;
      Supplier<Integer> bracketColor = NOTIFICATIONS != null ? NOTIFICATIONS::getBracketColor : () -> 0xFF555555;
      Supplier<Integer> watermarkColor = NOTIFICATIONS != null ? NOTIFICATIONS::getWatermarkColor : () -> 0xFFFFFFFF;
      return Component.empty()
         .append(Component.literal("[").withStyle((UnaryOperator<Style>)style -> withDynamicColor(style, bracketColor)))
         .append(Component.literal(clientName).withStyle((UnaryOperator<Style>)style -> withDynamicColor(style, watermarkColor)))
         .append(Component.literal("]").withStyle((UnaryOperator<Style>)style -> withDynamicColor(style, bracketColor)));
   }

   public static Component bracketedText(String text) {
      return Component.empty().append(Component.literal("[").withStyle(ChatFormatting.GRAY))
         .append(text).append(Component.literal("]").withStyle(ChatFormatting.GRAY));
   }

   public static MessageSignature objectSignature(Object value) {
      return createSignature(-Math.abs(value.hashCode()));
   }

   private ChatUtils() {
   }

   static {
      DEFAULT_SIGNATURE = createSignature(-1);
      NOTIFICATIONS = ClientContext.getModule(NotificationsModule.class);
      if (NOTIFICATIONS == null) {
         LOGGER.warn("NotificationsModule not found during ChatUtils initialization");
      }
      MESSAGE_TAG = new GuiMessageTag(-1, null, Component.empty(), "cnclient");
      ARROW_WHISPER_PATTERN = Pattern.compile("^(\\w{3,16}) -> (\\w{3,16}): (.*)");
      INCOMING_WHISPER_PATTERNS = List.of(
         Pattern.compile("^From (\\w{3,16}): (.*)"),
         Pattern.compile("^from (\\w{3,16}): (.*)"),
         Pattern.compile("^(\\w{3,16}) whispers: (.*)"),
         Pattern.compile("^(\\w{3,16}) -> me (.*)"),
         Pattern.compile("^(\\w{3,16}) whispers to you: (.*)"),
         Pattern.compile("^(\\w{3,16}) says: (.*)"),
         Pattern.compile("^(\\w{3,16}) пишет: (.*)"),
         ARROW_WHISPER_PATTERN
      );
      OUTGOING_WHISPER_PATTERNS = List.of(
         Pattern.compile("^To (\\w{3,16}): (.*)"),
         Pattern.compile("^to (\\w{3,16}): (.*)"),
         Pattern.compile("^\\[me -> (\\w{3,16})\\] (.*)"),
         Pattern.compile("^You whisper to (\\w{3,16}): (.*)"),
         Pattern.compile("^К (\\w{3,16}): (.*)"),
         ARROW_WHISPER_PATTERN
      );
   }

   public static void sendChatOrCommand(String message) {
      // Callers include worker threads (Notifications totem messages); chat signing and
      // the last-seen-message tracker are main-thread state, so hop over first.
      if (!ClientAccess.mc().isSameThread()) {
         ClientAccess.mc().execute(() -> sendChatOrCommand(message));
         return;
      }
      var player = ClientAccess.mc().player;
      if (player == null) return;
      ClientPacketListener connection = player.connection;
      if (connection == null || message == null) return;
      if (message.startsWith("/")) connection.sendCommand(message.substring(1));
      else connection.sendChat(message);
   }

   public static boolean isOutgoingWhisper(String message) {
      if (message == null) {
         return false;
      }
      String username = ClientAccess.mc().getUser().getName().toLowerCase(Locale.ROOT);
      boolean startsWithUsername = startsWithNameToken(message, username);
      for (Pattern pattern : OUTGOING_WHISPER_PATTERNS) {
         if ((pattern != ARROW_WHISPER_PATTERN || startsWithUsername) && pattern.matcher(message).find()) return true;
      }
      return false;
   }

   public static Style withDynamicColor(Style style, Supplier<Integer> colorSupplier) {
      return ((DynamicColorStyle)(Object)style.withColor(ThreadLocalRandom.current().nextInt())).cnclient$withColor(colorSupplier);
   }

   public static Component rainbowText(String text, Supplier<Integer> offsetSupplier, Color baseColor) {
      MutableComponent result = Component.empty();
      float[] hsb = Color.RGBtoHSB(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), null);
      for (int index = 0; index < text.length(); index++) {
         int characterIndex = index;
         result.append(Component.literal(String.valueOf(text.charAt(index))).withStyle(
            (UnaryOperator<Style>) style -> withDynamicColor(style, () ->
               ColorUtils.rainbow(characterIndex * offsetSupplier.get(), hsb[1], hsb[2], 255).getRGB())
         ));
      }
      return result;
   }

   public static void printChat(Component message, MessageSignature signature, MessagePriority priority) {
      MutableComponent decorated = Component.empty()
         .append(Component.literal("[").withStyle((UnaryOperator<Style>)style -> style.withColor(priority.getColor().darker().hashCode())))
         .append(Component.literal("!").withStyle((UnaryOperator<Style>)style -> style.withColor(priority.getColor().hashCode())))
         .append(Component.literal("] ").withStyle((UnaryOperator<Style>)style -> style.withColor(priority.getColor().darker().hashCode())));
      printChat(decorated.append(message), signature);
   }

   public static void printChat(Component message, MessageSignature signature) {
      ClientAccess.mc().execute(() -> {
         try {
//#if MC_1_21_11
            ClientAccess.mc().gui.getChat().addMessage(
//#else
            ClientAccess.mc().gui.getChat().addPlayerMessage(
//#endif
               Component.empty().append(createPrefix()).append(" ").append(message), signature, MESSAGE_TAG);
         } catch (RuntimeException failure) {
            LOGGER.warn("Could not display chat message", failure);
         }
      });
   }

   public static MessageSignature moduleSignature(Module module) {
      return createSignature(-Math.abs(module.getName().hashCode()));
   }

   public static void printChat(Component message, int id) {
      printChat(message, createSignature(id));
   }

   public static MutableComponent watermarkText(String text) {
      return text == null ? Component.empty() : Component.literal(text).withStyle((UnaryOperator<Style>)style ->
         withDynamicColor(style, () -> NOTIFICATIONS != null && NOTIFICATIONS.watermarkSetting != null
            ? NOTIFICATIONS.watermarkSetting.getValue().hashCode() : 0));
   }

   public static MessageSignature createSignature(int id) {
      return new MessageSignature(ByteBuffer.allocate(256).putInt(id).array());
   }

   public enum MessagePriority {
      HIGH { @Override public Color getColor() { return new Color(225, 10, 10); } },
      MID { @Override public Color getColor() { return new Color(225, 170, 10); } },
      LOW { @Override public Color getColor() { return new Color(225, 225, 225); } };

      public abstract Color getColor();
   }
}

