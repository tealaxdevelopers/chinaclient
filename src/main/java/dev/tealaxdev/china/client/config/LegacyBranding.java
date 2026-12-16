package dev.tealaxdev.china.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.tealaxdev.china.client.CNClient;
import java.util.Locale;

public final class LegacyBranding {
    private LegacyBranding() {
    }

    public static String canonicalModuleName(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "antivoid" -> "Avoid";
            case "elytrafollower" -> "ElytraTarget";
            case "autoupgrade" -> "AutoTemplate";
            case "discordnotifs" -> "WebhookNotifs";
            default -> name;
        };
    }

    public static JsonElement findModuleConfig(JsonObject config, String moduleName) {
        if (config.has(moduleName)) {
            return config.get(moduleName);
        }
        for (java.util.Map.Entry<String, JsonElement> entry : config.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(moduleName)) {
                return entry.getValue();
            }
        }
        return switch (moduleName) {
            case "Avoid" -> findModuleConfig(config, "AntiVoid");
            case "ElytraTarget" -> findModuleConfig(config, "ElytraFollower");
            case "AutoTemplate" -> findModuleConfig(config, "AutoUpgrade");
            case "WebhookNotifs" -> findModuleConfig(config, "DiscordNotifs");
            default -> null;
        };
    }

    public static JsonElement migrateModule(String moduleName, JsonElement input) {
        if (!(input instanceof JsonObject module) || !(module.get("settings") instanceof JsonObject)) {
            return input;
        }
        if (!"Watermark".equals(moduleName) && !"Welcomer".equals(moduleName)
                && !"AutoSign".equals(moduleName) && !"DiscordNotifs".equals(moduleName)
                && !"WebhookNotifs".equals(moduleName) && !"FeetPlace".equals(moduleName)
                && !"AutoFarm".equals(moduleName) && !"EntityControl".equals(moduleName)
                && !"Velocity".equals(moduleName)) {
            return input;
        }
        JsonObject migrated = module.deepCopy();
        JsonObject settings = migrated.getAsJsonObject("settings");
        switch (moduleName) {
            case "AutoFarm" -> {
                if (!settings.has("Frequency") && settings.has("BPT")) {
                    settings.add("Frequency", settings.get("BPT"));
                }
                settings.remove("BPT");
            }
            case "EntityControl" -> {
                if (!settings.has("Baritone") && settings.has("PathFinder")) {
                    settings.add("Baritone", settings.get("PathFinder"));
                }
                settings.remove("PathFinder");
            }
            case "FeetPlace" -> {
                JsonElement blockIgnore = settings.get("BlockIgnore");
                JsonElement mineIgnore = settings.get("MineIgnore");
                boolean mining = mineIgnore != null && mineIgnore.isJsonPrimitive()
                    && mineIgnore.getAsJsonPrimitive().isBoolean() && mineIgnore.getAsBoolean();
                if (blockIgnore != null && blockIgnore.isJsonPrimitive() && blockIgnore.getAsJsonPrimitive().isBoolean()) {
                    settings.addProperty("BlockIgnore", blockIgnore.getAsBoolean() ? "Both" : mining ? "Mining" : "None");
                } else if (blockIgnore == null && mining) {
                    settings.addProperty("BlockIgnore", "Mining");
                }
                settings.remove("MineIgnore");
                JsonElement sequential = settings.get("Sequential");
                if (sequential != null && sequential.isJsonPrimitive() && sequential.getAsJsonPrimitive().isBoolean()) {
                    settings.addProperty("Sequential", sequential.getAsBoolean() ? "Strict" : "None");
                }
            }
            case "Watermark" -> {
                replaceDefault(settings, "Text", "Mio", CNClient.NAME);
                // Configs created by the zio branch store "Zio"/"zio"; the old
                // migration only handled "Mio", so the in-world watermark kept
                // showing the previous brand.
                replaceOldBrandText(settings, "Text");
            }
            case "Welcomer" -> {
                replaceDefault(settings, "Text", "Welcome to Mio.", "Welcome to cnclient.");
                replaceDefault(settings, "Text", "Welcome to Zio.", "Welcome to cnclient.");
            }
            case "AutoSign" -> {
                replaceDefault(settings, "Line1", "get mioclient", "get cnclient");
                replaceDefault(settings, "Line1", "get Zio", "get cnclient");
                replaceDefault(settings, "Line1", "get zio", "get cnclient");
                replaceDefault(settings, "Line4", "spectrumdevs/zio", "tealaxdevelopers/chinaclient");
                if (equalsString(settings.get("Line3"), "www.mioclient.me")) {
                    if (equalsString(settings.get("Line4"), ":p")) {
                        settings.addProperty("Line3", "github.com/");
                        settings.addProperty("Line4", "tealaxdevelopers/chinaclient");
                    } else {
                        settings.addProperty("Line3", CNClient.PROJECT_URL);
                    }
                }
            }
            case "DiscordNotifs", "WebhookNotifs" -> {
                if (!settings.has("Ignorecnclient") && settings.has("IgnoreMio")) {
                    settings.add("Ignorecnclient", settings.get("IgnoreMio"));
                }
                settings.remove("IgnoreMio");
            }
            case "Velocity" -> {
                if (!settings.has("AntiClimb") && settings.has("IgnoreLadder")) {
                    settings.add("AntiClimb", settings.get("IgnoreLadder"));
                }
                settings.remove("IgnoreLadder");
            }
            default -> throw new AssertionError(moduleName);
        }
        return migrated;
    }

    private static void replaceDefault(JsonObject settings, String key, String previous, String current) {
        if (equalsString(settings.get(key), previous)) {
            settings.addProperty(key, current);
        }
    }

    private static void replaceOldBrandText(JsonObject settings, String key) {
        String text = settings.get(key) instanceof com.google.gson.JsonPrimitive primitive
            && primitive.isString() ? primitive.getAsString() : null;
        if (text != null && !canonicalBrandText(text).equals(text)) {
            // Keep the custom part of the watermark text; replacing it with the
            // bare client name dropped everything the user had written.
            settings.addProperty(key, canonicalBrandText(text));
        }
    }

    /** Converts legacy zio/mio display text while keeping custom user text. */
    public static String canonicalBrandText(String text) {
        if (text == null) {
            return null;
        }
        String normalized = text.replace('İ', 'I').replace('ı', 'i')
            .replaceAll("(?i)\\bzio\\s*client\\b", CNClient.NAME)
            .replaceAll("(?i)\\bmio\\s*client\\b", CNClient.NAME)
            .replaceAll("(?i)\\bzio\\b", CNClient.NAME)
            .replaceAll("(?i)\\bmio\\b", CNClient.NAME);
        return normalized;
    }

    private static boolean equalsString(JsonElement value, String expected) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
            && expected.equals(value.getAsString());
    }
}
