package com.example;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class InventoryHudHooks {
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_GAP = 1;
    private static final int BOX_PADDING = 6;
    private static final int TITLE_GAP = 5;
    private static final int HEADER_COLOR = 0xFFF6E7A1;
    private static final int SECTION_COLOR = 0xFFBFE3FF;
    private static final Component TITLE = Component.translatable("hud.shupopo_mod.inventory.title");
    private static boolean enabled = DetailHudConfig.get().isInventoryHudEnabled();
    private static HotkeyMode lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.INVENTORY_HUD);

    private InventoryHudHooks() {
    }

    public static void initialize() {
        enabled = DetailHudConfig.get().isInventoryHudEnabled();
        lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.INVENTORY_HUD);
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> render(Minecraft.getInstance(), graphics));
    }

    public static void tick(Minecraft client) {
        HotkeyMode mode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.INVENTORY_HUD);
        if (mode != lastMode) {
            enabled = mode == HotkeyMode.HOLD
                    ? ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.INVENTORY_HUD)
                    : DetailHudConfig.get().isInventoryHudEnabled();
            lastMode = mode;
        }

        if (mode == HotkeyMode.HOLD) {
            enabled = ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.INVENTORY_HUD);
            return;
        }

        enabled = DetailHudConfig.get().isInventoryHudEnabled();
        if (ShupopoKeyBindings.consumeFeatureClick(client, ShupopoFeature.INVENTORY_HUD)) {
            enabled = !enabled;
            DetailHudConfig.get().setInventoryHudEnabled(enabled);
            showStatus(
                    client,
                    Component.translatable(
                            "message.shupopo_mod.inventory_hud_status",
                            Component.translatable(enabled ? "options.on" : "options.off")
                    )
            );
        }
    }

    public static boolean isActive(Minecraft client) {
        return client.player != null
                && client.level != null
                && client.screen == null
                && !client.options.hideGui
                && enabled;
    }

    public static int getBoxWidth(Minecraft client) {
        if (!isActive(client)) {
            return 0;
        }

        Font font = client.font;
        int gridWidth = COLUMNS * SLOT_SIZE + (COLUMNS - 1) * SLOT_GAP;
        return Math.max(gridWidth, font.width(TITLE)) + BOX_PADDING * 2;
    }

    public static int getBoxHeight(Minecraft client) {
        if (!isActive(client)) {
            return 0;
        }

        Font font = client.font;
        int gridHeight = ROWS * SLOT_SIZE + (ROWS - 1) * SLOT_GAP;
        return BOX_PADDING * 2 + font.lineHeight + TITLE_GAP + font.lineHeight + TITLE_GAP + gridHeight;
    }

    private static void render(Minecraft client, GuiGraphics graphics) {
        if (!isActive(client)) {
            return;
        }

        Font font = client.font;
        int gridWidth = COLUMNS * SLOT_SIZE + (COLUMNS - 1) * SLOT_GAP;
        int gridHeight = ROWS * SLOT_SIZE + (ROWS - 1) * SLOT_GAP;
        int boxWidth = getBoxWidth(client);
        int boxHeight = getBoxHeight(client);
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        DetailHudConfig config = DetailHudConfig.get();
        int x = clampPosition(config.getInventoryHudX(), screenWidth, boxWidth);
        int y = clampPosition(config.getInventoryHudY(), screenHeight, boxHeight);
        int backgroundOpacity = config.getInventoryHudBackgroundOpacity();

        HudRenderUtils.drawTooltipBackground(graphics, x, y, boxWidth, boxHeight, backgroundOpacity);
        int startX = x + BOX_PADDING;
        int currentY = y + BOX_PADDING;
        graphics.fill(
                x,
                currentY - 1,
                x + boxWidth,
                currentY + font.lineHeight + 2,
                HudRenderUtils.withOpacity(0x402A1A05, backgroundOpacity)
        );
        graphics.drawString(font, TITLE, startX, currentY, HEADER_COLOR, true);
        currentY += font.lineHeight + TITLE_GAP;
        graphics.drawString(font, Component.translatable("hud.shupopo_mod.inventory.section"), startX, currentY, SECTION_COLOR, false);
        currentY += font.lineHeight + TITLE_GAP;
        renderInventoryGrid(client, graphics, font, startX, currentY, backgroundOpacity);
    }

    private static void renderInventoryGrid(
            Minecraft client,
            GuiGraphics graphics,
            Font font,
            int startX,
            int startY,
            int backgroundOpacity
    ) {
        Inventory inventory = client.player.getInventory();

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int slotX = startX + column * (SLOT_SIZE + SLOT_GAP);
                int slotY = startY + row * (SLOT_SIZE + SLOT_GAP);
                int slotIndex = column + (row + 1) * COLUMNS;

                graphics.fill(
                        slotX,
                        slotY,
                        slotX + SLOT_SIZE,
                        slotY + SLOT_SIZE,
                        HudRenderUtils.withOpacity(0x30FFFFFF, backgroundOpacity)
                );

                ItemStack stack = inventory.getItem(slotIndex);
                if (!stack.isEmpty()) {
                    graphics.renderItem(stack, slotX, slotY);
                    graphics.renderItemDecorations(font, stack, slotX, slotY);
                }
            }
        }
    }

    private static int clampPosition(int position, int screenSize, int contentSize) {
        return Math.max(0, Math.min(position, Math.max(0, screenSize - contentSize)));
    }

    private static void showStatus(Minecraft client, Component message) {
        if (client.player != null) {
            client.player.displayClientMessage(message, true);
        }
    }
}
