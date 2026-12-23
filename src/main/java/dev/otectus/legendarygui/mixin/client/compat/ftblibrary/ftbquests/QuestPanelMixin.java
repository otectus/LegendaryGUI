package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestPanelZoomAccess;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestScreenZoomAccess;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuestPanel.class)
public abstract class QuestPanelMixin extends Panel implements QuestPanelZoomAccess {
    @Shadow(remap = false) @Final private QuestScreen questScreen;
    @Shadow(remap = false) private double questMinX;
    @Shadow(remap = false) private double questMinY;
    @Shadow(remap = false) private double questMaxX;
    @Shadow(remap = false) private double questMaxY;
    @Shadow(remap = false) double centerQuestX;
    @Shadow(remap = false) double centerQuestY;

    protected QuestPanelMixin(Panel parent) {
        super(parent);
    }

    @Override
    public double legendarygui$questXAtLocal(double localX) {
        double sw = ((QuestScreenZoomAccess) this.questScreen).legendarygui$scrollWidth();
        return QuestGuiLayout.questCoordAtLocal(this.getScrollX(), localX, sw, this.questMinX, this.questMaxX - this.questMinX);
    }

    @Override
    public double legendarygui$questYAtLocal(double localY) {
        double sh = ((QuestScreenZoomAccess) this.questScreen).legendarygui$scrollHeight();
        return QuestGuiLayout.questCoordAtLocal(this.getScrollY(), localY, sh, this.questMinY, this.questMaxY - this.questMinY);
    }

    @Override
    public void legendarygui$updateCenterQuestPos() {
        QuestScreenZoomAccess access = (QuestScreenZoomAccess) this.questScreen;
        double sw = access.legendarygui$scrollWidth();
        double sh = access.legendarygui$scrollHeight();
        double dx = this.questMaxX - this.questMinX;
        double dy = this.questMaxY - this.questMinY;
        if (sw > 0.0D && dx > 0.0D) {
            this.centerQuestX = QuestGuiLayout.questCoordAtLocal(this.getScrollX(), this.width / 2.0D, sw, this.questMinX, dx);
        }
        if (sh > 0.0D && dy > 0.0D) {
            this.centerQuestY = QuestGuiLayout.questCoordAtLocal(this.getScrollY(), this.height / 2.0D, sh, this.questMinY, dy);
        }
    }

    @Override
    public void legendarygui$applyAnchoredZoom(double anchorQuestX, double anchorQuestY, double localX, double localY) {
        this.alignWidgets();
        QuestScreenZoomAccess access = (QuestScreenZoomAccess) this.questScreen;
        double sw = access.legendarygui$scrollWidth();
        double sh = access.legendarygui$scrollHeight();
        double newScrollX = QuestGuiLayout.scrollForAnchoredQuest(
                anchorQuestX, localX, sw, this.width, this.questMinX, this.questMaxX - this.questMinX);
        double newScrollY = QuestGuiLayout.scrollForAnchoredQuest(
                anchorQuestY, localY, sh, this.height, this.questMinY, this.questMaxY - this.questMinY);
        this.setScrollX(newScrollX);
        this.setScrollY(newScrollY);
        this.legendarygui$updateCenterQuestPos();
    }

    @Inject(method = "<init>(Ldev/ftb/mods/ftblibrary/ui/Panel;)V", at = @At("RETURN"), remap = false)
    private void legendarygui$clipQuestViewport(Panel parent, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.setOnlyRenderWidgetsInside(true);
            this.setOnlyInteractWithWidgetsInside(true);
        }
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$fitInsideWell(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.setPosAndSize(
                QuestGuiLayout.QUEST_PANEL_X,
                QuestGuiLayout.QUEST_PANEL_Y,
                QuestGuiLayout.questPanelWidth(this.questScreen.width),
                QuestGuiLayout.questPanelHeight(this.questScreen.height)
        );
    }

    @Inject(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftbquests/client/gui/quests/QuestPanel;drawStatusBar(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;Lcom/mojang/blaze3d/vertex/PoseStack;)V"
            ),
            remap = false
    )
    private void legendarygui$fixCenterBeforeStatusBar(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.legendarygui$updateCenterQuestPos();
        }
    }

    @Inject(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$fixCenterAfterDraw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.legendarygui$updateCenterQuestPos();
        }
    }

    @Inject(method = "withPreservedPos(Ljava/util/function/Consumer;)V", at = @At("HEAD"), remap = false)
    private void legendarygui$syncCenterBeforePreservedPos(Consumer<QuestPanel> r, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.legendarygui$updateCenterQuestPos();
        }
    }

    @Inject(method = "resetScroll()V", at = @At("RETURN"), remap = false)
    private void legendarygui$onResetScroll(CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            ((QuestScreenZoomAccess) this.questScreen).legendarygui$cancelZoomAnimation();
            this.legendarygui$updateCenterQuestPos();
        }
    }

    @Inject(method = "scrollTo(DD)V", at = @At("RETURN"), remap = false)
    private void legendarygui$onScrollTo(double x, double y, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            ((QuestScreenZoomAccess) this.questScreen).legendarygui$cancelZoomAnimation();
            this.legendarygui$updateCenterQuestPos();
        }
    }
}
