package com.example;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SliderEditBox extends EditBox {
    private static final int TRACK_COLOR = 0xFF3A3A3A;
    private static final int FILL_COLOR = 0xFF4AA3DF;
    private static final int HANDLE_COLOR = 0xFFFFFFFF;

    private final int maxValue;

    public SliderEditBox(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component message,
            int maxValue
    ) {
        super(font, x, y, width, height, message);
        this.maxValue = Math.max(1, maxValue);
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        double progress = (event.x() - getX() - 1.0) / Math.max(1.0, getWidth() - 2.0);
        int nextValue = (int) Math.round(Math.max(0.0, Math.min(1.0, progress)) * maxValue);
        setValue(Integer.toString(nextValue));
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);

        int trackLeft = getX() + 2;
        int trackRight = getRight() - 2;
        int trackTop = getBottom() - 3;
        int trackBottom = getBottom() - 1;
        int fillRight = trackLeft + (int) Math.round((trackRight - trackLeft) * getProgress());

        graphics.fill(trackLeft, trackTop, trackRight, trackBottom, TRACK_COLOR);
        graphics.fill(trackLeft, trackTop, fillRight, trackBottom, FILL_COLOR);
        graphics.fill(
                Math.max(trackLeft, fillRight - 1),
                trackTop - 1,
                Math.min(trackRight, fillRight + 1),
                trackBottom,
                HANDLE_COLOR
        );
    }

    private double getProgress() {
        try {
            int value = Integer.parseInt(getValue());
            return Math.max(0.0, Math.min(1.0, (double) value / maxValue));
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
    }
}
