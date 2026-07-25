package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ShupopoKeyBindings.initialize();
        GammaToggleHooks.initialize();
        DetailHudHooks.initialize();
        InventoryHudHooks.initialize();
        OffhandHandHooks.initialize();
        ElytraSwapHooks.initialize();
        ClientTickEvents.END_CLIENT_TICK.register(ExampleModClient::tickOpenSettings);
        ClientTickEvents.END_CLIENT_TICK.register(GammaToggleHooks::tick);
        ClientTickEvents.END_CLIENT_TICK.register(DetailHudHooks::tick);
        ClientTickEvents.END_CLIENT_TICK.register(InventoryHudHooks::tick);
        ClientTickEvents.END_CLIENT_TICK.register(OffhandHandHooks::tick);
        ClientTickEvents.END_CLIENT_TICK.register(ElytraSwapHooks::tick);
    }

    private static void tickOpenSettings(Minecraft client) {
        while (ShupopoKeyBindings.consumeOpenSettings()) {
            if (!(client.screen instanceof ShupopoSettingsScreen)) {
                client.setScreen(new ShupopoSettingsScreen(client.screen));
            }
        }
    }
}
