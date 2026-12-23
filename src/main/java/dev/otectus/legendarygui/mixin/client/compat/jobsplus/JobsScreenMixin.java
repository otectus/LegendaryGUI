package dev.otectus.legendarygui.mixin.client.compat.jobsplus;

import com.daqem.jobsplus.client.gui.jobs.JobsScreen;
import com.daqem.jobsplus.client.gui.jobs.components.JobsComponent;
import com.daqem.uilib.api.component.IComponent;
import com.daqem.uilib.gui.AbstractScreen;
import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures Jobs+ 2.x's open spellbook clears the tucked top Legendary Tabs strip on tighter GUI
 * scales and renders the tabs immediately after the dimmed screen backdrop (behind the leather
 * book cover and jagged parchment edge) so they attach like real bookmarked tabs.
 */
@Mixin(JobsScreen.class)
public abstract class JobsScreenMixin extends AbstractScreen {
    protected JobsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$ensureTabClearance(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableJobsPlus() || !LegendaryGuiConfig.enforceTabClearance()) return;
        // Tabs tuck +6px behind the leather cover, so only 16px above JobsComponent top is needed for 22px tabs.
        int minTop = 18;
        for (IComponent component : this.getComponents()) {
            if (component instanceof JobsComponent jc) {
                int centeredY = (this.height - jc.getHeight()) / 2;
                int clearedY = centeredY >= minTop ? centeredY : Math.min(minTop, Math.max(0, this.height - jc.getHeight() - 2));
                if (clearedY != jc.getY()) {
                    jc.decenterVertically();
                    jc.setY(clearedY);
                }
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        if (LegendaryGuiConfig.enableJobsPlus()) {
            UnifiedTabCoordinator.renderBehindTabs(this, graphics, mouseX, mouseY, partialTick);
        }
    }
}
