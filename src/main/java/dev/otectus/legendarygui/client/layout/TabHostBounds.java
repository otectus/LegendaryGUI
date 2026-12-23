package dev.otectus.legendarygui.client.layout;

/**
 * Live geometry and attachment mode of a screen hosting the Legendary Tabs strip.
 */
public record TabHostBounds(
        int left,
        int top,
        int width,
        int height,
        boolean showTabs,
        int zBoost,
        AttachmentMode mode) {

    public enum AttachmentMode {
        /** Standard horizontal top strip rendered in {@code ScreenEvent.Render.Post}. */
        TOP_OVERLAY,
        /**
         * Horizontal top strip tucked slightly behind an organic/irregular top edge (such as an
         * open spellbook, leather atlas binder with metal rings, or tight top frame). Rendered
         * after the dimmed screen backdrop and before the foreground GUI artwork so covers/rings
         * cleanly overlap the bottom seam while tooltips still render on top.
         */
        TOP_BEHIND,
        /**
         * Vertical tab rail docked flush against the right outer edge of an ultra-tall container
         * when {@code < 22px} of top clearance exists, preventing overlap with titles, slots, or
         * armor grids.
         */
        RIGHT_DOCK
    }

    public static final TabHostBounds HIDDEN =
            new TabHostBounds(0, 0, 0, 0, false, 0, AttachmentMode.TOP_OVERLAY);

    public static TabHostBounds of(int left, int top, int width, int height) {
        return new TabHostBounds(left, top, width, height, true, 0, AttachmentMode.TOP_OVERLAY);
    }

    public static TabHostBounds of(int left, int top, int width, int height, int zBoost) {
        return new TabHostBounds(left, top, width, height, true, zBoost, AttachmentMode.TOP_OVERLAY);
    }

    public static TabHostBounds topBehind(int left, int top, int width, int height) {
        return new TabHostBounds(left, top, width, height, true, 0, AttachmentMode.TOP_BEHIND);
    }

    public static TabHostBounds topBehind(int left, int top, int width, int height, int zBoost) {
        return new TabHostBounds(left, top, width, height, true, zBoost, AttachmentMode.TOP_BEHIND);
    }

    public static TabHostBounds rightDock(int rightEdgeX, int top, int dockHeight) {
        return new TabHostBounds(
                rightEdgeX, top, LegendaryGuiLayout.SIDE_TAB_WIDTH, dockHeight, true, 0, AttachmentMode.RIGHT_DOCK);
    }

    public static TabHostBounds fromRect(LegendaryGuiLayout.WindowRect rect) {
        return new TabHostBounds(rect.x(), rect.y(), rect.w(), rect.h(), true, 0, AttachmentMode.TOP_OVERLAY);
    }

    public static TabHostBounds fromRect(LegendaryGuiLayout.WindowRect rect, int zBoost) {
        return new TabHostBounds(rect.x(), rect.y(), rect.w(), rect.h(), true, zBoost, AttachmentMode.TOP_OVERLAY);
    }
}
