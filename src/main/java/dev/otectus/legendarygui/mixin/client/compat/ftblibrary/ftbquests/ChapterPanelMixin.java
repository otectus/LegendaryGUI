package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.ChapterPanel;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the slide-out {@link ChapterPanel} bounded inside the windowed {@link QuestScreen} frame
 * and suppresses off-window rendering and mouse interception while collapsed.
 */
@Mixin(ChapterPanel.class)
public abstract class ChapterPanelMixin extends Panel {
    @Shadow(remap = false) @Final private QuestScreen questScreen;
    @Shadow(remap = false) boolean expanded;

    @Shadow(remap = false)
    abstract boolean isPinned();

    protected ChapterPanelMixin(Panel parent) {
        super(parent);
    }

    @Unique
    private boolean legendarygui$isDrawerVisible() {
        return (this.expanded || this.isPinned()) && !this.questScreen.isViewingQuest();
    }

    @Override
    public boolean shouldDraw() {
        if (!LegendaryGuiConfig.enableFtbQuests()) return super.shouldDraw();
        return this.legendarygui$isDrawerVisible() && super.shouldDraw();
    }

    @Override
    public boolean isEnabled() {
        if (!LegendaryGuiConfig.enableFtbQuests()) return super.isEnabled();
        return this.legendarygui$isDrawerVisible() && super.isEnabled();
    }

    @Inject(method = "getX()I", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$drawerScreenX(CallbackInfoReturnable<Integer> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        int originX = this.questScreen.getX();
        cir.setReturnValue(this.legendarygui$isDrawerVisible()
                ? originX + QuestGuiLayout.FRAME_INSET_X
                : originX - this.width);
    }

    @Inject(method = "checkMouseOver(II)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$ignoreHiddenMouseOver(int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        if (!this.legendarygui$isDrawerVisible()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$clampDrawerToWindow(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests()) return;
        int maxW = Math.max(108, this.questScreen.width * 56 / 100);
        int w = Math.min(this.width, maxW);
        int relX = this.legendarygui$isDrawerVisible() ? QuestGuiLayout.FRAME_INSET_X : -w;
        int h = this.questScreen.height - QuestGuiLayout.FRAME_INSET_Y * 2;
        this.setPosAndSize(relX, QuestGuiLayout.FRAME_INSET_Y, w, h);
        for (Widget widget : this.widgets) {
            widget.setWidth(w);
        }
        this.setOnlyRenderWidgetsInside(true);
        this.setOnlyInteractWithWidgetsInside(true);
        if (this.getContentHeight() <= this.height) {
            this.setScrollY(0.0D);
        }
    }

    @Inject(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void legendarygui$drawUnifiedDrawer(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests() || !LegendaryGuiTheme.isDarkStone()) return;
        LegendaryGuiChrome.drawDrawer(graphics, x, y, w, h, true);
        ci.cancel();
    }

    @Inject(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$resetDepthAfterDrawer(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            RenderSystem.disableDepthTest();
        }
    }
}
