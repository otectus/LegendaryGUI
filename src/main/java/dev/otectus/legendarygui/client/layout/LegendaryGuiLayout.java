package dev.otectus.legendarygui.client.layout;

/**
 * Pure, Minecraft-bootstrap-free window and viewport geometry math shared across all unified
 * Legendary GUI screens.
 *
 * <p>Every windowed layout guarantees sufficient top margin for Legendary Tabs' 22px tab bar
 * across standard desktop resolutions and GUI scales.
 */
public final class LegendaryGuiLayout {
    public static final int TAB_WIDTH = 26;
    public static final int TAB_HEIGHT = 22;
    public static final int TAB_PITCH = 27;
    public static final int NEXT_BUTTON_WIDTH = 12;
    public static final int NEXT_BUTTON_RESERVE = 14;
    public static final int SIDE_TAB_WIDTH = 22;
    public static final int SIDE_TAB_HEIGHT = 24;
    public static final int SIDE_TAB_PITCH = 25;
    public static final int SIDE_NEXT_HEIGHT = 12;
    public static final int SIDE_NEXT_RESERVE = 14;
    public static final int MIN_TOP_CLEARANCE = 24;

    // Compact container-proportioned canvas (Advancements, FTB Quests)
    public static final int COMPACT_TARGET_W = 324;
    public static final int COMPACT_TARGET_H = 208;
    public static final int COMPACT_MIN_W = 236;
    public static final int COMPACT_MIN_H = 156;

    // Wide responsive canvas (Maps, Skill Trees, Teams) — generous space without compressing complex graphs
    public static final int WIDE_MIN_W = 256;
    public static final int WIDE_MIN_H = 160;
    public static final int WIDE_MAX_W = 540;
    public static final int WIDE_MAX_H = 340;

    // Team / medium canvas (FTB Teams)
    public static final int MEDIUM_MIN_W = 256;
    public static final int MEDIUM_MIN_H = 166;
    public static final int MEDIUM_MAX_W = 420;
    public static final int MEDIUM_MAX_H = 256;

    public static final int FRAME_PAD_X = 6;
    public static final int FRAME_PAD_Y = 6;

    private LegendaryGuiLayout() {}

    public record WindowRect(int x, int y, int w, int h, int innerX, int innerY, int innerW, int innerH) {
        public boolean containsOuter(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        public boolean containsInner(double mx, double my) {
            return mx >= innerX && mx < innerX + innerW && my >= innerY && my < innerY + innerH;
        }

        public int right() {
            return x + w;
        }

        public int bottom() {
            return y + h;
        }

        public int innerRight() {
            return innerX + innerW;
        }

        public int innerBottom() {
            return innerY + innerH;
        }
    }

    public static int compactWidth(int screenW) {
        return Math.max(COMPACT_MIN_W, Math.min(COMPACT_TARGET_W, screenW - 40));
    }

    public static int compactHeight(int screenH) {
        return Math.max(COMPACT_MIN_H, Math.min(COMPACT_TARGET_H, screenH - 56));
    }

    public static WindowRect compactWindow(int screenW, int screenH) {
        int w = compactWidth(screenW);
        int h = compactHeight(screenH);
        return centeredWindow(screenW, screenH, w, h, FRAME_PAD_X, FRAME_PAD_Y);
    }

    public static int wideWidth(int screenW) {
        int avail = Math.max(160, screenW - 36);
        int preferred = Math.round(screenW * 0.84F);
        return Math.min(avail, Math.max(Math.min(WIDE_MIN_W, avail), Math.min(WIDE_MAX_W, preferred)));
    }

    public static int wideHeight(int screenH) {
        int avail = Math.max(120, screenH - 56);
        int preferred = Math.round(screenH * 0.80F);
        return Math.min(avail, Math.max(Math.min(WIDE_MIN_H, avail), Math.min(WIDE_MAX_H, preferred)));
    }

    /**
     * Computes a centered wide canvas window whose center coincides with {@code (screenW/2, screenH/2)}
     * and whose top edge leaves at least {@code 28px} for Legendary Tabs whenever {@code screenH >= 176}.
     */
    public static WindowRect wideWindow(int screenW, int screenH) {
        int w = wideWidth(screenW);
        int h = wideHeight(screenH);
        return centeredWindow(screenW, screenH, w, h, FRAME_PAD_X, FRAME_PAD_Y);
    }

