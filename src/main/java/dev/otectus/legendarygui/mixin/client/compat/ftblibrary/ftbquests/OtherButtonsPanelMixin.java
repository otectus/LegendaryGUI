package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanel;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OtherButtonsPanel.class)
public abstract class OtherButtonsPanelMixin extends Panel {
    protected OtherButtonsPanelMixin(Panel parent) {
        super(parent);
    }

    @Inject(method = "<init>(Ldev/ftb/mods/ftblibrary/ui/Panel;)V", at = @At("RETURN"), remap = false)
    private void legendarygui$initRailWidth(Panel parent, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.setWidth(QuestGuiLayout.RAIL_WIDTH);
        }
    }
}
