package dev.otectus.legendarygui.mixin.client.compat.epicfight;

import dev.otectus.legendarygui.client.compat.epicfight.EpicFightIntegration;
import dev.otectus.legendarygui.client.host.UnifiedTabCoordinator;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.gui.screen.SkillEditScreen;

/**
 * Relocates Epic Fight {@link SkillEditScreen}'s vertical slot-scroll arrows when {@code maxScroll > 0}
 * so the upward arrow no longer collides with the top Legendary Tabs strip, and renders tabs behind
 * the panel border on tight 240px viewports where top clearance is 20px instead of 22px.
 */
@Mixin(SkillEditScreen.class)
public abstract class SkillEditScreenMixin extends Screen {
    @Unique private int ls$lastMouseX;
    @Unique private int ls$lastMouseY;
    @Unique private float ls$lastPartialTick;

    protected SkillEditScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void legendarygui$relocateScrollArrows(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enableEpicFight()) return;
        int panelLeft = this.width / 2 - EpicFightIntegration.PANEL_WIDTH / 2;
        int panelTop = this.height / 2 - EpicFightIntegration.PANEL_HEIGHT / 2;
        int arrowX = Math.max(2, panelLeft - 18);

        for (GuiEventListener child : this.children()) {
            if (child instanceof Button btn && btn.getClass().getName().endsWith("$ScrollArrow")) {
                if (btn.getY() < panelTop) {
                    btn.setPosition(arrowX, panelTop + 18);
                } else {
                    btn.setPosition(arrowX, panelTop + EpicFightIntegration.PANEL_HEIGHT - 34);
                }
            }
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void legendarygui$captureMouse(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        this.ls$lastMouseX = mouseX;
        this.ls$lastMouseY = mouseY;
        this.ls$lastPartialTick = partialTick;
    }

    @Inject(
            method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void legendarygui$renderBehindTabsOnTightViewport(GuiGraphics graphics, CallbackInfo ci) {
        if (LegendaryGuiConfig.enableEpicFight()) {
            UnifiedTabCoordinator.renderBehindTabs(this, graphics, this.ls$lastMouseX, this.ls$lastMouseY, this.ls$lastPartialTick);
        }
    }
}
