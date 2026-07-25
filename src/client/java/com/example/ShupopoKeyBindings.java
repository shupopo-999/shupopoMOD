package com.example;

import java.util.EnumMap;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ShupopoKeyBindings {
    private static final KeyMapping OPEN_SETTINGS = new KeyMapping(
            "key.shupopo_mod.open_settings",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            ShupopoKeyCategories.MAIN
    );
    private static final EnumMap<ShupopoFeature, Boolean> PREVIOUS_STATES = new EnumMap<>(ShupopoFeature.class);
    private static boolean initialized;

    static {
        for (ShupopoFeature feature : ShupopoFeature.values()) {
            PREVIOUS_STATES.put(feature, false);
        }
    }

    private ShupopoKeyBindings() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        KeyBindingHelper.registerKeyBinding(OPEN_SETTINGS);
        initialized = true;
    }

    public static boolean consumeOpenSettings() {
        return OPEN_SETTINGS.consumeClick();
    }

    public static KeyMapping getOpenSettingsKey() {
        return OPEN_SETTINGS;
    }

    public static InputConstants.Key getFeatureKey(ShupopoFeature feature) {
        return DetailHudConfig.get().getHotkeyKey(feature);
    }

    public static Component getFeatureKeyLabel(ShupopoFeature feature) {
        return getFeatureKey(feature).getDisplayName();
    }

    public static void setFeatureKey(ShupopoFeature feature, InputConstants.Key key) {
        DetailHudConfig.get().setHotkeyKey(feature, key);
        PREVIOUS_STATES.put(feature, false);
    }

    public static void resetFeatureKeys() {
        for (ShupopoFeature feature : ShupopoFeature.values()) {
            setFeatureKey(feature, feature.defaultInputType().getOrCreate(feature.defaultKeyCode()));
        }
    }

    public static boolean consumeFeatureClick(Minecraft client, ShupopoFeature feature) {
        boolean currentDown = isFeatureDown(client, feature);
        boolean previousDown = PREVIOUS_STATES.getOrDefault(feature, false);
        PREVIOUS_STATES.put(feature, currentDown);
        return currentDown && !previousDown;
    }

    public static boolean isFeatureDown(Minecraft client, ShupopoFeature feature) {
        if (client == null || client.getWindow() == null) {
            return false;
        }

        InputConstants.Key key = getFeatureKey(feature);
        return switch (key.getType()) {
            case KEYSYM -> InputConstants.isKeyDown(client.getWindow(), key.getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(client.getWindow().handle(), key.getValue()) == GLFW.GLFW_PRESS;
            case SCANCODE -> false;
        };
    }
}
