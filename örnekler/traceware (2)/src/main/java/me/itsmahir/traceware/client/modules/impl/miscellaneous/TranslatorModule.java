package me.itsmahir.traceware.client.modules.impl.miscellaneous;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import me.itsmahir.traceware.TraceWare;
import me.itsmahir.traceware.api.events.SubscribeEvent;
import me.itsmahir.traceware.api.events.impl.network.PacketReceiveEvent;
import me.itsmahir.traceware.client.modules.Module;
import me.itsmahir.traceware.client.modules.RegisterModule;
import me.itsmahir.traceware.api.settings.impl.ModeSetting;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.util.Formatting;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@RegisterModule(name = "Translator", description = "Translates foreign chat messages to your chosen language.", category = Module.Category.CLIENT)
public class TranslatorModule extends Module {

    private static final Map<String, String> LANGUAGE_CODES = createLanguageMap();

    public ModeSetting language = new ModeSetting("Language", "The target language for translations.", "English", LANGUAGE_CODES.keySet().toArray(new String[0]));

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @SubscribeEvent
    public void onPacketReceive(PacketReceiveEvent event) {
        if (getNull()) return;
        if (!(event.getPacket() instanceof GameMessageS2CPacket packet)) return;

        String text = stripFormatting(packet.content().getString());
        if (text.isEmpty() || text.length() < 2) return;

        String targetLang = LANGUAGE_CODES.get(language.getValue());
        if (targetLang == null) return;

        translateAndDisplay(text, targetLang);
    }

    private void translateAndDisplay(String text, String targetLang) {
        try {
            String url = String.format("https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=%s&dt=t&q=%s",
                targetLang, URLEncoder.encode(text, StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) return;
                    try {
                        JsonArray arr = JsonParser.parseString(response.body()).getAsJsonArray();
                        JsonArray first = arr.get(0).getAsJsonArray();
                        StringBuilder builder = new StringBuilder();
                        for (int i = 0; i < first.size(); i++) {
                            JsonArray segment = first.get(i).getAsJsonArray();
                            builder.append(segment.get(0).getAsString());
                        }
                        String translated = builder.toString();

                        if (!translated.equalsIgnoreCase(text) && mc != null && mc.inGameHud != null) {
                            String result = translated;
                            mc.execute(() ->
                                TraceWare.CHAT_MANAGER.tagged(Formatting.WHITE + result, getName())
                            );
                        }
                    } catch (Exception e) {
                        TraceWare.LOGGER.error("Failed to parse translation response", e);
                    }
                })
                .exceptionally(e -> {
                    TraceWare.LOGGER.error("Translation request failed", e);
                    return null;
                });
        } catch (Exception e) {
            TraceWare.LOGGER.error("Failed to create translation request", e);
        }
    }

    private String stripFormatting(String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");
    }

    private static Map<String, String> createLanguageMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("English", "en");
        map.put("Spanish", "es");
        map.put("French", "fr");
        map.put("German", "de");
        map.put("Italian", "it");
        map.put("Portuguese", "pt");
        map.put("Russian", "ru");
        map.put("Japanese", "ja");
        map.put("Chinese", "zh");
        map.put("Korean", "ko");
        map.put("Arabic", "ar");
        map.put("Hindi", "hi");
        map.put("Dutch", "nl");
        map.put("Polish", "pl");
        map.put("Turkish", "tr");
        map.put("Vietnamese", "vi");
        map.put("Thai", "th");
        map.put("Indonesian", "id");
        map.put("Greek", "el");
        map.put("Czech", "cs");
        map.put("Swedish", "sv");
        map.put("Danish", "da");
        map.put("Finnish", "fi");
        map.put("Norwegian", "no");
        map.put("Hungarian", "hu");
        map.put("Romanian", "ro");
        map.put("Ukrainian", "uk");
        return map;
    }
}