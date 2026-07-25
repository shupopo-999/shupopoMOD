package com.example;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DetailHudSettingsScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;

    private final Screen parent;

    public DetailHudSettingsScreen(Screen parent) {
        super(Component.translatable("screen.shupopo_mod.detail_hud_settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int leftX = this.width / 2 - BUTTON_WIDTH - 5;
        int rightX = this.width / 2 + 5;
        int startY = 56;

        int index = 0;
        for (DetailHudField field : DetailHudField.values()) {
            int x = index % 2 == 0 ? leftX : rightX;
            int y = startY + (index / 2) * (BUTTON_HEIGHT + BUTTON_GAP);
            addFieldToggle(field, x, y);
            index++;
        }

        int doneY = Math.min(this.height - 28, startY + ((DetailHudField.values().length + 1) / 2) * (BUTTON_HEIGHT + BUTTON_GAP) + 16);
        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.done"), button -> onClose())
                        .bounds(this.width / 2 - 100, doneY, 200, BUTTON_HEIGHT)
                        .build()
        );
    }

    @Override
    public void onClose() {
        DetailHudConfig.get().save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        graphics.drawCenteredString(
                this.font,
                Component.translatable("screen.shupopo_mod.detail_hud_settings.description"),
                this.width / 2,
                34,
                0xA0A0A0
        );
    }

    private void addFieldToggle(DetailHudField field, int x, int y) {
        final Button[] holder = new Button[1];
        holder[0] = Button.builder(buildFieldButtonLabel(field), button -> {
                    DetailHudConfig.get().toggleField(field);
                    holder[0].setMessage(buildFieldButtonLabel(field));
                })
                .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(holder[0]);
    }

    private static Component buildFieldButtonLabel(DetailHudField field) {
        boolean enabled = DetailHudConfig.get().isFieldEnabled(field);
        return Component.empty()
                .append(Component.translatable(field.translationKey()))
                .append(Component.literal(": "))
                .append(Component.translatable(enabled ? "options.on" : "options.off"));
    }
}
