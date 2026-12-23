package dev.otectus.legendarygui.mixin.client.compat.epicskills;

import com.yesman.epicskills.client.gui.screen.SkillTreeScreen;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Clips Epic Fight: Skill Tree's {@link SkillTreeScreen.TreePage} node graph to the unified
 * inner viewport well instead of full screen edges.
 */
@Mixin(SkillTreeScreen.TreePage.class)
public abstract class TreePageMixin {
    @Redirect(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V")
    )
    private void legendarygui$clipTreeToWell(GuiGraphics graphics, int minX, int minY, int maxX, int maxY) {
        if (!LegendaryGuiConfig.enableEpicSkills()) {
            graphics.enableScissor(minX, minY, maxX, maxY);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        LegendaryGuiLayout.WindowRect rect = LegendaryGuiLayout.wideWindow(sw, sh);
        graphics.enableScissor(rect.innerX() + 40, rect.innerY() + 31, rect.innerRight() - 1, rect.innerBottom() - 1);
    }
}
