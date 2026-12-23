package dev.otectus.legendarygui.client.compat.ftbquests;

import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Pure sizing math, cursor-anchored zoom helpers, and shared chrome wrappers for the unified
 * FTB Quests container window.
 */
public final class QuestGuiLayout {
    public static final int TARGET_WIDTH = LegendaryGuiLayout.COMPACT_TARGET_W;
    public static final int TARGET_HEIGHT = LegendaryGuiLayout.COMPACT_TARGET_H;
    public static final int MIN_WIDTH = LegendaryGuiLayout.COMPACT_MIN_W;
    public static final int MIN_HEIGHT = LegendaryGuiLayout.COMPACT_MIN_H;

    public static final int FRAME_INSET_X = 4;
    public static final int FRAME_INSET_Y = 5;
    public static final int RAIL_WIDTH = 18;

    public static final int WELL_X = FRAME_INSET_X + RAIL_WIDTH;
    public static final int WELL_Y = FRAME_INSET_Y;
    public static final int QUEST_PANEL_X = WELL_X + 1;
    public static final int QUEST_PANEL_Y = WELL_Y + 1;

    public static final double MIN_ZOOM = 4.0D;
    public static final double MAX_ZOOM = 28.0D;
    public static final double DEFAULT_ZOOM = 16.0D;
    public static final double ZOOM_STEP_FACTOR = 1.18D;
    public static final double ZOOM_SMOOTH_SPEED = 24.0D;
    public static final double ZOOM_SNAP_EPSILON = 0.03D;

    private QuestGuiLayout() {}

    public static int windowWidth(int screenWidth) {
        return LegendaryGuiLayout.compactWidth(screenWidth);
    }

    public static int windowHeight(int screenHeight) {
        return LegendaryGuiLayout.compactHeight(screenHeight);
    }

    public static int wellWidth(int windowWidth) {
        return Math.max(32, windowWidth - WELL_X * 2);
    }

    public static int wellHeight(int windowHeight) {
        return Math.max(32, windowHeight - WELL_Y * 2);
    }

    public static int questPanelWidth(int windowWidth) {
        return Math.max(30, windowWidth - QUEST_PANEL_X * 2);
    }

    public static int questPanelHeight(int windowHeight) {
        return Math.max(30, windowHeight - QUEST_PANEL_Y * 2);
    }

    public static int rightRailX(int windowWidth) {
        return windowWidth - FRAME_INSET_X - RAIL_WIDTH;
    }

    public static int topRailY() {
        return FRAME_INSET_Y;
    }

    public static int bottomRailY(int windowHeight, int panelHeight) {
        return Math.max(FRAME_INSET_Y, windowHeight - FRAME_INSET_Y - panelHeight);
    }

    public static int railChildWidth(int widgetWidth) {
        return Math.max(0, Math.min(widgetWidth, RAIL_WIDTH));
    }

    public static int railChildX(int widgetWidth) {
        return (RAIL_WIDTH - railChildWidth(widgetWidth)) / 2;
    }

    public static double clampZoom(double zoom) {
        return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
    }

    public static double stepTargetZoom(double currentTarget, double scrollDelta) {
        return clampZoom(currentTarget * Math.pow(ZOOM_STEP_FACTOR, scrollDelta));
    }

    public static double smoothZoom(double displayZoom, double targetZoom, double dtSeconds) {
        double dt = Math.max(0.0D, Math.min(dtSeconds, 0.1D));
        double next = displayZoom + (targetZoom - displayZoom) * (1.0D - Math.exp(-ZOOM_SMOOTH_SPEED * dt));
        return Math.abs(targetZoom - next) <= ZOOM_SNAP_EPSILON ? targetZoom : next;
    }

    public static double questCoordAtLocal(
            double scrollPos, double localPos, double scrollSpan, double questMin, double questSpan) {
        if (scrollSpan <= 0.0D || questSpan <= 0.0D) {
            return questMin + questSpan * 0.5D;
        }
        return (scrollPos + localPos) / scrollSpan * questSpan + questMin;
    }

    public static double scrollForAnchoredQuest(
            double anchorQuest, double localPos, double scrollSpan, int panelSpan, double questMin, double questSpan) {
        if (scrollSpan <= panelSpan) {
            return (scrollSpan - panelSpan) / 2.0D;
        }
        if (questSpan <= 0.0D) {
            return 0.0D;
        }
        double raw = (anchorQuest - questMin) / questSpan * scrollSpan - localPos;
        return Math.max(0.0D, Math.min(scrollSpan - panelSpan, raw));
    }

    public static void drawQuestWindowBackground(GuiGraphics graphics, int x, int y, int w, int h, boolean darkStone) {
        LegendaryGuiChrome.drawOuterSlab(graphics, x, y, w, h);

        int wx = x + WELL_X;
        int wy = y + WELL_Y;
        int ww = wellWidth(w);
        int wh = wellHeight(h);
        LegendaryGuiChrome.drawWell(graphics, wx, wy, ww, wh, darkStone);

        if (darkStone) {
            graphics.fill(x + FRAME_INSET_X, y + WELL_Y + 4, x + FRAME_INSET_X + 1, y + h - WELL_Y - 4,
                    0x55000000 | (LegendaryGuiPalette.DARK_BEVEL_DARK & 0x00FFFFFF));
            graphics.fill(x + w - FRAME_INSET_X - 1, y + WELL_Y + 4, x + w - FRAME_INSET_X, y + h - WELL_Y - 4,
                    0x55000000 | (LegendaryGuiPalette.DARK_BEVEL_DARK & 0x00FFFFFF));
        }
    }
}
