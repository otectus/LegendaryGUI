package dev.otectus.legendarygui.client.advancements;

import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import java.util.Locale;

/**
 * Pure geometry, smooth cursor-anchored camera math, search matching, and category ordering for
 * the unified Advancements GUI.
 *
 * <p>Kept free of Minecraft bootstrap-dependent static initializers so every layout, camera, and
 * filtering invariant can be unit-tested directly under JUnit 5.
 */
public final class AdvancementsLayout {
    public static final int TARGET_WIDTH = LegendaryGuiLayout.COMPACT_TARGET_W;
    public static final int TARGET_HEIGHT = LegendaryGuiLayout.COMPACT_TARGET_H;
    public static final int MIN_WIDTH = LegendaryGuiLayout.COMPACT_MIN_W;
    public static final int MIN_HEIGHT = LegendaryGuiLayout.COMPACT_MIN_H;

    public static final int OUTER_PAD_X = 6;
    public static final int OUTER_PAD_Y = 6;
    public static final int HEADER_HEIGHT = 16;
    public static final int HEADER_GAP = 3;
    public static final int PANE_GAP = 4;
    public static final int BUTTON_SIZE = 16;
    public static final int BUTTON_GAP = 2;
    public static final int CLEAR_BTN_SIZE = 10;

    public static final int MIN_SIDEBAR_WIDTH = 82;
    public static final int MAX_SIDEBAR_WIDTH = 104;
    public static final int ROW_HEIGHT = 20;
    public static final int SCROLLBAR_WIDTH = 4;
    public static final int MIN_SCROLL_THUMB_HEIGHT = 16;

    public static final int NODE_WIDTH = 28;
    public static final int NODE_HEIGHT = 27;
    public static final int NODE_HIT_SIZE = 26;
    public static final int NODE_FRAME_OFFSET_X = 3;

    public static final double MIN_ZOOM = 0.50D;
    public static final double MAX_ZOOM = 2.00D;
    public static final double DEFAULT_ZOOM = 1.00D;
    public static final double ZOOM_STEP_FACTOR = 1.18D;
    public static final double ZOOM_SMOOTH_SPEED = 24.0D;
    public static final double ZOOM_SNAP_EPSILON = 0.004D;
    public static final double PAN_MARGIN = 32.0D;

    public static final int CARD_PADDING = 6;
    public static final int SCREEN_EDGE_MARGIN = 6;

    private AdvancementsLayout() {}

    public enum StatusFilter {
        ALL,
        INCOMPLETE,
        COMPLETED;

        public StatusFilter next() {
            return switch (this) {
                case ALL -> INCOMPLETE;
                case INCOMPLETE -> COMPLETED;
                case COMPLETED -> ALL;
            };
        }

        public boolean matches(boolean done) {
            return switch (this) {
                case ALL -> true;
                case INCOMPLETE -> !done;
                case COMPLETED -> done;
            };
        }
    }

