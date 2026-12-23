package dev.otectus.legendarygui.mixin.client.legendarytabs;

import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sfiomn.legendarytabs.api.tabs_menu.TabBase;
import sfiomn.legendarytabs.client.screens.TabButton;

/**
 * Enhances Legendary Tabs' {@link TabButton} without touching {@code DataDrivenTabBase} (which
 * references optional Curios classes in bytecode and cannot be frame-recomputed when Curios is
 * absent). Resolves active-tab highlighting, supports direct conflict-free tab opening, and renders
 * seamless right-docked vertical side tabs on ultra-tall containers.
 */
@Mixin(TabButton.class)
public abstract class TabButtonMixin extends Button {
    @Shadow(remap = false) public TabBase tabBase;
    @Shadow(remap = false) public Player player;
    @Shadow(remap = false) public Screen screen;
    @Shadow(remap = false) public boolean isDisabled;

    protected TabButtonMixin(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration narration) {
        super(x, y, width, height, message, onPress, narration);
    }

    @Inject(method = "setTabBase(Lsfiomn/legendarytabs/api/tabs_menu/TabBase;)V", at = @At("RETURN"), remap = false)
    private void legendarygui$resolveActiveTab(TabBase tabBase, CallbackInfo ci) {
        Boolean resolved = UnifiedTabCoordinator.resolveCurrentlyUsed(tabBase, this.screen);
        if (resolved != null) {
            this.isDisabled = resolved;
        }
    }

    @Inject(method = "onPress()V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$tryCustomOpen(CallbackInfo ci) {
        if (!this.isDisabled && this.tabBase != null && this.player != null) {
            if (UnifiedTabCoordinator.tryOpenTab(this.tabBase, this.player)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$renderRightDockTab(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.tabBase == null || !UnifiedTabCoordinator.isRightDocked(this.screen)) {
            return;
        }
        boolean darkStone = LegendaryGuiTheme.isDarkStone();
        boolean hovered = this.isMouseOver(mouseX, mouseY);
        LegendaryGuiChrome.drawRightDockTab(
                graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(),
                this.isDisabled, hovered, darkStone);
        ResourceLocation iconTexture = this.tabBase.getIconTexture();
        if (iconTexture != null) {
            int iconX = this.getX() + (this.getWidth() - TabBase.ICON_SIZE) / 2;
            int iconY = this.getY() + (this.getHeight() - TabBase.ICON_SIZE) / 2;
            graphics.blit(
                    iconTexture,
                    iconX, iconY,
                    this.tabBase.getIconTexX(), this.tabBase.getIconTexY(),
                    TabBase.ICON_SIZE, TabBase.ICON_SIZE,
                    TabBase.ICON_SIZE, TabBase.ICON_SIZE);
        }
        ci.cancel();
    }
}
