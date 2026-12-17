package dev.tealaxdev.china.client.modules.misc;

import dev.tealaxdev.china.client.ClientContext;
import dev.tealaxdev.china.client.events.ChatMessageEvent;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.EventStage;
import dev.tealaxdev.china.client.managers.SocialRegistry;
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
         String name = entry.name();
         if (name != null && !name.isEmpty() && text.contains(name)) {
            return true;
         }
      }
      return false;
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
