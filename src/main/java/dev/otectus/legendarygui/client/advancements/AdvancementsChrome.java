package dev.otectus.legendarygui.client.advancements;

import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.Bounds;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.Point;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.ScrollbarGeometry;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.StatusFilter;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Rendering helpers for the unified Advancements window, automatically switching between Dark
 * Stone and clean Vanilla container chrome via {@link dev.otectus.legendarygui.client.theme.LegendaryGuiTheme}.
 */
public final class AdvancementsChrome {
    private static final ResourceLocation WIDGETS_LOCATION =
            new ResourceLocation("minecraft", "textures/gui/advancements/widgets.png");

    private AdvancementsChrome() {}

    public static void drawWindowFrame(GuiGraphics graphics, Bounds b, boolean darkStone) {
        LegendaryGuiChrome.drawOuterSlab(graphics, b.winX(), b.winY(), b.winW(), b.winH());
        if (!b.sidebarCollapsed()) {
            LegendaryGuiChrome.drawWell(graphics, b.sidebarWellX(), b.sidebarWellY(), b.sidebarWellW(), b.sidebarWellH(), darkStone);
        }
        LegendaryGuiChrome.drawWell(graphics, b.canvasWellX(), b.canvasWellY(), b.canvasWellW(), b.canvasWellH(), darkStone);
    }

    public static void drawIconButton(
            GuiGraphics graphics, int x, int y, int size,
            boolean hovered, boolean activeAccent, boolean darkStone) {
        LegendaryGuiChrome.drawIconButton(graphics, x, y, size, hovered, activeAccent, darkStone);
    }

    public static void drawCollapseIcon(GuiGraphics graphics, int x, int y, boolean collapsed, boolean hovered, boolean darkStone) {
        int c = iconColor(hovered, false, darkStone);
        int cy = y + 7;
        if (collapsed) {
            drawRightChevron(graphics, x + 4, cy, c);
            drawRightChevron(graphics, x + 8, cy, c);
        } else {
            drawLeftChevron(graphics, x + 6, cy, c);
            drawLeftChevron(graphics, x + 10, cy, c);
        }
    }

