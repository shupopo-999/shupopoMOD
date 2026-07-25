package com.example;

import net.minecraft.client.Minecraft;

public enum DetailHudLanguage {
    FOLLOW_MINECRAFT("minecraft", "option.shupopo_mod.detail_hud_language.minecraft"),
    JAPANESE("ja_jp", "option.shupopo_mod.detail_hud_language.japanese"),
    ENGLISH("en_us", "option.shupopo_mod.detail_hud_language.english");

    private final String id;
    private final String translationKey;

    DetailHudLanguage(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public SettingsLanguage resolve(Minecraft client) {
        return switch (this) {
            case FOLLOW_MINECRAFT -> SettingsLanguage.byId(
                    client.getLanguageManager().getSelected(),
                    SettingsLanguage.ENGLISH
            );
            case JAPANESE -> SettingsLanguage.JAPANESE;
            case ENGLISH -> SettingsLanguage.ENGLISH;
        };
    }

    public static DetailHudLanguage byId(String id, DetailHudLanguage fallback) {
        if (id != null) {
            for (DetailHudLanguage language : values()) {
                if (language.id.equals(id)) {
                    return language;
                }
            }
        }

        return fallback;
    }
}
