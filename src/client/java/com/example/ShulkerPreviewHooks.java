package com.example;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.example.mixin.client.AbstractContainerScreenAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ShulkerPreviewHooks {
    private static final int COLUMNS = 9;
    private static final int ROWS = 3;
    private static final int SLOT_SIZE = 16;
    private static final int SLOT_GAP = 1;
    private static final int BOX_PADDING = 4;
    private static final int TITLE_GAP = 4;
    private static final int SCREEN_MARGIN = 6;
    private static final int HEADER_COLOR = 0xFFF6E7A1;

    public static boolean renderPreviewIfPresent(AbstractContainerScreen<?> screen, GuiGraphics graphics, int mouseX, int mouseY) {
        PreviewData preview = getPreviewData(screen, mouseX, mouseY, true);
        if (preview == null) {
            return false;
        }

        renderTooltipLikePreview(
                screen,
                graphics,
                mouseX,
                mouseY,
                preview.title(),
                preview.contents()
        );

        return true;
    }

    private static boolean isLeftShiftPressed(Minecraft client) {
        return GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS;
    }

    private static boolean isShulkerBox(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return false;
        }

        return blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    private static List<ItemStack> readShulkerContents(ItemStack shulkerStack) {
        NonNullList<ItemStack> slots = NonNullList.withSize(27, ItemStack.EMPTY);

        ItemContainerContents container = shulkerStack.getOrDefault(
                DataComponents.CONTAINER,
                ItemContainerContents.EMPTY
        );

        container.copyInto(slots);

        return new ArrayList<>(slots);
    }

    private static PreviewData getPreviewData(AbstractContainerScreen<?> screen, int mouseX, int mouseY, boolean requireContents) {
        Minecraft client = Minecraft.getInstance();
        if (!isLeftShiftPressed(client)) {
            return null;
        }

        Slot slot = findHoveredSlot(screen, mouseX, mouseY);
        if (slot == null || !slot.hasItem()) {
            return null;
        }

        ItemStack stack = slot.getItem();
        if (!isShulkerBox(stack)) {
            return null;
        }

        List<ItemStack> contents = readShulkerContents(stack);
        if (requireContents && !hasVisibleContents(contents)) {
            return null;
        }

        return new PreviewData(stack.getHoverName(), contents);
    }

    private static Slot findHoveredSlot(AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;
        int leftPos = accessor.shupopoMod$getLeftPos();
        int topPos = accessor.shupopoMod$getTopPos();

        for (Slot slot : screen.getMenu().slots) {
            if (!slot.isActive()) {
                continue;
            }

            int slotX = leftPos + slot.x;
            int slotY = topPos + slot.y;
            if (mouseX >= slotX && mouseX < slotX + SLOT_SIZE && mouseY >= slotY && mouseY < slotY + SLOT_SIZE) {
                return slot;
            }
        }

        return null;
    }

    private static void renderTooltipLikePreview(
            AbstractContainerScreen<?> screen,
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            Component title,
            List<ItemStack> items
    ) {
        Font font = Minecraft.getInstance().font;
        int gridWidth = COLUMNS * SLOT_SIZE + (COLUMNS - 1) * SLOT_GAP;
        int gridHeight = ROWS * SLOT_SIZE + (ROWS - 1) * SLOT_GAP;
        int boxWidth = Math.max(gridWidth, font.width(title)) + BOX_PADDING * 2;
        int boxHeight = BOX_PADDING * 2 + font.lineHeight + TITLE_GAP + gridHeight;

        int x = mouseX + 12;
        int y = mouseY - 12;

        if (x + boxWidth > screen.width - SCREEN_MARGIN) {
            x = mouseX - boxWidth - 12;
        }
        if (x < SCREEN_MARGIN) {
            x = SCREEN_MARGIN;
        }
        if (y + boxHeight > screen.height - SCREEN_MARGIN) {
            y = screen.height - boxHeight - SCREEN_MARGIN;
        }
        if (y < SCREEN_MARGIN) {
            y = SCREEN_MARGIN;
        }

        drawTooltipBackground(graphics, x, y, boxWidth, boxHeight);
        int startX = x + BOX_PADDING;
        int titleY = y + BOX_PADDING;
        graphics.fill(x, titleY - 1, x + boxWidth, titleY + font.lineHeight + 2, 0x402A1A05);
        graphics.drawString(font, title, startX, titleY, HEADER_COLOR, true);
        graphics.fill(
                startX,
                titleY + font.lineHeight + 1,
                startX + gridWidth,
                titleY + font.lineHeight + 2,
                0x80C8B060
        );
        int startY = y + BOX_PADDING + font.lineHeight + TITLE_GAP;

        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int row = i / COLUMNS;
            int column = i % COLUMNS;
            int slotX = startX + column * (SLOT_SIZE + SLOT_GAP);
            int slotY = startY + row * (SLOT_SIZE + SLOT_GAP);

            graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, 0x30FFFFFF);

            ItemStack stack = i < items.size() ? items.get(i) : ItemStack.EMPTY;
            if (!stack.isEmpty()) {
                graphics.renderItem(stack, slotX, slotY);
                graphics.renderItemDecorations(font, stack, slotX, slotY, Integer.toString(stack.getCount()));
            }
        }
    }

    private static boolean hasVisibleContents(List<ItemStack> items) {
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private record PreviewData(Component title, List<ItemStack> contents) {
    }

    private static void drawTooltipBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        int left = x - 3;
        int top = y - 4;
        int right = x + width + 3;
        int bottom = y + height + 4;

        graphics.fill(left, top, right, bottom, 0xF0100010);
        graphics.fill(left, top, right, top + 1, 0x60A0A0A0);
        graphics.fill(left, bottom - 1, right, bottom, 0x60101010);
        graphics.fill(left, top, left + 1, bottom, 0x60A0A0A0);
        graphics.fill(right - 1, top, right, bottom, 0x60101010);
    }
}