    public static void drawFilterIcon(GuiGraphics graphics, int x, int y, StatusFilter filter, boolean hovered, boolean darkStone) {
        switch (filter) {
            case ALL -> {
                int c = iconColor(hovered, false, darkStone);
                graphics.fill(x + 4, y + 4, x + 12, y + 6, c);
                graphics.fill(x + 4, y + 7, x + 12, y + 9, c);
                graphics.fill(x + 4, y + 10, x + 12, y + 12, c);
            }
            case INCOMPLETE -> {
                int c = hovered ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0)
                        : (darkStone ? 0xFFE6B84C : 0xFFFFD860);
                graphics.fill(x + 4, y + 4, x + 12, y + 5, c);
                graphics.fill(x + 4, y + 11, x + 12, y + 12, c);
                graphics.fill(x + 4, y + 5, x + 5, y + 11, c);
                graphics.fill(x + 11, y + 5, x + 12, y + 11, c);
                graphics.fill(x + 7, y + 7, x + 9, y + 9, c);
            }
            case COMPLETED -> {
                int c = hovered ? 0xFFA2F08C : LegendaryGuiPalette.COMPLETE_GREEN;
                graphics.fill(x + 3, y + 8, x + 5, y + 10, c);
                graphics.fill(x + 5, y + 9, x + 7, y + 11, c);
                graphics.fill(x + 6, y + 10, x + 8, y + 12, c);
                graphics.fill(x + 7, y + 8, x + 9, y + 10, c);
                graphics.fill(x + 9, y + 6, x + 11, y + 8, c);
                graphics.fill(x + 11, y + 4, x + 13, y + 6, c);
            }
        }
    }

    public static void drawCenterIcon(GuiGraphics graphics, int x, int y, boolean hovered, boolean darkStone) {
        int c = iconColor(hovered, false, darkStone);
        graphics.fill(x + 7, y + 3, x + 9, y + 6, c);
        graphics.fill(x + 7, y + 10, x + 9, y + 13, c);
        graphics.fill(x + 3, y + 7, x + 6, y + 9, c);
        graphics.fill(x + 10, y + 7, x + 13, y + 9, c);
        graphics.fill(x + 7, y + 7, x + 9, y + 9, darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : c);
    }

    public static void drawSearchField(
            GuiGraphics graphics, Font font, Bounds b,
            String query, boolean focused, boolean hoveredClear,
            boolean darkStone, long nowMillis) {
        if (b.sidebarCollapsed() || b.searchW() <= 0) return;

        int sx = b.searchX();
        int sy = b.searchY();
        int sw = b.searchW();
        int sh = b.searchH();

        graphics.fill(sx + 1, sy + 1, sx + sw - 1, sy + sh - 1, darkStone ? 0xFF14110E : 0xFF1A1A1A);
        if (darkStone) {
            LegendaryGuiChrome.drawOutline(graphics, sx, sy, sw, sh,
                    focused ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : LegendaryGuiPalette.DARK_OUTLINE);
            if (!focused) {
                LegendaryGuiChrome.drawBevel(graphics, sx + 1, sy + 1, sw - 2, sh - 2,
                        LegendaryGuiPalette.DARK_BEVEL_DARK, LegendaryGuiPalette.DARK_BEVEL_LIGHT);
            }
        } else {
            LegendaryGuiChrome.drawOutline(graphics, sx, sy, sw, sh, focused ? 0xFFFFFFFF : 0xFF555555);
        }

        drawSearchGlass(graphics, sx + 4, sy + 4,
                focused ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF) : 0xFF9E9481);

        int clearSize = AdvancementsLayout.CLEAR_BTN_SIZE;
        int clearX = sx + sw - clearSize - 3;
        int clearY = sy + (sh - clearSize) / 2;
        boolean hasQuery = query != null && !query.isEmpty();

        int textStartX = sx + 13;
        int textMaxW = hasQuery ? Math.max(8, clearX - textStartX - 2) : Math.max(8, sx + sw - textStartX - 4);
        int textY = sy + (sh - font.lineHeight) / 2 + 1;

        if (!hasQuery) {
            String placeholder = clipRight(font,
                    Component.translatable("gui.legendarygui.advancements.search").getString(), textMaxW);
            graphics.drawString(font, placeholder, textStartX, textY, 0xFF7D7463, false);
            if (focused && (nowMillis / 500L) % 2L == 0L) {
                graphics.fill(textStartX, textY - 1, textStartX + 1, textY + font.lineHeight - 1,
                        darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF);
            }
        } else {
            String visible = clipLeftForInput(font, query, textMaxW);
            graphics.drawString(font, visible, textStartX, textY, darkStone ? 0xFFEAE2D0 : 0xFFFFFFFF, false);
            if (focused && (nowMillis / 500L) % 2L == 0L) {
                int caretX = textStartX + font.width(visible);
                if (caretX < textStartX + textMaxW + 1) {
                    graphics.fill(caretX, textY - 1, caretX + 1, textY + font.lineHeight - 1,
                            darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF);
                }
            }
            if (hoveredClear) {
                graphics.fill(clearX, clearY, clearX + clearSize, clearY + clearSize, 0x33F2D27A);
            }
            drawClearX(graphics, clearX + 2, clearY + 2,
                    hoveredClear ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF) : 0xFFA89F8D);
        }
    }

    public static void drawHeaderTitle(
            GuiGraphics graphics, Font font, Bounds b,
            ItemStack icon, Component title,
            int completedCount, int totalCount,
            boolean darkStone) {
        int tx = b.titleAreaX();
        int ty = b.headerY();
        int tw = b.titleAreaW();
        int th = AdvancementsLayout.HEADER_HEIGHT;

        if (tw < 20) return;

        int textX = tx + 2;
        if (icon != null && !icon.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(tx + 1.0F, ty + 2.0F, 0.0F);
            graphics.pose().scale(0.75F, 0.75F, 1.0F);
            graphics.renderFakeItem(icon, 0, 0);
            graphics.pose().popPose();
            textX = tx + 16;
        }

        String countText = totalCount > 0 ? (completedCount + "/" + totalCount) : "";
        int countW = countText.isEmpty() ? 0 : font.width(countText);
        int titleAvailW = Math.max(8, tw - (textX - tx) - (countW > 0 ? countW + 8 : 2));

        String rawTitle = title == null ? Component.translatable("gui.advancements").getString() : title.getString();
        String clippedTitle = clipRight(font, rawTitle, titleAvailW);
        int titleColor = darkStone ? (0xFF000000 | LegendaryGuiPalette.TEXT_TITLE_RGB) : LegendaryGuiPalette.VANILLA_TEXT_TITLE;
        int countColor = (totalCount > 0 && completedCount >= totalCount)
                ? (darkStone ? LegendaryGuiPalette.COMPLETE_GREEN : 0xFF2B7A2B)
                : (darkStone ? 0xFFB8AD99 : LegendaryGuiPalette.VANILLA_TEXT_MUTED);
        int textY = ty + (th - font.lineHeight) / 2;

        graphics.drawString(font, clippedTitle, textX, textY, titleColor, darkStone);
        if (!countText.isEmpty() && tw - (textX - tx) > countW + 24) {
            graphics.drawString(font, countText, tx + tw - countW - 2, textY, countColor, darkStone);
        }

        if (totalCount > 0 && tw > 12) {
            int barY = ty + th - 2;
            graphics.fill(tx + 1, barY, tx + tw - 1, barY + 1, darkStone ? 0x88241F1A : 0x66404040);
            float pct = Mth.clamp((float) completedCount / (float) totalCount, 0.0F, 1.0F);
            int fillW = Math.round((tw - 2) * pct);
            if (fillW > 0) {
                int barColor = completedCount >= totalCount
                        ? LegendaryGuiPalette.COMPLETE_GREEN
                        : (darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFF4CAF50);
                graphics.fill(tx + 1, barY, tx + 1 + fillW, barY + 1, barColor);
            }
        }
    }

    public static void drawSidebarRow(
            GuiGraphics graphics, Font font,
            int x, int y, int w,
            ItemStack icon, Component title,
            int completedCount, int totalCount, int matchCount, boolean searching,
            boolean selected, boolean hovered, boolean darkStone) {
        int h = AdvancementsLayout.ROW_HEIGHT;
        if (selected) {
            if (darkStone) {
                graphics.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF3B3227, 0xFF2D261D);
                LegendaryGuiChrome.drawOutline(graphics, x, y, w, h - 1, LegendaryGuiPalette.DARK_GOLD_ACCENT);
                graphics.fill(x + 1, y + 1, x + 3, y + h - 2, LegendaryGuiPalette.DARK_GOLD_BRIGHT);
            } else {
                graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF474747);
                LegendaryGuiChrome.drawOutline(graphics, x, y, w, h - 1, 0xFFD0D0D0);
                graphics.fill(x + 1, y + 1, x + 3, y + h - 2, 0xFFFFFFFF);
            }
        } else if (hovered) {
            graphics.fill(x + 1, y + 1, x + w - 1, y + h - 2, darkStone ? 0x33F2D27A : 0x26FFFFFF);
            if (darkStone) {
                LegendaryGuiChrome.drawOutline(graphics, x, y, w, h - 1, 0x778C6420);
            }
        }

        if (icon != null && !icon.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(x + 4.0F, y + 3.0F, 0.0F);
            graphics.pose().scale(0.75F, 0.75F, 1.0F);
            graphics.renderFakeItem(icon, 0, 0);
            graphics.pose().popPose();
        }

        boolean done = totalCount > 0 && completedCount >= totalCount;
        String badge = searching
                ? ("+" + matchCount)
                : (done ? "\u2714" : (completedCount + "/" + totalCount));
        if (done && !searching && !hasGlyph(font, '\u2714')) {
            badge = completedCount + "/" + totalCount;
        }
        float badgeScale = 0.75F;
        int badgeW = Math.ceil(font.width(badge) * badgeScale) > 0
                ? (int) Math.ceil(font.width(badge) * badgeScale) : 0;

        int textLeft = x + 18;
        int textRight = x + w - 4 - (badgeW > 0 ? badgeW + 3 : 0);
        int titleMaxW = Math.max(8, textRight - textLeft);
        String clipped = clipRight(font, title == null ? "" : title.getString(), titleMaxW);

        int titleColor;
        if (selected) {
            titleColor = darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFFF;
        } else if (hovered) {
            titleColor = darkStone ? 0xFFEAE2D0 : 0xFFFFFFFF;
        } else {
            titleColor = darkStone ? 0xFFD5CCB8 : 0xFFDCDCDC;
        }
        graphics.drawString(font, clipped, textLeft, y + 5, titleColor, false);

        if (!badge.isEmpty()) {
            int badgeColor = searching
                    ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFF80)
                    : (done ? LegendaryGuiPalette.COMPLETE_GREEN : (darkStone ? 0xFF9A907D : 0xFFAAAAAA));
            graphics.pose().pushPose();
            graphics.pose().translate(x + w - 3 - font.width(badge) * badgeScale, y + 6.0F, 0.0F);
            graphics.pose().scale(badgeScale, badgeScale, 1.0F);
            graphics.drawString(font, badge, 0, 0, badgeColor, false);
            graphics.pose().popPose();
        }

        if (totalCount > 0) {
            int barX = x + 4;
            int barW = Math.max(4, w - 8);
            int barY = y + h - 3;
            graphics.fill(barX, barY, barX + barW, barY + 1, 0xFF14110E);
            int fillW = Math.round(barW * Mth.clamp((float) completedCount / (float) totalCount, 0.0F, 1.0F));
            if (fillW > 0) {
                graphics.fill(barX, barY, barX + fillW, barY + 1,
                        done ? LegendaryGuiPalette.COMPLETE_GREEN : (selected ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFB08432));
            }
        }
    }

    public static void drawSidebarScrollbar(
            GuiGraphics graphics, ScrollbarGeometry geo, int scrollPx, boolean hovered, boolean darkStone) {
        if (geo.maxScroll() <= 0) return;
        if (darkStone) {
            LegendaryGuiChrome.drawScrollTrack(graphics, geo.trackX(), geo.trackY(), geo.trackW(), geo.trackH());
        } else {
            graphics.fill(geo.trackX(), geo.trackY(), geo.trackX() + geo.trackW(), geo.trackY() + geo.trackH(), 0x88141414);
        }
        int thumbY = AdvancementsLayout.computeThumbY(geo, scrollPx);
        if (darkStone) {
            LegendaryGuiChrome.drawScrollThumb(graphics, geo.trackX(), thumbY, geo.trackW(), geo.thumbH(), hovered);
        } else {
            graphics.fill(geo.trackX(), thumbY, geo.trackX() + geo.trackW(), thumbY + geo.thumbH(),
                    hovered ? 0xFFD0D0D0 : 0xFF888888);
        }
    }

    public static void drawZoomPill(
            GuiGraphics graphics, Font font, Bounds b, double zoom, boolean hovered, boolean darkStone) {
        String label = Math.round(zoom * 100.0D) + "%";
        int lw = font.width(label);
        int pw = lw + 8;
        int ph = 13;
        int px = b.canvasX() + b.canvasW() - pw - 4;
        int py = b.canvasY() + b.canvasH() - ph - 4;

        graphics.fill(px + 1, py + 1, px + pw - 1, py + ph - 1, darkStone ? 0xD8201C18 : 0xD81C1C1C);
        LegendaryGuiChrome.drawOutline(graphics, px, py, pw, ph,
                hovered ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF)
                        : (darkStone ? LegendaryGuiPalette.DARK_GOLD_ACCENT : 0xFF666666));
        graphics.drawString(font, label, px + 4, py + 2,
                hovered ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFFF)
                        : (darkStone ? 0xFFEAE2D0 : 0xFFDDDDDD), false);
    }

    public static boolean containsZoomPill(Bounds b, Font font, double zoom, double mx, double my) {
        if (Math.abs(zoom - AdvancementsLayout.DEFAULT_ZOOM) <= 0.01D) return false;
        String label = Math.round(zoom * 100.0D) + "%";
        int pw = font.width(label) + 8;
        int ph = 13;
        int px = b.canvasX() + b.canvasW() - pw - 4;
        int py = b.canvasY() + b.canvasH() - ph - 4;
        return mx >= px && mx < px + pw && my >= py && my < py + ph;
    }

    public static void drawAdvancementDetailCard(
            GuiGraphics graphics, Font font,
            int nodeScreenX, int nodeScreenY, int nodeScreenW, int nodeScreenH,
            int screenW, int screenH,
            Advancement advancement, DisplayInfo display, AdvancementProgress progress,
            boolean darkStone) {
        if (display == null) return;

        boolean done = progress != null && progress.isDone();
        float pct = progress == null ? 0.0F : Mth.clamp(progress.getPercent(), 0.0F, 1.0F);
        String progressText = progress == null ? null : progress.getProgressText();
        boolean showProgressBar = advancement.getMaxCriteraRequired() > 1
                || (progressText != null && !progressText.isEmpty());

        int maxCardW = Math.min(204, Math.max(132, screenW - 24));
        int innerTextW = maxCardW - 14;
        int titleAvailW = innerTextW - 32;

        Component rawTitle = display.getTitle();
        MutableComponent coloredTitle = rawTitle.copy().withStyle(display.getFrame().getChatColor());
        List<FormattedCharSequence> titleLines = font.split(coloredTitle, Math.max(60, titleAvailW));

        String statusText = done
                ? Component.translatable("gui.legendarygui.advancements.status.completed").getString()
                : (pct > 0.0F
                        ? Component.translatable("gui.legendarygui.advancements.status.in_progress").getString()
                        : Component.translatable("gui.legendarygui.advancements.status.incomplete").getString());
        String sep = hasGlyph(font, '\u2022') ? " \u2022 " : " - ";
        Component subtitle = Component.literal(display.getFrame().getDisplayName().getString() + sep + statusText);

        List<FormattedCharSequence> descLines = font.split(display.getDescription(), Math.max(80, innerTextW));

        int measuredW = 42 + font.width(subtitle);
        for (FormattedCharSequence line : titleLines) {
            measuredW = Math.max(measuredW, 42 + font.width(line));
        }
        for (FormattedCharSequence line : descLines) {
            measuredW = Math.max(measuredW, 14 + font.width(line));
        }
        int cardW = Math.max(128, Math.min(maxCardW, measuredW));

        int titleBlockH = Math.max(26, titleLines.size() * font.lineHeight + font.lineHeight + 3);
        int headerH = 8 + titleBlockH + 4;
        int dividerYOffset = headerH;

        int bodyH = descLines.isEmpty() ? 0 : (4 + descLines.size() * font.lineHeight + 4);
        int progressH = showProgressBar ? 16 : 0;
        int cardH = Math.max(38, headerH + bodyH + progressH + (descLines.isEmpty() && !showProgressBar ? 2 : 4));

        Point pos = AdvancementsLayout.clampCardPosition(
                nodeScreenX, nodeScreenY, nodeScreenW, nodeScreenH,
                cardW, cardH, screenW, screenH);
        int cx = pos.x();
        int cy = pos.y();

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 350.0F);

        if (darkStone) {
            LegendaryGuiChrome.drawModalCard(graphics, cx, cy, cardW, cardH, cy + dividerYOffset);
        } else {
            graphics.fill(cx, cy, cx + cardW, cy + cardH, 0xF2121016);
            LegendaryGuiChrome.drawOutline(graphics, cx, cy, cardW, cardH, 0xFF000000);
            LegendaryGuiChrome.drawOutline(graphics, cx + 1, cy + 1, cardW - 2, cardH - 2,
                    done ? 0xFFAA8822 : 0xFF5050AA);
            if (!descLines.isEmpty() || showProgressBar) {
                graphics.fill(cx + 3, cy + dividerYOffset, cx + cardW - 3, cy + dividerYOffset + 1, 0x885050AA);
            }
        }

        int frameY = 128 + (done ? 0 : 26);
        graphics.blit(WIDGETS_LOCATION, cx + 6, cy + 6, display.getFrame().getTexture(), frameY, 26, 26);
        graphics.renderFakeItem(display.getIcon(), cx + 11, cy + 11);

        int textX = cx + 36;
        int lineY = cy + 7;
        for (FormattedCharSequence line : titleLines) {
            graphics.drawString(font, line, textX, lineY, 0xFFFFFFFF, true);
            lineY += font.lineHeight;
        }
        int statusColor = done ? LegendaryGuiPalette.COMPLETE_GREEN
                : (pct > 0.0F ? (darkStone ? 0xFFE6B84C : 0xFFFFD860) : 0xFF9A9488);
        graphics.drawString(font, subtitle, textX, lineY + 1, statusColor, true);

        int descY = cy + dividerYOffset + 5;
        int descColor = darkStone ? 0xFFD5CCB8 : 0xFFCCCCCC;
        for (FormattedCharSequence line : descLines) {
            graphics.drawString(font, line, cx + 7, descY, descColor, false);
            descY += font.lineHeight;
        }

        if (showProgressBar) {
            int barY = cy + cardH - 13;
            int barW = cardW - 14;
            int pctTextW = progressText == null ? 0 : font.width(progressText);
            int trackW = pctTextW > 0 ? Math.max(30, barW - pctTextW - 6) : barW;

            graphics.fill(cx + 7, barY + 1, cx + 7 + trackW, barY + 6, 0xFF14110E);
            LegendaryGuiChrome.drawOutline(graphics, cx + 6, barY, trackW + 2, 7,
                    darkStone ? LegendaryGuiPalette.DARK_BEVEL_DARK : 0xFF555555);
            int fillW = Math.round(trackW * pct);
            if (fillW > 0) {
                graphics.fill(cx + 7, barY + 1, cx + 7 + fillW, barY + 6,
                        done ? LegendaryGuiPalette.COMPLETE_GREEN
                                : (darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFF55CC55));
            }
            if (progressText != null && !progressText.isEmpty()) {
                graphics.drawString(font, progressText, cx + 7 + trackW + 5, barY - 1,
                        done ? LegendaryGuiPalette.COMPLETE_GREEN : (darkStone ? 0xFFEAE2D0 : 0xFFFFFFFF), true);
            }
        }

        graphics.pose().popPose();
    }

    public static void drawTooltipAt(GuiGraphics graphics, Font font, List<Component> lines, int mouseX, int mouseY) {
        LegendaryGuiChrome.drawTooltipAt(graphics, font, lines, mouseX, mouseY);
    }

    public static String clipRight(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) return "";
        if (font.width(text) <= maxWidth) return text;
        int ellipsisW = font.width("...");
        if (maxWidth <= ellipsisW) return "";
        int end = text.length();
        while (end > 0 && font.width(text.substring(0, end)) + ellipsisW > maxWidth) {
            end--;
        }
        return text.substring(0, end) + "...";
    }

    private static String clipLeftForInput(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) return "";
        if (font.width(text) <= maxWidth) return text;
        int start = 0;
        while (start < text.length() && font.width(text.substring(start)) > maxWidth) {
            start++;
        }
        return text.substring(start);
    }

    private static boolean hasGlyph(Font font, char ch) {
        return font.width(String.valueOf(ch)) > 0;
    }

    private static int iconColor(boolean hovered, boolean accent, boolean darkStone) {
        if (hovered) return darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0;
        if (accent) return darkStone ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : 0xFFFFFFFF;
        return darkStone ? 0xFFEAE2D0 : 0xFFE0E0E0;
    }

    private static void drawLeftChevron(GuiGraphics graphics, int tipX, int midY, int color) {
        graphics.fill(tipX, midY, tipX + 1, midY + 2, color);
        graphics.fill(tipX + 1, midY - 1, tipX + 2, midY + 1, color);
        graphics.fill(tipX + 1, midY + 1, tipX + 2, midY + 3, color);
        graphics.fill(tipX + 2, midY - 2, tipX + 3, midY, color);
        graphics.fill(tipX + 2, midY + 2, tipX + 3, midY + 4, color);
    }

    private static void drawRightChevron(GuiGraphics graphics, int tipX, int midY, int color) {
        graphics.fill(tipX, midY, tipX + 1, midY + 2, color);
        graphics.fill(tipX - 1, midY - 1, tipX, midY + 1, color);
        graphics.fill(tipX - 1, midY + 1, tipX, midY + 3, color);
        graphics.fill(tipX - 2, midY - 2, tipX - 1, midY, color);
        graphics.fill(tipX - 2, midY + 2, tipX - 1, midY + 4, color);
    }

    private static void drawSearchGlass(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x + 1, y, x + 4, y + 1, color);
        graphics.fill(x + 1, y + 4, x + 4, y + 5, color);
        graphics.fill(x, y + 1, x + 1, y + 4, color);
        graphics.fill(x + 4, y + 1, x + 5, y + 4, color);
        graphics.fill(x + 4, y + 4, x + 6, y + 6, color);
        graphics.fill(x + 5, y + 5, x + 7, y + 7, color);
    }

    private static void drawClearX(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x, y, x + 1, y + 1, color);
        graphics.fill(x + 4, y, x + 5, y + 1, color);
        graphics.fill(x + 1, y + 1, x + 2, y + 2, color);
        graphics.fill(x + 3, y + 1, x + 4, y + 2, color);
        graphics.fill(x + 2, y + 2, x + 3, y + 3, color);
        graphics.fill(x + 1, y + 3, x + 2, y + 4, color);
        graphics.fill(x + 3, y + 3, x + 4, y + 4, color);
        graphics.fill(x, y + 4, x + 1, y + 5, color);
        graphics.fill(x + 4, y + 4, x + 5, y + 5, color);
    }
}
