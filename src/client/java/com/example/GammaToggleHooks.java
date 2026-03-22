package com.example;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class GammaToggleHooks {
    private static final KeyMapping TOGGLE_GAMMA = new KeyMapping(
            "key.shupopo_mod.toggle_gamma",
            GLFW.GLFW_KEY_G,
            KeyMapping.Category.GAMEPLAY
    );

    private static boolean enabled;

    private GammaToggleHooks() {
    }

    public static void initialize() {
        KeyBindingHelper.registerKeyBinding(TOGGLE_GAMMA);
    }

    public static void tick(Minecraft client) {
        while (TOGGLE_GAMMA.consumeClick()) {
            toggle(client);
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    private static void toggle(Minecraft client) {
        enabled = !enabled;
        showStatus(client, enabled ? "Night Vision Brightness: ON" : "Night Vision Brightness: OFF");
    }

    private static void showStatus(Minecraft client, String message) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(message), true);
        }
    }
}
