package com.example;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class ShupopoKeyCategories {
    public static final KeyMapping.Category MAIN = KeyMapping.Category.register(
            Identifier.withDefaultNamespace("shupopo_mod")
    );

    private ShupopoKeyCategories() {
    }
}
