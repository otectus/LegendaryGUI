package dev.otectus.legendarygui.mixin.client.compat.reskillable;

import dev.otectus.legendarygui.client.compat.reskillable.ReskillableIntegration;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.bandit.reskillable.client.screen.SkillScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Reskillable Reimagined's {@code SubPageLayout.TOP} pagination buttons from colliding
 * with top Legendary Tabs and preserves selected Skills/Perks page and subpage across tab switches.
 */
@Mixin(SkillScreen.class)
public abstract class SkillScreenMixin extends Screen {
    @Shadow(remap = false) private int page;
    @Shadow(remap = false) private int skillSubPage;
    @Shadow(remap = false) private int perkSubPage;
    @Shadow(remap = false) private Button previousSkillPageButton;
    @Shadow(remap = false) private Button nextSkillPageButton;

    @Unique private boolean ls$restoredState = false;

    protected SkillScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init()V", at = @At("HEAD"))
    private void legendarygui$restoreSessionPage(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableReskillable() || !LegendaryGuiConfig.preserveSessionState()) return;
        if (!this.ls$restoredState) {
            this.ls$restoredState = true;
            this.page = ReskillableIntegration.savedPage();
            this.skillSubPage = ReskillableIntegration.savedSkillSubPage();
            this.perkSubPage = ReskillableIntegration.savedPerkSubPage();
        }
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$fixTopSubpageCollisionAndSave(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableReskillable()) return;
        ReskillableIntegration.saveState(this.page, this.skillSubPage, this.perkSubPage);

        int guiLeft = (this.width - 176) / 2;
        int guiTop = (this.height - 166) / 2;
        if (this.previousSkillPageButton != null && this.previousSkillPageButton.getY() < guiTop) {
            this.previousSkillPageButton.setPosition(guiLeft + 70, guiTop + 168);
        }
        if (this.nextSkillPageButton != null && this.nextSkillPageButton.getY() < guiTop) {
            this.nextSkillPageButton.setPosition(guiLeft + 90, guiTop + 168);
        }
    }
}
