package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public final class DetailHudHooks {
    private static final int BOX_PADDING = 6;
    private static final int TITLE_GAP = 5;
    private static final int SECTION_GAP = 8;
    private static final int HEADER_COLOR = 0xFFF6E7A1;
    private static final int SECTION_COLOR = 0xFFBFE3FF;
    private static final int TEXT_COLOR = 0xFFEDEDED;
    private static boolean enabled = DetailHudConfig.get().isDetailHudEnabled();
    private static HotkeyMode lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.DETAIL_HUD);

    private DetailHudHooks() {
    }

    public static void initialize() {
        enabled = DetailHudConfig.get().isDetailHudEnabled();
        lastMode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.DETAIL_HUD);
        HudRenderCallback.EVENT.register((graphics, tickDelta) -> render(Minecraft.getInstance(), graphics));
    }

    public static void tick(Minecraft client) {
        HotkeyMode mode = DetailHudConfig.get().getHotkeyMode(ShupopoFeature.DETAIL_HUD);
        if (mode != lastMode) {
            enabled = mode == HotkeyMode.HOLD
                    ? ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.DETAIL_HUD)
                    : DetailHudConfig.get().isDetailHudEnabled();
            lastMode = mode;
        }

        if (mode == HotkeyMode.HOLD) {
            enabled = ShupopoKeyBindings.isFeatureDown(client, ShupopoFeature.DETAIL_HUD);
            return;
        }

        enabled = DetailHudConfig.get().isDetailHudEnabled();
        if (ShupopoKeyBindings.consumeFeatureClick(client, ShupopoFeature.DETAIL_HUD)) {
            enabled = !enabled;
            DetailHudConfig.get().setDetailHudEnabled(enabled);
            showStatus(
                    client,
                    localizedComponent(
                            client,
                            "message.shupopo_mod.detail_hud_status",
                            localized(client, enabled ? "options.on" : "options.off")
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

    public static int getBoxHeight(Minecraft client) {
        if (!isActive(client)) {
            return 0;
        }

        Font font = client.font;
        return calculateBoxHeight(font, buildDetailLines(client)) + SECTION_GAP;
    }

    public static int getBoxWidth(Minecraft client) {
        if (!isActive(client)) {
            return 0;
        }

        Font font = client.font;
        List<String> detailLines = buildDetailLines(client);
        return Math.max(HudRenderUtils.maxLineWidth(font, detailLines), font.width(detailTitle(client))) + BOX_PADDING * 2;
    }

    private static void render(Minecraft client, GuiGraphics graphics) {
        if (!isActive(client)) {
            return;
        }

        Font font = client.font;
        List<String> detailLines = buildDetailLines(client);
        int boxWidth = getBoxWidth(client);
        int boxHeight = calculateBoxHeight(font, detailLines);
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        DetailHudConfig config = DetailHudConfig.get();
        int x = clampPosition(config.getDetailHudX(), screenWidth, boxWidth);
        int y = clampPosition(config.getDetailHudY(), screenHeight, boxHeight);
        int backgroundOpacity = config.getDetailHudBackgroundOpacity();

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
        graphics.drawString(font, detailTitle(client), startX, currentY, HEADER_COLOR, true);
        currentY += font.lineHeight + TITLE_GAP;
        graphics.drawString(
                font,
                localizedComponent(client, "hud.shupopo_mod.detail.section"),
                startX,
                currentY,
                SECTION_COLOR,
                false
        );
        currentY += font.lineHeight;

        for (String line : detailLines) {
            graphics.drawString(font, line, startX, currentY, TEXT_COLOR, false);
            currentY += font.lineHeight;
        }
    }

    private static int calculateBoxHeight(Font font, List<String> detailLines) {
        return BOX_PADDING * 2
                + font.lineHeight
                + TITLE_GAP
                + font.lineHeight
                + detailLines.size() * font.lineHeight;
    }

    private static int clampPosition(int position, int screenSize, int contentSize) {
        return Math.max(0, Math.min(position, Math.max(0, screenSize - contentSize)));
    }

    private static List<String> buildDetailLines(Minecraft client) {
        List<String> lines = new ArrayList<>();
        DetailHudConfig config = DetailHudConfig.get();

        for (DetailHudField field : DetailHudField.values()) {
            if (!config.isFieldEnabled(field)) {
                continue;
            }

            String line = buildLine(field, client);
            if (line != null && !line.isEmpty()) {
                lines.add(line);
            }
        }

        if (lines.isEmpty()) {
            lines.add(localized(client, "hud.shupopo_mod.detail.none"));
        }

        return lines;
    }

    private static String buildLine(DetailHudField field, Minecraft client) {
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        long dayTime = client.level.getDayTime();

        return switch (field) {
            case PLAYER -> withValue(client, field, client.player.getName().getString());
            case POSITION -> withValue(client, field, String.format(Locale.ROOT, "%.2f, %.2f, %.2f", x, y, z));
            case FACING -> withValue(client, field, localizedDirection(client, client.player.getDirection()));
            case ROTATION -> withValue(
                    client,
                    field,
                    localized(
                            client,
                            "hud.shupopo_mod.detail.rotation_value",
                            String.format(Locale.ROOT, "%.2f", Mth.wrapDegrees(client.player.getYRot())),
                            String.format(Locale.ROOT, "%.2f", client.player.getXRot())
                    )
            );
            case SPEED -> withValue(
                    client,
                    field,
                    localized(
                            client,
                            "hud.shupopo_mod.detail.speed_value",
                            String.format(Locale.ROOT, "%.2f", getMovementSpeed(client))
                    )
            );
            case BIOME -> withValue(client, field, formatBiome(client));
            case HEALTH -> withValue(client, field, Math.round(client.player.getHealth()) + " / " + Math.round(client.player.getMaxHealth()));
            case HUNGER -> withValue(client, field, Integer.toString(client.player.getFoodData().getFoodLevel()));
            case ARMOR -> withValue(client, field, Integer.toString(client.player.getArmorValue()));
            case XP -> withValue(
                    client,
                    field,
                    client.player.experienceLevel + " (" + Math.round(client.player.experienceProgress * 100.0F) + "%)"
            );
            case DAYS_ELAPSED -> withValue(client, field, Long.toString(dayTime / 24000L));
            case TIME -> withValue(client, field, Long.toString(dayTime % 24000L));
            case DAY_CYCLE_TIME -> withValue(client, field, formatDayCycleTime(dayTime));
            case LIGHT -> withValue(
                    client,
                    field,
                    localized(
                            client,
                            "hud.shupopo_mod.detail.light_value",
                            client.level.getBrightness(LightLayer.BLOCK, client.player.blockPosition()),
                            client.level.getBrightness(LightLayer.SKY, client.player.blockPosition())
                    )
            );
            case MAIN_HAND -> withValue(client, field, currentMainHandItem(client));
            case BRIGHTNESS -> withValue(
                    client,
                    field,
                    localized(client, GammaToggleHooks.isEnabled() ? "options.on" : "options.off")
            );
        };
    }

    private static String withValue(Minecraft client, DetailHudField field, String value) {
        return localized(client, field.translationKey()) + ": " + value;
    }

    private static String formatBiome(Minecraft client) {
        return client.level.getBiome(client.player.blockPosition())
                .unwrapKey()
                .map(key -> {
                    String translationKey = key.identifier().toLanguageKey("biome");
                    String translated = localized(client, translationKey);
                    return translated.equals(translationKey)
                            ? humanizeKey(key.identifier().toString())
                            : translated;
                })
                .orElse(localized(client, "hud.shupopo_mod.detail.unknown"));
    }

    private static String currentMainHandItem(Minecraft client) {
        ItemStack stack = client.player.getMainHandItem();
        return stack.isEmpty()
                ? localized(client, "hud.shupopo_mod.detail.empty")
                : stack.getHoverName().getString();
    }

    private static double getMovementSpeed(Minecraft client) {
        Vec3 deltaMovement = client.player.getDeltaMovement();
        return deltaMovement.horizontalDistance() * 20.0D;
    }

    private static String formatDayCycleTime(long dayTime) {
        long ticks = dayTime % 24000L;
        long totalMinutes = (ticks + 6000L) % 24000L * 60L / 1000L;
        long hours = totalMinutes / 60L;
        long minutes = totalMinutes % 60L;
        return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
    }

    private static String localizedDirection(Minecraft client, Direction direction) {
        return switch (direction) {
            case DOWN -> localized(client, "hud.shupopo_mod.direction.down");
            case UP -> localized(client, "hud.shupopo_mod.direction.up");
            case NORTH -> localized(client, "hud.shupopo_mod.direction.north");
            case SOUTH -> localized(client, "hud.shupopo_mod.direction.south");
            case WEST -> localized(client, "hud.shupopo_mod.direction.west");
            case EAST -> localized(client, "hud.shupopo_mod.direction.east");
        };
    }

    private static Component detailTitle(Minecraft client) {
        return localizedComponent(client, "hud.shupopo_mod.detail.title");
    }

    private static Component localizedComponent(Minecraft client, String key, Object... arguments) {
        return ShupopoScreenTranslations.translate(
                DetailHudConfig.get().getDetailHudLanguage().resolve(client),
                key,
                arguments
        );
    }

    private static String localized(Minecraft client, String key, Object... arguments) {
        return localizedComponent(client, key, arguments).getString();
    }

    private static String humanizeKey(String value) {
        String path = value;
        int namespaceSeparator = value.indexOf(':');
        if (namespaceSeparator >= 0 && namespaceSeparator + 1 < value.length()) {
            path = value.substring(namespaceSeparator + 1);
        }

        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            if (builder.length() > 0) {
                builder.append(' ');
            }

            builder.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }

        return builder.length() == 0 ? path : builder.toString();
    }

    private static void showStatus(Minecraft client, Component message) {
        if (client.player != null) {
            client.player.displayClientMessage(message, true);
        }
    }
}
