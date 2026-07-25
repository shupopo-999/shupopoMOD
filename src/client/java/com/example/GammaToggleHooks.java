package com.example;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class GammaToggleHooks {
    private static boolean enabled = DetailHudConfig.get().isGammaEnabled();
    private static HotkeyMode lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.GAMMA);

    private GammaToggleHooks() {
    }

    public static void initialize() {
        enabled = DetailHudConfig.get().isGammaEnabled();
        lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.GAMMA);
    }

    public static void tick(Minecraft client) {
        HotkeyMode mode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.GAMMA);
        if (mode != lastMode) {
            enabled = mode == HotkeyMode.HOLD
                    ? ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.GAMMA)
                    : DetailHudConfig.get().isGammaEnabled();
            lastMode = mode;
        }

        if (mode == HotkeyMode.HOLD) {
            enabled = ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.GAMMA);
            return;
        }

        enabled = DetailHudConfig.get().isGammaEnabled();
        if (ShupopoKeyBindings.consumeFeatureClick(client, ShupopoFeature.GAMMA)) {
            toggle(client);
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    private static void toggle(Minecraft client) {
        enabled = !enabled;
        DetailHudConfig.get().setGammaEnabled(enabled);
        showStatus(
                client,
                Component.translatable(
                        "message.shupopo_mod.brightness_status",
                        Component.translatable(enabled ? "options.on" : "options.off")
                )
        );
    }

    private static void showStatus(Minecraft client, Component message) {
        if (client.player != null) {
            client.player.displayClientMessage(message, true);
        }
    }
}
