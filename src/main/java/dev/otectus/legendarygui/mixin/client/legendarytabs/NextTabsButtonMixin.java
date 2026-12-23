package dev.otectus.legendarygui.mixin.client.legendarytabs;

import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sfiomn.legendarytabs.client.screens.NextTabsButton;

/**
 * Renders {@link NextTabsButton} as a compact downward-pointing tab when hosted in
 * {@code RIGHT_DOCK} mode on ultra-tall containers.
 */
@Mixin(NextTabsButton.class)
public abstract class NextTabsButtonMixin extends Button {
    @Shadow(remap = false) @Final private Screen screen;

    protected NextTabsButtonMixin(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration narration) {
        super(x, y, width, height, message, onPress, narration);
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$renderRightDockNext(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!UnifiedTabCoordinator.isRightDocked(this.screen)) {
            return;
        }
        boolean hovered = this.isMouseOver(mouseX, mouseY);
        LegendaryGuiChrome.drawRightDockNextButton(
                graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(),
                hovered, LegendaryGuiTheme.isDarkStone());
        ci.cancel();
    }
}
