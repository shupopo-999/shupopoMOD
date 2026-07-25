package com.example;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ShupopoSettingsScreen extends Screen {
    private static final int BACKGROUND_OVERLAY_COLOR = 0x12000000;
    private static final int PANEL_MARGIN = 12;
    private static final int PANEL_TOP = 12;
    private static final int PANEL_BOTTOM_MARGIN = 14;
    private static final int HEADER_HEIGHT = 28;
    private static final int TAB_HEIGHT = 20;
    private static final int TAB_WIDTH = 86;
    private static final int TAB_GAP = 4;
    private static final int LIST_TOP_GAP = 12;
    private static final int LIST_BOTTOM_GAP = 44;
    private static final int ROW_HEIGHT = 54;
    private static final int ROW_GAP = 6;
    private static final int LABEL_WIDTH = 255;
    private static final int KEY_WIDTH = 180;
    private static final int COLUMN_GAP = 6;
    private static final int POSITION_BUTTON_WIDTH = 28;
    private static final int POSITION_INPUT_WIDTH = KEY_WIDTH - POSITION_BUTTON_WIDTH * 2 - COLUMN_GAP * 2;
    private static final int MODE_WIDTH = 86;
    private static final int RESET_WIDTH = 72;
    private static final int SCROLLBAR_WIDTH = 8;
    private static final int DONE_WIDTH = 110;
    private static final int LANGUAGE_WIDTH = 150;
    private static final int LANGUAGE_HEIGHT = 20;
    private static final int LANGUAGE_MENU_GAP = 1;

    private final Screen parent;
    private final List<VisibleEntry> visibleEntries = new ArrayList<>();
    private final EnumMap<ShupopoFeature, Button> keyButtons = new EnumMap<>(ShupopoFeature.class);
    private final EnumMap<ShupopoFeature, Button> modeButtons = new EnumMap<>(ShupopoFeature.class);

    private SettingsTab selectedTab = SettingsTab.DETAIL_HUD;
    private ShupopoFeature selectedFeature;
    private boolean languageMenuOpen;
    private boolean detailLanguageMenuOpen;
    private int detailLanguageMenuX = -1;
    private int detailLanguageMenuY = -1;
    private int scrollOffset;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listTop;
    private int listBottom;
    private int contentLeft;
    private int contentRight;

    public ShupopoSettingsScreen(Screen parent) {
        super(ShupopoScreenTranslations.translate(
                DetailHudConfig.get().getSettingsLanguage(),
                "screen.shupopo_mod.settings"
        ));
        this.parent = parent;
    }

    @Override
    protected void init() {
        syncLanguageFromMinecraft();
        updateLayoutBounds();
        rebuildPage();
    }

    @Override
    public void onClose() {
        clearSelectedFeature();
        if (this.minecraft != null) {
            this.minecraft.options.save();
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (selectedFeature != null) {
            InputConstants.Key key = event.key() == GLFW.GLFW_KEY_ESCAPE
                    ? InputConstants.UNKNOWN
                    : InputConstants.Type.KEYSYM.getOrCreate(event.key());
            applySelectedKey(key);
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (selectedFeature != null) {
            applySelectedKey(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }

        if (languageMenuOpen && !isInsideLanguageMenu(event.x(), event.y())) {
            languageMenuOpen = false;
            rebuildPage();
            return true;
        }

        if (detailLanguageMenuOpen && !isInsideDetailLanguageMenu(event.x(), event.y())) {
            detailLanguageMenuOpen = false;
            rebuildPage();
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelLeft && mouseX <= panelLeft + panelWidth && mouseY >= listTop && mouseY <= listBottom) {
            int direction = verticalAmount < 0 ? 1 : -1;
            if (scrollBy(direction)) {
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
        graphics.fill(0, 0, this.width, this.height, BACKGROUND_OVERLAY_COLOR);
        renderChrome(graphics);
        renderRowLabels(graphics, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void updateLayoutBounds() {
        panelLeft = PANEL_MARGIN;
        panelTop = PANEL_TOP;
        panelWidth = this.width - PANEL_MARGIN * 2;
        panelHeight = this.height - PANEL_TOP - PANEL_BOTTOM_MARGIN;
        contentLeft = panelLeft + 12;
        contentRight = panelLeft + panelWidth - 12 - SCROLLBAR_WIDTH;
        listTop = panelTop + HEADER_HEIGHT + TAB_HEIGHT + LIST_TOP_GAP + 10;
        listBottom = panelTop + panelHeight - LIST_BOTTOM_GAP;
    }

    private void rebuildPage() {
        clearWidgets();
        visibleEntries.clear();
        keyButtons.clear();
        modeButtons.clear();
        detailLanguageMenuX = -1;
        detailLanguageMenuY = -1;
        updateLayoutBounds();
        clampScrollOffset();
        addTabButtons();
        addVisibleEntryButtons();
        addFooterButtons();
        addDetailLanguageOptions();
        addLanguageControls();
    }

    private void addTabButtons() {
        int x = contentLeft;
        int y = panelTop + HEADER_HEIGHT + 2;

        for (SettingsTab tab : SettingsTab.values()) {
            Button tabButton = Button.builder(t(tab.translationKey), ignored -> switchTab(tab))
                    .bounds(x, y, TAB_WIDTH, TAB_HEIGHT)
                    .build();
            tabButton.active = tab != selectedTab;
            addRenderableWidget(tabButton);
            x += TAB_WIDTH + TAB_GAP;
        }
    }

    private void addVisibleEntryButtons() {
        List<ConfigEntry> entries = getEntriesForSelectedTab();
        int maxVisibleRows = getMaxVisibleRows();
        int endIndex = Math.min(entries.size(), scrollOffset + maxVisibleRows);

        for (int index = scrollOffset; index < endIndex; index++) {
            ConfigEntry entry = entries.get(index);
            int visibleIndex = index - scrollOffset;
            int rowY = listTop + visibleIndex * (ROW_HEIGHT + ROW_GAP);
            visibleEntries.add(new VisibleEntry(entry, rowY));
            addEntryButtons(entry, rowY);
        }
    }

    private void addEntryButtons(ConfigEntry entry, int rowY) {
        int toggleX = contentLeft + LABEL_WIDTH + COLUMN_GAP;
        int keyX = toggleX;
        int modeX = keyX + KEY_WIDTH + COLUMN_GAP;
        int resetX = modeX + MODE_WIDTH + COLUMN_GAP;
        switch (entry.kind) {
            case FEATURE_TOGGLE -> {
                boolean enabled = isFeatureEnabled(entry.feature);
                addRenderableWidget(
                        new StateButton(
                                toggleX,
                                rowY + 5,
                                KEY_WIDTH,
                                20,
                                buildToggleButtonLabel(entry.labelKey, enabled),
                                enabled,
                                button -> {
                                    toggleFeature(entry.feature);
                                    rebuildPage();
                                }
                        )
                );
            }
            case POSITION_X, POSITION_Y, BACKGROUND_OPACITY -> {
                int inputX = toggleX + POSITION_BUTTON_WIDTH + COLUMN_GAP;
                int increaseX = inputX + POSITION_INPUT_WIDTH + COLUMN_GAP;
                int currentValue = getNumericValue(entry);
                int inputMaximum = entry.kind == EntryKind.BACKGROUND_OPACITY ? 100 : 99999;

                addRenderableWidget(
                        Button.builder(Component.literal("-"), button -> {
                                    adjustNumericValue(entry, -1);
                                    rebuildPage();
                                })
                                .bounds(toggleX, rowY + 5, POSITION_BUTTON_WIDTH, 20)
                                .build()
                );

                int sliderMaximum = switch (entry.kind) {
                    case POSITION_X -> Math.max(1, this.width);
                    case POSITION_Y -> Math.max(1, this.height);
                    case BACKGROUND_OPACITY -> 100;
                    default -> throw new IllegalStateException("Unsupported numeric setting: " + entry.kind);
                };
                SliderEditBox positionInput = new SliderEditBox(
                        this.font,
                        inputX,
                        rowY + 5,
                        POSITION_INPUT_WIDTH,
                        20,
                        t(entry.labelKey),
                        sliderMaximum
                );
                positionInput.setMaxLength(Integer.toString(inputMaximum).length());
                positionInput.setFilter(value -> isValidNumericInput(value, inputMaximum));
                positionInput.setValue(Integer.toString(currentValue));
                positionInput.setResponder(value -> {
                    if (!value.isEmpty()) {
                        updateNumericValue(entry, Integer.parseInt(value));
                    }
                });
                addRenderableWidget(positionInput);

                addRenderableWidget(
                        Button.builder(Component.literal("+"), button -> {
                                    adjustNumericValue(entry, 1);
                                    rebuildPage();
                                })
                                .bounds(increaseX, rowY + 5, POSITION_BUTTON_WIDTH, 20)
                                .build()
                );
            }
            case DETAIL_FIELD -> {
                boolean enabled = DetailHudConfig.get().isFieldEnabled(entry.field);
                addRenderableWidget(
                        new StateButton(
                                toggleX,
                                rowY + 5,
                                KEY_WIDTH,
                                20,
                                buildToggleButtonLabel(entry.field.translationKey(), enabled),
                                enabled,
                                button -> {
                                    DetailHudConfig.get().toggleField(entry.field);
                                    rebuildPage();
                                }
                        )
                );
            }
            case DETAIL_HUD_LANGUAGE -> {
                detailLanguageMenuX = toggleX;
                detailLanguageMenuY = rowY + 5;
                addRenderableWidget(
                        Button.builder(buildDetailLanguageLabel(), button -> {
                                    detailLanguageMenuOpen = !detailLanguageMenuOpen;
                                    rebuildPage();
                                })
                                .bounds(toggleX, rowY + 5, KEY_WIDTH, 20)
                                .build()
                );
            }
            case HOTKEY, ACTION_HOTKEY -> {
                final Button[] keyButton = new Button[1];
                keyButton[0] = Button.builder(buildKeyButtonLabel(entry.feature), button -> selectFeature(entry.feature))
                        .bounds(keyX, rowY + 5, KEY_WIDTH, 20)
                        .build();
                addRenderableWidget(keyButton[0]);
                keyButtons.put(entry.feature, keyButton[0]);

                if (entry.kind == EntryKind.HOTKEY) {
                    final Button[] modeButton = new Button[1];
                    modeButton[0] = Button.builder(buildModeButtonLabel(entry.feature), button -> {
                                DetailHudConfig.get().cycleHotkeyMode(entry.feature);
                                rebuildPage();
                            })
                            .bounds(modeX, rowY + 5, MODE_WIDTH, 20)
                            .build();
                    addRenderableWidget(modeButton[0]);
                    modeButtons.put(entry.feature, modeButton[0]);
                }

                addRenderableWidget(
                        Button.builder(t("screen.shupopo_mod.settings.common.reset"), button -> {
                                    ShupopoKeyBindings.setFeatureKey(
                                            entry.feature,
                                            entry.feature.defaultInputType().getOrCreate(entry.feature.defaultKeyCode())
                                    );
                                    if (entry.kind == EntryKind.HOTKEY) {
                                        DetailHudConfig.get().setHotkeyMode(entry.feature, HotkeyMode.TOGGLE);
                                    }
                                    rebuildPage();
                                })
                                .bounds(entry.kind == EntryKind.HOTKEY ? resetX : modeX, rowY + 5, RESET_WIDTH, 20)
                                .build()
                );
            }
        }
    }

    private void addFooterButtons() {
        addRenderableWidget(
                Button.builder(t("screen.shupopo_mod.settings.common.done"), button -> onClose())
                        .bounds(panelLeft + panelWidth - DONE_WIDTH - 10, panelTop + panelHeight - 28, DONE_WIDTH, 20)
                        .build()
        );
    }

    private void addDetailLanguageOptions() {
        if (!detailLanguageMenuOpen) {
            return;
        }
        if (detailLanguageMenuX < 0 || detailLanguageMenuY < 0) {
            detailLanguageMenuOpen = false;
            return;
        }

        DetailHudLanguage currentLanguage = DetailHudConfig.get().getDetailHudLanguage();
        int optionY = detailLanguageMenuY + LANGUAGE_HEIGHT + LANGUAGE_MENU_GAP;
        for (DetailHudLanguage language : DetailHudLanguage.values()) {
            Button option = Button.builder(t(language.translationKey()), button -> selectDetailLanguage(language))
                    .bounds(detailLanguageMenuX, optionY, KEY_WIDTH, LANGUAGE_HEIGHT)
                    .build();
            option.active = language != currentLanguage;
            addRenderableWidget(option);
            optionY += LANGUAGE_HEIGHT;
        }
    }

    private void addLanguageControls() {
        int x = getLanguageMenuX();
        int y = getLanguageMenuY();
        SettingsLanguage currentLanguage = DetailHudConfig.get().getSettingsLanguage();

        addRenderableWidget(
                Button.builder(
                                t("screen.shupopo_mod.settings.language", t(currentLanguage.translationKey())),
                                button -> {
                                    languageMenuOpen = !languageMenuOpen;
                                    rebuildPage();
                                }
                        )
                        .bounds(x, y, LANGUAGE_WIDTH, LANGUAGE_HEIGHT)
                        .build()
        );

        if (!languageMenuOpen) {
            return;
        }

        int optionY = y + LANGUAGE_HEIGHT + LANGUAGE_MENU_GAP;
        for (SettingsLanguage language : SettingsLanguage.values()) {
            Button option = Button.builder(t(language.translationKey()), button -> selectLanguage(language))
                    .bounds(x, optionY, LANGUAGE_WIDTH, LANGUAGE_HEIGHT)
                    .build();
            option.active = language != currentLanguage;
            addRenderableWidget(option);
            optionY += LANGUAGE_HEIGHT;
        }
    }

    private void renderChrome(GuiGraphics graphics) {
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0x78101820);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + HEADER_HEIGHT, 0x96141A22);
        graphics.fill(panelLeft, panelTop + HEADER_HEIGHT, panelLeft + panelWidth, panelTop + HEADER_HEIGHT + TAB_HEIGHT + 8, 0x70202830);
        graphics.fill(panelLeft, listTop - 8, panelLeft + panelWidth, listTop - 7, 0x50FFFFFF);
        graphics.drawString(this.font, t("screen.shupopo_mod.settings"), panelLeft + 10, panelTop + 10, 0xFFFFFF, false);
        graphics.drawString(
                this.font,
                t(selectedTab.translationKey),
                getLanguageMenuX() - 120,
                panelTop + 10,
                0xD0D0D0,
                false
        );
        renderScrollbar(graphics);
    }

    private void renderRowLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int toggleX = contentLeft + LABEL_WIDTH + COLUMN_GAP;
        int keyX = toggleX;
        int modeX = keyX + KEY_WIDTH + COLUMN_GAP;

        if (selectedTab == SettingsTab.HOTKEYS) {
            graphics.drawString(this.font, t("screen.shupopo_mod.settings.hotkey_section"), contentLeft, listTop - 20, 0xFFFFFF, false);
            graphics.drawString(this.font, t("option.shupopo_mod.hotkey_key"), keyX, listTop - 20, 0xA0A0A0, false);
            graphics.drawString(this.font, t("option.shupopo_mod.hotkey_mode"), modeX, listTop - 20, 0xA0A0A0, false);
        } else {
            graphics.drawString(
                    this.font,
                    t(selectedTab.sectionKey),
                    contentLeft,
                    listTop - 20,
                    0xFFFFFF,
                    false
            );
        }

        for (VisibleEntry visibleEntry : visibleEntries) {
            ConfigEntry entry = visibleEntry.entry;
            int rowY = visibleEntry.rowY;
            int rowTop = rowY;
            int rowBottom = rowY + ROW_HEIGHT;
            boolean hovered = mouseX >= contentLeft && mouseX <= contentRight && mouseY >= rowTop && mouseY <= rowBottom;
            String description = t(
                    "screen.shupopo_mod.settings.description_line",
                    getEntryDescription(entry)
            ).getString();
            description = this.font.plainSubstrByWidth(description, contentRight - contentLeft - 12);

            int labelBoxLeft = contentLeft - 4;
            int labelBoxRight = Math.min(toggleX - 10, contentLeft + LABEL_WIDTH - 12);

            graphics.fill(panelLeft + 8, rowTop, panelLeft + panelWidth - 8, rowBottom, hovered ? 0x22FFFFFF : 0x0EFFFFFF);
            graphics.fill(labelBoxLeft, rowY + 5, labelBoxRight, rowY + 25, hovered ? 0x34F6E7A1 : 0x1AF6E7A1);
            graphics.fill(contentLeft - 4, rowY + 29, contentRight, rowBottom - 4, 0x38101820);
            graphics.drawString(
                    this.font,
                    t(entry.labelKey),
                    contentLeft,
                    rowY + 11,
                    hovered ? 0xFFFFF4C2 : 0xFFF6E7A1,
                    false
            );
            graphics.drawString(
                    this.font,
                    description,
                    contentLeft + 2,
                    rowY + 35,
                    0xFFE3E7EE,
                    false
            );
        }

        if (selectedTab == SettingsTab.HOTKEYS) {
            graphics.drawString(
                    this.font,
                    t("screen.shupopo_mod.settings.open_shortcut", ShupopoKeyBindings.getOpenSettingsKey().getTranslatedKeyMessage()),
                    contentLeft,
                    panelTop + panelHeight - 20,
                    0xA0A0A0,
                    false
            );
        }
    }

    private void renderScrollbar(GuiGraphics graphics) {
        List<ConfigEntry> entries = getEntriesForSelectedTab();
        int maxVisibleRows = getMaxVisibleRows();
        int trackTop = listTop;
        int trackBottom = listBottom;
        int trackHeight = Math.max(1, trackBottom - trackTop);
        int barLeft = panelLeft + panelWidth - 12;
        int barRight = barLeft + SCROLLBAR_WIDTH;

        graphics.fill(barLeft, trackTop, barRight, trackBottom, 0x30101820);

        if (entries.size() <= maxVisibleRows) {
            graphics.fill(barLeft, trackTop, barRight, trackBottom, 0x70C0C0C0);
            return;
        }

        int thumbHeight = Math.max(20, trackHeight * maxVisibleRows / entries.size());
        int maxScroll = getMaxScrollOffset();
        int thumbOffset = maxScroll == 0 ? 0 : (trackHeight - thumbHeight) * scrollOffset / maxScroll;
        graphics.fill(barLeft, trackTop + thumbOffset, barRight, trackTop + thumbOffset + thumbHeight, 0xA0F0F0F0);
    }

    private Component getEntryDescription(ConfigEntry entry) {
        if ((entry.kind == EntryKind.HOTKEY || entry.kind == EntryKind.ACTION_HOTKEY)
                && entry.feature == selectedFeature) {
            return t("option.shupopo_mod.hotkey.awaiting_input");
        }

        if (entry.kind == EntryKind.DETAIL_FIELD && entry.field != null) {
            return t(entry.descriptionKey, t(entry.field.translationKey()));
        }

        return t(entry.descriptionKey);
    }

    private void selectLanguage(SettingsLanguage language) {
        DetailHudConfig.get().setSettingsLanguage(language);
        languageMenuOpen = false;
        clearSelectedFeature();

        if (this.minecraft != null) {
            this.minecraft.getLanguageManager().setSelected(language.id());
            this.minecraft.options.languageCode = language.id();
            this.minecraft.options.save();
            this.minecraft.reloadResourcePacks();
        }

        rebuildPage();
    }

    private void syncLanguageFromMinecraft() {
        if (this.minecraft == null) {
            return;
        }

        DetailHudConfig config = DetailHudConfig.get();
        SettingsLanguage minecraftLanguage = SettingsLanguage.byId(
                this.minecraft.getLanguageManager().getSelected(),
                config.getSettingsLanguage()
        );
        if (minecraftLanguage != config.getSettingsLanguage()) {
            config.setSettingsLanguage(minecraftLanguage);
        }
    }

    private int getLanguageMenuX() {
        return panelLeft + panelWidth - LANGUAGE_WIDTH - 8;
    }

    private int getLanguageMenuY() {
        return panelTop + 4;
    }

    private boolean isInsideLanguageMenu(double mouseX, double mouseY) {
        int menuHeight = LANGUAGE_HEIGHT
                + LANGUAGE_MENU_GAP
                + SettingsLanguage.values().length * LANGUAGE_HEIGHT;
        return mouseX >= getLanguageMenuX()
                && mouseX <= getLanguageMenuX() + LANGUAGE_WIDTH
                && mouseY >= getLanguageMenuY()
                && mouseY <= getLanguageMenuY() + menuHeight;
    }

    private void selectDetailLanguage(DetailHudLanguage language) {
        DetailHudConfig.get().setDetailHudLanguage(language);
        detailLanguageMenuOpen = false;
        rebuildPage();
    }

    private boolean isInsideDetailLanguageMenu(double mouseX, double mouseY) {
        if (detailLanguageMenuX < 0 || detailLanguageMenuY < 0) {
            return false;
        }

        int menuHeight = LANGUAGE_HEIGHT
                + LANGUAGE_MENU_GAP
                + DetailHudLanguage.values().length * LANGUAGE_HEIGHT;
        return mouseX >= detailLanguageMenuX
                && mouseX <= detailLanguageMenuX + KEY_WIDTH
                && mouseY >= detailLanguageMenuY
                && mouseY <= detailLanguageMenuY + menuHeight;
    }

    private void switchTab(SettingsTab tab) {
        if (selectedTab != tab) {
            selectedTab = tab;
            scrollOffset = 0;
            detailLanguageMenuOpen = false;
            rebuildPage();
        }
    }

    private boolean scrollBy(int amount) {
        int next = Math.max(0, Math.min(getMaxScrollOffset(), scrollOffset + amount));
        if (next != scrollOffset) {
            scrollOffset = next;
            rebuildPage();
            return true;
        }

        return false;
    }

    private void clampScrollOffset() {
        scrollOffset = Math.max(0, Math.min(scrollOffset, getMaxScrollOffset()));
    }

    private int getMaxScrollOffset() {
        return Math.max(0, getEntriesForSelectedTab().size() - getMaxVisibleRows());
    }

    private int getMaxVisibleRows() {
        return Math.max(1, (listBottom - listTop) / (ROW_HEIGHT + ROW_GAP));
    }

    private List<ConfigEntry> getEntriesForSelectedTab() {
        List<ConfigEntry> entries = new ArrayList<>();
        switch (selectedTab) {
            case DETAIL_HUD -> {
                entries.add(new ConfigEntry(EntryKind.FEATURE_TOGGLE, "option.shupopo_mod.setting.offhand_hand_visible", "screen.shupopo_mod.settings.desc.offhand_hand_visible", ShupopoFeature.OFFHAND_HAND, null));
                entries.add(new ConfigEntry(EntryKind.FEATURE_TOGGLE, "option.shupopo_mod.setting.detail_hud_enabled", "screen.shupopo_mod.settings.desc.detail_hud_enabled", ShupopoFeature.DETAIL_HUD, null));
                entries.add(new ConfigEntry(EntryKind.DETAIL_HUD_LANGUAGE, "option.shupopo_mod.detail_hud_language", "screen.shupopo_mod.settings.desc.detail_hud_language", null, null));
                entries.add(new ConfigEntry(EntryKind.BACKGROUND_OPACITY, "option.shupopo_mod.detail_hud_background_opacity", "screen.shupopo_mod.settings.desc.detail_hud_background_opacity", ShupopoFeature.DETAIL_HUD, null));
                entries.add(new ConfigEntry(EntryKind.POSITION_X, "option.shupopo_mod.detail_hud_x", "screen.shupopo_mod.settings.desc.detail_hud_x", ShupopoFeature.DETAIL_HUD, null));
                entries.add(new ConfigEntry(EntryKind.POSITION_Y, "option.shupopo_mod.detail_hud_y", "screen.shupopo_mod.settings.desc.detail_hud_y", ShupopoFeature.DETAIL_HUD, null));
                for (DetailHudField field : DetailHudField.values()) {
                    entries.add(new ConfigEntry(EntryKind.DETAIL_FIELD, field.translationKey(), "screen.shupopo_mod.settings.desc.detail_field", null, field));
                }
            }
            case INVENTORY_HUD -> {
                entries.add(new ConfigEntry(EntryKind.FEATURE_TOGGLE, "option.shupopo_mod.setting.inventory_hud_enabled", "screen.shupopo_mod.settings.desc.inventory_hud_enabled", ShupopoFeature.INVENTORY_HUD, null));
                entries.add(new ConfigEntry(EntryKind.BACKGROUND_OPACITY, "option.shupopo_mod.inventory_hud_background_opacity", "screen.shupopo_mod.settings.desc.inventory_hud_background_opacity", ShupopoFeature.INVENTORY_HUD, null));
                entries.add(new ConfigEntry(EntryKind.POSITION_X, "option.shupopo_mod.inventory_hud_x", "screen.shupopo_mod.settings.desc.inventory_hud_x", ShupopoFeature.INVENTORY_HUD, null));
                entries.add(new ConfigEntry(EntryKind.POSITION_Y, "option.shupopo_mod.inventory_hud_y", "screen.shupopo_mod.settings.desc.inventory_hud_y", ShupopoFeature.INVENTORY_HUD, null));
            }
            case BRIGHTNESS -> entries.add(
                    new ConfigEntry(EntryKind.FEATURE_TOGGLE, "option.shupopo_mod.setting.gamma_enabled", "screen.shupopo_mod.settings.desc.gamma_enabled", ShupopoFeature.GAMMA, null)
            );
            case HOTKEYS -> {
                entries.add(new ConfigEntry(EntryKind.HOTKEY, ShupopoFeature.DETAIL_HUD.translationKey(), "screen.shupopo_mod.settings.desc.hotkey_detail_hud", ShupopoFeature.DETAIL_HUD, null));
                entries.add(new ConfigEntry(EntryKind.HOTKEY, ShupopoFeature.INVENTORY_HUD.translationKey(), "screen.shupopo_mod.settings.desc.hotkey_inventory_hud", ShupopoFeature.INVENTORY_HUD, null));
                entries.add(new ConfigEntry(EntryKind.HOTKEY, ShupopoFeature.GAMMA.translationKey(), "screen.shupopo_mod.settings.desc.hotkey_gamma", ShupopoFeature.GAMMA, null));
                entries.add(new ConfigEntry(EntryKind.HOTKEY, ShupopoFeature.OFFHAND_HAND.translationKey(), "screen.shupopo_mod.settings.desc.hotkey_offhand_hand", ShupopoFeature.OFFHAND_HAND, null));
                entries.add(new ConfigEntry(EntryKind.ACTION_HOTKEY, ShupopoFeature.ELYTRA_SWAP.translationKey(), "screen.shupopo_mod.settings.desc.hotkey_elytra_swap", ShupopoFeature.ELYTRA_SWAP, null));
            }
        }
        return entries;
    }

    private void selectFeature(ShupopoFeature feature) {
        selectedFeature = feature;
        syncKeyButtons();
    }

    private void applySelectedKey(InputConstants.Key key) {
        if (selectedFeature == null) {
            return;
        }

        ShupopoKeyBindings.setFeatureKey(selectedFeature, key);
        clearSelectedFeature();
        rebuildPage();
    }

    private void clearSelectedFeature() {
        selectedFeature = null;
    }

    private void syncKeyButtons() {
        for (ShupopoFeature feature : keyButtons.keySet()) {
            Button button = keyButtons.get(feature);
            if (button != null) {
                button.setMessage(buildKeyButtonLabel(feature));
            }
        }
    }

    private boolean isFeatureEnabled(ShupopoFeature feature) {
        DetailHudConfig config = DetailHudConfig.get();
        return switch (feature) {
            case GAMMA -> config.isGammaEnabled();
            case DETAIL_HUD -> config.isDetailHudEnabled();
            case INVENTORY_HUD -> config.isInventoryHudEnabled();
            case OFFHAND_HAND -> config.isOffhandHandVisible();
            case ELYTRA_SWAP -> false;
        };
    }

    private void toggleFeature(ShupopoFeature feature) {
        DetailHudConfig config = DetailHudConfig.get();
        switch (feature) {
            case GAMMA -> config.setGammaEnabled(!config.isGammaEnabled());
            case DETAIL_HUD -> config.setDetailHudEnabled(!config.isDetailHudEnabled());
            case INVENTORY_HUD -> config.setInventoryHudEnabled(!config.isInventoryHudEnabled());
            case OFFHAND_HAND -> config.setOffhandHandVisible(!config.isOffhandHandVisible());
            case ELYTRA_SWAP -> {
            }
        }
    }

    private int getNumericValue(ConfigEntry entry) {
        DetailHudConfig config = DetailHudConfig.get();
        if (entry.kind == EntryKind.BACKGROUND_OPACITY) {
            return entry.feature == ShupopoFeature.DETAIL_HUD
                    ? config.getDetailHudBackgroundOpacity()
                    : config.getInventoryHudBackgroundOpacity();
        }

        if (entry.feature == ShupopoFeature.DETAIL_HUD) {
            return entry.kind == EntryKind.POSITION_X ? config.getDetailHudX() : config.getDetailHudY();
        }

        return entry.kind == EntryKind.POSITION_X ? config.getInventoryHudX() : config.getInventoryHudY();
    }

    private void updateNumericValue(ConfigEntry entry, int value) {
        DetailHudConfig config = DetailHudConfig.get();
        if (entry.kind == EntryKind.BACKGROUND_OPACITY) {
            if (entry.feature == ShupopoFeature.DETAIL_HUD) {
                config.setDetailHudBackgroundOpacity(value);
            } else {
                config.setInventoryHudBackgroundOpacity(value);
            }
            return;
        }

        if (entry.feature == ShupopoFeature.DETAIL_HUD) {
            if (entry.kind == EntryKind.POSITION_X) {
                config.setDetailHudX(value);
            } else {
                config.setDetailHudY(value);
            }
        } else if (entry.kind == EntryKind.POSITION_X) {
            config.setInventoryHudX(value);
        } else {
            config.setInventoryHudY(value);
        }
    }

    private void adjustNumericValue(ConfigEntry entry, int amount) {
        int maximum = entry.kind == EntryKind.BACKGROUND_OPACITY ? 100 : 99999;
        int nextValue = Math.max(0, Math.min(maximum, getNumericValue(entry) + amount));
        updateNumericValue(entry, nextValue);
    }

    private boolean isValidNumericInput(String value, int maximum) {
        if (value.isEmpty()) {
            return true;
        }
        if (!value.chars().allMatch(Character::isDigit)) {
            return false;
        }

        try {
            return Integer.parseInt(value) <= maximum;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private Component buildToggleButtonLabel(String labelKey, boolean enabled) {
        return t(labelKey)
                .copy()
                .append(Component.literal(": "))
                .append(t(enabled
                        ? "screen.shupopo_mod.settings.common.on"
                        : "screen.shupopo_mod.settings.common.off"));
    }

    private Component buildDetailLanguageLabel() {
        DetailHudLanguage language = DetailHudConfig.get().getDetailHudLanguage();
        return t("option.shupopo_mod.detail_hud_language")
                .copy()
                .append(Component.literal(": "))
                .append(t(language.translationKey()))
                .append(Component.literal(" \u25bc"));
    }

    private Component buildValueButtonLabel(String labelKey, Component value, int availableWidth) {
        String text = t(labelKey).getString() + ": " + value.getString();
        if (this.font != null) {
            text = this.font.plainSubstrByWidth(text, Math.max(40, availableWidth));
        }

        return Component.literal(text);
    }

    private Component buildKeyButtonLabel(ShupopoFeature feature) {
        Component keyMessage = buildValueButtonLabel(
                "option.shupopo_mod.hotkey_key",
                ShupopoKeyBindings.getFeatureKeyLabel(feature),
                KEY_WIDTH - 16
        );
        if (selectedFeature == feature) {
            return Component.literal("> ").append(keyMessage).append(Component.literal(" <"));
        }

        return keyMessage;
    }

    private Component buildModeButtonLabel(ShupopoFeature feature) {
        return buildValueButtonLabel(
                "option.shupopo_mod.hotkey_mode",
                t(DetailHudConfig.get().getHotkeyMode(feature).translationKey()),
                MODE_WIDTH - 12
        );
    }

    private Component t(String key, Object... arguments) {
        return ShupopoScreenTranslations.translate(
                DetailHudConfig.get().getSettingsLanguage(),
                key,
                arguments
        );
    }

    private enum SettingsTab {
        DETAIL_HUD("screen.shupopo_mod.settings.tab.detail_hud", "screen.shupopo_mod.detail_hud_settings"),
        INVENTORY_HUD("screen.shupopo_mod.settings.tab.inventory_hud", "screen.shupopo_mod.inventory_hud_settings"),
        BRIGHTNESS("screen.shupopo_mod.settings.tab.brightness", "screen.shupopo_mod.brightness_settings"),
        HOTKEYS("screen.shupopo_mod.settings.tab.hotkeys", "screen.shupopo_mod.settings.hotkey_section");

        private final String translationKey;
        private final String sectionKey;

        SettingsTab(String translationKey, String sectionKey) {
            this.translationKey = translationKey;
            this.sectionKey = sectionKey;
        }
    }

    private enum EntryKind {
        FEATURE_TOGGLE,
        POSITION_X,
        POSITION_Y,
        BACKGROUND_OPACITY,
        DETAIL_FIELD,
        DETAIL_HUD_LANGUAGE,
        HOTKEY,
        ACTION_HOTKEY
    }

    private record ConfigEntry(
            EntryKind kind,
            String labelKey,
            String descriptionKey,
            ShupopoFeature feature,
            DetailHudField field
    ) {
    }

    private record VisibleEntry(ConfigEntry entry, int rowY) {
    }
}
