package dev.otectus.legendarygui.client.compat.ftbquests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuestGuiLayoutTest {
    @Test
    void sideRailsAndViewportFitSymmetricallyInsideSlab() {
        int w = QuestGuiLayout.windowWidth(640);
        int h = QuestGuiLayout.windowHeight(360);
        assertEquals(324, w);
        assertEquals(208, h);
        assertEquals(w - QuestGuiLayout.FRAME_INSET_X - QuestGuiLayout.RAIL_WIDTH, QuestGuiLayout.rightRailX(w));
        assertEquals(QuestGuiLayout.WELL_X + QuestGuiLayout.wellWidth(w), QuestGuiLayout.rightRailX(w));
        assertEquals(QuestGuiLayout.wellWidth(w) - 2, QuestGuiLayout.questPanelWidth(w));
        assertEquals(QuestGuiLayout.wellHeight(h) - 2, QuestGuiLayout.questPanelHeight(h));
    }

    @Test
    void smoothZoomConvergesAndAnchorsQuestCoordinate() {
        double target = QuestGuiLayout.stepTargetZoom(QuestGuiLayout.DEFAULT_ZOOM, 2.0D);
        assertTrue(target > QuestGuiLayout.DEFAULT_ZOOM && target <= QuestGuiLayout.MAX_ZOOM);

        double z = QuestGuiLayout.DEFAULT_ZOOM;
        for (int i = 0; i < 60; i++) {
            z = QuestGuiLayout.smoothZoom(z, target, 0.016D);
        }
        assertEquals(target, z, 1.0E-6D);

        double scroll0 = 120.0D;
        double local = 90.0D;
        double q = QuestGuiLayout.questCoordAtLocal(scroll0, local, 600.0D, -10.0D, 20.0D);
        double scroll1 = QuestGuiLayout.scrollForAnchoredQuest(q, local, 900.0D, 240, -10.0D, 20.0D);
        double qAfter = QuestGuiLayout.questCoordAtLocal(scroll1, local, 900.0D, -10.0D, 20.0D);
        assertEquals(q, qAfter, 1.0E-6D);
    }
}
