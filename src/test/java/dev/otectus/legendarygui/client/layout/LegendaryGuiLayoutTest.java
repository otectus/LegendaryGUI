package dev.otectus.legendarygui.client.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LegendaryGuiLayoutTest {
    @ParameterizedTest
    @CsvSource({
            "427, 240",   // 1280x720 @ scale 3
            "640, 360",   // 1920x1080 @ scale 3
            "960, 540",   // 1920x1080 @ scale 2
            "480, 270",   // 1920x1080 @ scale 4
            "853, 480",   // 2560x1440 @ scale 3
            "320, 240"    // Small window
    })
    void allWindowLayoutsStayCenteredWithTabClearance(int screenW, int screenH) {
        for (LegendaryGuiLayout.WindowRect rect : new LegendaryGuiLayout.WindowRect[]{
                LegendaryGuiLayout.compactWindow(screenW, screenH),
                LegendaryGuiLayout.mediumWindow(screenW, screenH),
                LegendaryGuiLayout.wideWindow(screenW, screenH)
        }) {
            assertEquals((screenW - rect.w()) / 2, rect.x(), "Window must stay horizontally centered");
            assertEquals((screenH - rect.h()) / 2, rect.y(), "Window must stay vertically centered");
            assertTrue(rect.y() >= LegendaryGuiLayout.TAB_HEIGHT,
                    () -> "Window top " + rect.y() + " must clear 22px tabs at " + screenW + "x" + screenH);
            assertTrue(rect.right() <= screenW);
            assertTrue(rect.bottom() <= screenH);
            assertTrue(rect.innerX() > rect.x() && rect.innerRight() < rect.right());
            assertTrue(rect.innerY() > rect.y() && rect.innerBottom() < rect.bottom());
            assertTrue(rect.innerW() >= 32 && rect.innerH() >= 32);
        }
    }

    @Test
    void ensureTopClearancePushesJobsPlusBelowTabsWithoutBottomClip() {
        // Jobs+ 2.x JobsComponent is 302x206; at 427x240 centeredTop is 17 (< 24).
        int cleared = LegendaryGuiLayout.ensureTopClearance(17, 206, 240);
        assertEquals(LegendaryGuiLayout.MIN_TOP_CLEARANCE, cleared);
        assertTrue(cleared + 206 <= 240);
    }

    @Test
    void ensureTopClearanceClampsSafelyOnVeryShortViewport() {
        int cleared = LegendaryGuiLayout.ensureTopClearance(2, 206, 210);
        assertEquals(2, cleared);
        assertTrue(cleared + 206 <= 210);
    }

    @Test
    void safeTabStripYClampsUltraTallContainersWhenEnabled() {
        // Quark Oddities backpack is 224px tall -> at 427x240 hostTop = 8 -> raw tab Y = -14.
        assertEquals(0, LegendaryGuiLayout.safeTabStripY(8, 0, true));
        assertEquals(-14, LegendaryGuiLayout.safeTabStripY(8, 0, false));
        assertEquals(6, LegendaryGuiLayout.safeTabStripY(28, 0, true));
    }

    @ParameterizedTest
    @CsvSource({
            "134, 2, 17",  // Backpacked 3.0.9 cream header plate
            "176, 2, 17",  // Vanilla Inventory / Reskillable / BodyHealth
            "188, 2, 17",  // Map Atlases inset leather width
            "230, 2, 17",  // Sophisticated Diamond Backpack
            "248, 2, 17",  // Diet
            "290, 2, 17",  // Jobs+ inset book width
            "324, 2, 17"   // Advancements / FTB Quests / FTB Teams
    })
    void horizontalTabCapacityNeverOverhangsNextTabsButton(int hostWidth, int offsetX, int totalTabs) {
        int cap = LegendaryGuiLayout.horizontalTabCapacity(hostWidth, offsetX, totalTabs);
        assertTrue(cap >= 1 && cap < totalTabs);
        int nextButtonRight = offsetX + cap * LegendaryGuiLayout.TAB_PITCH + LegendaryGuiLayout.NEXT_BUTTON_WIDTH;
        assertTrue(nextButtonRight <= hostWidth,
                () -> "NextTabsButton right edge " + nextButtonRight + " must stay inside hostWidth " + hostWidth + " (cap=" + cap + ")");
    }

    @Test
    void verticalTabCapacityFitsRightDockedUltraTallContainersWithoutOverflow() {
        // Backpacked 3.0.9 lower inventory edge (99px): fits all 4 tabs cleanly, or 3 tabs + chevron when >4
        assertEquals(4, LegendaryGuiLayout.verticalTabCapacity(99, 4));
        int bp3Cap = LegendaryGuiLayout.verticalTabCapacity(99, 17);
        assertEquals(3, bp3Cap);
        assertTrue(bp3Cap * LegendaryGuiLayout.SIDE_TAB_PITCH + LegendaryGuiLayout.SIDE_NEXT_HEIGHT <= 99);

        // Sophisticated Diamond Backpack right wall below settings gear (~114px)
        int sbpCap = LegendaryGuiLayout.verticalTabCapacity(114, 17);
        assertEquals(4, sbpCap);
        assertTrue(sbpCap * LegendaryGuiLayout.SIDE_TAB_PITCH + LegendaryGuiLayout.SIDE_NEXT_HEIGHT <= 114);

        // Quark Oddities BackpackInventoryScreen right wall (~216px)
        int quarkCap = LegendaryGuiLayout.verticalTabCapacity(216, 17);
        assertEquals(8, quarkCap);
        assertTrue(quarkCap * LegendaryGuiLayout.SIDE_TAB_PITCH + LegendaryGuiLayout.SIDE_NEXT_HEIGHT <= 216);
    }

    @Test
    void tabHostBoundsAttachmentModeFactories() {
        assertEquals(TabHostBounds.AttachmentMode.TOP_OVERLAY, TabHostBounds.of(0, 22, 176, 166).mode());
        assertEquals(TabHostBounds.AttachmentMode.TOP_BEHIND, TabHostBounds.topBehind(10, 28, 290, 204).mode());
        TabHostBounds dock = TabHostBounds.rightDock(301, 12, 216);
        assertEquals(TabHostBounds.AttachmentMode.RIGHT_DOCK, dock.mode());
        assertEquals(LegendaryGuiLayout.SIDE_TAB_WIDTH, dock.width());
    }
}
