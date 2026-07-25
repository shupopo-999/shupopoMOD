package com.example;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class HudRenderUtils {
    private HudRenderUtils() {
    }

    public static int maxLineWidth(Font font, List<String> lines) {
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.width(line));
        }

        return width;
    }

    public static void drawTooltipBackground(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int opacity
    ) {
        int left = x - 3;
        int top = y - 4;
        int right = x + width + 3;
        int bottom = y + height + 4;

        graphics.fill(left, top, right, bottom, withOpacity(0xFF100010, opacity));
        graphics.fill(left, top, right, top + 1, withOpacity(0x60A0A0A0, opacity));
        graphics.fill(left, bottom - 1, right, bottom, withOpacity(0x60101010, opacity));
        graphics.fill(left, top, left + 1, bottom, withOpacity(0x60A0A0A0, opacity));
        graphics.fill(right - 1, top, right, bottom, withOpacity(0x60101010, opacity));
    }

    public static int withOpacity(int color, int opacity) {
        int clampedOpacity = Math.max(0, Math.min(100, opacity));
        int originalAlpha = color >>> 24;
        int adjustedAlpha = Math.round(originalAlpha * clampedOpacity / 100.0F);
        return adjustedAlpha << 24 | color & 0x00FFFFFF;
    }
}