    public record Bounds(
            int screenW,
            int screenH,
            int winX,
            int winY,
            int winW,
            int winH,
            int contentX,
            int contentY,
            int contentW,
            int contentH,
            boolean sidebarCollapsed,
            int sidebarW,
            int toggleBtnX,
            int toggleBtnY,
            int searchX,
            int searchY,
            int searchW,
            int searchH,
            int rightHeaderX,
            int rightHeaderW,
            int titleAreaX,
            int titleAreaW,
            int filterBtnX,
            int centerBtnX,
            int headerY,
            int sidebarWellX,
            int sidebarWellY,
            int sidebarWellW,
            int sidebarWellH,
            int sidebarInnerX,
            int sidebarInnerY,
            int sidebarInnerW,
            int sidebarInnerH,
            int canvasWellX,
            int canvasWellY,
            int canvasWellW,
            int canvasWellH,
            int canvasX,
            int canvasY,
            int canvasW,
            int canvasH
    ) {
        public boolean containsSidebar(double mx, double my) {
            return !sidebarCollapsed
                    && mx >= sidebarWellX && mx < sidebarWellX + sidebarWellW
                    && my >= sidebarWellY && my < sidebarWellY + sidebarWellH;
        }

        public boolean containsCanvas(double mx, double my) {
            return mx >= canvasX && mx < canvasX + canvasW
                    && my >= canvasY && my < canvasY + canvasH;
        }

        public boolean containsToggleBtn(double mx, double my) {
            return mx >= toggleBtnX && mx < toggleBtnX + BUTTON_SIZE
                    && my >= toggleBtnY && my < toggleBtnY + BUTTON_SIZE;
        }

        public boolean containsSearch(double mx, double my) {
            return !sidebarCollapsed && searchW > 0
                    && mx >= searchX && mx < searchX + searchW
                    && my >= searchY && my < searchY + searchH;
        }

        public boolean containsClearSearch(double mx, double my) {
            if (sidebarCollapsed || searchW < CLEAR_BTN_SIZE + 4) return false;
            int cx = searchX + searchW - CLEAR_BTN_SIZE - 3;
            int cy = searchY + (searchH - CLEAR_BTN_SIZE) / 2;
            return mx >= cx && mx < cx + CLEAR_BTN_SIZE && my >= cy && my < cy + CLEAR_BTN_SIZE;
        }

        public boolean containsFilterBtn(double mx, double my) {
            return mx >= filterBtnX && mx < filterBtnX + BUTTON_SIZE
                    && my >= headerY && my < headerY + BUTTON_SIZE;
        }

        public boolean containsCenterBtn(double mx, double my) {
            return mx >= centerBtnX && mx < centerBtnX + BUTTON_SIZE
                    && my >= headerY && my < headerY + BUTTON_SIZE;
        }
    }

    public record ScrollbarGeometry(
            int trackX,
            int trackY,
            int trackW,
            int trackH,
            int thumbY,
            int thumbH,
            int maxScroll
    ) {}

    public record Point(int x, int y) {}

    public static int windowWidth(int screenWidth) {
        return LegendaryGuiLayout.compactWidth(screenWidth);
    }

    public static int windowHeight(int screenHeight) {
        return LegendaryGuiLayout.compactHeight(screenHeight);
    }

