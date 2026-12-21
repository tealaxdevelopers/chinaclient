package dev.tealaxdev.china.client.modules.misc;


import java.util.function.Predicate;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ClientPacketListenerSendChatEvent;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.MinecraftDisconnectEvent;
import dev.tealaxdev.china.client.events.PacketEvent;
import dev.tealaxdev.china.client.events.HudRenderEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.audio.BuiltinSound;
import dev.tealaxdev.china.client.utils.ClampedInterpolatedFloat;
import dev.tealaxdev.china.client.audio.SoundClip;
import dev.tealaxdev.china.client.managers.SoundManager;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;
import dev.tealaxdev.china.client.settings.SettingLabelCondition;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.utils.collections.NamedIdentifier;
import dev.tealaxdev.china.client.modules.misc.SocialEntry;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.managers.ModuleRegistry;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.BooleanSetting;
import dev.tealaxdev.china.client.settings.ColorSetting;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.IdentifierSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;

import java.awt.Color;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
//#if MC_1_21_11
//#else
import java.util.Locale;
//#endif
import java.util.Optional;
//#if MC_1_21_11
//#else
import java.util.Set;
//#endif
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
//#if MC_1_21_11
import net.minecraft.client.GuiMessageTag;
//#else
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//#endif
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.util.thread.BlockableEventLoop;

public class BetterChatModule extends Module {
   private static final Pattern NUMERIC_MESSAGE_PATTERN;
//#if MC_1_21_11
//#else
   private static final Set<String> PRIVATE_MESSAGE_COMMANDS;
   private static final Set<String> REPLY_COMMANDS;
//#endif
   public static boolean addingMessageToDisplayQueue;
   public static boolean clearingChatFromDebugKey;
   private static BetterChatModule instance;
   final Setting<Boolean> timestampsSetting;
   private final Setting<Boolean> onlyServerSetting;
   private final Setting<FormatChoice> formatSetting;
   private final Setting<Color> textColorSetting;
   private final Setting<Color> bracketsColorSetting;
   final Setting<Boolean> rainbowSetting;
   private final Setting<Integer> rainbowAmountSetting;
   private final Setting<String> leftBracketSetting;
   private final Setting<String> rightBracketSetting;
   private final Setting<Boolean> mentionSoundSetting;
   private final Setting<NamedIdentifier> mentionSoundModeSetting;
   private final Setting<Float> mentionVolumeSetting;
   private final Setting<Boolean> privateMessageSoundSetting;
   private final Setting<NamedIdentifier> privateMessageSoundModeSetting;
   private final Setting<Float> privateMessageVolumeSetting;
//#if MC_1_21_11
//#else
   private final Setting<Boolean> replySetting;
//#endif
   final Setting<Boolean> animationSetting;
   public final Setting<TypeChoice> typeSetting;
   public final Setting<Float> speedSetting;
   public final Setting<Integer> alphaSetting;
   public final Setting<Boolean> alwaysSetting;
   private final Setting<Boolean> messageSetting;
   private final Setting<String> prefixSetting;
   private final Setting<String> suffixSetting;
   public final Setting<Boolean> highlightSetting;
   public final Setting<Color> colorSetting;
   private final Setting<Boolean> selfHighlightSetting;
   private final Setting<Boolean> friendsHighlightSetting;
   private final Setting<Boolean> enemiesHighlightSetting;
   public final Setting<Boolean> longChatHistorySetting;
   public final Setting<Boolean> noResetSetting;
   public final ClampedInterpolatedFloat bounceAnimation;
   private boolean outgoingMessagePending;
//#if MC_1_21_11
//#else
   private String replyTarget;
   private String replyCommand = "msg";
//#endif

   private void restartBounceAnimation() {
      if (this.isAnimationEnabled()) {
         Setting<TypeChoice> animationType = this.typeSetting;
         if (animationType.getValue() == BetterChatModule.TypeChoice.BOUNCE) {
            this.bounceAnimation.setValue(true);
            return;
         }
      }
   }

   public static BetterChatModule getInstance() {
      return instance;
   }

//#if MC_1_21_11
//#else
   @Override
   public void onDisable() {
      this.replyTarget = null;
      this.outgoingMessagePending = false;
   }

//#endif

