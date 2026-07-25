package com.example;

public enum DetailHudField {
    PLAYER("player", "option.shupopo_mod.detail_hud.player"),
    POSITION("position", "option.shupopo_mod.detail_hud.position"),
    FACING("facing", "option.shupopo_mod.detail_hud.facing"),
    ROTATION("rotation", "option.shupopo_mod.detail_hud.rotation"),
    SPEED("speed", "option.shupopo_mod.detail_hud.speed"),
    BIOME("biome", "option.shupopo_mod.detail_hud.biome"),
    HEALTH("health", "option.shupopo_mod.detail_hud.health"),
    HUNGER("hunger", "option.shupopo_mod.detail_hud.hunger"),
    ARMOR("armor", "option.shupopo_mod.detail_hud.armor"),
    XP("xp", "option.shupopo_mod.detail_hud.xp"),
    DAYS_ELAPSED("days_elapsed", "option.shupopo_mod.detail_hud.days_elapsed"),
    TIME("time", "option.shupopo_mod.detail_hud.time"),
    DAY_CYCLE_TIME("day_cycle_time", "option.shupopo_mod.detail_hud.day_cycle_time"),
    LIGHT("light", "option.shupopo_mod.detail_hud.light"),
    MAIN_HAND("main_hand", "option.shupopo_mod.detail_hud.main_hand"),
    BRIGHTNESS("brightness", "option.shupopo_mod.detail_hud.brightness");

    private final String id;
    private final String translationKey;

    DetailHudField(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }
}
