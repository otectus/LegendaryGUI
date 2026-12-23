package dev.otectus.legendarygui.mixin.client.compat.skilltree;

import daripher.skilltree.client.widget.Button;
import daripher.skilltree.client.widget.Label;
import daripher.skilltree.client.widget.ProgressBar;
import daripher.skilltree.client.widget.ScrollableComponentList;
import daripher.skilltree.client.widget.SkillTreeWidgets;
import daripher.skilltree.client.widget.TextField;
import daripher.skilltree.client.widget.group.WidgetGroup;
import daripher.skilltree.config.ServerConfig;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Repositions Passive Skill Tree's toolbar controls (Search, Buy, Points, Confirm/Cancel, Show Stats,
 * XP bar, Stats drawer) cleanly inside the unified container well.
 */
@Mixin(SkillTreeWidgets.class)
public abstract class SkillTreeWidgetsMixin extends WidgetGroup<AbstractWidget> {
    @Shadow(remap = false) private Button buyButton;
    @Shadow(remap = false) private Label pointsInfo;
    @Shadow(remap = false) private ProgressBar progressBar;
    @Shadow(remap = false) private ScrollableComponentList statsInfo;

    protected SkillTreeWidgetsMixin(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    @Inject(method = "init()V", at = @At("RETURN"), remap = false)
    private void legendarygui$offsetControlsIntoWindow(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        int ox = this.getX();
        int oy = this.getY();
        if (ox == 0 && oy == 0) return;

        int pad = 6;
        int availW = Math.max(120, this.width - pad * 2);
        int compactBtnW = Math.min(96, Math.max(52, (availW - 18) / 4));

        Button showStatsBtn = null;
        TextField searchField = null;
        Button confirmBtn = null;
        Button cancelBtn = null;
        for (AbstractWidget w : this.widgets) {
            if (w instanceof TextField tf) {
                searchField = tf;
            } else if (w instanceof Button b && b != this.buyButton) {
                if (showStatsBtn == null) {
                    showStatsBtn = b;
                } else if (confirmBtn == null) {
                    confirmBtn = b;
                } else if (cancelBtn == null) {
                    cancelBtn = b;
                }
            }
        }

        int row1Y = oy + 5;
        int row2Y = oy + 23;
        if (searchField != null) {
            searchField.setX(ox + pad);
            searchField.setY(row1Y);
            searchField.setWidth(compactBtnW);
        }
        if (showStatsBtn != null) {
            showStatsBtn.setWidth(compactBtnW);
            showStatsBtn.setX(ox + this.width - pad - compactBtnW);
            showStatsBtn.setY(row1Y);
        }
        if (this.buyButton != null && this.pointsInfo != null) {
            if (ServerConfig.enable_exp_exchange) {
                int centerGap = 6;
                this.buyButton.setWidth(compactBtnW);
                this.buyButton.setX(ox + this.width / 2 - centerGap / 2 - compactBtnW);
                this.buyButton.setY(row1Y);
                this.pointsInfo.setWidth(compactBtnW);
                this.pointsInfo.setX(ox + this.width / 2 + centerGap / 2);
                this.pointsInfo.setY(row1Y);
            } else {
                this.pointsInfo.setWidth(compactBtnW);
                this.pointsInfo.setX(ox + (this.width - compactBtnW) / 2);
                this.pointsInfo.setY(row1Y);
            }
        }
        if (confirmBtn != null && cancelBtn != null) {
            int pairW = Math.min(84, compactBtnW);
            confirmBtn.setWidth(pairW);
            confirmBtn.setX(ox + this.width / 2 - 4 - pairW);
            confirmBtn.setY(row2Y);
            cancelBtn.setWidth(pairW);
            cancelBtn.setX(ox + this.width / 2 + 4);
            cancelBtn.setY(row2Y);
        }
        if (this.progressBar != null) {
            int barW = this.progressBar.getWidth();
            this.progressBar.setX(ox + (this.width - barW) / 2);
            this.progressBar.setY(oy + this.height - 16);
        }
        if (this.statsInfo != null) {
            this.statsInfo.setY(oy + 42);
            this.statsInfo.setHeight(Math.max(40, this.height - 62));
        }
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void legendarygui$keepStatsInsideWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree() || this.statsInfo == null) return;
        this.statsInfo.setY(this.getY() + 42);
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At(value = "INVOKE", target = "Ldaripher/skilltree/client/widget/group/WidgetGroup;renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void legendarygui$fixStatsXBeforeSuper(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree() || this.statsInfo == null) return;
        this.statsInfo.setX(this.getX() + this.width - this.statsInfo.getWidth() - 6);
    }
}
