package com.example;

public enum SettingsLanguage {
    JAPANESE("ja_jp", "screen.shupopo_mod.settings.language.japanese"),
    ENGLISH("en_us", "screen.shupopo_mod.settings.language.english");

    private final String id;
    private final String translationKey;

    SettingsLanguage(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public static SettingsLanguage byId(String id, SettingsLanguage fallback) {
        if (id != null) {
            for (SettingsLanguage language : values()) {
                if (language.id.equals(id)) {
                    return language;
                }
            }
        }

        return fallback;
    }
}