    public static Bounds computeBounds(int screenW, int screenH, boolean sidebarCollapsed) {
        int winW = windowWidth(screenW);
        int winH = windowHeight(screenH);
        int winX = (screenW - winW) / 2;
        int winY = (screenH - winH) / 2;

        int contentX = winX + OUTER_PAD_X;
        int contentY = winY + OUTER_PAD_Y;
        int contentW = winW - OUTER_PAD_X * 2;
        int contentH = winH - OUTER_PAD_Y * 2;

        int sidebarW = Math.max(MIN_SIDEBAR_WIDTH, Math.min(MAX_SIDEBAR_WIDTH, contentW / 3));
        int headerY = contentY;
        int toggleBtnX = contentX;
        int toggleBtnY = headerY;

        int searchX = sidebarCollapsed ? 0 : contentX + BUTTON_SIZE + BUTTON_GAP;
        int searchW = sidebarCollapsed ? 0 : Math.max(0, sidebarW - BUTTON_SIZE - BUTTON_GAP);

        int rightHeaderX = sidebarCollapsed ? contentX + BUTTON_SIZE + PANE_GAP : contentX + sidebarW + PANE_GAP;
        int rightHeaderW = contentX + contentW - rightHeaderX;

        int centerBtnX = rightHeaderX + rightHeaderW - BUTTON_SIZE;
        int filterBtnX = centerBtnX - BUTTON_GAP - BUTTON_SIZE;
        int titleAreaX = rightHeaderX;
        int titleAreaW = Math.max(32, filterBtnX - rightHeaderX - 3);

        int bodyY = contentY + HEADER_HEIGHT + HEADER_GAP;
        int bodyH = contentH - HEADER_HEIGHT - HEADER_GAP;

        int sidebarWellX = sidebarCollapsed ? 0 : contentX;
        int sidebarWellY = sidebarCollapsed ? 0 : bodyY;
        int sidebarWellW = sidebarCollapsed ? 0 : sidebarW;
        int sidebarWellH = sidebarCollapsed ? 0 : bodyH;
        int sidebarInnerX = sidebarCollapsed ? 0 : sidebarWellX + 2;
        int sidebarInnerY = sidebarCollapsed ? 0 : sidebarWellY + 2;
        int sidebarInnerW = sidebarCollapsed ? 0 : Math.max(16, sidebarWellW - 4);
        int sidebarInnerH = sidebarCollapsed ? 0 : Math.max(16, sidebarWellH - 4);

        int canvasWellX = sidebarCollapsed ? contentX : contentX + sidebarW + PANE_GAP;
        int canvasWellY = bodyY;
        int canvasWellW = contentX + contentW - canvasWellX;
        int canvasWellH = bodyH;
        int canvasX = canvasWellX + 1;
        int canvasY = canvasWellY + 1;
        int canvasW = Math.max(32, canvasWellW - 2);
        int canvasH = Math.max(32, canvasWellH - 2);

        return new Bounds(
                screenW, screenH,
                winX, winY, winW, winH,
                contentX, contentY, contentW, contentH,
                sidebarCollapsed, sidebarW,
                toggleBtnX, toggleBtnY,
                searchX, headerY, searchW, HEADER_HEIGHT,
                rightHeaderX, rightHeaderW,
                titleAreaX, titleAreaW,
                filterBtnX, centerBtnX, headerY,
                sidebarWellX, sidebarWellY, sidebarWellW, sidebarWellH,
                sidebarInnerX, sidebarInnerY, sidebarInnerW, sidebarInnerH,
                canvasWellX, canvasWellY, canvasWellW, canvasWellH,
                canvasX, canvasY, canvasW, canvasH
        );
    }

    public static ScrollbarGeometry computeSidebarScrollbar(Bounds b, int rowCount) {
        int totalHeight = rowCount * ROW_HEIGHT;
        int maxScroll = Math.max(0, totalHeight - b.sidebarInnerH);
        if (b.sidebarCollapsed || maxScroll <= 0) {
            return new ScrollbarGeometry(0, 0, 0, 0, 0, 0, 0);
        }
        int trackX = b.sidebarInnerX + b.sidebarInnerW - SCROLLBAR_WIDTH;
        int trackY = b.sidebarInnerY;
        int trackH = b.sidebarInnerH;
        int thumbH = Math.max(MIN_SCROLL_THUMB_HEIGHT, (int) Math.round((double) b.sidebarInnerH * b.sidebarInnerH / totalHeight));
        thumbH = Math.min(trackH, thumbH);
        return new ScrollbarGeometry(trackX, trackY, SCROLLBAR_WIDTH, trackH, trackY, thumbH, maxScroll);
    }

    public static int computeThumbY(ScrollbarGeometry geo, int scrollPx) {
        if (geo.maxScroll <= 0 || geo.trackH <= geo.thumbH) {
            return geo.trackY;
        }
        double fraction = Math.max(0.0D, Math.min(1.0D, (double) scrollPx / geo.maxScroll));
        return geo.trackY + (int) Math.round(fraction * (geo.trackH - geo.thumbH));
    }

