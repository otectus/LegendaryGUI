package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanelTop;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OtherButtonsPanelTop.class)
public abstract class OtherButtonsPanelTopMixin extends OtherButtonsPanel {
    protected OtherButtonsPanelTopMixin(Panel panel) {
        super(panel);
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$anchorTopRightRail(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        for (Widget widget : this.widgets) {
            int clampedWidth = QuestGuiLayout.railChildWidth(widget.width);
            if (widget.width != clampedWidth) {
                widget.setWidth(clampedWidth);
            }
            widget.setX(QuestGuiLayout.railChildX(clampedWidth));
        }
        this.setPosAndSize(
                QuestGuiLayout.rightRailX(this.questScreen.width),
                QuestGuiLayout.topRailY(),
                QuestGuiLayout.RAIL_WIDTH,
                this.height
        );
    }
}
