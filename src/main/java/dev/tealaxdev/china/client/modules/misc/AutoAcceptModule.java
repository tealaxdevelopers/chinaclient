package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.SocialRegistry;
import dev.tealaxdev.china.client.settings.options.SocialRole;
import dev.tealaxdev.china.client.modules.Module;
import dev.tealaxdev.china.client.modules.ModuleCategory;
import dev.tealaxdev.china.client.settings.NumberSetting;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.utils.chat.ChatUtils;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Accepts teleport requests from friends automatically.
 *
 * <p>Ported from better-shoreline's AutoAccept. The server's request line is
 * matched against the social registry instead of a fixed friend list, and the
 * accept is rate limited so a request spam cannot flood the server with
 * {@code /tpaccept}.
 */
public class AutoAcceptModule extends Module {
   private final Setting<Float> delaySetting;
   private final ElapsedTimer acceptTimer;

   @SuppressWarnings("unchecked")
   private static Collection<SocialEntry> socialEntries(SocialRegistry registry) {
      return (Collection<SocialEntry>) registry.getRegistry();
   }

   private static boolean mentionsEntry(String text, Collection<SocialEntry> entries) {
      for (SocialEntry entry : entries) {
         // Only friends are safe to auto-accept: an enemy request (often
         // "teleport to them") must go through the normal accept prompt.
         if (entry.role() != SocialRole.FRIEND) {
            continue;
         }
         String name = entry.name();
         if (name != null && !name.isEmpty() && containsNameToken(text, name)) {
            return true;
         }
      }
      return false;
   }

   /**
    * True when {@code name} appears in {@code text} as a whole name token. A plain
    * substring check accepted a teleport request from "bobby" when the friend list
    * only contained "bob".
    */
   private static boolean containsNameToken(String text, String name) {
      int index = 0;
      while ((index = text.indexOf(name, index)) >= 0) {
         int end = index + name.length();
         boolean startsToken = index == 0 || !isNameCharacter(text.charAt(index - 1));
         boolean endsToken = end >= text.length() || !isNameCharacter(text.charAt(end));
         if (startsToken && endsToken) {
            return true;
         }
         index = end;
      }
      return false;
   }

   private static boolean isNameCharacter(char character) {
      return Character.isLetterOrDigit(character) || character == '_';
   }

   @EventHandler(priority = 100)
   private void onChatMessage(ChatMessageEvent event) {
      if (event.getStage() != EventStage.Pre || event.getOriginalText() == null) {
         return;
      }
      String text = event.getOriginalText();
      if (!text.contains("has requested to teleport to you.")
         && !text.contains("has requested you teleport to them.")) {
         return;
      }
      SocialRegistry socialRegistry = ClientContext.socialRegistry;
      if (socialRegistry == null || !mentionsEntry(text, socialEntries(socialRegistry))) {
         return;
      }
      if (!this.acceptTimer.hasElapsed(this.delaySetting.getValue(), TimeUnit.SECONDS)) {
         return;
      }
      this.acceptTimer.reset();
      ChatUtils.sendChatOrCommand("/tpaccept");
   }

   public AutoAcceptModule() {
      super("AutoAccept", "Accepts teleport requests from friends.", ModuleCategory.MISC, new String[0]);
      this.delaySetting = this.add(new NumberSetting<>("Delay", 3.0F, 0.0F, 10.0F).withUnit("s"));
      this.acceptTimer = new ElapsedTimer();
   }
}
