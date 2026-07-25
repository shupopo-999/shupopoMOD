package com.example;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class OffhandHandHooks {
    private static boolean visible = DetailHudConfig.get().isOffhandHandVisible();
    private static HotkeyMode lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.OFFHAND_HAND);

    private OffhandHandHooks() {
    }

    public static void initialize() {
        visible = DetailHudConfig.get().isOffhandHandVisible();
        lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.OFFHAND_HAND);
    }

    public static void tick(Minecraft client) {
        DetailHudConfig config = DetailHudConfig.get();
        HotkeyMode mode = config.getHotkeyMode(ShupopoFeature.OFFHAND_HAND);
        if (mode != lastMode) {
            visible = mode == HotkeyMode.HOLD
                    ? ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.OFFHAND_HAND)
                    : config.isOffhandHandVisible();
            lastMode = mode;
        }

        if (mode == HotkeyMode.HOLD) {
            visible = ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.OFFHAND_HAND);
            return;
        }

        visible = config.isOffhandHandVisible();
        if (ShupopoKeyBindings.consumeFeatureClick(client, ShupopoFeature.OFFHAND_HAND)) {
            visible = !visible;
            config.setOffhandHandVisible(visible);
            if (client.player != null) {
                client.player.displayClientMessage(
                        Component.translatable(visible
                                ? "message.shupopo_mod.offhand_hand.on"
                                : "message.shupopo_mod.offhand_hand.off"),
                        true
                );
            }
        }
    }

    public static boolean isVisible() {
        return visible;
    }
}
