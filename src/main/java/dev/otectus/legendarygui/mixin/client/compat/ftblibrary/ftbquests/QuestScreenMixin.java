package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.gui.quests.ExpandChaptersButton;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanelBottom;
import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanelTop;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperties;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestPanelZoomAccess;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestScreenZoomAccess;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(QuestScreen.class)
public abstract class QuestScreenMixin extends BaseScreen implements QuestScreenZoomAccess {
    @Shadow(remap = false) @Final ExpandChaptersButton expandChaptersButton;
    @Shadow(remap = false) @Final public QuestPanel questPanel;
    @Shadow(remap = false) @Final public OtherButtonsPanelBottom otherButtonsBottomPanel;
    @Shadow(remap = false) @Final public OtherButtonsPanelTop otherButtonsTopPanel;
    @Shadow(remap = false) double scrollWidth;
    @Shadow(remap = false) double scrollHeight;
    @Shadow(remap = false) int zoom;
    @Shadow(remap = false) MouseButton grabbed;
    @Shadow(remap = false) Chapter selectedChapter;

    @Unique private double ls$targetZoom = QuestGuiLayout.DEFAULT_ZOOM;
    @Unique private double ls$displayZoom = QuestGuiLayout.DEFAULT_ZOOM;
    @Unique private int ls$lastSyncedZoom = 16;
    @Unique private boolean ls$zoomAnimating = false;
    @Unique private long ls$lastZoomNanos = 0L;
    @Unique private double ls$anchorQuestX = 0.0D;
    @Unique private double ls$anchorQuestY = 0.0D;
    @Unique private double ls$anchorLocalX = 0.0D;
    @Unique private double ls$anchorLocalY = 0.0D;

    @Unique
    private void ls$syncExternalZoom() {
        if (this.zoom != this.ls$lastSyncedZoom) {
            double clamped = Mth.clamp((double) this.zoom, QuestGuiLayout.MIN_ZOOM, QuestGuiLayout.MAX_ZOOM);
            this.ls$targetZoom = clamped;
            this.ls$displayZoom = clamped;
            this.ls$lastSyncedZoom = this.zoom;
            this.ls$zoomAnimating = false;
        }
    }

    @Unique
    private void ls$startZoomTarget(double newTarget) {
        this.ls$syncExternalZoom();
        if (this.selectedChapter == null) {
            return;
        }
        double clampedTarget = Mth.clamp(newTarget, QuestGuiLayout.MIN_ZOOM, QuestGuiLayout.MAX_ZOOM);
        if (Math.abs(clampedTarget - this.ls$targetZoom) < 1.0E-4D && !this.ls$zoomAnimating) {
            return;
        }
        QuestPanelZoomAccess panelAccess = (QuestPanelZoomAccess) this.questPanel;
        double localX = this.questPanel.isMouseOver()
                ? Mth.clamp((double) (this.getMouseX() - this.questPanel.getX()), 0.0D, (double) this.questPanel.width)
                : this.questPanel.width / 2.0D;
        double localY = this.questPanel.isMouseOver()
                ? Mth.clamp((double) (this.getMouseY() - this.questPanel.getY()), 0.0D, (double) this.questPanel.height)
                : this.questPanel.height / 2.0D;
        this.ls$anchorLocalX = localX;
        this.ls$anchorLocalY = localY;
        this.ls$anchorQuestX = panelAccess.legendarygui$questXAtLocal(localX);
        this.ls$anchorQuestY = panelAccess.legendarygui$questYAtLocal(localY);
        this.ls$targetZoom = clampedTarget;
        this.zoom = Mth.clamp((int) Math.round(clampedTarget), 4, 28);
        this.ls$lastSyncedZoom = this.zoom;
        this.grabbed = null;
        if (!this.ls$zoomAnimating) {
            this.ls$lastZoomNanos = Util.getNanos() - 8_000_000L;
            this.ls$zoomAnimating = true;
        }
    }

    @Override
    public double legendarygui$scrollWidth() {
        return this.scrollWidth;
    }

    @Override
    public double legendarygui$scrollHeight() {
        return this.scrollHeight;
    }

    @Override
    public void legendarygui$cancelZoomAnimation() {
        this.ls$syncExternalZoom();
        if (this.ls$zoomAnimating) {
            this.ls$displayZoom = this.ls$targetZoom;
            this.ls$zoomAnimating = false;
        }
    }

    @Inject(method = "onInit()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$useCompactWindow(CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        Window window = this.getScreen();
        this.setSize(
                QuestGuiLayout.windowWidth(window.getGuiScaledWidth()),
                QuestGuiLayout.windowHeight(window.getGuiScaledHeight())
        );
        this.setOnlyRenderWidgetsInside(true);
        this.setOnlyInteractWithWidgetsInside(true);
        this.questPanel.setOnlyRenderWidgetsInside(true);
        this.questPanel.setOnlyInteractWithWidgetsInside(true);
        cir.setReturnValue(true);
    }