    public static int scrollForThumbY(ScrollbarGeometry geo, double dragStartThumbY, double dragDeltaY) {
        if (geo.maxScroll <= 0 || geo.trackH <= geo.thumbH) {
            return 0;
        }
        double travel = geo.trackH - geo.thumbH;
        double clampedY = Math.max(geo.trackY, Math.min(geo.trackY + travel, dragStartThumbY + dragDeltaY));
        double fraction = (clampedY - geo.trackY) / travel;
        return (int) Math.round(fraction * geo.maxScroll);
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

    public static double centerPan(int canvasSpan, int visMin, int visMax, double zoom) {
        return canvasSpan * 0.5D - (visMin + visMax) * 0.5D * zoom;
    }

    public static double clampPan(double pan, int canvasSpan, int visMin, int visMax, double zoom) {
        double margin = Math.min(PAN_MARGIN, canvasSpan * 0.25D);
        double a = canvasSpan - margin - visMax * zoom;
        double b = margin - visMin * zoom;
        double low = Math.min(a, b);
        double high = Math.max(a, b);
        return Math.max(low, Math.min(high, pan));
    }

    public static double localToTree(double localPos, double pan, double zoom) {
        if (zoom <= 0.0D) {
            return 0.0D;
        }
        return (localPos - pan) / zoom;
    }

    public static double panForAnchoredTree(
            double anchorTree, double localPos, double zoom, int canvasSpan, int visMin, int visMax) {
        return clampPan(localPos - anchorTree * zoom, canvasSpan, visMin, visMax, zoom);
    }

    public static Point clampCardPosition(
            int nodeScreenX, int nodeScreenY, int nodeScreenW, int nodeScreenH,
            int cardW, int cardH, int screenW, int screenH) {
        int rightCandidate = nodeScreenX + nodeScreenW + CARD_PADDING;
        int leftCandidate = nodeScreenX - cardW - CARD_PADDING;
        int rawX = (rightCandidate + cardW <= screenW - SCREEN_EDGE_MARGIN)
                ? rightCandidate
                : (leftCandidate >= SCREEN_EDGE_MARGIN ? leftCandidate : rightCandidate);
        int maxX = Math.max(SCREEN_EDGE_MARGIN, screenW - cardW - SCREEN_EDGE_MARGIN);
        int maxY = Math.max(SCREEN_EDGE_MARGIN, screenH - cardH - SCREEN_EDGE_MARGIN);
        int x = Math.max(SCREEN_EDGE_MARGIN, Math.min(maxX, rawX));
        int y = Math.max(SCREEN_EDGE_MARGIN, Math.min(maxY, nodeScreenY - 2));
        return new Point(x, y);
    }

    public static String normalizeQuery(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean matchesQuery(String normalizedQuery, String text) {
        if (normalizedQuery == null || normalizedQuery.isEmpty()) {
            return true;
        }
        if (text == null || text.isEmpty()) {
            return false;
        }
        return text.toLowerCase(Locale.ROOT).contains(normalizedQuery);
    }

    public static int canonicalVanillaOrder(String advancementId) {
        if (advancementId == null) {
            return Integer.MAX_VALUE;
        }
        return switch (advancementId) {
            case "minecraft:story/root" -> 0;
            case "minecraft:nether/root" -> 1;
            case "minecraft:end/root" -> 2;
            case "minecraft:adventure/root" -> 3;
            case "minecraft:husbandry/root" -> 4;
            default -> Integer.MAX_VALUE;
        };
    }

    public static int compareCategories(String idA, String titleA, String idB, String titleB) {
        int orderCmp = Integer.compare(canonicalVanillaOrder(idA), canonicalVanillaOrder(idB));
        if (orderCmp != 0) {
            return orderCmp;
        }
        String safeTitleA = titleA == null ? "" : titleA;
        String safeTitleB = titleB == null ? "" : titleB;
        int titleCmp = String.CASE_INSENSITIVE_ORDER.compare(safeTitleA, safeTitleB);
        if (titleCmp != 0) {
            return titleCmp;
        }
        String safeIdA = idA == null ? "" : idA;
        String safeIdB = idB == null ? "" : idB;
        return safeIdA.compareTo(safeIdB);
    }
}