   @EventHandler
   private void onMinecraftDisconnectEvent(MinecraftDisconnectEvent event) {
      // A sent-chat packet sets this flag; if the client disconnects before the
      // echoed message arrives it stays true and suppresses the mention sound
      // on the first message of the next session.
//#if MC_1_21_11
//#else
      // /r would target the previous server's player after a reconnect.
      this.replyTarget = null;
//#endif
      this.outgoingMessagePending = false;
   }
   public FormattedText highlightNames(FormattedText text) {
      if (!this.isToggled() || !this.highlightSetting.getValue()) return text;
      List<NameHighlight> names = new ArrayList<>();
      if (this.selfHighlightSetting.getValue()) {
         names.add(new NameHighlight(ClientAccess.mc().getUser().getName(), this.colorSetting.getValue()));
      }
      var socials = ClientContext.socialRegistry;
      if (socials != null) {
         for (SocialRole role : List.of(SocialRole.FRIEND, SocialRole.ENEMY)) {
            if (!(role == SocialRole.FRIEND ? this.friendsHighlightSetting : this.enemiesHighlightSetting).getValue()) continue;
            for (Object entry : socials.getRegistry()) {
               if (entry instanceof SocialEntry social && social.role() == role) {
                  names.add(new NameHighlight(social.name(), role == SocialRole.FRIEND ? socials.getFriendColor() : socials.getEnemyColor()));
               }
            }
         }
      }
      if (names.isEmpty()) return text;
      MutableComponent result = Component.empty();
      text.visit((style, segment) -> {
         int cursor = 0;
         int unhighlightedStart = 0;
         while (cursor < segment.length()) {
            NameHighlight longest = null;
            for (NameHighlight candidate : names) {
               String name = candidate.name();
               int end = cursor + name.length();
               if (name.isEmpty() || end > segment.length() || !segment.regionMatches(cursor, name, 0, name.length())) continue;
               if (cursor > 0 && isNameLetter(segment.charAt(cursor - 1))) continue;
               if (end < segment.length() && isNameLetter(segment.charAt(end))) continue;
               if (longest == null || name.length() > longest.name().length()) longest = candidate;
            }
            if (longest == null) {
               cursor++;
               continue;
            }
            if (cursor > unhighlightedStart) {
               result.append(Component.literal(segment.substring(unhighlightedStart, cursor)).setStyle(style));
            }
            int end = cursor + longest.name().length();
            Color color = longest.color();
            Style highlightedStyle = Style.EMPTY.withColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 255).getRGB())
               .withBold(style.isBold()).withItalic(style.isItalic()).withStrikethrough(style.isStrikethrough())
               .withUnderlined(style.isUnderlined()).withObfuscated(style.isObfuscated());
            result.append(Component.literal(segment.substring(cursor, end)).setStyle(highlightedStyle));
            cursor = end;
            unhighlightedStart = cursor;
         }
         if (unhighlightedStart < segment.length()) {
            result.append(Component.literal(segment.substring(unhighlightedStart)).setStyle(style));
         }
         return Optional.empty();
      }, Style.EMPTY);
      return result;
   }

   private static boolean isNameLetter(char character) {
      // Minecraft names are [A-Za-z0-9_]; treating digits/underscore as
      // boundaries highlighted "Player" inside "Player_12" or "Player2".
      return Character.isLetterOrDigit(character) || character == '_';
   }

   private record NameHighlight(String name, Color color) {}

   public boolean isAnimationEnabled() {
      return this.isToggled() && this.animationSetting.getValue();
   }

   static {
      NUMERIC_MESSAGE_PATTERN = Pattern.compile(("^\\d+$"));
//#if MC_1_21_11
//#else
      PRIVATE_MESSAGE_COMMANDS = Set.of("msg", "m", "w", "tell", "whisper", "pm", "message");
      REPLY_COMMANDS = Set.of("r", "reply");
//#endif
      addingMessageToDisplayQueue = false;
      clearingChatFromDebugKey = false;
   }

   private void playMentionSound(ChatMessageEvent event) {
      Setting<Boolean> mentionToggle = this.mentionSoundSetting;
      if (!mentionToggle.getValue()) {
         return;
      }
      Component mentionMessage = event.getMessage();
      String messageText = mentionMessage.getString();
      String lowercaseMessage = messageText.toLowerCase(java.util.Locale.ROOT);
      Setting<Boolean> privateMessageToggle = this.privateMessageSoundSetting;
      if (privateMessageToggle.getValue()) {
         if (ChatUtils.isIncomingWhisper(lowercaseMessage)) {
            return;
         }
      }
      if (this.outgoingMessagePending) {
         return;
      }
      Minecraft client = ClientAccess.mc();
      User user = client.getUser();
      String username = user.getName();
      if (lowercaseMessage.contains(username.toLowerCase(java.util.Locale.ROOT))) {
         SoundManager soundManager = ClientContext.soundManager;
         Setting<NamedIdentifier> selectedSound = this.mentionSoundModeSetting;
         NamedIdentifier soundId = selectedSound.getValue();
         SoundClip sound = soundManager.getSound(soundId);
         Setting<Float> selectedVolume = this.mentionVolumeSetting;
         float volume = selectedVolume.getValue();
         sound.play(volume);
      }
   }

   @EventHandler
   private void onChatAnimationRender(HudRenderEvent event) {
      ClampedInterpolatedFloat animation = this.bounceAnimation;
      clearBounceTarget(animation);
      this.bounceAnimation.updateAndGet();
   }

   private static void clearBounceTarget(ClampedInterpolatedFloat animation) {
      animation.setTarget(0.0F);
   }

   @EventHandler
   private void onConnectionSendPacketEvent(PacketEvent.Send event) {
      if (event.isCancelled()) {
         return;
      }
      if (!(event.getPacket() instanceof ServerboundChatPacket)
         && !(event.getPacket() instanceof ServerboundChatCommandPacket)) {
         return;
      }
      this.outgoingMessagePending = true;
   }