    public static int mediumWidth(int screenW) {
        int avail = Math.max(160, screenW - 40);
        int preferred = Math.round(screenW * 0.72F);
        return Math.min(avail, Math.max(Math.min(MEDIUM_MIN_W, avail), Math.min(MEDIUM_MAX_W, preferred)));
    }

    public static int mediumHeight(int screenH) {
        int avail = Math.max(120, screenH - 56);
        int preferred = Math.round(screenH * 0.72F);
        return Math.min(avail, Math.max(Math.min(MEDIUM_MIN_H, avail), Math.min(MEDIUM_MAX_H, preferred)));
    }

    public static WindowRect mediumWindow(int screenW, int screenH) {
        int w = mediumWidth(screenW);
        int h = mediumHeight(screenH);
        return centeredWindow(screenW, screenH, w, h, FRAME_PAD_X, FRAME_PAD_Y);
    }

    public static WindowRect centeredWindow(int screenW, int screenH, int w, int h, int padX, int padY) {
        int x = (screenW - w) / 2;
        int y = (screenH - h) / 2;
        int ix = x + padX;
        int iy = y + padY;
        int iw = Math.max(32, w - padX * 2);
        int ih = Math.max(32, h - padY * 2);
        return new WindowRect(x, y, w, h, ix, iy, iw, ih);
    }

    /**
     * Adjusts a top coordinate downward when needed so a fixed-height screen clears the 22px tab strip
     * without overflowing the bottom of the viewport.
     */
    public static int ensureTopClearance(int centeredTop, int windowH, int screenH) {
        if (centeredTop >= MIN_TOP_CLEARANCE) {
            return centeredTop;
        }
        int maxTop = Math.max(0, screenH - windowH - 2);
        return Math.min(MIN_TOP_CLEARANCE, maxTop);
    }

    /**
     * Computes a safe Y position for Legendary Tabs' 22px row above a host panel: returns
     * {@code hostTop - 22} normally, or clamps to {@code 0} when ultra-tall containers leave less
     * than 22px above them so tabs remain accessible rather than disappearing off-screen.
     */
    public static int safeTabStripY(int hostTop, int offsetY, boolean allowClamp) {
        int raw = hostTop - TAB_HEIGHT + offsetY;
        return allowClamp ? Math.max(0, raw) : raw;
    }

    /**
     * Computes how many horizontal 26px Legendary Tabs fit within {@code hostWidth} while reserving
     * room for the 12px {@code NextTabsButton} whenever {@code totalTabs} overflows so pagination
     * arrows never overhang past the panel's right border.
     */
    public static int horizontalTabCapacity(int hostWidth, int offsetX, int totalTabs) {
        if (totalTabs <= 0) {
            return 0;
        }
        int usable = Math.max(TAB_WIDTH, hostWidth - offsetX - 2);
        int allWidth = totalTabs * TAB_PITCH - 1;
        if (allWidth <= usable) {
            return totalTabs;
        }
        int budgetForTabs = usable - NEXT_BUTTON_RESERVE;
        int fit = (budgetForTabs + 1) / TAB_PITCH;
        return Math.max(1, Math.min(totalTabs - 1, fit));
    }

    /**
     * Computes how many vertical 24px side-docked tabs fit within {@code dockHeight}, reserving
     * room for the 12px downward pagination button whenever {@code totalTabs} overflows.
     */
    public static int verticalTabCapacity(int dockHeight, int totalTabs) {
        if (totalTabs <= 0) {
            return 0;
        }
        int usable = Math.max(SIDE_TAB_HEIGHT, dockHeight);
        int allHeight = totalTabs * SIDE_TAB_PITCH - 1;
        if (allHeight <= usable) {
            return totalTabs;
        }
        int budgetForTabs = usable - SIDE_NEXT_RESERVE;
        int fit = (budgetForTabs + 1) / SIDE_TAB_PITCH;
        return Math.max(1, Math.min(totalTabs - 1, fit));
    }
}
