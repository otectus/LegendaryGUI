package dev.otectus.legendarygui.mixin.client.compat.ftblibrary.ftbquests;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.ModalPanel;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.otectus.legendarygui.client.compat.ftbquests.QuestGuiLayout;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Confines modal backdrop dimming inside the windowed {@link QuestScreen}, restores widget clipping
 * and disables depth testing after draw so Legendary Tabs stay crisp on top, and centers
 * {@link ViewQuestPanel}.
 */
@Mixin(BaseScreen.class)
public abstract class BaseScreenQuestModalMixin extends Panel {
    protected BaseScreenQuestModalMixin(Panel parent) {
        super(parent);
    }

    @Redirect(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/icon/Color4I;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"
            ),
            remap = false
    )
    private void legendarygui$dimInsideQuestWindow(Color4I color, GuiGraphics graphics, int x, int y, int w, int h) {
        if ((Object) this instanceof QuestScreen && LegendaryGuiConfig.enableFtbQuests()) {
            color.draw(
                    graphics,
                    this.getX() + QuestGuiLayout.FRAME_INSET_X,
                    this.getY() + QuestGuiLayout.FRAME_INSET_Y,
                    this.width - QuestGuiLayout.FRAME_INSET_X * 2,
                    this.height - QuestGuiLayout.FRAME_INSET_Y * 2
            );
            return;
        }
        color.draw(graphics, x, y, w, h);
    }

    @Inject(
            method = "draw(Lnet/minecraft/client/gui/GuiGraphics;Ldev/ftb/mods/ftblibrary/ui/Theme;IIII)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$restoreQuestWindowState(GuiGraphics graphics, Theme theme, int x, int y, int w, int h, CallbackInfo ci) {
        if ((Object) this instanceof QuestScreen && LegendaryGuiConfig.enableFtbQuests()) {
            this.setOnlyRenderWidgetsInside(true);
            this.setOnlyInteractWithWidgetsInside(true);
            RenderSystem.disableDepthTest();
        }
    }

    @Inject(
            method = "pushModalPanel(Ldev/ftb/mods/ftblibrary/ui/ModalPanel;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void legendarygui$centerViewQuestPanel(ModalPanel modalPanel, CallbackInfo ci) {
        if ((Object) this instanceof QuestScreen && LegendaryGuiConfig.enableFtbQuests() && modalPanel instanceof ViewQuestPanel) {
            modalPanel.setPos((this.width - modalPanel.width) / 2, (this.height - modalPanel.height) / 2);
        }
    }
}
