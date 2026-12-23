package dev.otectus.legendarygui.client.theme;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LegendaryGuiThemeTest {
    @Test
    void autoDetectionClassifiesVanillaPanelAsLightAndStonebornAsDark() {
        double vanillaLum = LegendaryGuiTheme.relativeLuminance(0xC6, 0xC6, 0xC6);
        double stonebornLum = LegendaryGuiTheme.relativeLuminance(0x26, 0x22, 0x1D);
        double darkSlateLum = LegendaryGuiTheme.relativeLuminance(0x3A, 0x35, 0x30);
        double brightPaperLum = LegendaryGuiTheme.relativeLuminance(0xE8, 0xE2, 0xD2);

        assertFalse(LegendaryGuiTheme.isDarkLuminance(vanillaLum), "Vanilla gray should resolve to VANILLA chrome");
        assertFalse(LegendaryGuiTheme.isDarkLuminance(brightPaperLum), "Light parchment packs should resolve to VANILLA chrome");
        assertTrue(LegendaryGuiTheme.isDarkLuminance(stonebornLum), "Stoneborn slate should resolve to DARK_STONE chrome");
        assertTrue(LegendaryGuiTheme.isDarkLuminance(darkSlateLum), "Dark slate packs should resolve to DARK_STONE chrome");
    }
}
