package com.example;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class StateButton extends Button {
    private static final int ON_BACKGROUND = 0xB0246B35;
    private static final int ON_BACKGROUND_HOVERED = 0xD0308A45;
    private static final int OFF_BACKGROUND = 0xB07A2E2E;
    private static final int OFF_BACKGROUND_HOVERED = 0xD09B3B3B;
    private static final int ON_TEXT = 0xFFD7FFDC;
    private static final int OFF_TEXT = 0xFFFFD6D6;

    private final boolean enabledState;

    public StateButton(
            int x,
            int y,
            int width,
            int height,
            Component message,
            boolean enabledState,
            OnPress onPress
    ) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.enabledState = enabledState;
    }

    @Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean highlighted = isHoveredOrFocused();
        int background = enabledState
                ? highlighted ? ON_BACKGROUND_HOVERED : ON_BACKGROUND
                : highlighted ? OFF_BACKGROUND_HOVERED : OFF_BACKGROUND;
        int border = highlighted ? 0xFFFFFFFF : 0xFF8A8A8A;

        graphics.fill(getX(), getY(), getRight(), getBottom(), background);
        graphics.fill(getX(), getY(), getRight(), getY() + 1, border);
        graphics.fill(getX(), getBottom() - 1, getRight(), getBottom(), border);
        graphics.fill(getX(), getY(), getX() + 1, getBottom(), border);
        graphics.fill(getRight() - 1, getY(), getRight(), getBottom(), border);
        graphics.drawCenteredString(
                Minecraft.getInstance().font,
                getMessage(),
                getX() + getWidth() / 2,
                getY() + (getHeight() - 8) / 2,
                enabledState ? ON_TEXT : OFF_TEXT
        );
    }
}
