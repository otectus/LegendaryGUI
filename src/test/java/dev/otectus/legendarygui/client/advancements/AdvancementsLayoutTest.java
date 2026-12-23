package dev.otectus.legendarygui.client.advancements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.Bounds;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.Point;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.ScrollbarGeometry;
import dev.otectus.legendarygui.client.advancements.AdvancementsLayout.StatusFilter;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AdvancementsLayoutTest {
    @ParameterizedTest
    @CsvSource({"427, 240", "640, 360", "960, 540", "320, 240"})
    void windowDimensionsMatchFtbQuestsExactly(int w, int h) {
        assertEquals(QuestGuiLayout.windowWidth(w), AdvancementsLayout.windowWidth(w));
        assertEquals(QuestGuiLayout.windowHeight(h), AdvancementsLayout.windowHeight(h));
    }

    @ParameterizedTest
    @CsvSource({"427, 240, false", "427, 240, true", "640, 360, false", "320, 240, false"})
    void headerControlsAndWellsNeverOverlap(int screenW, int screenH, boolean collapsed) {
        Bounds b = AdvancementsLayout.computeBounds(screenW, screenH, collapsed);
        assertTrue(b.winY() >= 22, "Advancements top must clear Legendary Tabs");
        if (!collapsed) {
            assertTrue(b.searchX() >= b.toggleBtnX() + AdvancementsLayout.BUTTON_SIZE);
            assertTrue(b.searchX() + b.searchW() <= b.sidebarWellX() + b.sidebarWellW());
            assertTrue(b.canvasWellX() >= b.sidebarWellX() + b.sidebarWellW() + AdvancementsLayout.PANE_GAP);
        }
        assertTrue(b.titleAreaX() + b.titleAreaW() <= b.filterBtnX());
        assertTrue(b.filterBtnX() + AdvancementsLayout.BUTTON_SIZE <= b.centerBtnX());
        assertTrue(b.centerBtnX() + AdvancementsLayout.BUTTON_SIZE <= b.contentX() + b.contentW());
        assertTrue(b.canvasW() >= 32 && b.canvasH() >= 32);
    }

    @Test
    void cursorAnchoredZoomPreservesTreePointUnderCursor() {
        double pan0 = 40.0D;
        double zoom0 = 1.0D;
        double cursorLocal = 110.0D;
        double treeBefore = AdvancementsLayout.localToTree(cursorLocal, pan0, zoom0);

        double zoom1 = AdvancementsLayout.stepTargetZoom(zoom0, 2.0D);
        double pan1 = AdvancementsLayout.panForAnchoredTree(treeBefore, cursorLocal, zoom1, 220, -400, 400);
        double treeAfter = AdvancementsLayout.localToTree(cursorLocal, pan1, zoom1);
        assertEquals(treeBefore, treeAfter, 1.0E-6D);
    }

    @Test
    void scrollbarRoundTripAndDetailCardClamping() {
        Bounds b = AdvancementsLayout.computeBounds(640, 360, false);
        ScrollbarGeometry geo = AdvancementsLayout.computeSidebarScrollbar(b, 25);
        assertTrue(geo.maxScroll() > 0);
        int midScroll = geo.maxScroll() / 2;
        int thumbY = AdvancementsLayout.computeThumbY(geo, midScroll);
        int back = AdvancementsLayout.scrollForThumbY(geo, geo.trackY(), thumbY - geo.trackY());
        assertTrue(Math.abs(back - midScroll) <= 4);

        Point p = AdvancementsLayout.clampCardPosition(410, 220, 26, 26, 180, 90, 427, 240);
        assertTrue(p.x() >= AdvancementsLayout.SCREEN_EDGE_MARGIN);
        assertTrue(p.x() + 180 <= 427 - AdvancementsLayout.SCREEN_EDGE_MARGIN);
        assertTrue(p.y() >= AdvancementsLayout.SCREEN_EDGE_MARGIN);
        assertTrue(p.y() + 90 <= 240 - AdvancementsLayout.SCREEN_EDGE_MARGIN);
    }

    @Test
    void categoryOrderingPlacesVanillaTabsInCanonicalOrderThenAlphabeticalModded() {
        assertTrue(AdvancementsLayout.compareCategories("minecraft:story/root", "Minecraft", "minecraft:nether/root", "Nether") < 0);
        assertTrue(AdvancementsLayout.compareCategories("minecraft:nether/root", "Nether", "minecraft:end/root", "The End") < 0);
        assertTrue(AdvancementsLayout.compareCategories("minecraft:husbandry/root", "Husbandry", "alexsmobs:root", "Alex's Mobs") < 0);
        assertTrue(AdvancementsLayout.compareCategories("alexsmobs:root", "Alex's Mobs", "twilightforest:root", "Twilight Forest") < 0);
    }

    @Test
    void statusFilterCyclesAndMatchesCorrectly() {
        assertEquals(StatusFilter.INCOMPLETE, StatusFilter.ALL.next());
        assertEquals(StatusFilter.COMPLETED, StatusFilter.INCOMPLETE.next());
        assertEquals(StatusFilter.ALL, StatusFilter.COMPLETED.next());
        assertTrue(StatusFilter.ALL.matches(true) && StatusFilter.ALL.matches(false));
        assertTrue(StatusFilter.INCOMPLETE.matches(false));
        assertFalse(StatusFilter.INCOMPLETE.matches(true));
        assertTrue(StatusFilter.COMPLETED.matches(true));
        assertFalse(StatusFilter.COMPLETED.matches(false));
    }
}
