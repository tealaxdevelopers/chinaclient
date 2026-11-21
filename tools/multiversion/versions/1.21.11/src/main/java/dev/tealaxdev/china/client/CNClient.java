package dev.tealaxdev.china.client;

import dev.tealaxdev.china.client.bootstrap.ClientInitializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CNClient implements ModInitializer, ClientModInitializer {
   public static final String MOD_ID = "cnclient";
   public static final String NAME = "cnclient";
   public static final String PROJECT_URL = "https://github.com/tealaxdev/cnclient-fabric";
   public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
      .orElseThrow(() -> new IllegalStateException("cnclient mod metadata is missing"))
      .getMetadata().getVersion().getFriendlyString();
   public static final String USER_AGENT = NAME + "/" + VERSION;
   public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

   private static final ClientInitializer INITIALIZER = new ClientInitializer();

   @Override
   public void onInitialize() {
      INITIALIZER.initialize();
      try {
         Class.forName("dev.tealaxdev.china.pb.PbBootstrap")
            .getMethod("initRegistry")
            .invoke(null);
      } catch (Throwable failure) {
         LOGGER.warn("PingBypass registry skipped", cause(failure));
      }
   }

   @Override
   public void onInitializeClient() {
      INITIALIZER.initializeClient();
      try {
         Class.forName("dev.tealaxdev.china.pb.PbBootstrap")
            .getMethod("initClient")
            .invoke(null);
      } catch (Throwable failure) {
         LOGGER.warn("PingBypass client skipped", cause(failure));
      }
   }

   private static Throwable cause(Throwable failure) {
      if (failure instanceof java.lang.reflect.InvocationTargetException invocation && invocation.getCause() != null) {
         return invocation.getCause();
      }
      return failure;
   }
}
