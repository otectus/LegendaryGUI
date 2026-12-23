package dev.otectus.legendarygui.mixin.client.compat.journeymap;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.compat.journeymap.JourneyMapIntegration;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.List;
import journeymap.client.ui.component.buttons.IntSliderButton;
import journeymap.client.ui.component.screens.JmUILegacy;
import journeymap.client.ui.fullscreen.Fullscreen;
import journeymap.client.ui.fullscreen.FullscreenTextBoxButton;
import journeymap.client.ui.fullscreen.FullscreenThemeDropdownButton;
import journeymap.client.ui.theme.ThemeButton;
import journeymap.client.ui.theme.ThemeToolbar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Frames JourneyMap's {@link Fullscreen} map inside a centered {@link LegendaryGuiLayout#wideWindow}
 * slab using physical-pixel GL scissor (preserving 100% exact block/waypoint coordinates),
 * repositions JourneyMap's toolbars inside the well, guards out-of-well input, and adds a compact
 * Windowed/Fullscreen toggle button.
 */
@Mixin(Fullscreen.class)
public abstract class FullscreenMixin extends JmUILegacy {
    @Unique private static final int LS$TOGGLE_SIZE = 16;

    @Shadow(remap = false) private ThemeToolbar zoomToolbar;
    @Shadow(remap = false) private ThemeToolbar searchToolBar;
    @Shadow(remap = false) private FullscreenTextBoxButton searchTextX;
    @Shadow(remap = false) private FullscreenTextBoxButton searchTextZ;
    @Shadow(remap = false) private ThemeToolbar mapTypeToolbar;
    @Shadow(remap = false) private ThemeToolbar optionsToolbar;
    @Shadow(remap = false) private ThemeToolbar menuToolbar;
    @Shadow(remap = false) private ThemeToolbar addonToolbar;
    @Shadow(remap = false) private ThemeButton buttonClose;
    @Shadow(remap = false) private ThemeButton buttonAlert;
    @Shadow(remap = false) private ThemeButton buttonLayers;
    @Shadow(remap = false) private FullscreenThemeDropdownButton buttonTheme;
    @Shadow(remap = false) private IntSliderButton sliderCaveLayer;

    protected FullscreenMixin(String title) {
        super(title);
    }

    @Unique
    private boolean ls$isWindowed() {
        return LegendaryGuiConfig.enableJourneyMap() && !JourneyMapIntegration.isFullscreenExpanded();
    }

    @Unique
    private LegendaryGuiLayout.WindowRect ls$window() {
        return LegendaryGuiLayout.wideWindow(this.width, this.height);
    }

    @Unique
    private int ls$toggleBtnX() {
        if (ls$isWindowed()) {
            LegendaryGuiLayout.WindowRect rect = ls$window();
            int closeLeft = this.buttonClose != null ? this.buttonClose.getX() : (rect.innerRight() - 22);
            return Math.max(rect.innerX() + 4, closeLeft - LS$TOGGLE_SIZE - 3);
        }
        int closeLeft = this.buttonClose != null ? this.buttonClose.getX() : (this.width - 26);
        return Math.max(4, closeLeft - LS$TOGGLE_SIZE - 4);
    }

    @Unique
    private int ls$toggleBtnY() {
        if (ls$isWindowed()) {
            return ls$window().innerY() + 4;
        }
        return this.buttonClose != null ? this.buttonClose.getY() + 2 : 6;
    }

    @Unique
    private boolean ls$isOverToggle(double mx, double my) {
        int tx = ls$toggleBtnX();
        int ty = ls$toggleBtnY();
        return mx >= tx && mx < tx + LS$TOGGLE_SIZE && my >= ty && my < ty + LS$TOGGLE_SIZE;
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$drawWindowSlab(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        super.renderBackground(graphics);
        LegendaryGuiLayout.WindowRect rect = ls$window();
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);
        ci.cancel();
    }

    @Inject(method = "drawMap(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;II)V", at = @At("HEAD"), remap = false)
    private void legendarygui$beginMapScissor(GuiGraphics graphics, MultiBufferSource.BufferSource buffers, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        graphics.flush();
        Minecraft mc = Minecraft.getInstance();
        LegendaryGuiLayout.WindowRect rect = ls$window();
        double scale = mc.getWindow().getGuiScale();
        int fbH = mc.getWindow().getHeight();
        int sx = Math.max(0, (int) Math.floor((rect.innerX() + 1) * scale));
        int sy = Math.max(0, (int) Math.floor(fbH - (rect.innerBottom() - 1) * scale));
        int sw = Math.max(1, (int) Math.ceil((rect.innerW() - 2) * scale));
        int sh = Math.max(1, (int) Math.ceil((rect.innerH() - 2) * scale));
        RenderSystem.enableScissor(sx, sy, sw, sh);
    }

