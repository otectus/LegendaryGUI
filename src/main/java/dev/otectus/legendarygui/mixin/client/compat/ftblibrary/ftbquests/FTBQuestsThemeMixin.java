package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.WidgetType;
import dev.ftb.mods.ftbquests.client.gui.FTBQuestsTheme;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the unified Dark Stone palette, recessed slots, button plates, scrollbars, and context
 * panels to {@link FTBQuestsTheme} when Dark Stone is active; preserves vanilla FTB styling otherwise.
 */
@Mixin(FTBQuestsTheme.class)
public abstract class FTBQuestsThemeMixin {
    @Unique private static final Color4I LS$TEXT_NORMAL = Color4I.rgb(LegendaryGuiPalette.TEXT_PRIMARY_RGB);
    @Unique private static final Color4I LS$TEXT_HOVER = Color4I.rgb(LegendaryGuiPalette.TEXT_HOVER_RGB);
    @Unique private static final Color4I LS$TEXT_DISABLED = Color4I.rgb(LegendaryGuiPalette.TEXT_DISABLED_RGB);

    @Unique
    private static boolean ls$active() {
        return LegendaryGuiConfig.enableFtbQuests() && LegendaryGuiTheme.isDarkStone();
    }

    @Inject(method = "getContentColor(Ldev/ftb/mods/ftblibrary/ui/WidgetType;)Ldev/ftb/mods/ftblibrary/icon/Color4I;", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$contentColor(WidgetType type, CallbackInfoReturnable<Color4I> cir) {
        if (!ls$active()) return;
        if (type == WidgetType.DISABLED) {
            cir.setReturnValue(LS$TEXT_DISABLED);
        } else if (type == WidgetType.MOUSE_OVER) {
            cir.setReturnValue(LS$TEXT_HOVER);
        } else {
            cir.setReturnValue(LS$TEXT_NORMAL);
        }
    }

    @Inject(method = "drawButton(Lnet/minecraft/client/gui/GuiGraphics;IIIILdev/ftb/mods/ftblibrary/ui/WidgetType;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$button(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawButtonPlate(graphics, x, y, w, h, type == WidgetType.DISABLED, type == WidgetType.MOUSE_OVER);
        ci.cancel();
    }

    @Inject(method = "drawContainerSlot(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$slot(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawRecessedSlot(graphics, x, y, w, h);
        ci.cancel();
    }

    @Inject(method = "drawPanelBackground(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$panel(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawRecessedSlot(graphics, x, y, w, h);
        ci.cancel();
    }

    @Inject(method = "drawContextMenuBackground(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$contextMenu(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawContextPanel(graphics, x, y, w, h);
        ci.cancel();
    }

    @Inject(method = "drawScrollBarBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIILdev/ftb/mods/ftblibrary/ui/WidgetType;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$scrollTrack(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawScrollTrack(graphics, x, y, w, h);
        ci.cancel();
    }

    @Inject(method = "drawScrollBar(Lnet/minecraft/client/gui/GuiGraphics;IIIILdev/ftb/mods/ftblibrary/ui/WidgetType;Z)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$scrollThumb(GuiGraphics graphics, int x, int y, int w, int h, WidgetType type, boolean vertical, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawScrollThumb(graphics, x, y, w, h, type == WidgetType.MOUSE_OVER);
        ci.cancel();
    }

    @Inject(method = "drawTextBox(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$textBox(GuiGraphics graphics, int x, int y, int w, int h, CallbackInfo ci) {
        if (!ls$active()) return;
        LegendaryGuiChrome.drawRecessedSlot(graphics, x, y, w, h);
        ci.cancel();
    }
}
