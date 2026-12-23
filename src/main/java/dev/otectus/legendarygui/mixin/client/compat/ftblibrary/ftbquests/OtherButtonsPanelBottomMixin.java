package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanelBottom;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OtherButtonsPanelBottom.class)
public abstract class OtherButtonsPanelBottomMixin extends OtherButtonsPanel {
    protected OtherButtonsPanelBottomMixin(Panel panel) {
        super(panel);
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$anchorBottomRightRail(CallbackInfo ci) {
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
                QuestGuiLayout.bottomRailY(this.questScreen.height, this.height),
                QuestGuiLayout.RAIL_WIDTH,
                this.height
        );
    }
}
