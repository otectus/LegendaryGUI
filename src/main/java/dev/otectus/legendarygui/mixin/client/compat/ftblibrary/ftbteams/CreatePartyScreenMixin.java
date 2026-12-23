package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbteams;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbteams.client.gui.CreatePartyScreen;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Unifies FTB Teams' {@link CreatePartyScreen} with the same container slab, recessed wells, and
 * top Legendary Tabs integration as {@code MyTeamScreen}.
 */
@Mixin(CreatePartyScreen.class)
public abstract class CreatePartyScreenMixin extends BaseScreen {
    @Shadow(remap = false) private Panel invitePanel;
    @Shadow(remap = false) private Panel settingsPanel;
    @Shadow(remap = false) private Button createTeamButton;

    @Override
    public boolean onInit() {
        if (LegendaryGuiConfig.enableFtbTeams()) {
            int w = LegendaryGuiLayout.compactWidth(this.getScreen().getGuiScaledWidth());
            int h = LegendaryGuiLayout.compactHeight(this.getScreen().getGuiScaledHeight());
            this.setSize(w, h);
            this.setOnlyRenderWidgetsInside(true);
            this.setOnlyInteractWithWidgetsInside(true);
            return true;
        }
        return super.onInit();
    }

    @Inject(method = "addWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$insetHeaderButtons(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbTeams()) return;
        int padX = 7;
        int padY = 6;
        // First two widgets added by CreatePartyScreen#addWidgets are closeButton (right) and colorButton (left)
        if (this.widgets.size() >= 2) {
            Widget closeBtn = this.widgets.get(0);
            Widget colorBtn = this.widgets.get(1);
            closeBtn.setPosAndSize(this.width - padX - 12, padY + 2, 12, 12);
            colorBtn.setPosAndSize(padX, padY + 2, 12, 12);
        }
    }

    @Override
    public void alignWidgets() {
        super.alignWidgets();
        if (!LegendaryGuiConfig.enableFtbTeams() || this.invitePanel == null || this.settingsPanel == null || this.createTeamButton == null) {
            return;
        }
        int padX = 7;
        int padY = 6;
        int bodyTop = padY + 19;
        int bodyH = Math.max(48, this.height - padY * 2 - 19);
        int inviteW = Math.min(Math.max(this.invitePanel.width + 8, 108), Math.max(108, (this.width - padX * 2) * 38 / 100));

        this.invitePanel.setPosAndSize(padX + 1, bodyTop + 1, inviteW - 2, bodyH - 2);
        for (Widget w : this.invitePanel.getWidgets()) {
            w.setX(1);
            w.setWidth(Math.max(16, this.invitePanel.width - 2));
        }
        this.invitePanel.setOnlyRenderWidgetsInside(true);
        this.invitePanel.setOnlyInteractWithWidgetsInside(true);

        int rightX = padX + inviteW + 4;
        int rightW = Math.max(48, this.width - padX - rightX);
        int btnH = 15;
        int settingsH = Math.max(32, bodyH - btnH - 4);
        this.settingsPanel.setPosAndSize(rightX + 1, bodyTop + 1, rightW - 2, settingsH - 2);
        this.settingsPanel.alignWidgets();
        this.settingsPanel.setOnlyRenderWidgetsInside(true);
        this.settingsPanel.setOnlyInteractWithWidgetsInside(true);
        this.createTeamButton.setPosAndSize(rightX, bodyTop + settingsH + 3, rightW, btnH);
    }

    @Inject(
            method = "drawBackground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void legendarygui$drawUnifiedBg(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbTeams()) return;
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, x, y, w, h);

        int padX = 7;
        int padY = 6;
        int bodyTop = y + padY + 19;
        int bodyH = Math.max(48, h - padY * 2 - 19);
        int inviteW = this.invitePanel.width + 2;
        LegendaryGuiChrome.drawWell(graphics, x + padX, bodyTop, inviteW, bodyH, dark);

        int rightX = x + padX + inviteW + 4;
        int rightW = Math.max(48, w - padX * 2 - inviteW - 4);
        int settingsH = this.settingsPanel.height + 2;
        LegendaryGuiChrome.drawWell(graphics, rightX, bodyTop, rightW, settingsH, dark);
        ci.cancel();
    }

    @Inject(
            method = "drawForeground(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void legendarygui$drawUnifiedFg(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbTeams()) return;
        super.drawForeground(graphics, theme, x, y, w, h);
        boolean dark = LegendaryGuiTheme.isDarkStone();
        Color4I titleColor = Color4I.rgb(dark ? LegendaryGuiPalette.TEXT_TITLE_RGB : (LegendaryGuiPalette.VANILLA_TEXT_TITLE & 0x00FFFFFF));
        theme.drawString(graphics, Component.translatable("ftbteams.create_party"), x + w / 2, y + 10, titleColor, Theme.CENTERED);
        RenderSystem.disableDepthTest();
        ci.cancel();
    }
}