    @Inject(method = "drawDefaultBackground(Lnet/minecraft/client/gui/GuiGraphics;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$drawScreenDimBackdrop(GuiGraphics graphics, CallbackInfoReturnable<Boolean> cir) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$insetWindowRails(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        int railRightX = QuestGuiLayout.rightRailX(this.width);
        this.expandChaptersButton.setPosAndSize(
                QuestGuiLayout.FRAME_INSET_X,
                QuestGuiLayout.FRAME_INSET_Y,
                QuestGuiLayout.RAIL_WIDTH,
                this.height - QuestGuiLayout.FRAME_INSET_Y * 2
        );
        this.otherButtonsTopPanel.setPosAndSize(
                railRightX,
                QuestGuiLayout.topRailY(),
                QuestGuiLayout.RAIL_WIDTH,
                this.otherButtonsTopPanel.height
        );
        this.otherButtonsBottomPanel.setPosAndSize(
                railRightX,
                QuestGuiLayout.bottomRailY(this.height, this.otherButtonsBottomPanel.height),
                QuestGuiLayout.RAIL_WIDTH,
                this.otherButtonsBottomPanel.height
        );
        this.questPanel.setPosAndSize(
                QuestGuiLayout.QUEST_PANEL_X,
                QuestGuiLayout.QUEST_PANEL_Y,
                QuestGuiLayout.questPanelWidth(this.width),
                QuestGuiLayout.questPanelHeight(this.height)
        );
    }

    @Inject(method = "addZoom(D)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$smoothAddZoom(double up, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.ls$syncExternalZoom();
        if (up != 0.0D) {
            this.ls$startZoomTarget(QuestGuiLayout.stepTargetZoom(this.ls$targetZoom, up));
        }
        ci.cancel();
    }

    @Redirect(
            method = "keyPressed(Ldev/ftb/mods/ftblibrary/ui/input/Key;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftbquests/client/gui/quests/QuestScreen;addZoom(D)V"
            ),
            remap = false
    )
    private void legendarygui$smoothResetZoomKey(QuestScreen instance, double up) {
        if (!LegendaryGuiConfig.enableFtbQuests()) {
            instance.addZoom(up);
            return;
        }
        this.ls$startZoomTarget(QuestGuiLayout.DEFAULT_ZOOM);
    }

    @Inject(method = "getZoom()I", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$displayIntZoom(CallbackInfoReturnable<Integer> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.ls$syncExternalZoom();
        cir.setReturnValue(Mth.clamp((int) Math.round(this.ls$displayZoom), 4, 28));
    }

    @Inject(method = "getQuestButtonSize()D", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$smoothQuestButtonSize(CallbackInfoReturnable<Double> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.ls$syncExternalZoom();
        cir.setReturnValue(this.ls$displayZoom * 3.0D / 2.0D);
    }

    @Inject(method = "getQuestButtonSpacing()D", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$smoothQuestButtonSpacing(CallbackInfoReturnable<Double> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.ls$syncExternalZoom();
        double spacing = ThemeProperties.QUEST_SPACING.get(this.selectedChapter);
        cir.setReturnValue(this.ls$displayZoom * spacing / 4.0D);
    }

    @Inject(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            remap = false
    )
    private void legendarygui$stepSmoothZoom(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        this.ls$syncExternalZoom();
        if (!this.ls$zoomAnimating) {
            return;
        }
        if (this.grabbed != null || this.selectedChapter == null) {
            this.ls$displayZoom = this.ls$targetZoom;
            this.ls$zoomAnimating = false;
        } else {
            long now = Util.getNanos();
            double dt = (now - this.ls$lastZoomNanos) * 1.0E-9D;
            this.ls$lastZoomNanos = now;
            this.ls$displayZoom = QuestGuiLayout.smoothZoom(this.ls$displayZoom, this.ls$targetZoom, dt);
            if (this.ls$displayZoom == this.ls$targetZoom) {
                this.ls$zoomAnimating = false;
            }
        }
        if (this.selectedChapter != null) {
            ((QuestPanelZoomAccess) this.questPanel).legendarygui$applyAnchoredZoom(
                    this.ls$anchorQuestX,
                    this.ls$anchorQuestY,
                    this.ls$anchorLocalX,
                    this.ls$anchorLocalY
            );
        }
    }

    @Redirect(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/ui/BaseScreen;drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V"
            ),
            remap = false
    )
    private void legendarygui$drawWindowChrome(BaseScreen instance, GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        if (!LegendaryGuiConfig.enableFtbQuests()) {
            super.drawBackground(graphics, theme, x, y, w, h);
            return;
        }
        QuestGuiLayout.drawQuestWindowBackground(graphics, x, y, w, h, LegendaryGuiTheme.isDarkStone());
    }

    @Redirect(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            slice = @Slice(
                    to = @At(
                            value = "FIELD",
                            target = "Ldev/ftb/mods/ftbquests/client/gui/quests/QuestScreen;grabbed:Ldev/ftb/mods/ftblibrary/ui/input/MouseButton;"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/icon/Color4I;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"
            ),
            remap = false
    )
    private void legendarygui$skipLegacySideStrips(Color4I color, GuiGraphics graphics, int x, int y, int w, int h) {
        if (!LegendaryGuiConfig.enableFtbQuests()) {
            color.draw(graphics, x, y, w, h);
        }
    }

    @Redirect(
            method = "drawForeground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/ui/GuiHelper;drawHollowRect(Lnet/minecraft/client/gui/GuiGraphics;IIIILdev/ftb/mods/ftblibrary/icon/Color4I;Z)V"
            ),
            remap = false
    )
    private void legendarygui$skipOuterSquareBorder(GuiGraphics graphics, int x, int y, int w, int h, Color4I color, boolean roundEdges) {
        if (!LegendaryGuiConfig.enableFtbQuests()) {
            dev.ftb.mods.ftblibrary.ui.GuiHelper.drawHollowRect(graphics, x, y, w, h, color, roundEdges);
        }
    }

    @Inject(
            method = "drawForeground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$resetDepthAfterForeground(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            RenderSystem.disableDepthTest();
        }
    }
}
