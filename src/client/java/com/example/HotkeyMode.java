package com.example;

public enum HotkeyMode {
    TOGGLE("toggle", "option.shupopo_mod.hotkey_mode.toggle"),
    HOLD("hold", "option.shupopo_mod.hotkey_mode.hold");

    private final String id;
    private final String translationKey;

    HotkeyMode(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public HotkeyMode next() {
        return this == TOGGLE ? HOLD : TOGGLE;
    }

    public static HotkeyMode byId(String id, HotkeyMode fallback) {
        if (id != null) {
            for (HotkeyMode mode : values()) {
                if (mode.id.equals(id)) {
                    return mode;
                }
            }
        }

        return fallback;
    }
}