    @Inject(method = "drawMap(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;II)V", at = @At("RETURN"), remap = false)
    private void legendarygui$endMapScissor(GuiGraphics graphics, MultiBufferSource.BufferSource buffers, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        buffers.endBatch();
        graphics.flush();
        RenderSystem.disableScissor();
        LegendaryGuiLayout.WindowRect rect = ls$window();
        LegendaryGuiChrome.drawWellBorder(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), LegendaryGuiTheme.isDarkStone());
    }

    @Inject(method = "drawLogo(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$hideLogoInWindowed(GuiGraphics graphics, CallbackInfo ci) {
        if (ls$isWindowed()) {
            ci.cancel();
        }
    }

    @Inject(method = "layoutButtons(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("RETURN"), remap = false)
    private void legendarygui$layoutInsideWell(GuiGraphics graphics, CallbackInfo ci) {
        if (!ls$isWindowed() || this.mapTypeToolbar == null) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int pad = this.mapTypeToolbar.getToolbarSpec().padding;
        int ix = rect.innerX() + 4;
        int iy = rect.innerY() + 4;
        int ir = rect.innerRight() - 4;
        int ib = rect.innerBottom() - 4;
        int midY = rect.innerY() + rect.innerH() / 2;
        int midX = rect.innerX() + rect.innerW() / 2;

        if (this.zoomToolbar != null) {
            this.zoomToolbar.layoutCenteredVertical(ix, midY, true, pad);
        }
        if (this.searchToolBar != null && this.zoomToolbar != null) {
            this.searchToolBar.layoutHorizontal(this.zoomToolbar.getRightX() + 2, this.zoomToolbar.getY() + 1, true, 7, true);
            if (this.searchTextX != null) this.searchTextX.setX(this.searchTextX.getX() + 3);
            if (this.searchTextZ != null) this.searchTextZ.setX(this.searchTextZ.getX() + 2);
        }
        if (this.addonToolbar != null) {
            this.addonToolbar.layoutCenteredVertical(ir - this.addonToolbar.getWidth(), midY, true, pad);
        }
        if (this.buttonClose != null) {
            this.buttonClose.leftOf(ir).below(iy);
        }
        if (this.buttonAlert != null && this.buttonClose != null) {
            this.buttonAlert.leftOf(ir).below(this.buttonClose, pad);
        }
        if (this.buttonTheme != null) {
            this.buttonTheme.rightOf(ix).above(ib);
        }

        int topAvail = Math.max(80, rect.innerW() - 68);
        int combined = this.mapTypeToolbar.getWidth() + (this.optionsToolbar != null ? this.optionsToolbar.getWidth() + 6 : 0);
        if (combined <= topAvail && this.optionsToolbar != null) {
            int startX = midX - combined / 2;
            this.mapTypeToolbar.layoutHorizontal(startX + this.mapTypeToolbar.getWidth(), iy, false, pad);
            this.optionsToolbar.layoutHorizontal(this.mapTypeToolbar.getRightX() + 6, iy, true, pad);
            this.optionsToolbar.visible = true;
        } else {
            this.mapTypeToolbar.layoutCenteredHorizontal(midX, iy, true, pad);
            if (this.optionsToolbar != null) {
                this.optionsToolbar.layoutCenteredHorizontal(midX, iy + this.mapTypeToolbar.getHeight() + 3, true, pad);
                this.optionsToolbar.visible = true;
            }
        }

        if (this.menuToolbar != null) {
            this.menuToolbar.layoutCenteredHorizontal(midX, ib - this.menuToolbar.getHeight(), true, pad);
        }
        if (this.sliderCaveLayer != null && this.sliderCaveLayer.isVisible() && this.buttonLayers != null) {
            this.sliderCaveLayer.below(this.buttonLayers, 1).centerHorizontalOn(this.buttonLayers.getCenterX());
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void legendarygui$renderToggleButton(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableJourneyMap()) return;
        boolean dark = LegendaryGuiTheme.isDarkStone();
        int tx = ls$toggleBtnX();
        int ty = ls$toggleBtnY();
        boolean hovered = ls$isOverToggle(mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 1020.0F);
        LegendaryGuiChrome.drawIconButton(graphics, tx, ty, LS$TOGGLE_SIZE, hovered, false, dark);
        LegendaryGuiChrome.drawExpandIcon(graphics, tx, ty, JourneyMapIntegration.isFullscreenExpanded(), hovered, dark);
        graphics.pose().popPose();
        if (hovered) {
            LegendaryGuiChrome.drawTooltipAt(
                    graphics, this.font,
                    List.of(Component.translatable("gui.legendarygui.map.fullscreen_toggle")),
                    mouseX, mouseY);
        }
        RenderSystem.disableDepthTest();
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$handleToggleAndGuardClick(double mouseX, double mouseY, int mouseButton, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableJourneyMap()) return;
        if (mouseButton == 0 && ls$isOverToggle(mouseX, mouseY)) {
            JourneyMapIntegration.toggleFullscreenExpanded();
            this.init(Minecraft.getInstance(), this.width, this.height);
            cir.setReturnValue(true);
            return;
        }
        if (ls$isWindowed() && !ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardDrag(double mouseX, double mouseY, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (ls$isWindowed() && !ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardScroll(double mouseX, double mouseY, double wheel, CallbackInfoReturnable<Boolean> cir) {
        if (ls$isWindowed() && !ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }
}
