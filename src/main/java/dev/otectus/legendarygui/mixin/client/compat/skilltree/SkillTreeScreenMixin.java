package dev.otectus.legendarygui.mixin.client.compat.skilltree;

import com.mojang.blaze3d.systems.RenderSystem;
import daripher.skilltree.client.screen.SkillTreeScreen;
import daripher.skilltree.client.widget.SkillTreeWidgets;
import daripher.skilltree.client.widget.skill.SkillButtons;
import dev.otectus.legendarygui.client.layout.LegendaryGuiLayout;
import dev.otectus.legendarygui.client.theme.LegendaryGuiChrome;
import dev.otectus.legendarygui.client.theme.LegendaryGuiTheme;
import dev.otectus.legendarygui.config.LegendaryGuiConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Frames Passive Skill Tree's {@link SkillTreeScreen} inside a unified {@link LegendaryGuiLayout#wideWindow}
 * container with recessed well, scissored parallax background, aligned overlay, and guarded inputs.
 */
@Mixin(SkillTreeScreen.class)
public abstract class SkillTreeScreenMixin extends Screen {
    @Unique private static final ResourceLocation LS$OVERLAY = new ResourceLocation("skilltree", "textures/screen/skill_tree_overlay.png");

    @Shadow(remap = false) @Final private SkillButtons skillButtons;
    @Shadow(remap = false) @Final private SkillTreeWidgets skillTreeWidgets;
    @Shadow(remap = false) private boolean statsUpdated;

    protected SkillTreeScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private LegendaryGuiLayout.WindowRect ls$window() {
        return LegendaryGuiLayout.wideWindow(this.width, this.height);
    }

    @Inject(method = "onStatsUpdated()V", at = @At("HEAD"), cancellable = true)
    private void legendarygui$rebuildWithScreenEventsOnStats(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        this.statsUpdated = true;
        super.rebuildWidgets();
        ci.cancel();
    }

    @Inject(method = "init()V", at = @At(value = "INVOKE", target = "Ldaripher/skilltree/client/screen/SkillTreeScreen;addSkillButtons()V", remap = false))
    private void legendarygui$boundViewportBeforeBuild(CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int vx = rect.innerX() + 1;
        int vy = rect.innerY() + 1;
        int vw = rect.innerW() - 2;
        int vh = rect.innerH() - 2;

        this.skillButtons.setX(vx);
        this.skillButtons.setY(vy);
        this.skillButtons.setWidth(vw);
        this.skillButtons.setHeight(vh);

        this.skillTreeWidgets.setX(vx);
        this.skillTreeWidgets.setY(vy);
        this.skillTreeWidgets.setWidth(vw);
        this.skillTreeWidgets.setHeight(vh);
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"))
    private void legendarygui$beginWindowBg(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        super.renderBackground(graphics);
        LegendaryGuiLayout.WindowRect rect = ls$window();
        boolean dark = LegendaryGuiTheme.isDarkStone();
        LegendaryGuiChrome.drawOuterSlab(graphics, rect.x(), rect.y(), rect.w(), rect.h());
        LegendaryGuiChrome.drawWell(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), dark);
        graphics.enableScissor(rect.innerX() + 1, rect.innerY() + 1, rect.innerRight() - 1, rect.innerBottom() - 1);
    }

    @Inject(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("RETURN"))
    private void legendarygui$endWindowBg(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        graphics.disableScissor();
    }

    @Inject(method = "renderOverlay(Lnet/minecraft/client/gui/GuiGraphics;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void legendarygui$renderClippedOverlay(GuiGraphics graphics, CallbackInfo ci) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        LegendaryGuiLayout.WindowRect rect = ls$window();
        int vx = rect.innerX() + 1;
        int vy = rect.innerY() + 1;
        int vw = rect.innerW() - 2;
        int vh = rect.innerH() - 2;
        RenderSystem.enableBlend();
        graphics.blit(LS$OVERLAY, vx, vy, 0, 0.0F, 0.0F, vw, vh, vw, vh);
        RenderSystem.disableBlend();
        LegendaryGuiChrome.drawWellBorder(graphics, rect.innerX(), rect.innerY(), rect.innerW(), rect.innerH(), LegendaryGuiTheme.isDarkStone());
        ci.cancel();
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void legendarygui$resetDepth(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (LegendaryGuiConfig.enablePassiveSkillTree()) {
            RenderSystem.disableDepthTest();
        }
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardDrag(double mouseX, double mouseY, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void legendarygui$guardScroll(double mouseX, double mouseY, double amount, CallbackInfoReturnable<Boolean> cir) {
        if (!LegendaryGuiConfig.enablePassiveSkillTree()) return;
        if (!ls$window().containsInner(mouseX, mouseY)) {
            cir.setReturnValue(false);
        }
    }
}
