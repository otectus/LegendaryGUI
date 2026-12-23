package dev.otectus.legendarygui.client.theme;

/**
 * Shared visual design tokens for both Dark Stone (Stoneborn-aligned) and Vanilla container chrome.
 */
public final class LegendaryGuiPalette {
    // Dark Stone (chiseled slate & warm brass)
    public static final int DARK_OUTLINE = 0xFF0C0B09;
    public static final int DARK_BEVEL_LIGHT = 0xFF675D4E;
    public static final int DARK_BEVEL_DARK = 0xFF37322A;
    public static final int DARK_GOLD_ACCENT = 0xFF8C6420;
    public static final int DARK_GOLD_BRIGHT = 0xFFD4A74A;
    public static final int DARK_GOLD_HOVER = 0xFFF2D27A;
    public static final int DARK_WELL_TOP = 0xFF161310;
    public static final int DARK_WELL_BOT = 0xFF1F1B17;
    public static final int DARK_MODAL_BG = 0xFA26221D;
    public static final int DARK_DRAWER_BG = 0xF5221E1A;
    public static final int DARK_CONTEXT_BG = 0xF5231F1B;
    public static final int DARK_SLOT_BG = 0xD8181512;

    // Text tokens (RGB without alpha for FTB/Color4I, ARGB with alpha for GuiGraphics)
    public static final int TEXT_PRIMARY_RGB = 0xEAE2D0;
    public static final int TEXT_HOVER_RGB = 0xF2D27A;
    public static final int TEXT_DISABLED_RGB = 0x8E846F;
    public static final int TEXT_TITLE_RGB = 0xF2D27A;
    public static final int TEXT_TASKS_RGB = 0x90B8F4;
    public static final int TEXT_REWARDS_RGB = 0xE6B84C;

    public static final int COMPLETE_GREEN = 0xFF7FD46A;

    // Vanilla container tokens
    public static final int VANILLA_WELL_BG = 0xFF282828;
    public static final int VANILLA_BEVEL_DARK = 0xFF373737;
    public static final int VANILLA_BEVEL_LIGHT = 0xFFFFFFFF;
    public static final int VANILLA_TEXT_TITLE = 0xFF3F3F3F;
    public static final int VANILLA_TEXT_MUTED = 0xFF555555;

    private LegendaryGuiPalette() {}
}
