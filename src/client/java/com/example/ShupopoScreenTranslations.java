package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ShupopoScreenTranslations {
    private static final EnumMap<SettingsLanguage, Map<String, String>> TRANSLATIONS =
            new EnumMap<>(SettingsLanguage.class);
    private static final EnumMap<SettingsLanguage, Boolean> MINECRAFT_TRANSLATIONS_LOADED =
            new EnumMap<>(SettingsLanguage.class);

    static {
        for (SettingsLanguage language : SettingsLanguage.values()) {
            TRANSLATIONS.put(language, load(language.id()));
        }
    }

    private ShupopoScreenTranslations() {
    }

    public static Component translate(SettingsLanguage language, String key, Object... arguments) {
        ensureMinecraftTranslations(language);
        String template = TRANSLATIONS.getOrDefault(language, Map.of()).get(key);
        if (template == null) {
            return Component.translatable(key, arguments);
        }

        String translated = template;
        for (Object argument : arguments) {
            String replacement = argument instanceof Component component
                    ? component.getString()
                    : String.valueOf(argument);
            translated = translated.replaceFirst("%s", java.util.regex.Matcher.quoteReplacement(replacement));
        }
        return Component.literal(translated);
    }

    public static String translateString(SettingsLanguage language, String key, Object... arguments) {
        return translate(language, key, arguments).getString();
    }

    private static Map<String, String> load(String languageId) {
        Map<String, String> translations = new HashMap<>();
        loadInto(translations, "/assets/minecraft/lang/" + languageId + ".json");
        loadInto(translations, "/assets/shupopo_mod/lang/" + languageId + ".json");
        return translations;
    }

    private static void loadInto(Map<String, String> translations, String path) {
        try (InputStream stream = ShupopoScreenTranslations.class.getResourceAsStream(path)) {
            if (stream == null) {
                return;
            }

            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                loadInto(translations, reader);
            }
        } catch (IOException ignored) {
        }
    }

    private static synchronized void ensureMinecraftTranslations(SettingsLanguage language) {
        if (MINECRAFT_TRANSLATIONS_LOADED.getOrDefault(language, false)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return;
        }

        Identifier languageFile = Identifier.fromNamespaceAndPath(
                "minecraft",
                "lang/" + language.id() + ".json"
        );
        var resource = client.getResourceManager().getResource(languageFile);
        if (resource.isEmpty()) {
            return;
        }

        Map<String, String> merged = new HashMap<>();
        try (Reader reader = resource.get().openAsReader()) {
            loadInto(merged, reader);
        } catch (IOException ignored) {
        }
        merged.putAll(TRANSLATIONS.getOrDefault(language, Map.of()));
        TRANSLATIONS.put(language, merged);
        MINECRAFT_TRANSLATIONS_LOADED.put(language, true);
    }

    private static void loadInto(Map<String, String> translations, Reader reader) {
        JsonElement parsed = JsonParser.parseReader(reader);
        if (!parsed.isJsonObject()) {
            return;
        }

        JsonObject root = parsed.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            if (entry.getValue().isJsonPrimitive()) {
                translations.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
    }
}
