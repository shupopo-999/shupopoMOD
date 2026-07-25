package com.example;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

public enum ShupopoFeature {
    GAMMA("gamma", "key.shupopo_mod.toggle_gamma", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G),
    DETAIL_HUD("detail_hud", "key.shupopo_mod.toggle_detail_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R),
    INVENTORY_HUD("inventory_hud", "key.shupopo_mod.toggle_inventory_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V),
    OFFHAND_HAND("offhand_hand", "key.shupopo_mod.toggle_offhand_hand", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H),
    ELYTRA_SWAP("elytra_swap", "key.shupopo_mod.elytra_swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C);

    private final String id;
    private final String translationKey;
    private final InputConstants.Type defaultInputType;
    private final int defaultKeyCode;

    ShupopoFeature(String id, String translationKey, InputConstants.Type defaultInputType, int defaultKeyCode) {
        this.id = id;
        this.translationKey = translationKey;
        this.defaultInputType = defaultInputType;
        this.defaultKeyCode = defaultKeyCode;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public InputConstants.Type defaultInputType() {
        return defaultInputType;
    }

    public int defaultKeyCode() {
        return defaultKeyCode;
    }
}
