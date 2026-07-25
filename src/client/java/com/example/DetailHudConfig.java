package com.example;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.loader.api.FabricLoader;

public final class DetailHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("shupopo_mod_detail_hud.json");
    private static final DetailHudConfig INSTANCE = load();

    private final EnumMap<DetailHudField, Boolean> fieldVisibility = new EnumMap<>(DetailHudField.class);
    private final EnumMap<ShupopoFeature, HotkeyMode> hotkeyModes = new EnumMap<>(ShupopoFeature.class);
    private final EnumMap<ShupopoFeature, String> hotkeyKeys = new EnumMap<>(ShupopoFeature.class);
    private boolean gammaEnabled = false;
    private boolean detailHudEnabled = true;
    private boolean inventoryHudEnabled = false;
    private boolean offhandHandVisible = true;
    private int detailHudX = 8;
    private int detailHudY = 8;
    private int detailHudBackgroundOpacity = 94;
    private int inventoryHudX = 8;
    private int inventoryHudY = 160;
    private int inventoryHudBackgroundOpacity = 94;
    private SettingsLanguage settingsLanguage = SettingsLanguage.JAPANESE;
    private DetailHudLanguage detailHudLanguage = DetailHudLanguage.FOLLOW_MINECRAFT;

    private DetailHudConfig() {
        resetFieldVisibility();
        resetHotkeySettings();
    }

    public static DetailHudConfig get() {
        return INSTANCE;
    }

    public boolean isGammaEnabled() {
        return gammaEnabled;
    }

    public void setGammaEnabled(boolean gammaEnabled) {
        this.gammaEnabled = gammaEnabled;
        save();
    }

    public boolean isDetailHudEnabled() {
        return detailHudEnabled;
    }

    public void setDetailHudEnabled(boolean detailHudEnabled) {
        this.detailHudEnabled = detailHudEnabled;
        save();
    }

    public boolean isInventoryHudEnabled() {
        return inventoryHudEnabled;
    }

    public void setInventoryHudEnabled(boolean inventoryHudEnabled) {
        this.inventoryHudEnabled = inventoryHudEnabled;
        save();
    }

    public boolean isOffhandHandVisible() {
        return offhandHandVisible;
    }

    public void setOffhandHandVisible(boolean offhandHandVisible) {
        this.offhandHandVisible = offhandHandVisible;
        save();
    }

    public int getDetailHudX() {
        return detailHudX;
    }

    public void setDetailHudX(int detailHudX) {
        this.detailHudX = detailHudX;
        save();
    }

    public int getDetailHudY() {
        return detailHudY;
    }

    public void setDetailHudY(int detailHudY) {
        this.detailHudY = detailHudY;
        save();
    }

    public int getDetailHudBackgroundOpacity() {
        return detailHudBackgroundOpacity;
    }

    public void setDetailHudBackgroundOpacity(int opacity) {
        this.detailHudBackgroundOpacity = clampPercentage(opacity);
        save();
    }

    public int getInventoryHudX() {
        return inventoryHudX;
    }

    public void setInventoryHudX(int inventoryHudX) {
        this.inventoryHudX = inventoryHudX;
        save();
    }

    public int getInventoryHudY() {
        return inventoryHudY;
    }

    public void setInventoryHudY(int inventoryHudY) {
        this.inventoryHudY = inventoryHudY;
        save();
    }

    public int getInventoryHudBackgroundOpacity() {
        return inventoryHudBackgroundOpacity;
    }

    public void setInventoryHudBackgroundOpacity(int opacity) {
        this.inventoryHudBackgroundOpacity = clampPercentage(opacity);
        save();
    }

    public SettingsLanguage getSettingsLanguage() {
        return settingsLanguage;
    }

    public void setSettingsLanguage(SettingsLanguage settingsLanguage) {
        this.settingsLanguage = settingsLanguage;
        save();
    }

    public DetailHudLanguage getDetailHudLanguage() {
        return detailHudLanguage;
    }

    public void setDetailHudLanguage(DetailHudLanguage detailHudLanguage) {
        this.detailHudLanguage = detailHudLanguage;
        save();
    }

    public boolean isFieldEnabled(DetailHudField field) {
        return fieldVisibility.getOrDefault(field, Boolean.TRUE);
    }

    public void toggleField(DetailHudField field) {
        fieldVisibility.put(field, !isFieldEnabled(field));
        save();
    }

    public HotkeyMode getHotkeyMode(ShupopoFeature feature) {
        return hotkeyModes.getOrDefault(feature, HotkeyMode.TOGGLE);
    }

    public void setHotkeyMode(ShupopoFeature feature, HotkeyMode mode) {
        hotkeyModes.put(feature, mode);
        save();
    }

    public void cycleHotkeyMode(ShupopoFeature feature) {
        setHotkeyMode(feature, getHotkeyMode(feature).next());
    }

    public InputConstants.Key getHotkeyKey(ShupopoFeature feature) {
        String saved = hotkeyKeys.get(feature);
        if (saved == null || saved.isEmpty()) {
            return defaultHotkeyKey(feature);
        }

        try {
            return InputConstants.getKey(saved);
        } catch (IllegalArgumentException ignored) {
            return defaultHotkeyKey(feature);
        }
    }

    public void setHotkeyKey(ShupopoFeature feature, InputConstants.Key key) {
        hotkeyKeys.put(feature, key.getName());
        save();
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            JsonObject root = new JsonObject();
            root.addProperty("gammaEnabled", gammaEnabled);
            root.addProperty("detailHudEnabled", detailHudEnabled);
            root.addProperty("inventoryHudEnabled", inventoryHudEnabled);
            root.addProperty("offhandHandVisible", offhandHandVisible);
            root.addProperty("detailHudX", detailHudX);
            root.addProperty("detailHudY", detailHudY);
            root.addProperty("detailHudBackgroundOpacity", detailHudBackgroundOpacity);
            root.addProperty("inventoryHudX", inventoryHudX);
            root.addProperty("inventoryHudY", inventoryHudY);
            root.addProperty("inventoryHudBackgroundOpacity", inventoryHudBackgroundOpacity);
            root.addProperty("settingsLanguage", settingsLanguage.id());
            root.addProperty("detailHudLanguage", detailHudLanguage.id());

            JsonObject fields = new JsonObject();
            for (DetailHudField field : DetailHudField.values()) {
                fields.addProperty(field.id(), isFieldEnabled(field));
            }
            root.add("fields", fields);

            JsonObject modes = new JsonObject();
            for (ShupopoFeature feature : ShupopoFeature.values()) {
                modes.addProperty(feature.id(), getHotkeyMode(feature).id());
            }
            root.add("hotkeyModes", modes);

            JsonObject keys = new JsonObject();
            for (ShupopoFeature feature : ShupopoFeature.values()) {
                keys.addProperty(feature.id(), getHotkeyKey(feature).getName());
            }
            root.add("hotkeyKeys", keys);

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException ignored) {
        }
    }

    private static DetailHudConfig load() {
        DetailHudConfig config = new DetailHudConfig();
        if (!Files.exists(CONFIG_PATH)) {
            return config;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                return config;
            }

            JsonObject root = parsed.getAsJsonObject();
            config.gammaEnabled = getBoolean(root, "gammaEnabled", config.gammaEnabled);
            config.detailHudEnabled = getBoolean(root, "detailHudEnabled", config.detailHudEnabled);
            config.inventoryHudEnabled = getBoolean(root, "inventoryHudEnabled", config.inventoryHudEnabled);
            config.offhandHandVisible = getBoolean(root, "offhandHandVisible", config.offhandHandVisible);
            config.detailHudX = getInt(root, "detailHudX", config.detailHudX);
            config.detailHudY = getInt(root, "detailHudY", config.detailHudY);
            config.detailHudBackgroundOpacity = clampPercentage(
                    getInt(root, "detailHudBackgroundOpacity", config.detailHudBackgroundOpacity)
            );
            config.inventoryHudX = getInt(root, "inventoryHudX", config.inventoryHudX);
            config.inventoryHudY = getInt(root, "inventoryHudY", config.inventoryHudY);
            config.inventoryHudBackgroundOpacity = clampPercentage(
                    getInt(root, "inventoryHudBackgroundOpacity", config.inventoryHudBackgroundOpacity)
            );
            config.settingsLanguage = SettingsLanguage.byId(
                    getString(root, "settingsLanguage"),
                    config.settingsLanguage
            );
            config.detailHudLanguage = DetailHudLanguage.byId(
                    getString(root, "detailHudLanguage"),
                    config.detailHudLanguage
            );

            JsonObject fields = root.has("fields") && root.get("fields").isJsonObject()
                    ? root.getAsJsonObject("fields")
                    : null;
            JsonObject modes = root.has("hotkeyModes") && root.get("hotkeyModes").isJsonObject()
                    ? root.getAsJsonObject("hotkeyModes")
                    : null;
            JsonObject keys = root.has("hotkeyKeys") && root.get("hotkeyKeys").isJsonObject()
                    ? root.getAsJsonObject("hotkeyKeys")
                    : null;

            if (fields != null) {
                for (DetailHudField field : DetailHudField.values()) {
                    config.fieldVisibility.put(field, getBoolean(fields, field.id(), true));
                }
            }

            if (modes != null) {
                for (ShupopoFeature feature : ShupopoFeature.values()) {
                    config.hotkeyModes.put(
                            feature,
                            HotkeyMode.byId(getString(modes, feature.id()), HotkeyMode.TOGGLE)
                    );
                }
            }

            if (keys != null) {
                for (ShupopoFeature feature : ShupopoFeature.values()) {
                    String keyName = getString(keys, feature.id());
                    config.hotkeyKeys.put(feature, keyName != null ? keyName : defaultHotkeyKey(feature).getName());
                }
            }
        } catch (IOException ignored) {
        }

        return config;
    }

    private void resetFieldVisibility() {
        for (DetailHudField field : DetailHudField.values()) {
            fieldVisibility.put(field, true);
        }
    }

    private void resetHotkeySettings() {
        for (ShupopoFeature feature : ShupopoFeature.values()) {
            hotkeyModes.put(feature, HotkeyMode.TOGGLE);
            hotkeyKeys.put(feature, defaultHotkeyKey(feature).getName());
        }
    }

    private static boolean getBoolean(JsonObject object, String key, boolean defaultValue) {
        return object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsBoolean()
                : defaultValue;
    }

    private static String getString(JsonObject object, String key) {
        return object.has(key) && object.get(key).isJsonPrimitive()
                ? object.get(key).getAsString()
                : null;
    }

    private static int getInt(JsonObject object, String key, int defaultValue) {
        if (!object.has(key) || !object.get(key).isJsonPrimitive()) {
            return defaultValue;
        }

        try {
            return object.get(key).getAsInt();
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private static int clampPercentage(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private static InputConstants.Key defaultHotkeyKey(ShupopoFeature feature) {
        return feature.defaultInputType().getOrCreate(feature.defaultKeyCode());
    }
}
