package dev.otectus.legendarygui.client.compat.ftbquests;

public interface QuestPanelZoomAccess {
    double legendarygui$questXAtLocal(double localX);

    double legendarygui$questYAtLocal(double localY);

    void legendarygui$applyAnchoredZoom(double anchorQuestX, double anchorQuestY, double localX, double localY);

    void legendarygui$updateCenterQuestPos();
}
