package com.example;

public enum HudAnchor {
    TOP_LEFT("top_left", "option.shupopo_mod.hud_anchor.top_left", Horizontal.LEFT, Vertical.TOP),
    TOP_CENTER("top_center", "option.shupopo_mod.hud_anchor.top_center", Horizontal.CENTER, Vertical.TOP),
    TOP_RIGHT("top_right", "option.shupopo_mod.hud_anchor.top_right", Horizontal.RIGHT, Vertical.TOP),
    MIDDLE_LEFT("middle_left", "option.shupopo_mod.hud_anchor.middle_left", Horizontal.LEFT, Vertical.MIDDLE),
    CENTER("center", "option.shupopo_mod.hud_anchor.center", Horizontal.CENTER, Vertical.MIDDLE),
    MIDDLE_RIGHT("middle_right", "option.shupopo_mod.hud_anchor.middle_right", Horizontal.RIGHT, Vertical.MIDDLE),
    BOTTOM_LEFT("bottom_left", "option.shupopo_mod.hud_anchor.bottom_left", Horizontal.LEFT, Vertical.BOTTOM),
    BOTTOM_CENTER("bottom_center", "option.shupopo_mod.hud_anchor.bottom_center", Horizontal.CENTER, Vertical.BOTTOM),
    BOTTOM_RIGHT("bottom_right", "option.shupopo_mod.hud_anchor.bottom_right", Horizontal.RIGHT, Vertical.BOTTOM);

    private final String id;
    private final String translationKey;
    private final Horizontal horizontal;
    private final Vertical vertical;

    HudAnchor(String id, String translationKey, Horizontal horizontal, Vertical vertical) {
        this.id = id;
        this.translationKey = translationKey;
        this.horizontal = horizontal;
        this.vertical = vertical;
    }

    public String id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public int resolveX(int screenWidth, int contentWidth, int margin) {
        return switch (horizontal) {
            case LEFT -> margin;
            case CENTER -> Math.max(margin, (screenWidth - contentWidth) / 2);
            case RIGHT -> Math.max(margin, screenWidth - contentWidth - margin);
        };
    }

    public int resolveY(int screenHeight, int contentHeight, int margin) {
        return switch (vertical) {
            case TOP -> margin;
            case MIDDLE -> Math.max(margin, (screenHeight - contentHeight) / 2);
            case BOTTOM -> Math.max(margin, screenHeight - contentHeight - margin);
        };
    }

    public HudAnchor next() {
        HudAnchor[] anchors = values();
        return anchors[(ordinal() + 1) % anchors.length];
    }

    public static HudAnchor byId(String id, HudAnchor fallback) {
        if (id != null) {
            for (HudAnchor anchor : values()) {
                if (anchor.id.equals(id)) {
                    return anchor;
                }
            }
        }

        return fallback;
    }

    private enum Horizontal {
        LEFT,
        CENTER,
        RIGHT
    }

    private enum Vertical {
        TOP,
        MIDDLE,
        BOTTOM
    }
}
