package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbteams;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbteams.api.property.TeamProperties;
import dev.ftb.mods.ftbteams.api.property.TeamPropertyCollection;
import dev.ftb.mods.ftbteams.client.gui.MyTeamScreen;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiPalette;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unifies FTB Teams' {@link MyTeamScreen} into a container-proportioned window framed by
 * {@link LegendaryGuiChrome} with consistent top tab clearance and clean GL depth state.
 */
@Mixin(MyTeamScreen.class)
public abstract class MyTeamScreenMixin extends BaseScreen {
    @Shadow(remap = false) @Final private TeamPropertyCollection properties;
    @Shadow(remap = false) private Button settingsButton;
    @Shadow(remap = false) private Button infoButton;
    @Shadow(remap = false) private Button missingDataButton;
    @Shadow(remap = false) private Button colorButton;
    @Shadow(remap = false) private Button inviteButton;
    @Shadow(remap = false) private Button allyButton;
    @Shadow(remap = false) private Panel memberPanel;
    @Shadow(remap = false) private Panel chatPanel;
    @Shadow(remap = false) private TextBox chatBox;

    @Inject(method = "onInit()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$unifiedSize(CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enableFtbTeams()) return;
        int w = LegendaryGuiLayout.compactWidth(this.getScreen().getGuiScaledWidth());
        int h = LegendaryGuiLayout.compactHeight(this.getScreen().getGuiScaledHeight());
        this.setSize(w, h);
        this.setOnlyRenderWidgetsInside(true);
        this.setOnlyInteractWithWidgetsInside(true);
        cir.setReturnValue(true);
    }

    @Inject(method = "alignWidgets()V", at = @At("RETURN"), remap = false)
    private void legendarygui$insetTeamLayout(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbTeams()) return;
        int padX = 7;
        int padY = 6;
        int headerY = padY;
        this.colorButton.setPosAndSize(padX, headerY + 2, 12, 12);
        this.infoButton.setPosAndSize(padX + 15, headerY, 16, 16);
        if (this.missingDataButton != null) {
            this.missingDataButton.setPosAndSize(padX + 34, headerY, 16, 16);
        }

        this.settingsButton.setPosAndSize(this.width - padX - 16, headerY, 16, 16);
        this.inviteButton.setPosAndSize(this.width - padX - 34, headerY, 16, 16);
        this.allyButton.setPosAndSize(this.width - padX - 52, headerY, 16, 16);

        int bodyTop = padY + 19;
        int bodyBottom = this.height - padY;
        int bodyH = Math.max(48, bodyBottom - bodyTop);
        int memberW = Math.min(Math.max(this.memberPanel.width + 8, 108), Math.max(108, (this.width - padX * 2) * 38 / 100));

        this.memberPanel.setPosAndSize(padX + 1, bodyTop + 1, memberW - 2, bodyH - 2);
        for (Widget w : this.memberPanel.getWidgets()) {
            w.setX(1);
            w.setWidth(Math.max(16, this.memberPanel.width - 2));
        }
        this.memberPanel.setOnlyRenderWidgetsInside(true);
        this.memberPanel.setOnlyInteractWithWidgetsInside(true);

        int rightX = padX + memberW + 4;
        int rightW = Math.max(48, this.width - padX - rightX);
        int chatBoxH = 14;
        int chatH = Math.max(32, bodyH - chatBoxH - 4);
        this.chatPanel.setPosAndSize(rightX + 1, bodyTop + 1, rightW - 2, chatH - 2);
        this.chatPanel.setOnlyRenderWidgetsInside(true);
        this.chatPanel.setOnlyInteractWithWidgetsInside(true);
        this.chatBox.setPosAndSize(rightX + 1, bodyTop + chatH + 3, rightW - 2, chatBoxH - 2);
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
        int memberW = this.memberPanel.width + 2;
        LegendaryGuiChrome.drawWell(graphics, x + padX, bodyTop, memberW, bodyH, dark);

        int rightX = x + padX + memberW + 4;
        int rightW = Math.max(48, w - padX * 2 - memberW - 4);
        int chatH = this.chatPanel.height + 2;
        LegendaryGuiChrome.drawWell(graphics, rightX, bodyTop, rightW, chatH, dark);
        LegendaryGuiChrome.drawWell(graphics, rightX, bodyTop + chatH + 2, rightW, 14, dark);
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
        theme.drawString(graphics, this.properties.get(TeamProperties.DISPLAY_NAME), x + w / 2, y + 10, titleColor, Theme.CENTERED);
        RenderSystem.disableDepthTest();
        ci.cancel();
    }
}
