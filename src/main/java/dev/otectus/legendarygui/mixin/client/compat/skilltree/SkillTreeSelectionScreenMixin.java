package dev.otectus.legendarygui.mixin.client.compat.skilltree;

import daripher.skilltree.client.screen.SkillTreeSelectionScreen;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Frames Passive Skill Tree's {@link SkillTreeSelectionScreen} inside a compact unified slab so
 * navigating between multiple trees keeps Legendary Tabs anchored smoothly.
 */
@Mixin(SkillTreeSelectionScreen.class)
public abstract class SkillTreeSelectionScreenMixin extends Screen {
    protected SkillTreeSelectionScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"))
    private void legendarygui$beginSelectionBg(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        super.renderBackground(graphics);
        LegendaryGuiLayout.WindowRect rect = LegendaryGuiLayout.compactWindow(this.width, this.height);
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);
        graphics.enableScissor(rect.innerX() + 1, rect.innerY() + 1, rect.innerRight() - 1, rect.innerBottom() - 1);
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("RETURN"))
    private void legendarygui$endSelectionBg(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        graphics.disableScissor();
        LegendaryGuiLayout.WindowRect rect = LegendaryGuiLayout.compactWindow(this.width, this.height);
        LegendaryGuiChrome.drawWellBorder(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), LegendaryGuiTheme.isDarkStone());
    }
}
