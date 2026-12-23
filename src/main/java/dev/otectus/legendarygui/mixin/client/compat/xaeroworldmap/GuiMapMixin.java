package dev.otectus.legendarygui.mixin.client.compat.xaeroworldmap;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.otectus.legendarygui.client.compat.xaeroworldmap.XaeroWorldMapIntegration;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sfiomn.legendarytabs.client.screens.NextTabsButton;
import sfiomn.legendarytabs.client.screens.TabButton;
import xaero.map.gui.GuiMap;
import xaero.map.gui.dropdown.rightclick.GuiRightClickMenu;

/**
 * Frames Xaero's World Map ({@link GuiMap}) inside a centered {@link LegendaryGuiLayout#wideWindow}
 * container using post-FBO physical-pixel GL scissor (keeping world coordinates, right-click menus,
 * and waypoint hitboxes 100% exact), repositions edge buttons cleanly inside the well with automatic
 * overflow column wrapping, and adds a compact Windowed/Fullscreen toggle button.
 */
@Mixin(GuiMap.class)
public abstract class GuiMapMixin extends Screen {
    @Unique private static final int LS$TOGGLE_SIZE = 16;

    @Shadow(remap = false) private Button settingsButton;
    @Shadow(remap = false) private Button caveModeButton;
    @Shadow(remap = false) private Button dimensionToggleButton;
    @Shadow(remap = false) private Button hopButton;
    @Shadow(remap = false) private EditBox hopInputBox;
    @Shadow(remap = false) private Button attachedCameraButton;
    @Shadow(remap = false) private Button waypointsButton;
    @Shadow(remap = false) private Button renderWaypointsButton;
    @Shadow(remap = false) private Button playersButton;
    @Shadow(remap = false) private Button radarButton;
    @Shadow(remap = false) private Button claimsButton;
    @Shadow(remap = false) private Button exportButton;
    @Shadow(remap = false) private Button keybindingsButton;
    @Shadow(remap = false) private Button zoomInButton;
    @Shadow(remap = false) private Button zoomOutButton;
    @Shadow(remap = false) private GuiRightClickMenu rightClickMenu;
    @Shadow(remap = false) private int mouseBlockPosX;
    @Shadow(remap = false) private int mouseBlockPosZ;
    @Shadow(remap = false) private static boolean hiddenUI;

    @Unique private boolean ls$scissorActive = false;

    protected GuiMapMixin(Component title) {
        super(title);
    }

    @Unique
    private boolean ls$isWindowed() {
        return LegendaryGuiConfig.enableXaeroWorldMap() && !XaeroWorldMapIntegration.isFullscreenExpanded();
    }

    @Unique
    private LegendaryGuiLayout.WindowRect ls$window() {
        return LegendaryGuiLayout.wideWindow(this.width, this.height);
    }

    @Unique
    private int ls$toggleBtnX() {
        if (ls$isWindowed()) {
            return ls$window().innerRight() - LS$TOGGLE_SIZE - 4;
        }
        return this.width - 54;
    }

    @Unique
    private int ls$toggleBtnY() {
        if (ls$isWindowed()) {
            return ls$window().innerY() + 4;
        }
        return 6;
    }

