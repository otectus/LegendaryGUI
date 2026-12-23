package dev.otectus.legendarygui.client.theme;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * Shared 9-sliced container slabs, recessed wells, modal cards, icon buttons, scrollbars,
 * and helper drawing primitives used across all unified Legendary GUI interfaces.
 */
public final class LegendaryGuiChrome {
    private static final ResourceLocation DEMO_BACKGROUND =
            new ResourceLocation("minecraft", "textures/gui/demo_background.png");
    private static final int DEMO_TEX_W = 248;
    private static final int DEMO_TEX_H = 166;
    private static final int DEMO_CORNER = 10;

    private LegendaryGuiChrome() {}

    /**
     * Draws the outer 9-sliced container slab ({@code demo_background.png}), automatically matching
     * vanilla or any active GUI resource pack (including Stoneborn / Runecraft Textures).
     */
    public static void drawOuterSlab(GuiGraphics graphics, int x, int y, int w, int h) {
        blitNineSlice256(graphics, DEMO_BACKGROUND, x, y, w, h, 0, 0, DEMO_TEX_W, DEMO_TEX_H, DEMO_CORNER);
    }

    /**
     * Draws a recessed inner content well inside a unified container slab.
     */
    public static void drawWell(GuiGraphics graphics, int x, int y, int w, int h, boolean darkStone) {
        if (w <= 2 || h <= 2) return;
        if (darkStone) {
            graphics.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1,
                    LegendaryGuiPalette.DARK_WELL_TOP, LegendaryGuiPalette.DARK_WELL_BOT);
            drawBevel(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE, LegendaryGuiPalette.DARK_BEVEL_LIGHT);
            graphics.fill(x + 1, y + 1, x + w - 1, y + 2, 0x770C0B09);
            graphics.fill(x + 1, y + 2, x + 2, y + h - 1, 0x770C0B09);
        } else {
            graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, LegendaryGuiPalette.VANILLA_WELL_BG);
            drawBevel(graphics, x, y, w, h, LegendaryGuiPalette.VANILLA_BEVEL_DARK, LegendaryGuiPalette.VANILLA_BEVEL_LIGHT);
        }
    }

    /**
     * Draws just the beveled border frame around an externally painted viewport (such as maps or
     * skill-tree canvases rendered with their own texture inside a scissor rect).
     */
    public static void drawWellBorder(GuiGraphics graphics, int x, int y, int w, int h, boolean darkStone) {
        if (w <= 2 || h <= 2) return;
        if (darkStone) {
            drawBevel(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE, LegendaryGuiPalette.DARK_BEVEL_LIGHT);
            graphics.fill(x + 1, y + 1, x + w - 1, y + 2, 0x660C0B09);
            graphics.fill(x + 1, y + 2, x + 2, y + h - 1, 0x660C0B09);
        } else {
            drawBevel(graphics, x, y, w, h, LegendaryGuiPalette.VANILLA_BEVEL_DARK, LegendaryGuiPalette.VANILLA_BEVEL_LIGHT);
        }
    }

    public static void drawIconButton(
            GuiGraphics graphics, int x, int y, int size,
            boolean hovered, boolean activeAccent, boolean darkStone) {
        if (darkStone) {
            int top = hovered ? 0xFF564833 : (activeAccent ? 0xFF453B2D : 0xFF3A332B);
            int bot = hovered ? 0xFF403424 : (activeAccent ? 0xFF342C21 : 0xFF2B2620);
            graphics.fillGradient(x + 1, y + 1, x + size - 1, y + size - 1, top, bot);
            drawOutline(graphics, x, y, size, size, LegendaryGuiPalette.DARK_OUTLINE);
            drawBevel(
                    graphics, x + 1, y + 1, size - 2, size - 2,
                    hovered ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : (activeAccent ? LegendaryGuiPalette.DARK_GOLD_ACCENT : LegendaryGuiPalette.DARK_BEVEL_LIGHT),
                    hovered ? LegendaryGuiPalette.DARK_GOLD_ACCENT : LegendaryGuiPalette.DARK_BEVEL_DARK);
            if (hovered || activeAccent) {
                drawCornerTicks(graphics, x + 1, y + 1, size - 2, size - 2, LegendaryGuiPalette.DARK_GOLD_BRIGHT);
            }
        } else {
            drawButtonPlate(graphics, x, y, size, size, false, hovered);
            if (activeAccent) {
                drawOutline(graphics, x + 1, y + 1, size - 2, size - 2, 0xCCFFFFA0);
            }
        }
    }

    public static void drawDrawer(GuiGraphics graphics, int x, int y, int w, int h, boolean darkStone) {
        if (darkStone) {
            graphics.fill(x, y, x + w, y + h, LegendaryGuiPalette.DARK_DRAWER_BG);
            drawOutline(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE);
            drawBevel(graphics, x + 1, y + 1, w - 2, h - 2, LegendaryGuiPalette.DARK_BEVEL_LIGHT, LegendaryGuiPalette.DARK_BEVEL_DARK);
            if (w > 4 && h > 8) {
                graphics.fill(x + w - 2, y + 3, x + w - 1, y + h - 3, LegendaryGuiPalette.DARK_GOLD_ACCENT);
            }
        } else {
            graphics.fill(x, y, x + w, y + h, 0xF02B2B2B);
            drawOutline(graphics, x, y, w, h, 0xFF101010);
            drawBevel(graphics, x + 1, y + 1, w - 2, h - 2, 0xFF666666, 0xFF222222);
        }
    }

    public static void drawModalCard(GuiGraphics graphics, int x, int y, int w, int h, int headerDividerY) {
        graphics.fill(x, y, x + w, y + h, LegendaryGuiPalette.DARK_MODAL_BG);
        int clampedDivider = Math.max(y + 2, Math.min(headerDividerY, y + h - 2));
        if (headerDividerY > y + 4 && clampedDivider < y + h - 4) {
            graphics.fillGradient(x + 2, y + 2, x + w - 2, clampedDivider, 0xFF332D26, 0xFF2A251F);
            graphics.fill(x + 2, clampedDivider, x + w - 2, clampedDivider + 1, LegendaryGuiPalette.DARK_GOLD_ACCENT);
        }
        drawOutline(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE);
        drawBevel(graphics, x + 1, y + 1, w - 2, h - 2, LegendaryGuiPalette.DARK_BEVEL_LIGHT, LegendaryGuiPalette.DARK_BEVEL_DARK);
        drawCornerTicks(graphics, x + 1, y + 1, w - 2, h - 2, LegendaryGuiPalette.DARK_GOLD_BRIGHT);
    }

    public static void drawContextPanel(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + h, LegendaryGuiPalette.DARK_CONTEXT_BG);
        drawOutline(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE);
        drawBevel(graphics, x + 1, y + 1, w - 2, h - 2, LegendaryGuiPalette.DARK_BEVEL_LIGHT, LegendaryGuiPalette.DARK_BEVEL_DARK);
    }

    public static void drawRecessedSlot(GuiGraphics graphics, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        graphics.fill(x, y, x + w, y + h, LegendaryGuiPalette.DARK_SLOT_BG);
        if (w > 2 && h > 2) {
            drawBevel(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE, LegendaryGuiPalette.DARK_BEVEL_LIGHT);
        }
    }

    public static void drawButtonPlate(GuiGraphics graphics, int x, int y, int w, int h, boolean disabled, boolean hovered) {
        if (w <= 0 || h <= 0) return;
        if (w >= 8 && h >= 8) {
            int v = disabled ? 46 : hovered ? 86 : 66;
            graphics.blitNineSliced(AbstractWidget.WIDGETS_LOCATION, x, y, w, h, 20, 4, 200, 20, 0, v);
        } else {
            graphics.fill(x, y, x + w, y + h, disabled ? 0xFF2A2622 : hovered ? 0xFF6B5B3E : 0xFF4F473C);
            if (w > 2 && h > 2) {
                drawBevel(graphics, x, y, w, h,
                        hovered ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : LegendaryGuiPalette.DARK_BEVEL_LIGHT,
                        LegendaryGuiPalette.DARK_OUTLINE);
            }
        }
    }

    public static void drawRailHover(GuiGraphics graphics, int x, int y, int w, int h) {
        if (w <= 2 || h <= 2) return;
        graphics.fill(x + 1, y, x + w - 1, y + h, 0x38F2D27A);
        drawOutline(graphics, x + 1, y, w - 2, h, 0x998C6420);
    }

    public static void drawScrollTrack(GuiGraphics graphics, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return;
        graphics.fill(x, y, x + w, y + h, 0xCC14120F);
        if (w > 2 && h > 2) {
            drawOutline(graphics, x, y, w, h, LegendaryGuiPalette.DARK_BEVEL_DARK);
        }
    }

    public static void drawScrollThumb(GuiGraphics graphics, int x, int y, int w, int h, boolean hovered) {
        if (w <= 0 || h <= 0) return;
        graphics.fill(x, y, x + w, y + h, hovered ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : LegendaryGuiPalette.DARK_BEVEL_LIGHT);
        if (w > 2 && h > 2) {
            drawOutline(graphics, x, y, w, h, LegendaryGuiPalette.DARK_OUTLINE);
            drawBevel(graphics, x + 1, y + 1, w - 2, h - 2,
                    hovered ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFF8A7E6B,
                    LegendaryGuiPalette.DARK_BEVEL_DARK);
        }
    }

    public static void drawOutline(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        graphics.fill(x, y, x + w, y + 1, color);
        if (h > 1) {
            graphics.fill(x, y + h - 1, x + w, y + h, color);
        }
        if (h > 2) {
            graphics.fill(x, y + 1, x + 1, y + h - 1, color);
            if (w > 1) {
                graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
            }
        }
    }

    public static void drawBevel(GuiGraphics graphics, int x, int y, int w, int h, int topLeft, int bottomRight) {
        if (w < 2 || h < 2) return;
        graphics.fill(x, y, x + w - 1, y + 1, topLeft);
        graphics.fill(x, y + 1, x + 1, y + h - 1, topLeft);
        graphics.fill(x + 1, y + h - 1, x + w, y + h, bottomRight);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, bottomRight);
    }

    public static void drawCornerTicks(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        if (w < 6 || h < 6) return;
        graphics.fill(x, y, x + 2, y + 1, color);
        graphics.fill(x, y + 1, x + 1, y + 2, color);
        graphics.fill(x + w - 2, y, x + w, y + 1, color);
        graphics.fill(x + w - 1, y + 1, x + w, y + 2, color);
        graphics.fill(x, y + h - 1, x + 2, y + h, color);
        graphics.fill(x, y + h - 2, x + 1, y + h - 1, color);
        graphics.fill(x + w - 2, y + h - 1, x + w, y + h, color);
        graphics.fill(x + w - 1, y + h - 2, x + w, y + h - 1, color);
    }

    public static void drawTooltipAt(GuiGraphics graphics, Font font, List<Component> lines, int mouseX, int mouseY) {
        if (lines == null || lines.isEmpty()) return;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 350.0F);
        List<FormattedCharSequence> seqs = new ArrayList<>(lines.size());
        for (Component c : lines) {
            seqs.add(c.getVisualOrderText());
        }
        graphics.renderTooltip(font, seqs, mouseX, mouseY);
        graphics.pose().popPose();
    }

    /**
     * Draws a small expand/collapse window icon (used on windowed maps like JourneyMap & Xaero's World Map).
     */
    public static void drawExpandIcon(GuiGraphics graphics, int x, int y, boolean fullscreen, boolean hovered, boolean darkStone) {
        int c = hovered
                ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0)
                : (darkStone ? 0xFFEAE2D0 : 0xFFE0E0E0);
        if (!fullscreen) {
            // Outward corner brackets
            graphics.fill(x + 3, y + 3, x + 7, y + 4, c);
            graphics.fill(x + 3, y + 3, x + 4, y + 7, c);
            graphics.fill(x + 9, y + 3, x + 13, y + 4, c);
            graphics.fill(x + 12, y + 3, x + 13, y + 7, c);
            graphics.fill(x + 3, y + 12, x + 7, y + 13, c);
            graphics.fill(x + 3, y + 9, x + 4, y + 13, c);
            graphics.fill(x + 9, y + 12, x + 13, y + 13, c);
            graphics.fill(x + 12, y + 9, x + 13, y + 13, c);
        } else {
            // Inward corner brackets
            graphics.fill(x + 3, y + 6, x + 7, y + 7, c);
            graphics.fill(x + 6, y + 3, x + 7, y + 7, c);
            graphics.fill(x + 9, y + 6, x + 13, y + 7, c);
            graphics.fill(x + 9, y + 3, x + 10, y + 7, c);
            graphics.fill(x + 3, y + 9, x + 7, y + 10, c);
            graphics.fill(x + 6, y + 9, x + 7, y + 13, c);
            graphics.fill(x + 9, y + 9, x + 13, y + 10, c);
            graphics.fill(x + 9, y + 9, x + 10, y + 13, c);
        }
    }

    /**
     * Exact 9-slice blit from a 256x256 vanilla GUI sheet sub-rectangle so scaled borders never sample
     * outside {@code (u + srcW, v + srcH)} and 10x10 corner filigree stays pixel-crisp.
     */
    public static void blitNineSlice256(
            GuiGraphics graphics, ResourceLocation texture,
            int x, int y, int w, int h,
            int u, int v, int srcW, int srcH, int corner) {
        int c = Math.min(corner, Math.min(w / 2, h / 2));
        if (c <= 0) {
            graphics.blit(texture, x, y, w, h, (float) u, (float) v, srcW, srcH, 256, 256);
            return;
        }
        int midW = w - c * 2;
        int midH = h - c * 2;
        int srcMidW = srcW - c * 2;
        int srcMidH = srcH - c * 2;
        int rightU = u + srcW - c;
        int bottomV = v + srcH - c;

        graphics.blit(texture, x, y, c, c, (float) u, (float) v, c, c, 256, 256);
        graphics.blit(texture, x + w - c, y, c, c, (float) rightU, (float) v, c, c, 256, 256);
        graphics.blit(texture, x, y + h - c, c, c, (float) u, (float) bottomV, c, c, 256, 256);
        graphics.blit(texture, x + w - c, y + h - c, c, c, (float) rightU, (float) bottomV, c, c, 256, 256);

        if (midW > 0 && srcMidW > 0) {
            graphics.blit(texture, x + c, y, midW, c, (float) (u + c), (float) v, srcMidW, c, 256, 256);
            graphics.blit(texture, x + c, y + h - c, midW, c, (float) (u + c), (float) bottomV, srcMidW, c, 256, 256);
        }
        if (midH > 0 && srcMidH > 0) {
            graphics.blit(texture, x, y + c, c, midH, (float) u, (float) (v + c), c, srcMidH, 256, 256);
            graphics.blit(texture, x + w - c, y + c, c, midH, (float) rightU, (float) (v + c), c, srcMidH, 256, 256);
        }
        if (midW > 0 && midH > 0 && srcMidW > 0 && srcMidH > 0) {
            graphics.blit(texture, x + c, y + c, midW, midH, (float) (u + c), (float) (v + c), srcMidW, srcMidH, 256, 256);
        }
    }

    /**
     * Draws a seamless right-edge docked vertical tab matching the active Vanilla or Dark Stone
     * container theme. Selected tabs bridge 1px across the container's right border to merge cleanly
     * with the panel face; unselected tabs tuck neatly against the outer border.
     */
    public static void drawRightDockTab(
            GuiGraphics graphics, int x, int y, int w, int h,
            boolean selected, boolean hovered, boolean darkStone) {
        if (w < 6 || h < 6) return;
        int drawX = selected ? x - 1 : x;
        int drawW = selected ? w + 1 : w;

        int outline = darkStone ? LegendaryGuiPalette.DARK_OUTLINE : 0xFF000000;
        int fill;
        int topBevel;
        int botBevel;
        if (darkStone) {
            fill = selected ? 0xFF37322A : (hovered ? 0xFF3B3227 : 0xFF231F1B);
            topBevel = selected ? LegendaryGuiPalette.DARK_GOLD_BRIGHT : (hovered ? LegendaryGuiPalette.DARK_GOLD_ACCENT : 0xFF474036);
            botBevel = 0xFF171411;
        } else {
            fill = selected ? 0xFFC6C6C6 : (hovered ? 0xFFB0B0B0 : 0xFF8B8B8B);
            topBevel = selected ? 0xFFFFFFFF : (hovered ? 0xFFD8D8D8 : 0xFFAFAFAF);
            botBevel = selected ? 0xFF555555 : 0xFF4A4A4A;
        }

        // Rounded outer border on top, right, and bottom (open on left to attach to container edge)
        graphics.fill(drawX, y, drawX + drawW - 2, y + 1, outline);
        graphics.fill(drawX + drawW - 2, y + 1, drawX + drawW - 1, y + 2, outline);
        graphics.fill(drawX + drawW - 1, y + 2, drawX + drawW, y + h - 2, outline);
        graphics.fill(drawX + drawW - 2, y + h - 2, drawX + drawW - 1, y + h - 1, outline);
        graphics.fill(drawX, y + h - 1, drawX + drawW - 2, y + h, outline);

        // Interior face
        graphics.fill(drawX, y + 1, drawX + drawW - 2, y + h - 1, fill);
        graphics.fill(drawX + drawW - 2, y + 2, drawX + drawW - 1, y + h - 2, fill);

        // Top highlight & bottom/right bevel
        graphics.fill(drawX, y + 1, drawX + drawW - 2, y + 2, topBevel);
        graphics.fill(drawX, y + h - 2, drawX + drawW - 2, y + h - 1, botBevel);
        graphics.fill(drawX + drawW - 2, y + 2, drawX + drawW - 1, y + h - 2, botBevel);

        // Subtle left-seam shadow on unselected tabs so active tab pops cleanly forward
        if (!selected) {
            graphics.fill(drawX, y + 1, drawX + 1, y + h - 1, darkStone ? 0xAA0C0B09 : 0x66000000);
        }
    }

    /**
     * Draws a compact right-docked downward pagination button matching {@link #drawRightDockTab}.
     */
    public static void drawRightDockNextButton(
            GuiGraphics graphics, int x, int y, int w, int h, boolean hovered, boolean darkStone) {
        drawRightDockTab(graphics, x, y, w, h, false, hovered, darkStone);
        int chevronColor = hovered
                ? (darkStone ? LegendaryGuiPalette.DARK_GOLD_HOVER : 0xFFFFFFA0)
                : (darkStone ? 0xFFEAE2D0 : 0xFF3F3F3F);
        int cx = x + (w - 1) / 2;
        int cy = y + (h - 3) / 2;
        graphics.fill(cx - 3, cy, cx + 4, cy + 1, chevronColor);
        graphics.fill(cx - 2, cy + 1, cx + 3, cy + 2, chevronColor);
        graphics.fill(cx - 1, cy + 2, cx + 2, cy + 3, chevronColor);
        graphics.fill(cx, cy + 3, cx + 1, cy + 4, chevronColor);
    }
}
