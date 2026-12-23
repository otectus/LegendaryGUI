package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.TabButton;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TabButton.class)
public abstract class TabButtonSideRailMixin extends Button {
    protected TabButtonSideRailMixin(Panel panel, Component title, Icon icon) {
        super(panel, title, icon);
    }

    @Inject(
            method = "<init>(Ldev/ftb/mods/ftblibrary/ui/Panel;Lnet/minecraft/network/chat/Component;Ldev/ftb/mods/ftblibrary/icon/Icon;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$fitSideRail(Panel panel, Component title, Icon icon, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableFtbQuests()) {
            this.setSize(QuestGuiLayout.RAIL_WIDTH, 18);
        }
    }

    @Inject(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void legendarygui$drawRailButton(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableFtbQuests() || !LegendaryGuiTheme.isDarkStone()) return;
        if (this.isMouseOver()) {
            LegendaryGuiChrome.drawRailHover(graphics, x, y, w, h);
        }
        this.icon.draw(graphics, x + (w - 16) / 2, y + (h - 16) / 2, 16, 16);
        ci.cancel();
    }
}