    @Unique
    private boolean ls$isOverToggle(double mx, double my) {
        int tx = ls$toggleBtnX();
        int ty = ls$toggleBtnY();
        return mx >= tx && mx < tx + LS$TOGGLE_SIZE && my >= ty && my < ty + LS$TOGGLE_SIZE;
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$repositionEdgeButtons(CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int ix = rect.innerX() + 3;
        int iy = rect.innerY() + 3;
        int ir = rect.innerRight() - 3;
        int ib = rect.innerBottom() - 3;

        Set<Object> placed = Collections.newSetFromMap(new IdentityHashMap<>());
        if (this.settingsButton != null) {
            this.settingsButton.setPosition(ix, iy);
            placed.add(this.settingsButton);
        }

        // Left vertical stack (anchored upward from bottom-left of well)
        Button[] leftStack = new Button[]{
                this.caveModeButton,
                this.dimensionToggleButton,
                this.hopButton,
                this.attachedCameraButton
        };
        int ly = ib - 20;
        for (Button btn : leftStack) {
            if (btn != null && this.children().contains(btn)) {
                btn.setPosition(ix, ly);
                placed.add(btn);
                ly -= 20;
            }
        }
        if (this.hopInputBox != null && this.hopButton != null) {
            this.hopInputBox.setPosition(ix + 22, this.hopButton.getY());
            placed.add(this.hopInputBox);
        }

        // Right vertical stack with clean 2-column overflow wrap if viewport height is compact
        Button[] rightStack = new Button[]{
                this.waypointsButton,
                this.renderWaypointsButton,
                this.playersButton,
                this.radarButton,
                this.claimsButton,
                this.exportButton,
                this.keybindingsButton,
                this.zoomOutButton,
                this.zoomInButton
        };
        int colX = ir - 20;
        int ry = ib - 20;
        int topLimit = iy + LS$TOGGLE_SIZE + 8;
        for (Button btn : rightStack) {
            if (btn != null && this.children().contains(btn)) {
                if (ry < topLimit) {
                    colX -= 22;
                    ry = ib - 20;
                }
                btn.setPosition(colX, ry);
                placed.add(btn);
                ry -= 20;
            }
        }

        // Sweep any remaining Xaero or addon edge buttons (e.g. map switcher '≡') inside the framed well
        int leftColX = ix;
        int leftTopLimit = iy + 24;
        for (GuiEventListener child : this.children()) {
            if (!(child instanceof AbstractWidget widget) || placed.contains(widget)) {
                continue;
            }
            if (widget instanceof TabButton || widget instanceof NextTabsButton) {
                continue;
            }
            int wx = widget.getX();
            int wy = widget.getY();
            int ww = widget.getWidth();
            int wh = widget.getHeight();
            if (wx < rect.innerX()) {
                if (ly < leftTopLimit) {
                    leftColX += 22;
                    ly = ib - Math.max(20, wh);
                }
                widget.setPosition(leftColX, ly);
                ly -= Math.max(20, wh);
            } else if (wx + ww > rect.innerRight()) {
                if (ry < topLimit) {
                    colX -= 22;
                    ry = ib - Math.max(20, wh);
                }
                widget.setPosition(colX, ry);
                ry -= Math.max(20, wh);
            } else if (wy < rect.innerY() || wy + wh > rect.innerBottom()) {
                int clampedX = Math.max(ix, Math.min(wx, ir - ww));
                int clampedY = Math.max(iy, Math.min(wy, ib - wh));
                widget.setPosition(clampedX, clampedY);
            }
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void legendarygui$drawBackdropAndSlab(GuiGraphics graphics, int scaledMouseX, int scaledMouseY, float delta, CallbackInfo ci) {
        this.ls$scissorActive = false;
        if (!ls$isWindowed()) return;
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        LegendaryGuiLayout.WindowRect rect = ls$window();
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);
        graphics.flush();
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lxaero/map/graphics/ImprovedFramebuffer;bindDefaultFramebuffer(Lnet/minecraft/client/Minecraft;)V",
                    shift = At.Shift.AFTER,
                    remap = false
            )
    )
    private void legendarygui$enablePostFboScissor(GuiGraphics graphics, int scaledMouseX, int scaledMouseY, float delta, CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        Minecraft mc = Minecraft.getInstance();
        LegendaryGuiLayout.WindowRect rect = ls$window();
        double scale = mc.getWindow().getGuiScale();
        int fbH = mc.getWindow().getHeight();
        int sx = Math.max(0, (int) Math.floor((rect.innerX() + 1) * scale));
        int sy = Math.max(0, (int) Math.floor(fbH - (rect.innerBottom() - 1) * scale));
        int sw = Math.max(1, (int) Math.ceil((rect.innerW() - 2) * scale));
        int sh = Math.max(1, (int) Math.ceil((rect.innerH() - 2) * scale));
        RenderSystem.enableScissor(sx, sy, sw, sh);
        this.ls$scissorActive = true;
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lxaero/map/gui/ScreenBase;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"
            )
    )
    private void legendarygui$endScissorAndDrawCoords(GuiGraphics graphics, int scaledMouseX, int scaledMouseY, float delta, CallbackInfo ci) {
        if (!ls$isWindowed()) return;
        graphics.flush();
        if (this.ls$scissorActive) {
            RenderSystem.disableScissor();
            this.ls$scissorActive = false;
        }
        LegendaryGuiLayout.WindowRect rect = ls$window();
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawWellBorder(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);

        if (!hiddenUI && rect.containsInner(scaledMouseX, scaledMouseY)) {
            String coords = "X: " + this.mouseBlockPosX + "  Z: " + this.mouseBlockPosZ;
            int cw = this.font.width(coords) + 8;
            int cx = rect.innerX() + (rect.innerW() - cw) / 2;
            int cy = rect.innerY() + 4;
            graphics.fill(cx, cy, cx + cw, cy + 12, 0xAA101010);
            graphics.drawString(this.font, coords, cx + 4, cy + 2, 0xFFEAE2D0, false);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void legendarygui$finishWindowRender(GuiGraphics graphics, int scaledMouseX, int scaledMouseY, float delta, CallbackInfo ci) {
        if (this.ls$scissorActive) {
            RenderSystem.disableScissor();
            this.ls$scissorActive = false;
        }
        if (!LegendaryGuiConfig.enableXaeroWorldMap()) return;
        boolean dark = LegendaryGuiTheme.isDarkStone();
        int tx = ls$toggleBtnX();
        int ty = ls$toggleBtnY();
        boolean hovered = ls$isOverToggle(scaledMouseX, scaledMouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 1020.0F);
        LegendaryGuiChrome.drawIconButton(graphics, tx, ty, LS$TOGGLE_SIZE, hovered, false, dark);
        LegendaryGuiChrome.drawExpandIcon(graphics, tx, ty, XaeroWorldMapIntegration.isFullscreenExpanded(), hovered, dark);
        graphics.pose().popPose();
        if (hovered) {
            LegendaryGuiChrome.drawTooltipAt(
                    graphics, this.font,
                    List.of(Component.translatable("gui.legendarygui.map.fullscreen_toggle")),
                    scaledMouseX, scaledMouseY);
        }
        RenderSystem.disableDepthTest();
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$handleToggleAndGuardClick(double mx, double my, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableXaeroWorldMap()) return;
        if (button == 0 && ls$isOverToggle(mx, my)) {
            XaeroWorldMapIntegration.toggleFullscreenExpanded();
            this.init(Minecraft.getInstance(), this.width, this.height);
            cir.setReturnValue(true);
            return;
        }
        if (ls$isWindowed() && this.rightClickMenu == null && !ls$window().containsInner(mx, my)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardScroll(double mx, double my, double wheel, CallbackInfoReturnable<Boolean> cir) {
        if (ls$isWindowed() && !ls$window().containsInner(mx, my)) {
            cir.setReturnValue(false);
        }
    }
}
