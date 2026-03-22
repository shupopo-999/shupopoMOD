package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GammaToggleHooks.initialize();
        ClientTickEvents.END_CLIENT_TICK.register(GammaToggleHooks::tick);
    }
}