//#if MC_1_21_11
//#else
   public String rewriteOutgoingCommand(String command) {
      if (command == null || command.isEmpty()) {
         return command;
      }
      String[] parts = command.split("\\s+", 3);
      String commandName = parts[0].toLowerCase(Locale.ROOT);
      if (this.replySetting.getValue() && parts.length >= 2 && PRIVATE_MESSAGE_COMMANDS.contains(commandName)) {
         this.replyTarget = parts[1];
         this.replyCommand = commandName;
         return command;
      }
      if (!this.replySetting.getValue() || this.replyTarget == null || !REPLY_COMMANDS.contains(commandName)) {
         return command;
      }

      String message = command.substring(parts[0].length()).trim();
      if (message.isEmpty()) {
         // Bare "/r" must not become an incomplete "msg <target>" command.
         return command;
      }
      return this.replyCommand + " " + this.replyTarget + " " + message;
   }

//#endif
   private void playPrivateMessageSound(ChatMessageEvent event) {
      if (event.isCancelled()) {
         return;
      }
      Setting<Boolean> privateMessageToggle = this.privateMessageSoundSetting;
      if (!privateMessageToggle.getValue() || event.getMessage() == null) {
         return;
      }
      Component privateMessage = event.getMessage();
      String messageText = privateMessage.getString();
      if (!ChatUtils.isIncomingWhisper(messageText)) {
         return;
      }
      Minecraft soundClient = ClientAccess.mc();
      Runnable soundTask = () -> {
         SoundManager soundManager = ClientContext.soundManager;
         Setting<NamedIdentifier> selectedSound = this.privateMessageSoundModeSetting;
         NamedIdentifier soundId = selectedSound.getValue();
         SoundClip sound = soundManager.getSound(soundId);
         Setting<Float> selectedVolume = this.privateMessageVolumeSetting;
         float volume = selectedVolume.getValue();
         sound.play(volume);
      };
      ((BlockableEventLoop)soundClient).executeIfPossible(soundTask);
   }

   @EventHandler
   private void onChatMessage(ChatMessageEvent event) {
      if (event.isCancelled() || event.getStage() != EventStage.Pre) {
         return;
      }
      this.playPrivateMessageSound(event);
      this.playMentionSound(event);
      this.prependTimestamp(event);
      this.restartBounceAnimation();
      this.outgoingMessagePending = false;
   }

   @EventHandler
   private void onClientPacketListenerSendChatEvent(ClientPacketListenerSendChatEvent event) {
      // The send-chat event is cancellable (ClientPacketListenerChatTimeMixin
      // aborts the send when a handler cancels it); do not decorate a message
      // that is never going to be sent.
      if (event.isCancelled()) {
         return;
      }
      String message = event.getMessage();
      Pattern numericPattern = NUMERIC_MESSAGE_PATTERN;
      Matcher numericMessage = numericPattern.matcher(message);
      if (numericMessage.matches()) {
         return;
      }
      Setting<Boolean> messageToggle = this.messageSetting;
      if (!messageToggle.getValue()) {
         return;
      }
      Setting<String> selectedPrefix = this.prefixSetting;
      String prefix = selectedPrefix.getValue();
      Setting<String> selectedSuffix = this.suffixSetting;
      String suffix = selectedSuffix.getValue();
      // Preserve the original formatter's sequential placeholder replacement.
      message = "\u0001\u0001 \u0001"
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(prefix)))
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(message)))
         .replaceFirst("\u0001", Matcher.quoteReplacement(String.valueOf(suffix)));
      message = truncateSafely(message, 256);
      event.setMessage(message);
   }

   private static String truncateSafely(String message, int maximumLength) {
      if (message.length() <= maximumLength) {
         return message;
      }
      int end = maximumLength;
      // Never cut between the two halves of a surrogate pair (emoji etc.).
      if (Character.isHighSurrogate(message.charAt(end - 1))) {
         end--;
      }
      return message.substring(0, end);
   }

   private void prependTimestamp(ChatMessageEvent event) {
      Setting<Boolean> timestampsToggle = this.timestampsSetting;
      if (!timestampsToggle.getValue()) {
         return;
      }
      GuiMessageTag tag = event.getTag();
      if (tag != GuiMessageTag.system()
         && tag != GuiMessageTag.systemSinglePlayer()
         && tag != GuiMessageTag.chatNotSecure()) {
         Setting<Boolean> onlyServerToggle = this.onlyServerSetting;
         if (onlyServerToggle.getValue()) {
            return;
         }
      }
      MutableComponent timestamp = Component.empty();
      Setting<String> selectedLeftBracket = this.leftBracketSetting;
      String leftBracket = selectedLeftBracket.getValue();
      MutableComponent leftBracketText = Component.literal(leftBracket);
      UnaryOperator<Style> leftBracketStyle = style -> {
         Setting<Color> selectedColor = this.bracketsColorSetting;
         Color color = selectedColor.getValue();
         int rgb = color.hashCode();
         return style.withColor(rgb);
      };
      Component leftBracketStyled = leftBracketText.withStyle(leftBracketStyle);
      timestamp = timestamp.append(leftBracketStyled);
      Setting<FormatChoice> selectedFormat = this.formatSetting;
      BetterChatModule.FormatChoice format = selectedFormat.getValue();
      Date now = new Date();
      String formattedTime = format.format(now);
      MutableComponent formattedTimestampText = Component.literal(formattedTime);
      UnaryOperator<Style> timestampStyle = style -> {
         Setting<Color> selectedColor = this.textColorSetting;
         Color color = selectedColor.getValue();
         int rgb = color.hashCode();
         return style.withColor(rgb);
      };
      Component styledTimestampText = formattedTimestampText.withStyle(timestampStyle);
      timestamp = timestamp.append(styledTimestampText);
      Setting<String> selectedRightBracket = this.rightBracketSetting;
      String rightBracket = selectedRightBracket.getValue();
      MutableComponent rightBracketText = Component.literal(rightBracket);
      UnaryOperator<Style> rightBracketStyle = style -> {
         Setting<Color> selectedColor = this.bracketsColorSetting;
         Color color = selectedColor.getValue();
         int rgb = color.hashCode();
         return style.withColor(rgb);
      };
      Component rightBracketStyled = rightBracketText.withStyle(rightBracketStyle);
      timestamp = timestamp.append(rightBracketStyled);
      MutableComponent prefix = timestamp.append(" ");
      Setting<Boolean> rainbowToggle = this.rainbowSetting;
      if (rainbowToggle.getValue()) {
         MutableComponent rainbowPrefix = Component.empty();
         Component timestampContent = prefix;
         String timestampText = timestampContent.getString();
         Supplier<Integer> rainbowAmount = () -> {
            Setting<Integer> selectedAmount = this.rainbowAmountSetting;
            int amount = selectedAmount.getValue();
            int multiplier = 10;
            return (int)(amount * multiplier);
         };
         Setting<Color> selectedColor = this.textColorSetting;
         Color rainbowColor = selectedColor.getValue();
         Component rainbowTimestamp = ChatUtils.rainbowText(timestampText, rainbowAmount, rainbowColor);
         prefix = rainbowPrefix.append(rainbowTimestamp);
      }
      Component message = event.getMessage();
      Component timestampedMessage = prefix.append(message);
      event.setMessage(timestampedMessage);
   }

   public static void bindReferencedModules(ModuleRegistry registry) {
      instance = (BetterChatModule)registry.getModule(
         BetterChatModule.class
      );
   }

   public BetterChatModule() {
      super("BetterChat", "Allows you to customize your chat as you please.", ModuleCategory.MISC, new String[0]);
      BooleanSetting timestamps = new BooleanSetting("Timestamps", false);
      timestamps.markVisibilityDependency();
      this.timestampsSetting = this.add(timestamps);
      this.onlyServerSetting = this.add(new BooleanSetting("OnlyServer", true).dependsOn(this.timestampsSetting));
      Predicate<Object> formatVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.formatSetting = this.add(new EnumSetting<>("Format", FormatChoice.MINUTES, formatVisibility));
      Predicate<Object> textColorVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.textColorSetting = this.add(new ColorSetting("TextColor", new Color(-1, true), textColorVisibility));
      Predicate<Object> bracketsColorVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.bracketsColorSetting = this.add(new ColorSetting("BracketsColor", new Color(-8355712, true), bracketsColorVisibility));
      Predicate<Object> rainbowVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.rainbowSetting = this.add(new BooleanSetting("Rainbow", false, rainbowVisibility));
      Predicate<Object> rainbowAmountVisibility = ignored -> this.timestampsSetting.isExpanded() && this.rainbowSetting.getValue();
      this.rainbowAmountSetting = this.add(new NumberSetting<>("RainbowAmount", 10, 1, 100, rainbowAmountVisibility));
      Predicate<Object> leftBracketVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.leftBracketSetting = this.add(new StringSetting("LeftBracket", "<", leftBracketVisibility));
      Predicate<Object> rightBracketVisibility = ignored -> this.timestampsSetting.isExpanded();
      this.rightBracketSetting = this.add(new StringSetting("RightBracket", ">", rightBracketVisibility));
      BooleanSetting mentionSound = new BooleanSetting("MentionSound", false);
      mentionSound.markVisibilityDependency();
      this.mentionSoundSetting = this.add(mentionSound);
      this.mentionSoundModeSetting = this.add(new IdentifierSetting("SoundMode", BuiltinSound.CSS.getIdentifier()).dependsOn(this.mentionSoundSetting));
      this.mentionVolumeSetting = this.add(new NumberSetting<>("Volume", 1.0F, 0.0F, 1.0F).dependsOn(this.mentionSoundSetting));
      BooleanSetting privateMessageSoundToggle = new BooleanSetting("PMSound", false);
      privateMessageSoundToggle.markVisibilityDependency();
      this.privateMessageSoundSetting = this.add(privateMessageSoundToggle);
      this.privateMessageSoundModeSetting = this.add(new IdentifierSetting("SoundMode", BuiltinSound.VK.getIdentifier()).dependsOn(this.privateMessageSoundSetting));
      this.privateMessageVolumeSetting = this.add(new NumberSetting<>("Volume", 0.5F, 0.0F, 1.0F).dependsOn(this.privateMessageSoundSetting));
//#if MC_1_21_11
//#else
      BooleanSetting reply = new BooleanSetting("Reply", true);
      this.replySetting = this.add(reply);
      reply.setChangeCallback(() -> {
         if (!reply.getValue()) {
            this.replyTarget = null;
         }
      });
//#endif
      BooleanSetting animation = new BooleanSetting("Animation", false);
      animation.markVisibilityDependency();
      this.animationSetting = this.add(animation);
      Predicate<Object> animationTypeVisibility = ignored -> this.animationSetting.isExpanded();
      this.typeSetting = this.add(new EnumSetting<>("Type", TypeChoice.HORIZONTAL, animationTypeVisibility));
      Predicate<Object> animationSpeedVisibility = ignored -> this.animationSetting.isExpanded();
      this.speedSetting = this.add(new NumberSetting<>("Speed", 1.0F, 0.1F, 3.0F, animationSpeedVisibility));
      this.alphaSetting = this.add(new NumberSetting<>("Alpha", 250, 0, 1000).withUnit("ms").dependsOn(this.animationSetting));
      this.alwaysSetting = this.add(new BooleanSetting("Always", false).dependsOn(this.animationSetting));
      BooleanSetting message = new BooleanSetting("Message", false);
      message.markVisibilityDependency();
      this.messageSetting = this.add(message);
      this.prefixSetting = this.add(new StringSetting("Prefix", "").dependsOn(this.messageSetting));
      this.suffixSetting = this.add(new StringSetting("Suffix", "⋆ ᴍɪᴏ").dependsOn(this.messageSetting));
      BooleanSetting highlight = new BooleanSetting("Highlight", false);
      highlight.markVisibilityDependency();
      this.highlightSetting = this.add(highlight);
      this.selfHighlightSetting = this.add(new BooleanSetting("Self", true).dependsOn(this.highlightSetting));
      this.friendsHighlightSetting = this.add(new BooleanSetting("Friends", false).dependsOn(this.highlightSetting));
      this.enemiesHighlightSetting = this.add(new BooleanSetting("Enemies", false).dependsOn(this.highlightSetting));
      this.colorSetting = this.add(new ColorSetting("Color", new Color(-43691, true)).dependsOn(this.highlightSetting, this.selfHighlightSetting));
      this.longChatHistorySetting = this.add(new BooleanSetting("LongChatHistory", false));
      this.noResetSetting = this.add(new BooleanSetting("NoReset", false));
      this.bounceAnimation = new ClampedInterpolatedFloat(this.speedSetting::getValue, true);
      Setting<Integer> alphaDisplaySetting = this.alphaSetting;
      SettingLabelCondition alphaDisplayPolicy = SettingLabelCondition.MIN;
      alphaDisplaySetting.setBoundaryLabel("None", alphaDisplayPolicy);
      instance = this;
      this.setDrawn(false);
      this.colorSetting.setConfigName("HighlightColor");
      this.privateMessageSoundModeSetting.setConfigName("PMSoundMode");
      this.privateMessageVolumeSetting.setConfigName("PMVolume");
   }

   enum FormatChoice implements NamedEntry {
      HOURS(new SimpleDateFormat("HH"), "Hours"),
      MINUTES(new SimpleDateFormat("HH:mm"), "Minutes"),
      SECONDS(new SimpleDateFormat("HH:mm:ss"), "Seconds");

      private final DateFormat dateFormat;
      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      FormatChoice(DateFormat dateFormat, String displayName) {
         this.dateFormat = dateFormat;
         this.displayName = displayName;
      }

      public String format(Date date) {
         // SimpleDateFormat is not thread-safe and this instance is shared by
         // every chat line; serialize access instead of risking corrupted
         // timestamps when formatting ever moves off one thread.
         synchronized (this.dateFormat) {
            return this.dateFormat.format(date);
         }
      }
   }

   public enum TypeChoice implements NamedEntry {
      VERTICAL("Vertical"),
      HORIZONTAL("Horizontal"),
      BOTH("Both"),
      BOUNCE("Bounce"),
      NONE("None");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      TypeChoice(String displayName) {
         this.displayName = displayName;
      }
   }
}

