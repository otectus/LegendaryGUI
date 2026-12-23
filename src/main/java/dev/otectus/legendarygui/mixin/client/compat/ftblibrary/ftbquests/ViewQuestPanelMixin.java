package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.BlankPanel;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.TextField;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ViewQuestPanel.class)
public abstract class ViewQuestPanelMixin extends ModalPanel {
    @Shadow(remap = false) @Final private QuestScreen questScreen;
    @Shadow(remap = false) private Quest quest;
    @Shadow(remap = false) private Icon icon;
    @Shadow(remap = false) private BlankPanel panelContent;
    @Shadow(remap = false) private TextField titleField;

    protected ViewQuestPanelMixin(Panel panel) {
        super(panel);
    }

    @ModifyArg(
            method = "addWidgets()V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/ui/TextField;setMaxWidth(I)Ldev/ftb/mods/ftblibrary/ui/TextField;",
                    ordinal = 0
            ),
            index = 0,
            remap = false
    )
    private int legendarygui$clampTitleMaxWidth(int maxWidth) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return maxWidth;
        return Math.min(maxWidth, Math.max(120, this.questScreen.width - 74));
    }

    @ModifyVariable(
            method = "addWidgets()V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftbquests/client/gui/quests/ViewQuestPanel;setWidth(I)V"
            ),
            index = 3,
            remap = false
    )
    private int legendarygui$clampModalWidth(int w) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return w;
        int maxW = Math.max(181, this.questScreen.width - 20);
        if ((maxW & 1) == 0) {
            maxW--;
        }
        int clamped = Math.min(w, maxW);
        if ((clamped & 1) == 0) {
            clamped++;
        }
        if (this.titleField != null) {
            this.titleField.setPosAndSize(27, 4, clamped - 54, this.titleField.height);
        }
        return clamped;
    }

    @Inject(method = "addWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$fitAndStyleModal(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests() || this.quest == null) return;

        int maxH = Math.max(100, this.questScreen.height - 16);
        if (this.height > maxH) {
            this.setHeight(maxH);
            if (this.panelContent != null) {
                this.panelContent.setHeight(this.height - 17);
            }
        }
        this.setPos((this.questScreen.width - this.width) / 2, (this.questScreen.height - this.height) / 2);

        if (!LegendaryGuiTheme.isDarkStone()) return;

        if (this.titleField != null) {
            this.titleField.setText(
                    this.quest.getTitle().copy().withStyle(
                            Style.EMPTY.withColor(TextColor.fromRgb(LegendaryGuiPalette.TEXT_TITLE_RGB))
                    )
            );
        }

        if (this.panelContent != null) {
            for (Widget widget : this.panelContent.getWidgets()) {
                if (widget instanceof TextField textField && textField.textColor != null) {
                    int rgb = textField.textColor.rgb() & 0x00FFFFFF;
                    if (rgb == 0x5555FF) {
                        textField.setColor(Color4I.rgb(LegendaryGuiPalette.TEXT_TASKS_RGB));
                    } else if (rgb == 0xFFAA00) {
                        textField.setColor(Color4I.rgb(LegendaryGuiPalette.TEXT_REWARDS_RGB));
                    }
                }
            }
        }
    }

    @Inject(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void legendarygui$drawUnifiedQuestCard(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests() || !LegendaryGuiTheme.isDarkStone()) return;
        int dividerY = this.panelContent != null ? this.panelContent.getY() : y + 18;
        LegendaryGuiChrome.drawModalCard(graphics, x, y, w, h, dividerY);

        if (this.titleField != null && this.panelContent != null) {
            int iconSize = Math.min(16, this.titleField.height + 2);
            this.icon.draw(graphics, x + 4, y + 4, iconSize, iconSize);
            if (this.quest != null && ClientQuestFile.INSTANCE != null && ClientQuestFile.INSTANCE.selfTeamData != null
                    && ClientQuestFile.INSTANCE.selfTeamData.getMilliSecondsUntilRepeatable(this.quest) > 0L) {
                Icons.TIME.draw(graphics, x + 6 + iconSize, y + 4, iconSize, iconSize);
            }
        }
        ci.cancel();
    }
}
