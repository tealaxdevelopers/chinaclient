package dev.tealaxdev.china.client.modules.hud;


import dev.tealaxdev.china.client.CNClient;
import dev.tealaxdev.china.client.ClientAccess;
import dev.tealaxdev.china.client.events.EventHandler;
import dev.tealaxdev.china.client.events.LocalPlayerTickEvent;
import dev.tealaxdev.china.client.utils.FloatAnimation;
import dev.tealaxdev.china.client.utils.ElapsedTimer;
import dev.tealaxdev.china.client.render.ColorUtils;
import dev.tealaxdev.china.client.modules.HudWidgetModule;
import dev.tealaxdev.china.client.settings.EnumSetting;
import dev.tealaxdev.china.client.settings.NamedEntry;
import dev.tealaxdev.china.client.settings.Setting;
import dev.tealaxdev.china.client.settings.StringSetting;
import dev.tealaxdev.china.client.utils.math.MathUtils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class CryptoModule extends HudWidgetModule {
   private final Setting<String> coinSetting;
   private final Setting<FiatCurrency> fiatSetting;
   private final HttpClient httpClient;
   private final ElapsedTimer updateTimer;
   private final FloatAnimation priceChangeAnimation;
   private final AtomicBoolean refreshInFlight = new AtomicBoolean();
   private boolean priceIncreased;
   private String formattedPrice;
   // Written on the client thread, read from the price-refresh worker.
   private volatile String coinSlug;
   // Bumped on every coin change so an in-flight refresh cannot publish the
   // previous coin's slug/price after the selection moved on.
   private volatile int coinGeneration;

   private void runOnClientThread(Runnable action) {
      if (ClientAccess.mc().isSameThread()) {
         action.run();
      } else {
         ClientAccess.mc().execute(action);
      }
   }

   private void refreshPrice() {
      if (!this.isCoinSymbolValid()) {
         this.runOnClientThread(() -> {
            this.coinSlug = null;
            this.coinSetting.setValue("UNKNOWN");
            this.formattedPrice = "0.00";
            this.priceChangeAnimation.setValue(0.0F);
         });
         return;
      }

      String cachedCoinSlug = this.coinSlug;
      int generation = this.coinGeneration;
      String coinSymbol = (this.coinSetting.getValue()).toUpperCase(Locale.ROOT);
      FiatCurrency fiatCurrency = this.fiatSetting.getValue();
      String fiatSymbol = fiatCurrency.getName().toUpperCase(Locale.ROOT);

      if (cachedCoinSlug == null) {
         try {
            URI uri = new URI("https://api.alternative.me/v2/ticker/?convert=%s".formatted(fiatSymbol));
            JsonObject prices = this.requestPrices(uri);
            if (prices == null || prices.isEmpty()) {
               return;
            }

            for (String key : prices.keySet()) {
               if (!prices.get(key).isJsonObject()) {
                  continue;
               }
               JsonObject coin = prices.get(key).getAsJsonObject();
               if (!coin.has("symbol") || !coin.has("website_slug")) {
                  continue;
               }
               String responseCoinSymbol = coin.get("symbol").getAsString();
               if (coinSymbol.equals(responseCoinSymbol)) {
                  JsonObject quotes = coin.getAsJsonObject("quotes");
                  if (!quotes.has(fiatSymbol)) {
                     break;
                  }
                  JsonObject quote = quotes.getAsJsonObject(fiatSymbol);
                  this.updateQuotedPrice(quote.get("price").getAsFloat(), generation);
                  String resolvedCoinSlug = coin.get("website_slug").getAsString();
                  this.runOnClientThread(() -> {
                     // A coin change while this request was in flight must not
                     // resurrect the old slug for the newly selected coin.
                     if (generation == this.coinGeneration) {
                        this.coinSlug = resolvedCoinSlug;
                     }
                  });
                  return;
               }
            }

            if (this.coinSlug == null) {
               this.runOnClientThread(() -> {
                  this.formattedPrice = "UNKNOWN";
                  this.priceChangeAnimation.setValue(0.0F);
               });
               return;
            }
         } catch (Exception failure) {
            // Hiding the failure kept the previous price on screen as if it
            // were live; surface it and mark the value as unknown instead.
            ClientAccess.logger.warn("Crypto slug resolution failed", failure);
            this.runOnClientThread(() -> {
               this.formattedPrice = "UNKNOWN";
               this.priceChangeAnimation.setValue(0.0F);
            });
            return;
         }
      }

      try {

         String conversionUrl = "https://api.alternative.me/v2/ticker/%s/?convert=%s";
         // Re-read the field: the slug may be published by the client thread
         // while this task runs, and the local snapshot above is still null.
         String resolvedCoinSlug = this.coinSlug;
         if (resolvedCoinSlug == null) {
            return;
         }
         URI uri = new URI(conversionUrl.formatted(resolvedCoinSlug, fiatSymbol));
         JsonObject prices = this.requestPrices(uri);
         if (prices == null || prices.isEmpty()) {
            return;
         }
         for (String key : prices.keySet()) {
            if (!prices.get(key).isJsonObject()) {
               continue;
            }
            JsonObject coin = prices.get(key).getAsJsonObject();
            if (!coin.has("quotes") || !coin.get("quotes").isJsonObject()) {
               continue;
            }
            JsonObject quotes = coin.getAsJsonObject("quotes");
            if (!quotes.has(fiatSymbol) || !quotes.get(fiatSymbol).isJsonObject()) {
               continue;
            }
            JsonObject quote = quotes.getAsJsonObject(fiatSymbol);
            if (!quote.has("price") || quote.get("price").isJsonNull()) {
               continue;
            }
            this.updateQuotedPrice(quote.get("price").getAsFloat(), generation);
            break;
         }
      } catch (Exception failure) {
         ClientAccess.logger.warn("Crypto price refresh failed", failure);
         this.runOnClientThread(() -> {
            this.formattedPrice = "UNKNOWN";
            this.priceChangeAnimation.setValue(0.0F);
         });
      }
   }

   private JsonObject requestPrices(URI uri) {
      HttpRequest request = HttpRequest.newBuilder().GET().uri(uri)
         .header("Accept", "application/json")
         .header("User-Agent", CNClient.USER_AGENT)
         .build();
      HttpResponse<String> response = this.httpClient.sendAsync(request, BodyHandlers.ofString())
         .orTimeout(15L, TimeUnit.SECONDS).join();
      int statusCode = response.statusCode();

      if (statusCode != 200) {
         this.runOnClientThread(() -> {
            this.formattedPrice = "UNKNOWN";
            this.priceChangeAnimation.setValue(0.0F);
         });
         return null;
      }

      Gson gson = ClientAccess.gson;
      String responseBody = response.body();
      Class<JsonObject> responseType = JsonObject.class;
      JsonObject responseJson = gson.fromJson(responseBody, responseType);

      if (!responseJson.has("data") || !responseJson.has("metadata")) {
         this.runOnClientThread(() -> {
            this.formattedPrice = "UNKNOWN";
            this.priceChangeAnimation.setValue(0.0F);
         });
         return null;
      }
      JsonObject metadata = responseJson.getAsJsonObject("metadata");
      if (metadata.has("error") && !metadata.get("error").isJsonNull()) {
         this.runOnClientThread(() -> {
            this.formattedPrice = "UNKNOWN";
            this.priceChangeAnimation.setValue(0.0F);
         });
         return null;
      }
      return responseJson.getAsJsonObject("data");
   }

   private void updateQuotedPrice(float quotedPrice, int generation) {
      // Locale.ROOT: the text is parsed back below, and a comma decimal
      // separator (e.g. tr_TR) made Float.parseFloat throw, freezing the price.
      String priceText = String.format(Locale.ROOT, "%.2f", quotedPrice);
      float roundedPrice = Float.parseFloat(priceText);
      // The animation and formattedPrice are read by the render thread, so the
      // whole state transition is published atomically on the client thread.
      this.runOnClientThread(() -> {
         if (generation != this.coinGeneration) {
            return;
         }
         if (!this.formattedPrice.equalsIgnoreCase("0.00")
            && !this.formattedPrice.equalsIgnoreCase("UNKNOWN")) {
            this.updatePriceChangeAnimation(roundedPrice);
         }
         this.formattedPrice = priceText;
      });
   }

   private boolean isCoinSymbolValid() {
      String coinSymbol = this.coinSetting.getValue();
      // "UNKNOWN" is the invalid-input sentinel this module writes itself;
      // treating it as a symbol made every refresh re-hit the price API.
      return !coinSymbol.isEmpty()
         && !"UNKNOWN".equalsIgnoreCase(coinSymbol)
         && coinSymbol.matches("[a-zA-Z]+");
   }

   private Component getDisplayText() {
      MutableComponent text = Component.empty();
      String coinSymbol = this.coinSetting.getValue();
      String displayCoinSymbol = coinSymbol.toUpperCase(Locale.ROOT);
      text.append(displayCoinSymbol);
      text.append(" ");
      int priceColor;
      if (this.priceIncreased) {
         Color gainColor = Color.GREEN;
         Color neutralColor = Color.WHITE;
         FloatAnimation gainAnimation = this.priceChangeAnimation;

         Color gainBlendedColor = ColorUtils.blend(
            gainColor, neutralColor, gainAnimation.getValue()
         );
         priceColor = gainBlendedColor.hashCode();
      } else {
         Color lossColor = Color.RED;
         Color lossNeutralColor = Color.WHITE;
         FloatAnimation lossAnimation = this.priceChangeAnimation;

         Color lossBlendedColor = ColorUtils.blend(
            lossColor, lossNeutralColor, lossAnimation.getValue()
         );
         priceColor = lossBlendedColor.hashCode();
      }

      String priceText = this.formattedPrice;
      MutableComponent priceComponent = Component.literal(priceText);
      MutableComponent coloredPrice = priceComponent.withColor(priceColor);
      text.append(coloredPrice);
      return text;
   }

   @EventHandler
   private void onLocalPlayerTickEvent(LocalPlayerTickEvent ignoredEvent) {
      ElapsedTimer timer = this.updateTimer;

      TimeUnit intervalUnit = TimeUnit.SECONDS;
      // One request at a time: a slow API used to stack overlapping tasks
      // that published prices out of order.
      if (timer.hasElapsed(5.0D, intervalUnit) && this.refreshInFlight.compareAndSet(false, true)) {
         ExecutorService executor = ClientAccess.executorService;
         executor.submit(() -> {
            try {
               this.refreshPrice();
            } finally {
               this.refreshInFlight.set(false);
            }
         });
         timer = this.updateTimer;

         timer.reset();
      }
   }

   private void updatePriceChangeAnimation(float price) {
      String previousPriceText = this.formattedPrice;
      float parsedPreviousPrice = Float.parseFloat(previousPriceText);

      float comparisonPrice = MathUtils.floorToDecimals(parsedPreviousPrice, 2);
      float priceDifference = price - comparisonPrice;
      double absoluteDifference = Math.abs(priceDifference);

      if (absoluteDifference < 0.01D) {
         FloatAnimation unchangedAnimation = this.priceChangeAnimation;

         unchangedAnimation.setValue(0.0F);
         return;
      }

      this.priceIncreased = price > comparisonPrice;
      if (comparisonPrice != price) {
         FloatAnimation changeAnimation = this.priceChangeAnimation;

         float changeProgress = 1.0F;

         changeAnimation.setValue(changeProgress);
         FloatAnimation fadeAnimation = this.priceChangeAnimation;

         fadeAnimation.setTarget(0.0F, 1000L);
      }
   }

   public CryptoModule() {
      super("Crypto", new String[0]);

      this.coinSetting = this.add(new StringSetting("Coin", "BTC"));

      this.fiatSetting = this.add(new EnumSetting<>("Fiat", CryptoModule.FiatCurrency.USD));
      this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
      this.updateTimer = new ElapsedTimer();
      this.priceChangeAnimation = new FloatAnimation();

      this.formattedPrice = "0.00";
      this.coinSlug = null;
      this.setRenderer(
         new HudTextListRenderer(
            this, new HudTextRow(this::getDisplayText, () -> true)
         )
      );
      this.coinSetting.setChangeCallback(() -> {
         this.coinGeneration++;
         this.coinSlug = null;
         FloatAnimation callbackAnimation = this.priceChangeAnimation;

         callbackAnimation.setValue(0.0F);

         this.formattedPrice = "0.00";

         if (!this.isCoinSymbolValid()) {
            Setting<String> invalidCoinOption = this.coinSetting;

            invalidCoinOption.setValue("UNKNOWN");
         } else {
            ElapsedTimer timerForImmediateUpdate = this.updateTimer;

            timerForImmediateUpdate.setTime(5000L);
         }
      });
   }

   private enum FiatCurrency implements NamedEntry {
      USD("USD"),
      EUR("EUR"),
      RUB("RUB"),
      CNY("CNY"),
      TRY("TRY"),
      JPY("JPY"),
      PLN("PLN"),
      CHF("CHF"),
      GBP("GBP"),
      CAD("CAD"),
      KRW("KRW"),
      BRL("BRL");

      private final String displayName;

      @Override
      public String getName() {
         return this.displayName;
      }

      FiatCurrency(String displayName) {
         this.displayName = displayName;
      }

   }
}
